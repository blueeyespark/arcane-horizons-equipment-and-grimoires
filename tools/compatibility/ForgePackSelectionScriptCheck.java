package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgePackSelectionScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean v,String m){if(!v)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/dhaseal/dac_epicfied/event/CommonEvents.class")).readAllBytes();}
  String flag="arcanehorizons.compat.dac.selection";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("dac_replacement_selection")).get("transformer"));
  var before=read(original);var after=transform.apply(read(original));for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
  require(!Arrays.equals(bytes(before),bytes(after)),"No policy boundary");require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");int changes=0;
  for(int i=0;i<after.methods.size();i++){
   var a=after.methods.get(i);var b=before.methods.get(i);if(a.instructions.size()==b.instructions.size())continue;
   require(a.name.equals("onJoin")&&a.instructions.size()-b.instructions.size()==3,"Wrong native method changed");
   AbstractInsnNode hook=null;for(var x:a.instructions)if(x instanceof MethodInsnNode c&&c.owner.equals("com/blueeyespark/schoolequipment/policy/PackControlPolicy"))hook=x;
   require(hook!=null&&hook.getPrevious() instanceof VarInsnNode v&&v.var==4,"Wrong original registry ID slot");
   require(hook.getNext() instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.IFNE,"Wrong native return branch");
   var start=hook.getPrevious();for(int k=0;k<3;k++){var next=start.getNext();a.instructions.remove(start);start=next;}
   changes++;
  }
  require(changes==1&&Arrays.equals(bytes(before),bytes(after)),"Original entity initialization, replacement body or other handlers changed");
  System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled adapter changed native class");
  System.setProperty(flag,"true");var unknown=read(original);unknown.methods.stream().filter(m->m.name.equals("onJoin")).forEach(m->m.name="unreviewed");require(Arrays.equals(bytes(unknown),bytes(transform.apply(unknown))),"Unknown boundary changed");
  System.out.println("PASS: exact original DAC replacement boundary, byte-identical native bodies after undo, valid frames, idempotence, disabled and unknown fallback.");
 }
}
