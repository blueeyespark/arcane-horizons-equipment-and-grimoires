package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Exercise the shared native API extension in real Forge sandbox engines. */
public final class ForgeInkConstructorCheck {
    static final String OWNER="io/redspace/ironsspellbooks/item/InkItem";
    static final String NEW="(Lio/redspace/ironsspellbooks/api/spells/SpellRarity;Ljava/util/function/Supplier;Lnet/minecraft/world/item/Item$Properties;)V";
    static ClassNode read(byte[] raw){ClassNode n=new ClassNode();new ClassReader(raw).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();}
    static boolean modern(ClassNode n){return n.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals(NEW));}
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")){
            var c=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();c.setAccessible(true);c.newInstance();
        }
        ScriptEngine engine=NashornFactory.createEngine();
        try(var input=Files.newBufferedReader(Path.of(args[0]))){engine.eval(input);}
        Bindings definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        if(definitions.size()!=1)throw new IllegalStateException("Unexpected targets");
        Bindings definition=(Bindings)definitions.values().iterator().next();
        Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)definition.get("transformer"));
        int extensions=0,unchanged=0,analyses=0,controls=0;
        for(int i=2;i<args.length;i++) {
            byte[] raw;try(JarFile jar=new JarFile(args[i])){raw=jar.getInputStream(jar.getJarEntry(OWNER+".class")).readAllBytes();}
            ClassNode before=read(raw);byte[] canonical=bytes(before);
            boolean shouldExtend=!modern(before)&&before.fields.stream().anyMatch(f->f.name.equals("fluid"));
            ClassNode after=transform.apply(before);byte[] output=bytes(after);
            if(shouldExtend){
                if(!modern(after))throw new IllegalStateException("Native fluid-ink overload missing: "+args[i]);
                ClassNode retained=read(output);retained.methods.removeIf(m->m.name.equals("<init>")&&m.desc.equals(NEW));
                if(!Arrays.equals(canonical,bytes(retained)))throw new IllegalStateException("Existing native code changed");
                ClassNode layout=read(raw);layout.fields.stream().filter(f->f.name.equals("fluid")).findFirst().orElseThrow().name="futureFluid";
                byte[] control=bytes(layout);if(!Arrays.equals(control,bytes(transform.apply(layout))))throw new IllegalStateException("Unknown field layout modified");
                controls++;
                ClassNode ctor=read(raw);MethodNode old=ctor.methods.stream().filter(m->m.name.equals("<init>")).findFirst().orElseThrow();
                for(AbstractInsnNode insn:old.instructions)if(insn instanceof VarInsnNode load&&load.var==2){load.var=1;break;}
                control=bytes(ctor);if(!Arrays.equals(control,bytes(transform.apply(ctor))))throw new IllegalStateException("Unknown constructor modified");
                controls++;extensions++;
            }else{if(!Arrays.equals(canonical,output))throw new IllegalStateException("Native or historical implementation modified");unchanged++;}
            if(!Arrays.equals(output,bytes(transform.apply(after))))throw new IllegalStateException("Non-idempotent extension");
            ClassNode checked=read(output);
            for(MethodNode method:checked.methods)if((method.access&(Opcodes.ACC_NATIVE|Opcodes.ACC_ABSTRACT))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(OWNER,method);analyses++;}
            Path target=Path.of(args[1]).resolve(Path.of(args[i]).getFileName()+".class");Files.createDirectories(target.getParent());Files.write(target,output);
        }
        if(extensions!=2||unchanged!=3||controls!=4)throw new IllegalStateException("Incomplete native-version controls");
        System.out.println("PASS ink API script: two native fluid-ink extensions, three unchanged native variants, "+analyses+" method analyses and four fail-closed controls; original code preserved and idempotent.");
    }
}
