package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.capabilities.magic.UpgradeData;
import io.redspace.ironsspellbooks.util.UpgradeUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.google.common.collect.Multimap;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

@Mixin(
   value = {UpgradeUtils.class},
   remap = false
)
public abstract class OrbAttributesMixin {
   @ModifyVariable(
      method = {"handleAttributeEvent"},
      at = @At("HEAD"),
      argsOnly = true,
      require = 1
   )
   private static UpgradeData sec$applyOrbBonuses(UpgradeData data) {
      return com.blueeyespark.schoolequipment.upgrade.OrbAttributeInspection.baseline()?data:(UpgradeData)OrbUpgrades.effective(data).nativeUpgradeData();
   }

   @Inject(method = "handleAttributeEvent", at = @At("RETURN"), require = 1)
   private static void sec$applyAboveCapBonuses(
         Multimap<Attribute, AttributeModifier> base,
         UpgradeData data,
         BiConsumer<Attribute, AttributeModifier> add,
         BiConsumer<Attribute, AttributeModifier> remove,
         Optional<UUID> uuid,
         CallbackInfo ci) {
      if(!com.blueeyespark.schoolequipment.upgrade.OrbAttributeInspection.baseline())OrbUpgrades.applyAboveCapBonuses(data, add, uuid);
   }
}
