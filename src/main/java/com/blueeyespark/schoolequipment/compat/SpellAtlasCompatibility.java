package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraftforge.fml.ModList;

/** Read-only, reflection-gated access to Spell's Atlas client research data. */
public final class SpellAtlasCompatibility {
   public static final String MOD_ID = "spell_atlas";
   private static final String API = "dev.kubas.spellatlas.api.SpellAtlasClientApi";
   private static volatile Bindings bindings;
   private static volatile long refreshAfter;
   private static volatile Snapshot cached = Snapshot.absent();

   private SpellAtlasCompatibility() {}

   public enum ApiHealth { NOT_INSTALLED, READY, PARTIAL, ERROR }

   public record Snapshot(ApiHealth health, String detail, int discoveredCount, int points,
                          String spellOfTheDay, int spellOfTheDayMultiplier,
                          List<Integer> masteryThresholds, List<String> chosenSchools,
                          String shownTitle) {
      public Snapshot {
         detail = text(detail);
         spellOfTheDay = text(spellOfTheDay);
         masteryThresholds = masteryThresholds == null ? List.of() : List.copyOf(masteryThresholds);
         chosenSchools = chosenSchools == null ? List.of() : List.copyOf(chosenSchools);
         shownTitle = text(shownTitle);
      }
      public boolean installed() { return health != ApiHealth.NOT_INSTALLED; }
      public boolean available() { return health == ApiHealth.READY || health == ApiHealth.PARTIAL; }
      private static Snapshot absent() {
         return new Snapshot(ApiHealth.NOT_INSTALLED, "Atlas is not installed", 0, 0, "", 0,
            List.of(), List.of(), "");
      }
   }

   public record SpellResearch(boolean available, boolean discovered, int masteryCasts, int masteryRank) {}
   public record SchoolResearch(boolean available, double affinity, boolean chosen) {}
   public record PerkResearch(boolean available, boolean owned, boolean worn) {}

   public static Snapshot snapshot() {
      long now = System.currentTimeMillis();
      if (now >= refreshAfter) refresh(now);
      return cached;
   }

   public static SpellResearch spell(String spellId) {
      Bindings api = getBindings();
      if (!api.usable() || blank(spellId)) return new SpellResearch(false, false, 0, 0);
      Result<Boolean> discovered = api.call("isDiscovered", Boolean.class, spellId);
      Result<Number> casts = api.call("masteryCasts", Number.class, spellId);
      Result<Number> rank = api.call("masteryRank", Number.class, spellId);
      return new SpellResearch(discovered.present || casts.present || rank.present,
         discovered.fallback(false), number(casts), number(rank));
   }

   public static SchoolResearch school(String schoolId) {
      Bindings api = getBindings();
      if (!api.usable() || blank(schoolId)) return new SchoolResearch(false, 0.0D, false);
      Result<Number> affinity = api.call("affinity", Number.class, schoolId);
      Result<List> schools = api.call("chosenSchools", List.class);
      boolean chosen = strings(schools.value).stream().anyMatch(schoolId::equals);
      return new SchoolResearch(affinity.present || schools.present,
         affinity.present ? affinity.value.doubleValue() : 0.0D, chosen);
   }

   public static boolean knowsReaction(String reactionId) {
      return !blank(reactionId) && getBindings().call("knowsReaction", Boolean.class, reactionId).fallback(false);
   }

   public static PerkResearch perk(String perkId) {
      if (blank(perkId)) return new PerkResearch(false, false, false);
      Bindings api = getBindings();
      Result<Boolean> owned = api.call("ownsPerk", Boolean.class, perkId);
      Result<Boolean> worn = api.call("wearsPerk", Boolean.class, perkId);
      return new PerkResearch(owned.present || worn.present, owned.fallback(false), worn.fallback(false));
   }

   public static int manaOrbsY(int fallbackY) {
      Result<Number> result = getBindings().call("manaOrbsY", Number.class, fallbackY);
      return result.present ? result.value.intValue() : fallbackY;
   }

   /** Optional navigation; the Arcane Horizons atlas remains the primary UI. */
   public static boolean openAtlas() { return getBindings().run("openAtlas"); }
   public static boolean openGuide(String guideId) {
      return !blank(guideId) && getBindings().run("openGuide", guideId);
   }

   private static synchronized void refresh(long now) {
      if (now < refreshAfter) return;
      refreshAfter = now + 500L;
      if (!ModList.get().isLoaded(MOD_ID)) {
         cached = Snapshot.absent();
         return;
      }
      Bindings api = getBindings();
      if (!api.usable()) {
         cached = new Snapshot(ApiHealth.ERROR, api.problem, 0, 0, "", 0, List.of(), List.of(), "");
         return;
      }
      Result<Number> discovered = api.call("discoveredCount", Number.class);
      Result<Number> points = api.call("points", Number.class);
      Result<String> daily = api.call("spellOfTheDay", String.class);
      Result<Number> multiplier = api.call("spellOfTheDayMultiplier", Number.class);
      Result<List> thresholds = api.call("masteryThresholds", List.class);
      Result<List> schools = api.call("chosenSchools", List.class);
      Result<String> title = api.call("shownTitle", String.class);
      int count = present(discovered, points, daily, multiplier, thresholds, schools, title);
      ApiHealth health = count == 7 ? ApiHealth.READY : count > 0 ? ApiHealth.PARTIAL : ApiHealth.ERROR;
      String detail = health == ApiHealth.READY ? "Atlas client API ready"
         : health == ApiHealth.PARTIAL ? "Atlas client API partially available"
         : "Atlas client API returned no readable values";
      cached = new Snapshot(health, detail, number(discovered), number(points), daily.fallback(""),
         number(multiplier), integers(thresholds.value), strings(schools.value), title.fallback(""));
   }

   private static Bindings getBindings() {
      Bindings result = bindings;
      if (result != null) return result;
      synchronized (SpellAtlasCompatibility.class) {
         if (bindings == null) bindings = Bindings.load();
         return bindings;
      }
   }

   private static int present(Result<?>... results) {
      int count = 0;
      for (Result<?> result : results) if (result.present) count++;
      return count;
   }
   private static int number(Result<Number> result) { return result.present ? result.value.intValue() : 0; }
   private static boolean blank(String value) { return value == null || value.isBlank(); }
   private static String text(String value) { return value == null ? "" : value; }

   private static List<Integer> integers(Object source) {
      if (!(source instanceof Iterable<?> values)) return List.of();
      List<Integer> result = new ArrayList<>();
      for (Object value : values) if (value instanceof Number number) result.add(number.intValue());
      return List.copyOf(result);
   }
   private static List<String> strings(Object source) {
      if (!(source instanceof Iterable<?> values)) return List.of();
      List<String> result = new ArrayList<>();
      for (Object value : values) if (value != null && !value.toString().isBlank()) result.add(value.toString());
      return List.copyOf(result);
   }

   private record Result<T>(boolean present, T value) {
      private T fallback(T other) { return present && value != null ? value : other; }
      private static <T> Result<T> missing() { return new Result<>(false, null); }
   }

   private static final class Bindings {
      private final Map<String, Method> methods;
      private final String problem;
      private Bindings(Map<String, Method> methods, String problem) {
         this.methods = methods;
         this.problem = problem;
      }
      private static Bindings load() {
         if (!ModList.get().isLoaded(MOD_ID)) return new Bindings(Map.of(), "Atlas is not installed");
         try {
            Class<?> type = Class.forName(API, false, SpellAtlasCompatibility.class.getClassLoader());
            Map<String, Method> methods = new HashMap<>();
            for (Method method : type.getMethods()) methods.put(key(method.getName(), method.getParameterTypes()), method);
            return new Bindings(Map.copyOf(methods), "");
         } catch (Throwable error) {
            return new Bindings(Map.of(), error.getClass().getSimpleName() + ": " + text(error.getMessage()));
         }
      }
      private boolean usable() { return !methods.isEmpty(); }
      private <T> Result<T> call(String name, Class<T> expected, Object... arguments) {
         Method method = methods.get(argumentKey(name, arguments));
         if (method == null) return Result.missing();
         try {
            Object value = method.invoke(null, arguments);
            return expected.isInstance(value) ? new Result<>(true, expected.cast(value)) : Result.missing();
         } catch (Throwable ignored) { return Result.missing(); }
      }
      private boolean run(String name, Object... arguments) {
         Method method = methods.get(argumentKey(name, arguments));
         if (method == null) return false;
         try { method.invoke(null, arguments); return true; }
         catch (Throwable ignored) { return false; }
      }
      private static String argumentKey(String name, Object[] arguments) {
         Class<?>[] types = new Class<?>[arguments.length];
         for (int i = 0; i < arguments.length; i++)
            types[i] = arguments[i] instanceof Integer ? int.class : arguments[i].getClass();
         return key(name, types);
      }
      private static String key(String name, Class<?>[] types) {
         StringBuilder result = new StringBuilder(name).append('(');
         for (Class<?> type : types) result.append(type.getName()).append(';');
         return result.append(')').toString();
      }
   }
}
