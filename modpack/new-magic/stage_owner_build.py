"""Replace only the owner development archive in a workspace staging lock.

Does not install a player profile or alter any third-party archive. Retains the
previous owner archive by SHA256 for rollback and production test provenance.
"""
import argparse, hashlib, json, shutil
from pathlib import Path

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--staging',type=Path,required=True)
    parser.add_argument('--jar',type=Path,required=True)
    parser.add_argument('--version',required=True)
    args=parser.parse_args()
    root=args.staging.resolve(); path=root/'pack.lock.json'
    lock=json.loads(path.read_text(encoding='utf8'))
    previous=[r for r in lock['mods'] if r['source']=='owner-development']
    assert len(previous)==1
    old=previous[0]; original=root/'mods'/old['filename']
    assert original.resolve().parent==(root/'mods').resolve()
    assert hashlib.sha512(original.read_bytes()).hexdigest()==old['sha512']
    raw=args.jar.read_bytes(); sha256=hashlib.sha256(raw).hexdigest()
    record=dict(old,filename=args.jar.name,size=len(raw),sha1=hashlib.sha1(raw).hexdigest(),
                sha256=sha256,sha512=hashlib.sha512(raw).hexdigest())
    record['mods']=[dict(m,version=args.version) for m in old['mods']]
    record['project_url']='https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/9'
    if record['sha512']!=old['sha512']:
        backup=root/'owner-build-history'/old['sha256']/old['filename']
        backup.parent.mkdir(parents=True,exist_ok=True)
        if backup.exists():assert hashlib.sha512(backup.read_bytes()).hexdigest()==old['sha512']
        else:shutil.copy2(original,backup)
        if original.name!=args.jar.name:original.unlink()
        shutil.copy2(args.jar,root/'mods'/args.jar.name)
    lock['mods']=[record if r is old else r for r in lock['mods']]
    path.write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')
    print(json.dumps({'filename':record['filename'],'sha256':sha256}))

if __name__=='__main__':main()
