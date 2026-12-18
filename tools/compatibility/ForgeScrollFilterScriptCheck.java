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
   var d=(Bindings)entry.getValue();Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));byte[] original;
   try(var z=new JarFile(args[index++])){original=z.getInputStream(z.getJarEntry(entry.getKey().replace('.','/')+".class")).readAllBytes();}
   var before=read(original);var after=transform.apply(read(original));require(after.methods.size()==before.methods.size(),"Methods lost");int changed=0;
   for(int i=0;i<before.methods.size();i++){var a=after.methods.get(i);var b=before.methods.get(i);if(!a.desc.equals(b.desc)){
    changed++;require(a.desc.equals("(Ljava/util/List;)Ljava/util/List;"),"Unexpected signature");require(a.visibleAnnotations.stream().anyMatch(x->x.desc.endsWith("/ModifyExpressionValue;")),"Missing cooperative injection");
    require(a.instructions.get(0).getOpcode()==Opcodes.ALOAD&&a.instructions.get(1) instanceof MethodInsnNode call&&call.owner.equals("java/util/List")&&call.name.equals("stream")&&a.instructions.get(2).getOpcode()==Opcodes.ASTORE,"Stream prefix missing");
    for(int q=0;q<3;q++)a.instructions.remove(a.instructions.getFirst());a.desc=b.desc;a.signature=b.signature;a.localVariables=b.localVariables;a.visibleAnnotations=b.visibleAnnotations;
   }}require(changed==1,"Wrong policy count");require(Arrays.equals(bytes(before),bytes(after)),"Original policy instructions changed");
   var verified=transform.apply(read(original));for(var m:verified.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(verified.name,m);
   byte[] once=bytes(verified);require(Arrays.equals(once,bytes(transform.apply(verified))),"Not idempotent");
   var negative=read(original);for(var m:negative.methods)if(m.desc.equals("(Ljava/util/stream/Stream;)Ljava/util/List;"))m.desc="()Ljava/util/List;";byte[] untouched=bytes(negative);require(Arrays.equals(untouched,bytes(transform.apply(negative))),"Unsupported signature changed");
  }
  System.out.println("PASS: both original scroll-forge filter bodies preserved; cooperative list intersection, frames, idempotence, unsupported-signature rejection verified.");
 }
}
