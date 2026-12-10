package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.compat.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import java.util.*;
import java.nio.file.*;
import com.google.gson.GsonBuilder;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.*;
@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class NewAddon192GameTests {
   @BeforeBatch(batch="defaultBatch") public static void initializeNativeSpellConfiguration(net.minecraft.server.level.ServerLevel level){
      // The normal player-join/datapack-sync path initializes Iron's per-spell
      // config. GameTest has no real login; use that same public event handler.
      net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.OnDatapackSyncEvent(level.getServer().getPlayerList(),null));
   }
   private static final Set<String> NEW=Set.of("eclipse_arcana","eldritch_arcana");
   private static List<AbstractSpell> spells(){return SpellRegistry.REGISTRY.get().getValues().stream().filter(s->NEW.contains(s.getSpellResource().getNamespace())&&GrimoireCatalog.valid(s,GrimoireCatalog.schoolId(s))).toList();}
   @GameTest(template="empty") public static void newProvidersAndEightEclipseSchoolsAreReal(GameTestHelper h){
      for(String id:NEW)h.assertTrue(ModList.get().isLoaded(id)&&spells().stream().anyMatch(s->s.getSpellResource().getNamespace().equals(id)),"Required new provider did not register enabled spells: "+id);
      var schools=spells().stream().filter(s->s.getSpellResource().getNamespace().equals("eclipse_arcana")).map(GrimoireCatalog::schoolId).distinct().toList();for(String name:List.of("void","chrono","soul","card","water","lunar","crystal","dream"))h.assertTrue(schools.stream().anyMatch(id->id.toString().equals("eclipse_arcana:"+name)),"Registered Eclipse school is not exposed: "+name+"; actual="+schools);h.succeed();
   }
   @GameTest(template="empty",timeoutTicks=200) public static void newSpellsEnterArchiveLoadoutAndMasteryRecords(GameTestHelper h){
      for(var spell:spells()){
         var school=GrimoireCatalog.schoolId(spell);var id=spell.getSpellResource();int level=Math.max(1,spell.getMinLevel());
         var scroll=new ItemStack(Items.PAPER);var container=ISpellContainer.create(1,false,false).mutableCopy();container.addSpellAtIndex(spell,level,0,false);ISpellContainer.set(scroll,container.toImmutable());
         var imported=GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),scroll);h.assertTrue(imported.success(),"Native scroll import failed: "+id);var book=imported.result();
         GrimoireData.learnSpell(book,school,id,level);h.assertTrue(GrimoireData.isDiscovered(book,school,id)&&GrimoireData.addToActiveLoadout(book,school,id,10),"Archive/loadout lost "+id);GrimoireCastingAdapter.activateSchool(book,school);
         h.assertTrue(ISpellContainer.get(book).getActiveSpells().stream().anyMatch(slot->slot.getSpell().getSpellResource().equals(id)&&slot.getLevel()==level),"Materialized native loadout lost exact spell/level: "+id);
         for(int i=0;i<10;i++)GrimoireData.recordCast(book,school,id);
         h.assertTrue(GrimoireData.castCount(book,school,id)==10&&GrimoireData.masteryRank(10)==1,"Mastery record path lost new spell: "+id);
      }h.succeed();
   }
   @GameTest(template="empty") public static void selectedCovenantVersionAndLibraryLoad(GameTestHelper h){
      h.assertTrue(ModList.get().getModContainerById("covenant_of_the_seven").map(c->c.getModInfo().getVersion().toString().equals("1.0.3")).orElse(false),"Wrong Covenant build in compatibility runtime");
      h.assertTrue(ModList.get().isLoaded("gtbcs_spell_lib")&&MagicCompatibilityCatalog.installed().stream().anyMatch(e->e.modId().equals("covenant_of_the_seven")),"Covenant library/catalog missing");h.succeed();
   }
   @GameTest(template="empty") public static void metadataPoliciesDoNotClaimUntestedFullAdapters(GameTestHelper h){
      for(String id:List.of("bks_weapon_arts","cataclysm_magic_compat","myspellsaddon","coreaccessories","dnmmod","testmod","familiarslib","recolor_tablet","wre","wyse"))
         h.assertTrue(CompatibilityIntegrationProfiles.has(id)&&MagicCompatibilityCatalog.supportLevel(id)==MagicCompatibilityCatalog.SupportLevel.GUARDED_POLICY,"Metadata scan falsely claims runtime adapter support: "+id);
      h.succeed();
   }
   @GameTest(template="empty",timeoutTicks=200) public static void retainNewProviderCoverageEvidence(GameTestHelper h){
      IronSpellBridge.INSTANCE.refresh(h.getLevel().registryAccess());var rows=new ArrayList<Map<String,Object>>();
      for(var spell:spells()){var row=new LinkedHashMap<String,Object>();row.put("spell",spell.getSpellResource().toString());row.put("school",GrimoireCatalog.schoolId(spell).toString());row.put("min_level",spell.getMinLevel());row.put("max_level",spell.getMaxLevel());rows.add(row);}
      for(String id:NEW)h.assertTrue(IronSpellBridge.INSTANCE.spellsByNamespace().getOrDefault(id,0)>0,"Registry bridge skipped new provider: "+id);
      var report=new LinkedHashMap<String,Object>();report.put("spells_by_namespace",IronSpellBridge.INSTANCE.spellsByNamespace());report.put("new_spell_rows",rows);report.put("rejected_spells",IronSpellBridge.INSTANCE.rejectedSpells());report.put("scope","Loaded native registrations, import/catalog/loadout and synthetic cast-record paths. Real combat, possession, visual effects and full-pack acceptance remain pending.");
      try{Files.writeString(Path.of("new-addon-coverage.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(java.io.IOException e){throw new RuntimeException(e);}h.succeed();
   }
   @GameTest(template="empty") public static void everyRegisteredNamespaceHasACatalogPolicy(GameTestHelper h){
      var names=MagicCompatibilityCatalog.installed().stream().map(MagicCompatibilityCatalog.Integration::modId).collect(java.util.stream.Collectors.toSet());
      for(var id:SpellRegistry.REGISTRY.get().getKeys())h.assertTrue(names.contains(id.getNamespace()),"Registered native namespace invisible in compatibility catalogue: "+id);
      h.succeed();
   }
   @GameTest(template="empty") public static void unknownNativeProvidersDoNotInventSystemAdapters(GameTestHelper h){
      var original=new MagicCompatibilityCatalog.Integration("existing","Existing",Set.of(MagicCompatibilityCatalog.Capability.EQUIPMENT),"Specific policy");
      var result=MagicCompatibilityCatalog.withNativeProviders(List.of(original),Set.of("existing","unlisted_addon"),Map.of("unlisted_addon","Unlisted Addon"));
      h.assertTrue(result.size()==2&&result.get(0).equals(original),"Automatic discovery replaced/duplicated explicit ownership policy");
      var nativeOnly=result.get(1);h.assertTrue(nativeOnly.name().equals("Unlisted Addon")&&nativeOnly.capabilities().equals(Set.of(MagicCompatibilityCatalog.Capability.SPELL_CONTENT,MagicCompatibilityCatalog.Capability.CASTING))&&MagicCompatibilityCatalog.supportLevel("unlisted_addon")==MagicCompatibilityCatalog.SupportLevel.GUARDED_POLICY,"Registry discovery invented private mana/progression/actor authority");h.succeed();
   }

}
