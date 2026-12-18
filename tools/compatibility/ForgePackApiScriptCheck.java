package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgePackApiScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String message){if(!b)throw new IllegalStateException(message);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");int checked=0;
  for(var obj:defs.values()){
   var d=(Bindings)obj;String target=(String)((Bindings)d.get("target")).get("name"),entry=target.replace('.','/')+".class";byte[] original=null;
   for(int i=1;i<args.length;i++)try(var z=new JarFile(args[i])){var f=z.getJarEntry(entry);if(f!=null)original=z.getInputStream(f).readAllBytes();}
   require(original!=null,"Missing original "+target);Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
   String flag="arcanehorizons.compat."+(target.contains("atlas")?"atlas.legacycurio":target.contains("safefall")?"safefall.starfall3164":target.contains("AbstractSpellImbued")?"esoteric.restrictions":"eclipse.apoli");System.setProperty("coremod."+flag,flag);System.setProperty(flag,"false");
   require(Arrays.equals(bytes(read(original)),bytes(transform.apply(read(original)))),"Absent companion changed original");System.setProperty(flag,"true");
   var after=transform.apply(read(original));require(!Arrays.equals(bytes(read(original)),bytes(after)),"Original was not adapted");
   if(target.contains("atlas")){require(after.superName.equals("com/blueeyespark/schoolequipment/compat/LegacyAttributeCurio"),"Wrong superclass");}
   else if(target.contains("safefall")){require(after.methods.stream().anyMatch(m->m.name.equals("ah$safefallTagComet")&&m.desc.equals("(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/entity/Entity;")),"Missing tag adapter");require(after.methods.stream().noneMatch(m->m.name.equals("shootComet")),"Obsolete overwrite retained");}
   else if(target.contains("AbstractSpellImbued")){require(after.invisibleAnnotations.stream().anyMatch(a->a.values!=null&&a.values.contains(1100)),"Priority was not composed");}
   else {var indices=new TreeSet<Integer>();for(var m:after.methods)if(m.visibleAnnotations!=null)for(var a:m.visibleAnnotations)if(a.desc.endsWith("/ModifyArg;"))for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals("index")){require(a.values.get(i+1) instanceof Integer,"Non-integer render index");indices.add((Integer)a.values.get(i+1));}require(indices.equals(new TreeSet<>(target.contains("DoorsGween")?List.of(5,7):List.of(5,6,7,8))),"RGBA channel shift invalid");}
   for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
   byte[] once=bytes(after);require(Arrays.equals(once,bytes(transform.apply(after))),"Not idempotent");
   checked++;
  }
  require(checked==5,"Incomplete coverage");System.out.println("PASS: original Atlas/Eclipse/SafeFall classes; companion-absent identity, correct owner/constructor references, integer RGBA indices, ASM verification and idempotence.");
 }
}
