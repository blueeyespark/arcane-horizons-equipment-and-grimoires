package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Inventory-backed material requirements for Insight-purchased spell levels. */
public final class GrimoireUpgradeMaterials {
   private GrimoireUpgradeMaterials() {}

   public static int required(SpellRarity rarity) {
      return ArcaneHorizonsConfig.upgradeInkRequired(rarity);
   }

   public static Item ink(SpellRarity rarity) {
      return switch (rarity) {
         case UNCOMMON -> ItemRegistry.INK_UNCOMMON.get();
         case RARE -> ItemRegistry.INK_RARE.get();
         case EPIC -> ItemRegistry.INK_EPIC.get();
         case LEGENDARY -> ItemRegistry.INK_LEGENDARY.get();
         case COMMON -> ItemRegistry.INK_COMMON.get();
         // Do not silently bill Common Ink for an addon-provided ultra rarity.
         // Optional provider items are looked up only if actually registered.
         default -> optionalExtendedInk(rarity);
      };
   }

   private static Item optionalExtendedInk(SpellRarity rarity) {
      if (rarity == null) return Items.AIR;
      String name = rarity.name().toLowerCase(java.util.Locale.ROOT);
      if (!java.util.Set.of("mythic", "ancient", "divine").contains(name)) return Items.AIR;
      ResourceLocation id = new ResourceLocation("beyond_legendary", name + "_ink");
      return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : Items.AIR;
   }

   public static boolean available(SpellRarity rarity) {
      return rarity != null && ink(rarity) != Items.AIR;
      };
   }

   public static int count(Player player, SpellRarity rarity) {
      Item item = ink(rarity);
      if (item == Items.AIR) return 0;
      long found = 0;
      for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (stack.is(item)) found += Math.max(0, stack.getCount());
      }
      return (int)Math.min(Integer.MAX_VALUE, found);
   }

   public static boolean has(Player player, SpellRarity rarity) {
      return available(rarity) && (player.getAbilities().instabuild || count(player, rarity) >= required(rarity));
   }

   public static boolean consume(Player player, SpellRarity rarity) {
      if (!available(rarity)) return false;
      int remaining = required(rarity);
      if (remaining <= 0 || player.getAbilities().instabuild) return true;
      if (count(player, rarity) < remaining) return false;
      Item item = ink(rarity);
      for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (!stack.is(item)) continue;
         int taken = Math.min(remaining, stack.getCount());
         stack.shrink(taken);
         remaining -= taken;
      }
      return remaining == 0;
   }

   public static String label(SpellRarity rarity) {
      String lower = rarity.name().toLowerCase(java.util.Locale.ROOT);
      return Character.toUpperCase(lower.charAt(0)) + lower.substring(1) + " Ink";
   }
}
