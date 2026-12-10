package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.item.SlotUpgradeIdentity;
import com.blueeyespark.schoolequipment.item.SlotUpgradeReclamation;
import com.blueeyespark.schoolequipment.network.ReclaimSlotUpgradePacket;
import com.blueeyespark.schoolequipment.network.SlotUpgradeSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SlotUpgradeGameTests {
   private SlotUpgradeGameTests() {}

   @GameTest(template = "empty")
   public static void serverSlotSnapshotRetainsOwnershipLostByCuriosSync(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
      String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
      UUID owned = SlotUpgradeIdentity.id(slot, 400);
      inventory.addPermanentSlotModifier(slot, owned, SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      var handler = inventory.getStacksHandler(slot).orElseThrow();
      var clientView = new CurioStacksHandler(null, slot, 0, true, true, true, ICurio.DropRule.DEFAULT);
      clientView.applySyncTag(handler.getSyncTag());
      helper.assertTrue(clientView.getModifiers().containsKey(owned) && clientView.getPermanentModifiers().isEmpty(),
         "Test no longer reproduces Curios losing the persistent distinction during client sync");

      var packet = SlotUpgradeSnapshotPacket.from(UUID.randomUUID(), player);
      FriendlyByteBuf wire = new FriendlyByteBuf(Unpooled.buffer());
      try {
         SlotUpgradeSnapshotPacket.encode(packet, wire);
         var decoded = SlotUpgradeSnapshotPacket.decode(wire);
         helper.assertTrue(decoded.equals(packet), "Slot snapshot lost counts, quotes or upgrade identity in transit");
         var entry = decoded.entries().stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow();
         helper.assertTrue(entry.installed() == 1 && entry.upgradeId().equals(owned) && entry.removable(), "Installed upgrade missing from server display");
         long visible = inventory.getCurios().values().stream().filter(h -> h.getSlots() > 0).count();
         helper.assertTrue(decoded.entries().size() == visible, "Snapshot hid base slot types instead of displaying them as protected");
      } finally { wire.release(); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void slotSalesPayOnceAndProtectBaseAndForeignSlots(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
      String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
      int base = inventory.getStacksHandler(slot).orElseThrow().getSlots();
      UUID foreign = UUID.randomUUID();
      inventory.addPermanentSlotModifier(slot, foreign, "another mod's upgrade", 1, AttributeModifier.Operation.ADDITION);
      inventory.addPermanentSlotModifier(slot, SlotUpgradeIdentity.id(slot, 410), SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      inventory.addPermanentSlotModifier(slot, SlotUpgradeIdentity.id(slot, 411), SlotUpgradeIdentity.LEGACY_MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      var entry = SlotUpgradeReclamation.entries(player).stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow();
      int quote = entry.buyback();
      helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, entry.upgradeId(), quote) == SlotUpgradeReclamation.Result.SUCCESS, "Installed upgrade sale failed");
      helper.assertTrue(GrimoireData.insight(master) == quote, "Sale did not credit exactly its displayed Insight quote");
      helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, entry.upgradeId(), quote) == SlotUpgradeReclamation.Result.STALE_UPGRADE,
         "Replay sold another upgrade under the old identity");
      helper.assertTrue(GrimoireData.insight(master) == quote, "Replay minted Insight");
      var next = SlotUpgradeReclamation.entries(player).stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow();
      helper.assertTrue(next.installed() == 1 && SlotUpgradeReclamation.sell(player, master, slot, next.upgradeId(), next.buyback()) == SlotUpgradeReclamation.Result.SUCCESS,
         "Legacy/current upgrade left behind after sale");
      var protectedEntry = SlotUpgradeReclamation.entries(player).stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow();
      helper.assertTrue(protectedEntry.installed() == 0 && !protectedEntry.removable() && protectedEntry.totalSlots() == base + 1, "Base or foreign slot was removed");
      helper.assertTrue(inventory.getStacksHandler(slot).orElseThrow().getModifiers().containsKey(foreign), "Sale removed another mod's modifier");
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot) == SlotUpgradeReclamation.Result.NONE_OWNED, "Base capacity became refundable");
      inventory.getStacksHandler(slot).orElseThrow().addTransientModifier(new AttributeModifier(UUID.randomUUID(), SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION));
      helper.assertTrue(SlotUpgradeReclamation.entries(player).stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow().installed() == 0,
         "A transient item-supplied modifier was mistaken for a permanent owned upgrade");
      helper.assertTrue(player.getInventory().items.stream().noneMatch(s -> s.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())), "Insight sale also returned a physical upgrade");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void installedUpgradePreservesPurchaseReceiptAndRejectsChangedQuotes(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
      String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
      UUID id = SlotUpgradeIdentity.id(slot, 420);
      ItemStack purchase = new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get());
      RelicBuybackService.markPurchase(purchase, 600, "gametest");
      inventory.addPermanentSlotModifier(slot, id, SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      SlotUpgradeReclamation.rememberInstalledUpgrade(player, id, purchase);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, id, 60) == SlotUpgradeReclamation.Result.PRICE_CHANGED, "Stale quote was accepted");
      helper.assertTrue(GrimoireData.insight(master) == 0 && inventory.getStacksHandler(slot).orElseThrow().getModifiers().containsKey(id), "Rejected quote consumed a slot or changed Insight");
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot, id) == SlotUpgradeReclamation.Result.SUCCESS, "Could not return purchased upgrade as an item");
      ItemStack returned = player.getInventory().items.stream().filter(s -> s.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())).findFirst().orElseThrow();
      helper.assertTrue(RelicBuybackService.quote(returned) == 300, "Installation/undo discarded the original fifty-percent purchase refund");
      UUID reinstall = SlotUpgradeIdentity.id(slot, 421);
      inventory.addPermanentSlotModifier(slot, reinstall, SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      SlotUpgradeReclamation.rememberInstalledUpgrade(player, reinstall, returned);
      returned.shrink(1);
      helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, reinstall, 300) == SlotUpgradeReclamation.Result.SUCCESS && GrimoireData.insight(master) == 300,
         "Reinstalled purchase did not sell for its preserved refund");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void removalProtectsEveryAffectedEquipmentAndCosmeticSlot(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
      String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
      UUID id = SlotUpgradeIdentity.id(slot, 430);
      inventory.addPermanentSlotModifier(slot, id, SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      inventory.addPermanentSlotModifier(slot, UUID.randomUUID(), "foreign capacity multiplier", 2, AttributeModifier.Operation.MULTIPLY_TOTAL);
      var handler = inventory.getStacksHandler(slot).orElseThrow(); int before = handler.getSlots();
      handler.getStacks().setStackInSlot(before - 2, new ItemStack(Items.STONE));
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot, id) == SlotUpgradeReclamation.Result.SLOT_OCCUPIED,
         "Removal ignored an occupied affected slot because only the final slot was checked");
      helper.assertTrue(handler.getSlots() == before && handler.getStacks().getStackInSlot(before - 2).is(Items.STONE), "Failed removal damaged equipment");
      handler.getStacks().setStackInSlot(before - 2, ItemStack.EMPTY);
      handler.getCosmeticStacks().setStackInSlot(before - 1, new ItemStack(Items.GOLD_INGOT));
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot, id) == SlotUpgradeReclamation.Result.SLOT_OCCUPIED, "Removal destroyed a cosmetic item");
      helper.assertTrue(handler.getCosmeticStacks().getStackInSlot(before - 1).is(Items.GOLD_INGOT), "Failed removal changed cosmetic inventory");
      handler.getCosmeticStacks().setStackInSlot(before - 1, ItemStack.EMPTY);
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot, id) == SlotUpgradeReclamation.Result.SUCCESS && handler.getSlots() == before - 2,
         "Empty multiplied slot upgrade could not be safely returned");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void realItemInstallTracksReceiptAndNeverReusesSoldIdentity(GameTestHelper helper) {
      var player = new net.minecraftforge.common.util.FakePlayer(helper.getLevel(),
         new com.mojang.authlib.GameProfile(UUID.randomUUID(), "slot-install-test"));
      try {
         var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
         String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
         ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
         UUID oldId = null;
         for (int install = 0; install < 2; install++) {
            ItemStack purchase = new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get());
            purchase.getOrCreateTag().putString("SecSelectedCurioSlotId", slot);
            RelicBuybackService.markPurchase(purchase, 600, "gametest");
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, purchase);
            ModItems.ACCESSORY_SLOT_UPGRADE.get().use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
            helper.assertTrue(purchase.isEmpty(), "Actual item use did not consume the installed upgrade");
            var entry = SlotUpgradeReclamation.entries(player).stream().filter(e -> e.slot().equals(slot)).findFirst().orElseThrow();
            helper.assertTrue(entry.installed() == 1 && entry.buyback() == 300, "Actual item installation lost purchase refund ownership");
            if (oldId != null) {
               helper.assertTrue(!entry.upgradeId().equals(oldId), "Reinstallation reused a sold upgrade identity");
               helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, oldId, 300) == SlotUpgradeReclamation.Result.STALE_UPGRADE,
                  "A delayed sale consumed a newly installed replacement");
            }
            helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, entry.upgradeId(), entry.buyback()) == SlotUpgradeReclamation.Result.SUCCESS, "Real installed upgrade could not be sold");
            oldId = entry.upgradeId();
         }
         helper.assertTrue(GrimoireData.insight(master) == 600, "Two real installed purchases did not return exactly two refunds");
      } finally { player.discard(); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void fullInsightBalanceDoesNotConsumeInstalledUpgrade(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
      String slot = inventory.getCurios().keySet().stream().sorted().findFirst().orElseThrow();
      UUID id = SlotUpgradeIdentity.id(slot, 440);
      inventory.addPermanentSlotModifier(slot, id, SlotUpgradeIdentity.MODIFIER_NAME, 1, AttributeModifier.Operation.ADDITION);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.addInsight(master, Integer.MAX_VALUE);
      helper.assertTrue(SlotUpgradeReclamation.sell(player, master, slot, id, RelicBuybackService.SLOT_UPGRADE_SALVAGE) == SlotUpgradeReclamation.Result.INSIGHT_FULL,
         "Sale silently discarded its refund at a saturated Insight balance");
      helper.assertTrue(inventory.getStacksHandler(slot).orElseThrow().getModifiers().containsKey(id), "Failed sale consumed its upgrade");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void slotUndoProtocolPreservesExactActionAndRejectsOversizedSnapshots(GameTestHelper helper) {
      var packet = new ReclaimSlotUpgradePacket(UUID.randomUUID(), "ring", UUID.randomUUID(), true, 300);
      FriendlyByteBuf wire = new FriendlyByteBuf(Unpooled.buffer());
      try {
         ReclaimSlotUpgradePacket.encode(packet, wire);
         helper.assertTrue(ReclaimSlotUpgradePacket.decode(wire).equals(packet), "Slot sale packet lost its identity, action or quote");
         wire.clear(); wire.writeUUID(UUID.randomUUID()); wire.writeVarInt(513);
         boolean rejected = false;
         try { SlotUpgradeSnapshotPacket.decode(wire); } catch (IllegalArgumentException expected) { rejected = true; }
         helper.assertTrue(rejected, "Oversized slot snapshot was not bounded");
      } finally { wire.release(); }
      helper.succeed();
   }
}
