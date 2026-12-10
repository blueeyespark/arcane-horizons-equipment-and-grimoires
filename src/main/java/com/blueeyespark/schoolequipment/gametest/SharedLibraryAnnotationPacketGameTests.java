package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SharedLibraryAnnotationPacketGameTests {
   private static SpellCombinationNotebook.Pattern pattern(){return new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test","a"),new ResourceLocation("test","b")),List.of(5),1,20,new ResourceLocation("minecraft","overworld"));}
   private static SharedResearchLibrary.Entry entry(SharedResearchLibrary.Status status){return new SharedResearchLibrary.Entry(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),"Sender",pattern(),"Sender's original note",25,status);}
   private static RequestSharedLibraryPacket request(RequestSharedLibraryPacket.Action action,UUID id,SpellCombinationNotebook.Pattern pattern,String expected,String name,String replacement){return new RequestSharedLibraryPacket(UUID.randomUUID(),UUID.randomUUID(),3,action,id,pattern,expected,name,replacement);}
   private static SharedLibrarySnapshotPacket snapshot(List<SharedResearchLibrary.Entry> entries,List<SharedLibrarySnapshotPacket.Annotation> annotations){return new SharedLibrarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),3,entries,List.of(),annotations,4,false,false,"");}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid annotation payload accepted");}

   @GameTest(template="empty") public static void annotationRequestRoundTripPreservesCompareAndReplace(GameTestHelper h){
      var p=request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,"Earlier private note","","New private note");var b=buffer();
      try{RequestSharedLibraryPacket.encode(p,b);h.assertTrue(p.equals(RequestSharedLibraryPacket.decode(b))&&b.readableBytes()==0,"Annotation request changed on wire");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void annotationRequestAllowsClearingAndExactLength(GameTestHelper h){
      var p=request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,"x".repeat(160),"","");
      h.assertTrue(p.expectedNote().length()==160&&p.newNote().isEmpty(),"Clearing an annotation or full expected note rejected");
      h.assertTrue(request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,"","","x".repeat(160)).newNote().length()==160,"Annotation boundary rejected");h.succeed();
   }
   @GameTest(template="empty") public static void annotationRequestsRejectContradictoryActorFields(GameTestHelper h){
      rejects(h,()->request(RequestSharedLibraryPacket.Action.ANNOTATE,RequestSharedLibraryPacket.NONE,null,"","","note"));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),pattern(),"","","note"));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,"","OtherPlayer","note"));h.succeed();
   }
   @GameTest(template="empty") public static void annotationRequestsRejectUnsafeExpectedAndReplacementText(GameTestHelper h){
      for(String note:List.of(" padded","trailing ","bad\nline","\u00a7cColor","x".repeat(161),"hidden\u200Btext")){
         rejects(h,()->request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,note,"","safe"));
         rejects(h,()->request(RequestSharedLibraryPacket.Action.ANNOTATE,UUID.randomUUID(),null,"","",note));
      }h.succeed();
   }
   @GameTest(template="empty") public static void otherLibraryActionsCannotCarryPrivateAnnotations(GameTestHelper h){
      for(var action:List.of(RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.Action.SHARE,RequestSharedLibraryPacket.Action.ACCEPT,RequestSharedLibraryPacket.Action.REMOVE))
         rejects(h,()->request(action,action==RequestSharedLibraryPacket.Action.REQUEST||action==RequestSharedLibraryPacket.Action.SHARE?RequestSharedLibraryPacket.NONE:UUID.randomUUID(),action==RequestSharedLibraryPacket.Action.SHARE?pattern():null,"",action==RequestSharedLibraryPacket.Action.SHARE?"Recipient":"","private"));
      h.succeed();
   }
   @GameTest(template="empty") public static void annotationSnapshotRoundTripKeepsSourceAndPrivateNotesSeparate(GameTestHelper h){
      var row=entry(SharedResearchLibrary.Status.ACCEPTED);var p=snapshot(List.of(row),List.of(new SharedLibrarySnapshotPacket.Annotation(row.id(),"My private finding")));var b=buffer();
      try{SharedLibrarySnapshotPacket.encode(p,b);var decoded=SharedLibrarySnapshotPacket.decode(b);h.assertTrue(decoded.equals(p)&&b.readableBytes()==0&&decoded.entries().get(0).note().equals("Sender's original note")&&decoded.annotationFor(row.id()).equals("My private finding")&&decoded.annotationFor(UUID.randomUUID()).isEmpty()&&decoded.annotationFor(null).isEmpty(),"Private note replaced original text or escaped entry binding");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void annotationSnapshotsRejectPendingAndUnknownEntryReferences(GameTestHelper h){
      var pending=entry(SharedResearchLibrary.Status.PENDING);rejects(h,()->snapshot(List.of(pending),List.of(new SharedLibrarySnapshotPacket.Annotation(pending.id(),"private"))));
      var kept=entry(SharedResearchLibrary.Status.ACCEPTED);rejects(h,()->snapshot(List.of(kept),List.of(new SharedLibrarySnapshotPacket.Annotation(UUID.randomUUID(),"private"))));h.succeed();
   }
   @GameTest(template="empty") public static void annotationSnapshotsRejectDuplicateIdsAndOversizedCounts(GameTestHelper h){
      var kept=entry(SharedResearchLibrary.Status.ACCEPTED);var note=new SharedLibrarySnapshotPacket.Annotation(kept.id(),"private");
      rejects(h,()->snapshot(List.of(kept),List.of(note,note)));rejects(h,()->snapshot(List.of(),List.of(note)));h.succeed();
   }
   @GameTest(template="empty") public static void annotationRowsRejectZeroIdsEmptyAndUnsafeNotes(GameTestHelper h){
      rejects(h,()->new SharedLibrarySnapshotPacket.Annotation(RequestSharedLibraryPacket.NONE,"private"));
      for(String note:List.of(""," padded","bad\nline","x".repeat(161)))rejects(h,()->new SharedLibrarySnapshotPacket.Annotation(UUID.randomUUID(),note));
      h.assertTrue(new SharedLibrarySnapshotPacket.Annotation(UUID.randomUUID(),"x".repeat(160)).note().length()==160,"Full private annotation rejected");h.succeed();
   }
   @GameTest(template="empty") public static void annotationListsAreImmutableAndReadonlySnapshotsHideThem(GameTestHelper h){
      var kept=entry(SharedResearchLibrary.Status.ACCEPTED);var notes=new ArrayList<>(List.of(new SharedLibrarySnapshotPacket.Annotation(kept.id(),"private")));var p=snapshot(List.of(kept),notes);notes.clear();
      h.assertTrue(p.annotations().size()==1,"Private notes alias producer list");rejects(h,()->p.annotations().clear());
      rejects(h,()->new SharedLibrarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),0,List.of(),List.of(),p.annotations(),0,true,true,"Unavailable"));h.succeed();
   }
   @GameTest(template="empty") public static void annotationWireCountIsBoundedBeforeRowsAllocation(GameTestHelper h){
      var b=buffer();try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(0);b.writeVarInt(4);b.writeBoolean(false);b.writeBoolean(false);b.writeUtf("");b.writeVarInt(0);b.writeVarInt(0);b.writeVarInt(17);rejects(h,()->SharedLibrarySnapshotPacket.decode(b));}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void legacyConstructorsCarryNoPrivateAnnotation(GameTestHelper h){
      var row=entry(SharedResearchLibrary.Status.ACCEPTED);var p=new SharedLibrarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1,List.of(row),List.of(),4,false,false,"");
      var r=new RequestSharedLibraryPacket(UUID.randomUUID(),UUID.randomUUID(),0,RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.NONE,null,"","");
      h.assertTrue(p.annotations().isEmpty()&&p.annotationFor(row.id()).isEmpty()&&r.newNote().isEmpty(),"Legacy constructor invented a private annotation");h.succeed();
   }
}
