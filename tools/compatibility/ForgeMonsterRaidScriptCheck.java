package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeMonsterRaidScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var d=(Bindings)defs.values().iterator().next();Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("net/redreaper/monsterspellbooks/mixins/entity/AddCustomRaidMemberMixin.class")).readAllBytes();}
  var before=read(original);var after=transform.apply(read(original));require(after.fields.stream().noneMatch(f->f.name.equals("$VALUES")),"Mutable compiler-array shadow retained");require(after.methods.stream().noneMatch(m->m.name.equals("newRaidMember")),"Manual enum constructor retained");
  var handler=after.methods.stream().filter(m->m.name.equals("takesapillage$addCustomRaidMembers")).findFirst().orElseThrow();int calls=0;for(var op:handler.instructions.toArray())if(op instanceof MethodInsnNode call){require(call.owner.equals("com/blueeyespark/schoolequipment/compat/MonsterRaidCompatibility")&&call.name.equals("register")&&call.desc.equals("()V"),"Unexpected replacement operation");calls++;}require(calls==1,"Native registration hook missing");
  for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);byte[] once=bytes(after);require(Arrays.equals(once,bytes(transform.apply(after))),"Non-idempotent raid adapter");
  var negative=read(original);negative.fields.stream().filter(f->f.name.equals("$VALUES")).findFirst().orElseThrow().name="futureValues";byte[] unchanged=bytes(negative);require(Arrays.equals(unchanged,bytes(transform.apply(negative))),"Unreviewed field layout changed");
  System.out.println("PASS: original Monster raid mixin uses owned Forge-registration hook; mutable shadow and manual invoker removed, frames/idempotence/layout rejection verified. Live enum registration is a separate runtime check.");
 }
}
