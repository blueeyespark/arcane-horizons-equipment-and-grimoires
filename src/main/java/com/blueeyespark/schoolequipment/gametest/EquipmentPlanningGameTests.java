package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class EquipmentPlanningGameTests {
   private EquipmentPlanningGameTests() {}
   private static ItemStack book() {
      ItemStack book = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(book, UUID.randomUUID()); GrimoireData.setInsight(book, 1000); return book;
   }
   private static UUID plan(GameTestHelper h, ItemStack book, String item) {
      var p = h.makeMockPlayer();
      GrimoireBuildPlans.change(p, book, 0, GrimoireBuildPlans.Action.CREATE, GrimoireBuildPlans.NONE, "Comparison", 0);
      UUID id = GrimoireBuildPlans.list(book).get(0).id();
      h.assertTrue(GrimoireBuildPlans.change(p, book, GrimoireBuildPlans.revision(book), GrimoireBuildPlans.Action.ADD_ITEM, id, item, 1).success(), "Could not create inspection fixture");
      return id;
   }
   @GameTest(template = "empty")
   public static void vanillaArmorComparisonUsesNativeSlotContributions(GameTestHelper h) {
      var diamond = EquipmentPlanning.attributes(new ItemStack(Items.DIAMOND_CHESTPLATE), EquipmentSlot.CHEST);
      var iron = EquipmentPlanning.attributes(new ItemStack(Items.IRON_CHESTPLATE), EquipmentSlot.CHEST);
      var key = new EquipmentPlanning.AttributeKey(ResourceLocation.tryParse("minecraft:generic.armor"), AttributeModifier.Operation.ADDITION);
      h.assertTrue(diamond.getOrDefault(key, -1D) == 8 && iron.getOrDefault(key, -1D) == 6,
         "Armor comparison does not reflect vanilla per-item values"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void operationGroupsRemainSeparateAndTotalMultipliersCompose(GameTestHelper h) {
      ItemStack item = new ItemStack(Items.STICK);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "a", 2, AttributeModifier.Operation.ADDITION), EquipmentSlot.MAINHAND);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "b", .1, AttributeModifier.Operation.MULTIPLY_BASE), EquipmentSlot.MAINHAND);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "c", .2, AttributeModifier.Operation.MULTIPLY_TOTAL), EquipmentSlot.MAINHAND);
      item.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "d", .5, AttributeModifier.Operation.MULTIPLY_TOTAL), EquipmentSlot.MAINHAND);
      CompoundTag before = item.save(new CompoundTag()); var values = EquipmentPlanning.attributes(item, EquipmentSlot.MAINHAND);
      var id = ResourceLocation.tryParse("minecraft:generic.attack_damage");
      h.assertTrue(values.size() == 3 && values.get(new EquipmentPlanning.AttributeKey(id, AttributeModifier.Operation.ADDITION)) == 2
         && Math.abs(values.get(new EquipmentPlanning.AttributeKey(id, AttributeModifier.Operation.MULTIPLY_TOTAL)) - .8) < 1E-8
         && before.equals(item.save(new CompoundTag())), "Attribute operations were flattened, summed incorrectly or mutated NBT"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void armorAutoSlotAndOwnedVariantAreReadOnly(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack book = book(); UUID id = plan(h, book, "minecraft:diamond_chestplate");
      ItemStack target = new ItemStack(Items.DIAMOND_CHESTPLATE); target.setDamageValue(20);
      p.getInventory().setItem(0, target); p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
      CompoundTag before = book.save(new CompoundTag()), gear = target.save(new CompoundTag());
      var base = EquipmentPlanning.inspectTarget(p, book, id, GrimoireBuildPlans.revision(book), 0, 0, -1);
      var owned = EquipmentPlanning.inspectTarget(p, book, id, GrimoireBuildPlans.revision(book), 0, 1, -1);
      h.assertTrue(base.slot().equals("chest") && owned.variant() == 1 && owned.variants() == 2
         && owned.basis().contains("Owned") && before.equals(book.save(new CompoundTag())) && gear.equals(target.save(new CompoundTag()))
         && GrimoireData.insight(book) == 1000 && p.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "Inspection equipped, spent, rewrote or misidentified a variant"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void staleOrInvalidInspectionNeverChangesPlan(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack book = book(); UUID id = plan(h, book, "minecraft:diamond_helmet");
      CompoundTag before = book.save(new CompoundTag());
      h.assertTrue(EquipmentPlanning.inspectTarget(p, book, id, 0, 0, 0, -1).basis().contains("Plan changed")
         && EquipmentPlanning.inspectTarget(p, book, id, GrimoireBuildPlans.revision(book), 99, 0, -1).basis().contains("no longer")
         && EquipmentPlanning.inspectTarget(p, book, UUID.randomUUID(), GrimoireBuildPlans.revision(book), 0, 0, -1).basis().contains("no longer")
         && EquipmentPlanning.inspectTarget(p, book, id, GrimoireBuildPlans.revision(book), 0, -1, -1).basis().contains("Invalid")
         && before.equals(book.save(new CompoundTag())), "Bad inspection request mutated state or selected another target"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void nonEquipmentAndUnsupportedSlotsDoNotInventBonuses(GameTestHelper h) {
      var p = h.makeMockPlayer(); var report = EquipmentPlanning.inspect(p, new ItemStack(Items.DIRT), ItemStack.EMPTY, EquipmentSlot.MAINHAND, 0, 1, "Base example");
      h.assertTrue(report.comparison().stream().anyMatch(s -> s.contains("No standard slot modifiers"))
         && report.orbs().stream().anyMatch(s -> s.contains("Not eligible"))
         && report.comparison().stream().anyMatch(s -> s.contains("NOT final player")), "Empty attribute data became a complete stat simulation"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void orbRemainingMatchesSharedBonusCaps(GameTestHelper h) {
      var registry = h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      var holder = registry.holders().filter(type -> OrbUpgrades.cap(type.value()) >= 0 && Math.abs(type.value().amount()) > 0).findFirst().orElseThrow();
      var type = holder.value(); int full = EquipmentPlanning.remaining(UpgradeData.NONE, type);
      UpgradeData partial = new UpgradeData(Map.of(holder, 1), "head");
      h.assertTrue(full > 0 && EquipmentPlanning.remaining(partial, type) == full - 1, "Orb route did not subtract actual invested magnitude");
      UpgradeData capped = new UpgradeData(Map.of(holder, full), "head");
      h.assertTrue(EquipmentPlanning.remaining(capped, type) == 0 && !OrbUpgrades.canAdd(capped, type), "Inspector disagrees with cap eligibility"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void duplicateOwnedCopiesDoNotCreateDuplicateVariantChoices(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack book = book(); UUID id = plan(h, book, "minecraft:iron_sword");
      p.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD)); p.getInventory().setItem(1, new ItemStack(Items.IRON_SWORD));
      var report = EquipmentPlanning.inspectTarget(p, book, id, GrimoireBuildPlans.revision(book), 0, 0, -1);
      h.assertTrue(report.variants() == 2, "Identical inventory/held copies inflated variant choices"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void inspectionPacketsPreserveTargetAndCorrelation(GameTestHelper h) {
      FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try {
         var request = new RequestEquipmentPlanningPacket(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 123, 2, 1, -1);
         RequestEquipmentPlanningPacket.encode(request, buf); h.assertTrue(request.equals(RequestEquipmentPlanningPacket.decode(buf)), "Inspection request lost row/revision/correlation"); buf.clear();
         var packet = new EquipmentPlanningSnapshotPacket(request.bookId(), request.requestId(), EquipmentPlanning.unavailable("Read only"));
         EquipmentPlanningSnapshotPacket.encode(packet, buf); h.assertTrue(packet.equals(EquipmentPlanningSnapshotPacket.decode(buf)), "Inspection response lost fields");
      } finally { buf.release(); } h.succeed();
   }
   @GameTest(template = "empty")
   public static void providerReportStringsAndLineCountsAreBounded(GameTestHelper h) {
      var lines = Collections.nCopies(EquipmentPlanning.MAX_LINES + 10, "x".repeat(2000));
      var report = new EquipmentPlanning.Report("x".repeat(1000), "x".repeat(1000), 0, 1, "head", lines, lines, lines);
      h.assertTrue(report.title().length() <= 128 && report.basis().length() <= 256
         && report.orbs().size() == EquipmentPlanning.MAX_LINES && report.orbs().get(report.orbs().size() - 1).contains("omitted")
         && report.comparison().stream().allMatch(s -> s.length() <= EquipmentPlanning.MAX_LINE_LENGTH), "Unbounded provider report reached wire data"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void realOrbReportNeverAppliesOrConsumesUpgrades(GameTestHelper h) {
      var p = h.makeMockPlayer(); ItemStack item = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      CompoundTag before = item.save(new CompoundTag());
      var report = EquipmentPlanning.inspect(p, item, ItemStack.EMPTY, EquipmentSlot.MAINHAND, 0, 1, "Read-only fixture");
      h.assertTrue(before.equals(item.save(new CompoundTag())) && !UpgradeData.hasUpgradeData(item)
         && report.orbs().stream().anyMatch(s -> s.contains("shared attribute caps")), "Upgrade planning wrote upgrades or omitted shared-cap warning"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void unresolvedSavedOrbDataDoesNotBecomeAFreshUpgradeBudget(GameTestHelper h) {
      try {
      ItemStack item = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      CompoundTag data = new CompoundTag(), upgrades = new CompoundTag();
      upgrades.putInt("missing_provider:unknown_orb", 5); data.put(UpgradeData.UPGRADES, upgrades); data.putString(UpgradeData.SLOT, "head");
      item.getOrCreateTag().put(UpgradeData.NBT, data); CompoundTag before = item.save(new CompoundTag());
      var report = EquipmentPlanning.inspect(h.makeMockPlayer(), item, ItemStack.EMPTY, EquipmentSlot.HEAD, 0, 1, "Unresolved fixture");
      h.assertTrue(report.orbs().stream().anyMatch(s -> s.contains("Upgrade data unavailable"))
         && before.equals(item.save(new CompoundTag())), "Unresolved investment was discarded or shown as fresh remaining capacity"); h.succeed();
      } catch (Throwable failure) {
         failure.printStackTrace();
         throw new AssertionError("Unresolved orb report failed", failure);
      }
   }
}
