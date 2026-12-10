package com.blueeyespark.schoolequipment.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Vanilla/Forge observations that feed the unified ledger without changing recipes or outputs. */
public final class ResearchLedgerEvents {
   private ResearchLedgerEvents() {}

   public static void crafted(PlayerEvent.ItemCraftedEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      ItemStack stack = event.getCrafting();
      if (stack.isEmpty()) return;
      var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      // Keep the ledger useful and compact: record magic-provider output and our own artifacts.
      String namespace = id.getNamespace();
      if ("minecraft".equals(namespace) && !stack.hasTag()) return;
      ResearchLedger.record(player, ResearchLedger.Domain.CRAFTING, "item_crafted", id,
         Math.max(1, stack.getCount()), "Forge crafting result observed; recipe and item ownership remain with " + namespace);
   }
}
