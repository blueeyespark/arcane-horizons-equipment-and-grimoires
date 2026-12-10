package com.blueeyespark.schoolequipment.upgrade;

public final class OrbLimits {
   public static final double STEP = 0.05D;
   public static final int SCHOOL_POWER_CAP = 20;
   public static final int UTILITY_CAP = 70;
   public static final int MANA_CAP = 7;
   public static final double MANA_STEP = 50.0D;

   private OrbLimits() {
   }

   public enum Category {
      SCHOOL_POWER,
      GENERAL_POWER,
      UTILITY,
      MANA,
      UNSUPPORTED
   }

   public record Rule(Category category, int cap, double step) {
      public double maximumBonus() {
         return cap < 0 ? 0.0D : cap * step;
      }
   }

   public static double maximumBonus(Category category) {
      return switch (category) {
         case SCHOOL_POWER, GENERAL_POWER -> 1.0D;
         case UTILITY -> 3.5D;
         case MANA -> 350.0D;
         case UNSUPPORTED -> -1.0D;
      };
   }

   public static Rule rule(String attribute) {
      String path = path(attribute);
      if (path.equals("max_mana") || path.endsWith("_max_mana")) {
         return new Rule(Category.MANA, MANA_CAP, MANA_STEP);
      }
      if (path.contains("cooldown") || path.contains("spell_resist")
            || path.contains("magic_resist") || path.contains("protection")) {
         return new Rule(Category.UTILITY, UTILITY_CAP, STEP);
      }
      if (path.equals("spell_power")) {
         return new Rule(Category.GENERAL_POWER, SCHOOL_POWER_CAP, STEP);
      }
      if (path.endsWith("_spell_power")
            || path.endsWith("_magic_power") || path.endsWith("_power")) {
         return new Rule(Category.SCHOOL_POWER, SCHOOL_POWER_CAP, STEP);
      }
      return new Rule(Category.UNSUPPORTED, -1, 0.0D);
   }

   public static int cap(String attribute) {
      return rule(attribute).cap();
   }

   public static double step(String attribute) {
      return rule(attribute).step();
   }

   public static int clamp(int count, int cap) {
      return Math.max(0, Math.min(count, cap));
   }

   public static boolean mastered(int count, int cap) {
      return cap == SCHOOL_POWER_CAP && count >= SCHOOL_POWER_CAP;
   }

   private static String path(String attribute) {
      int separator = attribute.indexOf(':');
      return (separator >= 0 ? attribute.substring(separator + 1) : attribute).toLowerCase();
   }
}
