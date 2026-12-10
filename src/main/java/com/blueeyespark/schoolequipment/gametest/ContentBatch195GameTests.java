package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.iron.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.compat.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import java.nio.file.*;
import com.google.gson.GsonBuilder;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.*;
@GameTestHolder("school_equipment_content") @PrefixGameTestTemplate(false)
public final class ContentBatch195GameTests {
 private static final Set<String> PROVIDERS=Set.of("ashen_grimoire","gtbcs_geomancy_plus");
 private static void sync(GameTestHelper h){net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.OnDatapackSyncEvent(h.getLevel().getServer().getPlayerList(),null));}
 private static List<AbstractSpell> spells(){return SpellRegistry.REGISTRY.get().getValues().stream().filter(s->PROVIDERS.contains(s.getSpellResource().getNamespace())&&GrimoireCatalog.valid(s,GrimoireCatalog.schoolId(s))).toList();}
 @GameTest(template="empty") public static void providersRegisterRealSchoolsAndSpells(GameTestHelper h){
  sync(h);for(String id:PROVIDERS)h.assertTrue(ModList.get().isLoaded(id)&&spells().stream().anyMatch(s->s.getSpellResource().getNamespace().equals(id)),"Content provider missing enabled native spells: "+id);
  h.assertTrue(spells().size()>10,"Content fixture did not expand the native spell registry");
  for(var s:spells())h.assertTrue(IronSpellBridge.INSTANCE.spellsBySchool().containsKey(s.getSchoolType().getId()),"School missing from bridge: "+s.getSchoolType().getId());h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=400) public static void contentImportsLoadoutsAndMasteryKeepNativeIdentity(GameTestHelper h){
  sync(h);h.assertTrue(!spells().isEmpty(),"No content spells");
  for(var s:spells())for(int level=s.getMinLevel();level<=s.getMaxLevel();level++){
   var source=new ItemStack(Items.PAPER);var w=NativeSpellContainers.writer(source,1,false,false);w.add(s,level,0,false);w.commit();var before=source.copy();
   var preview=GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source);h.assertTrue(preview.success(),"Import rejected "+s.getSpellResource());var book=preview.result();var school=s.getSchoolType().getId();var id=s.getSpellResource();
   GrimoireData.learnSpell(book,school,id,level);h.assertTrue(GrimoireData.addToActiveLoadout(book,school,id,10),"Cannot add content spell");GrimoireCastingAdapter.activateSchool(book,school);
   var nativeSpell=ISpellContainer.get(book).getSpellAtIndex(0);h.assertTrue(nativeSpell.getSpell()==s&&nativeSpell.getLevel()==level,"Wrong content spell/level in native loadout");
   for(int i=0;i<10;i++)GrimoireData.recordCast(book,school,id);
   h.assertTrue(GrimoireData.castCount(book,school,id)==10&&ItemStack.matches(source,before),"Mastery records or source data changed incorrectly");
  }h.succeed();
 }
 @GameTest(template="empty") public static void contentOrbsAndEquipmentPoliciesRemainNative(GameTestHelper h){
  sync(h);var orbs=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
  for(String id:PROVIDERS)h.assertTrue(orbs.keySet().stream().anyMatch(k->k.getNamespace().equals(id)),"No native orb type for "+id);
  for(String id:List.of("hazennstuff","elemental_synergies")){
   h.assertTrue(ModList.get().isLoaded(id)&&BuiltInRegistries.ITEM.keySet().stream().anyMatch(k->k.getNamespace().equals(id)),"Equipment provider has no native items: "+id);
   h.assertTrue(CompatibilityIntegrationProfiles.has(id)&&MagicCompatibilityCatalog.installed().stream().anyMatch(e->e.modId().equals(id)&&e.has(MagicCompatibilityCatalog.Capability.EQUIPMENT))&&MagicCompatibilityCatalog.supportLevel(id)==MagicCompatibilityCatalog.SupportLevel.GUARDED_POLICY,"Equipment policy missing or overclaims adapter: "+id);
  }h.succeed();
 }
 @GameTest(template="empty") public static void retainExactContentEvidence(GameTestHelper h){
  sync(h);var rows=new ArrayList<Map<String,Object>>();for(var s:spells())rows.add(Map.of("spell",s.getSpellResource().toString(),"school",s.getSchoolType().getId().toString(),"min_level",s.getMinLevel(),"max_level",s.getMaxLevel()));h.assertTrue(!rows.isEmpty(),"No content evidence");
  var orbs=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).keySet().stream().filter(k->PROVIDERS.contains(k.getNamespace())).map(Object::toString).sorted().toList();
  var report=Map.of("spell_rows",rows,"orb_ids",orbs,"spells_by_namespace",IronSpellBridge.INSTANCE.spellsByNamespace(),"scope","Native registration, every-level import/loadout and synthetic mastery records. Native casting effects, rituals, conditional equipment bonuses and full client acceptance remain pending.");
  try{Files.writeString(Path.of("content-195-coverage.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(java.io.IOException e){throw new RuntimeException(e);}h.succeed();
 }
}
