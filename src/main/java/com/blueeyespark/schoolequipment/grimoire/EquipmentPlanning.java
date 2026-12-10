package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** Read-only server reports. All provider APIs see disposable copies, never live equipment. */
public final class EquipmentPlanning {
   public static final int MAX_LINES = 128, MAX_LINE_LENGTH = 512, MAX_VARIANTS = 64, MAX_ORBS = 96, MAX_SAVED_ORBS = 256;
   public record OrbChoice(ResourceLocation id, String name, int maximum) {
      public OrbChoice { name = bound(name, 128); maximum = Math.min(64, Math.max(1, maximum)); }
   }
   public record Report(String title, String basis, int variant, int variants, String slot,
                        List<String> comparison, List<String> orbs, List<String> details, List<OrbChoice> choices, List<String> acquisition) {
      public Report(String title, String basis, int variant, int variants, String slot, List<String> comparison, List<String> orbs, List<String> details, List<OrbChoice> choices) {
         this(title,basis,variant,variants,slot,comparison,orbs,details,choices,List.of("Acquisition report unavailable; refresh the planned target."));
      }
      public Report(String title, String basis, int variant, int variants, String slot, List<String> comparison, List<String> orbs, List<String> details) {
         this(title, basis, variant, variants, slot, comparison, orbs, details, List.of());
      }
      public Report {
         if (variant < 0 || variants < 1 || variants > MAX_VARIANTS + 1 || variant >= variants) throw new IllegalArgumentException("Invalid equipment variant");
         title = bound(title, 128); basis = bound(basis, 256); slot = bound(slot, 32);
         comparison = bounded(comparison); orbs = bounded(orbs); details = bounded(details); acquisition = bounded(acquisition);
         choices = List.copyOf(choices.subList(0, Math.min(MAX_ORBS, choices.size())));
      }
   }
   public record AttributeKey(ResourceLocation id, AttributeModifier.Operation operation) {}
   private EquipmentPlanning() {}

   private static String bound(String text, int maximum) {
      StringBuilder clean = new StringBuilder();
      for (int i = 0; i < text.length() && clean.length() <= maximum; i++) {
         char c = text.charAt(i);
         if (c == '\u00a7') { if (i + 1 < text.length()) i++; continue; }
         clean.append(Character.isISOControl(c) || Character.getType(c) == Character.FORMAT ? ' ' : c);
      }
      return clean.length() <= maximum ? clean.toString() : clean.substring(0, maximum - 3) + "...";
   }
   private static List<String> bounded(List<String> lines) {
      List<String> copy = new ArrayList<>();
      for (String line : lines) { if (copy.size() == (lines.size() > MAX_LINES ? MAX_LINES - 1 : MAX_LINES)) break; copy.add(bound(line, MAX_LINE_LENGTH)); }
      if (lines.size() > MAX_LINES) copy.add("Additional report lines omitted by the safety limit.");
      return List.copyOf(copy);
   }
   public static Report unavailable(String message) {
      return new Report("Equipment Planning", message, 0, 1, "AUTO", List.of(message), List.of(message), List.of(message), List.of(), List.of(message));
   }

   /** Independent of player totals: aggregate per-item contributions by attribute AND operation. */
   public static Map<AttributeKey,Double> attributes(ItemStack original, EquipmentSlot slot) {
      Map<AttributeKey,Double> values = new LinkedHashMap<>();
      if (original.isEmpty()) return values;
      var modifiers = original.copy().getAttributeModifiers(slot);
      for (var entry : modifiers.entries()) {
         ResourceLocation id = BuiltInRegistries.ATTRIBUTE.getKey(entry.getKey());
         double amount = entry.getValue().getAmount();
         if (id == null) continue;
         if (!Double.isFinite(amount)) throw new IllegalArgumentException("Non-finite attribute amount");
         AttributeKey key = new AttributeKey(id, entry.getValue().getOperation());
         double combined = !values.containsKey(key) ? amount : key.operation() == AttributeModifier.Operation.MULTIPLY_TOTAL
            ? (1 + values.get(key)) * (1 + amount) - 1 : values.get(key) + amount;
         if (!Double.isFinite(combined)) throw new IllegalArgumentException("Attribute contribution overflow");
         values.put(key, combined);
      }
      return values;
   }
   public static int remaining(Object rawData, Object rawType) {
      UpgradeData data=UpgradeData.wrap(rawData); UpgradeOrbType type=UpgradeOrbType.of(rawType);
      double step = Math.abs(type.amount()), cap = OrbUpgrades.maximumBonus(type);
      if (!Double.isFinite(step) || step <= 0 || !Double.isFinite(cap)) return 0;
      if (OrbUpgrades.cap(type) < 0)
         return (int)Math.max(0L, Math.min(Integer.MAX_VALUE, (long)ServerConfigs.MAX_UPGRADES.get() - data.getTotalUpgrades()));
      double left = Math.floor((cap - OrbUpgrades.usedBonus(data, type)) / step + 1.0E-7D);
      return (int)Math.max(0, Math.min(Integer.MAX_VALUE, left));
   }
   public static UpgradeData upgradesForPlanning(ItemStack original, net.minecraft.core.RegistryAccess access) {
      return UpgradeData.read(original, access);
   }

   public static Report inspectTarget(Player player, ItemStack book, UUID planId, int revision, int index, int variant, int slotChoice) {
      if (player.level().isClientSide || !GrimoireLocator.isMaster(book)) return unavailable("A server-owned Master Grimoire is required.");
      if(!GrimoireBuildPlans.supported(book))return unavailable("Planning data is unsupported and preserved read-only. No item selection is confirmed.");
      if (revision != GrimoireBuildPlans.revision(book)) return unavailable("Plan changed. Return to Build Planning and reopen this target.");
      var plan = GrimoireBuildPlans.list(book).stream().filter(p -> p.id().equals(planId)).findFirst();
      if (plan.isEmpty() || index < 0 || index >= plan.get().targets().size()) return unavailable("That planned target no longer exists.");
      var target = plan.get().targets().get(index);
      if (target.kind() != GrimoireBuildPlans.Kind.ITEM || !BuiltInRegistries.ITEM.containsKey(target.id())) return unavailable("This target has no installed item to inspect.");
      if (slotChoice < -1 || slotChoice >= EquipmentSlot.values().length || variant < 0 || variant > MAX_VARIANTS) return unavailable("Invalid comparison selection.");
      try {
         List<ItemStack> variants = new ArrayList<>();
         for (int i = 0; i < player.getInventory().getContainerSize(); i++) addVariant(variants, player.getInventory().getItem(i), target.id());
         for (ItemStack stack : GrimoireBuildPlans.equipped(player)) addVariant(variants, stack, target.id());
         int chosen = Math.min(variant, variants.size());
         ItemStack candidate = chosen == 0 ? new ItemStack(BuiltInRegistries.ITEM.get(target.id())) : variants.get(chosen - 1).copy();
         EquipmentSlot slot = slotChoice < 0 ? candidate.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot() : EquipmentSlot.MAINHAND
            : EquipmentSlot.values()[slotChoice];
         String basis = chosen == 0 ? "Base item example; no owned enchantments or upgrades." : "Owned variant " + chosen + "/" + variants.size() + "; read-only copy.";
         var report=inspect(player, candidate, player.getItemBySlot(slot).copy(), slot, chosen, variants.size() + 1, basis);
         List<String> orbReport=new ArrayList<>(JointOrbGoalAudit.inspect(candidate,plan.get().targets(),player.level().registryAccess(),chosen>0));
         orbReport.addAll(NativeOrbRoutePlanning.inspect(player,candidate,plan.get().targets(),chosen>0));
         orbReport.addAll(report.orbs());
         return new Report(report.title(),report.basis(),report.variant(),report.variants(),report.slot(),report.comparison(),orbReport,report.details(),report.choices(),
            AcquisitionRoutes.inspect(player,target.id(),target.amount()));
      } catch (RuntimeException | LinkageError unsafeProvider) { return unavailable("Provider item could not be inspected safely. Nothing was changed."); }
   }
   private static void addVariant(List<ItemStack> variants, ItemStack stack, ResourceLocation item) {
      if (stack.isEmpty() || variants.size() >= MAX_VARIANTS || !BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(item)) return;
      ItemStack copy = stack.copy(); copy.setCount(1);
      if (variants.stream().noneMatch(old -> ItemStack.isSameItemSameTags(old, copy))) variants.add(copy);
   }
   /** Resolve a CURRENT server hand, not a client-supplied item or a saved-plan variant. */
   public static Report inspectHeld(Player player, ItemStack book, int hand, int slotChoice) {
      if (player.level().isClientSide || !GrimoireLocator.isMaster(book)) return unavailable("A server-owned Master Grimoire is required.");
      if (hand < 0 || hand > 1 || slotChoice < -1 || slotChoice >= EquipmentSlot.values().length)
         return unavailable("Invalid held-item inspection selection.");
      try {
         ItemStack candidate = (hand == 0 ? player.getMainHandItem() : player.getOffhandItem()).copy();
         String source = hand == 0 ? "MAIN HAND" : "OFFHAND";
         if (candidate.isEmpty()) return unavailable(source + " is empty. Switch hand or hold an item and REFRESH.");
         EquipmentSlot slot = slotChoice < 0 ? candidate.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot()
            : hand == 0 ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND : EquipmentSlot.values()[slotChoice];
         String basis = "Current server " + source + "; owned read-only snapshot, not a reserved item. Refresh after moving gear.";
         var report = inspect(player, candidate, player.getItemBySlot(slot).copy(), slot, 1, 2, basis);
         List<String> details = new ArrayList<>(report.details());
         details.add(0, "Source: " + source + " | stack count " + candidate.getCount() + ". Quotes below are for ONE item, not the whole stack.");
         return new Report(report.title(), basis, 1, 2, report.slot(), report.comparison(), report.orbs(), details, List.of(),
            AcquisitionRoutes.inspect(player, BuiltInRegistries.ITEM.getKey(candidate.getItem()), 1));
      } catch (RuntimeException | LinkageError unsafeProvider) {
         return unavailable("Held item could not be inspected safely. Nothing was changed.");
      }
   }
   /** A verified owned-address picker supplies a current copy; this factory never selects or mutates inventory. */
   public static Report inspectOwned(Player player, ItemStack book, ItemStack candidate, int slotChoice, String basis) {
      if (player == null || player.level().isClientSide || book == null || !GrimoireLocator.isMaster(book))
         return unavailable("A server-owned Master Grimoire is required.");
      if (slotChoice < -1 || slotChoice >= EquipmentSlot.values().length || candidate == null || candidate.isEmpty())
         return unavailable("Invalid owned-item inspection selection.");
      try {
         ItemStack copy = candidate.copy();
         EquipmentSlot slot = slotChoice < 0 ? copy.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot()
            : EquipmentSlot.MAINHAND : EquipmentSlot.values()[slotChoice];
         String source = bound(Objects.requireNonNull(basis), 256);
         var report = inspect(player, copy, player.getItemBySlot(slot).copy(), slot, 1, 2, source);
         List<String> details = new ArrayList<>(report.details());
         details.add(0, "Owned stack count " + copy.getCount() + ". Quotes below are for ONE item, not the whole stack.");
         return new Report(report.title(), source, 1, 2, report.slot(), report.comparison(), report.orbs(), details, List.of(),
            AcquisitionRoutes.inspect(player, BuiltInRegistries.ITEM.getKey(copy.getItem()), 1));
      } catch (RuntimeException | LinkageError unsafeProvider) {
         return unavailable("Owned item could not be inspected safely. Nothing was changed.");
      }
   }
   public static Report inspect(Player player, ItemStack candidate, ItemStack equipped, EquipmentSlot slot,
                                int variant, int variants, String basis) {
      if (player.level().isClientSide) throw new IllegalStateException("Equipment planning belongs to the server");
      candidate = candidate.copy(); equipped = equipped.copy();
      List<String> comparison = new ArrayList<>(), orbs = new ArrayList<>(), details = new ArrayList<>();
      List<OrbChoice> choices = new ArrayList<>();
      comparison.add("Per-item attribute contributions for " + slot.getName() + ", NOT final player damage, mana, resistance or set effects.");
      comparison.add("Target: " + safeName(candidate) + " | Equipped: " + (equipped.isEmpty() ? "empty" : safeName(equipped)));
      comparison.add("Operations stay separate. Delta is target minus equipped; a positive number is not always better.");
      try {
         var target = attributes(candidate, slot); var current = attributes(equipped, slot);
         Set<AttributeKey> keys = new TreeSet<>(Comparator.comparing((AttributeKey key) -> key.id().toString()).thenComparing(key -> key.operation().name()));
         keys.addAll(target.keySet()); keys.addAll(current.keySet());
         for (AttributeKey key : keys) {
            double to = target.getOrDefault(key, 0D), from = current.getOrDefault(key, 0D);
            if (!Double.isFinite(to - from) || key.operation() != AttributeModifier.Operation.ADDITION
                  && (!Double.isFinite(to * 100) || !Double.isFinite(from * 100) || !Double.isFinite((to - from) * 100)))
               throw new IllegalArgumentException("Attribute comparison overflow");
            comparison.add(key.id() + " | " + key.operation() + " | target " + format(to, key.operation())
               + " | equipped " + format(from, key.operation()) + " | delta " + format(to - from, key.operation()));
         }
         if (keys.isEmpty()) comparison.add("No standard slot modifiers reported. This does NOT prove the item has no effects.");
      } catch (RuntimeException | LinkageError unsafeAttributes) {
         comparison.clear(); comparison.add("Standard attribute comparison unavailable: provider data is unresolved, non-finite or outside safe numeric limits. No partial numeric comparison is retained.");
      }
      comparison.add("Per-item rows do not resolve UUID conflicts. The separate player snapshot below checks whether a standard-slot replacement can be reconciled safely.");
      comparison.add("");comparison.addAll(EquipmentBonusBreakdown.report(player,candidate,equipped,slot));
      comparison.add("");comparison.addAll(PlayerAttributeProjection.inspect(player,candidate,equipped,slot));
      comparison.add("");comparison.addAll(ConditionalEquipmentPreview.inspect(player,Map.of(slot,candidate)).lines());
      comparison.addAll(AtlasSetPreview.inspect(player,Map.of(slot,candidate)));
      details.add("Target ID: " + BuiltInRegistries.ITEM.getKey(candidate.getItem()));
      details.add(basis);
      details.addAll(RelicAppraisal.inspect(player, candidate, variant > 0));
      details.add("Item quantity goals match base IDs. Save exact-orb goals separately through Orb Routes > Plan Orb. Enchantment requirements are not tracked.");
      details.add("Target durability: " + durability(candidate) + " | Equipped durability: " + durability(equipped));
      try {
         var enchants = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(candidate.copy());
         if (enchants.isEmpty()) details.add("Target enchantments: none reported.");
         enchants.forEach((enchantment, level) -> details.add("Target enchantment: " + BuiltInRegistries.ENCHANTMENT.getKey(enchantment) + " level " + level));
      } catch (RuntimeException | LinkageError unsafeEnchantments) { details.add("Enchantment inspection unavailable."); }
      orbs.add("Independent routes for this one item; shared attribute caps mean you cannot add all listed routes together.");
      orbs.add("Independent-route counts include inventory and functional Curios. Saved-goal native material/XP routes use MAIN inventory only. Station access and external menu patches are not certified.");
      try {
         if (!OrbUpgrades.canApplyTo(candidate.copy())) orbs.add("Not eligible for AH orb upgrades under the current native item blacklist/rules.");
         else {
            ItemStack copy = candidate.copy();
            var registry = UpgradeOrbTypeRegistry.registry(player.level().registryAccess()).orElse(null);
            UpgradeData data = upgradesForPlanning(copy, player.level().registryAccess());
            var supplies = PlanningOrbSupplies.snapshot(player);
            if (supplies.unsafeStacks() > 0) orbs.add("Some reagent stacks could not be resolved safely; supply totals may be incomplete.");
            int seen = 0;
            if (registry != null) for (var holder : registry.holders().toList()) {
               if (seen++ >= MAX_ORBS) { orbs.add("Additional orb definitions omitted by the report limit."); break; }
               try {
                  var type = holder.value(); int remaining = remaining(data, type);
                  ResourceLocation typeId = registry.getKey(type), attribute = OrbUpgrades.id(type);
                  ItemStack reagent = OrbUpgrades.reagentExample(holder, player.level().registryAccess());
                  boolean mapped = !reagent.isEmpty() && OrbUpgrades.resolveOrb(reagent.copy(), player.level().registryAccess())
                     .map(resolved -> resolved.unwrapKey().equals(holder.unwrapKey())).orElse(false);
                  ResourceLocation reagentId = reagent.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(reagent.getItem());
                  String reagentText = reagentId == null ? "No reagent item registered" : reagentId + " (exact-definition have " + supplies.count(typeId) + ")";
                  String cap = OrbUpgrades.cap(type) < 0 ? "native total-upgrade limit" : "shared attribute cap " + number(OrbUpgrades.maximumBonus(type));
                  int fresh = remaining(UpgradeData.NONE, type);
                  if (typeId != null && fresh > 0 && mapped) choices.add(new OrbChoice(typeId, reagent.isEmpty() ? typeId.toString() : safeName(reagent), fresh));
                  orbs.add(typeId + " | " + attribute + " | per orb " + number(type.amount()) + " " + type.operation()
                     + " | used magnitude " + number(OrbUpgrades.usedBonus(data, type)) + " | " + cap + " | remaining " + remaining
                     + " | reagent " + reagentText + " | " + (!mapped ? "reagent not safely resolvable" : remaining == 0 ? "CAPPED" : "AH rules allow next orb; confirm at Arcane Anvil"));
               } catch (RuntimeException | LinkageError unsafeOrb) { orbs.add("An orb provider definition could not be inspected safely."); }
            }
            if (registry == null || seen == 0) orbs.add("No live orb definitions are available.");
         }
      } catch (RuntimeException | LinkageError unsafeUpgrades) { orbs.add("Upgrade data unavailable; no upgrade eligibility is claimed."); }
      return new Report(safeName(candidate), basis, variant, variants, slot.getName(), comparison, orbs, details, choices);
   }
   private static String safeName(ItemStack stack) {
      try { return stack.getHoverName().getString(); }
      catch (RuntimeException | LinkageError unsafeName) { return BuiltInRegistries.ITEM.getKey(stack.getItem()) + " [name unavailable]"; }
   }
   private static String number(double value) { return String.format(Locale.ROOT, "%.4f", value); }
   private static String format(double value, AttributeModifier.Operation operation) {
      return number(operation == AttributeModifier.Operation.ADDITION ? value : value * 100) + (operation == AttributeModifier.Operation.ADDITION ? "" : "%");
   }
   private static String durability(ItemStack stack) {
      try {
      return stack.isEmpty() ? "empty" : !stack.isDamageableItem() ? "not damageable"
         : Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage();
      } catch (RuntimeException | LinkageError unsafeDurability) { return "provider data unavailable"; }
   }
}
