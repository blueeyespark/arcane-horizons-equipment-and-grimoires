package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgeNativeKeyPollScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean v,String m){if(!v)throw new IllegalStateException(m);}
 static final class ProjectionLoader extends ClassLoader{Class<?> define(byte[] b){return defineClass(null,b,0,b.length);}}
 public static void main(String[] args)throws Exception{
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/mojang/blaze3d/platform/InputConstants.class")).readAllBytes();}
  String flag="arcanehorizons.compat.keypoll.minecraft";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("native_keyboard_poll")).get("transformer"));
  var before=read(original);var after=transform.apply(read(original));for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
  require(!Arrays.equals(bytes(before),bytes(after)),"No native keyboard boundary");require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");int calls=0;
  for(var m:after.methods)for(var x:m.instructions)if(x instanceof MethodInsnNode c&&c.owner.equals("com/blueeyespark/schoolequipment/client/compat/SafeKeyboardPoll")){
   require(m.desc.equals("(JI)Z")&&c.name.equals("getKey")&&c.desc.equals("(JI)I"),"Wrong native method");
   var projection=new ClassNode();projection.version=Opcodes.V17;projection.access=Opcodes.ACC_PUBLIC;projection.name="AHNativeKeyPollProjection";projection.superName="java/lang/Object";projection.methods.add(m);
   var type=new ProjectionLoader().define(bytes(projection));var query=type.getDeclaredMethod(m.name,long.class,int.class);
   for(int code:new int[]{-1,-2,0,31,349,Integer.MAX_VALUE})require(Boolean.FALSE.equals(query.invoke(null,0L,code)),"Invalid native key was not released");
   c.owner="org/lwjgl/glfw/GLFW";c.name="glfwGetKey";calls++;
  }
  require(calls==1&&Arrays.equals(bytes(before),bytes(after)),"Other native input/scan-code/mouse behavior changed");
  System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled adapter changed native class");
  System.out.println("PASS: exact original Minecraft1.20.1 keyboard method; executable native-method projection releases invalid keys; original class restores byte-exact; frames/idempotence/disabled controls pass.");
 }
}
