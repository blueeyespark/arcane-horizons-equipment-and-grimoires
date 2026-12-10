package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import io.redspace.ironsspellbooks.capabilities.magic.UpgradeData;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.item.armor.UpgradeType;
import io.redspace.ironsspellbooks.util.UpgradeUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.RegistryAccess;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ArcaneAnvilMenu.class},
   remap = false
)
public abstract class OrbAnvilMixin {
   @Unique
   private net.minecraft.world.entity.player.Player sec$menuPlayer;
   @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
      at = @At("RETURN"), require = 1)
   private void sec$capturePlayer(int id, net.minecraft.world.entity.player.Inventory inventory,
         net.minecraft.world.inventory.ContainerLevelAccess location, CallbackInfo ci) {
      this.sec$menuPlayer = inventory.player;
   }
   @Unique
   private RegistryAccess sec$registryAccess() {
      if (this.sec$menuPlayer != null) return this.sec$menuPlayer.level().registryAccess();
      var server = ServerLifecycleHooks.getCurrentServer();
      return server == null ? null : server.registryAccess();
   }
   @Unique
   private boolean sec$orbRejected;
   @Unique
   private boolean sec$unsafeInvestment;

   @Inject(
      method = {"m_6640_", "createResult"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 1
   )
   private void sec$reset(CallbackInfo ci) {
      this.sec$orbRejected = false;
      this.sec$unsafeInvestment = false;
      AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
      if (menu.slots.size() < 3) return;
      ItemStack base = menu.getSlot(0).getItem();
      ItemStack reagent = menu.getSlot(1).getItem();
      RegistryAccess access = sec$registryAccess();
      if (access == null || base.isEmpty() || reagent.isEmpty()) return;
      try {
         if (!OrbUpgrades.identity(reagent).explicit()
               && OrbUpgrades.resolveOrb(reagent, access).isEmpty()) return;
         // Native decoding may discard removed definitions or coerce malformed
         // counts. Validate a copy before any native recipe can rebuild them.
         com.blueeyespark.schoolequipment.grimoire.EquipmentPlanning.upgradesForPlanning(base.copy(), access);
      } catch (RuntimeException | LinkageError unsafeData) {
         this.sec$unsafeInvestment = true;
         menu.getSlot(2).set(ItemStack.EMPTY);
         ci.cancel();
      }
   }

   @Redirect(
      method = {"m_6640_", "createResult"},
      at = @At(
   value = "INVOKE",
   target = "Lio/redspace/ironsspellbooks/capabilities/magic/UpgradeData;getCount()I"
),
      require = 1
   )
   private int sec$replaceTotalLimit(UpgradeData data) {
      return 0;
   }

   @Redirect(
      method = {"m_6640_", "createResult"},
      at = @At(value = "INVOKE", target = "Lio/redspace/ironsspellbooks/capabilities/magic/UpgradeData;getUpgradeData(Lnet/minecraft/world/item/ItemStack;)Lio/redspace/ironsspellbooks/capabilities/magic/UpgradeData;"),
      require = 1
   )
   private UpgradeData sec$readUpgradeDataSafely(ItemStack stack) {
      RegistryAccess access = sec$registryAccess();
      return (UpgradeData) OrbUpgrades.read(stack, access).nativeUpgradeData();
   }

   @Redirect(
      method = {"m_6640_", "createResult"},
      at = @At(
   value = "INVOKE",
   target = "Lio/redspace/ironsspellbooks/capabilities/magic/UpgradeData;addUpgrade(Lnet/minecraft/world/item/ItemStack;Lio/redspace/ironsspellbooks/item/armor/UpgradeType;Ljava/lang/String;)Lio/redspace/ironsspellbooks/capabilities/magic/UpgradeData;"
),
      require = 1
   )
   private UpgradeData sec$checkCap(UpgradeData data, ItemStack stack, UpgradeType type, String slot) {
      RegistryAccess access = sec$registryAccess();
      // Addons may feed Iron's legacy cache a direct holder. Such a holder can
      // apply in memory but cannot be encoded into UpgradeData (it has no
      // registry key), corrupting the item for the next orb. Normalize it to
      // the live datapack holder resolved from the reagent before persisting.
      ItemStack reagent = ((AbstractContainerMenu)(Object)this).getSlot(1).getItem();
      var resolved = OrbUpgrades.resolveOrb(reagent, access);
      if (access != null && resolved.isEmpty()) {
         this.sec$orbRejected = true;
         return data;
      }
      UpgradeType persistentType = resolved.isPresent()
         ? (UpgradeType) resolved.get().value().nativeKey() : type;
      int cap = OrbUpgrades.cap(persistentType);
      if (cap < 0) {
         this.sec$orbRejected = data.getCount() >= ServerConfigs.MAX_UPGRADES.get();
      } else {
         this.sec$orbRejected = !OrbUpgrades.canAdd(data, persistentType);
      }

      return this.sec$orbRejected ? data : data.addUpgrade(stack, persistentType, slot);
   }

   @Inject(
      method = {"m_6640_", "createResult"},
      at = {@At("RETURN")},
      require = 1
   )
   private void sec$discardRejectedPreview(CallbackInfo ci) {
      // Preserve Iron's native anvil path for every normal orb/equipment pair.
      // If it rejected an orb, independently resolve that orb against the
      // menu player's live datapack registry. This covers addon schools whose
      // orb components/cache entries are unavailable on one logical side.
      AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
      if (this.sec$unsafeInvestment) {
         menu.getSlot(2).set(ItemStack.EMPTY);
         return;
      }
      ItemStack base = menu.getSlot(0).getItem();
      ItemStack reagent = menu.getSlot(1).getItem();
      if (base.isEmpty() || reagent.isEmpty()) return;

      RegistryAccess access = sec$registryAccess();
      OrbUpgrades.resolveOrb(reagent, access).ifPresent(type -> {
         if (!OrbUpgrades.canApplyTo(base)) return;
         // UpgradeData#getUpgradeData assumes a populated NBT payload. Some
         // addon Curios are valid upgrade targets but have no upgrade tag yet;
         // decoding that absent payload can throw before the first orb applies.
         String equipmentSlot = UpgradeUtils.getRelevantEquipmentSlot(base);
         com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData current = UpgradeData.hasUpgradeData(base)
            ? OrbUpgrades.read(base, access)
            : com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData.NONE;
         int cap = OrbUpgrades.cap(type.value());
         boolean capped = cap >= 0
            ? !OrbUpgrades.canAdd(current, type.value())
            : current.getTotalUpgrades() >= ServerConfigs.MAX_UPGRADES.get();
         if (capped) {
            menu.getSlot(2).set(ItemStack.EMPTY);
            return;
         }

         // Rebuild even when Iron's native path rejected the combination.
         // addUpgrade preserves all existing school upgrades on the item.
         ItemStack result = base.copy();
         current.addUpgrade(result, type, equipmentSlot);
         RelicProvenance.record(result, reagent, type, OrbUpgrades.count(OrbUpgrades.read(result, access), type.value()));
         menu.getSlot(2).set(result);
      });

      // The native Iron's path may already have produced the correct output.
      // Attach evidence only when the resulting definition count exceeds the
      // base item's count; repeated preview recalculation stays idempotent.
      ItemStack output = menu.getSlot(2).getItem();
      if (!output.isEmpty()) OrbUpgrades.resolveOrb(reagent, access).ifPresent(type -> {
         int before = UpgradeData.hasUpgradeData(base) ? OrbUpgrades.count(OrbUpgrades.read(base, access), type.value()) : 0;
         int after = OrbUpgrades.count(OrbUpgrades.read(output, access), type.value());
         if (after > before) RelicProvenance.record(output, reagent, type, after);
      });

      // A genuinely capped native orb must not leave a stale preview behind.
      if (this.sec$orbRejected && OrbUpgrades.resolveOrb(reagent, access).isEmpty()) {
         menu.getSlot(2).set(ItemStack.EMPTY);
      }
   }
}
