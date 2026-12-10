"""Build an isolated Java instrumentation observer; never installed as a product mod."""
from pathlib import Path
import re,subprocess,zipfile
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

def main():
    out=ROOT/'build/addon-definition-capture';out.mkdir(exist_ok=True)
    script=(ROOT/'src/main/resources/coremods/arcane_horizons_iron_addon_api.js').read_text()
    names=re.findall(r"'([a-zA-Z0-9_.]+)'",script.split('];',1)[0]);assert len(names)==9
    literals=','.join('"'+name.replace('.','/')+'"' for name in names)
    source=out/'AddonDefinitionCapture.java'
    source.write_text('''import java.lang.instrument.*;
import java.security.ProtectionDomain;
import java.nio.file.*;
import java.util.*;
public final class AddonDefinitionCapture {
 public static void premain(String ignored,Instrumentation instrumentation) {
  Set<String> targets=Set.of(REVIEWED_TARGETS);
  instrumentation.addTransformer(new ClassFileTransformer(){
   public byte[] transform(ClassLoader loader,String name,Class<?> redefining,ProtectionDomain domain,byte[] bytes) {
    if(!targets.contains(name))return null;
    try {
     Path root=Path.of("addon-api-definitions").toAbsolutePath(),path=root.resolve(name+".class").normalize();
     if(!path.startsWith(root))throw new IllegalStateException("Invalid capture path");
     Files.createDirectories(path.getParent());Files.write(path,bytes);
     System.out.println("AH_PROBE_ADDON_DEFINITION "+name);
    }catch(Exception failure){throw new IllegalStateException("Addon definition capture failed",failure);}
    return null;
   }
  });
 }
}
'''.replace('REVIEWED_TARGETS',literals))
    classes=out/'classes';classes.mkdir(exist_ok=True)
    subprocess.run([str(JAVA/'javac.exe'),'-d',str(classes),str(source)],check=True)
    jar=out/'ah-addon-definition-capture.jar'
    with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as archive:
        archive.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nPremain-Class: AddonDefinitionCapture\n\n')
        for path in classes.rglob('*.class'):archive.write(path,path.relative_to(classes).as_posix())
    print(jar)

if __name__=='__main__':main()
