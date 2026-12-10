package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Server observations, not promises that foreign rituals or recipes are usable. */
public final class BuildPlanProgress {
   public record Row(GrimoireBuildPlans.Target target, int owned, boolean available, String route) {
      public Row { route = route.length() <= 1024 ? route : route.substring(0, 1021) + "..."; }
      public boolean ready() { return available && owned >= target.amount(); }
   }
   public record View(UUID id, String name, List<Row> rows) {
      public View { rows = List.copyOf(rows); }
      public long ready() { return rows.stream().filter(Row::ready).count(); }
   }
   public record Snapshot(int revision, UUID pinned, List<View> plans,boolean readOnly) {
      public Snapshot(int revision,UUID pinned,List<View> plans){this(revision,pinned,plans,false);}
      public Snapshot {
         Objects.requireNonNull(pinned);plans = List.copyOf(plans);
         if(revision<0||plans.size()>GrimoireBuildPlans.MAX_PLANS||readOnly&&(revision!=0||!pinned.equals(GrimoireBuildPlans.NONE)||!plans.isEmpty()))throw new IllegalArgumentException("Invalid planning snapshot");
      }
   }
   private BuildPlanProgress() {}

   public static Snapshot snapshot(Player player, ItemStack book) {
      if (player.level().isClientSide) throw new IllegalStateException("Build progress is server-owned");
      if(!GrimoireBuildPlans.supported(book))return unavailable();
      try{return observe(player,book);}catch(RuntimeException|LinkageError unsupportedProvider){return unavailable();}
   }
   public static Snapshot unavailable(){return new Snapshot(0,GrimoireBuildPlans.NONE,List.of(),true);}
   private static Snapshot observe(Player player,ItemStack book){
      var plans = GrimoireBuildPlans.list(book);
      var owned = GrimoireBuildPlans.owned(player);
      var supplies = plans.stream().flatMap(plan -> plan.targets().stream()).anyMatch(t -> t.kind() == GrimoireBuildPlans.Kind.UPGRADE)
         ? PlanningOrbSupplies.snapshot(player) : new PlanningOrbSupplies.Snapshot(Map.of(), 0);
      Set<ResourceLocation> desired = new HashSet<>(), craftable = new HashSet<>();
      for (var plan : plans) for (var target : plan.targets())
         if (target.kind() == GrimoireBuildPlans.Kind.ITEM) desired.add(target.id());
      // One scan on an explicit, throttled refresh, never a registry scan per frame or tick.
      int scanned=0;boolean scanLimited=false;
      if (!desired.isEmpty()) for (var recipe : player.level().getRecipeManager().getRecipes()) {
         if(scanned++>=AcquisitionRoutes.MAX_SCAN){scanLimited=true;break;}
         try {
            ItemStack result = recipe.getResultItem(player.level().registryAccess());
            if (!result.isEmpty()) {
               ResourceLocation id = BuiltInRegistries.ITEM.getKey(result.getItem());
               if (desired.contains(id)) craftable.add(id);
            }
         } catch (RuntimeException | LinkageError incompatibleRecipe) { /* Custom provider recipe needs an adapter. */ }
      }
      List<View> views = new ArrayList<>();
      for (var plan : plans) {
         List<Row> rows = new ArrayList<>();
         for (var target : plan.targets()) {
            if (target.kind() == GrimoireBuildPlans.Kind.ITEM) {
               boolean available = BuiltInRegistries.ITEM.containsKey(target.id());
               List<String> routes = new ArrayList<>();
               String budget = UpgradeGoalBudget.forItem(plan, target.id(), player.level().registryAccess());
               if (!budget.isEmpty()) routes.add(budget);
               if (!available) routes.add("Item provider unavailable; target retained.");
               else {
                  if (craftable.contains(target.id())) routes.add("Recipe result registered; INSPECT > ACQUIRE expands supported static ingredients. Native/custom requirements still apply.");
                  GrimoireRelicShop.find(target.id()).ifPresent(offer -> routes.add("Insight Shop catalog: " + offer.insightCost() + " Insight; checkout revalidates."));
                  if (routes.size() == (budget.isEmpty() ? 0 : 1)) routes.add("Native acquisition route not indexed. Consult the item's provider guide.");
                  if(scanLimited)routes.add("Recipe scan safety limit reached; route evidence may be incomplete.");
               }
               rows.add(new Row(target, owned.getOrDefault(target.id(), 0), available, String.join(" ", routes)));
            } else if (target.kind() == GrimoireBuildPlans.Kind.UPGRADE) {
               rows.add(UpgradeGoalProgress.observe(player, target, supplies));
            } else {
               try {
               int level = GrimoireData.spellLevel(book, target.school(), target.id());
               var spell = GrimoireCatalog.exactIronSpell(target.id());
               boolean available = spell != null ? spell.isEnabled()
                  : com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry.owns(target.id());
               String route;
               if (!available) route = "Spell provider unavailable or spell disabled; target retained.";
               else if (spell == null) route = "Native spell reference. Verify acquisition and casting restrictions with its provider.";
               else if (NativeSpellLearning.requiresLearning(spell) && !spell.isLearned(player)) route = "Complete native spell research first. Planning cannot bypass it.";
               else if (level == 0) route = "Absorb a compatible source or check the Insight Shop. Higher levels use the Archive.";
               else route = "Inscribed level " + level + ". Inspect the Archive for level upgrades and mastery requirements.";
               rows.add(new Row(target, level, available, route));
               } catch (RuntimeException | LinkageError unavailableProvider) {
                  rows.add(new Row(target, 0, false, "Provider planning data unavailable; target retained. No progression was changed."));
               }
            }
         }
         views.add(new View(plan.id(), plan.name(), rows));
      }
      return new Snapshot(GrimoireBuildPlans.revision(book), GrimoireBuildPlans.pinned(book), views);
   }
}
