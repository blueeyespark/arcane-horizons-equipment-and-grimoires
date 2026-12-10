package com.blueeyespark.schoolequipment.item;

import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.village.VillagerTradesEvent;

public final class SlotUpgradeTradeEvents {
   private SlotUpgradeTradeEvents() {
   }

   public static void addTrades(VillagerTradesEvent event) {
      if (event.getType() == VillagerProfession.LIBRARIAN) {
         event.getTrades().computeIfAbsent(5, ignored -> new ArrayList<>()).add(slotUpgradeTrade());
      }
   }

   /** Kept as one stable listing so both Forge's pool and integration tests use
    * the exact same offer definition. */
   public static VillagerTrades.ItemListing slotUpgradeTrade() {
      return (trader, random) -> new MerchantOffer(new ItemStack(Items.EMERALD, 24),
         new ItemStack(Items.AMETHYST_SHARD, 8),
         new ItemStack((ItemLike)ModItems.ACCESSORY_SLOT_UPGRADE.get()), 1, 30, 0.05F);
   }
}
