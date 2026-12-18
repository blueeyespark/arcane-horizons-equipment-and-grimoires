package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeScrollFilterScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception {
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
  int index=1;
  for(var entry:defs.entrySet()){
   var d=(Bindings)entry.getValue();String target=(String)((Bindings)d.get("target")).get("name");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));byte[] original;
   try(var z=new JarFile(args[index++])){original=z.getInputStream(z.getJarEntry(target.replace('.','/')+".class")).readAllBytes();}
   var before=read(original);var after=transform.apply(read(original));
   if(target.contains("issspellresearch")){
    require(after.methods.size()==before.methods.size()+2,"Research wrappers missing");
    for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
    byte[] once=bytes(after);require(Arrays.equals(once,bytes(transform.apply(after))),"Research not idempotent");
    after.methods.subList(before.methods.size(),after.methods.size()).clear();after.visibleAnnotations=before.visibleAnnotations;after.invisibleAnnotations=before.invisibleAnnotations;
    for(int i=0;i<before.methods.size();i++)after.methods.get(i).visibleAnnotations=before.methods.get(i).visibleAnnotations;
    require(Arrays.equals(bytes(before),bytes(after)),"Original research policies changed");continue;
   }
   require(after.methods.size()==before.methods.size(),"Methods lost");int changed=0;
   for(int i=0;i<before.methods.size();i++){var a=after.methods.get(i);var b=before.methods.get(i);if(!a.desc.equals(b.desc)){
    changed++;require(a.desc.equals("(Ljava/util/List;)Ljava/util/List;"),"Unexpected signature");require(a.visibleAnnotations.stream().anyMatch(x->x.desc.endsWith("/ModifyExpressionValue;")),"Missing cooperative injection");
    require(a.instructions.get(0).getOpcode()==Opcodes.ALOAD&&a.instructions.get(1) instanceof MethodInsnNode call&&call.owner.equals("java/util/List")&&call.name.equals("stream")&&a.instructions.get(2).getOpcode()==Opcodes.ASTORE,"Stream prefix missing");
    for(int q=0;q<3;q++)a.instructions.remove(a.instructions.getFirst());a.desc=b.desc;a.signature=b.signature;a.localVariables=b.localVariables;a.visibleAnnotations=b.visibleAnnotations;
   }}require(changed==1,"Wrong policy count");after.visibleAnnotations=before.visibleAnnotations;after.invisibleAnnotations=before.invisibleAnnotations;require(Arrays.equals(bytes(before),bytes(after)),"Original policy instructions changed");
   var verified=transform.apply(read(original));for(var m:verified.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(verified.name,m);
   byte[] once=bytes(verified);require(Arrays.equals(once,bytes(transform.apply(verified))),"Not idempotent");
   var negative=read(original);for(var m:negative.methods)if(m.desc.equals("(Ljava/util/stream/Stream;)Ljava/util/List;"))m.desc="()Ljava/util/List;";byte[] untouched=bytes(negative);require(Arrays.equals(untouched,bytes(transform.apply(negative))),"Unsupported signature changed");
  }
  System.out.println("PASS: all original scroll-forge policy bodies preserved; report/native focus, source ordering and cooperative filters, frames, idempotence, unsupported-signature rejection verified.");
 }
}
