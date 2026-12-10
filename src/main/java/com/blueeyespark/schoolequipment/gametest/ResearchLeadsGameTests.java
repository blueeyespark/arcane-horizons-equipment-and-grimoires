package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchLeadsGameTests {
   private static final UUID A=new UUID(81,1),B=new UUID(81,2),ZERO=new UUID(0,0);
   private static ResourceLocation id(int n){return new ResourceLocation("test","lead_"+n);}
   private static ResearchLeads.Definition definition(int n){return new ResearchLeads.Definition(id(n),"A new lead "+n,"Review related research before your next expedition.","practice",1,ResearchLeads.Destination.FIELD_NOTES);}
   private static Map<ResourceLocation,ResearchLeads.Definition> catalog(int size){Map<ResourceLocation,ResearchLeads.Definition> out=new HashMap<>();for(int i=0;i<size;i++)out.put(id(i),definition(i));return Map.copyOf(out);}
   private static ResearchContracts.Definition contract(String id){return new ResearchContracts.Definition(id,"Practice","Do practice",2,ResearchContracts.Objective.PRACTICE,"",1);}
   private static ResearchContracts.Row evidence(String id,boolean accepted,int progress,boolean available){return new ResearchContracts.Row(contract(id),accepted,progress,available);}
   private static List<ResearchContracts.Row> complete(){return List.of(evidence("practice",true,2,true));}
   private static ResearchLeads recorded(int count){var data=new ResearchLeads();data.discover(A,complete(),catalog(count),100);return data;}
   private static CompoundTag owner(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag row(CompoundTag root){return owner(root).getList("Leads",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag emptyOwner(UUID player){var owner=new CompoundTag();owner.putUUID("Player",player);owner.putInt("Revision",0);owner.put("Leads",new ListTag());return owner;}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid lead input accepted");}
   private static void preserved(GameTestHelper h,CompoundTag root){
      var before=root.copy();var data=ResearchLeads.load(root);
      h.assertTrue(data.readOnly()&&data.rows(A,catalog(1)).isEmpty()&&!data.discover(A,complete(),catalog(1),100).success()&&!data.change(A,0,ResearchLeads.Action.PIN,id(0)).success()&&data.save(new CompoundTag()).equals(before),"Invalid lead data was decoded or changed");
      root.putInt("CallerMutation",1);data.save(new CompoundTag()).putInt("OutputMutation",1);h.assertTrue(data.save(new CompoundTag()).equals(before),"Preserved lead root aliases caller state");
   }
   @GameTest(template="empty") public static void acceptedCurrentCompletedContractDiscoversOnlyActorOwnedLeads(GameTestHelper h){
      var data=new ResearchLeads();var result=data.discover(A,complete(),catalog(2),100);
      h.assertTrue(result.success()&&result.changed()&&data.revision(A)==2&&data.rows(A,catalog(2)).size()==2&&data.rows(B,catalog(2)).isEmpty()&&data.revision(B)==0,"Completed evidence did not remain actor-owned");
      var lead=data.rows(A,catalog(2)).get(0).lead();h.assertTrue(lead.discoveredAt()==100&&!lead.read()&&!lead.pinned()&&lead.definition().equals(definition(0)),"Discovery invented organized state or changed guidance");h.succeed();
   }
   @GameTest(template="empty") public static void incompleteUnacceptedPausedAndOvercountEvidenceCannotRevealLeads(GameTestHelper h){
      for(var row:List.of(evidence("practice",false,2,true),evidence("practice",true,1,true),evidence("practice",true,2,false),evidence("practice",true,3,true),evidence("other",true,2,true))){
         var data=new ResearchLeads();h.assertTrue(!data.discover(A,List.of(row),catalog(1),100).changed()&&data.rows(A,catalog(1)).isEmpty()&&!data.isDirty()&&data.save(new CompoundTag()).getList("Players",Tag.TAG_COMPOUND).isEmpty(),"Invalid contract evidence revealed a clue or allocated owner");
      }h.succeed();
   }
   @GameTest(template="empty") public static void duplicateDiscoveryIsReadOnlyAndDoesNotReplayHistoricalEvidence(GameTestHelper h){
      var data=recorded(1);var before=data.save(new CompoundTag());data.setDirty(false);var result=data.discover(A,complete(),catalog(1),200);
      h.assertTrue(result.success()&&!result.changed()&&data.revision(A)==1&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Repeated refresh changed frozen history or revisions");h.succeed();
   }
   @GameTest(template="empty") public static void changedAndRemovedCatalogRetainsOriginalGuidanceWithoutRegrant(GameTestHelper h){
      var data=recorded(1);var changed=new ResearchLeads.Definition(id(0),"Changed guidance","A different author note.","other",2,ResearchLeads.Destination.CONTRACTS);var current=Map.of(id(0),changed);
      h.assertTrue(!data.rows(A,current).get(0).available()&&data.rows(A,current).get(0).lead().definition().equals(definition(0))&&!data.discover(A,List.of(evidence("other",true,2,true)),current,200).changed()
         &&!data.rows(A,Map.of()).get(0).available()&&data.revision(A)==1,"Author reload overwrote or regranted a frozen clue");h.succeed();
   }
   @GameTest(template="empty") public static void leadDiscoveryOrderAndReturnedRowsAreStableAndImmutable(GameTestHelper h){
      var data=recorded(3);var rows=data.rows(A,catalog(3));h.assertTrue(rows.get(0).lead().definition().id().equals(id(0))&&rows.get(2).lead().definition().id().equals(id(2)),"Discovery order depends on input map");
      rejects(h,()->rows.clear());h.assertTrue(data.rows(A,catalog(3)).size()==3,"Returned row list aliases private storage");h.succeed();
   }
   @GameTest(template="empty") public static void readAndPinChangesRequireCurrentOwnerRevision(GameTestHelper h){
      var data=recorded(1);var before=data.save(new CompoundTag());
      h.assertTrue(!data.change(B,1,ResearchLeads.Action.MARK_READ,id(0)).success()&&!data.change(A,0,ResearchLeads.Action.MARK_READ,id(0)).success()&&!data.change(A,1,ResearchLeads.Action.PIN,id(9)).success()&&before.equals(data.save(new CompoundTag())),"Wrong owner/stale revision/unknown clue changed records");
      h.assertTrue(data.change(A,1,ResearchLeads.Action.MARK_READ,id(0)).changed()&&data.rows(A,catalog(1)).get(0).lead().read()&&!data.rows(A,catalog(1)).get(0).lead().pinned()&&data.revision(A)==2,"Mark-read did not preserve independent pin state");h.succeed();
   }
   @GameTest(template="empty") public static void idempotentLeadOrganizationDoesNotAdvanceRevisionOrDirtyData(GameTestHelper h){
      var data=recorded(1);data.change(A,1,ResearchLeads.Action.MARK_READ,id(0));data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(data.change(A,2,ResearchLeads.Action.MARK_READ,id(0)).success()&&!data.change(A,2,ResearchLeads.Action.MARK_READ,id(0)).changed()&&!data.change(A,2,ResearchLeads.Action.UNPIN,id(0)).changed()&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"No-op organization dirtied or advanced data");h.succeed();
   }
   @GameTest(template="empty") public static void eightPinLimitDoesNotEvictEarlierClues(GameTestHelper h){
      var data=recorded(9);for(int i=0;i<8;i++)h.assertTrue(data.change(A,data.revision(A),ResearchLeads.Action.PIN,id(i)).changed(),"Valid pin rejected");
      var before=data.save(new CompoundTag());h.assertTrue(!data.change(A,data.revision(A),ResearchLeads.Action.PIN,id(8)).success()&&before.equals(data.save(new CompoundTag()))&&data.rows(A,catalog(9)).stream().filter(r->r.lead().pinned()).count()==8,"Ninth pin evicted history or exceeded cap");
      data.change(A,data.revision(A),ResearchLeads.Action.UNPIN,id(0));h.assertTrue(data.change(A,data.revision(A),ResearchLeads.Action.PIN,id(8)).success(),"Unpin did not release capacity");h.succeed();
   }
   @GameTest(template="empty") public static void saveReloadRetainsFrozenEvidenceReadPinsAndRevision(GameTestHelper h){
      var data=recorded(2);data.change(A,2,ResearchLeads.Action.MARK_READ,id(0));data.change(A,3,ResearchLeads.Action.PIN,id(1));var saved=data.save(new CompoundTag());var loaded=ResearchLeads.load(saved);
      h.assertTrue(!loaded.readOnly()&&loaded.rows(A,catalog(2)).equals(data.rows(A,catalog(2)))&&loaded.revision(A)==4&&saved.equals(loaded.save(new CompoundTag())),"Normal reload lost original clue or organization history");row(saved).putString("Clue","Caller mutation");h.assertTrue(loaded.rows(A,catalog(2)).get(0).lead().definition().clue().equals(definition(0).clue()),"Loaded clue aliases caller compound");h.succeed();
   }
   @GameTest(template="empty") public static void rejectedDiscoveryInputsNeverAllocateOrChangeOwners(GameTestHelper h){
      var data=new ResearchLeads();var before=data.save(new CompoundTag());var tooMany=new ArrayList<ResearchContracts.Row>();for(int i=0;i<=ResearchContracts.MAX_ROWS;i++)tooMany.add(complete().get(0));
      h.assertTrue(!data.discover(null,complete(),catalog(1),100).success()&&!data.discover(ZERO,complete(),catalog(1),100).success()&&!data.discover(A,complete(),catalog(1),-1).success()&&!data.discover(A,tooMany,catalog(1),100).success()
         &&!data.discover(A,complete(),catalog(33),100).success()&&!data.discover(A,Arrays.asList((ResearchContracts.Row)null),catalog(1),100).success()&&before.equals(data.save(new CompoundTag()))&&!data.isDirty(),"Invalid discovery changed storage");h.succeed();
   }
   @GameTest(template="empty") public static void fullLeadCapacityRejectsWholeDiscoveryBatch(GameTestHelper h){
      var data=recorded(32);var before=data.save(new CompoundTag());var extra=definition(99);h.assertTrue(!data.discover(A,complete(),Map.of(extra.id(),extra),200).success()&&before.equals(data.save(new CompoundTag()))&&data.revision(A)==32,"Full history was evicted or partially updated");h.succeed();
   }
   @GameTest(template="empty") public static void fullOwnerRosterRejectsNewActorWithoutPartialMutation(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",1);var owners=new ListTag();for(int i=1;i<=2048;i++)owners.add(emptyOwner(new UUID(88,i)));root.put("Players",owners);var data=ResearchLeads.load(root);var before=data.save(new CompoundTag());
      h.assertTrue(!data.readOnly()&&!data.discover(A,complete(),catalog(1),100).success()&&before.equals(data.save(new CompoundTag()))&&!data.isDirty(),"Full owner roster allowed partial allocation");h.succeed();
   }
   @GameTest(template="empty") public static void maximumRevisionRejectsMutationsAndBatchOverflow(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());owner(root).putInt("Revision",Integer.MAX_VALUE);var data=ResearchLeads.load(root);var before=data.save(new CompoundTag());
      h.assertTrue(!data.change(A,Integer.MAX_VALUE,ResearchLeads.Action.PIN,id(0)).success()&&!data.discover(A,complete(),catalog(2),200).success()&&before.equals(data.save(new CompoundTag())),"Lead revision overflow committed changes");h.succeed();
   }
   @GameTest(template="empty") public static void futureAndUnknownLeadRootFieldsArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());root.putInt("Version",2);preserved(h,root);root=recorded(1).save(new CompoundTag());root.putString("Future","keep");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void wrongRootAndOwnerTypesArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());root.putString("Players","wrong");preserved(h,root);root=recorded(1).save(new CompoundTag());owner(root).putLong("Revision",1);preserved(h,root);root=recorded(1).save(new CompoundTag());owner(root).putString("Leads","wrong");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void duplicateOwnersZeroOwnerAndOversizedRosterArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).add(owner(root).copy());preserved(h,root);root=recorded(1).save(new CompoundTag());owner(root).putUUID("Player",ZERO);preserved(h,root);
      root=recorded(1).save(new CompoundTag());var owners=root.getList("Players",Tag.TAG_COMPOUND);while(owners.size()<=2048)owners.add(emptyOwner(new UUID(89,owners.size()+1)));preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void duplicateLeadsNoncanonicalIdsAndOversizedHistoryArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());owner(root).putInt("Revision",2);owner(root).getList("Leads",Tag.TAG_COMPOUND).add(row(root).copy());preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putString("Id","lead");preserved(h,root);
      root=recorded(1).save(new CompoundTag());owner(root).putInt("Revision",33);var leads=owner(root).getList("Leads",Tag.TAG_COMPOUND);while(leads.size()<33)leads.add(row(root).copy());preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void wrongBooleanUnsafeTextAndUnknownRowFieldsArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());row(root).putInt("Read",1);preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putByte("Pinned",(byte)2);preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putString("Clue","unsafe\nline");preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putString("Reward","not supported");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void invalidBoundsPinsAndRowDestinationsArePreserved(GameTestHelper h){
      var root=recorded(1).save(new CompoundTag());owner(root).putInt("Revision",0);preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putLong("DiscoveredAt",-1);preserved(h,root);root=recorded(1).save(new CompoundTag());row(root).putString("Destination","teleport");preserved(h,root);
      root=recorded(9).save(new CompoundTag());for(Tag raw:owner(root).getList("Leads",Tag.TAG_COMPOUND))((CompoundTag)raw).putBoolean("Pinned",true);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void leadDefinitionStrictPlainTextAndNoRewardSchema(GameTestHelper h){
      for(String title:List.of(""," padded","line\nbreak","color\u00a7a","hidden\u202Etext","x".repeat(65)))rejects(h,()->new ResearchLeads.Definition(id(0),title,"A clue.","practice",1,ResearchLeads.Destination.CONTRACTS));
      var root=recorded(1).save(new CompoundTag());h.assertTrue(root.getAllKeys().equals(Set.of("Version","Players"))&&row(root).getAllKeys().equals(Set.of("Id","Title","Clue","RequiresContract","DefinitionRevision","Destination","DiscoveredAt","Read","Pinned")),"Lead data invented currency, mastery or rewards");h.succeed();
   }
}
