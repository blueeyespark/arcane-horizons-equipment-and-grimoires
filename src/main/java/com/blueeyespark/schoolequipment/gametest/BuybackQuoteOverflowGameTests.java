package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BuybackQuoteOverflowGameTests {
   @GameTest(template="empty") public static void maximumCatalogCostsSaturateBeforeIntegerConversion(GameTestHelper h){
      h.assertTrue(RelicBuybackService.catalogSalvageBase(Integer.MAX_VALUE,100)==300&&RelicBuybackService.catalogSalvageBase(Integer.MAX_VALUE,0)==300,"Catalog multiplication wrapped before salvage cap");h.succeed();
   }
   @GameTest(template="empty") public static void normalCatalogSalvageArithmeticIsUnchanged(GameTestHelper h){
      h.assertTrue(RelicBuybackService.catalogSalvageBase(850,40)==125&&RelicBuybackService.catalogSalvageBase(1,0)==1&&RelicBuybackService.catalogSalvageBase(5000,0)==300,"Ordinary catalog economics changed");h.succeed();
   }
   @GameTest(template="empty") public static void maximumEnchantLevelsSaturateWithoutWrapping(GameTestHelper h){
      h.assertTrue(RelicBuybackService.conventionalEnchantmentBase(42,List.of(Integer.MAX_VALUE))==300&&RelicBuybackService.conventionalEnchantmentBase(42,Collections.nCopies(100,Integer.MAX_VALUE))==300,"Extreme enchantment levels wrapped quote");h.succeed();
   }
   @GameTest(template="empty") public static void negativeAndZeroEnchantLevelsNeverAddPerEntryOrLevelBonus(GameTestHelper h){
      h.assertTrue(RelicBuybackService.conventionalEnchantmentBase(42,List.of(Integer.MIN_VALUE,-1,0))==42&&RelicBuybackService.conventionalEnchantmentBase(42,List.of(-1,1,0))==66,"Nonpositive enchant levels altered payout");h.succeed();
   }
   @GameTest(template="empty") public static void normalIronSharpnessOneQuoteRemainsSixtySixWithoutMutation(GameTestHelper h){
      var stack=new ItemStack(Items.IRON_SWORD);stack.enchant(Enchantments.SHARPNESS,1);var before=stack.save(new CompoundTag());
      h.assertTrue(RelicBuybackService.quote(stack)==66&&before.equals(stack.save(new CompoundTag())),"Legitimate iron Sharpness I quote or native item was changed");h.succeed();
   }
   @GameTest(template="empty") public static void malformedNegativeNativeLevelHasNoSalvageBonusAndIsNotRewritten(GameTestHelper h){
      var stack=new ItemStack(Items.IRON_SWORD);var row=new CompoundTag();row.putString("id","minecraft:sharpness");row.putInt("lvl",Integer.MIN_VALUE);var enchantments=new ListTag();enchantments.add(row);stack.getOrCreateTag().put("Enchantments",enchantments);var before=stack.save(new CompoundTag());
      h.assertTrue(RelicBuybackService.quote(stack)==42&&before.equals(stack.save(new CompoundTag())),"Invalid negative level created payout or was silently normalized");h.succeed();
   }
   @GameTest(template="empty") public static void extremeNativeLevelStillUsesExistingCapWithoutMutation(GameTestHelper h){
      var stack=new ItemStack(Items.IRON_SWORD);var row=new CompoundTag();row.putString("id","minecraft:sharpness");row.putInt("lvl",Integer.MAX_VALUE);var enchantments=new ListTag();enchantments.add(row);stack.getOrCreateTag().put("Enchantments",enchantments);var before=stack.save(new CompoundTag());
      h.assertTrue(RelicBuybackService.quote(stack)==300&&before.equals(stack.save(new CompoundTag())),"Extreme native tag escaped cap or was mutated");h.succeed();
   }
   @GameTest(template="empty") public static void multipleOrdinaryEnchantmentsKeepExistingBonusFormula(GameTestHelper h){
      h.assertTrue(RelicBuybackService.conventionalEnchantmentBase(42,List.of(1,3))==102&&RelicBuybackService.conventionalEnchantmentBase(180,List.of(5,3,3))==300,"Normal multi-enchantment arithmetic changed");h.succeed();
   }
}
