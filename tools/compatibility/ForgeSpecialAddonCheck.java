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
public final class ForgeSpecialAddonCheck {
    static ClassNode read(byte[] bytes){ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);return c;}
    static byte[] bytes(ClassNode c){ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();}
    static byte[] canonical(ClassNode c){c.methods.sort(Comparator.comparing((MethodNode m)->m.name).thenComparing(m->m.desc));return bytes(c);}
    public static void main(String[] args)throws Exception{
        if(Boolean.getBoolean("ah.script.nativeLauncher")){var ctor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();ctor.setAccessible(true);ctor.newInstance();}
        ScriptEngine engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[1])));
        var invoke=(Invocable)engine;
        List<String[]> rows=Files.readAllLines(Path.of(args[2])).stream().map(s->s.split("\t")).toList();
        if(args[0].equals("prepare")){
            Map<String,Map<String,String>> shapes=new TreeMap<>();
            for(var row:rows){
                ClassNode c=read(Files.readAllBytes(Path.of(row[1]))),golden=read(Files.readAllBytes(Path.of(row[2])));
                if(!c.name.equals(golden.name)||shapes.containsKey(c.name))throw new IllegalStateException("Ambiguous class "+c.name);
                shapes.put(c.name,Map.of("original",(String)invoke.invokeFunction("ahSpecialShape",c),"repaired",(String)invoke.invokeFunction("ahSpecialShape",golden),"mode",row[3]));
            }
            Files.writeString(Path.of(args[3]),new Gson().toJson(shapes));return;
        }
        Bindings defs=(Bindings)invoke.invokeFunction("initializeCoreMod");Map<String,Function<ClassNode,ClassNode>> transforms=new HashMap<>();
        for(var obj:defs.values()){Bindings d=(Bindings)obj,t=(Bindings)d.get("target");transforms.put(((String)t.get("name")).replace('.','/'),NashornFactory.getFunction((Bindings)d.get("transformer")));}
        if(transforms.size()!=rows.size())throw new IllegalStateException("Incomplete targets");
        int methods=0;
        for(var row:rows){
            byte[] original=Files.readAllBytes(Path.of(row[1]));ClassNode c=read(original);var transform=transforms.get(c.name);
            byte[] expected=canonical(read(Files.readAllBytes(Path.of(row[2])))),out=bytes(transform.apply(c));
            if(!Arrays.equals(expected,canonical(read(out))))throw new IllegalStateException("Runtime repair differs: "+c.name);
            if(!Arrays.equals(canonical(read(out)),canonical(transform.apply(read(out)))))throw new IllegalStateException("Not idempotent "+c.name);
            ClassNode unknown=read(original);unknown.methods.get(0).instructions.insert(new InsnNode(Opcodes.NOP));byte[] control=canonical(unknown);
            if(!Arrays.equals(control,canonical(transform.apply(read(control)))))throw new IllegalStateException("Unsupported shape mutated "+c.name);
            ClassNode absent=read(original);absent.name="unknown/AbsentOptionalAddon";byte[] untouched=canonical(absent);
            if(!Arrays.equals(untouched,canonical(transform.apply(read(untouched)))))throw new IllegalStateException("Absent target mutated");
            for(var m:read(out).methods)if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(c.name,m);methods++;}
            Path dest=Path.of(args[3]).resolve(c.name+".class");Files.createDirectories(dest.getParent());Files.write(dest,out);
        }
        System.out.println("PASS: "+rows.size()+" original special-addon classes match historical repairs; "+methods+" method analyses; idempotence, unsupported and absent controls passed.");
    }
}
