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
   for(String flag:List.of("arcanehorizons.compat.gaia.coral72","arcanehorizons.compat.safefall.starfall3164","arcanehorizons.compat.tetra.crossbow617")){System.setProperty("coremod."+flag,flag);System.setProperty(flag,"false");}
   require(Arrays.equals(bytes(read(original)),bytes(transform.apply(read(original)))),"Absent API changed original");
   for(String flag:List.of("arcanehorizons.compat.gaia.coral72","arcanehorizons.compat.safefall.starfall3164","arcanehorizons.compat.tetra.crossbow617"))System.setProperty(flag,"true");
   var after=transform.apply(read(original));byte[] once=bytes(after);require(!Arrays.equals(bytes(read(original)),once),"No namespace correction");
   String text=new String(once,java.nio.charset.StandardCharsets.ISO_8859_1);require(!text.contains("traveloptics/api/init/")&&!text.contains("traveloptics.api.init.")&&!text.contains("ClientboundFieryExplosionParticles"),"Obsolete reference remains");
   for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
   require(Arrays.equals(once,bytes(transform.apply(after))),"Not idempotent");checked++;
   if(name.startsWith("com.inolia_zaicek.tetra_spell_book.")){
    String oldOwner="se/mickelus/tetra/items/modular/impl/crossbow/ModularCrossbowItem",newOwner=oldOwner+"Impl";
    ClassNode nativeApi=null;for(int i=1;i<args.length;i++)try(var z=new JarFile(args[i])){var f=z.getJarEntry(newOwner+".class");if(f!=null)nativeApi=read(z.getInputStream(f).readAllBytes());}
    require(nativeApi!=null,"Missing current native crossbow API");int corrections=0;
    for(var m:after.methods)for(var x=m.instructions.getFirst();x!=null;x=x.getNext()){
     if(x instanceof MethodInsnNode c&&c.owner.equals(newOwner)){require(c.name.equals("getProjectileVelocity")&&c.desc.equals("(DF)F")&&c.getOpcode()==Opcodes.INVOKESTATIC,"Unexpected migrated method");require(nativeApi.methods.stream().anyMatch(v->v.name.equals(c.name)&&v.desc.equals(c.desc)&&(v.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC)),"Current native velocity API missing");c.owner=oldOwner;corrections++;}
     if(x instanceof FieldInsnNode c&&c.owner.equals(newOwner)){require(c.name.equals("instance")&&c.desc.equals("L"+newOwner+";")&&c.getOpcode()==Opcodes.GETSTATIC,"Unexpected migrated field");require(nativeApi.fields.stream().anyMatch(v->v.name.equals(c.name)&&v.desc.equals(c.desc)&&(v.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC)),"Current native singleton missing");c.owner=oldOwner;c.desc="L"+oldOwner+";";corrections++;}
    }
    require(corrections==(name.endsWith("ModularArsSpellCrossBow")?2:1),"Incomplete reviewed Tetra reference coverage");require(Arrays.equals(bytes(read(original)),bytes(after)),"Tetra native addon policy/body changed outside exact API references");
   }
  }
  require(checked==10,"Incomplete target coverage");System.out.println("PASS: ten original namespace callers, absent-API identity, descriptor/frame/annotation references, ASM verification and idempotence. Tetra callers use verified current native singleton/velocity signatures; undoing only those references restores complete original class bytes.");
 }
}
