package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import static com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BuildPlanningGameTests {
   private BuildPlanningGameTests() {}
   private static ItemStack book() {
      ItemStack b = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(b, UUID.randomUUID()); GrimoireData.setInsight(b, 12345); return b;
   }
   private static UUID create(GameTestHelper h, ItemStack b) {
      var result = change(h.makeMockPlayer(), b, revision(b), Action.CREATE, NONE, "Fire Spellblade", 0);
      h.assertTrue(result.success(), "Could not create fixture plan: " + result.message()); return list(b).get(0).id();
   }

   @GameTest(template = "empty")
   public static void planReadsNeverInitializeOrModifyFreshBooks(GameTestHelper h) {
      ItemStack fresh = new ItemStack(ModItems.MASTER_GRIMOIRE.get()); CompoundTag before = fresh.save(new CompoundTag());
      h.assertTrue(list(fresh).isEmpty() && revision(fresh) == 0 && pinned(fresh).equals(NONE)
         && before.equals(fresh.save(new CompoundTag())), "Read-only planning initialized or changed NBT"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void namedPlansAndPinSurviveBookRoundTrip(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      h.assertTrue(change(p, b, revision(b), Action.RENAME, id, "Support Mage", 0).success(), "Rename failed");
      h.assertTrue(change(p, b, revision(b), Action.PIN, id, "", 0).success(), "Pin failed");
      ItemStack restored = ItemStack.of(b.save(new CompoundTag()));
      h.assertTrue(list(restored).equals(list(b)) && pinned(restored).equals(id) && revision(restored) == revision(b), "Plan persistence changed identity or pin");
      h.assertTrue(change(p, b, revision(b), Action.DELETE, id, "", 0).success() && list(b).isEmpty() && pinned(b).equals(NONE), "Delete retained stale pin"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void stalePlanningEditsCannotRepeatOrChangeEconomy(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b); int rev = revision(b);
      var action = change(p, b, rev, Action.ADD_ITEM, id, "minecraft:diamond_helmet", 1);
      h.assertTrue(action.success(), "Valid item target rejected"); CompoundTag saved = b.save(new CompoundTag());
      h.assertTrue(!change(p, b, rev, Action.DELETE, id, "", 0).success() && saved.equals(b.save(new CompoundTag()))
         && GrimoireData.insight(b) == 12345 && p.getInventory().countItem(Items.DIAMOND_HELMET) == 0, "Stale plan edit mutated state or granted equipment"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void invalidPlanNamesAndTargetsLeaveStateUntouched(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b); CompoundTag before = b.save(new CompoundTag());
      h.assertTrue(!change(p, b, revision(b), Action.CREATE, id, "fire spellblade", 0).success(), "CREATE bypassed duplicate name via existing ID");
      for (String name : List.of("", "x".repeat(33), "bad\nname", "bad\u00a7name"))
         h.assertTrue(!change(p, b, revision(b), Action.RENAME, id, name, 0).success(), "Invalid name accepted");
      h.assertTrue(!change(p, b, revision(b), Action.ADD_ITEM, id, "missing_provider:item", 1).success()
         && !change(p, b, revision(b), Action.ADD_ITEM, id, "minecraft:air", 1).success()
         && !change(p, b, revision(b), Action.ADD_ITEM, id, "minecraft:stone", 65).success()
         && !change(p, b, revision(b), Action.ADD_SPELL, id, "missing_provider:spell", 1).success()
         && before.equals(b.save(new CompoundTag())), "Invalid target changed a plan"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void plansAndTargetsRespectHardLimits(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      for (int i = 1; i < MAX_PLANS; i++) h.assertTrue(change(p, b, revision(b), Action.CREATE, NONE, "Plan " + i, 0).success(), "Valid plan limit rejected");
      h.assertTrue(!change(p, b, revision(b), Action.CREATE, NONE, "Overflow", 0).success() && list(b).size() == MAX_PLANS, "Plan limit exceeded");
      var items = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().filter(item -> !new ItemStack(item).isEmpty()).limit(MAX_TARGETS + 1).toList();
      for (int i = 0; i < MAX_TARGETS; i++) h.assertTrue(change(p, b, revision(b), Action.ADD_ITEM, id,
         net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(items.get(i)).toString(), 1).success(), "Valid target rejected");
      h.assertTrue(!change(p, b, revision(b), Action.ADD_ITEM, id,
         net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(items.get(MAX_TARGETS)).toString(), 1).success()
         && list(b).get(0).targets().size() == MAX_TARGETS, "Target limit exceeded"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void captureOnlyRecordsReferencesAndDoesNotEquipOrUnlock(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
      p.getInventory().setItem(36, new ItemStack(Items.IRON_BOOTS));
      var spell = io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getValues().stream().filter(s -> s.isEnabled() && s.allowCrafting()).findFirst().orElseThrow();
      var school = GrimoireCatalog.schoolId(spell); GrimoireData.learnSpell(b, school, spell.getSpellResource(), 1);
      GrimoireData.setActiveLoadout(b, school, List.of(spell.getSpellResource()), 10);
      GrimoireData.setActiveSchool(b, school);
      var beforeSlots = GrimoireData.activeLoadoutSlots(b, school);
      h.assertTrue(change(p, b, revision(b), Action.CAPTURE, id, "", 0).success(), "Capture failed");
      var targets = list(b).get(0).targets();
      h.assertTrue(targets.stream().anyMatch(t -> t.id().equals(ResourceLocation.tryParse("minecraft:diamond_sword"))), "Capture missed held gear");
      h.assertTrue(targets.stream().anyMatch(t -> t.kind() == Kind.SPELL && t.id().equals(spell.getSpellResource()))
         && p.getInventory().countItem(Items.DIAMOND_SWORD) == 1 && p.getInventory().getItem(36).is(Items.IRON_BOOTS)
         && GrimoireData.activeLoadoutSlots(b, school).equals(beforeSlots) && GrimoireData.insight(b) == 12345
         && GrimoireData.castCount(b, school, spell.getSpellResource()) == 0, "Capture altered equipment, casting, currency or mastery"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void serverProgressCountsHandsAndArmorOnceAndRespondsToInventory(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      change(p, b, revision(b), Action.ADD_ITEM, id, "minecraft:diamond", 5);
      p.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 3)); p.getInventory().setItem(40, new ItemStack(Items.DIAMOND, 2));
      var row = BuildPlanProgress.snapshot(p, b).plans().get(0).rows().get(0);
      h.assertTrue(row.owned() == 5 && row.ready(), "Main/offhand were counted twice or ignored");
      p.getInventory().getItem(0).shrink(1);
      row = BuildPlanProgress.snapshot(p, b).plans().get(0).rows().get(0);
      h.assertTrue(row.owned() == 4 && !row.ready(), "Progress did not observe removed inventory"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void missingProvidersRemainVisibleAndCannotBeReady(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      change(p, b, revision(b), Action.ADD_ITEM, id, "minecraft:stone", 1);
      GrimoireData.root(b).getCompound("BuildPlanning").getList("Plans", 10).getCompound(0)
         .getList("Targets", 10).getCompound(0).putString("Id", "missing_provider:artifact");
      var row = BuildPlanProgress.snapshot(p, b).plans().get(0).rows().get(0);
      h.assertTrue(!row.available() && !row.ready() && row.target().id().toString().equals("missing_provider:artifact"), "Removed provider was erased or reported complete"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void spellGoalsTrackInscribedLevelsWithoutGrantingThem(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      var spell = io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getValues().stream()
         .filter(s -> s.isEnabled() && s.allowCrafting() && GrimoireCatalog.schoolId(s) != null).findFirst().orElseThrow();
      int goal = Math.min(2, spell.getMaxLevel());
      h.assertTrue(change(p, b, revision(b), Action.ADD_SPELL, id, spell.getSpellResource().toString(), goal).success(), "Valid spell goal rejected");
      h.assertTrue(!BuildPlanProgress.snapshot(p, b).plans().get(0).rows().get(0).ready(), "Planning granted a spell");
      GrimoireData.learnSpell(b, GrimoireCatalog.schoolId(spell), spell.getSpellResource(), goal);
      h.assertTrue(BuildPlanProgress.snapshot(p, b).plans().get(0).rows().get(0).ready()
         && GrimoireData.insight(b) == 12345 && GrimoireData.castCount(b, GrimoireCatalog.schoolId(spell), spell.getSpellResource()) == 0, "Spell observation changed economy/mastery"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void plannerPacketRoundTripsActualProgress(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack b = book(); UUID id = create(h, b);
      change(p, b, revision(b), Action.ADD_ITEM, id, "minecraft:diamond_helmet", 1);
      FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try {
         var edit = new ManageBuildPlanPacket(GrimoireData.bookId(b), UUID.randomUUID(), revision(b), Action.REMOVE, id, "", 0);
         ManageBuildPlanPacket.encode(edit, buf); h.assertTrue(edit.equals(ManageBuildPlanPacket.decode(buf)), "Planner edit packet lost identity or revision"); buf.clear();
         var response = new BuildPlanSnapshotPacket(GrimoireData.bookId(b), edit.requestId(), BuildPlanProgress.snapshot(p, b), "Updated");
         BuildPlanSnapshotPacket.encode(response, buf); h.assertTrue(buf.readableBytes() < 256 * 1024, "Plan response exceeds packet budget");
         h.assertTrue(response.equals(BuildPlanSnapshotPacket.decode(buf)), "Plan response lost targets/progress");
      } finally { buf.release(); } h.succeed();
   }

   @GameTest(template = "empty")
   public static void equalRevisionPlanningRepliesRequireExactRequest(GameTestHelper h) {
      UUID book = UUID.randomUUID(), oldRequest = UUID.randomUUID(), activeRequest = UUID.randomUUID();
      var snapshot = new BuildPlanProgress.Snapshot(7, NONE, List.of());
      var oldReply = new BuildPlanSnapshotPacket(book, oldRequest, snapshot, "Old refresh");
      var currentReply = new BuildPlanSnapshotPacket(book, activeRequest, snapshot, "Current edit rejected safely");
      h.assertTrue(!oldReply.matches(book, activeRequest, 7) && currentReply.matches(book, activeRequest, 7),
         "Equal revision allowed an unrelated refresh to acknowledge the active edit"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void newerPlanningRepliesCannotCrossBookOrRequest(GameTestHelper h) {
      UUID book = UUID.randomUUID(), request = UUID.randomUUID();
      var reply = new BuildPlanSnapshotPacket(book, request, new BuildPlanProgress.Snapshot(12, NONE, List.of()), "Saved");
      h.assertTrue(reply.matches(book, request, 10) && !reply.matches(UUID.randomUUID(), request, 10)
         && !reply.matches(book, UUID.randomUUID(), 10) && !reply.matches(book, request, 13),
         "Book/request/revision correlation accepted a foreign, unrelated or stale reply"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void completedOrTimedOutPlanningRequestsRejectLateReplies(GameTestHelper h) {
      UUID book = UUID.randomUUID(), request = UUID.randomUUID();
      var reply = new BuildPlanSnapshotPacket(book, request, new BuildPlanProgress.Snapshot(2, NONE, List.of()), "Saved");
      h.assertTrue(!reply.matches(book, null, 0) && !reply.matches(book, UUID.randomUUID(), 0),
         "A consumed/expired response could acknowledge no request or a replacement refresh"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void orbSaveAndPlanningRefreshRemainDistinctOnWire(GameTestHelper h) {
      UUID book = UUID.randomUUID(), plan = UUID.randomUUID(), saveRequest = UUID.randomUUID(), refreshRequest = UUID.randomUUID();
      var edit = new ManageBuildPlanPacket(book, saveRequest, 4, Action.ADD_UPGRADE, plan,
         "minecraft:diamond_helmet|test:orb", 1);
      FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try {
         ManageBuildPlanPacket.encode(edit, buf);
         var decoded = ManageBuildPlanPacket.decode(buf);
         h.assertTrue(decoded.equals(edit), "Orb save lost its correlation identity on the wire"); buf.clear();
         var reply = new BuildPlanSnapshotPacket(decoded.bookId(), decoded.requestId(), new BuildPlanProgress.Snapshot(5, NONE, List.of()), "Saved");
         BuildPlanSnapshotPacket.encode(reply, buf); var decodedReply = BuildPlanSnapshotPacket.decode(buf);
         h.assertTrue(decodedReply.matches(book, saveRequest, 4) && !decodedReply.matches(book, refreshRequest, 4),
            "Orb save acknowledgement could clear an independent planning refresh");
      } finally { buf.release(); } h.succeed();
   }

   @GameTest(template = "empty")
   public static void corruptPlanEntriesAreWithheldReadOnlyWithoutReadMutation(GameTestHelper h) {
      ItemStack b = book(); create(h, b);
      var data = GrimoireData.root(b).getCompound("BuildPlanning"); ListTag plans = data.getList("Plans", 10);
      ListTag targets = new ListTag();
      for (int i = 0; i < 100; i++) {
         CompoundTag t = new CompoundTag(); t.putString("Id", "minecraft:stone"); t.putString("Kind", "NOT_A_KIND"); t.putInt("Amount", 1); targets.add(t);
      }
      plans.getCompound(0).put("Targets", targets); plans.add(new CompoundTag()); CompoundTag before = b.save(new CompoundTag());
      h.assertTrue(!supported(b)&&list(b).isEmpty()&&BuildPlanProgress.snapshot(h.makeMockPlayer(),b).readOnly()&&before.equals(b.save(new CompoundTag())), "Malformed plan exposed partial evidence, exceeded bounds, or mutated on read"); h.succeed();
   }

   @GameTest(template = "empty")
   public static void futureBookFormatsAreNotOverwrittenByPlanning(GameTestHelper h) {
      ItemStack b = book(); GrimoireData.root(b).putInt("Format", GrimoireData.FORMAT + 1);
      CompoundTag before = b.save(new CompoundTag());
      h.assertTrue(!change(h.makeMockPlayer(), b, revision(b), Action.CREATE, NONE, "Future", 0).success()
         && before.equals(b.save(new CompoundTag())), "Planner overwrote a future-format book"); h.succeed();
   }
}
