package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.compat.BardFamiliarsRegistryBridge;
import net.minecraft.resources.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Optional caller repair; the native Familiars registries retain ownership. */
@Pseudo
@Mixin(targets = {
    "net.chixozhmix.chiarmor.spells.custom.BardInspirationSpell",
    "net.chixozhmix.chiarmor.spells.custom.ManaRegenSpell",
    "net.chixozhmix.chiarmor.spells.custom.ViciousMockerySpell"
}, remap = false)
public abstract class BardSoundSchoolRegistryMixin {
    @Redirect(method = "<init>", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lnet/alshanex/alshanex_familiars/registry/AFSchoolRegistry;SOUND_RESOURCE:Lnet/minecraft/resources/ResourceLocation;"),
        require = 0, allow = 1, remap = false)
    private ResourceLocation ah$nativeSoundResource() {
        return BardFamiliarsRegistryBridge.soundResource();
    }

    @Redirect(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/resources/ResourceLocation;fromNamespaceAndPath(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
        require = 0, allow = 1, remap = false)
    private ResourceLocation ah$nativeResourceLocation(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    @Redirect(method = "<clinit>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/resources/ResourceLocation;fromNamespaceAndPath(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
        require = 0, allow = 1, remap = false)
    private static ResourceLocation ah$nativeStaticResourceLocation(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
}
