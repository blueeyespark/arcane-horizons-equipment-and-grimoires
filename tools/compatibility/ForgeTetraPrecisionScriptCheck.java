package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgeTetraPrecisionScriptCheck {
 static byte[] entry(String jar,String name)throws Exception{try(var z=new JarFile(jar)){return z.getInputStream(z.getJarEntry(name+".class")).readAllBytes();}}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean b,String message){if(!b)throw new IllegalStateException(message);}
 static MethodNode handler(ClassNode n){return n.methods.stream().filter(m->m.name.equals("multiplier")&&m.desc.equals("(D)D")).findFirst().orElseThrow();}
 static Object get(AnnotationNode a,String key){for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(key))return a.values.get(i+1);return null;}
 static class Loader extends ClassLoader{Class<?> make(byte[] b){return defineClass(null,b,0,b.length);}}
 static java.lang.reflect.Method projected(MethodNode body)throws Exception{
  var n=new ClassNode();n.version=Opcodes.V17;n.access=Opcodes.ACC_PUBLIC;n.name="AHNativePrecision";n.superName="java/lang/Object";
  var m=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"value","(D)D",null,null);for(var x=body.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()>=0)m.instructions.add(x.clone(new HashMap<>()));m.maxStack=body.maxStack;m.maxLocals=2;n.methods.add(m);return new Loader().make(bytes(n)).getMethod("value",double.class);
 }
 public static void main(String[] args)throws Exception{
  String flag="arcanehorizons.compat.tetra.rounding617";System.setProperty("coremod."+flag,flag);System.setProperty(flag,"true");
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("tetra_precision_step")).get("transformer"));
  byte[] original=entry(args[1],"net/yiran/rebalancing/core/mixins/AttributeHelperMixin");var before=read(original);var after=transform.apply(read(original));
  for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);require(!Arrays.equals(bytes(before),bytes(after)),"No precision migration");require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");
  var api=read(entry(args[2],"se/mickelus/tetra/properties/AttributeHelper"));String descriptor="(Lnet/minecraft/world/entity/ai/attributes/Attribute;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;";
  var round=api.methods.stream().filter(m->m.name.equals("round")&&m.desc.equals(descriptor)).findFirst().orElseThrow();int stores=0,divide=0,multiply=0,rounds=0,steps=0;
  for(var x=round.instructions.getFirst();x!=null;x=x.getNext()){
   if(x instanceof VarInsnNode v&&v.getOpcode()==Opcodes.DSTORE){require(v.var==2,"Native rounding local moved");stores++;}
   if(x.getOpcode()==Opcodes.DDIV)divide++;if(x.getOpcode()==Opcodes.DMUL)multiply++;
   if(x instanceof MethodInsnNode c){if(c.owner.equals(api.name)&&c.name.equals("getRounding")){require(c.desc.equals("(Lnet/minecraft/world/entity/ai/attributes/Attribute;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)D"),"Rounding API changed");steps++;}if(c.owner.equals("java/lang/Math")&&c.name.equals("round"))rounds++;}
  }
  require(stores==1&&divide==1&&multiply==1&&rounds==1&&steps==1,"Native rounding pipeline changed");
  var m=handler(after);var a=m.visibleAnnotations.stream().filter(v->v.desc.endsWith("/ModifyVariable;")).findFirst().orElseThrow();require(get(a,"name")==null&&Integer.valueOf(2).equals(get(a,"index"))&&Integer.valueOf(1).equals(get(a,"require")),"Wrong/optional local selector");
  var oldValue=projected(handler(before));var newValue=projected(m);
  for(double input:new double[]{-1000,-1,0,0.001,1,1000,Double.NaN,Double.POSITIVE_INFINITY}){double factor=(double)oldValue.invoke(null,input),step=(double)newValue.invoke(null,input);require(factor==1000&&Double.doubleToLongBits(step)==Double.doubleToLongBits(1.0/factor),"Original precision factor not converted to native step");}
  int removed=0;for(var x=m.instructions.getFirst();x!=null;){var next=x.getNext();if(x.getOpcode()==Opcodes.DCONST_1||x.getOpcode()==Opcodes.DDIV){m.instructions.remove(x);removed++;}x=next;}
  require(removed==2,"Unexpected body change");m.maxStack=handler(before).maxStack;m.visibleAnnotations=handler(before).visibleAnnotations;
  require(Arrays.equals(bytes(before),bytes(after)),"Other rebalance handlers/native code changed");System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled transformation changed class");System.setProperty(flag,"true");
  var unknown=read(original);for(var x=handler(unknown).instructions.getFirst();x!=null;x=x.getNext())if(x instanceof LdcInsnNode c)c.cst=2000d;require(Arrays.equals(bytes(unknown),bytes(transform.apply(unknown))),"Unreviewed precision policy changed");
  System.out.println("PASS: original rebalance precision1000 converted to current native0.001step; original handler projections verify reciprocal units including negative/NaN inputs; exact native STORE2/rounding pipeline, frames/idempotence/disabled/unsupported controls pass. Undoing only selector and2 arithmetic instructions restores entire original addon class; all other rebalance handlers retained.");
 }
}
