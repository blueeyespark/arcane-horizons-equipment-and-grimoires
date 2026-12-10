package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import com.google.gson.Gson;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Verify own runtime transforms against exact historical repaired class outputs. */
public final class ForgeRemainingAddonCheck {
    static ClassNode read(byte[] bytes){ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,ClassReader.EXPAND_FRAMES);return c;}
    static byte[] bytes(ClassNode c){ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();}
    static byte[] canonical(ClassNode c){c.methods.sort(Comparator.comparing((MethodNode m)->m.name).thenComparing(m->m.desc));return bytes(c);}
    public static void main(String[] args)throws Exception{
        if(Boolean.getBoolean("ah.script.nativeLauncher")){var ctor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();ctor.setAccessible(true);ctor.newInstance();}
        System.setProperty("arcanehorizons.compat.cgm.mineandslash","true"); System.setProperty("arcanehorizons.compat.legendary.collapsedkingdom","true");
        System.setProperty("coremod.arcanehorizons.compat.cgm.mineandslash","arcanehorizons.compat.cgm.mineandslash"); System.setProperty("coremod.arcanehorizons.compat.legendary.collapsedkingdom","arcanehorizons.compat.legendary.collapsedkingdom");
        ScriptEngine engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[1])));
        var invoke=(Invocable)engine;
        List<String[]> rows=Files.readAllLines(Path.of(args[2])).stream().map(s->s.split("\t")).toList();
        if(args[0].equals("prepare")){
            Map<String,Map<String,Object>> shapes=new TreeMap<>();
            for(var row:rows){
                ClassNode c=read(Files.readAllBytes(Path.of(row[1]))),golden=read(Files.readAllBytes(Path.of(row[2])));
                if(!c.name.equals(golden.name)||shapes.containsKey(c.name))throw new IllegalStateException("Ambiguous class "+c.name);
                ClassNode compressed=new ClassNode();new ClassReader(Files.readAllBytes(Path.of(row[1]))).accept(compressed,0);
                Map<String,List<Integer>> frames=new TreeMap<>();
                for(var m:compressed.methods){List<Integer> entries=new ArrayList<>();for(var insn:m.instructions)if(insn instanceof FrameNode f)entries.add(f.type);frames.put(m.name+m.desc,entries);}
                shapes.put(c.name,Map.of("frames",frames,"compressed",(String)invoke.invokeFunction("ahRemainingShape",compressed),"original",(String)invoke.invokeFunction("ahRemainingShape",c),"repaired",(String)invoke.invokeFunction("ahRemainingShape",golden),"mode",row[3]));
            }
            Files.writeString(Path.of(args[3]),new Gson().toJson(shapes));return;
        }
        Bindings defs=(Bindings)invoke.invokeFunction("initializeCoreMod");Map<String,Function<ClassNode,ClassNode>> transforms=new HashMap<>();
        for(var obj:defs.values()){Bindings d=(Bindings)obj,t=(Bindings)d.get("target");transforms.put(((String)t.get("name")).replace('.','/'),NashornFactory.getFunction((Bindings)d.get("transformer")));}
        if(transforms.size()!=rows.size())throw new IllegalStateException("Incomplete targets");
        int methods=0;
        for(var row:rows){
            byte[] original=Files.readAllBytes(Path.of(row[1]));ClassNode c=read(original);var transform=transforms.get(c.name);
            if(row[3].equals("cgm") || row[3].equals("namespace")) {
                String flag=row[3].equals("cgm")?"arcanehorizons.compat.cgm.mineandslash":"arcanehorizons.compat.legendary.collapsedkingdom";
                System.setProperty(flag,"false");byte[] alone=canonical(read(original));
                if(!Arrays.equals(alone,canonical(transform.apply(read(original)))))throw new IllegalStateException("Standalone policy changed "+c.name);
                System.setProperty(flag,"true");
            }
            byte[] expected=canonical(read(Files.readAllBytes(Path.of(row[2])))),out=bytes(transform.apply(c));
            ClassNode compressed=new ClassNode();new ClassReader(original).accept(compressed,0);
            byte[] compressedOut=bytes(transform.apply(compressed));
            if(!Arrays.equals(expected,canonical(read(compressedOut)))) {
                Path debug=Path.of(args[3]);Files.createDirectories(debug);
                Files.writeString(debug.resolve("expected.txt"),net.minecraftforge.coremod.api.ASMAPI.classNodeToString(read(expected)));
                Files.writeString(debug.resolve("actual.txt"),net.minecraftforge.coremod.api.ASMAPI.classNodeToString(read(canonical(read(compressedOut)))));
                throw new IllegalStateException("Compressed runtime repair differs: "+c.name);
            }

            if(!Arrays.equals(expected,canonical(read(out)))) {
                Path debug=Path.of(args[3]);Files.createDirectories(debug);
                Files.writeString(debug.resolve("expected.txt"),net.minecraftforge.coremod.api.ASMAPI.classNodeToString(read(expected)));
                Files.writeString(debug.resolve("actual.txt"),net.minecraftforge.coremod.api.ASMAPI.classNodeToString(read(out)));
                throw new IllegalStateException("Runtime repair differs: "+c.name);
            }
            if(!Arrays.equals(canonical(read(out)),canonical(transform.apply(read(out)))))throw new IllegalStateException("Not idempotent "+c.name);
            ClassNode unknown=read(original);unknown.methods.get(0).instructions.insert(new InsnNode(Opcodes.NOP));byte[] control=canonical(unknown);
            if(!Arrays.equals(control,canonical(transform.apply(read(control)))))throw new IllegalStateException("Unsupported shape mutated "+c.name);
            ClassNode absent=read(original);absent.name="unknown/AbsentOptionalAddon";byte[] untouched=canonical(absent);
            if(!Arrays.equals(untouched,canonical(transform.apply(read(untouched)))))throw new IllegalStateException("Absent target mutated");
            for(var m:read(out).methods)if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(c.name,m);methods++;}
            Path dest=Path.of(args[3]).resolve(c.name+".class");Files.createDirectories(dest.getParent());Files.write(dest,out);
        }
        System.out.println("PASS: "+rows.size()+" original composition-addon classes match historical repairs; "+methods+" method analyses; idempotence, unsupported and absent controls passed.");
    }
}
