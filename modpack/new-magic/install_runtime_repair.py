"""Install an approved expanded-roster repair with exact snapshot/rollback guards."""
import argparse,datetime,hashlib,json,os,shutil,zipfile
from pathlib import Path
from repair_launcher_runtime import require_launcher_closed,patch_agent_cache,atomic_write

def digest(path):return hashlib.sha512(path.read_bytes()).hexdigest()

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--target',type=Path,required=True);p.add_argument('--staging',type=Path,required=True);p.add_argument('--export',type=Path,required=True);p.add_argument('--agent-cache',type=Path,help='CurseForge persisted MinecraftGameInstance.json; required when the local agent cache exists');a=p.parse_args()
    require_launcher_closed()
    target=a.target.resolve();mods=(target/'mods').resolve();root=a.staging.resolve()
    assert mods.parent==target
    snapshot=json.loads((root/'OBSERVED_PROFILE_SNAPSHOT.json').read_text());lock=json.loads((root/'pack.lock.json').read_text())
    before={r['filename']:r['sha512'] for r in snapshot['mods']};wanted={r['filename']:r['sha512'] for r in lock['mods']}
    assert {p.name:digest(p) for p in mods.glob('*.jar')}==before,'Live profile changed since repair snapshot'
    assert len(wanted)==len(lock['mods'])
    allowed={'irons_spellbooks','irons_lib','school_equipment_complements','patchouli','hazennstuff'}
    removed=set(before)-set(wanted);retired=[r for r in snapshot['mods'] if r['filename'] in removed]
    assert all({m['modId'] for m in r['mods']}<=allowed for r in retired),'Unexpected content removal'
    replacement_ids={m['modId'] for r in lock['mods'] for m in r['mods']}
    assert all(m['modId'] in replacement_ids for r in retired for m in r['mods']),'Addon identity removed without replacement'
    assert all(wanted[name]==expected for name,expected in before.items() if name in wanted),'Retained input changed'
    for r in lock['mods']:
        assert Path(r['filename']).name==r['filename'] and r['filename'].endswith('.jar')
        assert digest(root/'mods'/r['filename'])==r['sha512']
        assert r['source']=='owner-development' or (r.get('official_hash_verified') and r.get('downloads')),'Export requires published original provenance'
    metadata=target/'minecraftinstance.json';original_metadata=metadata.read_bytes();state=json.loads(original_metadata.decode('utf-8-sig'))
    loader=json.loads((root/'forge-47.4.28-launcher-metadata.json').read_text())
    assert state['gameVersion']==lock['minecraft']=='1.20.1' and loader['forgeVersion']==lock['forge']=='47.4.28'
    state['baseModLoader']=loader
    known_cache=Path(os.environ['APPDATA'])/'CurseForge/agent/GameInstances/MinecraftGameInstance.json' if os.environ.get('APPDATA') else None
    if known_cache and known_cache.exists() and not a.agent_cache:raise RuntimeError('Supply --agent-cache so the persisted Forge version is repaired together with the profile')
    cache=a.agent_cache.resolve() if a.agent_cache else None;cache_original=cache.read_bytes() if cache else None;cache_info={}
    if cache:new_cache,cache_info=patch_agent_cache(cache_original,state['guid'],target,loader)
    backup=(target/'pack-backups'/('runtime-repair-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S'))).resolve()
    assert backup.is_relative_to(target);backup.mkdir(parents=True,exist_ok=False)
    for name in ['minecraftinstance.json','pack.lock.json','pack-installation-receipt.json','PACK_README.md','MEDIEVAL_EQUIPMENT_RULE.md','options.txt']:
        if (target/name).exists():shutil.copy2(target/name,backup/name)
    if cache:(backup/'curseforge-agent-MinecraftGameInstance.json').write_bytes(cache_original)
    additions=[r for r in lock['mods'] if r['filename'] not in before];temporary=[];installed=[];moved=[];cache_written=False
    try:
        for r in additions:
            pending=mods/(r['filename']+'.repair-pending');assert not pending.exists();shutil.copy2(root/'mods'/r['filename'],pending);temporary.append(pending);assert digest(pending)==r['sha512']
        for name in sorted(removed):
            old=(mods/name).resolve();saved=(backup/'retired-mods'/name).resolve();assert old.parent==mods and saved.is_relative_to(backup)
            saved.parent.mkdir(exist_ok=True);old.rename(saved);moved.append((old,saved))
        for r,pending in zip(additions,temporary):
            final=mods/r['filename'];assert not final.exists();pending.rename(final);installed.append(final)
        assert {p.name:digest(p) for p in mods.glob('*.jar')}==wanted
        metadata.write_text(json.dumps(state,indent=2)+'\n',encoding='utf8')
        (target/'pack.lock.json').write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')
        if cache:
            require_launcher_closed();assert cache.read_bytes()==cache_original,'Agent cache changed during runtime installation'
            cache_written=True;atomic_write(cache,new_cache)
    except Exception:
        if cache_written and cache.read_bytes()!=cache_original:atomic_write(cache,cache_original)
        for path in installed:path.unlink()
        for path in temporary:
            if path.exists():path.unlink()
        for original,saved in reversed(moved):saved.rename(original)
        metadata.write_bytes(original_metadata)
        if (backup/'pack.lock.json').exists():shutil.copy2(backup/'pack.lock.json',target/'pack.lock.json')
        raise
    receipt=dict(profile=target.name,version=lock['version'],minecraft=lock['minecraft'],forge=lock['forge'],iron=lock['iron'],previous_archives=len(before),installed_archives=len(wanted),
        added_files=[r['filename'] for r in additions],backed_up_files=sorted(removed),retained_input_hashes_unchanged=True,all_installed_hashes_match_lock=True,
        original_content_addons_preserved=True,player_saves_and_configs_modified=False,launcher_loader_updated=True,backup_directory=backup.relative_to(target).as_posix(),
        pack_lock_sha256=hashlib.sha256((root/'pack.lock.json').read_bytes()).hexdigest(),launcher_agent_cache_updated=bool(cache),**cache_info)
    (target/'pack-installation-receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8');(root/'INSTALLATION.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
    guide=Path(__file__).with_name('UPGRADE_PLAYER_GUIDE.md').read_text(encoding='utf8');(target/'PACK_README.md').write_text(guide,encoding='utf8')
    index=dict(formatVersion=1,game='minecraft',versionId=lock['version'],name=lock['name'],summary=lock['theme'],dependencies=dict(minecraft=lock['minecraft'],forge=lock['forge']),files=[])
    a.export.parent.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(a.export,'w',zipfile.ZIP_DEFLATED) as z:
        z.writestr('overrides/PACK_README.md',guide)
        for r in lock['mods']:
            if r['source']=='owner-development':z.write(root/'mods'/r['filename'],'overrides/mods/'+r['filename'])
            else:
                assert r.get('official_hash_verified') and r.get('downloads'),'Export requires published original provenance'
                index['files'].append(dict(path='mods/'+r['filename'],hashes=dict(sha1=r['sha1'],sha512=r['sha512']),env=dict(client=r['client'],server=r['server']),downloads=r['downloads'],fileSize=r['size']))
        z.writestr('modrinth.index.json',json.dumps(index,indent=2))
        for file in Path(__file__).with_name('overrides').rglob('*'):
            if file.is_file():z.write(file,'overrides/'+file.relative_to(Path(__file__).with_name('overrides')).as_posix())
    print(json.dumps(receipt,indent=2));print('EXPORT',a.export)

if __name__=='__main__':main()
