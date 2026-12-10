package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Clean-room acquisition explanation assembled from public registries and spell metadata. */
public final class SpellAcquisitionProfile {
   private SpellAcquisitionProfile() {}

   public static List<Component> tooltip(AbstractSpell spell, int targetLevel, int finalCost, boolean upgrade) {
      return tooltip(ItemStack.EMPTY, null, spell, targetLevel, finalCost, upgrade);
   }

   public static List<Component> tooltip(ItemStack master, ResourceLocation school, AbstractSpell spell, int targetLevel, int finalCost, boolean upgrade) {
      int level = Math.max(1, Math.min(targetLevel, spell.getMaxLevel()));
      SpellRarity rarity = spell.getRarity(level);
      List<Component> lines = new ArrayList<>();
      lines.add(Component.literal(upgrade ? "Upgrade acquisition analysis" : "Acquisition analysis").withStyle(ChatFormatting.GOLD));
      lines.add(Component.literal("Target: level " + level + " / " + spell.getMaxLevel() + " - " + rarity.name()).withStyle(rarity.getChatFormatting()));
      lines.add(Component.literal("Comparable ink tier: " + title(rarity.name()) + " Ink").withStyle(ChatFormatting.GRAY));
      lines.add(Component.literal(spell.allowCrafting() ? "Ordinary scroll crafting allowed" : "Not available through ordinary scroll crafting").withStyle(spell.allowCrafting() ? ChatFormatting.GREEN : ChatFormatting.RED));
      if (NativeSpellLearning.requiresLearning(spell)) lines.add(Component.literal("Native research must be completed").withStyle(ChatFormatting.RED));
      lines.add(Component.literal("Acquisition: " + InsightEconomy.difficultyLabel(spell)).withStyle(ChatFormatting.DARK_PURPLE));
      lines.add(Component.literal("Difficulty multiplier: x" + InsightEconomy.acquisitionMultiplier(spell)).withStyle(ChatFormatting.DARK_GRAY));
      lines.add(Component.literal("Rarity multiplier: x" + com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.insightCostMultiplier(rarity)).withStyle(ChatFormatting.DARK_GRAY));
      lines.add(Component.literal("Final Insight price: " + finalCost).withStyle(ChatFormatting.LIGHT_PURPLE));
      if (upgrade) {
         int ink = GrimoireUpgradeMaterials.required(rarity);
         lines.add(Component.literal(ink <= 0 ? "No ink required for this tier" : "Upgrade material: " + ink + " " + GrimoireUpgradeMaterials.label(rarity))
            .withStyle(ink <= 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
         lines.add(Component.literal("Exact-spell mastery can discount the Insight price.").withStyle(ChatFormatting.DARK_PURPLE));
      }
      List<String> exact = exactCarriers(master, school, spell.getSpellResource());
      if (!exact.isEmpty()) lines.add(Component.literal("Verified source: " + String.join(", ", exact)).withStyle(ChatFormatting.GREEN));
      else {
         List<String> carriers = possibleSchoolCarriers(spell.getSchoolType().getId());
         if (!carriers.isEmpty()) lines.add(Component.literal("Possible school carriers: " + String.join(", ", carriers)).withStyle(ChatFormatting.AQUA));
      }
      lines.add(Component.literal(spell.allowCrafting() ? "Scroll route: ordinary crafting is supported" : "Scroll route: loot, structure, mob, or addon-defined source").withStyle(ChatFormatting.GRAY));
      lines.add(Component.literal("A legitimate source learns its contained tier immediately or upgrades an owned copy.").withStyle(ChatFormatting.DARK_GRAY));
      return lines;
   }

   private static List<String> exactCarriers(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      if (master == null || master.isEmpty() || school == null) return List.of();
      return GrimoireData.sourceItemsForSpell(master, school, spell).stream()
         .map(BuiltInRegistries.ITEM::get).filter(item -> item != null && item != net.minecraft.world.item.Items.AIR)
         .map(SpellAcquisitionProfile::itemName).distinct().limit(4).toList();
   }

   private static List<String> possibleSchoolCarriers(ResourceLocation school) {
      return IronSpellBridge.INSTANCE.candidateBooks().stream()
         .filter(id -> IronSpellBridge.INSTANCE.guessSchoolForBook(id).filter(school::equals).isPresent())
         .sorted(Comparator.comparing(ResourceLocation::toString)).limit(4)
         .map(BuiltInRegistries.ITEM::get).filter(item -> item != null && item != net.minecraft.world.item.Items.AIR)
         .map(SpellAcquisitionProfile::itemName).toList();
   }

   private static String itemName(Item item) {
      return new ItemStack(item).getHoverName().getString();
   }

   private static String title(String value) {
      String lower = value.toLowerCase(java.util.Locale.ROOT);
      return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
   }
}
