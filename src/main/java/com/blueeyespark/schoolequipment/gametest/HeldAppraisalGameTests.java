package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.netty.buffer.Unpooled;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class HeldAppraisalGameTests {
   private static ItemStack book() { return new ItemStack(ModItems.MASTER_GRIMOIRE.get()); }
   private static boolean has(List<String> lines, String part) { return lines.stream().anyMatch(s -> s.contains(part)); }
   private static ItemStack modifier(double amount, AttributeModifier.Operation operation) {
      ItemStack item = new ItemStack(Items.STICK);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "fixture", amount, operation), EquipmentSlot.MAINHAND);
      return item;
   }
   private static void noNumbers(GameTestHelper h, EquipmentPlanning.Report report) {
      h.assertTrue(has(report.comparison(), "comparison unavailable") && report.comparison().stream().noneMatch(s -> s.contains("Infinity") || s.contains("NaN") || s.contains(" | target ")),
         "Unsafe or partial numeric comparison escaped");
   }
   @GameTest(template="empty") public static void directMainHandPreservesReceiptStackAndBook(GameTestHelper h) {
      var p = h.makeMockPlayer(); var book = book(); GrimoireData.setInsight(book, 300);
      var item = new ItemStack(Items.BOOKSHELF, 16); RelicBuybackService.markPurchase(item, 1600, "test:market");
      p.setItemSlot(EquipmentSlot.MAINHAND, item);
      var before = item.save(new CompoundTag()); var beforeBook = book.save(new CompoundTag());
      var report = EquipmentPlanning.inspectHeld(p, book, 0, -1);
      h.assertTrue(report.variant() == 1 && report.basis().contains("MAIN HAND") && report.slot().equals("mainhand")
         && has(report.details(), "stack count 16") && has(report.details(), "50 Insight") && report.choices().isEmpty()
         && before.equals(item.save(new CompoundTag())) && beforeBook.equals(book.save(new CompoundTag()))
         && p.getMainHandItem() == item, "Direct report changed receipt/items/currency or used a base example"); h.succeed();
   }
   @GameTest(template="empty") public static void directOffhandArmorUsesArmorAutoSlot(GameTestHelper h) {
      var p = h.makeMockPlayer(); var item = new ItemStack(Items.DIAMOND_CHESTPLATE); item.setDamageValue(19);
      p.setItemSlot(EquipmentSlot.OFFHAND, item); p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
      var before = item.save(new CompoundTag()); var report = EquipmentPlanning.inspectHeld(p, book(), 1, -1);
      h.assertTrue(report.slot().equals("chest") && report.basis().contains("OFFHAND") && has(report.comparison(), "delta 2.0000")
         && before.equals(item.save(new CompoundTag())) && p.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE),
         "Offhand armor report equipped gear or compared the wrong standard slot"); h.succeed();
   }
   @GameTest(template="empty") public static void directOffhandNonArmorDefaultsToOffhandAndManualSlotIsHonored(GameTestHelper h) {
      var p = h.makeMockPlayer(); p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
      h.assertTrue(EquipmentPlanning.inspectHeld(p, book(), 1, -1).slot().equals("offhand")
         && EquipmentPlanning.inspectHeld(p, book(), 1, EquipmentSlot.MAINHAND.ordinal()).slot().equals("mainhand"), "Hand/explicit comparison slot was ignored"); h.succeed();
   }
   @GameTest(template="empty") public static void emptyAndInvalidDirectRequestsDoNotInventOwnership(GameTestHelper h) {
      var p = h.makeMockPlayer(); var book = book(); var before = book.save(new CompoundTag());
      h.assertTrue(EquipmentPlanning.inspectHeld(p, book, 0, -1).basis().contains("empty")
         && EquipmentPlanning.inspectHeld(p, book, 2, -1).basis().contains("Invalid")
         && EquipmentPlanning.inspectHeld(p, book, 0, -2).basis().contains("Invalid")
         && EquipmentPlanning.inspectHeld(p, ItemStack.EMPTY, 0, -1).basis().contains("required")
         && before.equals(book.save(new CompoundTag())), "Invalid direct report fabricated ownership or initialized book data"); h.succeed();
   }
   @GameTest(template="empty") public static void refreshResolvesCurrentServerHandNotPriorItem(GameTestHelper h) {
      var p = h.makeMockPlayer(); var book = book(); p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
      var first = EquipmentPlanning.inspectHeld(p, book, 0, -1);
      p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND));
      var second = EquipmentPlanning.inspectHeld(p, book, 0, -1);
      h.assertTrue(has(first.details(), "Target ID: minecraft:stick") && has(second.details(), "Target ID: minecraft:diamond")
         && second.basis().contains("not a reserved item"), "Refresh used stale/client item evidence"); h.succeed();
   }
   @GameTest(template="empty") public static void malformedHeldUpgradeDataRemainsUnchangedAndUnknown(GameTestHelper h) {
      var p = h.makeMockPlayer(); var item = new ItemStack(Items.IRON_HELMET);
      item.getOrCreateTag().putString(UpgradeData.NBT, "not a native upgrade compound"); p.setItemSlot(EquipmentSlot.MAINHAND, item);
      var before = item.save(new CompoundTag()); var report = EquipmentPlanning.inspectHeld(p, book(), 0, -1);
      h.assertTrue(has(report.details(), "unresolved or malformed") && !has(report.details(), "Installed orbs: none")
         && before.equals(item.save(new CompoundTag())), "Malformed owned upgrades became empty or were rewritten"); h.succeed();
   }
   @GameTest(template="empty") public static void finiteAdditionOverflowFailsClosed(GameTestHelper h) {
      var item = modifier(Double.MAX_VALUE, AttributeModifier.Operation.ADDITION);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "second", Double.MAX_VALUE, AttributeModifier.Operation.ADDITION), EquipmentSlot.MAINHAND);
      noNumbers(h, EquipmentPlanning.inspect(h.makeMockPlayer(), item, ItemStack.EMPTY, EquipmentSlot.MAINHAND, 1, 2, "owned")); h.succeed();
   }
   @GameTest(template="empty") public static void finiteMultiplierOverflowFailsClosed(GameTestHelper h) {
      var item = modifier(Double.MAX_VALUE, AttributeModifier.Operation.MULTIPLY_TOTAL);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "second", 2, AttributeModifier.Operation.MULTIPLY_TOTAL), EquipmentSlot.MAINHAND);
      noNumbers(h, EquipmentPlanning.inspect(h.makeMockPlayer(), item, ItemStack.EMPTY, EquipmentSlot.MAINHAND, 1, 2, "owned")); h.succeed();
   }
   @GameTest(template="empty") public static void finiteDeltaOverflowFailsClosed(GameTestHelper h) {
      noNumbers(h, EquipmentPlanning.inspect(h.makeMockPlayer(), modifier(Double.MAX_VALUE, AttributeModifier.Operation.ADDITION),
         modifier(-Double.MAX_VALUE, AttributeModifier.Operation.ADDITION), EquipmentSlot.MAINHAND, 1, 2, "owned")); h.succeed();
   }
   @GameTest(template="empty") public static void finitePercentageOverflowFailsClosed(GameTestHelper h) {
      noNumbers(h, EquipmentPlanning.inspect(h.makeMockPlayer(), modifier(Double.MAX_VALUE, AttributeModifier.Operation.MULTIPLY_BASE),
         ItemStack.EMPTY, EquipmentSlot.MAINHAND, 1, 2, "owned")); h.succeed();
   }
   @GameTest(template="empty") public static void reportsSanitizeNamesAndAllBoundedText(GameTestHelper h) {
      var p = h.makeMockPlayer(); var item = new ItemStack(Items.STICK);
      item.setHoverName(Component.literal("\u00a7cFalse\nname\u202e")); p.setItemSlot(EquipmentSlot.MAINHAND, item);
      var before = item.save(new CompoundTag()); var report = EquipmentPlanning.inspectHeld(p, book(), 0, -1);
      var text = new ArrayList<>(report.details()); text.addAll(report.comparison()); text.add(report.title()); text.add(report.basis());
      h.assertTrue(text.stream().noneMatch(s -> s.contains("\u00a7") || s.contains("\n") || s.contains("\u202e"))
         && before.equals(item.save(new CompoundTag())), "Hostile name reached report or native name was rewritten");
      var choice = new EquipmentPlanning.OrbChoice(ResourceLocation.tryParse("test:orb"), "\u00a7cLabel\n\u202e" + "x".repeat(600), 1);
      h.assertTrue(choice.name().length() <= 128 && !choice.name().contains("\u00a7") && !choice.name().contains("\n") && !choice.name().contains("\u202e"), "Orb label bypassed sanitizer"); h.succeed();
   }
   @GameTest(template="empty") public static void heldRequestRoundTripsWithoutNativeItemPayload(GameTestHelper h) {
      var packet = new RequestHeldAppraisalPacket(UUID.randomUUID(), UUID.randomUUID(), 1, -1);
      var b = new FriendlyByteBuf(Unpooled.buffer());
      try { RequestHeldAppraisalPacket.encode(packet, b); h.assertTrue(RequestHeldAppraisalPacket.decode(b).equals(packet) && b.readableBytes() == 0, "Held request lost identity or had unexpected item payload"); }
      finally { b.release(); } h.succeed();
   }
   @GameTest(template="empty") public static void invalidHeldWireSelectionsAreRejected(GameTestHelper h) {
      int rejected = 0;
      for (int[] pair : new int[][]{{-1,-1},{2,-1},{0,-2},{0,EquipmentSlot.values().length},{Integer.MAX_VALUE,-1}}) {
         var b = new FriendlyByteBuf(Unpooled.buffer());
         try { b.writeUUID(UUID.randomUUID()); b.writeUUID(UUID.randomUUID()); b.writeVarInt(pair[0]); b.writeVarInt(pair[1]); RequestHeldAppraisalPacket.decode(b); }
         catch (IllegalArgumentException expected) { rejected++; } finally { b.release(); }
      }
      h.assertTrue(rejected == 5, "Invalid held wire selection accepted"); h.succeed();
   }
   @GameTest(template="empty") public static void directReportWireContainsOnlyBoundedDescriptiveEvidence(GameTestHelper h) {
      var p = h.makeMockPlayer(); p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
      var packet = new EquipmentPlanningSnapshotPacket(UUID.randomUUID(), UUID.randomUUID(), EquipmentPlanning.inspectHeld(p, book(), 0, -1));
      var b = new FriendlyByteBuf(Unpooled.buffer());
      try { EquipmentPlanningSnapshotPacket.encode(packet,b); var decoded = EquipmentPlanningSnapshotPacket.decode(b);
         h.assertTrue(packet.equals(decoded) && decoded.report().choices().isEmpty() && b.readableBytes() == 0, "Direct response lost correlation/evidence or exposed plan actions");
      } finally { b.release(); } h.succeed();
   }
}
