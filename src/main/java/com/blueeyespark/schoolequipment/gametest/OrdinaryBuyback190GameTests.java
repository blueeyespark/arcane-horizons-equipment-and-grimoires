package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayerFactory;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class OrdinaryBuyback190GameTests {
   private static ItemStack book(int balance){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());GrimoireData.setInsight(book,balance);return book;}
   @GameTest(template="empty") public static void rottenFleshAndCommonMaterialsEarnPoints(GameTestHelper h){for(var item:new Item[]{Items.ROTTEN_FLESH,Items.BONE,Items.STRING,Items.COBBLESTONE,Items.OAK_LOG,Items.WHEAT,Items.WHEAT_SEEDS,Items.RED_DYE,Items.BREAD,Items.EMERALD})h.assertTrue(RelicBuybackService.quote(new ItemStack(item))==1,"Ordinary item lacks the one-point floor: "+item);h.succeed();}
   @GameTest(template="empty") public static void nativeEquipmentKeepsItsExistingValue(GameTestHelper h){h.assertTrue(RelicBuybackService.quote(new ItemStack(Items.IRON_SWORD))==42,"Ordinary fallback replaced equipment salvage");h.succeed();}
   @GameTest(template="empty") public static void zeroAndMalformedReceiptsCannotUseTheFallback(GameTestHelper h){var paid=new ItemStack(Items.ROTTEN_FLESH,16);RelicBuybackService.markPurchase(paid,1,"test");h.assertTrue(RelicBuybackService.quote(paid)==0,"Rounded-zero return fell through to ordinary salvage");paid.getTag().putString(RelicBuybackService.ROOT,"invalid");h.assertTrue(RelicBuybackService.quote(paid)==0,"Malformed receipt fell through to ordinary salvage");h.succeed();}
   @GameTest(template="empty") public static void positiveReceiptsRetainTheirRefund(GameTestHelper h){var stack=new ItemStack(Items.ROTTEN_FLESH,16);RelicBuybackService.markPurchase(stack,320,"test");h.assertTrue(RelicBuybackService.quote(stack)==10,"Ordinary floor overrode the recorded per-item refund");h.succeed();}
   @GameTest(template="empty") public static void namedLootCanSellWithoutChangingItsData(GameTestHelper h){var stack=new ItemStack(Items.ROTTEN_FLESH);stack.setHoverName(Component.literal("Loot"));var before=stack.save(new CompoundTag());h.assertTrue(RelicBuybackService.quote(stack)==1&&before.equals(stack.save(new CompoundTag())),"Named ordinary item rejected or mutated by appraisal");h.succeed();}
   @GameTest(template="empty") public static void filledContainerIsNotOnePointLoot(GameTestHelper h){var chest=new ItemStack(Items.CHEST);var contents=new ListTag();var stored=new ItemStack(Items.DIAMOND,32).save(new CompoundTag());stored.putByte("Slot",(byte)0);contents.add(stored);var block=new CompoundTag();block.put("Items",contents);chest.getOrCreateTag().put("BlockEntityTag",block);var before=chest.save(new CompoundTag());h.assertTrue(RelicBuybackService.quote(chest)==0&&before.equals(chest.save(new CompoundTag())),"Container contents were sold or rewritten as ordinary loot");h.succeed();}
   @GameTest(template="empty") public static void rottenFleshSaleConsumesOneAndCreditsExactlyOne(GameTestHelper h){var player=FakePlayerFactory.getMinecraft(h.getLevel());player.getInventory().clearContent();var book=book(10);var stack=new ItemStack(Items.ROTTEN_FLESH,16);player.getInventory().setItem(0,book);player.getInventory().setItem(1,stack);var result=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH),RelicBuybackService.fingerprint(stack),1);h.assertTrue(result.success()&&stack.getCount()==15&&GrimoireData.insight(book)==11,"Ordinary sale did not atomically consume one and credit one");h.succeed();}
   @GameTest(template="empty") public static void changedLootAndFullBalanceDoNotConsumeItems(GameTestHelper h){var player=FakePlayerFactory.getMinecraft(h.getLevel());player.getInventory().clearContent();var book=book(Integer.MAX_VALUE);var stack=new ItemStack(Items.ROTTEN_FLESH,4);player.getInventory().setItem(0,book);player.getInventory().setItem(1,stack);String fingerprint=RelicBuybackService.fingerprint(stack);var full=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH),fingerprint,1);h.assertTrue(full.status()==RelicBuybackService.SaleStatus.INSIGHT_FULL&&stack.getCount()==4,"Overflow consumed ordinary loot");stack.shrink(1);var stale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH),fingerprint,1);h.assertTrue(stale.status()==RelicBuybackService.SaleStatus.ITEM_CHANGED&&stack.getCount()==3,"Stale loot identity consumed another item");h.succeed();}
}
