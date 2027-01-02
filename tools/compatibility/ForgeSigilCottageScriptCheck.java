package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.*;
import java.util.jar.*;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public final class ForgeSigilCottageScriptCheck {
    static ClassNode read(byte[] bytes) { var n=new ClassNode(); new ClassReader(bytes).accept(n,0); return n; }
    static byte[] bytes(ClassNode n) { var w=new ClassWriter(0); n.accept(w); return w.toByteArray(); }
    static void require(boolean condition,String message) { if(!condition)throw new IllegalStateException(message); }
    public static void main(String[] args) throws Exception {
        String flag="arcanehorizons.compat.sigil.cottage_chunk_safety";
        System.setProperty(flag,"true"); System.setProperty("coremod."+flag,flag);
        var engine=NashornFactory.createEngine(); engine.eval(Files.readString(Path.of(args[0])));
        var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("sigil_cottage_chunk_safety")).get("transformer"));
        byte[] original;
        try(var archive=new JarFile(args[1])) { original=archive.getInputStream(archive.getJarEntry("com/myday/sigilcast/event/ServerEvents.class")).readAllBytes(); }
        var changed=transform.apply(read(original));
        for(var m:changed.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(changed.name,m);
        byte[] patched=bytes(changed);
        require(!Arrays.equals(bytes(read(original)),patched),"No native callback redirected");
        require(Arrays.equals(patched,bytes(transform.apply(read(patched)))),"Not idempotent");
        var undo=read(patched); int count=0;
        for(var m:undo.methods)for(var x=m.instructions.getFirst();x!=null;x=x.getNext())
            if(x instanceof MethodInsnNode call && call.owner.equals("com/blueeyespark/schoolequipment/compat/SigilCottageChunkSafety")) {
                require(m.name.equals("onChunkLoad") && call.name.equals("defer"),"Unrelated event changed");
                call.owner="com/myday/sigilcast/spell/CottageBooks";call.name="onChunkLoaded";count++;
            }
        require(count==1 && Arrays.equals(bytes(read(original)),bytes(undo)),"Original handler or other event policies changed");
        System.setProperty(flag,"false");
        require(Arrays.equals(bytes(read(original)),bytes(transform.apply(read(original)))),"Disabled input changed");
        System.setProperty(flag,"true");
        var unknown=read(original);
        for(var m:unknown.methods)if(m.name.equals("onChunkLoad"))m.desc="(Ljava/lang/Object;)V";
        byte[] before=bytes(unknown);
        require(Arrays.equals(before,bytes(transform.apply(unknown))),"Unsupported signature changed");
        var multiple=read(original);
        for(var m:multiple.methods)if(m.name.equals("onChunkLoad"))
            for(var x=m.instructions.getFirst();x!=null;x=x.getNext())
                if(x instanceof MethodInsnNode call && call.owner.equals("com/myday/sigilcast/spell/CottageBooks")) {
                    m.instructions.insert(call,new MethodInsnNode(call.getOpcode(),call.owner,call.name,call.desc,call.itf));break;
                }
        before=bytes(multiple);
        require(Arrays.equals(before,bytes(transform.apply(multiple))),"Ambiguous native callback partially changed");
        System.out.println("PASS: original SigilCast ServerEvents frames, idempotence, disabled/unsupported/ambiguous controls; reversing exactly one callback reproduces the complete original class byte-for-byte. Native CottageBooks stocking is untouched. Live fresh-world replay remains required.");
    }
}
