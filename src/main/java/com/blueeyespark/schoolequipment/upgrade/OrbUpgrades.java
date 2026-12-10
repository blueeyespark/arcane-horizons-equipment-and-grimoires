package com.blueeyespark.schoolequipment.upgrade;

import com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;


import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import io.redspace.ironsspellbooks.util.UpgradeUtils;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import net.minecraftforge.registries.ForgeRegistries;

public final class OrbUpgrades {
   public static final int CONVERGENCE_SCHOOLS_PER_RANK = 3;
   public static final int CONVERGENCE_MAX_RANK = 5;
   public static final double CONVERGENCE_POWER_PER_RANK = 0.03D;
   public static final double CONVERGENCE_MANA_PER_RANK = 50.0D;

   private OrbUpgrades() {
   }

   /** Validate saved investment through the portable native reader. Modern
    * holders come from the live registry, never a process-wide codec cache. */
   public static UpgradeData read(ItemStack stack, RegistryAccess access) {
      return UpgradeData.read(stack, access);
   }

   public static ResourceLocation id(Object rawType) {
      UpgradeOrbType type = UpgradeOrbType.of(rawType);
      return ForgeRegistries.ATTRIBUTES.getKey((Attribute)type.attribute().value());
   }

   public static int cap(Object rawType) {
      UpgradeOrbType type = UpgradeOrbType.of(rawType);
      ResourceLocation id = id(type);
      if (id == null) {
         return -1;
      } else {
         OrbLimits.Category category = OrbLimits.rule(id.toString()).category();
         double maximum = AdaptiveBalanceProfile.orbMaximum(category);
         double amount = Math.abs(type.amount());
         return maximum < 0.0D || amount <= 0.0D ? -1 : Math.max(1, (int)Math.floor(maximum / amount + 1.0E-7D));
      }
   }

   public static double step(Object rawType) {
      UpgradeOrbType type = UpgradeOrbType.of(rawType);
      ResourceLocation id = id(type);
      return type.amount();
   }

   public static double maximumBonus(Object rawType) {
      UpgradeOrbType type = UpgradeOrbType.of(rawType);
      ResourceLocation id = id(type);
      return id == null ? -1.0D : AdaptiveBalanceProfile.orbMaximum(OrbLimits.rule(id.toString()).category());
   }

   public static double usedBonus(Object rawData, Object rawType) {
      UpgradeData data = UpgradeData.wrap(rawData); UpgradeOrbType type = UpgradeOrbType.of(rawType);
      double used = 0.0D;
      for (Map.Entry<Holder<UpgradeOrbType>, Integer> entry : data.upgrades().entrySet()) {
         UpgradeOrbType existing = entry.getKey().value();
         if (existing.attribute().value() == type.attribute().value()) {
            used += Math.max(0, entry.getValue()) * Math.abs(existing.amount());
         }
      }
      return used;
   }

   public static boolean canAdd(Object rawData, Object rawType) {
      UpgradeData data = UpgradeData.wrap(rawData); UpgradeOrbType type = UpgradeOrbType.of(rawType);
      double maximum = maximumBonus(type);
      return maximum < 0.0D || usedBonus(data, type) + Math.abs(type.amount()) <= maximum + 1.0E-7D;
   }

   public static int count(Object rawData, Object rawType) {
      UpgradeData data = UpgradeData.wrap(rawData); UpgradeOrbType type = UpgradeOrbType.of(rawType);
      long count = 0L;

      for(Map.Entry<Holder<UpgradeOrbType>, Integer> entry : data.upgrades().entrySet()) {
         if (((UpgradeOrbType)((Holder)entry.getKey()).value()).attribute().value() == type.attribute().value()) {
            count += (long)Math.max(0, entry.getValue());
         }
      }

      return (int)Math.min(2147483647L, count);
   }

   /** Distinct school investment drives Master Class progression. Registered
    * addon orbs retain their native amount and can raise the strength profile
    * once one is actually incorporated into the item. */
   public static int convergenceSchools(Object rawData) {
      UpgradeData data = UpgradeData.wrap(rawData);
      Set<Attribute> schools = new HashSet<>();
      for (Map.Entry<Holder<UpgradeOrbType>, Integer> entry : data.upgrades().entrySet()) {
         UpgradeOrbType type = entry.getKey().value();
         ResourceLocation attributeId = id(type);
         if (entry.getValue() > 0 && attributeId != null
               && OrbLimits.rule(attributeId.toString()).category() == OrbLimits.Category.SCHOOL_POWER) {
            schools.add(type.attribute().value());
         }
      }
      return schools.size();
   }

   public static int convergenceRank(Object rawData) {
      UpgradeData data = UpgradeData.wrap(rawData);
      return Math.min(CONVERGENCE_MAX_RANK, convergenceSchools(data) / CONVERGENCE_SCHOOLS_PER_RANK);
   }

   /** Iron's native school orbs establish the 5% baseline. Stronger addon
    * orbs raise Convergence proportionally, bounded at 2x so an accidentally
    * overtuned registry entry cannot make every equipped piece absurd. */
   public static double convergenceScale(Object rawData) {
      UpgradeData data = UpgradeData.wrap(rawData);
      return AdaptiveBalanceProfile.orbResonance(data);
   }

   public static double convergencePower(Object rawData) {
      UpgradeData data = UpgradeData.wrap(rawData);
      return convergenceRank(data) * CONVERGENCE_POWER_PER_RANK * convergenceScale(data);
   }

   public static double convergenceMana(Object rawData) {
      UpgradeData data = UpgradeData.wrap(rawData);
      return convergenceRank(data) * CONVERGENCE_MANA_PER_RANK * convergenceScale(data);
   }

   /**
    * Resolves both normal Iron's orbs and addon orbs. A few addons craft a
    * dedicated item but omit Iron's orb-type component, even though they
    * register a valid upgrade_orb_type JSON. The base anvil consequently
    * rejects those items. Container-item equality is authoritative; the
    * namespace/name fallback is deliberately restricted to orb-named items
    * and requires one unambiguous best registered type.
    */
   public static Optional<Holder<UpgradeOrbType>> resolveOrb(ItemStack stack) {
      return resolveOrb(stack, null);
   }

   /** A disposable native reagent example, not a grant or ownership claim.
    * Iron 3.15 registers orb items with native default-NBT setup but leaves
    * containerItem empty. Never invent a component or guess a reagent ID. */
   public static ItemStack reagentExample(Holder<?> input, RegistryAccess access) {
      if(input==null||!input.isBound())return ItemStack.EMPTY;
      UpgradeOrbType type=UpgradeOrbType.of(input);
      var id=type.id().orElse(null);
      var live=UpgradeOrbTypeRegistry.registry(access).orElse(null);
      if(id==null||live==null)return ItemStack.EMPTY;
      var current=live.getOptional(id).orElse(null);
      if(current==null||current.nativeValue()!=type.nativeValue())return ItemStack.EMPTY;
      ItemStack preferred=type.containerItem().orElse(ItemStack.EMPTY);
      if(matchesExample(preferred,id,access)){preferred.setCount(1);return preferred;}
      for(var item:ForgeRegistries.ITEMS.getValues()){
         if(!(item instanceof io.redspace.ironsspellbooks.item.UpgradeOrbItem))continue;
         try{
            var candidate=item.getDefaultInstance().copy();
            if(com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog.usesDatapackRegistry()&&!identity(candidate).explicit()){
               try{item.getClass().getMethod("setupItem",ItemStack.class).invoke(item,candidate);}
               catch(NoSuchMethodException unavailable){continue;}
            }
            if(matchesExample(candidate,id,access)){candidate.setCount(1);return candidate;}
         }catch(ReflectiveOperationException|RuntimeException|LinkageError unsafeItem){}
      }
      return ItemStack.EMPTY;
   }
   private static boolean matchesExample(ItemStack stack, ResourceLocation id, RegistryAccess access){
      return !stack.isEmpty()&&resolveOrb(stack.copy(),access).flatMap(Holder::unwrapKey).map(k->k.location().equals(id)).orElse(false);
   }
   public record OrbIdentity(boolean explicit,Optional<ResourceLocation> id){}
   public static OrbIdentity identity(ItemStack stack){
      try{
         if(com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog.usesDatapackRegistry()){
            var api=Class.forName("io.redspace.ironsspellbooks.item.UpgradeOrbTypeData");
            if(!Boolean.TRUE.equals(api.getMethod("has",ItemStack.class).invoke(null,stack)))return new OrbIdentity(false,Optional.empty());
            var data=api.getMethod("get",ItemStack.class).invoke(null,stack);
            var key=(ResourceKey<?>)api.getMethod("type").invoke(data);
            return new OrbIdentity(true,Optional.of(key.location()));
         }
         if(stack.getItem() instanceof io.redspace.ironsspellbooks.item.UpgradeOrbItem){
            var type=stack.getItem().getClass().getMethod("getUpgradeType").invoke(stack.getItem());
            return new OrbIdentity(true,UpgradeOrbType.of(type).id());
         }
         return new OrbIdentity(false,Optional.empty());
      }catch(ReflectiveOperationException|RuntimeException|LinkageError invalid){return new OrbIdentity(true,Optional.empty());}
   }

   /** Iron's only recognizes its own spellbooks, casting items, vanilla-style
    * armor, and explicitly tagged items. Addon magic equipment is often a
    * Curio instead, so it needs to be admitted before its first upgrade writes
    * UpgradeData. The upstream blacklist remains authoritative. */
   public static boolean canApplyTo(ItemStack stack) {
      if (stack == null || stack.isEmpty() || ServerConfigs.UPGRADE_BLACKLIST_ITEMS.contains(stack.getItem())) return false;
      return Utils.canBeUpgraded(stack)
         || stack.getItem() instanceof ICurioItem
         || UpgradeData.hasUpgradeData(stack);
   }

   /** Server-side commission helper. Applies only registered, valid orb types and
    * records the same provenance as an anvil operation. Returns the applied count. */
   public static int applyRandom(ItemStack stack, RegistryAccess access, RandomSource random, int requested) {
      if (stack == null || stack.isEmpty() || access == null || random == null || requested <= 0 || requested > 64) return 0;
      var before = stack.save(new net.minecraft.nbt.CompoundTag());
      ItemStack staged = stack.copy();
      if (!canApplyTo(staged)) return 0;
      // Validate existing investment before a native decoder can discard unknown data.
      com.blueeyespark.schoolequipment.grimoire.EquipmentPlanning.upgradesForPlanning(staged, access);
      Registry<UpgradeOrbType> registry = UpgradeOrbTypeRegistry.registry(access).orElse(null);
      if (registry == null) return 0;
      List<Holder<UpgradeOrbType>> candidates = new ArrayList<>();
      registry.holders().forEach(candidates::add);
      int applied = 0, attempts = 0;
      while (applied < requested && !candidates.isEmpty() && attempts++ < requested * 12) {
         Holder<UpgradeOrbType> type = candidates.get(random.nextInt(candidates.size()));
         UpgradeData current = UpgradeData.hasUpgradeData(staged) ? read(staged, access) : UpgradeData.NONE;
         if (!Double.isFinite(type.value().amount()) || !canAdd(current, type.value())
               || cap(type.value()) < 0 && current.getTotalUpgrades() >= ServerConfigs.MAX_UPGRADES.get()) {
            candidates.remove(type); continue;
         }
         String slot = UpgradeUtils.getRelevantEquipmentSlot(staged);
         current.addUpgrade(staged, type, slot);
         ItemStack reagent = reagentExample(type, access);
         if (!reagent.isEmpty()) RelicProvenance.record(staged, reagent, type, count(read(staged, access), type.value()));
         applied++;
      }
      if (applied > 0) {
         com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(read(staged, access), access);
         if (!before.equals(stack.save(new net.minecraft.nbt.CompoundTag())))
            throw new IllegalStateException("Upgrade target changed while staging native upgrades");
         stack.setTag(staged.getTag() == null ? null : staged.getTag().copy());
      }
      return applied;
   }

   /** Resolve against the live datapack registry first; the legacy cache is
    * incomplete for several addon-defined orb types in an integrated server. */
   public static Optional<Holder<UpgradeOrbType>> resolveOrb(ItemStack stack, RegistryAccess access) {
      if (stack == null || stack.isEmpty()) return Optional.empty();

      Registry<UpgradeOrbType> live = UpgradeOrbTypeRegistry.registry(access).orElse(null);
      if(live==null)return Optional.empty();
      var explicit=identity(stack);
      if(explicit.explicit())return explicit.id().flatMap(id->live.getHolder(ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,id))).map(h->(Holder<UpgradeOrbType>)h);
      List<Holder<UpgradeOrbType>> holders = new ArrayList<>();
      live.holders().forEach(holders::add);
      List<Holder<UpgradeOrbType>> containers = new ArrayList<>();
      for (Holder<UpgradeOrbType> holder : holders) {
         if (holder.value().containerItem().map(item -> item.is(stack.getItem())).orElse(false)) containers.add(holder);
      }
      if (containers.size() == 1) return Optional.of(containers.get(0));

      ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
      if (itemId == null || !itemId.getPath().contains("orb")) return Optional.empty();
      List<Holder<UpgradeOrbType>> sameNamespace = holders.stream()
            .filter(h -> h.unwrapKey().map(k -> k.location().getNamespace().equals(itemId.getNamespace())).orElse(false))
            .toList();
      if (sameNamespace.size() == 1) return Optional.of(sameNamespace.get(0));

      Set<String> itemWords = words(itemId.getPath());
      Holder<UpgradeOrbType> best = null;
      int bestScore = 0;
      boolean tied = false;
      for (Holder<UpgradeOrbType> holder : sameNamespace) {
         Set<String> typeWords = new HashSet<>();
         holder.unwrapKey().ifPresent(k -> typeWords.addAll(words(k.location().getPath())));
         ResourceLocation attributeId = id(holder.value());
         if (attributeId != null) typeWords.addAll(words(attributeId.getPath()));
         int score = 0;
         for (String word : itemWords) if (typeWords.contains(word)) score++;
         if (score > bestScore) { best = holder; bestScore = score; tied = false; }
         else if (score == bestScore && score > 0) tied = true;
      }
      return best != null && bestScore > 0 && !tied ? Optional.of(best) : Optional.empty();
   }

   private static Set<String> words(String path) {
      Set<String> words = new HashSet<>(Arrays.asList(path.toLowerCase().split("[^a-z0-9]+")));
      words.removeAll(Set.of("orb", "upgrade", "spell", "magic", "power", "item"));
      return words;
   }

   public static UpgradeData effective(Object rawData) {
      UpgradeData original = UpgradeData.wrap(rawData);
      Map<Holder<UpgradeOrbType>, Integer> effective = new LinkedHashMap();
      Map<Attribute, Double> used = new LinkedHashMap();

      for(Map.Entry<Holder<UpgradeOrbType>, Integer> entry : original.upgrades().entrySet()) {
         UpgradeOrbType type = (UpgradeOrbType)((Holder)entry.getKey()).value();
         int cap = cap(type);
         if (cap < 0) {
            effective.put((Holder)entry.getKey(), (Integer)entry.getValue());
         } else {
            Attribute attribute = (Attribute)type.attribute().value();
            double current = used.getOrDefault(attribute, 0.0D);
            double amount = Math.abs(type.amount());
            int count = Math.max(0, Math.min(entry.getValue(),
               (int)Math.floor((maximumBonus(type) - current) / amount + 1.0E-7D)));
            if (count > 0) effective.put(entry.getKey(), count);
            used.put(attribute, current + count * amount);
         }
      }

      return new UpgradeData(effective, original.getUpgradedSlot());
   }

   /** Applies bonuses that deliberately sit above the ordinary orb caps.
    * These cannot be represented as synthetic UpgradeData entries: Iron groups
    * entries by registered orb type and silently loses unregistered holders.
    * Adding distinct modifiers after Iron finishes makes the tooltip and the
    * player's live attributes use the exact same values. */
   public static void applyAboveCapBonuses(Object rawData,
         BiConsumer<Attribute, AttributeModifier> add, Optional<UUID> suppliedUuid) {
      if (rawData == null || add == null) return;
      UpgradeData data = UpgradeData.wrap(rawData);
      UUID base = suppliedUuid.orElseGet(() -> UUID.nameUUIDFromBytes(
         ("arcane-horizons:" + data.getUpgradedSlot()).getBytes(StandardCharsets.UTF_8)));

      int rank = convergenceRank(data);
      if (rank > 0) {
         add.accept(AttributeRegistry.SPELL_POWER.get(), new AttributeModifier(
            derivedUuid(base, "convergence-power"), "Master Class Convergence",
            convergencePower(data), Operation.MULTIPLY_BASE));
         add.accept(AttributeRegistry.MAX_MANA.get(), new AttributeModifier(
            derivedUuid(base, "convergence-mana"), "Master Class Convergence",
            convergenceMana(data), Operation.ADDITION));
      }

      Map<Attribute, Double> schoolPower = new LinkedHashMap<>();
      for (Map.Entry<Holder<UpgradeOrbType>, Integer> entry : data.upgrades().entrySet()) {
         UpgradeOrbType type = entry.getKey().value();
         ResourceLocation id = id(type);
         if (id != null && OrbLimits.rule(id.toString()).category() == OrbLimits.Category.SCHOOL_POWER) {
            schoolPower.merge(type.attribute().value(), Math.max(0, entry.getValue()) * Math.abs(type.amount()), Double::sum);
         }
      }
      double cap = AdaptiveBalanceProfile.orbMaximum(OrbLimits.Category.SCHOOL_POWER);
      for (Map.Entry<Attribute, Double> entry : schoolPower.entrySet()) {
         if (entry.getValue() + 1.0E-7D < cap) continue;
         ResourceLocation powerId = ForgeRegistries.ATTRIBUTES.getKey(entry.getKey());
         if (powerId == null || !powerId.getPath().endsWith("_spell_power")) continue;
         ResourceLocation resistId = new ResourceLocation(powerId.getNamespace(),
            powerId.getPath().replace("_spell_power", "_magic_resist"));
         Attribute resistance = ForgeRegistries.ATTRIBUTES.getValue(resistId);
         if (resistance != null) add.accept(resistance, new AttributeModifier(
            derivedUuid(base, "cap-resistance:" + resistId), "School cap resistance",
            AdaptiveBalanceProfile.orbTier().schoolResistance, Operation.MULTIPLY_BASE));
      }
   }

   private static UUID derivedUuid(UUID base, String feature) {
      return UUID.nameUUIDFromBytes((base + ":" + feature).getBytes(StandardCharsets.UTF_8));
   }
}
