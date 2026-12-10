package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Execute the packaged script against original addons using Forge's actual sandbox. */
public final class ForgeAddonApiScriptCheck {
    private static final String HELPER="com/blueeyespark/schoolequipment/compat/IronAddonApiBridge";
    private static ClassNode read(byte[] bytes) {ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);return node;}
    private static byte[] bytes(ClassNode node) {ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(out);return out.toByteArray();}
    private static boolean particle(AbstractInsnNode instruction) {
        return instruction instanceof FieldInsnNode field && field.getOpcode()==Opcodes.GETSTATIC
            &&field.owner.equals("io/redspace/ironsspellbooks/registries/ParticleRegistry")
            &&Set.of("BLOOD_PARTICLE","FIRE_PARTICLE").contains(field.name)
            &&field.desc.equals("Lnet/minecraftforge/registries/RegistryObject;");
    }
    private static boolean constructor(AbstractInsnNode instruction) {
        return instruction instanceof MethodInsnNode call&&call.name.equals("<init>")&&
            (call.owner.equals("io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave")
            ||(call.owner.startsWith("io/redspace/ironsspellbooks/entity/mobs/goals/Generic")&&call.desc.contains("/OwnerGetter;")));
    }
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")) {
            var constructor=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();constructor.setAccessible(true);constructor.newInstance();
        }
        ScriptEngine engine=NashornFactory.createEngine();
        try(var stream=Files.newBufferedReader(Path.of(args[0]))){engine.eval(stream);}
        Bindings definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        int classes=0,calls=0,analyses=0;
        for(Object value:definitions.values()) {
            Bindings definition=(Bindings)value,target=(Bindings)definition.get("target");
            String entry=((String)target.get("name")).replace('.','/')+".class";
            byte[] original=null;
            for(int i=2;i<args.length;i++)try(JarFile jar=new JarFile(args[i])) {
                var item=jar.getJarEntry(entry);if(item!=null)original=jar.getInputStream(item).readAllBytes();
            }
            if(original==null)throw new IllegalStateException("Original target missing: "+entry);
            ClassNode before=read(original);int expected=0;
            for(MethodNode method:before.methods)for(AbstractInsnNode instruction:method.instructions)
                if(particle(instruction)||constructor(instruction))expected++;
            Function<ClassNode,ClassNode> transformer=NashornFactory.getFunction((Bindings)definition.get("transformer"));
            ClassNode after=transformer.apply(before);byte[] transformed=bytes(after);int found=0;
            for(MethodNode method:after.methods)for(AbstractInsnNode instruction:method.instructions) {
                if(particle(instruction)||constructor(instruction))throw new IllegalStateException("Unadapted legacy call in "+entry);
                if(instruction instanceof MethodInsnNode call&&call.owner.equals(HELPER))found++;
            }
            if(expected==0||found!=expected)throw new IllegalStateException("Adapter coverage mismatch "+entry+": "+found+"/"+expected);
            if(after.methods.size()!=read(original).methods.size())throw new IllegalStateException("Original method set changed");
            ClassNode roundTrip=read(transformed);
            for(MethodNode method:roundTrip.methods)if((method.access&(Opcodes.ACC_NATIVE|Opcodes.ACC_ABSTRACT))==0) {
                new Analyzer<BasicValue>(new BasicVerifier()).analyze(roundTrip.name,method);analyses++;
            }
            if(!Arrays.equals(transformed,bytes(transformer.apply(after))))throw new IllegalStateException("Non-idempotent adapter");
            ClassNode unsupported=read(original);boolean changed=false;
            for(MethodNode method:unsupported.methods)for(AbstractInsnNode instruction:method.instructions) {
                if(changed)continue;
                if(constructor(instruction)) {MethodInsnNode call=(MethodInsnNode)instruction;call.desc=call.desc.replace(")V","Ljava/lang/Object;)V");changed=true;}
                else if(particle(instruction)) {
                    AbstractInsnNode next=instruction.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                    ((MethodInsnNode)next).desc="(I)Ljava/lang/Object;";changed=true;
                }
            }
            byte[] control=bytes(unsupported);
            if(!changed||!Arrays.equals(control,bytes(transformer.apply(unsupported))))throw new IllegalStateException("Unsupported class was partially modified");
            Path output=Path.of(args[1]).resolve(entry);Files.createDirectories(output.getParent());Files.write(output,transformed);
            classes++;calls+=found;
        }
        if(classes!=9)throw new IllegalStateException("Missing addon target classes");
        System.out.println("PASS original addon API script: "+classes+" classes, "+calls+" repaired native calls, "+analyses+" method analyses; idempotence and fail-closed controls passed.");
    }
}
