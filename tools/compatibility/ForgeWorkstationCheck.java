package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Test real, unmodified provider/Forge classes in both actual Forge sandbox engines. */
public final class ForgeWorkstationCheck {
    static final String H="com/blueeyespark/schoolequipment/compat/SharedEnchantingWorkstation";
    static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();}
    static boolean hooked(MethodNode m){for(var i:m.instructions)if(i instanceof MethodInsnNode c&&(c.owner.equals(H)||c.owner.endsWith("/ReviewedWorkstationIdentity")))return true;return false;}
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")){var c=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();c.setAccessible(true);c.newInstance();}
        ScriptEngine e=NashornFactory.createEngine();try(var in=Files.newBufferedReader(Path.of(args[0]))){e.eval(in);}
        Bindings defs=(Bindings)((Invocable)e).invokeFunction("initializeCoreMod");if(defs.size()!=6)throw new IllegalStateException("Targets");
        int tested=0,controls=0,methods=0;
        for(Path input:Files.list(Path.of(args[1])).filter(p->p.toString().endsWith(".class")).sorted().toList()){
            byte[] raw=Files.readAllBytes(input);ClassNode original=read(raw);Function<ClassNode,ClassNode> patch=null;
            for(Object value:defs.values()){
                var d=(Bindings)value;var target=(Bindings)d.get("target");
                if(target.get("name").equals(original.name.replace('/','.')))patch=NashornFactory.getFunction((Bindings)d.get("transformer"));
            }
            if(patch==null)throw new IllegalStateException("No transformer "+original.name);
            ClassNode changed=patch.apply(read(raw));Set<String> modified=new HashSet<>();
            for(var m:changed.methods)if(hooked(m))modified.add(m.name+m.desc);
            int expected=original.name.endsWith("VillagerRegistry")?3:original.name.endsWith("MoreMagicModVillagerProfessions")?2:1;
            if(modified.size()!=expected)throw new IllegalStateException("Missing patches "+input+" got "+modified);
            ClassNode before=read(raw),after=read(bytes(changed));
            before.methods.removeIf(m->modified.contains(m.name+m.desc));after.methods.removeIf(m->modified.contains(m.name+m.desc));
            if(!Arrays.equals(bytes(before),bytes(after)))throw new IllegalStateException("Unrelated code changed "+input);
            byte[] once=bytes(changed);if(!Arrays.equals(once,bytes(patch.apply(changed))))throw new IllegalStateException("Idempotence "+input);
            for(var m:read(once).methods)if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(original.name,m);methods++;}
            ClassNode unsupported=read(raw);
            var future=unsupported.methods.stream().filter(m->modified.contains(m.name+m.desc)).findFirst().orElseThrow();
            future.desc=future.desc.substring(0,future.desc.lastIndexOf(')')+1)+(future.desc.endsWith("V")?"Z":"V");
            byte[] control=bytes(unsupported);if(!Arrays.equals(control,bytes(patch.apply(unsupported))))throw new IllegalStateException("Unknown shape modified "+input);
            controls++;Path output=Path.of(args[2]).resolve(input.getFileName());Files.createDirectories(output.getParent());Files.write(output,once);tested++;
        }
        if(tested!=7||controls!=7)throw new IllegalStateException("Incomplete controls");
        System.out.println("PASS workstation scripts: "+tested+" original classes, "+methods+" method analyses, "+controls+" unsupported-shape controls; unrelated code preserved and idempotent.");
    }
}
