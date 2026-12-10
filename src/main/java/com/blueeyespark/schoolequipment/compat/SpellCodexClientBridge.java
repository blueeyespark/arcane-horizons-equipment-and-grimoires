package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * Read-only client view of Spell Codex state.
 *
 * <p>This bridge intentionally has no compile-time reference to Spell Codex.
 * It may therefore be loaded on a dedicated server, or in a client where the
 * addon is missing or has changed API, without making the addon mandatory.</p>
 */
public final class SpellCodexClientBridge {
   public static final String MOD_ID = "specs_irons_spellbooks";
   private static final String UNLOCKS = "com.specs.irons_spellbooks.unlock.ClientUnlockData";
   private static final String CONFIG = "com.specs.irons_spellbooks.config.ClientModConfigCache";
   private static final int MAX_CACHE_ENTRIES = 256;

   private static final Map<Key, CachedSnapshot> CACHE = new LinkedHashMap<>(32, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Map.Entry<Key, CachedSnapshot> eldest) {
         return size() > MAX_CACHE_ENTRIES;
      }
   };
   private static Bindings bindings;
   private static String bindingError = "";

   private SpellCodexClientBridge() {}

   /**
    * Immutable client snapshot. A missing configured cost is represented by an
    * empty {@link OptionalInt}; callers should then use their own/native price.
    */
   public record Snapshot(
      boolean installed,
      boolean apiHealthy,
      boolean discovered,
      int unlockedTier,
      boolean schoolLocked,
      boolean spellBlacklisted,
      boolean schoolBlacklisted,
      long investedXp,
      long projectedRefund,
      int refundPercent,
      OptionalInt configuredNextTierCost,
      int defaultActionbarSlots,
      int unlockRevision,
      int configRevision,
      String error
   ) {
      private static final Snapshot ABSENT = new Snapshot(false, true, false, 0, false,
         false, false, 0L, 0L, 0, OptionalInt.empty(), 0, 0, 0, "");

      public Snapshot {
         configuredNextTierCost = configuredNextTierCost == null ? OptionalInt.empty() : configuredNextTierCost;
         error = error == null ? "" : error;
      }

      public boolean accessible() {
         return apiHealthy && discovered && !schoolLocked && !spellBlacklisted && !schoolBlacklisted;
      }
   }

   /** Returns current Spell Codex client state for a spell and its school. */
   public static synchronized Snapshot snapshot(ResourceLocation schoolId, ResourceLocation spellId) {
      if (!ModList.get().isLoaded(MOD_ID)) return Snapshot.ABSENT;
      if (schoolId == null || spellId == null) {
         return failed("A school and spell id are required", 0, 0);
      }

      try {
         Bindings api = bindings();
         int unlockRevision = integer(api.unlockRevision());
         int configRevision = integer(api.configRevision());
         Key key = new Key(schoolId, spellId);
         CachedSnapshot cached = CACHE.get(key);
         if (cached != null && cached.unlockRevision() == unlockRevision
            && cached.configRevision() == configRevision) {
            return cached.snapshot();
         }

         int tier = Math.max(0, integer(api.unlockedTier(), spellId));
         Object configured = api.configuredCost().invoke(null, spellId, schoolId, tier + 1);
         OptionalInt nextCost = configured instanceof Number number
            ? OptionalInt.of(Math.max(0, number.intValue())) : OptionalInt.empty();
         Snapshot value = new Snapshot(true, true,
            bool(api.spellUnlocked(), spellId), tier,
            !bool(api.schoolUnlocked(), schoolId),
            bool(api.spellBlacklisted(), spellId),
            bool(api.schoolBlacklisted(), schoolId),
            nonnegativeLong(api.investedXp()), nonnegativeLong(api.projectedRefund()),
            clampedPercent(integer(api.refundPercent())), nextCost,
            Math.max(0, integer(api.defaultActionbarSlots())),
            unlockRevision, configRevision, "");
         CACHE.put(key, new CachedSnapshot(unlockRevision, configRevision, value));
         return value;
      } catch (Throwable problem) {
         Throwable cause = unwrap(problem);
         return failed(cause.getClass().getSimpleName() + ": "
            + (cause.getMessage() == null ? "Spell Codex API unavailable" : cause.getMessage()), 0, 0);
      }
   }

   /** Clears reflection bindings and snapshots, useful after resource/mod reloads. */
   public static synchronized void invalidate() {
      CACHE.clear();
      bindings = null;
      bindingError = "";
   }

   private static Bindings bindings() throws ReflectiveOperationException {
      if (bindings != null) return bindings;
      if (!bindingError.isEmpty()) throw new ReflectiveOperationException(bindingError);
      try {
         ClassLoader loader = SpellCodexClientBridge.class.getClassLoader();
         Class<?> unlocks = Class.forName(UNLOCKS, false, loader);
         Class<?> config = Class.forName(CONFIG, false, loader);
         bindings = new Bindings(
            unlocks.getMethod("getRevision"),
            unlocks.getMethod("isSpellUnlocked", ResourceLocation.class),
            unlocks.getMethod("getUnlockedTier", ResourceLocation.class),
            unlocks.getMethod("isSchoolUnlocked", ResourceLocation.class),
            unlocks.getMethod("getXpInvested"),
            unlocks.getMethod("getProjectedRefund"),
            config.getMethod("getRevision"),
            config.getMethod("isBlacklisted", ResourceLocation.class),
            config.getMethod("isSchoolBlacklisted", ResourceLocation.class),
            config.getMethod("configuredCostLevels", ResourceLocation.class, ResourceLocation.class, int.class),
            config.getMethod("respecRefundPercent"),
            config.getMethod("defaultActionbarSlots")
         );
         return bindings;
      } catch (ReflectiveOperationException problem) {
         bindingError = problem.getClass().getSimpleName() + ": "
            + (problem.getMessage() == null ? "incompatible Spell Codex API" : problem.getMessage());
         throw problem;
      }
   }

   private static Snapshot failed(String error, int unlockRevision, int configRevision) {
      return new Snapshot(true, false, false, 0, false, false, false,
         0L, 0L, 0, OptionalInt.empty(), 0, unlockRevision, configRevision, error);
   }

   private static boolean bool(Method method, Object... arguments) throws ReflectiveOperationException {
      return (Boolean)method.invoke(null, arguments);
   }

   private static int integer(Method method, Object... arguments) throws ReflectiveOperationException {
      return ((Number)method.invoke(null, arguments)).intValue();
   }

   private static long nonnegativeLong(Method method) throws ReflectiveOperationException {
      return Math.max(0L, ((Number)method.invoke(null)).longValue());
   }

   private static int clampedPercent(int value) {
      return Math.max(0, Math.min(100, value));
   }

   private static Throwable unwrap(Throwable problem) {
      Throwable current = problem;
      while (current instanceof InvocationTargetException invocation && invocation.getCause() != null) {
         current = invocation.getCause();
      }
      return current;
   }

   private record Key(ResourceLocation schoolId, ResourceLocation spellId) {}
   private record CachedSnapshot(int unlockRevision, int configRevision, Snapshot snapshot) {}
   private record Bindings(Method unlockRevision, Method spellUnlocked, Method unlockedTier,
                           Method schoolUnlocked, Method investedXp, Method projectedRefund,
                           Method configRevision, Method spellBlacklisted, Method schoolBlacklisted,
                           Method configuredCost, Method refundPercent, Method defaultActionbarSlots) {}
}
