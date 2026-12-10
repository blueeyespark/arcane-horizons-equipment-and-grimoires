import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Verify actual production renderer composition, not substitute Minecraft classes. */
public final class VerifyFireComposition {
    static final String SPRITE="Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;";
    static final String MATERIAL="Lnet/minecraft/client/resources/model/Material;";
    public static void main(String[] args) throws Exception {
        if(args.length!=1)throw new IllegalArgumentException("Expected exported native class directory");
        check(Path.of(args[0]),"net/minecraft/client/renderer/entity/EntityRenderDispatcher",2);
        check(Path.of(args[0]),"net/minecraft/client/renderer/ScreenEffectRenderer",1);
        System.out.println("PASS native fire composition: both Protego redirects and all three Recolor result modifiers remain reachable; unchanged sprite fallback retained. Visual gameplay remains separate.");
    }
    static void check(Path root,String name,int expected) throws Exception {
        ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(root.resolve(name+".class"))).accept(c,0);
        if(!c.name.equals(name))throw new IllegalStateException("Unexpected exported renderer");
        Map<String,MethodNode> methods=new HashMap<>();
        for(MethodNode m:c.methods)methods.put(m.name+m.desc,m);
        List<MethodNode> recolors=c.methods.stream().filter(m->m.name.contains("recolortablet$fire") && m.name.startsWith("modifyExpressionValue$")).toList();
        if(recolors.size()!=expected)throw new IllegalStateException("Missing Recolor modifiers in "+name);
        for(MethodNode m:recolors) {
            if(!m.desc.startsWith("("+SPRITE) || !m.desc.endsWith(")"+SPRITE))throw new IllegalStateException("Invalid modifier signature");
            int slot=(m.access&Opcodes.ACC_STATIC)!=0?0:1, fallbacks=0;
            for(AbstractInsnNode i:m.instructions)if(i instanceof VarInsnNode v && v.getOpcode()==Opcodes.ALOAD && v.var==slot) {
                AbstractInsnNode next=i.getNext();while(next!=null && next.getOpcode()<0)next=next.getNext();
                if(next==null || next.getOpcode()!=Opcodes.ARETURN)throw new IllegalStateException("Fallback no longer returns incoming sprite");
                fallbacks++;
            }
            if(fallbacks!=1)throw new IllegalStateException("Expected one exact incoming-sprite fallback");
        }
        String nativeDescriptor=expected==2?"(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;)V":"(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V";
        // ScreenEffectRenderer also has water/all-overlay methods with the
        // same descriptor. m_110728_ is renderFire in the original addon refmap.
        List<MethodNode> roots=c.methods.stream().filter(m->m.desc.equals(nativeDescriptor) && !m.name.contains("$")
            && (expected==2 || m.name.equals("m_110728_") || m.name.equals("renderFire"))).toList();
        if(roots.size()!=1)throw new IllegalStateException("Native render entry point ambiguous");
        Set<String> visited=new HashSet<>(), reachedRecolors=new HashSet<>();Deque<MethodNode> queue=new ArrayDeque<>(roots);
        int protegoCalls=0;
        while(!queue.isEmpty()) {
            MethodNode m=queue.remove();if(!visited.add(m.name+m.desc))continue;
            for(AbstractInsnNode instruction:m.instructions) {
                if(instruction instanceof MethodInsnNode call && call.owner.equals(c.name)) {
                    if(call.name.contains("protego_diabolica$soulFire") && call.name.startsWith("redirect$"))protegoCalls++;
                    if(call.name.contains("recolortablet$fire") && call.name.startsWith("modifyExpressionValue$"))reachedRecolors.add(call.name);
                    MethodNode next=methods.get(call.name+call.desc);if(next!=null)queue.add(next);
                }
                if(instruction instanceof InvokeDynamicInsnNode dynamic)for(Object argument:dynamic.bsmArgs)if(argument instanceof Handle handle && handle.getOwner().equals(c.name)) {
                    MethodNode next=methods.get(handle.getName()+handle.getDesc());if(next!=null)queue.add(next);
                }
            }
        }
        if(reachedRecolors.size()!=expected || protegoCalls!=expected)throw new IllegalStateException("Lost fire-render path in "+name+": recolor="+reachedRecolors.size()+", protego="+protegoCalls);
    }
}
