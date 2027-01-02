package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Original Tempo class reversal, frame analysis, and executable removed/live branch projection. */
public final class ForgeTempoTickScriptCheck {
    static ClassNode read(byte[] bytes) { var n=new ClassNode(); new ClassReader(bytes).accept(n,0); return n; }
    static byte[] bytes(ClassNode n) { var w=new ClassWriter(0); n.accept(w); return w.toByteArray(); }
    static void require(boolean value,String message) { if(!value)throw new IllegalStateException(message); }
    static final class Loader extends ClassLoader { Class<?> define(byte[] bytes) { return defineClass(null,bytes,0,bytes.length); } }
    public static void main(String[] args)throws Exception {
        byte[] original;
        try(var jar=new JarFile(args[1])) { original=jar.getInputStream(jar.getJarEntry("com/cappleapple/temponottime/casting/CooldownManager.class")).readAllBytes(); }
        String flag="arcanehorizons.compat.tempo.removed_player_tick";
        System.setProperty(flag,"true"); System.setProperty("coremod."+flag,flag);
        var engine=NashornFactory.createEngine(); engine.eval(Files.readString(Path.of(args[0])));
        var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("tempo_removed_player_tick")).get("transformer"));
        var before=read(original); var after=transform.apply(read(original));
        require(!Arrays.equals(bytes(before),bytes(after)),"No removed-player guard");
        for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
        require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");
        var method=after.methods.stream().filter(m->m.name.equals("onPlayerTick")).findFirst().orElseThrow();
        var load=method.instructions.getFirst();
        require(load instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==1,"Wrong event argument");
        var call=(MethodInsnNode)load.getNext(); var jump=(JumpInsnNode)call.getNext();
        require(call.owner.equals("com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle")&&call.name.equals("removed")&&call.desc.equals("(Lnet/minecraftforge/event/TickEvent$PlayerTickEvent;)Z"),"Wrong lifecycle boundary");
        require(jump.getOpcode()==Opcodes.IFNE,"Live ticks skipped");
        if(args.length>2)Files.write(Path.of(args[2]),bytes(after));
        var done=jump.label; var frame=done.getNext(); var terminal=frame.getNext();
        require(frame instanceof FrameNode f&&f.type==Opcodes.F_FULL&&f.local.size()==2&&terminal.getOpcode()==Opcodes.RETURN&&terminal.getNext()==null,"Wrong terminal frame or fallthrough");

        // Execute the exact added branch with its read-only predicate represented by a boolean.
        // The predicate itself is checked on native ServerPlayer lifecycle in the GameTest fixture.
        var p=new ClassNode();p.version=Opcodes.V17;p.access=Opcodes.ACC_PUBLIC;p.name="AHTempoRemovedBranch";p.superName="java/lang/Object";
        var probe=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"tick","(Z)I",null,null);
        var ret=new LabelNode();probe.instructions.add(new VarInsnNode(Opcodes.ILOAD,0));probe.instructions.add(new JumpInsnNode(jump.getOpcode(),ret));
        probe.instructions.add(new InsnNode(Opcodes.ICONST_1));probe.instructions.add(new InsnNode(Opcodes.IRETURN));
        probe.instructions.add(ret);probe.instructions.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));probe.instructions.add(new InsnNode(Opcodes.ICONST_0));probe.instructions.add(new InsnNode(Opcodes.IRETURN));
        probe.maxStack=1;probe.maxLocals=1;p.methods.add(probe);
        var tick=new Loader().define(bytes(p)).getMethod("tick",boolean.class);
        require(Integer.valueOf(0).equals(tick.invoke(null,true))&&Integer.valueOf(1).equals(tick.invoke(null,false)),"Removed/live branch behavior differs");

        for(var x:List.of(load,call,jump,done,frame,terminal))method.instructions.remove(x);
        require(Arrays.equals(bytes(before),bytes(after)),"Native cooldown, capability, clone, sync or accounting code changed");
        System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled adapter changes native code");
        System.setProperty(flag,"true");var unknown=read(original);unknown.methods.stream().filter(m->m.name.equals("onPlayerTick")).findFirst().orElseThrow().name="unknownLayout";
        var untouched=bytes(unknown);require(Arrays.equals(untouched,bytes(transform.apply(unknown))),"Unknown layout changed");
        System.out.println("PASS: native Tempo1.4.1 removed-player tick guard; original class byte-exact after reversal; live cooldown/clone/sync code retained; frames, executable branch, idempotence, disabled and unknown-layout checks pass.");
    }
}
