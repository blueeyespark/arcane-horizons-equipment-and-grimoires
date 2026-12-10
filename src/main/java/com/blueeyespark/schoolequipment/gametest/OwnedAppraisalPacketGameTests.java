package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.OwnedAppraisalCatalog;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class OwnedAppraisalPacketGameTests {
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static OwnedAppraisalCatalog.Row row(int index,int count){return new OwnedAppraisalCatalog.Row(index,new ResourceLocation("minecraft","bookshelf"),"Bookshelf","Inventory 1",count);}
   private static OwnedAppraisalSnapshotPacket snapshot(List<OwnedAppraisalCatalog.Row> rows,String notice){return new OwnedAppraisalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),rows,notice);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Malformed appraisal packet accepted");}
   private static void header(FriendlyByteBuf b,int count){b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(count);}
   @GameTest(template="empty") public static void catalogueRequestContainsOnlyBookAndCorrelationIdentity(GameTestHelper h){
      var p=new RequestOwnedAppraisalCatalogPacket(UUID.randomUUID(),UUID.randomUUID());var b=buffer();
      try{RequestOwnedAppraisalCatalogPacket.encode(p,b);h.assertTrue(b.readableBytes()==32&&p.equals(RequestOwnedAppraisalCatalogPacket.decode(b))&&b.readableBytes()==0,"Catalogue request accepts client inventory");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void inspectionRequestRoundTripsAllComparisonSlotChoices(GameTestHelper h){
      var b=buffer();try{for(int slot=-1;slot<EquipmentSlot.values().length;slot++){
         var p=new RequestOwnedAppraisalPacket(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),127,slot);RequestOwnedAppraisalPacket.encode(p,b);
         h.assertTrue(p.equals(RequestOwnedAppraisalPacket.decode(b))&&b.readableBytes()==0,"Owned selection changed on wire");b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void inspectionRequestRejectsOutOfBoundIndicesAndSlots(GameTestHelper h){
      var id=UUID.randomUUID();for(int index:new int[]{-1,128,Integer.MAX_VALUE})rejects(h,()->new RequestOwnedAppraisalPacket(id,id,id,index,-1));
      for(int slot:new int[]{-2,EquipmentSlot.values().length,Integer.MAX_VALUE})rejects(h,()->new RequestOwnedAppraisalPacket(id,id,id,0,slot));h.succeed();
   }
   @GameTest(template="empty") public static void inspectionDecodeAppliesSameBounds(GameTestHelper h){
      var b=buffer();try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(128);b.writeVarInt(-1);rejects(h,()->RequestOwnedAppraisalPacket.decode(b));}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void catalogueSnapshotRoundTripsWithTokenAndExactCounts(GameTestHelper h){
      var p=snapshot(List.of(row(0,64),row(1,OwnedAppraisalCatalog.MAX_COUNT)),"Owned catalogue only.");var b=buffer();
      try{OwnedAppraisalSnapshotPacket.encode(p,b);h.assertTrue(p.equals(OwnedAppraisalSnapshotPacket.decode(b))&&b.readableBytes()==0,"Catalogue lost token/count/correlation");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void catalogueSnapshotDefensivelyCopiesRows(GameTestHelper h){
      var rows=new ArrayList<>(List.of(row(0,1)));var p=snapshot(rows,"");rows.clear();boolean immutable=false;try{p.rows().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(p.rows().size()==1&&immutable,"Caller mutated catalogue");h.succeed();
   }
   @GameTest(template="empty") public static void catalogueRejectsMissingDuplicateAndReorderedIndices(GameTestHelper h){
      rejects(h,()->snapshot(List.of(row(1,1)),""));rejects(h,()->snapshot(List.of(row(0,1),row(0,1)),""));rejects(h,()->snapshot(List.of(row(1,1),row(0,1)),""));h.succeed();
   }
   @GameTest(template="empty") public static void catalogueRejectsNonpositiveAndOversizedCounts(GameTestHelper h){
      for(int count:new int[]{-1,0,OwnedAppraisalCatalog.MAX_COUNT+1,Integer.MAX_VALUE})rejects(h,()->snapshot(List.of(row(0,count)),""));h.succeed();
   }
   @GameTest(template="empty") public static void catalogueBoundAllows128AndRejects129Rows(GameTestHelper h){
      var rows=new ArrayList<OwnedAppraisalCatalog.Row>();for(int i=0;i<128;i++)rows.add(row(i,1));h.assertTrue(snapshot(rows,"").rows().size()==128,"Maximum catalogue rejected");rows.add(row(0,1));rejects(h,()->snapshot(rows,""));h.succeed();
   }
   @GameTest(template="empty") public static void catalogueTextIsSanitizedAndBounded(GameTestHelper h){
      var r=new OwnedAppraisalCatalog.Row(0,new ResourceLocation("test","item"),OwnedAppraisalCatalog.clean(" \u00a7cItem\n\u202E safe ",96),OwnedAppraisalCatalog.clean("x".repeat(300),96),1);
      var p=snapshot(List.of(r),"\u00a7c"+"y".repeat(300));
      h.assertTrue(p.rows().get(0).name().equals("Item safe")&&p.rows().get(0).location().length()==96&&p.notice().length()==192,"Untrusted text unsafe or unbounded");h.succeed();
   }
   @GameTest(template="empty") public static void catalogueRejectsEmptyAndOversizedItemIdentity(GameTestHelper h){
      rejects(h,()->snapshot(List.of(new OwnedAppraisalCatalog.Row(0,new ResourceLocation("test",""),"Item","Slot",1)),""));
      rejects(h,()->snapshot(List.of(new OwnedAppraisalCatalog.Row(0,new ResourceLocation("test","x".repeat(193)),"Item","Slot",1)),""));h.succeed();
   }
   @GameTest(template="empty") public static void catalogueDecodeRejectsSizesBeforeAllocatingRows(GameTestHelper h){
      for(int count:new int[]{-1,129,Integer.MAX_VALUE}){var b=buffer();try{header(b,count);rejects(h,()->OwnedAppraisalSnapshotPacket.decode(b));}finally{b.release();}}h.succeed();
   }
   @GameTest(template="empty") public static void catalogueDecodeRejectsInvalidItemIds(GameTestHelper h){
      for(String id:new String[]{"bad id!","test:"}){var b=buffer();try{header(b,1);b.writeVarInt(0);b.writeUtf(id,192);rejects(h,()->OwnedAppraisalSnapshotPacket.decode(b));}finally{b.release();}}h.succeed();
   }
   @GameTest(template="empty") public static void catalogueDecodeRejectsDuplicateIndices(GameTestHelper h){
      var b=buffer();try{header(b,2);for(int i=0;i<2;i++){b.writeVarInt(0);b.writeUtf("minecraft:bookshelf",192);b.writeUtf("Bookshelf",96);b.writeUtf("Inventory",96);b.writeVarInt(1);}b.writeUtf("",192);rejects(h,()->OwnedAppraisalSnapshotPacket.decode(b));}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void catalogueCorrelationRejectsCrossBookStaleAndConsumedRequests(GameTestHelper h){
      var p=snapshot(List.of(),"No inspectable items.");h.assertTrue(p.matches(p.bookId(),p.requestId())&&!p.matches(p.bookId(),null)&&!p.matches(UUID.randomUUID(),p.requestId())&&!p.matches(p.bookId(),UUID.randomUUID()),"Catalogue ignored request identity");h.succeed();
   }
   @GameTest(template="empty") public static void emptyUnavailableCatalogueHasValidTokenAndReadableNotice(GameTestHelper h){
      var p=snapshot(List.of(),"Please wait a moment, then REFRESH.");var b=buffer();try{OwnedAppraisalSnapshotPacket.encode(p,b);var decoded=OwnedAppraisalSnapshotPacket.decode(b);
         h.assertTrue(decoded.rows().isEmpty()&&decoded.token()!=null&&!decoded.notice().isEmpty(),"Failure reply looked like usable catalogue");}finally{b.release();}h.succeed();
   }
}
