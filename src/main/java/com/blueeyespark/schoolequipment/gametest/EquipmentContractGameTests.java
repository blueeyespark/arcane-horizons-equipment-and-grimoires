package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.common.util.FakePlayer;
import top.theillusivec4.curios.api.CuriosApi;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class EquipmentContractGameTests {
   private static final String KEY="school_equipment_complements:equipment_study";
   private static FakePlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"EquipmentTest"));}
   private static int count(GameTestHelper h,FakePlayer p){return ResearchContracts.get(h.getLevel()).rows(p.getUUID()).stream().filter(r->r.id().equals(KEY)).findFirst().orElseThrow().progress();}
   private static void accept(GameTestHelper h,FakePlayer p){ResearchContracts.get(h.getLevel()).accept(p.getUUID(),KEY,h.getLevel().getGameTime());}
   @GameTest(template="empty") public static void inventoryAndHandItemsNeverCountAsWornEquipment(GameTestHelper h){
      var p=player(h);accept(h,p);p.getInventory().setItem(0,new ItemStack(Items.DIAMOND_HELMET));p.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.IRON_BOOTS));
      ContractEquipmentEvents.observe(p);h.assertTrue(count(h,p)==0,"Hand/offhand/inventory decoy counted as worn");h.succeed();
   }
   @GameTest(template="empty") public static void actualArmorCountsOnceDespiteRepeatedScansAndReequip(GameTestHelper h){
      var p=player(h);accept(h,p);p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));
      ContractEquipmentEvents.observe(p);ContractEquipmentEvents.observe(p);p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);ContractEquipmentEvents.observe(p);
      p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));ContractEquipmentEvents.observe(p);
      h.assertTrue(count(h,p)==1,"Repeat/re-equip inflated distinct equipment progress");h.succeed();
   }
   @GameTest(template="empty") public static void equipmentObservationIsCumulativeNotSimultaneous(GameTestHelper h){
      var p=player(h);accept(h,p);
      for(var item:List.of(Items.IRON_HELMET,Items.GOLDEN_HELMET,Items.DIAMOND_HELMET)){p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(item));ContractEquipmentEvents.observe(p);}
      h.assertTrue(count(h,p)==3 && p.getItemBySlot(EquipmentSlot.CHEST).isEmpty(),"Distinct sequential observations failed or required simultaneous gear");h.succeed();
   }
   @GameTest(template="empty") public static void cosmeticCuriosAreExcludedButFunctionalCuriosCount(GameTestHelper h){
      var p=player(h);accept(h,p);var slots=CuriosApi.getCuriosInventory(p).resolve().orElseThrow().getStacksHandler("spellbook").orElseThrow();
      var stack=new ItemStack(com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get());slots.getCosmeticStacks().setStackInSlot(0,stack.copy());
      ContractEquipmentEvents.observe(p);h.assertTrue(count(h,p)==0,"Cosmetic Curio counted");slots.getStacks().setStackInSlot(0,stack.copy());
      ContractEquipmentEvents.observe(p);h.assertTrue(count(h,p)==1,"Functional Curio did not count");h.succeed();
   }
   @GameTest(template="empty") public static void observationsBeforeAcceptanceAreNotReplayed(GameTestHelper h){
      var p=player(h);p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));ContractEquipmentEvents.observe(p);
      p.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);accept(h,p);ContractEquipmentEvents.observe(p);
      h.assertTrue(count(h,p)==0,"Pre-acceptance gear was replayed");h.succeed();
   }
   @GameTest(template="empty") public static void equipmentDeduplicationSurvivesStorageReload(GameTestHelper h){
      var p=player(h);accept(h,p);p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));ContractEquipmentEvents.observe(p);
      var data=ResearchContracts.load(ResearchContracts.get(h.getLevel()).save(new CompoundTag()));
      data.observe(p.getUUID(),ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","minecraft:diamond_helmet",1,h.getLevel().getGameTime());
      h.assertTrue(data.rows(p.getUUID()).stream().filter(r->r.id().equals(KEY)).findFirst().orElseThrow().progress()==1,"Reload lost distinct gear evidence");h.succeed();
   }
   @GameTest(template="empty") public static void exactEquipmentFilterRejectsWrongTypesAndImpossibleTargets(GameTestHelper h){
      boolean rejected=false;try{new ResearchContracts.Definition("test:gear","Gear","Wear",2,ResearchContracts.Objective.WORN_EQUIPMENT,"minecraft:diamond_helmet",1);}catch(IllegalArgumentException expected){rejected=true;}
      var d=new ResearchContracts.Definition("test:gear","Gear","Wear",1,ResearchContracts.Objective.WORN_EQUIPMENT,"minecraft:diamond_helmet",1);
      var data=new ResearchContracts();var owner=UUID.randomUUID();var catalog=Map.of(d.id(),d);data.accept(owner,d.id(),0,catalog);
      data.observe(owner,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","minecraft:iron_helmet",1,1,catalog);
      h.assertTrue(rejected && data.rows(owner,catalog).get(0).progress()==0,"Invalid exact-subject equipment rule counted");h.succeed();
   }
   @GameTest(template="empty") public static void plainAcquisitionAndBulkClaimsDoNotCountAsWorn(GameTestHelper h){
      var data=new ResearchContracts();var owner=UUID.randomUUID();data.accept(owner,KEY,0);
      data.observe(owner,ResearchLedger.Domain.ACQUISITION,"worn_equipment_observed","minecraft:diamond_helmet",1,1);
      data.observe(owner,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","minecraft:diamond_helmet",64,2);
      h.assertTrue(data.rows(owner).stream().filter(r->r.id().equals(KEY)).findFirst().orElseThrow().progress()==0,"Acquisition/bulk claims counted as actual worn evidence");h.succeed();
   }
   @GameTest(template="empty") public static void noObservationIsRequestedForCompletedPausedOrUnacceptedRules(GameTestHelper h){
      var data=new ResearchContracts();var owner=UUID.randomUUID();var d=new ResearchContracts.Definition("test:gear","Gear","Wear",1,ResearchContracts.Objective.WORN_EQUIPMENT,"",1);var catalog=Map.of(d.id(),d);
      h.assertTrue(!data.needsWornObservation(owner,null,0,catalog),"Unaccepted rule requested scan");data.accept(owner,d.id(),0,catalog);
      h.assertTrue(!data.needsWornObservation(owner,null,1,Map.of()),"Missing rule requested scan");
      data.observe(owner,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","minecraft:diamond_helmet",1,1,catalog);
      h.assertTrue(!data.needsWornObservation(owner,null,2,catalog),"Complete rule requested scan");h.succeed();
   }
   @GameTest(template="empty") public static void oversizedOwnedStacksCannotProduceNegativePlanningTotals(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.STONE,Integer.MAX_VALUE));p.getInventory().setItem(1,new ItemStack(Items.STONE,20));
      h.assertTrue(GrimoireBuildPlans.owned(p).get(ResourceLocation.tryParse("minecraft:stone"))==Integer.MAX_VALUE,"Owned count overflowed");h.succeed();
   }
   @GameTest(template="empty") public static void deadPlayerEquipmentIsNotObserved(GameTestHelper h){
      var p=player(h);accept(h,p);p.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));p.setHealth(0);
      ContractEquipmentEvents.observe(p);h.assertTrue(count(h,p)==0,"Dead player gear counted as active worn evidence");h.succeed();
   }
   @GameTest(template="empty") public static void versionTwoContractsMigrateWithoutResettingProgress(GameTestHelper h){
      var data=new ResearchContracts();var owner=UUID.randomUUID();data.accept(owner,"practice",0);
      data.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,1);var saved=data.save(new CompoundTag());saved.putInt("Version",2);
      var entry=saved.getList("Players",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0).getList("Contracts",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0);
      entry.remove("Equipment");entry.remove("TickSubjects");entry.remove("LastGain");
      var restored=ResearchContracts.load(saved);restored.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,1);
      var row=restored.rows(owner).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow();
      h.assertTrue(row.progress()==1 && row.available() && row.evidence().gain()==0 && restored.save(new CompoundTag()).getInt("Version")==8,
         "Version-2 migration lost progress, invented a receipt or repeated an old cast");h.succeed();
   }
}
