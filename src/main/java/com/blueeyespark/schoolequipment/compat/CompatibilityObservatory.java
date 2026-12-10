package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * Immutable, server-safe census of the magic ecosystem visible to the Master
 * Grimoire.  This class never links optional addon classes: API probes use
 * names only, so removing an addon cannot prevent Arcane Horizons from loading.
 */
public final class CompatibilityObservatory {
   private CompatibilityObservatory() {}

   public enum Health { ABSENT, PRESENT, API_READY, API_CHANGED }

   public record Provider(String namespace, int spells, int sourceBooks, int orbTypes) {}

   public record Integration(String modId, String displayName, Health health, String detail) {
      public boolean installed() { return health != Health.ABSENT; }
      public boolean compatibleApi() { return health == Health.API_READY; }
   }

   public record Rejection(String id, String reason, String kind) {}

   public record Report(int schools, int spells, List<Provider> providers,
                        List<String> sourceBooks, List<String> orbTypes,
                        List<Rejection> rejected, List<Integration> integrations) {
      public Report {
         providers = List.copyOf(providers);
         sourceBooks = List.copyOf(sourceBooks);
         orbTypes = List.copyOf(orbTypes);
         rejected = List.copyOf(rejected);
         integrations = List.copyOf(integrations);
      }

      public int rejectedSpellCount() {
         return (int)rejected.stream().filter(value -> value.kind().equals("spell")).count();
      }

      public int rejectedItemCount() {
         return (int)rejected.stream().filter(value -> value.kind().equals("item")).count();
      }
   }

   public static Report inspect() {
      IronSpellBridge bridge = IronSpellBridge.INSTANCE;
      List<String> books = sortedIds(bridge.candidateBooks());
      List<String> orbs = sortedIds(bridge.orbTypes());

      Map<String, Integer> bookCounts = namespaceCounts(books);
      Map<String, Integer> orbCounts = namespaceCounts(orbs);
      List<Provider> providers = new ArrayList<>();
      java.util.TreeSet<String> namespaces = new java.util.TreeSet<>(bridge.spellsByNamespace().keySet());
      namespaces.addAll(bookCounts.keySet());
      namespaces.addAll(orbCounts.keySet());
      for (String namespace : namespaces) {
         providers.add(new Provider(namespace,
            bridge.spellsByNamespace().getOrDefault(namespace, 0),
            bookCounts.getOrDefault(namespace, 0), orbCounts.getOrDefault(namespace, 0)));
      }

      List<Rejection> rejected = new ArrayList<>();
      bridge.rejectedSpells().forEach((id, reason) -> rejected.add(new Rejection(id.toString(), clean(reason), "spell")));
      bridge.rejectedItems().forEach((id, reason) -> rejected.add(new Rejection(id.toString(), clean(reason), "item")));
      rejected.sort(Comparator.comparing(Rejection::kind).thenComparing(Rejection::id));

      List<Integration> integrations = new ArrayList<>(List.of(
            probe("spell_atlas", "Spell's Atlas", "dev.kubas.spellatlas.api.SpellAtlasApi"),
            probeAlmanac(),
            probeSpellCodex()
         ));
      for (var finding : AddonNativeApiDiagnostics.inspectInstalled())
         integrations.add(new Integration(finding.mod(), finding.mod(), Health.API_CHANGED,
            finding.version() + "; recorded addon reference needs review: " + finding.detail()));
      return new Report(bridge.schools().size(), bridge.spellCount(), providers, books, orbs,
         rejected, integrations);
   }

   private static Integration probeSpellCodex() {
      String modId = "specs_irons_spellbooks";
      String name = "Spell Codex";
      if (!ModList.get().isLoaded(modId)) return absent(modId, name);
      try {
         ClassLoader loader = CompatibilityObservatory.class.getClassLoader();
         Class<?> unlocks = Class.forName("com.specs.irons_spellbooks.unlock.ClientUnlockData", false, loader);
         Class<?> config = Class.forName("com.specs.irons_spellbooks.config.ClientModConfigCache", false, loader);
         unlocks.getMethod("getRevision");
         unlocks.getMethod("isSpellUnlocked", ResourceLocation.class);
         unlocks.getMethod("getUnlockedTier", ResourceLocation.class);
         unlocks.getMethod("isSchoolUnlocked", ResourceLocation.class);
         unlocks.getMethod("getXpInvested");
         unlocks.getMethod("getProjectedRefund");
         config.getMethod("getRevision");
         config.getMethod("isBlacklisted", ResourceLocation.class);
         config.getMethod("isSchoolBlacklisted", ResourceLocation.class);
         config.getMethod("configuredCostLevels", ResourceLocation.class, ResourceLocation.class, int.class);
         config.getMethod("respecRefundPercent");
         config.getMethod("defaultActionbarSlots");
         return ready(modId, name, "unlock/config contract verified");
      } catch (ReflectiveOperationException | LinkageError changed) {
         return changed(modId, name, changed);
      }
   }

   private static Integration probeAlmanac() {
      String modId = "artificers_almanac";
      String name = "Artificer's Almanac";
      if (!ModList.get().isLoaded(modId)) return absent(modId, name);
      try {
         ClassLoader loader = CompatibilityObservatory.class.getClassLoader();
         Class<?> common = Class.forName("dev.kubas.artificersalmanac.api.ArtificersAlmanacApi", false, loader);
         Class<?> client = Class.forName("dev.kubas.artificersalmanac.api.ArtificersAlmanacClientApi", false, loader);
         int apiVersion = ((Number)common.getField("API_VERSION").get(null)).intValue();
         client.getMethod("count", String.class);
         client.getMethod("materials");
         client.getMethod("legendaries");
         client.getMethod("collected");
         client.getMethod("collectionSize");
         client.getMethod("openAlmanac");
         if (apiVersion < 2) {
            return new Integration(modId, name, Health.API_CHANGED,
               version(modId) + "; API v" + apiVersion + " is older than supported API v2");
         }
         return ready(modId, name, "API v" + apiVersion + " collection/navigation contract verified");
      } catch (ReflectiveOperationException | LinkageError | ClassCastException changed) {
         return changed(modId, name, changed);
      }
   }

   private static Integration probe(String modId, String name, String apiClass) {
      if (!ModList.get().isLoaded(modId)) return absent(modId, name);
      try {
         Class.forName(apiClass, false, CompatibilityObservatory.class.getClassLoader());
         return ready(modId, name, "public integration surface detected");
      } catch (ClassNotFoundException missing) {
         return changed(modId, name, missing);
      } catch (LinkageError incompatible) {
         return changed(modId, name, incompatible);
      } catch (Throwable guarded) {
         return new Integration(modId, name, Health.PRESENT, version(modId) + "; API probe was safely declined");
      }
   }

   private static Integration absent(String modId, String name) {
      return new Integration(modId, name, Health.ABSENT, "not installed");
   }

   private static Integration ready(String modId, String name, String detail) {
      return new Integration(modId, name, Health.API_READY, version(modId) + "; " + detail);
   }

   private static Integration changed(String modId, String name, Throwable problem) {
      String message = problem.getMessage();
      String reason = message == null || message.isBlank() ? problem.getClass().getSimpleName()
         : problem.getClass().getSimpleName() + ": " + message;
      return new Integration(modId, name, Health.API_CHANGED, version(modId) + "; contract changed: " + clean(reason));
   }

   private static String version(String modId) {
      return ModList.get().getModContainerById(modId)
         .map(container -> container.getModInfo().getVersion().toString()).orElse("unknown version");
   }

   private static List<String> sortedIds(Iterable<ResourceLocation> ids) {
      List<String> result = new ArrayList<>();
      for (ResourceLocation id : ids) if (id != null) result.add(id.toString());
      result.sort(String::compareTo);
      return List.copyOf(result);
   }

   private static Map<String, Integer> namespaceCounts(List<String> ids) {
      Map<String, Integer> result = new LinkedHashMap<>();
      for (String id : ids) {
         int separator = id.indexOf(':');
         String namespace = separator > 0 ? id.substring(0, separator) : "unknown";
         result.merge(namespace, 1, Integer::sum);
      }
      return Map.copyOf(result);
   }

   private static String clean(String value) {
      if (value == null || value.isBlank()) return "unknown rejection";
      return value.length() <= 160 ? value : value.substring(0, 157) + "...";
   }
}
