package net.minecraftforge.coremod;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
public final class ForgeStackLimitScriptCheck {
 static byte[] bytes(ClassNode n){ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){ClassNode n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static AnnotationNode annotation(MethodNode m,String suffix){if(m.visibleAnnotations!=null)for(var a:m.visibleAnnotations)if(a.desc.endsWith(suffix))return a;return null;}
 static void require(boolean b,String message){if(!b)throw new IllegalStateException(message);}
 public static void main(String[] args)throws Exception {
  ScriptEngine e=NashornFactory.createEngine();e.eval(Files.readString(Path.of(args[0])));
  var defs=(Bindings)((Invocable)e).invokeFunction("initializeCoreMod");int checked=0;
  for(var obj:defs.values()){
   var d=(Bindings)obj;String target=(String)((Bindings)d.get("target")).get("name");String entry=target.replace('.','/')+".class";byte[] original=null;
   for(int i=1;i<args.length;i++)try(var z=new JarFile(args[i])){var f=z.getJarEntry(entry);if(f!=null)original=z.getInputStream(f).readAllBytes();}
   require(original!=null,"Original target missing: "+target);
   Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
   ClassNode before=read(original),after=transform.apply(read(original));int changed=0;
   var adler=new java.util.zip.Adler32();byte[] canonical=bytes(before);adler.update(canonical);System.out.println("INPUT_FINGERPRINT "+target+" "+canonical.length+":"+adler.getValue());
   require(before.methods.size()==after.methods.size(),"Method set changed");
   for(int i=0;i<before.methods.size();i++){
    MethodNode a=before.methods.get(i),b=after.methods.get(i);
    if(annotation(a,"/ModifyConstant;")!=null){require(annotation(b,"/ModifyExpressionValue;")!=null,"Handler not composed");changed++;}
    new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,b);
    // Strip annotations only and compare bytecode/frames/locals exactly.
    b.visibleAnnotations=a.visibleAnnotations;b.invisibleAnnotations=a.invisibleAnnotations;
   }
   require(changed==1,"Expected one reviewed handler");
   after.visibleAnnotations=before.visibleAnnotations;after.invisibleAnnotations=before.invisibleAnnotations;
   require(Arrays.equals(bytes(before),bytes(after)),"Original handler bytecode changed");
   var once=transform.apply(read(original));require(Arrays.equals(bytes(once),bytes(transform.apply(once))),"Non-idempotent transform");
   var negative=read(original);for(var m:negative.methods)if(annotation(m,"/ModifyConstant;")!=null)m.desc="()I";
   byte[] unsupported=bytes(negative);require(Arrays.equals(unsupported,bytes(transform.apply(negative))),"Unsupported signature changed");
   var changedBody=read(original);for(var m:changedBody.methods)if(annotation(m,"/ModifyConstant;")!=null)m.instructions.insert(new InsnNode(Opcodes.NOP));
   byte[] bodyControl=bytes(changedBody);require(Arrays.equals(bodyControl,bytes(transform.apply(changedBody))),"Unreviewed body changed");
   checked++;
  }
  require(checked==2,"Incomplete targets");System.out.println("PASS: two original addon mixins composed; bodies/frames preserved, ASM verified, idempotent, unsupported signatures unchanged.");
 }
}
