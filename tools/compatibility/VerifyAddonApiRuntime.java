import java.nio.file.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

/** Verify actual runtime exports, rather than assuming a registered coremod ran. */
public final class VerifyAddonApiRuntime {
    public static void main(String[] args)throws Exception {
        int classes=0,calls=0;
        for(int index=1;index<args.length;index++) {
            ClassNode node=new ClassNode();
            new ClassReader(Files.readAllBytes(Path.of(args[0]).resolve(args[index]))).accept(node,0);
            int matched=0;
            for(MethodNode method:node.methods)for(AbstractInsnNode instruction:method.instructions) {
                if(instruction instanceof FieldInsnNode field
                    &&field.owner.equals("io/redspace/ironsspellbooks/registries/ParticleRegistry")
                    &&(field.name.equals("BLOOD_PARTICLE")||field.name.equals("FIRE_PARTICLE"))
                    &&field.desc.equals("Lnet/minecraftforge/registries/RegistryObject;"))
                    throw new IllegalStateException("Legacy particle access remains: "+node.name);
                if(instruction instanceof MethodInsnNode call) {
                    if(call.name.equals("<init>")&&(call.owner.equals("io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave")
                        ||(call.owner.startsWith("io/redspace/ironsspellbooks/entity/mobs/goals/Generic")&&call.desc.contains("/OwnerGetter;"))))
                        throw new IllegalStateException("Legacy native constructor remains: "+node.name);
                    if(call.owner.equals("com/blueeyespark/schoolequipment/compat/IronAddonApiBridge")){matched++;calls++;}
                }
                if(instruction instanceof InvokeDynamicInsnNode lambda&&lambda.desc.contains("/OwnerGetter;"))
                    throw new IllegalStateException("Legacy owner bootstrap remains: "+node.name);
            }
            if(matched==0)throw new IllegalStateException("No actual native API bridge calls: "+node.name);
            classes++;
        }
        if(classes!=9||calls!=23)throw new IllegalStateException("Runtime repair coverage: "+classes+" classes, "+calls+" calls");
        System.out.println("PASS actual runtime exports: 9 original addon classes, 23 shared API calls; legacy calls and owner bootstraps absent.");
    }
}
