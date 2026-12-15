"""Stage the owner's current expanded roster plus an approved runtime repair.

Existing inputs are preserved by hash, including owner-supplied variants. Newly
downloaded dependencies are published originals. This does not install a profile.
"""
import argparse, hashlib, json, shutil, sys
from pathlib import Path
from assemble_foundation import Builder
sys.path.insert(0,str(Path(__file__).resolve().parents[2]/'tools'))
from check_pack_versions import scan

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--profile',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--reference',type=Path,action='append',required=True)
    args=parser.parse_args();root=args.out;root.mkdir(parents=True,exist_ok=True)
    path=root/'pack.lock.json'
    if not path.exists():
        captured=json.loads((root/'OBSERVED_PROFILE_SNAPSHOT.json').read_text())
        native,warnings,count=scan(root/'mods')
        prior=json.loads((args.profile/'pack.lock.json').read_text())
        known={r['sha512']:r for r in prior['mods']};records=[]
        meta=json.loads((args.profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
        addons={e.get('fileNameOnDisk'):e for e in meta.get('installedAddons',[])}
        for observed in captured['mods']:
            if observed['sha512'] in known:records.append(known[observed['sha512']]);continue
            record=dict(observed,category='owner-added',client='required',server='required',source='owner-existing-input',downloads=[],official_hash_verified=False)
            record['mods']=[dict(m,displayName=m['modId']) for m in observed['mods']]
            entry=addons.get(observed['filename'],{});f=entry.get('installedFile',{})
            if any(h.get('type')==1 and h.get('value','').zfill(40).lower()==observed['sha1'] for h in f.get('hashes',[])):
                record.update(source='curseforge',project_id=entry['addonID'],file_id=f['id'],project_url=entry.get('webSiteURL'),downloads=[f['downloadUrl']],official_hash_verified=True)
            records.append(record)
        lock=dict(prior,mods=records,version='0.7.0-expanded-runtime-repair')
        path.write_text(json.dumps(lock,indent=2)+'\n')
    lock=json.loads(path.read_text())
    replace={'irons_spellbooks-1.20.1-3.15.6.jar','irons_lib-1.20.1-1.0.2.jar',
             'Patchouli-1.20.1-84.1-FORGE.jar','hazennstuff-watered-down-edition-1.0.3.jar'}
    for r in list(lock['mods']):
        if r['filename'] in replace:
            old=root/'mods'/r['filename'];backup=root/'previous-core'/r['filename'];backup.parent.mkdir(exist_ok=True)
            assert hashlib.sha512(old.read_bytes()).hexdigest()==r['sha512'] and not backup.exists()
            old.rename(backup);lock['mods'].remove(r)
    path.write_text(json.dumps(lock,indent=2)+'\n')
    builder=Builder(args.reference,root)
    for project,version,category in [
        ('irons-spells-n-spellbooks','cBUZsds9','magic'),
        ('irons-lib','GxKHQobH','library'),
        ('lodestonelib','dRIycWqx','library'),
        ('ldlib','YSOP0G6O','library'),
        ('patchouli','94dtOLgZ','library'),
        ('hazen-n-stuff','4opC9DbH','iron-addon'),
        ('vampirism','yg8B0dzt','magic-partner'),
        ('occultism','hs5pHmiU','magic-partner')]:
        builder.remote(project,category,version_id=version)
    builder.local('photon-forge-1.20.1-1.1.17.jar','library')
    lock=json.loads(path.read_text());lock.update(version='0.7.0-expanded-runtime-repair',forge='47.4.28',iron='1.20.1-3.16.4')
    path.write_text(json.dumps(lock,indent=2)+'\n');print('Staged',len(lock['mods']),'archives; live profile unchanged.')

if __name__=='__main__':main()
