"""Plan/apply reversible local six-pack configuration. Never modifies foreign jars or saves."""
from pathlib import Path
import argparse, collections, copy, hashlib, io, json, shutil, struct, sys, zipfile
from check_pack_versions import scan, evaluate, maven_probe

ROOT=Path(__file__).resolve().parents[1]
BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')
OUT=ROOT/'build/pack-setup-195'
SPECS=[('magic play test','47.4.10','3.16.3','2.2.0'),
       ('magic play test 2','47.4.28','3.16.3','2.2.0'),
       ('magic play test 3','47.4.0','3.15.6','1.1.0'),
       ('magic play test 4','47.4.0','3.15.0',None),
       ('magic play test 5','47.4.0','3.4.0.11',None),
       ('magic play test 6','47.2.20','3.4.0',None)]
PLAN=OUT/'PLAN.json'

def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,indent=2)+'\n',encoding='utf-8')
def source_for(f):
    p=Path(f['source'])
    if p.exists():return p
    # Earlier packs may have quarantined a source used by a later pack.
    assert p.parent==BASE/'magic play test/mods','Unexpected missing source'
    backup=BASE/'magic play test/arcane-horizons-pack-backups/setup-5.6.195/displaced-mods'/(p.name+'.disabled')
    assert backup.is_file() and sha(backup)==f['sha256'],'Missing original and verified backup: '+str(p)
    return backup

def iron_refs(blob):
    """Actual CONSTANT_Class references, excluding string-only optional integration probes."""
    if blob[:4]!=b'\xca\xfe\xba\xbe':return set()
    count=struct.unpack_from('>H',blob,8)[0];pos=10;i=1;utf={};classes=[]
    while i<count:
        tag=blob[pos];pos+=1
        if tag==1:
            size=struct.unpack_from('>H',blob,pos)[0];pos+=2;utf[i]=blob[pos:pos+size].decode('utf-8',errors='replace');pos+=size
        elif tag==7:classes.append(struct.unpack_from('>H',blob,pos)[0]);pos+=2
        elif tag in (3,4,9,10,11,12,17,18):pos+=4
        elif tag in (5,6):pos+=8;i+=1
        elif tag in (8,16,19,20):pos+=2
        elif tag==15:pos+=3
        else:raise ValueError('Unknown class constant '+str(tag))
        i+=1
    return {utf[n] for n in classes if utf.get(n,'').startswith('io/redspace/ironsspellbooks/')}

def plan():
    OUT.mkdir(parents=True,exist_ok=True)
    records,warnings,_=scan(BASE/'magic play test/mods')
    extra=OUT/'extra-sources';extra.mkdir(exist_ok=True)
    # Copy local originals into the workspace for inventory only. Other packs are read-only sources.
    sources=[BASE/'yay  test pack/mods/spore_1.20.1_2.2.0j.jar',
             BASE/'Mekanism Astra/mods/aaa_particles-forge-1.20.1-2.2.3.jar',
             BASE/'sci-fi 3/mods/journeymap-1.20.1-5.10.3-forge.jar',
             BASE/'magic play test/mods/disabled_previous_versions/covenant_of_the_seven-2.2.6-hotfix-before-1.0.3.jar.disabled',
             *sorted((ROOT/'build/compatibility-libs').glob('*.jar'))]
    for p in sources:
        if p.exists():
            name=p.name.replace('-hotfix-before-1.0.3.jar.disabled','-hotfix.jar')
            dst=extra/name
            if not dst.exists():shutil.copy2(p,dst)
            assert sha(p)==sha(dst),'Source collision: '+name
    added,extra_warnings,_=scan(extra)
    items={}
    for folder,rs in [(BASE/'magic play test/mods',records),(extra,added)]:
        for r in rs:
            top=r['jar'].split(' -> ')[0];key=str(folder/top)
            items.setdefault(key,dict(source=key,name=top,records=[],sha256=sha(folder/top)))['records'].append(r)
    # Cache API class references once; no code from the scanned mods is executed.
    cachepath=OUT/'CLASS_REFERENCES.json';cache=json.loads(cachepath.read_text()) if cachepath.exists() else {}
    for item in items.values():
        h=item['sha256']
        if h not in cache:
            refs=set()
            with zipfile.ZipFile(item['source']) as z:
                for n in z.namelist():
                    if n.endswith('.class'):refs.update(iron_refs(z.read(n)))
            cache[h]=sorted(refs)
    write(cachepath,cache)
    versions=collections.defaultdict(set)
    for item in items.values():
        for r in item['records']:versions[r['id']].add(r['version'])
    versions['forge'].update(s[1] for s in SPECS);versions['minecraft'].add('1.20.1')
    pairs=sorted({(d.get('versionRange','[0,)'),v) for item in items.values() for r in item['records'] if r['depth']==0 for d in r['dependencies'] for v in versions[d['modId']]})
    answers=dict(zip(pairs,maven_probe(pairs)))
    def accepts(d,v):return answers.get((d.get('versionRange','[0,)'),v))=='true'
    def ids(item):return {r['id'] for r in item['records'] if r['depth']==0}
    warning_names={w['jar'].split(' -> ')[0] for w in warnings+extra_warnings}
    allpacks=[]
    for name,forge,iron,lib in SPECS:
        chosen={k:copy.deepcopy(v) for k,v in items.items() if str(BASE/'magic play test/mods') in k}
        reasons={}
        def remove(k,reason):
            if k in chosen:reasons[chosen[k]['name']]=reason;del chosen[k]
        for k,v in list(chosen.items()):
            if ids(v)&{'irons_spellbooks','irons_lib'}:remove(k,'Replaced by pinned native API/library release')
            if v['name']=='ars_extensions-1.1.9.jar':remove(k,'Duplicate mod ID; retain 1.2.4')
            if v['name'] in warning_names:remove(k,'Malformed/non-UTF8 native metadata; quarantined unchanged')
            if name.endswith(' 2') and 'covenant_of_the_seven' in ids(v):remove(k,'Separated Covenant versions: integration release belongs in pack 2')
        native=next(v for v in items.values() if v['name']==f'irons_spellbooks-1.20.1-{iron}.jar')
        selected=[native]
        if lib:selected.append(next(v for v in items.values() if v['name']==f'irons_lib-1.20.1-{lib}.jar'))
        selected.extend(v for v in items.values() if v['name'] in ['spore_1.20.1_2.2.0j.jar','aaa_particles-forge-1.20.1-2.2.3.jar','journeymap-1.20.1-5.10.3-forge.jar'])
        if name.endswith(' 2'):selected.append(next(v for v in items.values() if v['name']=='covenant_of_the_seven-2.2.6-hotfix.jar'))
        for v in selected:chosen[v['source']]=copy.deepcopy(v)
        with zipfile.ZipFile(native['source']) as z:native_classes={n[:-6] for n in z.namelist() if n.endswith('.class')}
        # Historical packs cannot load the current full mod or addons linking absent native classes.
        if iron.startswith('3.4.'):
            for k,v in list(chosen.items()):
                missing=sorted(set(cache[v['sha256']])-native_classes)
                if 'school_equipment_complements' in ids(v):remove(k,'Full Arcane Horizons requires Iron >=3.15.0; historical development pack only')
                elif 'irons_spellbooks' not in ids(v) and missing:remove(k,'Missing native Iron API classes: '+', '.join(missing))
        # Native Forge/Iron gates first; remaining required and present-optional dependencies to fixed point.
        for k,v in list(chosen.items()):
            bad=[d for r in v['records'] if r['depth']==0 for d in r['dependencies'] if d['modId'] in {'forge','minecraft','irons_spellbooks'} and not accepts(d,{'forge':forge,'minecraft':'1.20.1','irons_spellbooks':'1.20.1-'+iron}[d['modId']])]
            if bad:remove(k,'Native version requirement: '+json.dumps(bad))
        while True:
            installed=collections.defaultdict(set)
            # Explicit top-level libraries are preferred for this check; nested ambiguity remains separately reported.
            flat=[r for v in chosen.values() for r in v['records']]
            topids={r['id'] for r in flat if r['depth']==0}
            for r in flat:
                if not r['depth'] or r['id'] not in topids:installed[r['id']].add(r['version'])
            installed['forge']={forge};installed['minecraft']={'1.20.1'}
            drops=[]
            for k,v in chosen.items():
                for r in v['records']:
                    if r['depth']:continue
                    for d in r['dependencies']:
                        vs=installed[d['modId']]
                        if (not vs and d.get('mandatory')) or (len(vs)==1 and not accepts(d,next(iter(vs)))):
                            drops.append((k,'Unsatisfied native dependency '+d['modId']+' '+d.get('versionRange','[0,)')+'; available='+str(sorted(vs))));break
            if not drops:break
            for k,reason in drops:remove(k,reason)
        flat=[r for v in chosen.values() for r in v['records']]
        tops=[r for r in flat if r['depth']==0];topids={r['id'] for r in tops}
        effective=tops+[r for r in flat if r['depth'] and r['id'] not in topids]
        report=evaluate(effective,forge,'1.20.1','both')
        assert not report['declared_conflicts'],(name,report['declared_conflicts'])
        assert any(r['id']=='irons_spellbooks' for r in tops),'Native Iron accidentally removed'
        if not iron.startswith('3.4.'):assert any(r['id']=='school_equipment_complements' for r in tops),'Main mod accidentally removed'
        active_names={v['name'] for v in chosen.values()}
        reasons={n:why for n,why in reasons.items() if n not in active_names}
        original=BASE/name/'minecraftinstance.json'
        allpacks.append(dict(name=name,forge=forge,iron=iron,lib=lib,metadata_sha256=sha(original),existing_jars={p.name:sha(p) for p in (BASE/name/'mods').glob('*.jar')},files=sorted(chosen.values(),key=lambda v:v['name']),excluded=reasons,top_level_preflight=report,scope='Client startup and gameplay pending; nested library negotiation requires Forge',full_arcane_horizons=not iron.startswith('3.4.')))
        print(name,forge,iron,len(chosen),'jars;',len(reasons),'excluded;',len(report['unresolved']),'unresolved nested versions')
    write(PLAN,dict(packs=allpacks,metadata_warnings=warnings+extra_warnings))

def loader_for(version):
    for p in sorted(BASE.glob('*/minecraftinstance.json')):
        d=json.loads(p.read_text(encoding='utf-8-sig'));b=d.get('baseModLoader') or {}
        if b.get('forgeVersion')==version:return copy.deepcopy(b)
    assert version=='47.2.20'
    b=loader_for('47.4.0');v=json.loads((OUT/'47.2.20-version.json').read_text());v['id']='forge-47.2.20'
    b.update(forgeVersion=version,name='forge-'+version,downloadUrl='https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.2.20/forge-1.20.1-47.2.20-installer.jar',filename='forge-1.20.1-47.2.20-installer.jar',latest=False,recommended=False,versionJson=json.dumps(v),installProfileJson=(OUT/'47.2.20-install_profile.json').read_text(),librariesInstallLocation='{0}/libraries/net/minecraftforge/forge/1.20.1-47.2.20')
    return b

def apply():
    plan=json.loads(PLAN.read_text());assert not (OUT/'APPLIED.json').exists(),'Already applied; verify instead'
    # All roots and source hashes are checked before mutation. No recursive deletion or moving.
    for pack in plan['packs']:
        target=(BASE/pack['name']).resolve();assert target.parent==BASE.resolve() and target.name in {s[0] for s in SPECS}
        backup=target/'arcane-horizons-pack-backups'/'setup-5.6.195'
        if backup.exists():
            assert sha(backup/'minecraftinstance.json')==pack['metadata_sha256'],'Backup metadata mismatch'
            desired={f['name']:f['sha256'] for f in pack['files']}
            for p in (target/'mods').glob('*.jar'):
                assert sha(p)==desired.get(p.name,pack['existing_jars'].get(p.name)),'Unexpected partial install contents: '+str(p)
        else:
            assert sha(target/'minecraftinstance.json')==pack['metadata_sha256'],'Profile changed after plan'
            assert {p.name:sha(p) for p in (target/'mods').glob('*.jar')}==pack['existing_jars'],'Mods changed after plan'
        for f in pack['files']:assert sha(source_for(f))==f['sha256'],'Source changed after plan'
    loaders={s[1]:loader_for(s[1]) for s in SPECS}
    applied=[]
    for pack in plan['packs']:
        target=BASE/pack['name'];mods=target/'mods';mods.mkdir(exist_ok=True)
        backup=target/'arcane-horizons-pack-backups'/'setup-5.6.195'
        if not backup.exists():
            backup.mkdir(parents=True,exist_ok=False)
            shutil.copy2(target/'minecraftinstance.json',backup/'minecraftinstance.json')
        desired={f['name']:f for f in pack['files']}
        displaced=backup/'displaced-mods';displaced.mkdir(exist_ok=True)
        for p in list(mods.glob('*.jar')):
            if p.name not in desired or sha(p)!=desired[p.name]['sha256']:
                dest=displaced/(p.name+'.disabled');assert not dest.exists();p.rename(dest)
        for f in pack['files']:
            dest=mods/f['name']
            if not dest.exists():
                pending=mods/(f['name']+'.pending')
                if pending.exists():assert sha(pending)==f['sha256'],'Unexpected pending file'
                else:shutil.copy2(source_for(f),pending)
                assert sha(pending)==f['sha256'];pending.rename(dest)
        data=json.loads((target/'minecraftinstance.json').read_text(encoding='utf-8-sig'));data['baseModLoader']=loaders[pack['forge']]
        # Preserve profile identity and unrelated options. Clear scan cache so the launcher rescans copied jars.
        data['cachedScans']=[]
        data['isMemoryOverride']=True
        data['allocatedMemory']=10240 if pack['iron']=='3.16.3' else 8192
        pending=target/'minecraftinstance.json.ah-pending';write(pending,data);pending.replace(target/'minecraftinstance.json')
        write(target/'ARCANE_HORIZONS_TEST_PACK.json',dict(forge=pack['forge'],iron=pack['iron'],full_arcane_horizons=pack['full_arcane_horizons'],scope=pack['scope'],files=[{k:f[k] for k in ['name','sha256']} for f in pack['files']],excluded=pack['excluded']))
        (target/'ARCANE_HORIZONS_README.txt').write_text('Arcane Horizons compatibility test pack\nForge '+pack['forge']+'; Iron '+pack['iron']+'\n'+('Full Arcane Horizons 5.6.195 included.\n' if pack['full_arcane_horizons'] else 'Historical development target. Full Arcane Horizons is NOT compatible yet and is deliberately absent.\n')+'Close/reopen CurseForge to refresh the Forge selection. Client startup, native spell effects and multiplayer remain to be tested.\nSee ARCANE_HORIZONS_TEST_PACK.json for exclusions. Original metadata and displaced jars are in arcane-horizons-pack-backups/setup-5.6.195.\n',encoding='utf-8')
        assert {p.name:sha(p) for p in mods.glob('*.jar')}=={f['name']:f['sha256'] for f in pack['files']}
        applied.append(dict(name=pack['name'],forge=pack['forge'],iron=pack['iron'],jars=len(pack['files']),backup=str(backup),client_startup='pending',full_arcane_horizons=pack['full_arcane_horizons']))
        print('Installed and hash-verified:',pack['name'],len(pack['files']))
    write(OUT/'APPLIED.json',applied)

def verify():
    plan=json.loads(PLAN.read_text());results=[]
    for pack in plan['packs']:
        target=BASE/pack['name'];mods=target/'mods';backup=target/'arcane-horizons-pack-backups/setup-5.6.195'
        actual={p.name:sha(p) for p in mods.glob('*.jar')};expected={f['name']:f['sha256'] for f in pack['files']}
        assert actual==expected,'Installed jars differ: '+pack['name']
        assert sha(backup/'minecraftinstance.json')==pack['metadata_sha256'],'Original metadata lost'
        for n,h in pack['existing_jars'].items():
            preserved=mods/n if actual.get(n)==h else backup/'displaced-mods'/(n+'.disabled')
            assert preserved.exists() and sha(preserved)==h,'Original jar lost: '+n
        d=json.loads((target/'minecraftinstance.json').read_text(encoding='utf-8-sig'));b=d['baseModLoader'];v=json.loads(b['versionJson']);ip=json.loads(b['installProfileJson'])
        assert b['forgeVersion']==pack['forge'] and b['name']=='forge-'+pack['forge']
        assert v['id']=='forge-'+pack['forge'] and v['inheritsFrom']=='1.20.1'
        assert ip['minecraft']=='1.20.1'
        if ip.get('path') is not None:assert ip['path']=='net.minecraftforge:forge:1.20.1-'+pack['forge']
        else:assert ip['spec']==1 and ip['version']=='1.20.1-forge-'+pack['forge'] # Native older installer schema.
        game=v['arguments']['game'];idx=game.index('--fml.forgeVersion');assert game[idx+1]==pack['forge']
        records,warnings,count=scan(mods)
        full=evaluate(records,pack['forge'],'1.20.1','both');write(OUT/(pack['name'].replace(' ','-')+'-native-preflight.json'),dict(full,metadata_warnings=warnings))
        assert not full['declared_conflicts'] and not warnings,'New metadata conflicts: '+pack['name']
        # All nested versions remain visible in the raw report; they are not hidden as a passing dependency solve.
        missing_reasons=set(pack['existing_jars'])-set(expected)-set(pack['excluded'])
        exclusion=dict(pack['excluded'],**{n:'No Forge 1.20.1 mods.toml (legacy/non-Forge jar); preserved in displaced-mods backup' for n in missing_reasons})
        manifest=json.loads((target/'ARCANE_HORIZONS_TEST_PACK.json').read_text());manifest['excluded']=exclusion;manifest['native_nested_dependency_ambiguities']=len(full['unresolved']);write(target/'ARCANE_HORIZONS_TEST_PACK.json',manifest)
        row=dict(name=pack['name'],forge=pack['forge'],iron=pack['iron'],jars=count,originals_preserved=True,jar_hashes_match=True,loader_metadata_consistent=True,declared_conflicts=0,unresolved_native_nested_checks=len(full['unresolved']),client_startup='pending',full_arcane_horizons=pack['full_arcane_horizons'])
        results.append(row);print(json.dumps(row))
    write(OUT/'VERIFIED_SETUP.json',results)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=['plan','apply','verify']);a=p.parse_args()
    {'plan':plan,'apply':apply,'verify':verify}[a.action]()
