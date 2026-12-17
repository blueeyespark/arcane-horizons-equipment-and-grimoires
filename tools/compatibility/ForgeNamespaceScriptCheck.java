package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeNamespaceScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");int checked=0;
  for(var obj:defs.values()){
   var d=(Bindings)obj;String name=(String)((Bindings)d.get("target")).get("name");byte[] original=null;
   for(int i=1;i<args.length;i++)try(var z=new JarFile(args[i])){var f=z.getJarEntry(name.replace('.','/')+".class");if(f!=null)original=z.getInputStream(f).readAllBytes();}
   require(original!=null,"Missing "+name);Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));
   for(String flag:List.of("arcanehorizons.compat.gaia.coral72","arcanehorizons.compat.safefall.starfall3164")){System.setProperty("coremod."+flag,flag);System.setProperty(flag,"false");}
   require(Arrays.equals(bytes(read(original)),bytes(transform.apply(read(original)))),"Absent API changed original");
   for(String flag:List.of("arcanehorizons.compat.gaia.coral72","arcanehorizons.compat.safefall.starfall3164"))System.setProperty(flag,"true");
   var after=transform.apply(read(original));byte[] once=bytes(after);require(!Arrays.equals(bytes(read(original)),once),"No namespace correction");
   String text=new String(once,java.nio.charset.StandardCharsets.ISO_8859_1);require(!text.contains("traveloptics/api/init/")&&!text.contains("traveloptics.api.init.")&&!text.contains("ClientboundFieryExplosionParticles"),"Obsolete reference remains");
   for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
   require(Arrays.equals(once,bytes(transform.apply(after))),"Not idempotent");checked++;
  }
  require(checked==7,"Incomplete target coverage");System.out.println("PASS: seven original namespace callers, absent-API identity, descriptor/frame/annotation references, ASM verification and idempotence.");
 }
}
