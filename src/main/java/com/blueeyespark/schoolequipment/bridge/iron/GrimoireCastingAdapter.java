package com.blueeyespark.schoolequipment.bridge.iron;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;

public final class GrimoireCastingAdapter {
   private GrimoireCastingAdapter() {
   }

   /** Atomically changes the archive page and rebuilds Iron's real casting container. */
   public static boolean activateSchool(ItemStack master, ResourceLocation school) {
      if (school == null || !GrimoireData.schools(master).contains(school)) return false;
      GrimoireData.setActiveSchool(master, school);
      materialize(master);
      return true;
   }

   public static void materialize(ItemStack master) {
      ResourceLocation school = GrimoireData.activeSchool(master);
      if (school != null) GrimoireData.sanitizeActiveLoadout(master, school);
      NativeSpellContainers.Writer mutable = NativeSpellContainers.writer(master, 10, true, true);
      if (school != null) {
         int index = 0;
         for(ResourceLocation spellId : GrimoireData.activeLoadoutSlots(master, school)) {
            try {
               if (spellId == null) { index++; continue; }
               AbstractSpell spell = GrimoireCatalog.exactIronSpell(spellId);
               ItemStack externalSource = ItemStack.EMPTY;
               boolean external = MagicProviderRegistry.owns(spellId);
               if (external) {
                  externalSource = GrimoireData.externalPayload(master, spellId);
                  ResourceLocation proxy = MagicProviderRegistry.ironProxy(spellId, externalSource);
                  spell = GrimoireCatalog.exactIronSpell(proxy);
               }
               int storedLevel = GrimoireData.spellLevel(master, school, spellId);
               // External pages deliberately use their provider school while an
               // Iron proxy retains its own Iron school. Requiring those ids to
               // match produced an empty action bar even though absorption had
               // succeeded. Native Iron entries still receive strict validation.
               boolean correctPage = external || (spell != null && spell.getSchoolType() != null
                  && spell.getSchoolType().getId().equals(school));
               if (spell != null && spell.isEnabled() && storedLevel > 0 && correctPage) {
                  int level = Math.min(storedLevel, spell.getMaxLevel());
                  mutable.add(spell, level, index, false);
               }
            } catch (Throwable ignored) {
               // A broken addon entry must not prevent the rest of the circle from materializing.
            }
            index++;
            if (index >= 10) break;
         }
      }

      mutable.commit();
      if (school != null) {
         int slot = 0;
         for (ResourceLocation id : GrimoireData.activeLoadoutSlots(master, school)) {
            if (id != null && MagicProviderRegistry.owns(id))
               MagicProviderRegistry.restoreProxyPayload(id, master, slot, GrimoireData.externalPayload(master, id));
            if (++slot >= 10) break;
         }
      }
   }

   /** Repairs stale client/server containers without rewriting NBT every tick. */
   public static boolean needsMaterialization(ItemStack master) {
      ResourceLocation school = GrimoireData.activeSchool(master);
      if (school == null) return ISpellContainer.get(master).getActiveSpellCount() != 0;
      ISpellContainer container = ISpellContainer.get(master);
      int expected = 0;
      int slot = 0;
      for (ResourceLocation id : GrimoireData.activeLoadoutSlots(master, school)) {
         if (slot >= 10) break;
         if (id != null && GrimoireData.spellLevel(master, school, id) > 0) {
            ResourceLocation expectedId = id;
            if (MagicProviderRegistry.owns(id)) {
               expectedId = MagicProviderRegistry.ironProxy(id, GrimoireData.externalPayload(master, id));
               // Native-only providers are cast directly by MasterGrimoireItem.
               if (expectedId == null) { slot++; continue; }
            }
            AbstractSpell expectedSpell = GrimoireCatalog.exactIronSpell(expectedId);
            if (expectedSpell != null && expectedSpell.isEnabled()) {
               expected++;
               try {
                  if (!container.getSpellAtIndex(slot).getSpell().getSpellResource().equals(expectedId)) return true;
               } catch (Throwable ignored) { return true; }
            }
         }
         slot++;
      }
      return container.getActiveSpellCount() != expected;
   }
}
