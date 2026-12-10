package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookBookmarkPacketGameTests {
   private static ResourceLocation id(String path){return new ResourceLocation("test",path);}
   private static SpellCombinationNotebook.Pattern pattern(int variant){return new SpellCombinationNotebook.Pattern(List.of(id("a"+variant),id("b")),List.of(2),1,20,id("dimension"));}
   private static SpellCombinationNotebook.Pattern changed(SpellCombinationNotebook.Pattern p){return new SpellCombinationNotebook.Pattern(p.spells(),List.of(3),2,30,p.dimension());}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Malformed bookmark packet accepted");}
   private static SpellNotebookSnapshotPacket snapshot(List<SpellCombinationNotebook.Pattern> saved,boolean readOnly,String notice){return new SpellNotebookSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),10,0,false,List.of(),saved,readOnly,notice);}
   @GameTest(template="empty") public static void everyNotebookActionRoundTrips(GameTestHelper h){
      var b=buffer();try{for(var action:RequestSpellNotebookPacket.Action.values()){
         var p=new RequestSpellNotebookPacket(UUID.randomUUID(),UUID.randomUUID(),action,action==RequestSpellNotebookPacket.Action.REQUEST?null:pattern(0));
         RequestSpellNotebookPacket.encode(p,b);h.assertTrue(p.equals(RequestSpellNotebookPacket.decode(b))&&b.readableBytes()==0,"Action changed in transit");b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void notebookActionsRejectContradictoryPayloads(GameTestHelper h){
      var id=UUID.randomUUID();rejects(h,()->new RequestSpellNotebookPacket(id,id,RequestSpellNotebookPacket.Action.REQUEST,pattern(0)));
      rejects(h,()->new RequestSpellNotebookPacket(id,id,RequestSpellNotebookPacket.Action.PIN,null));rejects(h,()->new RequestSpellNotebookPacket(id,id,RequestSpellNotebookPacket.Action.REMOVE,null));h.succeed();
   }
   @GameTest(template="empty") public static void pinRequiresExactServerObservationNotOnlyMatchingSpellKey(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var p=pattern(0);
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.PIN,changed(p),List.of(p));
      h.assertTrue(data.rows(owner).isEmpty()&&notice.contains("stale"),"Forged gaps/count/tick accepted under matching spell key");h.succeed();
   }
   @GameTest(template="empty") public static void validPinStoresExactServerObservationAndConfirms(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var p=pattern(0);
      var notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.PIN,p,List.of(p));
      h.assertTrue(data.rows(owner).equals(List.of(p))&&notice.contains("bookmarked")&&notice.contains("not a verified"),"Observed pattern not saved truthfully");h.succeed();
   }
   @GameTest(template="empty") public static void emptyCurrentEvidenceCannotAuthorizePin(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.PIN,pattern(0),List.of());
      h.assertTrue(data.rows(owner).isEmpty(),"Client supplied pattern became evidence");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateKeyKeepsOriginalSnapshotAndExplainsRemoval(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var first=pattern(0);data.pin(owner,first);var newer=changed(first);
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.PIN,newer,List.of(newer));
      h.assertTrue(data.rows(owner).equals(List.of(first))&&notice.contains("already bookmarked")&&notice.contains("Remove"),"Duplicate key overwrote saved observation");h.succeed();
   }
   @GameTest(template="empty") public static void fullPersonalNotebookNeverEvictsAndExplainsCapacity(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();for(int i=0;i<8;i++)data.pin(owner,pattern(i));var before=data.rows(owner);var extra=pattern(8);
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.PIN,extra,List.of(extra));
      h.assertTrue(before.equals(data.rows(owner))&&notice.contains("capacity is full")&&notice.contains("No existing"),"Full cabinet silently evicted bookmark");h.succeed();
   }
   @GameTest(template="empty") public static void removeUsesOnlyOwnersSavedKeyNotRetainedHistory(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var other=UUID.randomUUID();var p=pattern(0);data.pin(owner,p);data.pin(other,p);
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.REMOVE,changed(p),List.of());
      h.assertTrue(data.rows(owner).isEmpty()&&data.rows(other).equals(List.of(p))&&notice.contains("removed"),"Removal required rolling evidence or affected another player");h.succeed();
   }
   @GameTest(template="empty") public static void removeMissingBookmarkDoesNotPretendSuccess(GameTestHelper h){
      String notice=RequestSpellNotebookPacket.applyAction(new SpellNotebookBookmarks(),UUID.randomUUID(),RequestSpellNotebookPacket.Action.REMOVE,pattern(0),List.of());
      h.assertTrue(notice.contains("not found"),"Missing bookmark claimed removal");h.succeed();
   }
   @GameTest(template="empty") public static void readonlyBookmarksPreservedAndExplainedForEveryAction(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);var data=SpellNotebookBookmarks.load(root);
      for(var action:RequestSpellNotebookPacket.Action.values()){
         String notice=RequestSpellNotebookPacket.applyAction(data,UUID.randomUUID(),action,action==RequestSpellNotebookPacket.Action.REQUEST?null:pattern(0),List.of(pattern(0)));
         h.assertTrue(notice.contains("preserved read-only")&&root.equals(data.save(new CompoundTag())),"Readonly bookmark storage mutated or unexplained");
      }h.succeed();
   }
   @GameTest(template="empty") public static void normalRefreshDoesNotMutateOrInventNotice(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var before=data.save(new CompoundTag());
      String notice=RequestSpellNotebookPacket.applyAction(data,UUID.randomUUID(),RequestSpellNotebookPacket.Action.REQUEST,null,List.of());
      h.assertTrue(notice.isEmpty()&&before.equals(data.save(new CompoundTag())),"Refresh mutated bookmark storage");h.succeed();
   }
   @GameTest(template="empty") public static void historicalBookmarksSurviveTimeRollbackButCurrentPatternsCannotBeFuture(GameTestHelper h){
      var p=pattern(0);h.assertTrue(snapshot(List.of(p),false,"").bookmarks().get(0).latestTick()>10,"Historical bookmark rejected after rollback");
      rejects(h,()->new SpellNotebookSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),10,2,false,List.of(p)));h.succeed();
   }
   @GameTest(template="empty") public static void bookmarkSnapshotRejectsDuplicatesOverboundAndReadonlyRows(GameTestHelper h){
      var p=pattern(0);rejects(h,()->snapshot(List.of(p,changed(p)),false,""));rejects(h,()->snapshot(List.of(p),true,""));
      rejects(h,()->snapshot(java.util.stream.IntStream.range(0,9).mapToObj(NotebookBookmarkPacketGameTests::pattern).toList(),false,""));h.succeed();
   }
   @GameTest(template="empty") public static void extendedSnapshotRoundTripsAndCopiesLists(GameTestHelper h){
      var list=new ArrayList<>(List.of(pattern(0)));var p=snapshot(list,false,"Pattern bookmarked.");list.clear();var b=buffer();
      try{SpellNotebookSnapshotPacket.encode(p,b);h.assertTrue(p.equals(SpellNotebookSnapshotPacket.decode(b))&&p.bookmarks().size()==1&&b.readableBytes()==0,"Extended snapshot changed");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void bookmarkNoticesSanitizeAndRemainBounded(GameTestHelper h){
      h.assertTrue(snapshot(List.of(),false," \u00a7cSaved\n\u202E safe ").notice().equals("Saved safe")&&snapshot(List.of(),false,"x".repeat(400)).notice().length()==192,"Notice unsafe or oversized");h.succeed();
   }
   @GameTest(template="empty") public static void emptySpellOrDimensionPathsAreRejectedByBothPayloads(GameTestHelper h){
      for(boolean emptySpell:new boolean[]{true,false}){
         var owner=UUID.randomUUID();
         rejects(h,()->new RequestSpellNotebookPacket(owner,owner,RequestSpellNotebookPacket.Action.PIN,
            new SpellCombinationNotebook.Pattern(List.of(id(emptySpell?"":"a"),id("b")),List.of(1),1,2,id(emptySpell?"dimension":""))));
         rejects(h,()->snapshot(List.of(new SpellCombinationNotebook.Pattern(List.of(id(emptySpell?"":"a"),id("b")),List.of(1),1,2,id(emptySpell?"dimension":""))),false,""));
      }h.succeed();
   }
   @GameTest(template="empty") public static void bookmarkWireRejectsOversizedListBeforeReadingRows(GameTestHelper h){
      var b=buffer();try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarLong(1);b.writeVarInt(0);b.writeBoolean(false);b.writeVarInt(0);b.writeVarInt(9);
         rejects(h,()->SpellNotebookSnapshotPacket.decode(b));}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void legacySnapshotConstructorDefaultsDoNotChangeRequestGuards(GameTestHelper h){
      var id=UUID.randomUUID();var p=new SpellNotebookSnapshotPacket(id,id,0,0,false,List.of());
      h.assertTrue(p.bookmarks().isEmpty()&&!p.bookmarksReadOnly()&&p.notice().isEmpty()&&p.matches(id,id)&&!p.matches(id,null)&&!p.matches(UUID.randomUUID(),id),"Default snapshot widened owner correlation");h.succeed();
   }
}
