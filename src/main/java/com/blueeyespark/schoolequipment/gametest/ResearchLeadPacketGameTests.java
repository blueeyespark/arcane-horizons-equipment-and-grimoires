package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchLeadPacketGameTests {
   private static final String CONTRACT="test:finished";
   private static final ResourceLocation LEAD=ResourceLocation.tryParse("test:lead");
   private static ResearchLeads.Definition definition(String path){return new ResearchLeads.Definition(ResourceLocation.tryParse("test:"+path),"A research lead","Review the evidence before choosing the next contract.",CONTRACT,1,ResearchLeads.Destination.CONTRACTS);}
   private static Map<ResourceLocation,ResearchLeads.Definition> catalog(){return Map.of(LEAD,definition("lead"));}
   private static ResearchContracts.Definition contract(){return new ResearchContracts.Definition(CONTRACT,"A contract","Perform one verified cast.",1,ResearchContracts.Objective.PRACTICE,"",1);}
   private static Map<String,ResearchContracts.Definition> contracts(){return Map.of(CONTRACT,contract());}
   private static ResearchContracts completed(UUID owner){var data=new ResearchContracts();data.accept(owner,CONTRACT,0,contracts());data.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",1,1,contracts());return data;}
   private static FakePlayer actor(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"LeadTester"));}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid research-lead payload accepted");}
   private static RequestResearchLeadsPacket request(RequestResearchLeadsPacket.Action action,String id){return new RequestResearchLeadsPacket(UUID.randomUUID(),UUID.randomUUID(),0,action,id);}
   private static ResearchLeads.Row row(String id,boolean read,boolean pinned,boolean available){return new ResearchLeads.Row(new ResearchLeads.Lead(definition(id),20,read,pinned),available);}
   private static ResearchLeadsSnapshotPacket snapshot(int revision,List<ResearchLeads.Row> rows,boolean readOnly){return new ResearchLeadsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),revision,rows,readOnly,"");}

   @GameTest(template="empty") public static void researchLeadRequestsRoundTripEveryAction(GameTestHelper h){
      var b=buffer();try{for(var action:RequestResearchLeadsPacket.Action.values()){
         var p=request(action,action==RequestResearchLeadsPacket.Action.REQUEST?"":"test:lead");RequestResearchLeadsPacket.encode(p,b);
         h.assertTrue(p.equals(RequestResearchLeadsPacket.decode(b))&&b.readableBytes()==0,"Lead request changed in transit");b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadRequestsRejectMissingOrNoncanonicalTargets(GameTestHelper h){
      rejects(h,()->request(RequestResearchLeadsPacket.Action.REQUEST,"test:lead"));
      for(String id:List.of("","lead","test:","Test:lead","test:"+"x".repeat(192)))rejects(h,()->request(RequestResearchLeadsPacket.Action.PIN,id));
      rejects(h,()->new RequestResearchLeadsPacket(new UUID(0,0),UUID.randomUUID(),0,RequestResearchLeadsPacket.Action.REQUEST,""));
      rejects(h,()->new RequestResearchLeadsPacket(UUID.randomUUID(),new UUID(0,0),0,RequestResearchLeadsPacket.Action.REQUEST,""));
      rejects(h,()->new RequestResearchLeadsPacket(UUID.randomUUID(),UUID.randomUUID(),-1,RequestResearchLeadsPacket.Action.REQUEST,""));h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSnapshotRoundTripsFrozenAndArchivedClues(GameTestHelper h){
      var p=snapshot(8,List.of(row("first",false,true,true),row("second",true,false,false)),false);var b=buffer();
      try{ResearchLeadsSnapshotPacket.encode(p,b);h.assertTrue(p.equals(ResearchLeadsSnapshotPacket.decode(b))&&b.readableBytes()==0,"Frozen clue/read/pin/availability changed on wire");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSnapshotRequiresExactOutstandingIdentity(GameTestHelper h){
      var p=snapshot(0,List.of(),false);h.assertTrue(p.matches(p.bookId(),p.requestId())&&!p.matches(UUID.randomUUID(),p.requestId())&&!p.matches(p.bookId(),UUID.randomUUID())&&!p.matches(p.bookId(),null),"Unrelated lead response matched");h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSnapshotsRejectDuplicateIdsAndImpossibleRevisions(GameTestHelper h){
      var row=row("one",false,false,true);rejects(h,()->snapshot(2,List.of(row,row),false));rejects(h,()->snapshot(0,List.of(row),false));rejects(h,()->snapshot(-1,List.of(),false));rejects(h,()->snapshot(1,List.of(row),true));h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSnapshotsBoundRowsAndPins(GameTestHelper h){
      List<ResearchLeads.Row> rows=new ArrayList<>();for(int i=0;i<33;i++)rows.add(row("lead"+i,false,false,true));rejects(h,()->snapshot(33,rows,false));
      List<ResearchLeads.Row> pinned=new ArrayList<>();for(int i=0;i<9;i++)pinned.add(row("pin"+i,false,true,true));rejects(h,()->snapshot(9,pinned,false));h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadWireBoundsBeforeAllocatingRecords(GameTestHelper h){
      var b=buffer();try{for(int count:new int[]{-1,33}){
         b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(33);b.writeBoolean(false);b.writeUtf("");b.writeVarInt(count);
         rejects(h,()->ResearchLeadsSnapshotPacket.decode(b));b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSnapshotsAreImmutableAndUnavailableDoesNotInventClues(GameTestHelper h){
      var rows=new ArrayList<>(List.of(row("one",false,false,true)));var p=snapshot(1,rows,false);rows.clear();
      h.assertTrue(p.rows().size()==1,"Lead snapshot aliases its producer");rejects(h,()->p.rows().clear());
      var unavailable=snapshot(0,List.of(),true);var b=buffer();try{ResearchLeadsSnapshotPacket.encode(unavailable,b);h.assertTrue(unavailable.equals(ResearchLeadsSnapshotPacket.decode(b)),"Unavailable snapshot invented records");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void discoverOwnedUsesOnlyLiveActorsCompletedContracts(GameTestHelper h){
      var actor=actor(h);var other=UUID.randomUUID();var source=completed(other);var data=new ResearchLeads();
      RequestResearchLeadsPacket.discoverOwned(actor,data,source,contracts(),catalog(),10);
      h.assertTrue(data.rows(actor.getUUID(),catalog()).isEmpty()&&data.revision(actor.getUUID())==0,"Another player's contract unlocked the actor's clue");
      source=completed(actor.getUUID());h.assertTrue(RequestResearchLeadsPacket.discoverOwned(actor,data,source,contracts(),catalog(),10).changed()
         &&data.rows(actor.getUUID(),catalog()).size()==1&&data.rows(other,catalog()).isEmpty(),"Owned discovery failed or leaked to another player");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedContractsCannotCreateLeadsOrEraseExistingOnes(GameTestHelper h){
      var actor=actor(h);var valid=completed(actor.getUUID());var root=valid.save(new CompoundTag());root.putInt("Version",99);var unsupported=ResearchContracts.load(root);var data=new ResearchLeads();
      h.assertTrue(unsupported.readOnly()&&!RequestResearchLeadsPacket.discoverOwned(actor,data,unsupported,contracts(),catalog(),10).changed()&&data.rows(actor.getUUID(),catalog()).isEmpty(),"Future contract data authorized a clue");
      RequestResearchLeadsPacket.discoverOwned(actor,data,valid,contracts(),catalog(),10);
      h.assertTrue(!RequestResearchLeadsPacket.discoverOwned(actor,data,unsupported,contracts(),catalog(),20).changed()&&data.rows(actor.getUUID(),catalog()).size()==1
         &&RequestResearchLeadsPacket.applyMutation(actor,data,data.revision(actor.getUUID()),RequestResearchLeadsPacket.Action.PIN,LEAD).changed(),"Unsupported source erased or blocked private saved leads");h.succeed();
   }
   @GameTest(template="empty") public static void partiallyDecodedUnsupportedContractsDoNotRevealClues(GameTestHelper h){
      var actor=actor(h);var root=completed(actor.getUUID()).save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).add(new CompoundTag());
      var source=ResearchContracts.load(root);var data=new ResearchLeads();
      h.assertTrue(source.readOnly()&&source.rows(actor.getUUID(),contracts()).isEmpty()
         &&!RequestResearchLeadsPacket.discoverOwned(actor,data,source,contracts(),catalog(),10).changed()&&data.rows(actor.getUUID(),catalog()).isEmpty(),"Partially decoded preserved contracts leaked discovery evidence");h.succeed();
   }
   @GameTest(template="empty") public static void leadMutationCannotUseAnotherActorsEntryOrStaleRevision(GameTestHelper h){
      var owner=actor(h);var other=actor(h);var data=new ResearchLeads();RequestResearchLeadsPacket.discoverOwned(owner,data,completed(owner.getUUID()),contracts(),catalog(),10);
      var before=data.save(new CompoundTag());
      h.assertTrue(!RequestResearchLeadsPacket.applyMutation(other,data,1,RequestResearchLeadsPacket.Action.PIN,LEAD).changed()
         &&!RequestResearchLeadsPacket.applyMutation(owner,data,0,RequestResearchLeadsPacket.Action.PIN,LEAD).changed()&&before.equals(data.save(new CompoundTag())),"Wrong actor or stale revision changed lead state");h.succeed();
   }
   @GameTest(template="empty") public static void leadMutationRejectsDeadActorAndRequestBypass(GameTestHelper h){
      var owner=actor(h);var data=new ResearchLeads();RequestResearchLeadsPacket.discoverOwned(owner,data,completed(owner.getUUID()),contracts(),catalog(),10);var before=data.save(new CompoundTag());
      h.assertTrue(!RequestResearchLeadsPacket.applyMutation(owner,data,1,RequestResearchLeadsPacket.Action.REQUEST,LEAD).success(),"Discovery bypass accepted as mutation");
      owner.setHealth(0);h.assertTrue(!RequestResearchLeadsPacket.applyMutation(owner,data,1,RequestResearchLeadsPacket.Action.PIN,LEAD).success()&&before.equals(data.save(new CompoundTag())),"Dead actor changed lead state");h.succeed();
   }
}
