package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions;
import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbDefinitions;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

/** Exact installed 1.0.4 registrations, not an author-page spell-count assertion. */
@GameTestHolder("school_equipment_oqs") @PrefixGameTestTemplate(false)
public final class OrderQuarterContentGameTests {
 @GameTest(template="empty") public static void everyEnabledTemporalSpellImportsExactTier(GameTestHelper h) {
  int checked=0;
  for(var spell:SpellRegistry.REGISTRY.get().getValues()) {
   if(!spell.getSpellResource().getNamespace().equals("order_quarter_spell")||!spell.isEnabled())continue;
   var source=new ItemStack(Items.PAPER);
   var nativeContainer=ISpellContainer.create(1,false,false).mutableCopy();
   nativeContainer.addSpellAtIndex(spell,spell.getMaxLevel(),0,false);ISpellContainer.set(source,nativeContainer.toImmutable());
   var before=source.save(new CompoundTag());
   var imported=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
   h.assertTrue(imported.discovered()==1&&imported.spellsRead()==1&&imported.insight()==0
    &&GrimoireData.spellLevel(imported.result(),GrimoireCatalog.schoolId(spell),spell.getSpellResource())==spell.getMaxLevel()
    &&before.equals(source.save(new CompoundTag())),"Temporal source import lost tier, paid rewards or changed source: "+spell.getSpellId());
   checked++;
  }
  h.assertTrue(checked>0,"Order Quarter spells absent: fixture did not load addon");h.succeed();
 }
 @GameTest(template="empty") public static void temporalSchoolIsDiscoveredWithoutHardcodedList(GameTestHelper h) {
  var snapshot=NativeSchoolDefinitions.snapshot(h.getLevel().registryAccess());
  h.assertTrue(snapshot.definitions().stream().anyMatch(d->d.registeredId().getNamespace().equals("order_quarter_spell")),"Temporal school omitted from dynamic catalog");h.succeed();
 }
 @GameTest(template="empty") public static void temporalOrbRetainsNativeAttribute(GameTestHelper h) {
  var snapshot=NativeOrbDefinitions.snapshot(h.getLevel().registryAccess());
  var id=new net.minecraft.resources.ResourceLocation("order_quarter_spell","order_quarter_power");
  h.assertTrue(!snapshot.rejected().contains(id)&&snapshot.definitions().stream().anyMatch(d->d.id().equals(id)
   &&d.attribute().getNamespace().equals("order_quarter_spell")&&d.amount()>0),"Temporal upgrade orb missing or lost native power attribute");h.succeed();
 }
}
