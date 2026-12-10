package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.Multimap;
import com.blueeyespark.schoolequipment.upgrade.OrbLimits;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.SpellBook;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;

/**
 * The shared compatibility balancer. It benchmarks live registered content,
 * keeping Iron's-only values useful while allowing stronger optional addons
 * to raise Arcane Horizons' ceiling without becoming hard dependencies.
 */
public final class AdaptiveBalanceProfile {
   private static volatile double cachedMasterBookMana = Double.NaN;
   private static volatile double cachedOrbRatio = Double.NaN;

   private AdaptiveBalanceProfile() {}

   public record MasterStats(double spellPower, double mana, double cooldown,
                             double manaRegen, double castTime, double spellResist) {}

   public enum OrbTier {
      BASE(1.0D, 3.5D, 350.0D, 0.50D),
      ENHANCED(1.5D, 4.5D, 450.0D, 0.75D),
      APEX(2.0D, 5.5D, 550.0D, 1.00D);

      public final double schoolPower;
      public final double utility;
      public final double mana;
      public final double schoolResistance;

      OrbTier(double schoolPower, double utility, double mana, double schoolResistance) {
         this.schoolPower = schoolPower;
         this.utility = utility;
         this.mana = mana;
         this.schoolResistance = schoolResistance;
      }
   }

   public static MasterStats masterStats(SlotContext context, UUID uuid, Item excluded) {
      double mana = masterBookMana(context, uuid, excluded);
      if (mana >= 850.0D) return new MasterStats(1.00D, 850.0D, 0.40D, 0.40D, 0.30D, 0.30D);
      if (mana >= 700.0D) return new MasterStats(0.75D, 700.0D, 0.30D, 0.30D, 0.25D, 0.25D);
      return new MasterStats(0.50D, 450.0D, 0.20D, 0.20D, 0.15D, 0.15D);
   }

   public static double masterBookMana(SlotContext context, UUID uuid, Item excluded) {
      double cached = cachedMasterBookMana;
      if (!Double.isNaN(cached)) return cached;
      double strongestBookMana = 300.0D;
      for (Item item : ForgeRegistries.ITEMS.getValues()) {
         if (!(item instanceof SpellBook) || item == excluded || !(item instanceof CurioBaseItem curio)) continue;
         try {
            Multimap<Attribute, AttributeModifier> modifiers = curio.getAttributeModifiers(context, uuid, new ItemStack(item));
            double mana = modifiers.get(AttributeRegistry.MAX_MANA.get()).stream()
               .filter(modifier -> modifier.getOperation() == AttributeModifier.Operation.ADDITION)
               .mapToDouble(AttributeModifier::getAmount).sum();
            strongestBookMana = Math.max(strongestBookMana, mana);
         } catch (RuntimeException ignored) {
            // One malformed optional addon item must not disable the profile.
         }
      }
      // Iron's +300 top end establishes +450. Once an addon exceeds that
      // baseline, the Master Grimoire keeps a +200 lead, capped at +850.
      double target = strongestBookMana <= 300.0D
         ? 450.0D
         : Math.min(850.0D, Math.max(450.0D, strongestBookMana + 200.0D));
      cachedMasterBookMana = target;
      return target;
   }

   public static double orbResonance(Object rawData) {
      UpgradeData data=UpgradeData.wrap(rawData);
      double strongestSchoolOrb = 0.05D;
      for (Map.Entry<Holder<UpgradeOrbType>, Integer> entry : data.upgrades().entrySet()) {
         UpgradeOrbType type = entry.getKey().value();
         ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(type.attribute().value());
         if (entry.getValue() > 0 && id != null
               && OrbLimits.rule(id.toString()).category() == OrbLimits.Category.SCHOOL_POWER) {
            strongestSchoolOrb = Math.max(strongestSchoolOrb, Math.abs(type.amount()));
         }
      }
      return Math.min(2.0D, Math.max(1.0D, strongestSchoolOrb / 0.05D));
   }

   /** Select a pack-wide tier from native registered orb strength. A +5%
    * school/utility orb or +50% mana orb is the Iron's baseline; addons that
    * register stronger values advance the shared ceiling without being named
    * or required here. */
   public static OrbTier orbTier() {
      double observed = cachedOrbRatio;
      if (!Double.isNaN(observed)) return tierFor(observed);
      // Before a server registry refresh, use the baseline. A process-wide
      // backwards-compatibility cache can contain entries from another world.
      return OrbTier.BASE;
   }

   /** Rebuild the adaptive orb benchmark from the authoritative datapack
    * registry. Some addons never populate Iron's legacy UpgradeTypeCache, so
    * consulting only that cache made their otherwise valid orbs invisible to
    * the pack-wide balancer. */
   public static void refreshOrbProfile(Registry<?> registry) {
      double strongestRatio = 1.0D;
      if (registry != null) {
         for (var definition : com.blueeyespark.schoolequipment.bridge.iron.NativeOrbDefinitions.fromRegistry(registry).definitions()) {
            strongestRatio = Math.max(strongestRatio, strengthRatio(definition));
         }
      }
      cachedOrbRatio = strongestRatio;
   }

   public static void refreshHistoricalOrbProfile(net.minecraft.core.RegistryAccess access) {
      double strongestRatio=1D;
      for(var definition:com.blueeyespark.schoolequipment.bridge.iron.NativeOrbDefinitions.snapshot(access).definitions())
         strongestRatio=Math.max(strongestRatio,strengthRatio(definition));
      cachedOrbRatio=strongestRatio;
   }

   private static double strengthRatio(com.blueeyespark.schoolequipment.bridge.iron.NativeOrbDefinitions.Definition type) {
      ResourceLocation id = type.attribute();
      OrbLimits.Category category = OrbLimits.rule(id.toString()).category();
      double baseline = category == OrbLimits.Category.MANA ? 50.0D
         : category == OrbLimits.Category.UNSUPPORTED ? -1.0D : 0.05D;
      double amount = Math.abs(type.amount());
      return baseline > 0.0D && Double.isFinite(amount) ? Math.max(1.0D, amount / baseline) : 1.0D;
   }

   private static OrbTier tierFor(double strongestRatio) {
      if (strongestRatio > 2.0D + 1.0E-7D) return OrbTier.APEX;
      if (strongestRatio > 1.0D + 1.0E-7D) return OrbTier.ENHANCED;
      return OrbTier.BASE;
   }

   public static double orbMaximum(OrbLimits.Category category) {
      OrbTier tier = orbTier();
      return switch (category) {
         case SCHOOL_POWER, GENERAL_POWER -> tier.schoolPower;
         case UTILITY -> tier.utility;
         case MANA -> tier.mana;
         case UNSUPPORTED -> -1.0D;
      };
   }
}
