package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.*;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public final class ForgeTetraModelScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
 public static void main(String[] args)throws Exception{
  byte[] original;try(var z=new JarFile(args[1])){original=z.getInputStream(z.getJarEntry("se/mickelus/tetra/module/model/ModuleModelRegistry$Deserializer.class")).readAllBytes();}
  String flag="arcanehorizons.compat.tetra.model_schema617";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("tetra_legacy_model_schema")).get("transformer"));
  var before=read(original);var after=transform.apply(read(original));for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);require(!Arrays.equals(bytes(before),bytes(after)),"No schema boundary hook");require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");int changes=0;
  for(int i=0;i<after.methods.size();i++){var a=after.methods.get(i);var b=before.methods.get(i);int delta=a.instructions.size()-b.instructions.size();if(delta!=0){require(delta==3&&a.name.equals("deserialize")&&a.desc.endsWith("Lse/mickelus/tetra/module/model/IModuleModel;"),"Wrong deserialize boundary");require(a.instructions.getFirst() instanceof VarInsnNode v&&v.var==1,"Wrong JSON slot");require(a.instructions.getFirst().getNext() instanceof MethodInsnNode c&&c.owner.equals("com/blueeyespark/schoolequipment/compat/TetraLegacyModelSchema")&&c.name.equals("upgrade"),"Wrong schema helper");for(int k=0;k<3;k++)a.instructions.remove(a.instructions.getFirst());a.maxStack=b.maxStack;changes++;}}
  require(changes==1&&Arrays.equals(bytes(before),bytes(after)),"Native field parsing/registry dispatch/unknown-model errors changed");System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled schema adapter changed class");System.setProperty(flag,"true");var unsupported=read(original);unsupported.methods.stream().filter(m->m.name.equals("deserialize")).forEach(m->m.name="unreviewed");require(Arrays.equals(bytes(unsupported),bytes(transform.apply(unsupported))),"Unsupported boundary changed");
  System.out.println("PASS: exact native JSON ingress only; original model registry/field parsing/unknown-type error bodies byte-identical after undoing3 instructions; frames/idempotence/disabled/unsupported controls pass.");
 }
}
