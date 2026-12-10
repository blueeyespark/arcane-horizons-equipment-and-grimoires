package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class FieldStorageSafetyGameTests {
    private static CompoundTag participant(UUID player, int amount) {
        var tag=new CompoundTag();tag.putUUID("Player",player);tag.putInt("Amount",amount);return tag;
    }
    private static CompoundTag site() {
        var s=new CompoundTag();s.putUUID("Id",UUID.randomUUID());s.putString("Definition","school_equipment_complements:survey");
        s.putString("Objective","SURVEY");s.putString("Status","ACTIVE");s.putString("School","irons_spellbooks:fire");
        s.putString("Dimension","minecraft:overworld");s.putLong("Position",0);s.putLong("Created",10);s.putLong("Expires",0);
        s.putInt("Stage",0);s.putInt("Required",10);s.putInt("Progress",0);s.put("Contributions",new ListTag());s.put("RewardedPlayers",new ListTag());return s;
    }
    private static CompoundTag root(CompoundTag... entries) {
        var root=new CompoundTag();root.putInt("DataVersion",1);var list=new ListTag();for(var s:entries)list.add(s);root.put("Sites",list);return root;
    }
    private static void preserved(GameTestHelper h,CompoundTag root) {
        var before=root.copy();var data=FieldResearchSavedData.load(root);
        h.assertTrue(data.readOnly() && !data.canCreate() && data.remainingCapacity()==0 && data.sites().isEmpty(),"Unsafe storage exposed interpreted records");
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Unsafe storage was truncated or rewritten");
        root.putString("LaterMutation","must not alter retained root");
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Preservation retained caller-owned mutable root");
        var returned=data.save(new CompoundTag());returned.putString("ReturnedMutation","must not alter retained root");
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Preserved save leaked mutable internal root");
    }
    @GameTest(template="empty") public static void futureVersionRetainsUnknownFields(GameTestHelper h){var r=root(site());r.putInt("DataVersion",FieldResearchSavedData.DATA_VERSION+1);r.putString("FutureReceipts","unknown payload");preserved(h,r);h.succeed();}
    @GameTest(template="empty") public static void malformedAndNegativeVersionFailClosed(GameTestHelper h){var r=root();r.putString("DataVersion","1");preserved(h,r);r=root();r.putInt("DataVersion",-1);preserved(h,r);h.succeed();}
    @GameTest(template="empty") public static void malformedSitesContainerIsPreserved(GameTestHelper h){var r=root();r.putString("Sites","not a list");preserved(h,r);var list=new ListTag();list.add(StringTag.valueOf("not a site"));r=root();r.put("Sites",list);preserved(h,r);h.succeed();}
    @GameTest(template="empty") public static void duplicateSiteDoesNotOverwriteRewardReceipts(GameTestHelper h){var s=site();var other=s.copy();var receipts=new ListTag();receipts.add(participant(UUID.randomUUID(),1));s.put("RewardedPlayers",receipts);preserved(h,root(s,other));h.succeed();}
    @GameTest(template="empty") public static void oversizedSiteListIsNotTruncated(GameTestHelper h){var r=root();var list=new ListTag();for(int i=0;i<=FieldResearchSavedData.MAX_SITES;i++)list.add(site());r.put("Sites",list);preserved(h,r);h.succeed();}
    @GameTest(template="empty") public static void malformedLaterSiteDoesNotDiscardEarlierRecords(GameTestHelper h){var broken=site();broken.remove("Id");preserved(h,root(site(),broken));h.succeed();}
    @GameTest(template="empty") public static void unknownStatusNeverBecomesActive(GameTestHelper h){var s=site();s.putString("Status","FUTURE_COMPLETED");preserved(h,root(s));h.succeed();}
    @GameTest(template="empty") public static void unknownObjectiveNeverBecomesSurvey(GameTestHelper h){var s=site();s.putString("Objective","FUTURE_TRIAL");preserved(h,root(s));h.succeed();}
    @GameTest(template="empty") public static void invalidSiteIdentifiersRetainRoot(GameTestHelper h){for(String key:java.util.List.of("School","Dimension","Definition")){var s=site();s.putString(key,"INVALID ID");preserved(h,root(s));}h.succeed();}
    @GameTest(template="empty") public static void wrongScalarTypesAreNotReadAsZero(GameTestHelper h){for(String key:java.util.List.of("Position","Created","Expires","Stage","Required","Progress")){var s=site();s.putString(key,"0");preserved(h,root(s));}h.succeed();}
    @GameTest(template="empty") public static void invalidProgressAndTimesRetainRoot(GameTestHelper h){for(String key:java.util.List.of("Stage","Required","Progress")){var s=site();s.putInt(key,-1);preserved(h,root(s));}var s=site();s.putInt("Progress",11);preserved(h,root(s));for(String key:java.util.List.of("Created","Expires")){s=site();s.putLong(key,-1);preserved(h,root(s));}h.succeed();}
    @GameTest(template="empty") public static void malformedParticipantAndReceiptListsRetainRoot(GameTestHelper h){for(String key:java.util.List.of("Contributions","RewardedPlayers")){var s=site();s.putString(key,"wrong type");preserved(h,root(s));var list=new ListTag();list.add(new CompoundTag());s=site();s.put(key,list);preserved(h,root(s));}h.succeed();}
    @GameTest(template="empty") public static void nonpositiveOrWrongTypedContributionRetainsRoot(GameTestHelper h){for(int amount:new int[]{0,-1}){var s=site();var list=new ListTag();list.add(participant(UUID.randomUUID(),amount));s.put("Contributions",list);preserved(h,root(s));}var entry=participant(UUID.randomUUID(),1);entry.putString("Amount","1");var list=new ListTag();list.add(entry);var s=site();s.put("Contributions",list);preserved(h,root(s));h.succeed();}
    @GameTest(template="empty") public static void oversizedContributorAndReceiptListsRetainRoot(GameTestHelper h){for(String key:java.util.List.of("Contributions","RewardedPlayers")){var list=new ListTag();for(int i=0;i<2049;i++)list.add(participant(UUID.randomUUID(),1));var s=site();s.put(key,list);preserved(h,root(s));}h.succeed();}
    @GameTest(template="empty") public static void normalRoundTripRetainsProgressAndPaidReceipt(GameTestHelper h){var player=UUID.randomUUID();var s=site();s.putString("Status","COMPLETED");s.putInt("Progress",10);var contributors=new ListTag();contributors.add(participant(player,2));s.put("Contributions",contributors);var paid=new ListTag();paid.add(participant(player,1));s.put("RewardedPlayers",paid);var data=FieldResearchSavedData.load(root(s));var restored=FieldResearchSavedData.load(data.save(new CompoundTag()));var result=restored.site(s.getUUID("Id")).orElseThrow();h.assertTrue(!restored.readOnly() && result.currentProgress()==10 && result.contributions().get(player)==2 && result.rewardedPlayers().contains(player),"Historical admin completion or receipt was lost");h.succeed();}
    @GameTest(template="empty") public static void legacyMissingVersionDefinitionAndEmptyListsMigrate(GameTestHelper h){var s=site();s.remove("Definition");s.remove("Contributions");s.remove("RewardedPlayers");var r=root(s);r.remove("DataVersion");var data=FieldResearchSavedData.load(r);h.assertTrue(!data.readOnly() && data.sites().size()==1 && data.save(new CompoundTag()).getInt("DataVersion")==FieldResearchSavedData.DATA_VERSION,"Legacy fields failed migration");h.succeed();}
    @GameTest(template="empty") public static void maximumSiteCountRetainedWithoutEviction(GameTestHelper h){var r=root();var list=new ListTag();for(int i=0;i<FieldResearchSavedData.MAX_SITES;i++)list.add(site());r.put("Sites",list);var data=FieldResearchSavedData.load(r);h.assertTrue(!data.readOnly() && !data.canCreate() && data.remainingCapacity()==0 && data.sites().size()==FieldResearchSavedData.MAX_SITES,"Exact capacity evicted old records");h.succeed();}
    @GameTest(template="empty") public static void duplicateParticipantMergePreservesOldPositiveSemantics(GameTestHelper h){var s=site();var p=UUID.randomUUID();var list=new ListTag();list.add(participant(p,Integer.MAX_VALUE));list.add(participant(p,1));s.put("Contributions",list);var data=FieldResearchSavedData.load(root(s));h.assertTrue(!data.readOnly() && data.site(s.getUUID("Id")).orElseThrow().contributions().get(p)==Integer.MAX_VALUE,"Existing saturating merge changed");h.succeed();}
    @GameTest(template="empty") public static void duplicateRuntimeAddNeverOverwritesExistingSite(GameTestHelper h){
        var s=site();var data=FieldResearchSavedData.load(root(s));var existing=data.site(s.getUUID("Id")).orElseThrow();var before=data.save(new CompoundTag());
        boolean rejected=false;try{var add=FieldResearchSavedData.class.getDeclaredMethod("add",ResearchSite.class);add.setAccessible(true);add.invoke(data,existing);}
        catch(java.lang.reflect.InvocationTargetException expected){rejected=expected.getCause() instanceof IllegalStateException;}
        catch(ReflectiveOperationException problem){throw new RuntimeException(problem);}
        h.assertTrue(rejected && data.save(new CompoundTag()).equals(before),"Runtime add replaced existing site");h.succeed();
    }
    @GameTest(template="empty") public static void allServiceMutationsRejectReadOnlyRoot(GameTestHelper h){var level=h.getLevel();var storage=level.getServer().overworld().getDataStorage();var previous=FieldResearchSavedData.get(level);var s=site();var r=root(s);r.putInt("DataVersion",FieldResearchSavedData.DATA_VERSION+1);var blocked=FieldResearchSavedData.load(r);storage.set(FieldResearchSavedData.STORAGE_NAME,blocked);try{var id=s.getUUID("Id");var player=UUID.randomUUID();h.assertTrue(FieldResearchService.contribute(level,id,player,1)==0 && !FieldResearchService.complete(level,id) && !FieldResearchService.cancel(level,id) && !FieldResearchService.setStage(level,id,1) && !FieldResearchService.claimReward(level,id,player) && FieldResearchService.tickExpiry(level)==0 && FieldResearchService.active(level).isEmpty(),"Read-only field storage accepted mutation");boolean rejected=false;try{FieldResearchService.create(level,ResearchObjectiveType.SURVEY,new ResourceLocation("test:school"),BlockPos.ZERO,1,10);}catch(IllegalStateException expected){rejected=true;}h.assertTrue(rejected && blocked.save(new CompoundTag()).equals(r),"Read-only create returned phantom site or altered root");}finally{storage.set(FieldResearchSavedData.STORAGE_NAME,previous);}h.succeed();}
}
