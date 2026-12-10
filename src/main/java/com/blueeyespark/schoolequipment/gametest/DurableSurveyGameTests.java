package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class DurableSurveyGameTests {
    private static final UUID PLAYER = UUID.fromString("c39dbe70-6c0c-4b41-8319-684302d51761");
    private static CompoundTag site() {
        CompoundTag s = new CompoundTag();
        s.putUUID("Id", UUID.randomUUID()); s.putString("Definition", "school_equipment_complements:survey");
        s.putString("Objective", "SURVEY"); s.putString("Status", "ACTIVE");
        s.putString("School", "irons_spellbooks:fire"); s.putString("Dimension", "minecraft:overworld");
        s.putLong("Position", 0); s.putLong("Created", 0); s.putLong("Expires", 0);
        s.putInt("Stage", 0); s.putInt("Required", 10); s.putInt("Progress", 2);
        ListTag contributions = new ListTag(); CompoundTag p = new CompoundTag();
        p.putUUID("Player", PLAYER); p.putInt("Amount", 2); contributions.add(p);
        s.put("Contributions", contributions); s.put("RewardedPlayers", new ListTag());
        ListTag cells = new ListTag(); cells.add(cells(PLAYER, 0L, BlockPos.asLong(1, 0, 0)));
        s.put("SurveyCells", cells); return s;
    }
    private static CompoundTag cells(UUID player, long... cells) {
        CompoundTag entry = new CompoundTag(); entry.putUUID("Player", player); entry.putLongArray("Cells", cells); return entry;
    }
    private static CompoundTag root(CompoundTag site) {
        CompoundTag root = new CompoundTag(); root.putInt("DataVersion", 2);
        ListTag list = new ListTag(); list.add(site); root.put("Sites", list); return root;
    }
    private static void preserved(GameTestHelper h, CompoundTag site) {
        CompoundTag root = root(site); FieldResearchSavedData data = FieldResearchSavedData.load(root);
        h.assertTrue(data.readOnly() && data.save(new CompoundTag()).equals(root), "Malformed survey evidence was rewritten");
    }
    private static void isolated(GameTestHelper h, java.util.function.Consumer<ServerLevel> body) {
        ServerLevel level = h.getLevel(); var storage = level.getServer().overworld().getDataStorage();
        var previous = FieldResearchSavedData.get(level);
        storage.set(FieldResearchSavedData.STORAGE_NAME, FieldResearchSavedData.load(new CompoundTag()));
        try { body.accept(level); } finally { storage.set(FieldResearchSavedData.STORAGE_NAME, previous); }
        h.succeed();
    }
    private static ResearchSite create(ServerLevel level, int required, long lifetime) {
        return FieldResearchService.create(level, ResearchObjectiveType.SURVEY,
                new ResourceLocation("irons_spellbooks:fire"), BlockPos.ZERO, required, lifetime);
    }
    @GameTest(template="empty") public static void revisitingABACannotFarmSurvey(GameTestHelper h) {
        isolated(h, level -> { var s = create(level, 10, 0);
            h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(4,0,0))==1
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==0
                    && s.currentProgress()==2, "A-B-A farmed repeat evidence"); });
    }
    @GameTest(template="empty") public static void sameFourBlockCellCountsOnce(GameTestHelper h) {
        isolated(h, level -> { var s=create(level,10,0);
            h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(3,3,3))==0,"Cell was not quantized in all axes"); });
    }
    @GameTest(template="empty") public static void negativeCellsUseFloorNotTruncation(GameTestHelper h) {
        isolated(h, level -> {var s=create(level,10,0);
            h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(-1,-1,-1))==1
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(-4,-4,-4))==0
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1,"Negative cells aliased origin or split incorrectly"); });
    }
    @GameTest(template="empty") public static void cellsSurviveStorageRoundTrip(GameTestHelper h) {
        isolated(h, level -> {var s=create(level,10,0);FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO);
            var restored=FieldResearchSavedData.load(FieldResearchSavedData.get(level).save(new CompoundTag()));
            level.getServer().overworld().getDataStorage().set(FieldResearchSavedData.STORAGE_NAME,restored);
            h.assertTrue(!restored.readOnly() && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==0
                    && restored.site(s.id()).orElseThrow().currentProgress()==1,"Reload reset unique-cell evidence"); });
    }
    @GameTest(template="empty") public static void separatePlayersCanSurveySameCell(GameTestHelper h) {
        isolated(h,level->{var s=create(level,10,0);var other=UUID.randomUUID();
            h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1
                    && FieldResearchService.contributeSurvey(level,s.id(),other,BlockPos.ZERO)==1
                    && s.surveyCells(PLAYER).size()==1 && s.surveyCells(other).size()==1,"Players shared uniqueness receipts");});
    }
    @GameTest(template="empty") public static void separateSitesHaveSeparateCells(GameTestHelper h) {
        isolated(h,level->{var a=create(level,10,0);var b=create(level,10,0);
            h.assertTrue(FieldResearchService.contributeSurvey(level,a.id(),PLAYER,BlockPos.ZERO)==1
                    && FieldResearchService.contributeSurvey(level,b.id(),PLAYER,BlockPos.ZERO)==1,"Sites shared uniqueness receipts");});
    }
    @GameTest(template="empty") public static void radiusRejectionDoesNotConsumeCell(GameTestHelper h) {
        isolated(h,level->{var s=create(level,10,0);
            h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(13,0,0))==0
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(12,0,0))==1,"Rejected exact radius position consumed its cell");});
    }
    @GameTest(template="empty") public static void wrongDimensionDoesNotConsumeCell(GameTestHelper h) {
        isolated(h,level->{var s=create(level,10,0);var nether=level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            h.assertTrue(nether!=null && FieldResearchService.contributeSurvey(nether,s.id(),PLAYER,BlockPos.ZERO)==0
                    && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1,"Wrong dimension consumed a survey cell");});
    }
    @GameTest(template="empty") public static void expiryRejectsWithoutRecordingCells(GameTestHelper h) {
        var s=site();s.putInt("Progress",0);s.put("Contributions",new ListTag());s.put("SurveyCells",new ListTag());s.putLong("Expires",1);
        var level=h.getLevel();var storage=level.getServer().overworld().getDataStorage();var previous=FieldResearchSavedData.get(level);
        var data=FieldResearchSavedData.load(root(s));storage.set(FieldResearchSavedData.STORAGE_NAME,data);
        try {var entry=data.site(s.getUUID("Id")).orElseThrow();h.assertTrue(level.getGameTime()>=1
                && FieldResearchService.contributeSurvey(level,entry.id(),PLAYER,BlockPos.ZERO)==0
                && entry.surveyCells(PLAYER).isEmpty() && entry.status()==ResearchSiteStatus.EXPIRED,"Expired survey consumed evidence");}
        finally{storage.set(FieldResearchSavedData.STORAGE_NAME,previous);}h.succeed();
    }
    @GameTest(template="empty") public static void completionKeepsCellsAndStopsNewEvidence(GameTestHelper h) {
        isolated(h,level->{var s=create(level,1,0);h.assertTrue(FieldResearchService.contributeSurvey(level,s.id(),PLAYER,BlockPos.ZERO)==1
                && s.status()==ResearchSiteStatus.COMPLETED && s.surveyCells(PLAYER).size()==1
                && FieldResearchService.contributeSurvey(level,s.id(),PLAYER,new BlockPos(4,0,0))==0
                && s.surveyCells(PLAYER).size()==1,"Completed survey consumed more evidence");});
    }
    @GameTest(template="empty") public static void malformedSurveyContainerPreserved(GameTestHelper h){var s=site();s.putString("SurveyCells","wrong");preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void missingCurrentSurveyContainerPreserved(GameTestHelper h){var s=site();s.remove("SurveyCells");preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void wrongCellArrayTypePreserved(GameTestHelper h){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).getCompound(0).putIntArray("Cells",new int[]{0});preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void duplicateCellPreserved(GameTestHelper h){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).set(0,cells(PLAYER,0L,0L));preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void duplicateSurveyPlayerPreserved(GameTestHelper h){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).add(cells(PLAYER));preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void uncreditedSurveyPlayerPreserved(GameTestHelper h){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).add(cells(UUID.randomUUID(),3L));preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void cellsBeyondContributionPreserved(GameTestHelper h){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).set(0,cells(PLAYER,0L,1L,2L));preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void cellsBeyondProgressPreserved(GameTestHelper h){var s=site();s.putInt("Progress",1);preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void outOfRangeCellAxesPreserved(GameTestHelper h){for(var pos:java.util.List.of(new BlockPos(8388608,0,0),new BlockPos(0,512,0),new BlockPos(0,0,-8388609))){var s=site();s.getList("SurveyCells",Tag.TAG_COMPOUND).set(0,cells(PLAYER,pos.asLong()));preserved(h,s);}h.succeed();}
    @GameTest(template="empty") public static void nonsurveyCellPayloadPreserved(GameTestHelper h){var s=site();s.putString("Objective","CAST");preserved(h,s);h.succeed();}
    @GameTest(template="empty") public static void oldCountsAndRewardReceiptsMigrateWithoutInventedCells(GameTestHelper h){
        for(int version:new int[]{0,1}){var s=site();s.remove("SurveyCells");s.putString("Status","COMPLETED");s.putInt("Progress",10);
            var paid=new ListTag();var p=new CompoundTag();p.putUUID("Player",PLAYER);paid.add(p);s.put("RewardedPlayers",paid);
            var r=root(s);if(version==0)r.remove("DataVersion");else r.putInt("DataVersion",1);
            var data=FieldResearchSavedData.load(r);var loaded=data.site(s.getUUID("Id")).orElseThrow();
            h.assertTrue(!data.readOnly() && loaded.currentProgress()==10 && loaded.contributions().get(PLAYER)==2
                    && loaded.rewardedPlayers().contains(PLAYER) && loaded.surveyCells(PLAYER).isEmpty()
                    && !FieldResearchSavedData.load(data.save(new CompoundTag())).readOnly(),"Legacy progress or receipt was lost or cells fabricated");}h.succeed();
    }
    @GameTest(template="empty") public static void emptySurveyEvidenceIsValid(GameTestHelper h){var s=site();s.put("SurveyCells",new ListTag());h.assertTrue(!FieldResearchSavedData.load(root(s)).readOnly(),"Historical empty cell evidence rejected");h.succeed();}
    @GameTest(template="empty") public static void surveyCellSnapshotIsImmutable(GameTestHelper h){var data=FieldResearchSavedData.load(root(site()));var s=data.sites().iterator().next();boolean rejected=false;try{s.surveyCells(PLAYER).clear();}catch(UnsupportedOperationException expected){rejected=true;}h.assertTrue(rejected&&s.surveyCells(PLAYER).size()==2,"Cell snapshot exposed mutation");h.succeed();}
    @GameTest(template="empty") public static void fullRosterRejectsWithoutConsumingNewPlayerCell(GameTestHelper h){
        var s=site();s.putInt("Required",4096);s.putInt("Progress",2048);s.put("SurveyCells",new ListTag());var players=new ListTag();
        for(int i=0;i<2048;i++){var p=new CompoundTag();p.putUUID("Player",new UUID(1,i));p.putInt("Amount",1);players.add(p);}s.put("Contributions",players);
        var data=FieldResearchSavedData.load(root(s));var level=h.getLevel();var storage=level.getServer().overworld().getDataStorage();var previous=FieldResearchSavedData.get(level);storage.set(FieldResearchSavedData.STORAGE_NAME,data);
        try{var loaded=data.site(s.getUUID("Id")).orElseThrow();h.assertTrue(FieldResearchService.contributeSurvey(level,loaded.id(),PLAYER,BlockPos.ZERO)==0
                && loaded.surveyCells(PLAYER).isEmpty() && FieldResearchService.contributeSurvey(level,loaded.id(),new UUID(1,0),BlockPos.ZERO)==1,"Full roster consumed cell or blocked existing contributor");}
        finally{storage.set(FieldResearchSavedData.STORAGE_NAME,previous);}h.succeed();
    }
    @GameTest(template="empty") public static void exactSurveyCellCapLoadsAndRejectsFurtherEvidence(GameTestHelper h){
        var s=site();s.putInt("Required",100002);s.putInt("Progress",100000);s.getList("Contributions",Tag.TAG_COMPOUND).getCompound(0).putInt("Amount",100000);
        long[] known=new long[100000];for(int i=0;i<known.length;i++)known[i]=BlockPos.asLong(i+1,0,0);
        s.getList("SurveyCells",Tag.TAG_COMPOUND).set(0,cells(PLAYER,known));var data=FieldResearchSavedData.load(root(s));
        h.assertTrue(!data.readOnly(),"Exact survey cap rejected");var loaded=data.site(s.getUUID("Id")).orElseThrow();
        var level=h.getLevel();var storage=level.getServer().overworld().getDataStorage();var previous=FieldResearchSavedData.get(level);storage.set(FieldResearchSavedData.STORAGE_NAME,data);
        try{h.assertTrue(FieldResearchService.contributeSurvey(level,loaded.id(),PLAYER,BlockPos.ZERO)==0 && !loaded.surveyCells(PLAYER).contains(0L)
                && loaded.currentProgress()==100000,"Cell cap mutated progress or consumed cell");}finally{storage.set(FieldResearchSavedData.STORAGE_NAME,previous);}h.succeed();
    }
    @GameTest(template="empty") public static void oversizedSurveyCellPayloadPreservesWholeRoot(GameTestHelper h){
        var s=site();s.putInt("Required",100002);s.putInt("Progress",100001);s.getList("Contributions",Tag.TAG_COMPOUND).getCompound(0).putInt("Amount",100001);
        long[] known=new long[100001];for(int i=0;i<known.length;i++)known[i]=BlockPos.asLong(i,0,0);
        s.getList("SurveyCells",Tag.TAG_COMPOUND).set(0,cells(PLAYER,known));preserved(h,s);h.succeed();
    }
    @GameTest(template="empty") public static void realSurveyTickLogoutCannotResetCells(GameTestHelper h){
        isolated(h,level->{var s=create(level,10,0);
            var player=net.minecraftforge.common.util.FakePlayerFactory.get(level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"SurveyProof"));
            player.setPos(0.5,0,0.5);player.tickCount=20;
            player.getInventory().add(new net.minecraft.world.item.ItemStack(com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get()));
            try{var tick=new net.minecraftforge.event.TickEvent.PlayerTickEvent(net.minecraftforge.event.TickEvent.Phase.END,player);
                FieldResearchEvents.playerTick(tick);
                FieldResearchEvents.playerLoggedOut(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(player));
                player.setPos(4.5,0,0.5);FieldResearchEvents.playerTick(tick);player.setPos(0.5,0,0.5);FieldResearchEvents.playerTick(tick);
                h.assertTrue(s.currentProgress()==2 && s.surveyCells(player.getUUID()).size()==2,"Real survey tick or logout reset evidence");
            }finally{player.discard();}});
    }
}
