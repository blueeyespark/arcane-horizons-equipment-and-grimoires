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
public final class SpellNotebookBookmarkGameTests {
    private static final UUID OWNER = UUID.fromString("ad5e6274-4b02-49fe-999c-257c6f2a1700");
    private static SpellCombinationNotebook.Pattern pattern(int number) {
        return pattern(number, "minecraft:overworld", 2, 20, 1);
    }
    private static SpellCombinationNotebook.Pattern pattern(int number, String dimension, int gap, long tick, int observations) {
        return new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test:first"+number),new ResourceLocation("test:second")),
                List.of(gap),observations,tick,new ResourceLocation(dimension));
    }
    private static CompoundTag validRoot() {var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(0));return data.save(new CompoundTag());}
    private static CompoundTag owner(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);}
    private static CompoundTag row(CompoundTag root){return owner(root).getList("Pins",Tag.TAG_COMPOUND).getCompound(0);}
    private static void preserved(GameTestHelper h,CompoundTag root){
        CompoundTag before=root.copy();var data=SpellNotebookBookmarks.load(root);
        h.assertTrue(data.readOnly() && data.rows(OWNER).isEmpty() && data.capacity(OWNER)==0
                && !data.pin(OWNER,pattern(0)) && !data.remove(OWNER,pattern(0))
                && data.save(new CompoundTag()).equals(before),"Malformed bookmarks were exposed, rewritten, or mutated");
        root.putString("CallerMutation","ignored");
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Preservation retained caller mutable root");
        var saved=data.save(new CompoundTag());saved.putString("ReturnMutation","ignored");
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Preservation exposed mutable internal root");
    }
    @GameTest(template="empty") public static void exactSnapshotRoundTripRetainsAllEvidence(GameTestHelper h){
        var data=new SpellNotebookBookmarks();var p=pattern(0,"minecraft:the_nether",17,1234,48);data.pin(OWNER,p);
        var restored=SpellNotebookBookmarks.load(data.save(new CompoundTag()));
        h.assertTrue(!restored.readOnly() && restored.rows(OWNER).equals(List.of(p)),"Saved snapshot evidence changed");h.succeed();
    }
    @GameTest(template="empty") public static void duplicateStableKeyNeverOverwritesSnapshot(GameTestHelper h){
        var data=new SpellNotebookBookmarks();var p=pattern(0);data.pin(OWNER,p);var before=data.save(new CompoundTag());
        h.assertTrue(!data.pin(OWNER,pattern(0,"minecraft:overworld",9,200,12)) && data.rows(OWNER).equals(List.of(p))
                && data.save(new CompoundTag()).equals(before),"New observation overwrote pinned snapshot");h.succeed();
    }
    @GameTest(template="empty") public static void differentDimensionsHaveIndependentKeys(GameTestHelper h){
        var data=new SpellNotebookBookmarks();h.assertTrue(data.pin(OWNER,pattern(0))
                && data.pin(OWNER,pattern(0,"minecraft:the_end",2,20,1)) && data.rows(OWNER).size()==2,"Dimension omitted from key");h.succeed();
    }
    @GameTest(template="empty") public static void reversedSpellOrderHasIndependentKey(GameTestHelper h){
        var data=new SpellNotebookBookmarks();var p=pattern(0);var reverse=new SpellCombinationNotebook.Pattern(List.of(p.spells().get(1),p.spells().get(0)),p.gaps(),1,20,p.dimension());
        h.assertTrue(data.pin(OWNER,p) && data.pin(OWNER,reverse) && data.rows(OWNER).size()==2,"Spell order omitted from key");h.succeed();
    }
    @GameTest(template="empty") public static void removeUsesStableKeyNotEvidenceCounters(GameTestHelper h){
        var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(0));
        h.assertTrue(data.remove(OWNER,pattern(0,"minecraft:overworld",10,1000,30)) && data.rows(OWNER).isEmpty()
                && data.capacity(OWNER)==SpellNotebookBookmarks.MAX_PINS,"Updated observation could not remove bookmark");h.succeed();
    }
    @GameTest(template="empty") public static void playersCannotRemoveOrSeeOtherOwnersPins(GameTestHelper h){
        var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(0));var stranger=UUID.randomUUID();
        h.assertTrue(data.rows(stranger).isEmpty() && !data.remove(stranger,pattern(0)) && data.rows(OWNER).size()==1,"Cross-player bookmark leak or deletion");h.succeed();
    }
    @GameTest(template="empty") public static void immutableRowsAndPatternListsCannotAlterStorage(GameTestHelper h){
        var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(0));int rejected=0;
        try{data.rows(OWNER).clear();}catch(UnsupportedOperationException expected){rejected++;}
        try{data.rows(OWNER).get(0).spells().clear();}catch(UnsupportedOperationException expected){rejected++;}
        try{data.rows(OWNER).get(0).gaps().clear();}catch(UnsupportedOperationException expected){rejected++;}
        h.assertTrue(rejected==3 && data.rows(OWNER).equals(List.of(pattern(0))),"Bookmark rows exposed mutation");h.succeed();
    }
    @GameTest(template="empty") public static void pinLimitNeverEvictsOldSnapshots(GameTestHelper h){
        var data=new SpellNotebookBookmarks();for(int i=0;i<8;i++)h.assertTrue(data.pin(OWNER,pattern(i)),"Valid pin rejected");var before=data.save(new CompoundTag());
        h.assertTrue(data.capacity(OWNER)==0 && !data.pin(OWNER,pattern(9)) && before.equals(data.save(new CompoundTag())),"Pin overflow evicted saved observations");h.succeed();
    }
    @GameTest(template="empty") public static void ownerLimitAllowsExistingOwnersAndRemovalReleasesCapacity(GameTestHelper h){
        var data=new SpellNotebookBookmarks();for(int i=0;i<SpellNotebookBookmarks.MAX_PLAYERS;i++)h.assertTrue(data.pin(new UUID(1,i),pattern(0)),"Owner below cap rejected");
        UUID first=new UUID(1,0);h.assertTrue(data.capacity(OWNER)==0 && !data.pin(OWNER,pattern(0))
                && data.capacity(first)==7 && data.pin(first,pattern(1)) && data.remove(first,pattern(0)) && data.remove(first,pattern(1))
                && data.capacity(OWNER)==8 && data.pin(OWNER,pattern(0)),"Owner cap evicted data, blocked existing owner, or retained empty owner");h.succeed();
    }
    @GameTest(template="empty") public static void insertionOrderSurvivesReload(GameTestHelper h){var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(2));data.pin(OWNER,pattern(0));data.pin(OWNER,pattern(1));h.assertTrue(SpellNotebookBookmarks.load(data.save(new CompoundTag())).rows(OWNER).equals(List.of(pattern(2),pattern(0),pattern(1))),"Pin ordering changed");h.succeed();}
    @GameTest(template="empty") public static void supportedEmptyRootRoundTrips(GameTestHelper h){var data=new SpellNotebookBookmarks();var root=data.save(new CompoundTag());var restored=SpellNotebookBookmarks.load(root);h.assertTrue(!restored.readOnly() && restored.rows(OWNER).isEmpty() && restored.capacity(OWNER)==8 && root.equals(restored.save(new CompoundTag())),"Empty valid data rejected");h.succeed();}
    @GameTest(template="empty") public static void missingUnsupportedAndWrongTypedVersionsPreserved(GameTestHelper h){for(int version:new int[]{0,-1,SpellNotebookBookmarks.VERSION+1}){var root=validRoot();root.putInt("Version",version);preserved(h,root);}var root=validRoot();root.remove("Version");preserved(h,root);root=validRoot();root.putString("Version","1");preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void unknownRootOwnerAndPatternFieldsPreserved(GameTestHelper h){var root=validRoot();root.putString("Future","retained");preserved(h,root);root=validRoot();owner(root).putString("Future","retained");preserved(h,root);root=validRoot();row(root).putString("Future","retained");preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void wrongPlayersAndPinsContainersPreserved(GameTestHelper h){var root=validRoot();root.putString("Players","wrong");preserved(h,root);root=validRoot();var list=new ListTag();list.add(StringTag.valueOf("wrong"));root.put("Players",list);preserved(h,root);root=validRoot();owner(root).putString("Pins","wrong");preserved(h,root);root=validRoot();owner(root).put("Pins",list);preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void malformedOwnerUuidPreserved(GameTestHelper h){for(int length:new int[]{0,3,5}){var root=validRoot();owner(root).putIntArray("Player",new int[length]);preserved(h,root);}h.succeed();}
    @GameTest(template="empty") public static void duplicateOwnersPreserveWholeRoot(GameTestHelper h){var root=validRoot();root.getList("Players",Tag.TAG_COMPOUND).add(owner(root).copy());preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void duplicateKeysWithDifferentEvidencePreserveWholeRoot(GameTestHelper h){var root=validRoot();var second=row(root).copy();second.putInt("Observations",3);second.putLong("LatestTick",90);second.putIntArray("Gaps",new int[]{20});owner(root).getList("Pins",Tag.TAG_COMPOUND).add(second);preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void oversizedOwnerRosterPreserved(GameTestHelper h){var root=validRoot();var owners=new ListTag();for(int i=0;i<=SpellNotebookBookmarks.MAX_PLAYERS;i++){var entry=owner(root).copy();entry.putUUID("Player",new UUID(2,i));owners.add(entry);}root.put("Players",owners);preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void oversizedPinListPreserved(GameTestHelper h){var root=validRoot();var rows=owner(root).getList("Pins",Tag.TAG_COMPOUND);for(int i=1;i<=8;i++){var second=row(root).copy();var spells=new ListTag();spells.add(StringTag.valueOf("test:spell"+i));spells.add(StringTag.valueOf("test:other"));second.put("Spells",spells);rows.add(second);}preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void wrongPatternScalarTypesPreserved(GameTestHelper h){for(String key:List.of("Observations","LatestTick","Dimension","Gaps")){var root=validRoot();row(root).putString(key,"wrong");preserved(h,root);}h.succeed();}
    @GameTest(template="empty") public static void invalidObservationTickAndGapRangesPreserved(GameTestHelper h){for(int observations:new int[]{0,129}){var root=validRoot();row(root).putInt("Observations",observations);preserved(h,root);}for(long tick:new long[]{-1,1}){var root=validRoot();row(root).putLong("LatestTick",tick);preserved(h,root);}for(int gap:new int[]{-1,0,101}){var root=validRoot();row(root).putIntArray("Gaps",new int[]{gap});preserved(h,root);}h.succeed();}
    @GameTest(template="empty") public static void gapArityAndSpellCountBoundsPreserved(GameTestHelper h){for(int length:new int[]{0,2,4}){var root=validRoot();row(root).putIntArray("Gaps",new int[length]);preserved(h,root);}for(int length:new int[]{0,1,5}){var root=validRoot();var spells=new ListTag();for(int i=0;i<length;i++)spells.add(StringTag.valueOf("test:spell"+i));row(root).put("Spells",spells);preserved(h,root);}h.succeed();}
    @GameTest(template="empty") public static void homogeneousSpellSequencePreserved(GameTestHelper h){var root=validRoot();var spells=new ListTag();spells.add(StringTag.valueOf("test:same"));spells.add(StringTag.valueOf("test:same"));row(root).put("Spells",spells);preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void malformedNoncanonicalAndOversizedIdentifiersPreserved(GameTestHelper h){for(String value:List.of("INVALID ID","test:","implicit","test:"+"x".repeat(188))){var root=validRoot();row(root).putString("Dimension",value);preserved(h,root);root=validRoot();var spells=new ListTag();spells.add(StringTag.valueOf(value));spells.add(StringTag.valueOf("test:other"));row(root).put("Spells",spells);preserved(h,root);}h.succeed();}
    @GameTest(template="empty") public static void nonStringSpellListPreserved(GameTestHelper h){var root=validRoot();var spells=new ListTag();spells.add(IntTag.valueOf(1));spells.add(IntTag.valueOf(2));row(root).put("Spells",spells);preserved(h,root);h.succeed();}
    @GameTest(template="empty") public static void maximumValidPatternEvidenceRetained(GameTestHelper h){var p=new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test:a"),new ResourceLocation("test:b"),new ResourceLocation("test:c"),new ResourceLocation("test:d")),List.of(100,100,100),128,Long.MAX_VALUE,new ResourceLocation("test:"+"x".repeat(187)));var data=new SpellNotebookBookmarks();h.assertTrue(data.pin(OWNER,p) && SpellNotebookBookmarks.load(data.save(new CompoundTag())).rows(OWNER).equals(List.of(p)),"Maximum valid bounds changed");h.succeed();}
    @GameTest(template="empty") public static void removalOfMissingBookmarkDoesNotMutate(GameTestHelper h){var data=new SpellNotebookBookmarks();data.pin(OWNER,pattern(0));var before=data.save(new CompoundTag());h.assertTrue(!data.remove(OWNER,pattern(1)) && before.equals(data.save(new CompoundTag())),"Missing removal changed snapshots");h.succeed();}
}
