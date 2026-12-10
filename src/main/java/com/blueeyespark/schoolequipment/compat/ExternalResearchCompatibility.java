package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.util.List;
import net.minecraftforge.fml.ModList;

/** Read-only, reflection-gated views of optional research mods. Arcane Horizons
 * owns none of their currencies or rewards; it only reports and routes. */
public final class ExternalResearchCompatibility {
   private static final String ATLAS = "dev.kubas.spellatlas.api.SpellAtlasClientApi";
   private static final String ALMANAC = "dev.kubas.artificersalmanac.api.ArtificersAlmanacClientApi";
   private static long refreshAfter;
   private static AtlasSnapshot atlas = AtlasSnapshot.EMPTY;
   private static AlmanacSnapshot almanac = AlmanacSnapshot.EMPTY;

   private ExternalResearchCompatibility() {}

   public record AtlasSnapshot(boolean available, int discovered, int points, String dailySpell,
                               int dailyMultiplier, List<String> chosenSchools) {
      private static final AtlasSnapshot EMPTY = new AtlasSnapshot(false, 0, 0, "", 0, List.of());
   }

   public record AlmanacSnapshot(boolean available, int collected, int collectionSize,
                                 int materials, int legendaries) {
      private static final AlmanacSnapshot EMPTY = new AlmanacSnapshot(false, 0, 0, 0, 0);
   }

   public static AtlasSnapshot atlas() { refresh(); return atlas; }
   public static AlmanacSnapshot almanac() { refresh(); return almanac; }

   private static synchronized void refresh() {
      long now = System.currentTimeMillis();
      if (now < refreshAfter) return;
      refreshAfter = now + 500L;
      atlas = readAtlas();
      almanac = readAlmanac();
   }

   private static AtlasSnapshot readAtlas() {
      if (!ModList.get().isLoaded("spell_atlas")) return AtlasSnapshot.EMPTY;
      try {
         Class<?> api = Class.forName(ATLAS, false, ExternalResearchCompatibility.class.getClassLoader());
         @SuppressWarnings("unchecked") List<String> schools = (List<String>)invoke(api, "chosenSchools");
         return new AtlasSnapshot(true, integer(api, "discoveredCount"), integer(api, "points"),
            string(api, "spellOfTheDay"), integer(api, "spellOfTheDayMultiplier"), List.copyOf(schools));
      } catch (Throwable ignored) { return AtlasSnapshot.EMPTY; }
   }

   private static AlmanacSnapshot readAlmanac() {
      if (!ModList.get().isLoaded("artificers_almanac")) return AlmanacSnapshot.EMPTY;
      try {
         Class<?> api = Class.forName(ALMANAC, false, ExternalResearchCompatibility.class.getClassLoader());
         return new AlmanacSnapshot(true, integer(api, "collected"), integer(api, "collectionSize"),
            integer(api, "materials"), integer(api, "legendaries"));
      } catch (Throwable ignored) { return AlmanacSnapshot.EMPTY; }
   }

   public static boolean open(String modId) {
      String api = switch (modId) {
         case "spell_atlas" -> ATLAS;
         case "artificers_almanac" -> ALMANAC;
         default -> null;
      };
      if (api == null || !ModList.get().isLoaded(modId)) return false;
      try {
         Class<?> type = Class.forName(api, false, ExternalResearchCompatibility.class.getClassLoader());
         type.getMethod(modId.equals("spell_atlas") ? "openAtlas" : "openAlmanac").invoke(null);
         return true;
      } catch (Throwable ignored) { return false; }
   }

   private static Object invoke(Class<?> type, String method) throws ReflectiveOperationException {
      Method found = type.getMethod(method);
      return found.invoke(null);
   }
   private static int integer(Class<?> type, String method) throws ReflectiveOperationException {
      return ((Number)invoke(type, method)).intValue();
   }
   private static String string(Class<?> type, String method) throws ReflectiveOperationException {
      Object value = invoke(type, method); return value == null ? "" : value.toString();
   }
}
