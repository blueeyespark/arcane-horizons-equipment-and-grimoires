package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgeTempoManaScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("com/cappleapple/temponottime/mixin/MagicDataMixin.class")).readAllBytes();}
  String flag="arcanehorizons.compat.tempo.removed_mana_read";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
  Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("tempo_removed_mana_read")).get("transformer"));
  var before=read(original);var after=transform.apply(read(original));require(!Arrays.equals(bytes(before),bytes(after)),"No mana lifecycle guard");
  for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
  require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");
  if(args.length>2){var out=Path.of(args[2]);Files.createDirectories(out);var p=read(bytes(after));p.access&=~Opcodes.ACC_ABSTRACT;Files.write(out.resolve("TempoManaGuarded.class"),bytes(p));p=read(original);p.access&=~Opcodes.ACC_ABSTRACT;Files.write(out.resolve("TempoManaOriginal.class"),bytes(p));}
  var m=after.methods.stream().filter(x->x.name.equals("temponottime$reportAvailableCastingReserve")).findFirst().orElseThrow();
  var a=m.instructions.getFirst();var f=(FieldInsnNode)a.getNext();var c=(MethodInsnNode)f.getNext();var j=(JumpInsnNode)c.getNext();var label=j.label;var frame=label.getNext();var ret=frame.getNext();
  require(a.getOpcode()==Opcodes.ALOAD&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals(after.name)&&f.name.equals("serverPlayer")&&f.desc.equals("Lnet/minecraft/server/level/ServerPlayer;"),"Wrong player source");
  require(c.owner.equals("com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle")&&c.name.equals("removedPlayer")&&j.getOpcode()==Opcodes.IFNE&&ret.getOpcode()==Opcodes.RETURN&&ret.getNext()==null,"Wrong removed-player return");
  for(var x:List.of(a,f,c,j,label,frame,ret))m.instructions.remove(x);
  require(Arrays.equals(bytes(before),bytes(after)),"Live reserve hook, cancellation, reentrancy cleanup or annotations changed");
  System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled adapter changed source");
  System.setProperty(flag,"true");var unknown=read(original);unknown.methods.stream().filter(x->x.name.equals(m.name)).findFirst().orElseThrow().name="unknownLayout";var untouched=bytes(unknown);require(Arrays.equals(untouched,bytes(transform.apply(unknown))),"Unknown hook changed");
  System.out.println("PASS: exact native Tempo mana mixin guard; live reserve callback, original getter fallback, reentrancy cleanup and annotations byte-exact after undo; frames/idempotence/disabled/unknown checks pass.");
 }
}
