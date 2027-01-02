"""Run native SigilCast capacity/recognition acceptance against an original supplied jar."""
import argparse,hashlib,json,os,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--java-home',type=Path,required=True);p.add_argument('--sigil-jar',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True)
 suffix='.exe' if os.name=='nt' else '';java=a.java_home/'bin'/('java'+suffix);javac=a.java_home/'bin'/('javac'+suffix)
 sources=[ROOT/'tools/compatibility/SigilRuneCapacityCheck.java',ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/SigilRuneCapacity.java']
 result=subprocess.run([str(javac),'-cp',str(a.sigil_jar),'-d',str(a.out),*map(str,sources)],capture_output=True,text=True);assert result.returncode==0,result.stdout+result.stderr
 result=subprocess.run([str(java),'-Xmx2G','-cp',str(a.out)+os.pathsep+str(a.sigil_jar),'SigilRuneCapacityCheck'],capture_output=True,text=True)
 evidence=dict(original_jar=a.sigil_jar.name,original_sha256=hashlib.sha256(a.sigil_jar.read_bytes()).hexdigest(),owned_source_sha256=hashlib.sha256(sources[1].read_bytes()).hexdigest(),passed=result.returncode==0,output=result.stdout+result.stderr)
 (a.out/'RESULTS.json').write_text(json.dumps(evidence,indent=2)+'\n');print(evidence['output']);assert evidence['passed']
if __name__=='__main__':main()
