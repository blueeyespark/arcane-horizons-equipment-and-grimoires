package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;

/** One shared source of truth for Insight rewards and prices. */
public final class InsightEconomy {
   private InsightEconomy() {}

   public static int acquisitionMultiplier(AbstractSpell spell) {
      int multiplier = 1;
      if (!spell.allowCrafting()) multiplier = Math.max(multiplier, ArcaneHorizonsConfig.NON_CRAFTABLE_DIFFICULTY.get());
      if (NativeSpellLearning.requiresLearning(spell)) multiplier = Math.max(multiplier, ArcaneHorizonsConfig.NATIVE_RESEARCH_DIFFICULTY.get());
      if ("eldritch".equals(spell.getSchoolType().getId().getPath())) multiplier = Math.max(multiplier, ArcaneHorizonsConfig.ELDRITCH_DIFFICULTY.get());
      if ("irons_spellbooks:pocket_dimension".equals(spell.getSpellResource().toString())) multiplier = Math.max(multiplier, ArcaneHorizonsConfig.POCKET_DIMENSION_DIFFICULTY.get());
      return multiplier;
   }

   /** Price of advancing exactly one level. Uses the target level's rarity. */
   public static int upgradeCost(AbstractSpell spell, int currentLevel) {
      if (spell == null || currentLevel < 1 || currentLevel >= spell.getMaxLevel()) return 0;
      int targetLevel = currentLevel + 1;
      int base = ArcaneHorizonsConfig.UPGRADE_BASE_COST.get()
         + targetLevel * ArcaneHorizonsConfig.UPGRADE_COST_PER_LEVEL.get();
      long cost = (long)base * ArcaneHorizonsConfig.insightCostMultiplier(spell.getRarity(targetLevel)) * acquisitionMultiplier(spell);
      int computed = Math.max(1, (int)Math.min(Integer.MAX_VALUE, cost));
      return ArcaneHorizonsConfig.applyUpgradeOverrides(spell.getSpellResource(), spell.getSchoolType().getId(), targetLevel, computed);
   }

   /** Price of purchasing the first castable tier, whether its identity was revealed first or bought blind. */
   public static int unlockCost(AbstractSpell spell) {
      if (spell == null) return 0;
      int targetLevel = Math.max(1, spell.getMinLevel());
      int base = ArcaneHorizonsConfig.UPGRADE_BASE_COST.get()
         + targetLevel * ArcaneHorizonsConfig.UPGRADE_COST_PER_LEVEL.get();
      long cost = (long)base * ArcaneHorizonsConfig.insightCostMultiplier(spell.getRarity(targetLevel)) * acquisitionMultiplier(spell);
      int computed = Math.max(1, (int)Math.min(Integer.MAX_VALUE, cost));
      return ArcaneHorizonsConfig.applyUpgradeOverrides(spell.getSpellResource(), spell.getSchoolType().getId(), targetLevel, computed);
   }

   /** Value recovered from consuming a redundant physical scroll or spellbook inscription. */
   public static int repeatedInscriptionReward(AbstractSpell spell, int sourceLevel) {
      if (spell == null) return 0;
      int level = Math.max(spell.getMinLevel(), Math.min(spell.getMaxLevel(), sourceLevel));
      int base = ArcaneHorizonsConfig.UPGRADE_BASE_COST.get()
         + level * ArcaneHorizonsConfig.UPGRADE_COST_PER_LEVEL.get();
      long value = (long)base * ArcaneHorizonsConfig.insightCostMultiplier(spell.getRarity(level)) * acquisitionMultiplier(spell);
      int divisor = Math.max(1, ArcaneHorizonsConfig.REPEAT_INSCRIPTION_DIVISOR.get());
      return Math.max(1, (int)Math.min(Integer.MAX_VALUE, (value + divisor - 1L) / divisor));
   }

   /** Study progress from one legitimate cast; high-rarity magic teaches more. */
   public static int castStudyValue(AbstractSpell spell, int castLevel) {
      if (spell == null) return 0;
      int level = Math.max(spell.getMinLevel(), Math.min(spell.getMaxLevel(), castLevel));
      return ArcaneHorizonsConfig.castStudyWeight(spell.getRarity(level));
   }

   /** Exact-spell practice reduces only the Insight portion; required materials are unchanged. */
   public static int masteryUpgradeCost(AbstractSpell spell, int currentLevel, int spellMasteryRank) {
      int normal = upgradeCost(spell, currentLevel);
      int discount = Math.min(ArcaneHorizonsConfig.SPELL_MASTERY_DISCOUNT_CAP.get(),
         Math.max(0, spellMasteryRank) * ArcaneHorizonsConfig.SPELL_MASTERY_DISCOUNT.get());
      return Math.max(normal > 0 ? 1 : 0, (int)(((long)normal * (100 - discount) + 99) / 100));
   }

   public static int requiredUpgradeMastery(AbstractSpell spell, int currentLevel) {
      int targetLevel = Math.min(spell.getMaxLevel(), Math.max(1, currentLevel + 1));
      return ArcaneHorizonsConfig.requiredMastery(spell.getRarity(targetLevel));
   }

   public static String difficultyLabel(AbstractSpell spell) {
      if ("irons_spellbooks:pocket_dimension".equals(spell.getSpellResource().toString())) return "Ancient Knowledge manuscript path";
      if (NativeSpellLearning.requiresLearning(spell)) return "Native magical research required";
      if ("eldritch".equals(spell.getSchoolType().getId().getPath())) return "Eldritch exploration materials";
      if (!spell.allowCrafting()) return "Rare non-craftable acquisition";
      return "Ordinary acquisition";
   }

}
