package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgeSafeKeyPollScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean v,String m){if(!v)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");int classes=0,calls=0;
  for(var key:defs.keySet()){
   var definition=(Bindings)defs.get(key);var target=(Bindings)definition.get("target");String name=target.get("name").toString();byte[] original=null;
   for(int i=1;i<args.length;i++)try(var z=new JarFile(args[i])){var entry=z.getJarEntry(name.replace('.','/')+".class");if(entry!=null){original=z.getInputStream(entry).readAllBytes();break;}}
   require(original!=null,"Missing original "+name);String flag="arcanehorizons.compat.keypoll."+name;System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
   Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)definition.get("transformer"));var before=read(original);var after=transform.apply(read(original));
   for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
   require(!Arrays.equals(bytes(before),bytes(after)),"No native polling hook "+name);require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");
   for(var m:after.methods)for(var x:m.instructions)if(x instanceof MethodInsnNode c&&c.owner.equals("com/blueeyespark/schoolequipment/client/compat/SafeKeyboardPoll")){require(c.name.equals("getKey")&&c.desc.equals("(JI)I"),"Wrong boundary");c.owner="org/lwjgl/glfw/GLFW";c.name="glfwGetKey";calls++;}
   require(Arrays.equals(bytes(before),bytes(after)),"Changed key assignments, mouse handling or original polling body "+name);
   System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled adapter changed class");classes++;
  }
  require(classes==16&&calls>=16,"Incomplete polling coverage");
  for(int code:new int[]{-1,-2,0,31,349,Integer.MIN_VALUE,Integer.MAX_VALUE})require(com.blueeyespark.schoolequipment.client.compat.SafeKeyboardPoll.getKey(0,code)==0,"Invalid key reached native GLFW");
  for(int code:new int[]{32,65,256,348})require(com.blueeyespark.schoolequipment.client.compat.SafeKeyboardPoll.validKeyboardCode(code),"Valid key blocked");
  System.out.println("PASS: "+classes+" exact native classes / "+calls+" polling sites; original bodies restored byte-exact; invalid codes released without GLFW; valid codes, frames, disabled and idempotence checks pass.");
 }
}
