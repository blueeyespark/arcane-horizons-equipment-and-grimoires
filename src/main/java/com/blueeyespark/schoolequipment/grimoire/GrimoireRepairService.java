package com.blueeyespark.schoolequipment.grimoire;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;

public final class GrimoireRepairService {
   private GrimoireRepairService() {}

   public static Result repair(ItemStack master) {
      int removed = 0, clamped = 0, loadouts = 0, discoveries = 0, pagesRemoved = 0;
      for (ResourceLocation school : new ArrayList<>(GrimoireData.schools(master))) {
         for (var entry : new ArrayList<>(GrimoireData.learnedSpells(master, school).entrySet())) {
            // Registry availability changes across addon releases and configs.
            // Repair saved shape, not ownership: casting validates the current
            // provider and caps its effective level when materializing.
            if (entry.getValue() <= 0) {
               GrimoireData.setSpellLevel(master, school, entry.getKey(), 0);
               removed++;
            }
         }
         if (GrimoireData.sanitizeActiveLoadout(master, school) > 0) loadouts++;
         GrimoireData.pruneFavourites(master, school);
         discoveries += GrimoireData.pruneDiscoveries(master, school);
         // Never delete an empty page automatically. It may belong to an
         // optional provider that is temporarily disabled or still loading;
         // retaining the page lets its archived payload recover later.
      }
      ResourceLocation active = GrimoireData.activeSchool(master);
      var schools = GrimoireData.schools(master);
      if ((active == null || !schools.contains(active)) && !schools.isEmpty())
         GrimoireData.setActiveSchool(master, schools.iterator().next());
      GrimoireData.touch(master);
      return new Result(removed, clamped, loadouts, discoveries, pagesRemoved);
   }

   public record Result(int removedSpells, int clampedLevels, int repairedLoadouts,
                        int removedDiscoveries, int removedPages) {}
}
