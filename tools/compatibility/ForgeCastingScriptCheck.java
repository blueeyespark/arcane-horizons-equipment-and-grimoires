package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.*;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Exercise the actual production Nashorn sandbox, original addon bytes and frames. */
public final class ForgeCastingScriptCheck {
    private static byte[] bytes(ClassNode node) {
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static ClassNode read(byte[] data) {
        ClassNode node=new ClassNode();new ClassReader(data).accept(node,0);return node;
    }
    private static int wrappers(ClassNode node) {
        int count=0;
        for(MethodNode method:node.methods)for(List<AnnotationNode> list:Arrays.asList(method.visibleAnnotations,method.invisibleAnnotations))
            if(list!=null)for(AnnotationNode annotation:list)
                if(annotation.desc.equals("Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;"))count++;
        return count;
    }
    public static void main(String[] args)throws Exception {
        if(args.length<3)throw new IllegalArgumentException("script output-directory original-addon-jars...");
        if(Boolean.getBoolean("ah.script.nativeLauncher")) {
            var constructor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();
            constructor.setAccessible(true);constructor.newInstance();
        }
        ScriptEngine engine=NashornFactory.createEngine();
        try(var reader=Files.newBufferedReader(Path.of(args[0]))){engine.eval(reader);}
        Bindings definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        int classes=0,handlers=0,methods=0,negative=0;
        String selected=System.getProperty("ah.script.target");
        for(Object definition:definitions.values()) {
            Bindings config=(Bindings)definition,target=(Bindings)config.get("target");
            String name=(String)target.get("name"),entry=name.replace('.','/')+".class";
            if(selected!=null&&!selected.equals(name))continue;
            byte[] original=null;
            for(int i=2;i<args.length;i++)try(JarFile jar=new JarFile(args[i])) {
                var item=jar.getJarEntry(entry);if(item!=null)original=jar.getInputStream(item).readAllBytes();
            }
            if(original==null)throw new IllegalStateException("Missing original target "+entry);
            Function<ClassNode,ClassNode> transformer=NashornFactory.getFunction((Bindings)config.get("transformer"));
            ClassNode before=read(original),after=transformer.apply(before);
            int expected=Integer.getInteger("ah.script.handlers",name.endsWith("apprenticecodex.mixin.AbstractSpellMixin")||name.endsWith("RewindWorldTickMixin")?2:1);
            if(wrappers(after)!=expected)throw new IllegalStateException("Native script did not wrap expected handlers in "+name);
            // Round-trip the production frame representation before analysis.
            byte[] transformed=bytes(after);ClassNode roundTrip=read(transformed);
            for(MethodNode method:roundTrip.methods)if((method.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0) {
                new Analyzer<BasicValue>(new BasicVerifier()).analyze(roundTrip.name,method);methods++;
            }
            if(after.methods.size()!=read(original).methods.size()+expected)throw new IllegalStateException("Original method set changed");
            if(!Arrays.equals(transformed,bytes(transformer.apply(after))))throw new IllegalStateException("Transformation is not idempotent");
            ClassNode unsupported=read(original);boolean changed=false;
            // Change the last matching redirect: earlier planned handlers must not mutate.
            for(int m=unsupported.methods.size()-1;m>=0&&!changed;m--) {
                MethodNode method=unsupported.methods.get(m);
                for(List<AnnotationNode> list:Arrays.asList(method.visibleAnnotations,method.invisibleAnnotations))if(list!=null)
                    for(AnnotationNode annotation:list)if(annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")) {
                        // Only alter a reviewed handler, identified by its new helper.
                        String helper="ah$cooperative$"+method.name.replace('$','_');
                        if(after.methods.stream().noneMatch(x->x.name.equals(helper)))continue;
                        method.desc=method.desc.replace(")", "Ljava/lang/Object;)");changed=true;break;
                    }
            }
            if(!changed)throw new IllegalStateException("No reviewed handler available for negative control");
            byte[] control=bytes(unsupported);
            if(!Arrays.equals(control,bytes(transformer.apply(unsupported))))throw new IllegalStateException("Unsupported signature was partially mutated");
            Path output=Path.of(args[1]).resolve(entry);Files.createDirectories(output.getParent());Files.write(output,transformed);
            classes++;handlers+=expected;negative++;
        }
        if(classes!=(selected==null?10:1)||handlers!=(selected==null?12:Integer.getInteger("ah.script.handlers",1)))throw new IllegalStateException("Incomplete native caller coverage");
        System.out.println("PASS production Forge script: "+classes+" caller classes, "+handlers+" handlers, "+methods+" method analyses, "+negative+" unsupported-signature controls; idempotence and original methods preserved.");
    }
}
