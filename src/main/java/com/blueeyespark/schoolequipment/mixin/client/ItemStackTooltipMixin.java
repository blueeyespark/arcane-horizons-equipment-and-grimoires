package com.blueeyespark.schoolequipment.mixin.client;

import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.blueeyespark.schoolequipment.upgrade.OrbTooltipEvents;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Final client-side sanitation after every mod has appended its tooltip. */
@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {
   @Inject(method = {"getTooltipLines", "m_41651_"}, at = @At("RETURN"), remap = false, require = 1)
   private void sec$hideInternalAccounting(Player player, TooltipFlag flag,
         CallbackInfoReturnable<List<Component>> cir) {
      ItemStack self = (ItemStack)(Object)this;
      if (self.getItem() instanceof MasterGrimoireItem) {
         cir.getReturnValue().removeIf(OrbTooltipEvents::isInternalAccountingLine);
      }
   }
}
