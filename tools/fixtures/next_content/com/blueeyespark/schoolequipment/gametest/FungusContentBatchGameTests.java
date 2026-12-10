package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("school_equipment_fungusbatch") @PrefixGameTestTemplate(false)
public final class FungusContentBatchGameTests {
 @GameTest(template="empty") public static void everyFungusSpellKeepsExactTierAndSaveData(GameTestHelper h) {
  int count=0;
  for(var spell:SpellRegistry.REGISTRY.get().getValues()){
   if(!spell.getSpellResource().getNamespace().equals("ff_fungus")||!spell.isEnabled())continue;
   ItemStack source=new ItemStack(Items.PAPER);var writer=NativeSpellContainers.writer(source,1,false,false);
   writer.add(spell,spell.getMaxLevel(),0,false);writer.commit();var before=source.save(new CompoundTag());
   var result=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
   var saved=ItemStack.of(result.result().save(new CompoundTag()));
   h.assertTrue(result.discovered()==1&&result.spellsRead()==1&&result.insight()==0
    &&GrimoireData.spellLevel(saved,GrimoireCatalog.schoolId(spell),spell.getSpellResource())==spell.getMaxLevel()
    &&before.equals(source.save(new CompoundTag())),"Fungus spell import/persistence changed native tier or source: "+spell.getSpellId());count++;
  }
  h.assertTrue(count>0,"Fungus addon did not register enabled spells");h.succeed();
 }
 @GameTest(template="empty") public static void fungusSchoolAndSourceBookUseNativeData(GameTestHelper h) {
  h.assertTrue(NativeSchoolDefinitions.snapshot(h.getLevel().registryAccess()).definitions().stream().anyMatch(d->d.registeredId().getNamespace().equals("ff_fungus")),"Fungus school omitted");
  var item=ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("ff_fungus","fungus_spell_book"));
  h.assertTrue(item!=null&&item!=Items.AIR,"Fungus source book absent");
  var source=item.getDefaultInstance();var before=source.save(new CompoundTag());var decoded=IronSpellContainerAdapter.read(source);
  var imported=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
  h.assertTrue(imported.spellsRead()==decoded.size()&&imported.insight()==0&&before.equals(source.save(new CompoundTag())),"Source book fabricated catalog entries or changed payload");h.succeed();
 }
}
