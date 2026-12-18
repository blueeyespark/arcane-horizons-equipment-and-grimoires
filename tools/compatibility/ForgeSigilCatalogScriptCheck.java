package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
import com.blueeyespark.schoolequipment.compat.SigilCatalogCompatibility;
public class ForgeSigilCatalogScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception {
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var d=(Bindings)defs.get("sigil_school_snapshot");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/myday/sigilcast/spell/SpellCatalog.class")).readAllBytes();}
  var before=read(original);var after=transform.apply(read(original));int changes=0;
  for(var m:after.methods){new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);for(var x:m.instructions)if(x instanceof MethodInsnNode call&&call.name.equals("schoolSnapshot")){changes++;call.owner="java/util/Map";call.name="copyOf";call.itf=true;}}
  require(changes==1&&Arrays.equals(bytes(before),bytes(after)),"Other catalog instructions changed");
  var once=transform.apply(read(original));require(Arrays.equals(bytes(once),bytes(transform.apply(once))),"Not idempotent");
  var rd=(Bindings)defs.get("sigil_rune_capacity");Function<ClassNode,ClassNode> capacity=NashornFactory.getFunction((Bindings)rd.get("transformer"));byte[] runeOriginal;
  try(var z=new JarFile(args[1])){runeOriginal=z.getInputStream(z.getJarEntry("com/myday/sigilcast/core/RuneCodex.class")).readAllBytes();}
  var rune=capacity.apply(read(runeOriginal));int hooks=0;for(var m:rune.methods){new Analyzer<BasicValue>(new BasicVerifier()).analyze(rune.name,m);for(var x=m.instructions.getFirst();x!=null;){var next=x.getNext();if(x instanceof MethodInsnNode call&&call.owner.equals("com/blueeyespark/schoolequipment/compat/SigilRuneCapacity")){require(call.name.equals("ensure")&&x.getPrevious().getOpcode()==Opcodes.ALOAD&&x.getNext().getOpcode()==Opcodes.CHECKCAST,"Wrong capacity hook");next=x.getNext().getNext();m.instructions.remove(x.getPrevious());m.instructions.remove(x.getNext());m.instructions.remove(x);hooks++;}x=next;}}
  require(hooks==1&&Arrays.equals(bytes(read(runeOriginal)),bytes(rune)),"Other native rune allocation instructions changed");var added=capacity.apply(read(runeOriginal));require(Arrays.equals(bytes(added),bytes(capacity.apply(added))),"Capacity hook not idempotent");
  var input=new LinkedHashMap<String,String>();input.put("base:fire","FIRE");input.put("addon:wind",null);input.put("another:wind",null);var result=SigilCatalogCompatibility.schoolSnapshot(input);require(result.size()==3&&result.containsKey("addon:wind")&&result.get("another:wind")==null&&result.get("base:fire").equals("FIRE"),"Schools lost or falsely classified");input.clear();require(result.size()==3,"Snapshot aliases mutable input");boolean immutable=false;try{result.put("bad","FIRE");}catch(UnsupportedOperationException e){immutable=true;}require(immutable,"Snapshot is mutable");
  System.out.println("PASS: original SigilCast catalog unchanged except school snapshot call; frames/idempotence verified, distinct unknown-school spell IDs retained, immutable detached snapshot tested.");
 }
}
