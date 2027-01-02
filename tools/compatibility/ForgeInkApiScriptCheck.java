package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeInkApiScriptCheck {
 static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args)throws Exception{
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var d=(Bindings)defs.values().iterator().next();Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)d.get("transformer"));int checked=0;
  for(int input=1;input<args.length;input++)try(var z=new JarFile(args[input])){
   byte[] original=z.getInputStream(z.getJarEntry("io/redspace/ironsspellbooks/item/InkItem.class")).readAllBytes();var before=read(original);var after=transform.apply(read(original));require(after.methods.size()==before.methods.size()+1,"Expected one constructor extension");
   MethodNode added=after.methods.get(after.methods.size()-1);require(added.name.equals("<init>"),"Not a constructor");for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
   byte[] once=bytes(after);require(Arrays.equals(once,bytes(transform.apply(after))),"Non-idempotent constructor adapter");after.methods.remove(after.methods.size()-1);require(Arrays.equals(bytes(before),bytes(after)),"Original native methods changed");
   var negative=read(original);negative.fields.stream().filter(f->f.name.equals("fluid")).findFirst().orElseThrow().name="futureFluidLayout";byte[] unchanged=bytes(negative);require(Arrays.equals(unchanged,bytes(transform.apply(negative))),"Unreviewed native layout transformed");checked++;
  }
  System.out.println("PASS: "+checked+" native Ink API inputs; original methods retained, constructor frames verified, idempotence and unsupported-layout controls.");
 }
}
