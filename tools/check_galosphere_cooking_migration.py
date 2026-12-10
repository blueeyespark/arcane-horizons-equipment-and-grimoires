"""Verify narrow recipe migration, preservation and no-op conditions using actual Gson."""
from pathlib import Path
import hashlib,json,subprocess
ROOT=Path(__file__).resolve().parents[1]

def main():
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe')).parent
    gson=next(Path('C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/com/google/code/gson/gson/2.10').glob('*.jar'))
    output=ROOT/'build/galosphere-migration-check';output.mkdir(exist_ok=True)
    sources=[ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/GalosphereCookingMigration.java',ROOT/'tools/compatibility/GalosphereCookingMigrationCheck.java']
    subprocess.run([str(java/'javac.exe'),'-cp',str(gson),'-d',str(output),*map(str,sources)],check=True)
    result=subprocess.run([str(java/'java.exe'),'-cp',str(output)+';'+str(gson),'GalosphereCookingMigrationCheck'],capture_output=True,text=True)
    assert result.returncode==0 and 'PASS 17 Galosphere migration checks' in result.stdout,result.stdout+result.stderr
    report=dict(passed=True,checks=17,result=result.stdout.strip(),
        source_sha256={str(p.relative_to(ROOT)):hashlib.sha256(p.read_bytes()).hexdigest() for p in sources},
        scope='Actual JSON migration behavior; native Mixin execution, production startup and gameplay require separate evidence.')
    (output/'CHECKS.json').write_text(json.dumps(report,indent=2)+'\n');print(result.stdout.strip())

if __name__=='__main__':main()
