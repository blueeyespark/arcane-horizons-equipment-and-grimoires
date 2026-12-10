package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.compat.BardFamiliarsRegistryBridge;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.registries.RegistryObject;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.chixozhmix.chiarmor.item.BardArmor", remap = false)
public abstract class BardSoundAttributesMixin {
    @Redirect(method = "<clinit>", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
        target = "Lnet/alshanex/alshanex_familiars/registry/AttributeRegistry;SOUND_SPELL_POWER:Lnet/minecraftforge/registries/RegistryObject;"),
        require = 0, allow = 1, remap = false)
    private static RegistryObject<Attribute> ah$nativeSoundPower() {
        return BardFamiliarsRegistryBridge.soundPower();
    }
}
