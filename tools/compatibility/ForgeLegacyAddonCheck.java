package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import com.google.gson.Gson;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Original inputs -> actual Forge script -> recorded repair equivalence, without editing jars. */
public final class ForgeLegacyAddonCheck {
    static ClassNode read(byte[] bytes) {ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);return c;}
    static byte[] bytes(ClassNode c) {ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();}
    static byte[] canonical(ClassNode c) {
        c.methods.sort(Comparator.comparing((MethodNode m)->m.name).thenComparing(m->m.desc));
        return bytes(c);
    }
    public static void main(String[] args) throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")) {
            var ctor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();ctor.setAccessible(true);ctor.newInstance();
        }
        ScriptEngine engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[1])));
        List<String[]> rows=Files.readAllLines(Path.of(args[2])).stream().map(s->s.split("\t")).toList();
        if(args[0].equals("prepare")) {
            Map<String,Map<String,Integer>> contracts=new TreeMap<>();
            for(String[] row:rows) {
                ClassNode c=read(Files.readAllBytes(Path.of(row[1])));
                Bindings counts=(Bindings)((Invocable)engine).invokeFunction("ahLegacyForgeCounts",c);
                if(counts==null)throw new IllegalStateException("Unsupported original input: "+c.name);
                Map<String,Integer> values=new LinkedHashMap<>();
                for(String key:List.of("resource","parse","defaults","config2","config3","constructor"))values.put(key,((Number)counts.get(key)).intValue());
                if(values.values().stream().mapToInt(x->x).sum()==0)throw new IllegalStateException("Empty repair contract "+c.name);
                if(contracts.put(c.name,values)!=null)throw new IllegalStateException("Duplicate class "+c.name);
            }
            Files.writeString(Path.of(args[3]),new Gson().toJson(contracts));
            System.out.println("Prepared "+contracts.size()+" reviewed class contracts");return;
        }
        Bindings definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        Map<String,Function<ClassNode,ClassNode>> transforms=new TreeMap<>();
        for(Object object:definitions.values()) {
            Bindings definition=(Bindings)object,target=(Bindings)definition.get("target");
            transforms.put(((String)target.get("name")).replace('.','/'),NashornFactory.getFunction((Bindings)definition.get("transformer")));
        }
        if(transforms.size()!=rows.size())throw new IllegalStateException("Incomplete target registration");
        int checks=0,analyses=0,controls=0;
        for(String[] row:rows) {
            byte[] original=Files.readAllBytes(Path.of(row[1]));ClassNode before=read(original);
            Function<ClassNode,ClassNode> transform=transforms.get(before.name);
            ClassNode after=transform.apply(before);byte[] output=bytes(after);
            if(Arrays.equals(canonical(read(original)),canonical(read(output))))throw new IllegalStateException("No repair "+before.name);
            byte[] expected=canonical(read(Files.readAllBytes(Path.of(row[2]))));
            if(!Arrays.equals(expected,canonical(read(output))))throw new IllegalStateException("Repair differs from recorded behavior: "+before.name);
            if(!Arrays.equals(canonical(read(output)),canonical(transform.apply(read(output)))))throw new IllegalStateException("Non-idempotent repair "+before.name);
            ClassNode unsupported=read(original);boolean changed=false;
            for(MethodNode m:unsupported.methods) {
                for(AbstractInsnNode instruction:m.instructions)if(instruction instanceof MethodInsnNode call &&
                    (call.owner.equals("net/minecraft/resources/ResourceLocation")&&Set.of("fromNamespaceAndPath","parse","withDefaultNamespace").contains(call.name)
                     ||call.owner.equals("net/minecraftforge/fml/javafmlmod/FMLJavaModLoadingContext")&&call.name.equals("registerConfig"))) {
                    call.desc="(I)V";changed=true;break;
                }
                if(changed)break;
            }
            if(!changed)for(MethodNode m:unsupported.methods)if(m.name.equals("<init>")&&m.desc.contains("FMLJavaModLoadingContext")){m.desc="(I)V";changed=true;break;}
            if(!changed)throw new IllegalStateException("No negative control "+before.name);
            byte[] control=canonical(read(bytes(unsupported)));
            if(!Arrays.equals(control,canonical(transform.apply(read(control)))))throw new IllegalStateException("Partially modified unsupported input "+before.name);
            controls++;
            for(MethodNode m:read(output).methods)if((m.access&(Opcodes.ACC_NATIVE|Opcodes.ACC_ABSTRACT))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(before.name,m);analyses++;}
            Path dest=Path.of(args[3]).resolve(before.name+".class");Files.createDirectories(dest.getParent());Files.write(dest,output);checks++;
        }
        var transform=transforms.values().iterator().next();ClassNode absent=read(Files.readAllBytes(Path.of(rows.get(0)[1])));absent.name="unsupported/AbsentAddon";
        if(!Arrays.equals(canonical(read(bytes(absent))),canonical(transform.apply(absent))))throw new IllegalStateException("Unrelated class changed");
        System.out.println("PASS shared legacy Forge: "+checks+" original classes match recorded repair semantics, "+analyses+" method analyses, "+controls+" unsupported controls; original inputs unchanged, idempotent, absent target unchanged.");
    }
}
