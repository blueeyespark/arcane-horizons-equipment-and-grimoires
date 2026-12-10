"""Check our optional browser adapter's actual API references against the installed bridge and two official JEI APIs."""
from pathlib import Path
import hashlib,json,re,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash

def main():
 javap=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/javap.exe'))
 classes=ROOT/'build/classes/java/main/com/blueeyespark/schoolequipment/compat/jei'
 references=set()
 for p in classes.glob('*.class'):
  dump=subprocess.run([str(javap),'-p','-c',str(p)],capture_output=True,text=True,check=True).stdout
  references.update(re.findall(r'// (?:InterfaceMethod|Method|Field) (mezz/jei/[\w/$]+)\.([^:]+):(\S+)',dump))
 assert len(references)>=8, references
 rows=[]
 targets=[ROOT/'build/jei-reference-233/jei-1.20.1-common-api-15.20.0.100.jar',ROOT/'build/jei-reference-233/jei-1.20.1-common-api-15.75.0.243.jar',ROOT.parents[2]/'yay/mods/REIPluginCompatibilities-forge-12.0.93.jar']
 for jar in targets:
  cache={}
  for owner,name,descriptor in sorted(references):
   if owner not in cache:cache[owner]=subprocess.run([str(javap),'-classpath',str(jar),'-p','-s',owner.replace('/','.')],capture_output=True,text=True,check=True).stdout
   dump=cache[owner];assert any(name in declaration and ('descriptor: '+descriptor) in tail for declaration,tail in zip(dump.splitlines(),dump.splitlines()[1:])),(jar.name,owner,name,descriptor)
  rows.append(dict(archive=str(jar),sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),matched_references=len(references)))
 result=dict(source_sha256=source_hash(),optional_api_checks=rows,scope='Descriptor/reference compatibility only. Native fixture separately checks no-JEI dedicated-server loading and server recipe transactions. Live client JEI/REI plugin discovery, overlay geometry and keys remain pending.')
 out=ROOT/'build/storage-polish-233/BROWSER_API_CHECKS.json';out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result,indent=2))
if __name__=='__main__':main()
