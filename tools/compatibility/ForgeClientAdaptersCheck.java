package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.*;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Production engine, exact optional-provider bytes and negative shape controls. */
public final class ForgeClientAdaptersCheck {
    static ClassNode read(byte[] data){var n=new ClassNode();new ClassReader(data).accept(n,0);return n;}
    static byte[] bytes(ClassNode node){var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(w);return w.toByteArray();}
    public static void main(String[] args)throws Exception {
        var constructor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();constructor.setAccessible(true);constructor.newInstance();
        ScriptEngine engine=NashornFactory.createEngine();try(var r=Files.newBufferedReader(Path.of(args[0]))){engine.eval(r);}
        Bindings definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");int classes=0,methods=0;
        for(Object entry:definitions.values()) {
            Bindings config=(Bindings)entry,target=(Bindings)config.get("target");String name=(String)target.get("name");byte[] original=null;
            for(int i=2;i<args.length;i++)try(var jar=new JarFile(args[i])){var file=jar.getJarEntry(name.replace('.','/')+".class");if(file!=null)original=jar.getInputStream(file).readAllBytes();}
            if(original==null)throw new IllegalStateException("Missing provider "+name);
            Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)config.get("transformer"));
            ClassNode changed=transform.apply(read(original));byte[] converted=bytes(changed);
            if(Arrays.equals(bytes(read(original)),converted))throw new IllegalStateException("Expected adapter did not apply "+name);
            if(!Arrays.equals(converted,bytes(transform.apply(changed))))throw new IllegalStateException("Non-idempotent adapter "+name);
            ClassNode checked=read(converted);
            for(MethodNode method:checked.methods)if((method.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(checked.name,method);methods++;}
            boolean interpreter=name.endsWith("$1")||name.endsWith("$2");
            if(interpreter&&(!checked.interfaces.contains("mezz/jei/api/ingredients/subtypes/IIngredientSubtypeInterpreter")||checked.methods.stream().noneMatch(m->m.name.equals("apply"))))throw new IllegalStateException("Legacy subtype contract absent");
            ClassNode unsupported=read(original);
            for(MethodNode method:unsupported.methods){
                if(interpreter&&method.name.equals("getLegacyStringSubtypeInfo"))method.name="unsupportedShape";
                for(var insn=method.instructions.getFirst();insn!=null;insn=insn.getNext()){
                    if(!interpreter&&name.contains("BookbinderJei")&&insn instanceof MethodInsnNode call)call.desc=call.desc.replace("ISubtypeInterpreter","UnsupportedSubtype");
                    if(name.contains("OptionalClients")&&insn instanceof FieldInsnNode field&&field.name.equals("CATACLYSM_COMPAT_LATEST"))field.name="UNSUPPORTED_FLAG";
                    if(name.contains("OsmiumsMagic")&&insn instanceof MethodInsnNode call&&call.owner.endsWith("/SimpleAttributeCurio")&&call.name.equals("<init>"))call.desc=call.desc.replace(")V","Ljava/lang/Object;)V");
                    if(name.contains("DynamicRecipeGenerator")&&insn instanceof MethodInsnNode call&&call.owner.endsWith("/RecipeManager")&&call.desc.equals("(Ljava/lang/Iterable;)V"))call.desc="(Ljava/lang/Object;)V";
                }
            }
            byte[] control=bytes(unsupported);if(!Arrays.equals(control,bytes(transform.apply(unsupported))))throw new IllegalStateException("Unsupported shape was modified "+name);
            Path output=Path.of(args[1]).resolve(name.replace('.','/')+".class");Files.createDirectories(output.getParent());Files.write(output,converted);classes++;
        }
        if(classes!=6)throw new IllegalStateException("Incomplete optional provider coverage");
        System.out.println("PASS provider adapters: "+classes+" original classes, "+methods+" method/frame analyses, 6 negative controls and idempotence; no provider archive changed.");
    }
}
