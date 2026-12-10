package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ShopInventoryObservation;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopInventory189GameTests {
   @GameTest(template="empty") public static void unchangedCopiesDoNotInvalidateSelection(GameTestHelper h){var observation=new ShopInventoryObservation();var stack=new ItemStack(Items.IRON_SWORD);observation.observe(List.of(stack));h.assertTrue(!observation.observe(List.of(stack.copy())),"Equal inventory snapshots churned the buyback list");h.succeed();}
   @GameTest(template="empty") public static void movingItemToAnotherSlotIsDetected(GameTestHelper h){var observation=new ShopInventoryObservation();var stack=new ItemStack(Items.IRON_SWORD);observation.observe(List.of(stack,ItemStack.EMPTY));h.assertTrue(observation.observe(List.of(ItemStack.EMPTY,stack)),"Moved sale item retained its old slot selection");h.succeed();}
   @GameTest(template="empty") public static void countChangeIsDetected(GameTestHelper h){var observation=new ShopInventoryObservation();var stack=new ItemStack(Items.ARROW,12);observation.observe(List.of(stack));stack.shrink(1);h.assertTrue(observation.observe(List.of(stack)),"Stack count changed without invalidating the display");h.succeed();}
   @GameTest(template="empty") public static void damageAndNameChangesAreDetected(GameTestHelper h){var stack=new ItemStack(Items.IRON_SWORD);var observation=new ShopInventoryObservation();observation.observe(List.of(stack));stack.setDamageValue(4);h.assertTrue(observation.observe(List.of(stack)),"Changed durability retained a stale quote");stack.setHoverName(Component.literal("Changed item"));h.assertTrue(observation.observe(List.of(stack)),"Changed item NBT retained a stale quote");h.succeed();}
   @GameTest(template="empty") public static void laterMutationDoesNotChangeTheRecordedBaseline(GameTestHelper h){var stack=new ItemStack(Items.IRON_SWORD);var observation=new ShopInventoryObservation();observation.observe(List.of(stack));stack.getOrCreateTag().putInt("CustomTradeState",7);h.assertTrue(observation.observe(List.of(stack)),"Baseline aliased the inventory's mutable NBT");h.succeed();}
   @GameTest(template="empty") public static void localSaleCheckRejectsEmptyOrChangedStacks(GameTestHelper h){var old=new ItemStack(Items.IRON_SWORD);var changed=old.copy();changed.setDamageValue(2);h.assertTrue(!ShopInventoryObservation.matches(old,ItemStack.EMPTY)&&!ShopInventoryObservation.matches(old,changed)&&ShopInventoryObservation.matches(old,old.copy()),"Local exact-stack preflight accepted a missing or changed sale item");h.succeed();}
}
