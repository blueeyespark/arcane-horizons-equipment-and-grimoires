package com.blueeyespark.schoolequipment.item;

import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** Reversible, exploit-safe ownership service for permanent Arcane Horizons Curios slots. */
public final class SlotUpgradeReclamation {
   public static final UUID NO_UPGRADE = new UUID(0, 0);
   private static final String RECEIPTS = "ArcaneHorizonsSlotUpgrades";
   private SlotUpgradeReclamation() {}

   public record Entry(String slot, int installed, int totalSlots, boolean removable, UUID upgradeId, int buyback) {}
   public enum Result { SUCCESS, CURIOS_UNAVAILABLE, UNKNOWN_SLOT, NONE_OWNED, SLOT_OCCUPIED, COMMIT_FAILED,
                        STALE_UPGRADE, PRICE_CHANGED, INSIGHT_FULL, SERVER_ONLY }

   /** Server-owned display data: Curios syncs modifiers to clients as transient,
    * so a client cannot derive persistent upgrade ownership from its capability. */
   public static List<Entry> entries(Player player) {
      if (player.level().isClientSide) return List.of();
      Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
      if (inventory.isEmpty()) return List.of();
      List<Entry> result = new ArrayList<>();
      inventory.get().getCurios().forEach((slot, handler) -> {
         List<AttributeModifier> upgrades = owned(handler);
         UUID id = upgrades.isEmpty() ? NO_UPGRADE : upgrades.get(upgrades.size() - 1).getId();
         int total = handler.getSlots();
         if (total > 0 || !upgrades.isEmpty()) result.add(new Entry(slot, upgrades.size(), total,
            !upgrades.isEmpty() && canRemove(handler, id), id,
            upgrades.isEmpty() ? 0 : RelicBuybackService.quote(returnedUpgrade(player, slot, id))));
      });
      result.sort(Comparator.comparing((Entry entry) -> entry.installed() == 0).thenComparing(Entry::slot));
      return List.copyOf(result);
   }

   public static Result reclaim(Player player, String slot) {
      return reclaim(player, slot, null);
   }

   public static Result reclaim(Player player, String slot, UUID expectedId) {
      Removal removal = remove(player, slot, expectedId, -1);
      if (removal.result() != Result.SUCCESS) return removal.result();
      if (!player.getInventory().add(removal.item())) player.drop(removal.item(), false);
      return Result.SUCCESS;
   }

   public static Result sell(Player player, ItemStack master, String slot, UUID expectedId, int expectedPrice) {
      if (!master.is(ModItems.MASTER_GRIMOIRE.get()) || expectedPrice <= 0) return Result.PRICE_CHANGED;
      if ((long)GrimoireData.insight(master) + expectedPrice > Integer.MAX_VALUE) return Result.INSIGHT_FULL;
      Removal removal = remove(player, slot, expectedId, expectedPrice);
      if (removal.result() != Result.SUCCESS) return removal.result();
      GrimoireData.addInsight(master, expectedPrice, "Sold installed " + slot + " slot upgrade");
      return Result.SUCCESS;
   }

   private record Removal(Result result, ItemStack item) {
      private Removal(Result result) { this(result, ItemStack.EMPTY); }
   }

   private static Removal remove(Player player, String slot, UUID expectedId, int expectedPrice) {
      if (player.level().isClientSide) return new Removal(Result.SERVER_ONLY);
      Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
      if (inventory.isEmpty()) return new Removal(Result.CURIOS_UNAVAILABLE);
      Optional<ICurioStacksHandler> resolved = inventory.get().getStacksHandler(slot);
      if (resolved.isEmpty()) return new Removal(Result.UNKNOWN_SLOT);
      ICurioStacksHandler handler = resolved.get();
      List<AttributeModifier> owned = owned(handler);
      if (owned.isEmpty()) return new Removal(Result.NONE_OWNED);

      AttributeModifier modifier = owned.get(owned.size() - 1);
      if (expectedId != null && !modifier.getId().equals(expectedId)) return new Removal(Result.STALE_UPGRADE);
      if (!canRemove(handler, modifier.getId())) return new Removal(Result.SLOT_OCCUPIED);
      ItemStack returned = returnedUpgrade(player, slot, modifier.getId());
      if (expectedPrice >= 0 && RelicBuybackService.quote(returned) != expectedPrice) return new Removal(Result.PRICE_CHANGED);
      int after = projectedCapacity(handler, modifier.getId());
      inventory.get().removeSlotModifier(slot, modifier.getId());
      Optional<ICurioStacksHandler> updated = inventory.get().getStacksHandler(slot);
      if (updated.isEmpty() || updated.get().getSlots() != after || updated.get().getModifiers().containsKey(modifier.getId())) {
         inventory.get().addPermanentSlotModifier(slot, modifier.getId(), modifier.getName(), modifier.getAmount(), modifier.getOperation());
         return new Removal(Result.COMMIT_FAILED);
      }
      receipts(player, false).remove(modifier.getId().toString());
      return new Removal(Result.SUCCESS, returned);
   }

   /** Keep the one-item purchase receipt through installation and player death.
    * Old SEC upgrades without a receipt remain returnable at the salvage quote. */
   public static void rememberInstalledUpgrade(Player player, UUID id, ItemStack consumed) {
      if (player.level().isClientSide || !consumed.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())) return;
      ItemStack single = consumed.copy(); single.setCount(1);
      receipts(player, true).put(id.toString(), single.save(new CompoundTag()));
   }

   private static CompoundTag receipts(Player player, boolean create) {
      CompoundTag data = player.getPersistentData();
      if (create && !data.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
      if (create && !persisted.contains(RECEIPTS, Tag.TAG_COMPOUND)) persisted.put(RECEIPTS, new CompoundTag());
      return persisted.getCompound(RECEIPTS);
   }

   private static ItemStack returnedUpgrade(Player player, String slot, UUID id) {
      ItemStack returned = ItemStack.of(receipts(player, false).getCompound(id.toString()));
      if (!returned.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())) returned = new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get());
      returned.setCount(1);
      returned.getOrCreateTag().putString("SecSelectedCurioSlotId", slot);
      return returned;
   }

   private static List<AttributeModifier> owned(ICurioStacksHandler handler) {
      return handler.getPermanentModifiers().stream()
         .filter(modifier -> SlotUpgradeIdentity.isOwnedModifierName(modifier.getName()))
         .filter(modifier -> modifier.getOperation() == AttributeModifier.Operation.ADDITION && modifier.getAmount() == 1.0D)
         .sorted(Comparator.comparing(modifier -> modifier.getId().toString())).toList();
   }

   private static boolean canRemove(ICurioStacksHandler handler, UUID id) {
      int before = handler.getSlots(), after = projectedCapacity(handler, id);
      if (after < 0 || after > before || projectedCapacity(handler, null) != before) return false;
      // Multipliers from other mods can make one +1 upgrade worth several slots.
      // Check every disappearing equipment AND cosmetic position before removal.
      for (int index = after; index < before; index++) {
         if (!handler.getStacks().getStackInSlot(index).isEmpty() || !handler.getCosmeticStacks().getStackInSlot(index).isEmpty()) return false;
      }
      return true;
   }

   private static int projectedCapacity(ICurioStacksHandler handler, UUID omitted) {
      CompoundTag sync = handler.getSyncTag();
      if (!sync.contains("BaseSize", Tag.TAG_INT)) return -1;
      int base = sync.getInt("BaseSize");
      double size = base;
      for (AttributeModifier modifier : handler.getModifiersByOperation(AttributeModifier.Operation.ADDITION))
         if (!modifier.getId().equals(omitted)) size += modifier.getAmount();
      for (AttributeModifier modifier : handler.getModifiersByOperation(AttributeModifier.Operation.MULTIPLY_BASE))
         if (!modifier.getId().equals(omitted)) size += base * modifier.getAmount();
      for (AttributeModifier modifier : handler.getModifiersByOperation(AttributeModifier.Operation.MULTIPLY_TOTAL))
         if (!modifier.getId().equals(omitted)) size *= modifier.getAmount();
      return Double.isFinite(size) ? (int)Math.max(0, size) : -1;
   }
}
