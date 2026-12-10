package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_iron34") @PrefixGameTestTemplate(false)
public final class HistoricalFullModGameTests {
 @GameTest(template="empty") public static void nativeBerezkaResourceFactories(GameTestHelper h) { NativeBerezkaWorldgenChecks.nativeResourceLocationSemantics(h); }
 @GameTest(template="empty") public static void nativeBerezkaPoolAvailability(GameTestHelper h) { NativeBerezkaWorldgenChecks.actualNativePools(h); }
 @GameTest(template="empty") public static void nativeBerezkaResourceBoundary(GameTestHelper h) { NativeBerezkaWorldgenChecks.reviewedBoundary(h); }
 @GameTest(template="empty") public static void nativeWorkstationCallbacksPreserveBothOrders(GameTestHelper h) { NativeWorkstationChecks.originalForgeCallbackBothOrders(h); }
 @GameTest(template="empty") public static void nativeWorkstationJobsAndTickets(GameTestHelper h) { NativeWorkstationChecks.jobsTicketsRestockingAndRemoval(h); }
 @GameTest(template="empty") public static void nativeInkPropertiesAndLazyFluidRemainExact(GameTestHelper h) { NativeAddonApiChecks.nativeInkPropertiesAndLazyFluidRemainExact(h); }
 @GameTest(template="empty") public static void nativeParticlesAndLiveSummonOwners(GameTestHelper h) { NativeAddonApiChecks.nativeParticlesAndLiveSummonOwners(h); }
 @GameTest(template="empty") public static void everyNativeInvestmentIsReadWithoutMutation(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeUpgradeStateChecks.everyNativeInvestmentIsReadWithoutMutation(h); }
 @GameTest(template="empty") public static void malformedInvestmentNeverBecomesFresh(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeUpgradeStateChecks.malformedInvestmentNeverBecomesFresh(h); }
 @GameTest(template="empty") public static void historicalDataSurvivesModernInspectionAndDowngradeIsExplicit(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeUpgradeStateChecks.historicalDataSurvivesModernInspectionAndDowngradeIsExplicit(h); }
 @GameTest(template="empty") public static void liveRegistryIsAuthoritativeInsteadOfGlobalCache(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeUpgradeStateChecks.liveRegistryIsAuthoritativeInsteadOfGlobalCache(h); }
 @GameTest(template="empty") public static void bookKeepsSlotsAndProperties(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeEquipmentChecks.bookKeepsSlotsAndProperties(h); }
 @GameTest(template="empty") public static void bonusesStayInNativeSpellbookSlot(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeEquipmentChecks.bonusesStayInNativeSpellbookSlot(h); }
 @GameTest(template="empty") public static void armorKeepsNativeMaterialAndContainer(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeEquipmentChecks.armorKeepsNativeMaterialAndContainer(h); }
 @GameTest(template="empty") public static void addonOverridesStayAuthoritative(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeSpellLearningChecks.addonOverridesStayAuthoritative(h); }
 @GameTest(template="empty") public static void unavailableAddonRecordsSurviveRefresh(GameTestHelper h) { GrimoirePersistenceChecks.unavailableAddonRecordsSurviveRefresh(h); }
 @GameTest(template="empty") public static void brokenRequirementsCannotGrantAccess(GameTestHelper h) { com.blueeyespark.schoolequipment.gametest.NativeSpellLearningChecks.brokenRequirementsCannotGrantAccess(h); }
 @GameTest(template="empty") public static void portableWriter(GameTestHelper h){PortableUpgradeOperationsChecks.everyRegisteredOrbUsesNativeWriter(h);}
 @GameTest(template="empty") public static void portableAnvil(GameTestHelper h){PortableUpgradeOperationsChecks.realAnvilRetainsInvestment(h);}
 @GameTest(template="empty") public static void portableCommission(GameTestHelper h){PortableUpgradeOperationsChecks.commissionAndInvalidWritesAreAtomic(h);}
 @GameTest(template="empty") public static void portableAttributes(GameTestHelper h){PortableUpgradeOperationsChecks.nativeAttributesUseEffectiveCapsWithoutRewritingInvestment(h);}
 public HistoricalFullModGameTests() {}
 @GameTest(template="empty") public static void nativeSchoolDefinitions(GameTestHelper h) {
  com.blueeyespark.schoolequipment.gametest.NativeSchoolDefinitionChecks.registeredSchoolsRemainExact(h);
 }
 @GameTest(template="empty") public static void nativeSchoolAliasesAndUnknowns(GameTestHelper h) {
  com.blueeyespark.schoolequipment.gametest.NativeSchoolDefinitionChecks.nativeNamesAliasesAndUnavailableFieldsStayExplicit(h);
 }
 @GameTest(template="empty") public static void exactLegacyModifiersAreDetached(GameTestHelper h) {
  spell(h);var registry=io.redspace.ironsspellbooks.item.armor.UpgradeType.UPGRADE_REGISTRY;
  var snapshot=NativeOrbDefinitions.snapshot(h.getLevel().registryAccess());
  h.assertTrue(snapshot.rejected().isEmpty()&&snapshot.definitions().size()==registry.size()&&registry.size()>10,"Legacy modifier census incomplete");
  for(var entry:snapshot.definitions()) {
   var type=registry.get(entry.id());
   h.assertTrue(type!=null&&entry.amount()==(double)type.getAmountPerUpgrade()&&entry.operation()==type.getOperation()
    &&entry.attribute().equals(net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getKey(type.getAttribute())),"Legacy modifier changed");
  }
  boolean immutable=false;try{snapshot.definitions().clear();}catch(UnsupportedOperationException expected){immutable=true;}
  h.assertTrue(immutable,"Legacy metadata exposed mutable evidence");h.succeed();
 }
 @GameTest(template="empty") public static void mismatchedLegacyIdentityIsRejected(GameTestHelper h) {
  spell(h);var registry=io.redspace.ironsspellbooks.item.armor.UpgradeType.UPGRADE_REGISTRY;
  var before=new java.util.HashMap<>(registry);
  var alien=new net.minecraft.resources.ResourceLocation("ah_legacy_probe","mismatched_identity");
  try {
   registry.put(alien,registry.values().iterator().next());
   var snapshot=NativeOrbDefinitions.snapshot(h.getLevel().registryAccess());
   h.assertTrue(snapshot.rejected().equals(java.util.Set.of(alien))&&snapshot.definitions().size()==before.size(),"Mismatched identity was invented or hid valid legacy definitions");
   h.assertTrue(registry.size()==before.size()+1,"Inspection modified legacy registry");
  } finally {registry.clear();registry.putAll(before);}
  h.succeed();
 }
 @GameTest(template="empty")
 public static void installedLegacyEvidencePreservesEveryNativeOrb(GameTestHelper h) {
  spell(h);int checked=0;
  for(var entry:io.redspace.ironsspellbooks.item.armor.UpgradeType.UPGRADE_REGISTRY.entrySet()) {
   var stack=new ItemStack(Items.DIAMOND_HELMET);
   var data=io.redspace.ironsspellbooks.capabilities.magic.UpgradeData.getUpgradeData(stack);
   data.addUpgrade(stack,entry.getValue(),"head");
   data=io.redspace.ironsspellbooks.capabilities.magic.UpgradeData.getUpgradeData(stack);
   data.addUpgrade(stack,entry.getValue(),"head");
   var before=stack.save(new CompoundTag());
   var result=NativeUpgradeEntries.read(io.redspace.ironsspellbooks.capabilities.magic.UpgradeData.getUpgradeData(stack),h.getLevel().registryAccess());
   h.assertTrue(result.size()==1&&result.get(0).id().equals(entry.getKey())&&result.get(0).count()==2,"Legacy native installed count/identity changed");
   h.assertTrue(before.equals(stack.save(new CompoundTag())),"Inspection changed legacy item data");
   boolean immutable=false;try{result.clear();}catch(UnsupportedOperationException expected){immutable=true;}
   h.assertTrue(immutable,"Legacy evidence exposed mutable map");checked++;
  }
  h.assertTrue(checked>10,"Legacy installed orb registry not exercised");h.succeed();
 }
 @GameTest(template="empty")
 public static void emptyAndForeignLegacyDataAreDistinguished(GameTestHelper h) {
  var data=io.redspace.ironsspellbooks.capabilities.magic.UpgradeData.getUpgradeData(new ItemStack(Items.STICK));
  h.assertTrue(NativeUpgradeEntries.read(data,null).isEmpty(),"Empty legacy upgrade evidence changed");
  boolean rejected=false;try{NativeUpgradeEntries.read(new Object(),null);}catch(IllegalArgumentException expected){rejected=true;}
  h.assertTrue(rejected,"Foreign data silently treated as empty native investment");h.succeed();
 }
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

 @GameTest(template="empty")
 public static void everyLegacyOrbIdentityIsDiscovered(GameTestHelper h) {
  spell(h);
  var nativeIds=io.redspace.ironsspellbooks.item.armor.UpgradeType.UPGRADE_REGISTRY.keySet();
  h.assertTrue(nativeIds.size()>10&&!NativeOrbCatalog.usesDatapackRegistry(),"Historical native registry not exercised");
  h.assertTrue(NativeOrbCatalog.ids(h.getLevel().registryAccess()).equals(nativeIds),"Legacy orb discovery lost native identities");
  h.succeed();
 }
 @GameTest(template="empty")
 public static void legacyOrbSnapshotsCannotChangeNativeRegistrations(GameTestHelper h) {
  spell(h);
  var nativeIds=io.redspace.ironsspellbooks.item.armor.UpgradeType.UPGRADE_REGISTRY.keySet();
  var before=java.util.Set.copyOf(nativeIds);boolean immutable=false;
  try {NativeOrbCatalog.ids(null).clear();}catch(UnsupportedOperationException expected){immutable=true;}
  h.assertTrue(immutable&&before.equals(nativeIds)&&NativeOrbCatalog.modernRegistry(h.getLevel().registryAccess()).isEmpty(),"Legacy discovery altered registrations or invented a datapack registry");
  h.succeed();
 }

   @GameTest(template="empty") public static void workshop228EveryStationOpensAndRevokes(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.everyStationOpensAndRevokes(h);}
   @GameTest(template="empty") public static void workshop228RegistryEnchantmentsSurviveRecovery(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.registryEnchantmentsSurviveRecovery(h);}
   @GameTest(template="empty") public static void workshop228EnchantingChargesNativeFuelAndXp(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.enchantingChargesNativeFuelAndXp(h);}
   @GameTest(template="empty") public static void workshop228CookingTypesRemainDistinct(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.cookingTypesRemainDistinct(h);}
   @GameTest(template="empty") public static void workshop228ProcessingSaveReloadIsExact(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.processingSaveReloadIsExact(h);}
   @GameTest(template="empty") public static void workshop228BrewingUsesNativeRecipesAndFuel(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.brewingUsesNativeRecipesAndFuel(h);}
   @GameTest(template="empty") public static void workshop228CampfireAndComposterProduceRealOutputs(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.campfireAndComposterProduceRealOutputs(h);}
   @GameTest(template="empty") public static void workshop228UnsafeProcessDataRemainsReadOnly(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.unsafeProcessDataRemainsReadOnly(h);}
   @GameTest(template="empty") public static void workshop228NativeMapAndBannerInputsRecover(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.nativeMapAndBannerInputsRecover(h);}
   @GameTest(template="empty") public static void workshop228NativeAutofillAndHotbarCannotInsertUnsafeData(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.nativeAutofillAndHotbarCannotInsertUnsafeData(h);}
   @GameTest(template="empty") public static void workshop228RecoveryNeverClampsStoredEnchantmentLevels(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.recoveryNeverClampsStoredEnchantmentLevels(h);}
   @GameTest(template="empty") public static void workshop228WorkstationXpUsesNativeMendingPickup(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.workstationXpUsesNativeMendingPickup(h);}
}
