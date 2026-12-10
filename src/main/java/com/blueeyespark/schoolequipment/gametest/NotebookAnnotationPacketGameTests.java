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
public final class NotebookAnnotationPacketGameTests {
   private static SpellCombinationNotebook.Pattern pattern(){return new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test","a"),new ResourceLocation("test","b")),List.of(2),1,20,new ResourceLocation("test","dimension"));}
   private static SpellCombinationNotebook.Pattern newer(){var p=pattern();return new SpellCombinationNotebook.Pattern(p.spells(),List.of(3),2,30,p.dimension());}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid annotation accepted");}
   private static RequestSpellNotebookPacket request(String expected,String note){return new RequestSpellNotebookPacket(UUID.randomUUID(),UUID.randomUUID(),RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),expected,note);}
   private static SpellNotebookSnapshotPacket snapshot(List<String> notes){return new SpellNotebookSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1,0,false,List.of(),List.of(pattern()),false,"",notes);}
   @GameTest(template="empty") public static void annotationRequestPreservesExpectedAndReplacementTextOnWire(GameTestHelper h){
      var p=request("Old note","Try frost then lightning");var b=buffer();try{RequestSpellNotebookPacket.encode(p,b);h.assertTrue(p.equals(RequestSpellNotebookPacket.decode(b))&&b.readableBytes()==0,"Annotation CAS text changed on wire");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void nonAnnotationActionsRejectNotePayloads(GameTestHelper h){
      var id=UUID.randomUUID();for(var action:RequestSpellNotebookPacket.Action.values())if(action!=RequestSpellNotebookPacket.Action.ANNOTATE){
         var p=action==RequestSpellNotebookPacket.Action.REQUEST?null:pattern();rejects(h,()->new RequestSpellNotebookPacket(id,id,action,p,"","Note"));rejects(h,()->new RequestSpellNotebookPacket(id,id,action,p,"Old",""));
      }h.succeed();
   }
   @GameTest(template="empty") public static void annotationRequiresSavedPatternAddress(GameTestHelper h){
      var id=UUID.randomUUID();rejects(h,()->new RequestSpellNotebookPacket(id,id,RequestSpellNotebookPacket.Action.ANNOTATE,null,"","Note"));h.succeed();
   }
   @GameTest(template="empty") public static void annotationRejectsUnsafeOrNoncanonicalTextRatherThanSilentlyCleaning(GameTestHelper h){
      for(String unsafe:List.of("\u00a7cNote","Line\nNote","\u202ENote"," note","note ","x".repeat(161),"\uD800")){
         rejects(h,()->request("",unsafe));rejects(h,()->request(unsafe,""));
      }h.succeed();
   }
   @GameTest(template="empty") public static void annotationAcceptsEmptyAndMaximumCanonicalNotes(GameTestHelper h){
      h.assertTrue(request("","").note().isEmpty()&&request("x".repeat(160),"y".repeat(160)).note().length()==160,"Legal clear/boundary note rejected");h.succeed();
   }
   @GameTest(template="empty") public static void legacyRequestConstructorsUseEmptyAnnotationFields(GameTestHelper h){
      var id=UUID.randomUUID();var old=new RequestSpellNotebookPacket(id,id);var action=new RequestSpellNotebookPacket(id,id,RequestSpellNotebookPacket.Action.PIN,pattern());
      h.assertTrue(old.note().isEmpty()&&old.expectedNote().isEmpty()&&action.note().isEmpty()&&action.expectedNote().isEmpty(),"Legacy request constructed annotation fields");h.succeed();
   }
   @GameTest(template="empty") public static void annotationSavesOnlyOwnedExactBookmarkAndTruthfulNotice(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();data.pin(owner,pattern());
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(),"","Personal theory");
      h.assertTrue(data.note(owner,pattern()).equals("Personal theory")&&notice.contains("Personal note saved")&&notice.contains("not verified"),"Personal note became proof or failed to save");h.succeed();
   }
   @GameTest(template="empty") public static void staleExpectedTextNeverOverwritesNewerNote(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();data.pin(owner,pattern());data.annotate(owner,pattern(),"","Newest");
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(),"","Stale replacement");
      h.assertTrue(data.note(owner,pattern()).equals("Newest")&&notice.contains("changed or is missing")&&notice.contains("no newer note was overwritten"),"Stale annotation overwrote newer edit");h.succeed();
   }
   @GameTest(template="empty") public static void forgedPatternStatisticsCannotEditMatchingSavedSequence(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();data.pin(owner,pattern());
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.ANNOTATE,newer(),List.of(),"","Wrong observation");
      h.assertTrue(data.note(owner,pattern()).isEmpty()&&notice.contains("changed or is missing"),"Matching key bypassed exact observation CAS");h.succeed();
   }
   @GameTest(template="empty") public static void anotherPlayerCannotAnnotateOwnersBookmark(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var other=UUID.randomUUID();data.pin(owner,pattern());
      RequestSpellNotebookPacket.applyAction(data,other,RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(),"","Forged");
      h.assertTrue(data.note(owner,pattern()).isEmpty()&&data.rows(other).isEmpty(),"Annotation leaked player ownership");h.succeed();
   }
   @GameTest(template="empty") public static void annotationCannotCreateBookmarkOrCastEvidence(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();var before=data.save(new CompoundTag());
      String notice=RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(pattern()),"","Invented");
      h.assertTrue(data.rows(owner).isEmpty()&&before.equals(data.save(new CompoundTag()))&&notice.contains("missing"),"Retained pattern implicitly pinned by annotation");h.succeed();
   }
   @GameTest(template="empty") public static void readOnlyAnnotationPreservesStoredRoot(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);var data=SpellNotebookBookmarks.load(root);
      String notice=RequestSpellNotebookPacket.applyAction(data,UUID.randomUUID(),RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(),"","No mutation");
      h.assertTrue(data.save(new CompoundTag()).equals(root)&&notice.contains("preserved read-only"),"Read-only annotation altered storage");h.succeed();
   }
   @GameTest(template="empty") public static void emptyReplacementClearsOnlyMatchingCurrentAnnotation(GameTestHelper h){
      var data=new SpellNotebookBookmarks();var owner=UUID.randomUUID();data.pin(owner,pattern());data.annotate(owner,pattern(),"","Clear me");
      RequestSpellNotebookPacket.applyAction(data,owner,RequestSpellNotebookPacket.Action.ANNOTATE,pattern(),List.of(),"Clear me","");
      h.assertTrue(data.note(owner,pattern()).isEmpty()&&data.rows(owner).equals(List.of(pattern())),"Clear removed bookmark or retained note");h.succeed();
   }
   @GameTest(template="empty") public static void snapshotNotesRoundTripAlignedWithHistoricalBookmarks(GameTestHelper h){
      var p=snapshot(List.of("My theory"));var b=buffer();try{SpellNotebookSnapshotPacket.encode(p,b);var decoded=SpellNotebookSnapshotPacket.decode(b);
         h.assertTrue(p.equals(decoded)&&decoded.noteFor(pattern()).equals("My theory")&&decoded.noteFor(newer()).isEmpty()&&b.readableBytes()==0,"Snapshot note lost exact bookmark alignment");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void snapshotRejectsUnalignedAndUnsafeNotes(GameTestHelper h){
      rejects(h,()->snapshot(List.of()));rejects(h,()->snapshot(List.of("One","Two")));rejects(h,()->snapshot(List.of("\u00a7cunsafe")));rejects(h,()->snapshot(List.of("x".repeat(161))));h.succeed();
   }
   @GameTest(template="empty") public static void legacySnapshotConstructorsCreateAlignedEmptyNotes(GameTestHelper h){
      var id=UUID.randomUUID();var empty=new SpellNotebookSnapshotPacket(id,id,0,0,false,List.of());var saved=new SpellNotebookSnapshotPacket(id,id,0,0,false,List.of(),List.of(pattern()),false,"");
      h.assertTrue(empty.bookmarkNotes().isEmpty()&&saved.bookmarkNotes().equals(List.of(""))&&saved.noteFor(pattern()).isEmpty(),"Legacy snapshots omitted note alignment");h.succeed();
   }
   @GameTest(template="empty") public static void annotationSnapshotCopiesMutableNotes(GameTestHelper h){
      var notes=new ArrayList<>(List.of("Keep"));var p=snapshot(notes);notes.clear();boolean immutable=false;try{p.bookmarkNotes().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(p.bookmarkNotes().equals(List.of("Keep"))&&immutable,"Caller mutated snapshot notes");h.succeed();
   }
   @GameTest(template="empty") public static void snapshotDecoderRejectsExcessiveNoteCountBeforeReadingText(GameTestHelper h){
      var p=snapshot(List.of(""));var b=buffer();try{SpellNotebookSnapshotPacket.encode(p,b);b.writerIndex(b.writerIndex()-2);b.writeVarInt(9);rejects(h,()->SpellNotebookSnapshotPacket.decode(b));}finally{b.release();}h.succeed();
   }
}
