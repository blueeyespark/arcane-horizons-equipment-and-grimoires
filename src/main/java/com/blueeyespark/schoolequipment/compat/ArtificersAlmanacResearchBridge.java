package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraftforge.fml.ModList;

/**
 * Read-only client research bridge for Artificer's Almanac.
 *
 * <p>The addon is deliberately accessed only by reflection. This keeps it an
 * optional dependency and lets the grimoire describe Almanac progress without
 * taking ownership of its collection, rewards, or screen.</p>
 */
public final class ArtificersAlmanacResearchBridge {
   public static final String MOD_ID = "artificers_almanac";
   private static final String CLIENT_API =
      "dev.kubas.artificersalmanac.api.ArtificersAlmanacClientApi";
   private static final String COMMON_API =
      "dev.kubas.artificersalmanac.api.ArtificersAlmanacApi";
   private static final long CACHE_MILLIS = 500L;

   /** Public progress counter names declared by Almanac API v2. */
   public static final List<String> COUNTER_KEYS = List.of(
      "forged", "assembled", "salvaged", "seals", "vaults", "identified",
      "siphoned", "table_tier", "rerolled", "upgraded", "overcast",
      "contingency", "blind_read", "imbued", "quests", "material",
      "legendary", "affix"
   );

   private static volatile long refreshAfter;
   private static volatile Snapshot cached = Snapshot.ABSENT;

   private ArtificersAlmanacResearchBridge() {
   }

   public enum ApiHealth {
      ABSENT,
      READY,
      INCOMPATIBLE
   }

   public record Snapshot(boolean installed, ApiHealth health, int apiVersion,
                          int collected, int collectionSize, int materials,
                          int legendaries, Map<String, Integer> counters,
                          boolean navigationAvailable, String diagnostic) {
      public static final Snapshot ABSENT = new Snapshot(false, ApiHealth.ABSENT, 0,
         0, 0, 0, 0, Map.of(), false, "");

      public boolean available() {
         return installed && health == ApiHealth.READY;
      }

      public int count(String key) {
         return counters.getOrDefault(key, 0);
      }

      public int missing() {
         return Math.max(0, collectionSize - collected);
      }

      public int completionPercent() {
         return collectionSize <= 0 ? 0
            : Math.min(100, Math.max(0, collected * 100 / collectionSize));
      }

      /** A compact staff-crafting activity total derived from public counters. */
      public int staffWork() {
         return count("forged") + count("assembled") + count("salvaged")
            + count("rerolled") + count("upgraded");
      }

      /** Counters useful for describing discovered sources and identification. */
      public int sourceResearch() {
         return count("seals") + count("vaults") + count("identified")
            + count("siphoned") + count("imbued");
      }
   }

   public static Snapshot snapshot() {
      long now = System.currentTimeMillis();
      if (now >= refreshAfter) refresh(now);
      return cached;
   }

   /** Forces the next read to query the optional addon again. */
   public static void invalidate() {
      refreshAfter = 0L;
   }

   private static synchronized void refresh(long now) {
      if (now < refreshAfter) return;
      refreshAfter = now + CACHE_MILLIS;
      cached = inspect();
   }

   private static Snapshot inspect() {
      if (!ModList.get().isLoaded(MOD_ID)) return Snapshot.ABSENT;

      try {
         ClassLoader loader = ArtificersAlmanacResearchBridge.class.getClassLoader();
         Class<?> client = Class.forName(CLIENT_API, false, loader);
         Class<?> common = Class.forName(COMMON_API, false, loader);
         Method count = client.getMethod("count", String.class);
         Method materials = client.getMethod("materials");
         Method legendaries = client.getMethod("legendaries");
         Method collected = client.getMethod("collected");
         Method collectionSize = client.getMethod("collectionSize");

         Map<String, Integer> counters = new LinkedHashMap<>();
         for (String key : COUNTER_KEYS) {
            counters.put(key, invokeInt(count, key));
         }

         boolean canNavigate;
         try {
            client.getMethod("openAlmanac");
            canNavigate = true;
         } catch (NoSuchMethodException ignored) {
            canNavigate = false;
         }

         return new Snapshot(true, ApiHealth.READY, apiVersion(common),
            invokeInt(collected), invokeInt(collectionSize), invokeInt(materials),
            invokeInt(legendaries), Collections.unmodifiableMap(counters),
            canNavigate, "");
      } catch (Throwable problem) {
         return new Snapshot(true, ApiHealth.INCOMPATIBLE, 0, 0, 0, 0, 0,
            Map.of(), false, compactDiagnostic(problem));
      }
   }

   private static int apiVersion(Class<?> commonApi) {
      try {
         Field field = commonApi.getField("API_VERSION");
         return ((Number)field.get(null)).intValue();
      } catch (ReflectiveOperationException | ClassCastException ignored) {
         return 0;
      }
   }

   private static int invokeInt(Method method, Object... arguments)
      throws ReflectiveOperationException {
      return ((Number)method.invoke(null, arguments)).intValue();
   }

   private static String compactDiagnostic(Throwable problem) {
      Throwable cause = problem;
      while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
      String message = cause.getMessage();
      String name = cause.getClass().getSimpleName();
      return message == null || message.isBlank() ? name : name + ": " + message;
   }
}
