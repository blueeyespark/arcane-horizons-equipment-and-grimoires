package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class InsightPages225GameTests {
   private static ItemStack book(int balance){var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.setInsight(b,balance);return b;}
   @GameTest(template="empty") public static void billionBalancePaysWorkshopChainExactly(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RichUnlock"));var b=book(1_000_063_462);UUID id=UUID.randomUUID();GrimoireData.persistBookId(b,id);actor.getInventory().setItem(0,b);var vault=new BookVaults();
      h.assertTrue(vault.create(actor.getUUID()),"Setup failed");
      h.assertTrue(!BookServices.unlockInsight(actor,id,BookServices.Service.ANVIL,vault.view(actor.getUUID()).revision(),BookServices.RULE_VERSION,vault).success()&&GrimoireData.insight(b)==1_000_063_462,"Prerequisite failure charged balance");
      for(var service:new BookServices.Service[]{BookServices.Service.CRAFTING,BookServices.Service.ANVIL})h.assertTrue(BookServices.unlockInsight(actor,id,service,vault.view(actor.getUUID()).revision(),BookServices.RULE_VERSION,vault).success(),"High balance rejected valid unlock");
      h.assertTrue(GrimoireData.insight(b)==1_000_062_912&&vault.view(actor.getUUID()).anvil(),"High balance debit wrapped or charged wrong amount");h.succeed();
   }
   @GameTest(template="empty") public static void exactCreditFitsLimitAndRejectsOverflowWithoutMutation(GameTestHelper h){
      var b=book(Integer.MAX_VALUE-25);h.assertTrue(GrimoireData.tryAddInsightExact(b,25,"Exact fit")&&GrimoireData.insight(b)==Integer.MAX_VALUE,"Exact fit rejected");var before=b.save(new CompoundTag());
      h.assertTrue(!GrimoireData.tryAddInsightExact(b,1,"Too much")&&before.equals(b.save(new CompoundTag())),"Overflow changed book or journal");h.assertTrue(GrimoireData.spendInsight(b,400)&&GrimoireData.insight(b)==Integer.MAX_VALUE-400,"Maximum balance cannot spend");h.succeed();
   }
   @GameTest(template="empty") public static void crystalKeepsFullSourceWhenOnlyPartialCreditFits(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"CrystalAudit"));var b=book(Integer.MAX_VALUE-1);actor.getInventory().setItem(1,b);
      var crystal=(com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem)ModItems.ARCANE_INSIGHT_CRYSTAL.get();var held=new ItemStack(crystal,2);actor.setItemInHand(InteractionHand.MAIN_HAND,held);var before=b.save(new CompoundTag());
      crystal.use(h.getLevel(),actor,InteractionHand.MAIN_HAND);h.assertTrue(held.getCount()==2&&before.equals(b.save(new CompoundTag())),"Partial crystal credit consumed source");h.succeed();
   }
   @GameTest(template="empty") public static void crystalCreditsAndConsumesExactlyOnce(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"CrystalFit"));var b=book(Integer.MAX_VALUE-25);actor.getInventory().setItem(1,b);var crystal=(com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem)ModItems.ARCANE_INSIGHT_CRYSTAL.get();var held=new ItemStack(crystal,2);actor.setItemInHand(InteractionHand.MAIN_HAND,held);
      crystal.use(h.getLevel(),actor,InteractionHand.MAIN_HAND);h.assertTrue(held.getCount()==1&&GrimoireData.insight(b)==Integer.MAX_VALUE,"Exact crystal fit failed");crystal.use(h.getLevel(),actor,InteractionHand.MAIN_HAND);h.assertTrue(held.getCount()==1&&GrimoireData.insight(b)==Integer.MAX_VALUE,"Full balance consumed another crystal");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedCreditPreservesMalformedData(GameTestHelper h){
      var b=book(9);GrimoireData.root(b).putString("ArcaneInsight","unknown");var before=b.save(new CompoundTag());h.assertTrue(!GrimoireData.tryAddInsightExact(b,25,"Unsupported")&&before.equals(b.save(new CompoundTag())),"Malformed balance was overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void refundPreservesPurchasedLevelsUntilFullValueFits(GameTestHelper h){
      var b=book(Integer.MAX_VALUE-5);var school=new ResourceLocation("irons_spellbooks:blood");var spell=new ResourceLocation("irons_spellbooks:acupuncture");GrimoireData.setSpellLevel(b,school,spell,2);GrimoireData.recordPurchase(b,school,spell,1,2,100);var before=b.save(new CompoundTag());
      h.assertTrue(GrimoireData.refundPurchases(b,school,spell,50)==-1&&before.equals(b.save(new CompoundTag())),"Unpayable refund erased purchases");GrimoireData.spendInsight(b,50);h.assertTrue(GrimoireData.refundPurchases(b,school,spell,50)==50&&GrimoireData.spellLevel(b,school,spell)==1&&GrimoireData.refundableSpent(b,school,spell)==0&&GrimoireData.insight(b)==Integer.MAX_VALUE-5,"Refund failed after headroom was freed");h.succeed();
   }
   @GameTest(template="empty") public static void displayNeverRoundsBalanceAboveActualValue(GameTestHelper h){
      h.assertTrue(InsightAmounts.exact(Integer.MAX_VALUE).equals("2,147,483,647")&&InsightAmounts.compact(Integer.MAX_VALUE).equals("2.14B")&&InsightAmounts.compact(999_999_999).equals("999.99M")&&InsightAmounts.compact(1_000_063_462).equals("1.00B"),"Large balances displayed inaccurately");h.succeed();
   }
   @GameTest(template="empty") public static void workshopPrerequisiteNavigationMatchesServerRules(GameTestHelper h){
      for(var s:BookServices.Service.values()){var parent=BookUnlockRules.prerequisiteService(s);h.assertTrue(parent!=s,"Prerequisite cycle");h.assertTrue((parent==null)==BookUnlockRules.prerequisiteMet(s,false,false),"Navigation disagrees with server prerequisites");if(parent!=null)h.assertTrue(BookUnlockRules.prerequisiteService(parent)!=s,"Two-step cycle");}h.succeed();
   }
}
