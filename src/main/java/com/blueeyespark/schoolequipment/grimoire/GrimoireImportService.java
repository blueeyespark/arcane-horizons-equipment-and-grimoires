package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import com.blueeyespark.schoolequipment.bridge.iron.IronSpellSnapshot;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class GrimoireImportService {
   private GrimoireImportService() {
   }
   public static boolean hasLockedSchool(ItemStack master,ItemStack source) {
      return IronSpellContainerAdapter.read(source).stream().anyMatch(s->!SchoolAttunement.accessible(master,s.schoolId()))
         ||MagicProviderRegistry.readAll(source).stream().anyMatch(s->!SchoolAttunement.accessible(master,s.school()));
   }

   public static GrimoireImportService.ImportResult importBook(ItemStack master, ItemStack sourceBook) {
      return importBook(master, sourceBook, true);
   }

   /**
    * Imports a source volume into the grimoire without destroying its native
    * inscription data. Crafting uses {@code rewardDuplicates == false} so a
    * required set of overlapping books cannot be converted into free Insight.
    */
   public static GrimoireImportService.ImportResult importBook(ItemStack master, ItemStack sourceBook,
                                                                boolean rewardDuplicates) {
      ItemStack out = master.copy();
      out.setCount(1);
      // Reject the entire source, including mixed-school volumes, so no locked inscription is lost.
      if(hasLockedSchool(master,sourceBook))return new ImportResult(out,0,0,0,0,0,false,true);
      Set<ResourceLocation> touched = new LinkedHashSet();
      int read = 0;
      int discovered = 0;
      int upgraded = 0;
      int insight = 0;
      boolean duplicate = false;
      boolean noProgress = false;
      Map<ResourceLocation, List<IronSpellSnapshot>> bySchool = new LinkedHashMap<>();
      ResourceLocation sourceId = sourceBook == null || sourceBook.isEmpty() ? null
         : BuiltInRegistries.ITEM.getKey(sourceBook.getItem());
      var externalSpells = MagicProviderRegistry.readAll(sourceBook);
      for (IronSpellSnapshot spell : IronSpellContainerAdapter.read(sourceBook)) {
         // The Ars adapter reuses seven proxy ids for arbitrarily many glyph
         // recipes. Import the composite payload identity below, not the proxy.
         if (MagicProviderRegistry.requiresPayload(spell.spellId())
               || externalSpells.stream().anyMatch(external -> spell.spellId().equals(external.ironProxy()))) continue;
         AbstractSpell registered = SpellRegistry.getSpell(spell.spellId());
         if (!GrimoireCatalog.valid(registered, spell.schoolId())) continue;
         bySchool.computeIfAbsent(spell.schoolId(), ignored -> new java.util.ArrayList<>()).add(spell);
      }

      // Non-Iron engines enter through an optional provider. Their native item
      // payload is preserved so proxy-based and native casters retain all data.
      for (var spell : externalSpells) {
         int oldLevel = GrimoireData.spellLevel(out, spell.school(), spell.id());
         if (oldLevel <= 0) {
            GrimoireData.discoverSpell(out, spell.school(), spell.id());
            GrimoireData.learnNaturalSpell(out, spell.school(), spell.id(), spell.level());
            GrimoireData.storeExternalPayload(out, spell.id(), spell.payload());
            discovered++;
            read++;
         } else if (spell.level() > oldLevel) {
            GrimoireData.learnNaturalSpell(out, spell.school(), spell.id(), spell.level());
            GrimoireData.storeExternalPayload(out, spell.id(), spell.payload());
            upgraded++;
            read++;
         } else {
            duplicate = true;
         }
         if (oldLevel <= 0 || spell.level() > oldLevel) {
            GrimoireData.mergeBook(out, spell.school(), sourceBook);
            SpellProvenanceLedger.record(out, spell.school(), spell.id(), sourceId,
               SpellProvenanceLedger.AcquisitionKind.ABSORBED_EXTERNAL_PAYLOAD,
               SpellProvenanceLedger.Confidence.VERIFIED,
               "Native provider payload decoded from the absorbed source");
            touched.add(spell.school());
         }
      }
      for (Map.Entry<ResourceLocation, List<IronSpellSnapshot>> entry : bySchool.entrySet()) {
         boolean pageProgress = false;
         Set<ResourceLocation> processed = new LinkedHashSet<>();
         for (IronSpellSnapshot spell : entry.getValue()) {
            if (!processed.add(spell.spellId())) continue;
            AbstractSpell registered = SpellRegistry.getSpell(spell.spellId());
            int oldLevel = GrimoireData.spellLevel(out, spell.schoolId(), spell.spellId());
            if (oldLevel <= 0) {
               // Reabsorbing a spell revealed by an older build must repair it.
               GrimoireData.discoverSpell(out, spell.schoolId(), spell.spellId());
               // Absorbing a real inscription must make that exact tier castable.
               // Previously this only revealed the name, producing a successful
               // absorption toast followed by an empty/unusable book page.
               GrimoireData.learnNaturalSpell(out, spell.schoolId(), spell.spellId(), spell.level());
               ++discovered;
               ++read;
               pageProgress = true;
            } else if (oldLevel > 0 && spell.level() > oldLevel) {
               GrimoireData.learnNaturalSpell(out, spell.schoolId(), spell.spellId(), spell.level());
               ++upgraded;
               ++read;
               pageProgress = true;
            } else {
               int reward = rewardDuplicates
                  ? InsightEconomy.repeatedInscriptionReward(registered, spell.level())
                  : 0;
               insight = Math.min(Integer.MAX_VALUE, insight + reward);
               ++read;
               pageProgress = true;
            }
         }
         if (pageProgress) {
            GrimoireData.mergeBook(out, entry.getKey(), sourceBook);
            for (IronSpellSnapshot spell : entry.getValue()) {
               SpellProvenanceLedger.record(out, spell.schoolId(), spell.spellId(), sourceId,
                  SpellProvenanceLedger.AcquisitionKind.ABSORBED_INSCRIPTION,
                  SpellProvenanceLedger.Confidence.VERIFIED,
                  "Spell and tier decoded from the absorbed inscription container");
            }
            touched.add(entry.getKey());
         } else noProgress = true;
      }

      // A book identity, school hint or registry entry is not an inscription.
      // Empty or unreadable sources must never manufacture the provider catalog,
      // including when this importer is called for crafting ingredients.
      if (bySchool.isEmpty() && touched.isEmpty()) noProgress = true;

      if (!touched.isEmpty()) {
         ResourceLocation active = GrimoireData.activeSchool(out);
         if (active == null || !GrimoireData.schools(out).contains(active))
            GrimoireData.setActiveSchool(out, touched.iterator().next());
      }
      if (insight > 0) GrimoireData.addInsight(out, insight, "Absorbed repeated inscriptions");
      return new GrimoireImportService.ImportResult(out, read, discovered, upgraded, insight, touched.size(), duplicate && touched.isEmpty(), noProgress && touched.isEmpty());
   }

   public static record ImportResult(ItemStack result, int spellsRead, int discovered, int upgraded, int insight, int pagesTouched, boolean duplicate, boolean noProgress) {
   }
}
