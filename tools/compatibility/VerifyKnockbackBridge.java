import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Inspect actual production Mixin output; does not substitute Minecraft classes. */
public final class VerifyKnockbackBridge {
    public static void main(String[] args) throws Exception {
        if(args.length!=2 || !(args[1].equals("cooperative") || args[1].equals("original")))
            throw new IllegalArgumentException("Usage: VerifyKnockbackBridge <exported LivingEntity.class> cooperative|original");
        boolean cooperative=args[1].equals("cooperative");
        ClassNode target=new ClassNode();
        new ClassReader(Files.readAllBytes(Path.of(args[0]))).accept(target,0);
        if(!target.name.equals("net/minecraft/world/entity/LivingEntity"))throw new IllegalArgumentException("Expected native LivingEntity output");
        MethodNode hurt=target.methods.stream().filter(m -> (m.name.equals("hurt") || m.name.equals("m_6469_"))
            && m.desc.equals("(Lnet/minecraft/world/damagesource/DamageSource;F)Z")).findFirst().orElseThrow();
        String originalDescriptor="(Lnet/minecraft/world/entity/LivingEntity;DDD)V";
        String cooperativeDescriptor="(Lnet/minecraft/world/entity/LivingEntity;DDDLnet/minecraft/world/damagesource/DamageSource;F)V";
        int gunCalls=0, cooperativeCalls=0, originalCalls=0, captureCalls=0;
        // MixinExtras can wrap hurt and move its original body into a private
        // method referenced by an invokedynamic method handle. Follow those
        // actual references rather than checking only the outer trampoline.
        Map<String,MethodNode> methods=new HashMap<>();
        for(MethodNode method:target.methods)methods.put(method.name+method.desc,method);
        Set<String> visited=new HashSet<>();Deque<MethodNode> pending=new ArrayDeque<>();pending.add(hurt);
        while(!pending.isEmpty()) {
          MethodNode body=pending.removeFirst();
          if(!visited.add(body.name+body.desc))continue;
          boolean captureSeen=false;
          for(AbstractInsnNode instruction:body.instructions) {
            if(instruction instanceof InvokeDynamicInsnNode dynamic)for(Object argument:dynamic.bsmArgs) {
                if(argument instanceof Handle handle && handle.getOwner().equals(target.name)) {
                    MethodNode referenced=methods.get(handle.getName()+handle.getDesc());
                    if(referenced!=null)pending.add(referenced);
                }
            }
            if(!(instruction instanceof MethodInsnNode call) || !call.owner.equals(target.name))continue;
            MethodNode referenced=methods.get(call.name+call.desc);
            if(referenced!=null)pending.add(referenced);
            if(call.name.endsWith("$capture") && call.desc.equals("(Lnet/minecraft/world/damagesource/DamageSource;FLorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V")) {captureCalls++;captureSeen=true;}
            if(call.name.contains("mmorpg$noSelfDamageKnockback"))cooperativeCalls++;
            if(!call.name.endsWith("$modifyApplyKnockbackArgs"))continue;
            gunCalls++;
            if(!captureSeen)
                throw new IllegalStateException("Gun damage-source capture does not precede strength calculation");
            if(cooperative) {
                AbstractInsnNode previous=call.getPrevious();
                while(previous!=null && !(previous instanceof MethodInsnNode))previous=previous.getPrevious();
                if(!(previous instanceof MethodInsnNode capture) || !capture.owner.equals(target.name)
                    || !capture.name.endsWith("$capture"))throw new IllegalStateException("Cooperative capture moved away from strength adjustment");
                if(!call.desc.equals("(D)D"))throw new IllegalStateException("Wrong cooperative gun descriptor");
                AbstractInsnNode next=call.getNext();
                while(next!=null && !(next instanceof MethodInsnNode))next=next.getNext();
                if(!(next instanceof MethodInsnNode redirect) || !redirect.owner.equals(target.name)
                    || !redirect.name.contains("mmorpg$noSelfDamageKnockback") || !redirect.desc.equals(cooperativeDescriptor))
                    throw new IllegalStateException("Gun strength adjustment does not feed directly into native Mine and Slash redirect");
            } else {
                if(!call.desc.equals(originalDescriptor))throw new IllegalStateException("Standalone CGM redirect was replaced");
                originalCalls++;
            }
          }
        }
        if(gunCalls!=1 || captureCalls!=1)throw new IllegalStateException("Expected one gun hook and one damage-source capture; got "+gunCalls+"/"+captureCalls);
        if(cooperative && cooperativeCalls!=1)throw new IllegalStateException("Expected exactly one Mine and Slash knockback hook");
        if(!cooperative && (cooperativeCalls!=0 || originalCalls!=1))throw new IllegalStateException("Unexpected cooperative hook in standalone path");
        System.out.println("PASS native "+args[1]+" knockback composition; one damage-source capture and one gun hook. Gameplay remains separate.");
    }
}
