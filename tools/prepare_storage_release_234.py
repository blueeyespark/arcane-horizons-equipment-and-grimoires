"""Prepare bounded release review tools; never installs a product."""
from pathlib import Path
import shutil
root=Path(__file__).resolve().parents[1]
out=root/'build/storage-polish-234';out.mkdir(parents=True,exist_ok=True)
shutil.copy2(root/'build/storage-polish-233/YAY_CANDIDATE.json',out/'BASELINE_PRODUCT.json')
p=root/'tools/verify_storage_polish_233.py';s=p.read_text().replace('232','233').replace('storage-polish-233','storage-polish-234').replace("new['version']=='5.6.233-dev'","new['version']=='5.6.234-dev'")
s=s.replace("'network/ArchiveRequestPacket','network/ArcaneHorizonsNetwork'","'storage/ArchiveRecipeTransfer','compat/jei/ArcaneStorageJeiPlugin','network/ArcaneHorizonsNetwork'")
s=s.replace("added_outers={'storage/ArchiveRecipeTransfer','compat/jei/ArcaneStorageJeiPlugin','client/BookArchiveScreen'}","added_outers={'storage/ArchiveRecipeRoute','storage/ArchiveRecipeQueue','compat/rei/ArcaneStorageReiPlugin'}")
s=s.replace("|{prefix+'network/ArchiveRequestPacket$Action.class'}",'')
s=s.replace("('233',before),('233',after)","('233',before),('234',after)")
s=s.replace('Protocol 96','Protocol 97').replace('server-authoritative crafting transfers','server-authoritative crafting, smithing, stonecutting and cooking transfers')
(root/'tools/verify_storage_polish_234.py').write_text(s)
s=(root/'tools/verify_jei_storage_233.py').read_text().replace('storage-polish-233','storage-polish-234')
s=s.replace("rows=[]", "rows=[]")
s=s.replace("result=dict(source_sha256",'''rei=ROOT.parents[2]/'yay/mods/RoughlyEnoughItems-12.1.785-forge.jar'
 references=set()
 for p in (ROOT/'build/classes/java/main/com/blueeyespark/schoolequipment/compat/rei').glob('*.class'):
  dump=subprocess.run([str(javap),'-p','-c',str(p)],capture_output=True,text=True,check=True).stdout
  references.update(re.findall(r'// (?:InterfaceMethod|Method|Field) (me/shedaniel/rei/[\\w/$]+)\\.([^:]+):(\\S+)',dump))
 assert len(references)>10
 for owner,name,descriptor in references:
  dump=subprocess.run([str(javap),'-classpath',str(rei),'-p','-s',owner.replace('/','.')],capture_output=True,text=True,check=True).stdout
  assert any(name in declaration and ('descriptor: '+descriptor) in tail for declaration,tail in zip(dump.splitlines(),dump.splitlines()[1:])),(owner,name,descriptor)
 native=dict(archive=str(rei),sha256=hashlib.sha256(rei.read_bytes()).hexdigest(),matched_references=len(references))
 result=dict(native_rei_api=native,source_sha256''')
(root/'tools/verify_browser_storage_234.py').write_text(s)
s=(root/'tools/deliver_yay_storage_polish_233.py').read_text().replace('233','234').replace('[81]','[85]').replace('=81','=85').replace('81 checks','85 checks').replace('protocol=96','protocol=97').replace('Protocol is 96','Protocol is 97')
s=s.replace("assert browser['source_sha256']==current and len(browser['optional_api_checks'])==3","assert browser['source_sha256']==current and len(browser['optional_api_checks'])==3 and browser['native_rei_api']['matched_references']>10")
s=s.replace('The terminal adds optional JEI/REI-bridge integration:', 'The terminal adds a direct optional REI adapter plus JEI integration, routing crafting, smithing, stonecutting and cooking recipes into matching unlocked tabs:')
(root/'tools/deliver_yay_storage_polish_234.py').write_text(s)
