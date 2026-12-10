package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;

/** Native and metadata containers used by optional spellbook/page providers. */
public final class AddonAbsorptionChecks {
 private AddonAbsorptionChecks() {}
 private static ItemStack pages(int... levels) {
  ItemStack source=new ItemStack(Items.PAPER);ListTag list=new ListTag();
  for(int level:levels){CompoundTag page=new CompoundTag();page.putString("spell_id",SpellRegistry.FIREBOLT_SPELL.get().getSpellId());page.putInt("level",level);list.add(page);}
  source.getOrCreateTag().put("inscriptions",list);return source;
 }
 public static void strongestTierSurvivesEitherOrder(GameTestHelper h) {
  var spell=SpellRegistry.FIREBOLT_SPELL.get();
  for(var source:new ItemStack[]{pages(1,3,2,3),pages(3,2,1)}){
   var before=source.save(new CompoundTag());var decoded=IronSpellContainerAdapter.read(source);
   h.assertTrue(decoded.size()==1&&decoded.get(0).level()==3,"Provider page order hid the strongest inscription");
   var imported=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
   h.assertTrue(imported.spellsRead()==1&&imported.discovered()==1&&imported.insight()==0
    &&GrimoireData.spellLevel(imported.result(),GrimoireCatalog.schoolId(spell),spell.getSpellResource())==3
    &&before.equals(source.save(new CompoundTag())),"Import duplicated rewards, lost tier or mutated source");
  }h.succeed();
 }
 public static void nativeContainerOverridesAuxiliaryMetadata(GameTestHelper h) {
  ItemStack source=pages(5);var spell=SpellRegistry.FIREBOLT_SPELL.get();
  var container=ISpellContainer.create(1,false,false).mutableCopy();container.addSpellAtIndex(spell,2,0,false);ISpellContainer.set(source,container.toImmutable());
  var decoded=IronSpellContainerAdapter.read(source);
  h.assertTrue(decoded.size()==1&&decoded.get(0).level()==2,"Auxiliary metadata overrode real native tier");
  ISpellContainer.set(source,ISpellContainer.create(1,false,false));
  h.assertTrue(IronSpellContainerAdapter.read(source).isEmpty(),"Empty native source manufactured metadata inscriptions");h.succeed();
 }
 public static void removedProviderIdNeverResolvesAsSentinel(GameTestHelper h) {
  var source=pages(1);source.getOrCreateTag().getList("inscriptions",Tag.TAG_COMPOUND).getCompound(0).putString("spell_id","missing_addon:removed_spell");
  var before=source.save(new CompoundTag());
  h.assertTrue(IronSpellContainerAdapter.read(source).isEmpty()&&before.equals(source.save(new CompoundTag())),"Removed addon ID became a native sentinel or mutated payload");h.succeed();
 }
}
