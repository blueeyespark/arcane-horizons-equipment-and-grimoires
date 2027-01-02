package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeManaOverlayScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 static boolean modifier(MethodNode m,String kind){return m.visibleAnnotations!=null&&m.visibleAnnotations.stream().anyMatch(a->a.desc.endsWith("/"+kind+";"));}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var d=(Bindings)defs.values().iterator().next();Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/recolortablet/mixin/irons/ManaBarOverlayMixin.class")).readAllBytes();}
  var before=read(original);var after=transform.apply(read(original));require(after.methods.size()==before.methods.size()+4,"Four wrappers missing");require(after.methods.stream().filter(m->modifier(m,"WrapOperation")).count()==4,"Typed operation wrappers missing");require(after.methods.stream().noneMatch(m->modifier(m,"ModifyArg")),"Exclusive argument modifiers remain");
  for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
  byte[] once=bytes(after);require(Arrays.equals(once,bytes(transform.apply(after))),"Non-idempotent wrapper");
  for(int i=0;i<before.methods.size();i++){after.methods.get(i).visibleAnnotations=before.methods.get(i).visibleAnnotations;after.methods.get(i).invisibleAnnotations=before.methods.get(i).invisibleAnnotations;}
  after.methods.subList(before.methods.size(),after.methods.size()).clear();require(Arrays.equals(bytes(before),bytes(after)),"Original recoloring policies changed");
  var negative=read(original);for(var m:negative.methods)if(modifier(m,"ModifyArg")){m.desc="()I";break;}byte[] unchanged=bytes(negative);require(Arrays.equals(unchanged,bytes(transform.apply(negative))),"Unsupported signature partially changed");
  System.out.println("PASS: four receiver-aware mana wrappers; original policies preserved, ASM/frame verification, idempotence and unsupported-signature controls.");
 }
}
