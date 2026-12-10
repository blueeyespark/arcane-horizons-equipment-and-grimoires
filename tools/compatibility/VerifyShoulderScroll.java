import java.nio.file.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Require the original addon callback to be reachable from the native scroll use method. */
public final class VerifyShoulderScroll {
    public static void main(String[] args) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(Files.readAllBytes(Path.of(args[0]))).accept(node, 0);
        String useDesc = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;";
        String handlerDesc = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V";
        int reachable = 0;
        for (MethodNode use : node.methods) {
            if (!use.name.equals("m_7203_") || !use.desc.equals(useDesc)) continue;
            for (AbstractInsnNode instruction : use.instructions) {
                if (!(instruction instanceof MethodInsnNode call) || !call.owner.equals(node.name)
                    || !call.name.endsWith("$onUse") || !call.desc.equals(handlerDesc)) continue;
                MethodNode handler = node.methods.stream().filter(m -> m.name.equals(call.name) && m.desc.equals(call.desc)).findFirst().orElseThrow();
                int callbacks = 0;
                for (AbstractInsnNode body : handler.instructions) {
                    if (body instanceof MethodInsnNode callback
                        && callback.owner.equals("mod/shoulder_surfing/irons_spells_integration/ShoulderSurfingIronsSpellsIntegrationClient")
                        && callback.name.equals("onUseScrollItem") && callback.desc.equals("()V")) callbacks++;
                }
                // Other mods may also call their own onUse handlers in this method.
                if (callbacks == 0) continue;
                if (callbacks != 1) throw new IllegalStateException("Original camera callback duplicated");
                reachable++;
            }
        }
        if (reachable != 1) throw new IllegalStateException("Expected one native scroll-use call to original camera callback; found " + reachable);
        System.out.println("PASS native scroll-use injection: original Shoulder Surfing handler and camera callback reachable exactly once. Camera gameplay not tested.");
    }
}
