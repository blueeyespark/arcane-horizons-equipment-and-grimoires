package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeCoralScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var d=(Bindings)defs.values().iterator().next();Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/rinko1231/gogspells/compat/traveloptics/entity/SummonedSiren.class")).readAllBytes();}
  String flag="arcanehorizons.compat.gaia.coral72";System.setProperty("coremod."+flag,flag);System.setProperty(flag,"false");require(Arrays.equals(bytes(read(original)),bytes(transform.apply(read(original)))),"Absent companion changed original");System.setProperty(flag,"true");
  var after=transform.apply(read(original));var colors=new TreeSet<Integer>();int ctors=0;
  for(var m:after.methods){for(var op:m.instructions.toArray())if(op instanceof MethodInsnNode call&&call.owner.endsWith("/CoralBoltProjectile")&&call.name.equals("<init>")){require(call.desc.equals("(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"),"Wrong native constructor");colors.add(call.getPrevious().getOpcode()-Opcodes.ICONST_0);ctors++;}new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);}
  require(ctors==4&&colors.equals(new TreeSet<>(List.of(0,1,2,3))),"Missing coral colors");byte[] once=bytes(after);String encoded=new String(once,java.nio.charset.StandardCharsets.ISO_8859_1);for(String color:List.of("Blue","Pink","Red","Yellow"))require(!encoded.contains(color+"CoralBoltProjectile"),"Obsolete class reference remains");require(Arrays.equals(once,bytes(transform.apply(after))),"Non-idempotent remap");
  var negative=read(original);outer:for(var m:negative.methods)for(var op:m.instructions.toArray())if(op instanceof MethodInsnNode call&&call.owner.endsWith("BlueCoralBoltProjectile")){call.desc="()V";break outer;}byte[] unchanged=bytes(negative);require(Arrays.equals(unchanged,bytes(transform.apply(negative))),"Unsupported constructor partially transformed");
  if(args.length>2){
   var namespaceEngine=NashornFactory.createEngine();namespaceEngine.eval(Files.readString(Path.of(args[2])));var namespaceDefs=(Bindings)((Invocable)namespaceEngine).invokeFunction("initializeCoreMod");Function<ClassNode,ClassNode> namespace=null;
   for(var obj:namespaceDefs.values()){var def=(Bindings)obj;if(((Bindings)def.get("target")).get("name").equals("com.rinko1231.gogspells.compat.traveloptics.entity.SummonedSiren"))namespace=NashornFactory.getFunction((Bindings)def.get("transformer"));}
   require(namespace!=null,"Missing siren namespace adapter");var first=namespace.apply(transform.apply(read(original)));var second=transform.apply(namespace.apply(read(original)));require(Arrays.equals(bytes(first),bytes(second)),"Adapter order changes siren semantics");for(var m:first.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(first.name,m);
  }
  System.out.println("PASS: original Gaia siren; four colors and native constructor arguments, no obsolete references, frame verification, idempotence, disabled-companion and unsupported-signature controls.");
 }
}
