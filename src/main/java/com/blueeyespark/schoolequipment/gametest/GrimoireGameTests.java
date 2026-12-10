package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.BookSchoolHints;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireBindingTransaction;
import com.blueeyespark.schoolequipment.grimoire.InsightEconomy;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRepairService;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.recipe.MasterGrimoireRecipe;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.upgrade.OrbLimits;
import com.blueeyespark.schoolequipment.item.SlotUpgradeTradeEvents;
import com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem;
import com.blueeyespark.schoolequipment.item.SlotUpgradeIdentity;
import com.blueeyespark.schoolequipment.item.SlotUpgradeReclamation;
import com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile;
import com.blueeyespark.schoolequipment.compat.CompatibilityIntegrationProfiles;
import com.blueeyespark.schoolequipment.compat.MagicCompatibilityCatalog;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.util.RandomSource;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.CuriosApi;

/** Runtime integration coverage for catalog state, school pages, and Iron's casting container. */
@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class GrimoireGameTests {
   private GrimoireGameTests() {}

   @GameTest(template = "empty")
   public static void equippedMasterCountsCastKeyEventsAndSnapshot(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst().orElseThrow();
      ResourceLocation school = GrimoireCatalog.schoolId(spell), id = spell.getSpellResource();
      var player = new net.minecraftforge.common.util.FakePlayer(helper.getLevel(),
         new com.mojang.authlib.GameProfile(UUID.randomUUID(), "grimoire-cast-test"));
      var magic = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(player);
      magic.setServerPlayer(player);
      magic.getSyncedData(); // Normally initialized by Iron's real-player login handler.
      try {
         ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
         ownAndEquip(master, school, spell);
         GrimoireData.setActiveSchool(master, school);
         GrimoireCastingAdapter.materialize(master);
         var slots = CuriosApi.getCuriosInventory(player).resolve().orElseThrow()
            .getStacksHandler("spellbook").orElseThrow().getStacks();
         slots.setStackInSlot(0, master);
         player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
         // This is Iron 3.16's normal cast-key/quick-cast contract: EMPTY stack
         // plus the equipment slot, not the wand/staff held in the main hand.
         magic.initiateCast(spell, Math.max(1, spell.getMinLevel()), 0,
            io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK, "spellbook");
         magic.setPlayerCastingItem(ItemStack.EMPTY);
         for (int cast = 0; cast < 21; cast++) {
            var event = new io.redspace.ironsspellbooks.api.events.SpellOnCastEvent(player, id.toString(),
               Math.max(1, spell.getMinLevel()), 0, spell.getSchoolType(),
               io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
         }
         helper.assertTrue(GrimoireData.castCount(master, school, id) == 21,
            "Cast-key events with EMPTY casting item did not record exactly 21 spell uses");
         helper.assertTrue(GrimoireData.schoolCasts(master, school) == 21 && GrimoireData.totalCasts(master) == 21,
            "School and total counters disagreed with spell uses");
         helper.assertTrue(GrimoireData.masteryRank(GrimoireData.schoolCasts(master, school)) == 1,
            "Verified spell uses did not advance school mastery");
         helper.assertTrue(GrimoireData.hasPersistentBookId(master), "Curios casting left the book identity unstable");
         var snapshot = new com.blueeyespark.schoolequipment.network.GrimoireSnapshotPacket(
            GrimoireData.bookId(master), GrimoireData.revision(master), master.getTag().copy(), false);
         var buffer = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
         try {
            com.blueeyespark.schoolequipment.network.GrimoireSnapshotPacket.encode(snapshot, buffer);
            var received = com.blueeyespark.schoolequipment.network.GrimoireSnapshotPacket.decode(buffer);
            ItemStack clientBook = master.copy();
            clientBook.setTag(received.tag());
            helper.assertTrue(GrimoireData.castCount(clientBook, school, id) == 21
               && received.bookId().equals(GrimoireData.bookId(clientBook)) && received.revision() >= 21,
               "Authoritative snapshot lost cast counters, revision or physical book identity");
         } finally { buffer.release(); }
      } finally {
         magic.resetCastingState();
         player.discard();
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void graybeardStaffRightClickAdvancesGrimoireMastery(GameTestHelper helper) {
      AbstractSpell spell = SpellRegistry.FIREBOLT_SPELL.get();
      AbstractSpell other = SpellRegistry.FIREBALL_SPELL.get();
      ResourceLocation school = GrimoireCatalog.schoolId(spell), id = spell.getSpellResource();
      var player = new net.minecraftforge.common.util.FakePlayer(helper.getLevel(),
         new com.mojang.authlib.GameProfile(UUID.randomUUID(), "staff-mastery-test"));
      player.setPos(helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getX(),
         helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getY(),
         helper.absolutePos(new net.minecraft.core.BlockPos(1, 2, 1)).getZ());
      player.getAbilities().instabuild = true;
      var magic = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(player);
      magic.setServerPlayer(player);
      magic.getSyncedData().learnSpell(spell, false);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ownAndEquip(master, school, spell);
      ownAndEquip(master, school, other);
      GrimoireData.setActiveSchool(master, school);
      GrimoireCastingAdapter.materialize(master);
      CuriosApi.getCuriosInventory(player).resolve().orElseThrow()
         .getStacksHandler("spellbook").orElseThrow().getStacks().setStackInSlot(0, master);
      try {
         for (int cast = 0; cast < 10; cast++) {
            magic.resetCastingState();
            magic.getPlayerCooldowns().clearCooldowns();
            magic.setMana(100000);
            magic.getSyncedData().setSpellSelection(new io.redspace.ironsspellbooks.gui.overlays.SpellSelection("spellbook", 0));
            InteractionHand hand = cast % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            ItemStack staff = new ItemStack(ItemRegistry.GRAYBEARD_STAFF.get());
            player.setItemInHand(hand, staff);
            staff.getItem().use(helper.getLevel(), player, hand);
            helper.assertTrue(magic.isCasting(), "Real Graybeard Staff use did not initiate the selected spell");
            helper.assertTrue((hand == InteractionHand.MAIN_HAND ? "mainhand" : "offhand").equals(magic.getCastingEquipmentSlot()),
               "Staff fixture did not reproduce Iron's hand-slot contract");
            helper.assertTrue(GrimoireData.castCount(master, school, id) == cast,
               "Starting a staff cast awarded mastery before the spell executed");
            // Changing the wheel during the windup must not lose the original
            // supplier. Invoke Iron's real execution path, which posts its own event.
            magic.getSyncedData().setSpellSelection(new io.redspace.ironsspellbooks.gui.overlays.SpellSelection("spellbook", 1));
            spell.castSpell(helper.getLevel(), Math.max(1, spell.getMinLevel()), player,
               io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK, true);
            helper.assertTrue(GrimoireData.castCount(master, school, id) == cast + 1,
               "Completed staff cast did not update the equipped Grimoire exactly once");
         }
         helper.assertTrue(GrimoireData.masteryRank(GrimoireData.castCount(master, school, id)) == 1
            && GrimoireData.masteryRank(GrimoireData.schoolCasts(master, school)) == 1,
            "Ten real staff casts did not reach spell and school mastery rank 1");
         helper.assertTrue(GrimoireData.castCount(master, school, other.getSpellResource()) == 0,
            "Changing the wheel credited the newly selected spell instead of the executed spell");
      } finally {
         magic.resetCastingState();
         com.blueeyespark.schoolequipment.grimoire.GrimoireMasteryEvents.playerLoggedOut(
            new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(player));
         helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,
            player.getBoundingBox().inflate(8), projectile -> projectile.getOwner() == player)
            .forEach(net.minecraft.world.entity.Entity::discard);
         player.discard();
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void castSourceUsesExactCuriosBookAndRejectsForeignSources(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst().orElseThrow();
      ResourceLocation school = GrimoireCatalog.schoolId(spell), id = spell.getSpellResource();
      var player = helper.makeMockPlayer();
      ItemStack equipped = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ItemStack held = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      for (ItemStack book : List.of(equipped, held)) {
         GrimoireData.persistBookId(book, UUID.randomUUID());
         ownAndEquip(book, school, spell);
      }
      var slots = CuriosApi.getCuriosInventory(player).resolve().orElseThrow()
         .getStacksHandler("spellbook").orElseThrow().getStacks();
      slots.setStackInSlot(0, equipped);
      player.setItemInHand(InteractionHand.MAIN_HAND, held);
      var source = io.redspace.ironsspellbooks.api.spells.CastSource.SPELLBOOK;
      helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireCastSource.findMaster(
         player, ItemStack.EMPTY, "spellbook", source, school, id) == equipped,
         "A held copy stole mastery from the actual Curios cast source");
      helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireCastSource.findMaster(
         player, ItemStack.EMPTY, "spellbook_0", source, school, id) == equipped,
         "Indexed Curios source was not resolved");
      helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireCastSource.findMaster(
         player, ItemStack.EMPTY, "spellbook", io.redspace.ironsspellbooks.api.spells.CastSource.SCROLL, school, id).isEmpty(),
         "An unrelated scroll gained Master Grimoire mastery");
      slots.setStackInSlot(0, inscription(spell, Math.max(1, spell.getMinLevel())));
      helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireCastSource.findMaster(
         player, ItemStack.EMPTY, "spellbook", source, school, id).isEmpty(),
         "A foreign source credited an unrelated held Master Grimoire");
      helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireCastSource.findMaster(
         player, held, "mainhand", source, school, id) == held,
         "Direct Master Grimoire item-use stopped resolving its physical source");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void compatibilityRegistryHasNoRejectedContent(GameTestHelper helper) {
      IronSpellBridge.INSTANCE.refresh(helper.getLevel().registryAccess());
      helper.assertTrue(IronSpellBridge.INSTANCE.rejectedSpells().isEmpty(),
         "Addon spells failed compatibility inspection: " + IronSpellBridge.INSTANCE.rejectedSpells());
      helper.assertTrue(IronSpellBridge.INSTANCE.rejectedItems().isEmpty(),
         "Addon spell containers failed compatibility inspection: " + IronSpellBridge.INSTANCE.rejectedItems());
      helper.assertTrue(IronSpellBridge.INSTANCE.spellCount() > 0, "No Iron's spells were discovered");
      helper.assertTrue(!IronSpellBridge.INSTANCE.orbTypes().isEmpty(), "No Iron's upgrade-orb types were discovered");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void discoveryDoesNotGrantCasting(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spells were registered"));
      ResourceLocation school = GrimoireCatalog.schoolId(spell);
      ResourceLocation id = spell.getSpellResource();
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());

      helper.assertTrue(GrimoireData.discoverSpell(master, school, id), "First source must reveal the inscription");
      helper.assertTrue(GrimoireData.isDiscovered(master, school, id), "Revealed inscription was not persisted");
      helper.assertTrue(GrimoireData.spellLevel(master, school, id) == 0, "Revelation incorrectly granted a castable level");
      helper.assertTrue(!GrimoireData.addToActiveLoadout(master, school, id, 10), "A revealed-only spell entered the casting circle");
      GrimoireCastingAdapter.activateSchool(master, school);
      helper.assertTrue(ISpellContainer.get(master).getActiveSpellCount() == 0, "A revealed-only spell materialized for casting");

      GrimoireData.learnSpell(master, school, id, Math.max(1, spell.getMinLevel()));
      helper.assertTrue(GrimoireData.addToActiveLoadout(master, school, id, 10), "Owned spell could not enter the casting circle");
      GrimoireCastingAdapter.materialize(master);
      helper.assertTrue(ISpellContainer.get(master).getActiveSpellCount() == 1, "Owned spell did not materialize for casting");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void reabsorbingLegacyRevealedSpellRepairsCasting(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ResourceLocation school = GrimoireCatalog.schoolId(spell);
      ResourceLocation id = spell.getSpellResource();
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.discoverSpell(master, school, id);

      var repaired = GrimoireBindingTransaction.preview(master,
         inscription(spell, Math.max(1, spell.getMinLevel())));
      helper.assertTrue(repaired.success(), "Legacy revealed spell source was rejected");
      helper.assertTrue(GrimoireData.spellLevel(repaired.result(), school, id) >= Math.max(1, spell.getMinLevel()),
         "Reabsorbing a legacy revealed spell did not make it castable");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void repairPreservesOptionalMagicArchivePage(GameTestHelper helper) {
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ResourceLocation legacySchool = new ResourceLocation("ebwizardry", "magic");
      ResourceLocation legacySpell = new ResourceLocation("ebwizardry", "magic_missile");
      GrimoireData.page(master, legacySchool);
      GrimoireData.discoverSpell(master, legacySchool, legacySpell);
      GrimoireData.setSpellLevel(master, legacySchool, legacySpell, 1);
      GrimoireData.setActiveSchool(master, legacySchool);

      var result = GrimoireRepairService.repair(master);
      helper.assertTrue(result.removedPages() == 0, "Optional magic archive page was removed");
      helper.assertTrue(GrimoireData.schools(master).contains(legacySchool), "Optional magic archive page was not preserved");
      helper.assertTrue(legacySchool.equals(GrimoireData.activeSchool(master)), "Optional magic archive lost its active page");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void pageSwitchRebuildsRealContainer(GameTestHelper helper) {
      Map<ResourceLocation, List<AbstractSpell>> schools = spellsBySchool();
      helper.assertTrue(!schools.isEmpty(), "At least one enabled school is required");
      var first = schools.entrySet().iterator().next();
      AbstractSpell firstSpell = first.getValue().get(0);
      ResourceLocation emptySchool = new ResourceLocation(ArcaneHorizons.MODID, "test_empty_page");
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ownAndEquip(master, first.getKey(), firstSpell);
      GrimoireData.page(master, emptySchool);

      helper.assertTrue(GrimoireCastingAdapter.activateSchool(master, first.getKey()), "First page did not activate");
      assertOnlySpell(helper, master, firstSpell);
      helper.assertTrue(GrimoireCastingAdapter.activateSchool(master, emptySchool), "Empty page did not activate");
      helper.assertTrue(ISpellContainer.get(master).getActiveSpellCount() == 0, "Old page spells leaked into the empty page");
      helper.assertTrue(GrimoireCastingAdapter.activateSchool(master, first.getKey()), "First page did not reactivate");
      assertOnlySpell(helper, master, firstSpell);
      helper.assertTrue(first.getKey().equals(GrimoireData.activeSchool(master)), "Active-school NBT did not follow the casting container");
      List<ResourceLocation> orderedPages = new ArrayList<>(GrimoireData.schools(master));
      ResourceLocation expectedForward = orderedPages.get((orderedPages.indexOf(first.getKey()) + 1) % orderedPages.size());
      ResourceLocation forward = GrimoireData.schoolAtOffset(master, first.getKey(), 1);
      ResourceLocation backward = GrimoireData.schoolAtOffset(master, forward, -1);
      helper.assertTrue(expectedForward.equals(forward), "Forward page navigation skipped or selected the wrong page");
      helper.assertTrue(first.getKey().equals(backward), "Backward page navigation did not return to the original page");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void circleOrderSurvivesMaterialization(GameTestHelper helper) {
      var group = spellsBySchool().entrySet().stream().filter(entry -> entry.getValue().size() >= 3).findFirst()
         .orElseThrow(() -> new AssertionError("No school registered three enabled spells"));
      ResourceLocation school = group.getKey();
      List<AbstractSpell> spells = group.getValue().subList(0, 3);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      for (AbstractSpell spell : spells) ownAndEquip(master, school, spell);
      GrimoireCastingAdapter.activateSchool(master, school);
      helper.assertTrue(GrimoireData.reorderActiveLoadout(master, school, 0, 9), "Moving a spell to an empty destination failed");
      List<ResourceLocation> slots = GrimoireData.activeLoadoutSlots(master, school);
      helper.assertTrue(spells.get(1).getSpellResource().equals(slots.get(0)), "Moving a spell did not close the source gap");
      helper.assertTrue(spells.get(0).getSpellResource().equals(slots.get(2)), "Moving to an empty destination did not append in casting order");
      GrimoireCastingAdapter.materialize(master);
      List<ResourceLocation> expected = List.of(spells.get(1).getSpellResource(), spells.get(2).getSpellResource(), spells.get(0).getSpellResource());
      helper.assertTrue(GrimoireData.activeLoadout(master, school).equals(expected), "Stored casting-circle order was wrong");
      List<ResourceLocation> actual = ISpellContainer.get(master).getActiveSpells().stream().map(slot -> slot.getSpell().getSpellResource()).toList();
      helper.assertTrue(actual.equals(expected), "Iron's materialized spell order did not match the casting circle");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void repeatedInscriptionGrantsBalancedInsight(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ItemStack source = inscription(spell, Math.max(1, spell.getMinLevel()));

      var first = GrimoireBindingTransaction.preview(master, source);
      helper.assertTrue(first.success() && first.discovered() == 1, "The first inscription did not reveal its spell");
      helper.assertTrue(first.insight() == 0, "First discovery incorrectly granted repeat Insight");
      var repeat = GrimoireBindingTransaction.preview(first.result(), source.copy());
      int expected = InsightEconomy.repeatedInscriptionReward(spell, Math.max(1, spell.getMinLevel()));
      helper.assertTrue(repeat.success(), "A legitimate repeated physical inscription was rejected");
      helper.assertTrue(repeat.insight() == expected, "Repeated inscription awarded the wrong Insight value");
      helper.assertTrue(GrimoireData.insight(repeat.result()) == expected, "Repeated-inscription Insight was not persisted");
      ResourceLocation extraSchool = new ResourceLocation(ArcaneHorizons.MODID, "test_preserved_page");
      ItemStack withExtraPage = first.result().copy();
      GrimoireData.page(withExtraPage, extraSchool);
      GrimoireData.setActiveSchool(withExtraPage, extraSchool);
      var repeatFromOtherPage = GrimoireBindingTransaction.preview(withExtraPage, source.copy());
      helper.assertTrue(extraSchool.equals(GrimoireData.activeSchool(repeatFromOtherPage.result())), "Absorption unexpectedly changed the player's active page");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void absorbedSourcesIndexTheirExactSpells(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ResourceLocation school = GrimoireCatalog.schoolId(spell);
      ItemStack source = inscription(spell, Math.max(1, spell.getMinLevel()));
      var result = GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()), source);
      helper.assertTrue(result.success(), "Spell source could not be absorbed");
      helper.assertTrue(GrimoireData.sourceItemsForSpell(result.result(), school, spell.getSpellResource())
         .contains(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(Items.PAPER)),
         "Absorbed source was not indexed against its exact spell");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void metadataOnlyCodexPagesAreReadable(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ResourceLocation school = GrimoireCatalog.schoolId(spell);
      ItemStack page = new ItemStack(Items.PAPER);
      page.getOrCreateTag().putString("spell_id", spell.getSpellResource().toString());
      helper.assertTrue(IronSpellContainerAdapter.hasSpellContainer(page),
         "Metadata-only addon spell page was not recognized as a readable source");
      var result = GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()), page);
      helper.assertTrue(result.success(), "Metadata-only addon spell page could not be absorbed");
      helper.assertTrue(GrimoireData.isDiscovered(result.result(), school, spell.getSpellResource()),
         "Metadata-only addon spell page did not reveal its registered spell");
      helper.assertTrue(GrimoireData.spellLevel(result.result(), school, spell.getSpellResource())
            == Math.max(1, spell.getMinLevel()),
         "Metadata-only addon spell page did not import its castable registered tier");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void emptiedUniversalBooksRecoverCastableCatalog(GameTestHelper helper) {
      ItemStack source = new ItemStack(ItemRegistry.NETHERITE_SPELL_BOOK.get());
      var result = GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()), source);
      helper.assertTrue(result.success(), "An emptied universal spellbook was rejected");
      helper.assertTrue(result.discovered() > 0 && result.spellsImported() > 0,
         "An emptied universal spellbook created pages without importing spells");
      int learned = GrimoireData.schools(result.result()).stream()
         .mapToInt(school -> GrimoireData.learnedSpells(result.result(), school).size()).sum();
      helper.assertTrue(learned == result.discovered(),
         "Recovered spellbook catalog was not immediately castable");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void rarityWeightedInsightStudyCarriesProgress(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      int points = Math.max(1, InsightEconomy.castStudyValue(spell, Math.max(1, spell.getMinLevel())));
      int required = Math.max(1, com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.CASTS_PER_INSIGHT.get());
      int earned = GrimoireData.recordInsightCast(master, 100L, required + points);
      helper.assertTrue(earned >= 1, "Weighted spell study did not award Insight at the threshold");
      helper.assertTrue(GrimoireData.insightCastProgress(master) == points % required,
         "Weighted spell study lost its remainder");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void addonNamespacesAbsorbIntoGenericCatalog(GameTestHelper helper) {
      for (String namespace : List.of(
            "wind_spellbooks", "iss_magicfromtheeast", "sarps_spells",
            "alexs_caves_spellbooks", "ioticspellbooks", "ironsbotany", "traveloptics",
            "hyper_n_hieis_shenanigans", "echo_spellbooks", "tempest_almanac", "cursespells")) {
         if (!ModList.get().isLoaded(namespace)) continue;
         AbstractSpell addon = SpellRegistry.REGISTRY.get().getValues().stream()
            .filter(spell -> spell.getSpellResource().getNamespace().equals(namespace)).findFirst()
            .orElseThrow(() -> new AssertionError("Compatibility addon registered no spells: " + namespace));
         ResourceLocation school = GrimoireCatalog.schoolId(addon);
         var result = GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),
            inscription(addon, Math.max(1, addon.getMinLevel())));
         helper.assertTrue(result.success(), "Master Grimoire rejected addon spell from " + namespace);
         helper.assertTrue(GrimoireData.isDiscovered(result.result(), school, addon.getSpellResource()),
            "Addon spell was not discoverable through the generic catalog: " + namespace);
      }
      helper.succeed();
   }

   @GameTest(template = "empty", timeoutTicks = 200)
   public static void everyRegisteredSpellRoundTripsThroughTheGrimoire(GameTestHelper helper) {
      int checked = 0;
      var player = helper.makeMockPlayer();
      for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
         ResourceLocation school = GrimoireCatalog.schoolId(spell);
         if (!GrimoireCatalog.valid(spell, school)) continue;
         for (int level = Math.max(1, spell.getMinLevel()); level <= spell.getMaxLevel(); level++) {
            helper.assertTrue(spell.getDisplayName(player) != null, "Spell has no display name: " + spell.getSpellResource());
            helper.assertTrue(spell.getRarity(level) != null, "Spell has no rarity metadata: " + spell.getSpellResource() + " level " + level);
            helper.assertTrue(spell.getCastType() != null, "Spell has no cast type: " + spell.getSpellResource());
            helper.assertTrue(spell.getManaCost(level) >= 0 && spell.getSpellCooldown() >= 0,
               "Spell has invalid mana/cooldown metadata: " + spell.getSpellResource() + " level " + level);
            helper.assertTrue(spell.getUniqueInfo(level, player) != null,
               "Spell effect information could not be read: " + spell.getSpellResource() + " level " + level);
            ItemStack source = inscription(spell, level);
            helper.assertTrue(IronSpellContainerAdapter.hasSpellContainer(source),
               "Generated Iron's scroll was not recognized for " + spell.getSpellResource() + " level " + level);
            var result = GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()), source);
            helper.assertTrue(result.success(), "Master Grimoire rejected registered scroll " + spell.getSpellResource() + " level " + level);
            helper.assertTrue(GrimoireData.isDiscovered(result.result(), school, spell.getSpellResource()),
               "Master Grimoire did not catalog " + spell.getSpellResource() + " level " + level);
            GrimoireData.learnSpell(result.result(), school, spell.getSpellResource(), level);
            helper.assertTrue(GrimoireData.addToActiveLoadout(result.result(), school, spell.getSpellResource(), 10),
               "Registered spell could not enter the casting circle: " + spell.getSpellResource());
            GrimoireCastingAdapter.activateSchool(result.result(), school);
            final ResourceLocation expected = spell.getSpellResource();
            final int expectedLevel = level;
            helper.assertTrue(ISpellContainer.get(result.result()).getActiveSpells().stream()
                  .anyMatch(slot -> slot.getSpell().getSpellResource().equals(expected) && slot.getLevel() == expectedLevel),
               "Registered scroll did not preserve its exact spell level: " + expected + " level " + expectedLevel);
            checked++;
         }
      }
      helper.assertTrue(checked > 0, "No registered spell levels were available for compatibility validation");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void everyEnabledSpellAppearsInItsCatalog(GameTestHelper helper) {
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      int registered = 0;
      int cataloged = 0;
      for (var schoolEntry : spellsBySchool().entrySet()) {
         var visible = GrimoireCatalog.entries(master, schoolEntry.getKey()).stream()
            .map(GrimoireCatalog.Entry::id).collect(java.util.stream.Collectors.toSet());
         for (AbstractSpell spell : schoolEntry.getValue()) {
            registered++;
            helper.assertTrue(visible.contains(spell.getSpellResource()),
               "Enabled registered spell is missing from the Master Grimoire catalog: " + spell.getSpellResource());
            cataloged++;
         }
      }
      helper.assertTrue(registered > 0 && registered == cataloged,
         "Catalog coverage mismatch: registered=" + registered + ", cataloged=" + cataloged);
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void everyLiveOrbContainerResolvesToItsRegisteredType(GameTestHelper helper) {
      var registry = helper.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      int checked = 0;
      for (var holder : registry.holders().toList()) {
         var container = holder.value().containerItem();
         if (container.isEmpty()) continue;
         ItemStack orb = container.get().copy();
         var resolved = OrbUpgrades.resolveOrb(orb, helper.getLevel().registryAccess());
         helper.assertTrue(resolved.isPresent(), "Registered orb container did not resolve: " + registry.getKey(holder.value()));
         helper.assertTrue(resolved.get().value().attribute().value() == holder.value().attribute().value(),
            "Orb resolved to the wrong attribute: " + registry.getKey(holder.value()));
         checked++;
      }
      helper.assertTrue(checked > 0, "No live upgrade-orb containers were registered");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void orbProgressionMathRemainsBalanced(GameTestHelper helper) {
      var school = OrbLimits.rule("example_addon:blood_magic_power");
      var alternateSchool = OrbLimits.rule("example_addon:astral_power");
      var protection = OrbLimits.rule("irons_spellbooks:spell_resist");
      var cooldown = OrbLimits.rule("irons_spellbooks:cooldown_reduction");
      var mana = OrbLimits.rule("irons_spellbooks:max_mana");

      helper.assertTrue(school.category() == OrbLimits.Category.SCHOOL_POWER
            && school.cap() == 20 && school.step() == 0.05D && school.maximumBonus() == 1.0D,
         "School orbs must provide 5% per orb and cap at +100%");
      helper.assertTrue(alternateSchool.category() == OrbLimits.Category.SCHOOL_POWER
            && alternateSchool.cap() == school.cap() && alternateSchool.step() == school.step(),
         "Addon _power attributes must use the same school-orb progression");
      helper.assertTrue(protection.category() == OrbLimits.Category.UTILITY
            && protection.cap() == 70 && protection.maximumBonus() == 3.5D,
         "Protection orbs must provide 5% per orb and cap at +350%");
      helper.assertTrue(cooldown.category() == OrbLimits.Category.UTILITY
            && cooldown.cap() == 70 && cooldown.maximumBonus() == 3.5D,
         "Cooldown orbs must provide 5% per orb and cap at +350%");
      helper.assertTrue(mana.category() == OrbLimits.Category.MANA
            && mana.cap() == 7 && mana.step() == 50.0D && mana.maximumBonus() == 350.0D,
         "Mana orbs must provide +50 max mana per orb and cap at +350 max mana");
      var specialty = OrbLimits.rule("example_addon:unique_soul_efficiency");
      helper.assertTrue(specialty.category() == OrbLimits.Category.UNSUPPORTED && specialty.cap() < 0,
         "Unknown specialty addon orbs must retain their native behavior");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void differentSchoolOrbsCoexistOnOneItem(GameTestHelper helper) {
      try {
      var player = helper.makeMockPlayer();
      var curio = ForgeRegistries.ITEMS.getValues().stream()
         .filter(item -> item instanceof ICurioItem)
         .filter(item -> !io.redspace.ironsspellbooks.config.ServerConfigs.UPGRADE_BLACKLIST_ITEMS.contains(item))
         .findFirst().orElseThrow(() -> new AssertionError("No Curio equipment exists for mixed-orb testing"));
      var registry = helper.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      var schools = registry.holders()
         // Some addon registries expose direct/synthetic attributes without a
         // Forge registry key. They are valid specialty orbs, but cannot be
         // classified as school power by identifier and must not crash the census.
         .filter(holder -> {
            try {
               var attributeId = ForgeRegistries.ATTRIBUTES.getKey(holder.value().attribute().value());
               return attributeId != null && OrbLimits.rule(attributeId.toString()).category()
                  == OrbLimits.Category.SCHOOL_POWER;
            } catch (RuntimeException malformedAddonEntry) {
               return false;
            }
         })
         .filter(holder -> holder.value().containerItem().isPresent())
         .limit(2).toList();
      helper.assertTrue(schools.size() == 2, "Two school orb types are required for mixed-orb testing");

      ItemStack equipment = new ItemStack(curio);
      for (int index = 0; index < schools.size(); index++) {
         ArcaneAnvilMenu menu = new ArcaneAnvilMenu(500 + index, player.getInventory(), ContainerLevelAccess.NULL);
         menu.getSlot(0).set(equipment);
         menu.getSlot(1).set(schools.get(index).value().containerItem().orElseThrow().copy());
         menu.createResult();
         equipment = menu.getSlot(2).getItem().copy();
         helper.assertTrue(!equipment.isEmpty(), "Arcane Anvil rejected school orb " + index + " in a mixed build");
      }

       var mixed = OrbUpgrades.read(equipment, helper.getLevel().registryAccess());
      helper.assertTrue(OrbUpgrades.count(mixed, schools.get(0).value()) == 1,
         "Adding a second school orb removed the first school");
      helper.assertTrue(OrbUpgrades.count(mixed, schools.get(1).value()) == 1,
         "The second school orb was not stored independently");
      helper.assertTrue(mixed.upgrades().size() >= 2, "Different school orbs collapsed into one upgrade entry");
      helper.succeed();
      } catch (Throwable failure) {
         failure.printStackTrace();
         throw new AssertionError("Mixed-school orb compatibility path crashed", failure);
      }
   }

   @GameTest(template = "empty")
   public static void everyLiveOrbProducesARealArcaneAnvilResultOnFreshCurio(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var curio = ForgeRegistries.ITEMS.getValues().stream()
         .filter(item -> item instanceof ICurioItem)
         .filter(item -> !io.redspace.ironsspellbooks.config.ServerConfigs.UPGRADE_BLACKLIST_ITEMS.contains(item))
         .findFirst().orElseThrow(() -> new AssertionError("No fresh Curios equipment exists for Arcane Anvil testing"));
      var registry = helper.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      int checked = 0;
      for (var holder : registry.holders().toList()) {
         if (holder.value().containerItem().isEmpty()) continue;
         try {
            ArcaneAnvilMenu menu = new ArcaneAnvilMenu(checked + 1, player.getInventory(), ContainerLevelAccess.NULL);
            ItemStack base = new ItemStack(curio);
            ItemStack orb = holder.value().containerItem().get().copy();
            menu.getSlot(0).set(base);
            menu.getSlot(1).set(orb);
            menu.createResult();
            ItemStack result = menu.getSlot(2).getItem();
            helper.assertTrue(!result.isEmpty(), "Arcane Anvil rejected registered orb " + registry.getKey(holder.value())
               + " on fresh Curio " + ForgeRegistries.ITEMS.getKey(curio));
            ResourceLocation typeId = registry.getKey(holder.value());
            helper.assertTrue(result.hasTag() && result.getTag().contains(UpgradeData.NBT),
               "Arcane Anvil result did not persist upgrade data for " + typeId);
            var persisted = result.getTag().getCompound(UpgradeData.NBT);
            helper.assertTrue(!persisted.getString(UpgradeData.SLOT).isBlank(),
               "Arcane Anvil result did not persist an equipment slot for " + typeId);
            helper.assertTrue(persisted.getCompound(UpgradeData.UPGRADES).getInt(typeId.toString()) == 1,
               "Arcane Anvil result did not contain exactly one " + typeId + " upgrade; NBT=" + persisted);
         } catch (Throwable failure) {
            failure.printStackTrace();
            throw new AssertionError("Real Arcane Anvil path crashed for " + registry.getKey(holder.value())
               + " on " + ForgeRegistries.ITEMS.getKey(curio), failure);
         }
         checked++;
      }
      helper.assertTrue(checked > 0, "No registered orb operations reached the real Arcane Anvil menu");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void slotUpgradeHasAValidVillagerOffer(GameTestHelper helper) {
      var offer = SlotUpgradeTradeEvents.slotUpgradeTrade().getOffer(null, RandomSource.create(42));
      helper.assertTrue(offer != null, "Slot-upgrade villager listing returned no offer");
      helper.assertTrue(offer.getResult().is(ModItems.ACCESSORY_SLOT_UPGRADE.get()),
         "Slot-upgrade villager listing sells the wrong item");
      helper.assertTrue(offer.getMaxUses() > 0, "Slot-upgrade villager offer cannot be purchased");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void villagerInsightMarketExposesRegisteredProfessionPools(GameTestHelper helper) {
      var id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN);
      helper.assertTrue(VillagerInsightMarket.professions().contains(id), "Registered librarian pool is missing");
      var emerald = new net.minecraft.world.item.trading.MerchantOffer(new ItemStack(Items.EMERALD, 4), new ItemStack(Items.BOOK), 12, 1, 0.05F);
      var diamond = new net.minecraft.world.item.trading.MerchantOffer(new ItemStack(Items.DIAMOND, 4), new ItemStack(Items.BOOK), 12, 1, 0.05F);
      helper.assertTrue(VillagerInsightMarket.price(diamond, 1) > VillagerInsightMarket.price(emerald, 1), "Configured item valuations were ignored");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void blankRuneRecipeIsRegistered(GameTestHelper helper) {
      ResourceLocation id = new ResourceLocation(ArcaneHorizons.MODID, "blank_rune");
      var recipe = helper.getLevel().getRecipeManager().byKey(id)
         .orElseThrow(() -> new AssertionError("Blank Rune recipe was not registered: " + id));
      ItemStack result = recipe.getResultItem(helper.getLevel().registryAccess());
      helper.assertTrue(result.getCount() == 4, "Blank Rune recipe must produce four runes");
      helper.assertTrue(new ResourceLocation("irons_spellbooks", "blank_rune").equals(ForgeRegistries.ITEMS.getKey(result.getItem())),
         "Blank Rune recipe produced the wrong item");
      helper.assertTrue(recipe.getIngredients().stream().anyMatch(ingredient -> java.util.Arrays.stream(ingredient.getItems())
            .anyMatch(stack -> stack.is(Items.POLISHED_DEEPSLATE))),
         "Blank Rune recipe must use Polished Deepslate");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void masterRecipeAcceptsUniversalHighLevelBooks(GameTestHelper helper) {
      helper.assertTrue(MasterGrimoireRecipe.isHighLevelSpellbook(new ItemStack(ItemRegistry.NETHERITE_SPELL_BOOK.get())),
         "Iron's Netherite Spell Book must qualify as a high-level ingredient");
      helper.assertTrue(MasterGrimoireRecipe.isHighLevelSpellbook(new ItemStack(ModItems.STORMBOUND_CODEX.get())),
         "Arcane Horizons high-capacity books must qualify through the same universal rule");
      helper.assertTrue(!MasterGrimoireRecipe.isHighLevelSpellbook(new ItemStack(Items.BOOK)),
         "Vanilla books must not qualify as high-level spellbooks");
      helper.assertTrue(!MasterGrimoireRecipe.isHighLevelSpellbook(new ItemStack(ModItems.MASTER_GRIMOIRE.get())),
         "A Master Grimoire must not recursively qualify as its own ingredient");

      int addonBooksChecked = 0;
      for (var item : ForgeRegistries.ITEMS.getValues()) {
         if (!(item instanceof io.redspace.ironsspellbooks.api.item.ISpellbook)) continue;
         ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
         try {
            MasterGrimoireRecipe.isHighLevelSpellbook(new ItemStack(item));
            if (id != null && !ArcaneHorizons.MODID.equals(id.getNamespace())
               && !"irons_spellbooks".equals(id.getNamespace())) addonBooksChecked++;
         } catch (Throwable problem) {
            throw new AssertionError("High-level compatibility probe crashed for addon book " + id, problem);
         }
      }
      helper.assertTrue(addonBooksChecked > 0, "No installed addon spellbooks were available for compatibility testing");

      ResourceLocation recipeId = new ResourceLocation(ArcaneHorizons.MODID, "master_grimoire");
      var recipe = helper.getLevel().getRecipeManager().byKey(recipeId)
         .orElseThrow(() -> new AssertionError("Universal Master Grimoire recipe was not registered"));
      helper.assertTrue(recipe.getSerializer() == com.blueeyespark.schoolequipment.registry.ModRecipes.MASTER_GRIMOIRE.get(),
         "Master Grimoire recipe is not using the universal serializer");
      helper.assertTrue(recipe.isSpecial() && recipe.getIngredients().size() == 9
            && recipe.getType() == com.blueeyespark.schoolequipment.registry.ModRecipes.MASTER_GRIMOIRE_RITUAL.get(),
         "Master Grimoire must retain nine ritual ingredients without becoming a crafting-table recipe");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void repairPreservesCirclePositionsAndCounters(GameTestHelper helper) {
      AbstractSpell spell = spellsBySchool().values().stream().flatMap(List::stream).findFirst()
         .orElseThrow(() -> new AssertionError("No enabled spell was registered"));
      ResourceLocation school = GrimoireCatalog.schoolId(spell);
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ownAndEquip(master, school, spell);
      helper.assertTrue(GrimoireData.reorderActiveLoadout(master, school, 0, 9), "Test spell could not move to slot ten");
      ListTag corrupt = new ListTag();
      corrupt.add(StringTag.valueOf("missing:removed_spell"));
      for (int i = 1; i < 9; i++) corrupt.add(StringTag.valueOf(""));
      corrupt.add(StringTag.valueOf(spell.getSpellResource().toString()));
      GrimoireData.page(master, school).put("ActiveLoadoutSlots", corrupt);
      helper.assertTrue(GrimoireData.sanitizeActiveLoadout(master, school) == 1, "Stale circle entry was not repaired");
      helper.assertTrue(spell.getSpellResource().equals(GrimoireData.activeLoadoutSlots(master, school).get(0)), "Repair did not pack a valid spell into its real casting slot");
      GrimoireData.setInsight(master, Integer.MAX_VALUE - 1);
      GrimoireData.addInsight(master, 25, "Saturation test");
      helper.assertTrue(GrimoireData.insight(master) == Integer.MAX_VALUE, "Insight overflow erased or wrapped the balance");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void emptyGrimoireReadsAreNullSafe(GameTestHelper helper) {
      ItemStack master = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      helper.assertTrue(GrimoireData.schoolCasts(master, null) == 0, "Empty-book mastery lookup was not null-safe");
      helper.assertTrue(GrimoireData.activeLoadoutSlots(master, null).stream().allMatch(java.util.Objects::isNull), "Empty-book circle lookup was not empty");
      helper.assertTrue(GrimoireCatalog.entries(master, null).isEmpty(), "Empty-book catalog lookup was not empty");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void locatorFollowsExactBookAcrossInventorySlots(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      ItemStack held = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ItemStack stored = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      java.util.UUID heldId = java.util.UUID.randomUUID();
      java.util.UUID storedId = java.util.UUID.randomUUID();
      GrimoireData.persistBookId(held, heldId);
      GrimoireData.persistBookId(stored, storedId);
      player.setItemInHand(InteractionHand.MAIN_HAND, held);
      player.getInventory().setItem(12, stored);

      helper.assertTrue(GrimoireLocator.findMaster(player).orElse(ItemStack.EMPTY) == held,
         "The visibly held Grimoire was not selected as the default target");
      helper.assertTrue(GrimoireLocator.findMaster(player, storedId).orElse(ItemStack.EMPTY) == stored,
         "An exact Grimoire could not be found after moving outside the hands");
      helper.assertTrue(GrimoireLocator.findMaster(player, heldId).orElse(ItemStack.EMPTY) == held,
         "Exact lookup selected the wrong physical Grimoire");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void physicalBooksReceiveDistinctPermanentIds(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      ItemStack first = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      ItemStack second = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      MasterGrimoireItem item = (MasterGrimoireItem) ModItems.MASTER_GRIMOIRE.get();
      item.inventoryTick(first, player.level(), player, 0, false);
      item.inventoryTick(second, player.level(), player, 1, false);
      helper.assertTrue(GrimoireData.hasPersistentBookId(first) && GrimoireData.hasPersistentBookId(second),
         "Server inventory processing did not assign permanent book identities");
      helper.assertTrue(!GrimoireData.bookId(first).equals(GrimoireData.bookId(second)),
         "Two physical Grimoires received the same identity");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void catalogStateSurvivesStackReplacement(GameTestHelper helper) {
      var group = spellsBySchool().entrySet().stream().filter(entry -> entry.getValue().size() >= 2).findFirst()
         .orElseThrow(() -> new AssertionError("No school registered two enabled spells"));
      ResourceLocation school = group.getKey();
      AbstractSpell first = group.getValue().get(0);
      AbstractSpell second = group.getValue().get(1);
      ItemStack original = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      java.util.UUID id = java.util.UUID.randomUUID();
      GrimoireData.persistBookId(original, id);
      ownAndEquip(original, school, first);
      GrimoireData.learnSpell(original, school, second.getSpellResource(), Math.max(1, second.getMinLevel()));
      GrimoireData.addToActiveLoadout(original, school, second.getSpellResource(), 10);
      GrimoireCastingAdapter.activateSchool(original, school);
      GrimoireData.touch(original);

      ItemStack replacement = original.copy();
      helper.assertTrue(GrimoireData.bookId(replacement).equals(id), "Inventory replacement lost the permanent book identity");
      helper.assertTrue(GrimoireData.activeSchool(replacement).equals(school), "Inventory replacement lost the active page");
      helper.assertTrue(GrimoireData.activeLoadout(replacement, school).equals(List.of(first.getSpellResource(), second.getSpellResource())),
         "Inventory replacement lost or reordered the casting circle");
      GrimoireCastingAdapter.materialize(replacement);
      helper.assertTrue(ISpellContainer.get(replacement).getActiveSpellCount() == 2,
         "Replacement stack did not rebuild both castable spells");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void insightDenominationsStayInAscendingOrder(GameTestHelper helper) {
      int[] expected = {25, 50, 75, 100, 125, 150, 175, 200, 225, 250, 275, 300};
      helper.assertTrue(ModItems.INSIGHT_CRYSTALS.size() == expected.length, "Insight denomination count changed unexpectedly");
      for (int i = 0; i < expected.length; i++) {
         helper.assertTrue(ModItems.INSIGHT_CRYSTALS.get(i).get() instanceof ArcaneInsightCrystalItem,
            "Insight denomination " + i + " is not a crystal item");
         ArcaneInsightCrystalItem crystal = (ArcaneInsightCrystalItem)ModItems.INSIGHT_CRYSTALS.get(i).get();
         helper.assertTrue(crystal.insightValue() == expected[i],
            "Insight denominations are out of order at index " + i + ": expected " + expected[i] + ", found " + crystal.insightValue());
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void adaptiveBalancerMaintainsSafeMonotonicCaps(GameTestHelper helper) {
      var tier = AdaptiveBalanceProfile.orbTier();
      helper.assertTrue(tier.schoolPower >= 1.0D && tier.schoolPower <= 2.0D, "School-power ceiling escaped the supported range");
      helper.assertTrue(tier.utility >= 3.5D && tier.utility <= 5.5D, "Utility ceiling escaped the supported range");
      helper.assertTrue(tier.mana >= 350.0D && tier.mana <= 550.0D, "Mana ceiling escaped the supported range");
      helper.assertTrue(AdaptiveBalanceProfile.orbMaximum(OrbLimits.Category.SCHOOL_POWER) == tier.schoolPower,
         "School-power category did not use the detected adaptive tier");
      helper.assertTrue(AdaptiveBalanceProfile.orbMaximum(OrbLimits.Category.MANA) == tier.mana,
         "Mana category did not use the detected adaptive tier");
      helper.assertTrue(AdaptiveBalanceProfile.orbMaximum(OrbLimits.Category.UNSUPPORTED) < 0.0D,
         "Unsupported attributes became upgradeable");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedCompatibilitySystemsHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("goety", "goetyiron", "goetyironlink", "primalmagick", "wizards_reborn",
         "pmmo", "pmmo_spellbooks_compat", "puffish_skills", "irons_spells_dynamic_skilltree");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedReactionAndResourceSystemsHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("elemental_reactions", "spell_reaction", "hexcasting", "naturesaura",
         "vampirism", "vampire_spells_addon", "spiritual_revival", "bloodmagicgreaterorbs",
         "bloodsmeltery", "blood_works", "dagger_of_bloodletting");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedArsEcosystemHasExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("ars_nouveau", "ars_elemental", "ars_artifice", "ars_additions",
         "ars_controle", "ars_creo", "ars_conflux", "arscurios", "ars_wa", "ars_botania",
         "ars_ocultas", "endersourcejars");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedWizardEcosystemHasExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("spell_engine", "spell_power", "wizards", "elemental_wizards_rpg",
         "lne_wizards", "war3spells", "paladin_spells", "allthewizardgear", "wizard_samurai",
         "wizardcompanion", "wizardshelp", "wizard_tower");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedIronRulesEcosystemHasExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("arcane_spell_sword", "arcaneascension", "iron_att",
         "irons_easyscroll_forge", "irons_recipe_additions", "irons_restrictions",
         "irons_spellbooks_tweaks", "irons_spells_balancing", "irons_spells_delight",
         "irons_spells_enchantments", "no_concentration", "spell_combo_system");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedCombatBridgeEcosystemHasExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("irons_epic_spell_slingers", "irons_spellbooks_epicfight_casting",
         "irons_spellbooks_epicfight_armor_compat", "irons_epicfight_summon_fix",
         "epicspellsnwizards_epicfight_ironsspells_compat", "warspire_punchy_irons_compat",
         "shoulder_surfing_irons_spells_integration", "ambidexterity", "one_mana_bar",
         "irons_spellbooks_light_pollution", "irons_spells_js", "easy_villagers_iron_spells_compat");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedWorldSpellProvidersHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("wind_spellbooks", "traveloptics", "alexs_caves_spellbooks",
         "ioticspellbooks", "cataclysm_spellbooks", "esoteric_spell", "twilight_spellbooks",
         "legendary_spellbooks", "universal_spell", "iss_magicfromtheeast", "cursespells", "sarps_spells");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedIndependentMagicSystemsHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("antimagic", "ashen_grimoire", "authentic_wizardry",
         "even_more_magic", "more_magic", "osmiumsmagic", "bigeater_magic", "magicguns",
         "magictreasures", "pactmagic", "voicespells", "darkermagic");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedEquipmentAndProgressionBridgesHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("advs_spells_arts", "apprenticecodex", "arcane_mag", "arcane_mastery",
         "arcaneessenceblock", "ars_extensions", "bielgg_spells", "create_wizardry", "draconic_spells",
         "dynamic_difficulty_k", "ebwmagicprotection", "ec_isasb_plugin");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void newlyDiscoveredMagicProvidersHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("acolyte", "alignment", "alshanex_familiars", "as_you_wish",
         "beyond_legendary", "constructs_casting", "covenant_of_the_seven", "darkdoppelganger",
         "demonology", "elder_tales", "frierenvoid", "geoalignment");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedCastingAndPresentationBridgesHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("actionbar", "arcane_model_bridge", "berezka_api_for_irons_spellbooks",
         "dac_efm_iss", "dacxirons", "ebw_iron", "efis_firstperson", "efiscompat", "efs_iss",
         "emf_compat_iron_spells", "goldcrownissb", "grandsigil");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void auditedRescanUtilityAndSpellProvidersHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("grimal", "grounded_ebwiz", "gtbcs_geomancy_plus", "gtbcs_spell_lib",
         "irons_chronomancy", "irons_spells_mob_type_fix_1790741835", "iss_csw", "iss_elden_ring",
         "iss_ink_upgrade_recipes", "iss_ponder", "issrzrlink", "magic_schools", "aether_chronicles");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void requestedAddonBooksHaveStableSchoolHints(GameTestHelper helper) {
      BookSchoolHints.registerDefaults();
      Map<ResourceLocation, ResourceLocation> expected = Map.ofEntries(
         Map.entry(id("gtbcs_geomancy_plus", "codex_of_shattered_horizons"), id("gtbcs_geomancy_plus", "geo")),
         Map.entry(id("gtbcs_geomancy_plus", "bluff_instruction_manual"), id("gtbcs_geomancy_plus", "geo")),
         Map.entry(id("iss_elden_ring", "star_codex"), id("iss_elden_ring", "glintstone")),
         Map.entry(id("iss_elden_ring", "origin_codex"), id("iss_elden_ring", "glintstone")),
         Map.entry(id("aether_chronicles", "skyroot_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "zanite_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "gravitite_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "aechor_plant_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "zephyr_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "slider_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "sun_spirit_spell_book"), id("aether_chronicles", "aether")),
         Map.entry(id("aether_chronicles", "valkyrie_spell_book"), id("aether_chronicles", "aether")));
      expected.forEach((book, school) -> helper.assertTrue(school.equals(BookSchoolHints.schoolFor(book).orElse(null)),
         "Wrong or missing school hint for " + book));
      helper.succeed();
   }

   private static ResourceLocation id(String namespace, String path) {
      return new ResourceLocation(namespace, path);
   }

   @GameTest(template = "empty")
   public static void auditedProgressionStorageAndCastingBridgesHaveExplainableProfiles(GameTestHelper helper) {
      List<String> audited = List.of("minecoloniesmages", "pmmo_skill_books", "scrollshelf", "simplyenemy",
         "stones_irons_bridge", "terra_curio", "wizard_terra_cuiros", "wynncasting");
      for (String modId : audited) {
         helper.assertTrue(MagicCompatibilityCatalog.supportLevel(modId) == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER,
            modId + " was not promoted to system-compatible support");
         var profile = CompatibilityIntegrationProfiles.get(modId);
         helper.assertTrue(profile != null && !profile.covered().isEmpty(), modId + " has no explainable compatibility profile");
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void relicExchangeNeverSellsMasterBooks(GameTestHelper helper) {
      for (var item : BuiltInRegistries.ITEM) {
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
         if (item == ModItems.MASTER_GRIMOIRE.get()
            || (id != null && id.getPath().contains("master")
               && (id.getPath().contains("book") || id.getPath().contains("codex") || id.getPath().contains("grimoire")))) {
            helper.assertTrue(GrimoireRelicShop.isForbiddenMasterBook(item, id),
               "Relic exchange guard did not reject a master book: " + id);
         }
      }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void slotUpgradeReclamationReturnsPhysicalUpgrade(GameTestHelper helper) {
      var player = helper.makeMockPlayer();
      var inventory = CuriosApi.getCuriosInventory(player).resolve();
      helper.assertTrue(inventory.isPresent() && !inventory.get().getCurios().isEmpty(), "Curios inventory unavailable in reclamation test");
      var selected = inventory.get().getCurios().entrySet().stream().filter(entry -> entry.getValue().getSlots() > 0).findFirst();
      helper.assertTrue(selected.isPresent(), "No Curios slot group available for reclamation test");
      String slot = selected.get().getKey(); int before = selected.get().getValue().getSlots();
      var id = SlotUpgradeIdentity.id(slot, 999);
      inventory.get().addPermanentSlotModifier(slot, id, SlotUpgradeIdentity.MODIFIER_NAME, 1.0D, AttributeModifier.Operation.ADDITION);
      helper.assertTrue(inventory.get().getStacksHandler(slot).orElseThrow().getSlots() == before + 1, "Test slot upgrade was not installed");
      helper.assertTrue(SlotUpgradeReclamation.reclaim(player, slot) == SlotUpgradeReclamation.Result.SUCCESS,
         "Owned slot upgrade could not be reclaimed");
      helper.assertTrue(inventory.get().getStacksHandler(slot).orElseThrow().getSlots() == before, "Reclamation did not restore slot capacity");
      ItemStack returned = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())).findFirst().orElse(ItemStack.EMPTY);
      helper.assertTrue(!returned.isEmpty(), "Reclamation did not return a physical Slot Upgrade");
      helper.assertTrue(returned.hasTag() && slot.equals(returned.getTag().getString("SecSelectedCurioSlotId")),
         "Returned Slot Upgrade did not remember the reclaimed slot type");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void relicBuybackIsBoundedAndMasterSafe(GameTestHelper helper) {
      ItemStack found = new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get());
      RelicBuybackService.markPurchase(found, 1000, "gametest");
      helper.assertTrue(RelicBuybackService.quote(found) == 500, "Exchange return was not capped at fifty percent");
      helper.assertTrue(RelicBuybackService.quote(new ItemStack(ModItems.MASTER_GRIMOIRE.get())) == 0,
         "Master Grimoire became eligible for buyback");
      helper.assertTrue(RelicBuybackService.quote(new ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE)) > 0,
         "Vanilla armor was not eligible for conservative equipment salvage");
      helper.assertTrue(RelicBuybackService.quote(new ItemStack(net.minecraft.world.item.Items.STONE)) == 1,
         "Ordinary vanilla materials lack their conservative item buyback floor");
      List<ItemStack> commission = List.of(new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get()),
         new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get()));
      RelicBuybackService.markCommission(commission, 6000,
         new ResourceLocation(ArcaneHorizons.MODID, "gametest_commission"));
      int total = commission.stream().mapToInt(RelicBuybackService::quote).sum();
      helper.assertTrue(total > 0 && total <= 3000, "Commission buyback exceeded its fifty-percent refund pool");
      helper.succeed();
   }

   private static Map<ResourceLocation, List<AbstractSpell>> spellsBySchool() {
      Map<ResourceLocation, List<AbstractSpell>> result = new LinkedHashMap<>();
      for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
         ResourceLocation school = GrimoireCatalog.schoolId(spell);
         if (GrimoireCatalog.valid(spell, school)) result.computeIfAbsent(school, ignored -> new ArrayList<>()).add(spell);
      }
      return result;
   }

   private static void ownAndEquip(ItemStack master, ResourceLocation school, AbstractSpell spell) {
      ResourceLocation id = spell.getSpellResource();
      GrimoireData.learnSpell(master, school, id, Math.max(1, spell.getMinLevel()));
      if (!GrimoireData.addToActiveLoadout(master, school, id, 10)) throw new AssertionError("Could not equip " + id);
   }

   private static ItemStack inscription(AbstractSpell spell, int level) {
      ItemStack stack = new ItemStack(Items.PAPER);
      ISpellContainerMutable container = ISpellContainer.create(1, false, false).mutableCopy();
      container.addSpellAtIndex(spell, level, 0, false);
      ISpellContainer.set(stack, container.toImmutable());
      return stack;
   }

   private static void assertOnlySpell(GameTestHelper helper, ItemStack master, AbstractSpell expected) {
      var active = ISpellContainer.get(master).getActiveSpells();
      helper.assertTrue(active.size() == 1, "Expected exactly one materialized spell, found " + active.size());
      helper.assertTrue(active.get(0).getSpell().getSpellResource().equals(expected.getSpellResource()), "Wrong spell materialized after page switch");
   }
}
