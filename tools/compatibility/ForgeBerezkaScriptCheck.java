package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Verify both original Berezka classes through the real Forge sandbox. */
public final class ForgeBerezkaScriptCheck {
    static final String H="com/blueeyespark/schoolequipment/compat/BerezkaIronWorldgenCompatibility";
    static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")){var c=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();c.setAccessible(true);c.newInstance();}
        ScriptEngine engine=NashornFactory.createEngine();try(var input=Files.newBufferedReader(Path.of(args[0]))){engine.eval(input);}
        var definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");if(definitions.size()!=2)throw new AssertionError("Targets");
        int tested=0,controls=0,analyses=0;
        for(String label:new String[]{"config","loader"}){
            byte[] raw=Files.readAllBytes(Path.of(args[1]).resolve(label+".class"));var original=read(raw);Function<ClassNode,ClassNode> patch=null;
            for(Object value:definitions.values()){var definition=(Bindings)value;if(((Bindings)definition.get("target")).get("name").equals(original.name.replace('/','.')))patch=NashornFactory.getFunction((Bindings)definition.get("transformer"));}
            if(patch==null)throw new AssertionError("Missing target");
            var changed=patch.apply(read(raw));byte[] once=bytes(changed);int calls=0;
            for(var method:changed.methods)for(var insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals(H)){
                String owner=label.equals("config")?"org/berezka/berezka_api/API":"net/minecraft/resources/ResourceLocation";
                String name=label.equals("config")?"registerResourcePackData":call.name.equals("resourceLocation")?"fromNamespaceAndPath":"parse";
                method.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,owner,name,call.desc,false));calls++;
            }
            if(calls!=(label.equals("config")?4:2)||!Arrays.equals(bytes(original),bytes(changed)))throw new AssertionError("Unrelated original implementation changed: "+label);
            changed=read(once);if(!Arrays.equals(once,bytes(patch.apply(changed))))throw new AssertionError("Idempotence");
            for(var method:changed.methods)if((method.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(changed.name,method);analyses++;}
            var future=read(raw);future.methods.stream().filter(m->m.name.equals(label.equals("config")?"registerStructures":"createResourceLocation")).findFirst().orElseThrow().name+="_future";
            byte[] control=bytes(future);if(!Arrays.equals(control,bytes(patch.apply(future))))throw new AssertionError("Unknown signature changed");controls++;
            Files.write(Path.of(args[2]).resolve(label+".class"),once);tested++;
        }
        System.out.println("PASS Berezka scripts: "+tested+" original classes, six reviewed call sites; all other instructions preserved; "+analyses+" method analyses; "+controls+" unsupported-signature controls and idempotence.");
    }
}
