package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Original wand bytecode, no replacement provider implementation. */
public final class ForgeMundoServerCheck {
    static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();}
    static MethodNode method(ClassNode n,String name){return n.methods.stream().filter(m->m.name.equals(name)).findFirst().orElseThrow();}
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")){
            var c=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();c.setAccessible(true);Object launcher=c.newInstance();
            var field=c.getDeclaringClass().getDeclaredField("nameMappingServiceHandler");field.setAccessible(true);Object mappings=field.get(launcher);
            var bind=mappings.getClass().getDeclaredMethod("bindNamingServices",String.class);bind.setAccessible(true);bind.invoke(mappings,"srg");
        }
        ScriptEngine e=NashornFactory.createEngine();try(var in=Files.newBufferedReader(Path.of(args[0]))){e.eval(in);}
        var defs=(Bindings)((Invocable)e).invokeFunction("initializeCoreMod");
        if(defs.size()!=1)throw new AssertionError("Unexpected targets");
        var d=(Bindings)defs.values().iterator().next();
        Function<ClassNode,ClassNode> patch=NashornFactory.getFunction((Bindings)d.get("transformer"));
        byte[] raw=Files.readAllBytes(Path.of(args[1]));var changed=patch.apply(read(raw));
        var tooltip=method(changed,"m_7373_");var originalTooltip=method(read(raw),"m_7373_");
        if(tooltip.visibleAnnotations==null||tooltip.visibleAnnotations.stream().filter(a->a.desc.equals("Lnet/minecraftforge/api/distmarker/OnlyIn;")).count()!=1)throw new AssertionError("Missing client side annotation");
        var annotation=tooltip.visibleAnnotations.stream().filter(a->a.desc.endsWith("/OnlyIn;")).findFirst().orElseThrow();
        if(!annotation.values.get(0).equals("value")||!Arrays.equals((String[])annotation.values.get(1),new String[]{"Lnet/minecraftforge/api/distmarker/Dist;","CLIENT"}))throw new AssertionError("Wrong side");
        tooltip.visibleAnnotations=originalTooltip.visibleAnnotations;
        // Everything except the reviewed input instruction must be byte-identical.
        var original=read(raw);var use=method(changed,"m_7203_");int repaired=0;
        for(var insn:use.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/world/entity/player/Player")&&call.name.equals("m_6144_")){
            if(!(call.getPrevious() instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=2)throw new AssertionError("Wrong player");
            use.instructions.remove(call.getPrevious());
            use.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/client/gui/screens/Screen","m_96638_","()Z",false));repaired++;
        }
        use.maxStack=method(original,"m_7203_").maxStack;
        if(repaired!=1||!Arrays.equals(bytes(original),bytes(changed)))throw new AssertionError("Unrelated implementation changed");
        changed=patch.apply(read(raw));byte[] once=bytes(changed);
        if(!Arrays.equals(once,bytes(patch.apply(changed))))throw new AssertionError("Not idempotent");
        int controls=0;
        for(String name:new String[]{"m_7373_","m_7203_"}){var future=read(raw);method(future,name).name+="_future";var before=bytes(future);if(!Arrays.equals(before,bytes(patch.apply(future))))throw new AssertionError("Unsupported shape modified");controls++;}
        for(var m:changed.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(changed.name,m);
        Files.write(Path.of(args[2]),once);
        System.out.println("PASS original Mundo wand: exact tooltip body, native CLIENT annotation, actual-player input, unrelated methods unchanged, idempotent, "+controls+" unsupported-shape controls.");
    }
}
