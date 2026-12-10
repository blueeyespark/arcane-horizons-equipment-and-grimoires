package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeContainerTransactionGameTests {

 private static AbstractSpell spell(GameTestHelper h) {
  MinecraftForge.EVENT_BUS.post(new OnDatapackSyncEvent(h.getLevel().getServer().getPlayerList(),null));
  return SpellRegistry.REGISTRY.get().getValues().stream().filter(s->s.isEnabled()&&s.getSchoolType()!=null).findFirst().orElseThrow();
 }
 private static ItemStack target() { var s=new ItemStack(Items.PAPER,37);s.getOrCreateTag().putString("probe_unrelated","preserve me");return s; }
 private static void invalid(GameTestHelper h,Runnable r) {
  boolean rejected=false;try {r.run();}catch(IllegalArgumentException|IllegalStateException expected){rejected=true;}
  h.assertTrue(rejected,"Invalid writer operation accepted");
 }
 @GameTest(template="empty",timeoutTicks=400)
 public static void everyNativeLevelAndLockRoundTrips(GameTestHelper h) {
  spell(h);int checked=0;
  for(var s:SpellRegistry.REGISTRY.get().getValues()) {
   if(!s.isEnabled()||s.getSchoolType()==null)continue;
   for(int level=s.getMinLevel();level<=s.getMaxLevel();level++) {
    var dest=target();var before=dest.save(new CompoundTag());var w=NativeSpellContainers.writer(dest,10,true,true);
    h.assertTrue(w.add(s,level,9,true),"Native add rejected");h.assertTrue(before.equals(dest.save(new CompoundTag())),"Add mutated destination before commit");w.commit();
    var entries=IronSpellContainerAdapter.read(dest);var nativeSpell=ISpellContainer.get(dest).getSpellAtIndex(9);
    h.assertTrue(entries.size()==1&&entries.get(0).spellId().equals(s.getSpellResource())&&entries.get(0).schoolId().equals(s.getSchoolType().getId())&&entries.get(0).level()==level&&entries.get(0).locked(),"Reader lost exact identity, school, level or lock");
    h.assertTrue(nativeSpell.getSpell()==s&&nativeSpell.getLevel()==level&&nativeSpell.isLocked(),"Native slot did not match");
    h.assertTrue(dest.getCount()==37&&dest.getTag().getString("probe_unrelated").equals("preserve me")&&ISpellContainer.get(dest).getMaxSpellCount()==10,"Writer changed unrelated data/count/capacity");checked++;
   }
  }
  h.assertTrue(checked>100,"Native registry not exercised");h.succeed();
 }
 @GameTest(template="empty")
 public static void rejectedOrAbandonedWriterDoesNotChangeDestination(GameTestHelper h) {
  var s=spell(h);var dest=target();var before=dest.save(new CompoundTag());var w=NativeSpellContainers.writer(dest,10,true,true);
  h.assertTrue(w.add(s,s.getMinLevel(),0,false),"Seed add rejected");
  invalid(h,()->w.add(s,s.getMinLevel(),10,false));invalid(h,()->w.add(s,s.getMaxLevel()+1,0,false));
  h.assertTrue(before.equals(dest.save(new CompoundTag())),"Abandoned writer changed destination");h.succeed();
 }
 @GameTest(template="empty")
 public static void emptyCommitClearsNativeSlotsPreservingMetadata(GameTestHelper h) {
  var s=spell(h);var dest=target();var w=NativeSpellContainers.writer(dest,10,true,true);w.add(s,s.getMinLevel(),0,false);w.commit();
  NativeSpellContainers.writer(dest,10,true,true).commit();
  h.assertTrue(ISpellContainer.get(dest).getActiveSpellCount()==0&&IronSpellContainerAdapter.read(dest).isEmpty(),"Old slots survived empty commit");
  h.assertTrue(dest.getCount()==37&&dest.getTag().getString("probe_unrelated").equals("preserve me"),"Clear lost unrelated data");h.succeed();
 }
 @GameTest(template="empty")
 public static void committedWriterCannotBeReused(GameTestHelper h) {
  var s=spell(h);var dest=target();var w=NativeSpellContainers.writer(dest,10,true,true);w.add(s,s.getMinLevel(),0,false);w.commit();var before=dest.save(new CompoundTag());
  invalid(h,w::commit);invalid(h,()->w.add(s,s.getMinLevel(),1,false));
  h.assertTrue(before.equals(dest.save(new CompoundTag())),"Writer reuse changed destination");h.succeed();
 }
 @GameTest(template="empty")
 public static void staleWriterCannotOverwriteNewItemData(GameTestHelper h) {
  var s=spell(h);var dest=target();var w=NativeSpellContainers.writer(dest,10,true,true);w.add(s,s.getMinLevel(),0,false);
  dest.getOrCreateTag().putString("arrived_after_staging","keep this");var before=dest.save(new CompoundTag());
  invalid(h,w::commit);
  h.assertTrue(before.equals(dest.save(new CompoundTag()))&&(ISpellContainer.get(dest)==null||ISpellContainer.get(dest).getActiveSpellCount()==0),"Stale commit overwrote newer item data");h.succeed();
 }

}
