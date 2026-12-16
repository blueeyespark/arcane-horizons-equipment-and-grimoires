"""Restore exact pack.lock.json archives from official URLs, checking every SHA-512.
An owner development jar must be supplied separately, or already exist in the output.
"""
import argparse,hashlib,json,shutil,urllib.parse,urllib.request
from pathlib import Path

def main():
 p=argparse.ArgumentParser();p.add_argument('--lock',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--own-jar',type=Path);a=p.parse_args()
 lock=json.loads(a.lock.read_text(encoding='utf8'));a.out.mkdir(parents=True,exist_ok=True)
 expected={r['filename'] for r in lock['mods']}
 if len(expected)!=len(lock['mods']) or not {p.name for p in a.out.glob('*.jar')}<=expected:raise ValueError('Unexpected/duplicate archive names')
 for r in lock['mods']:
  name=r['filename']
  if Path(name).name!=name or not name.endswith('.jar'):raise ValueError('Invalid archive path')
  dest=a.out/name
  if dest.exists():
   if hashlib.sha512(dest.read_bytes()).hexdigest()!=r['sha512']:raise ValueError('Existing archive differs: '+name)
   continue
  if r['source']=='owner-development':
   if a.own_jar is None:raise ValueError('Supply the exact owner jar for '+name)
   raw=a.own_jar.read_bytes()
  else:
   url=r['downloads'][0];parts=urllib.parse.urlparse(url)
   if parts.scheme!='https' or parts.hostname not in ['cdn.modrinth.com','edge.forgecdn.net','mediafilez.forgecdn.net']:raise ValueError('Unreviewed archive origin')
   with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'blueeyespark/new-magic-locked-fetch/0.1'}),timeout=90) as response:raw=response.read()
  if hashlib.sha512(raw).hexdigest()!=r['sha512']:raise ValueError('Download checksum mismatch: '+name)
  dest.write_bytes(raw);print('VERIFIED',name,flush=True)
if __name__=='__main__':main()
