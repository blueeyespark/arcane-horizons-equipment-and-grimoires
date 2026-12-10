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
public final class SharedLibraryPacketGameTests {
   private static SpellCombinationNotebook.Pattern pattern(){return new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test:a"),new ResourceLocation("test:b")),List.of(10),1,20,new ResourceLocation("minecraft:overworld"));}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid shared-library payload accepted");}
   private static RequestSharedLibraryPacket request(RequestSharedLibraryPacket.Action action,UUID entry,SpellCombinationNotebook.Pattern pattern,String note,String name){return new RequestSharedLibraryPacket(UUID.randomUUID(),UUID.randomUUID(),0,action,entry,pattern,note,name);}
   private static SharedResearchLibrary.Entry entry(UUID recipient){return new SharedResearchLibrary.Entry(UUID.randomUUID(),UUID.randomUUID(),recipient,"Sender",pattern(),"Observed order only",30,SharedResearchLibrary.Status.PENDING);}
   private static SharedLibrarySnapshotPacket snapshot(int revision,List<SharedResearchLibrary.Entry> entries,List<SharedLibrarySnapshotPacket.Source> sources,int quota,boolean readOnly,boolean sourceReadOnly){return new SharedLibrarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),revision,entries,sources,quota,readOnly,sourceReadOnly,"");}
   @GameTest(template="empty") public static void libraryRequestsRoundTripAllActions(GameTestHelper h){
      var b=buffer();try{for(var action:RequestSharedLibraryPacket.Action.values()){
         boolean share=action==RequestSharedLibraryPacket.Action.SHARE,change=action==RequestSharedLibraryPacket.Action.ACCEPT||action==RequestSharedLibraryPacket.Action.REMOVE||action==RequestSharedLibraryPacket.Action.ANNOTATE;
         var p=request(action,change?UUID.randomUUID():RequestSharedLibraryPacket.NONE,share?pattern():null,share?"A note":"",share?"Recipient":"");
         RequestSharedLibraryPacket.encode(p,b);h.assertTrue(p.equals(RequestSharedLibraryPacket.decode(b))&&b.readableBytes()==0,"Library request changed on wire");b.clear();
      }}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void libraryActionsRejectContradictoryFields(GameTestHelper h){
      rejects(h,()->request(RequestSharedLibraryPacket.Action.REQUEST,UUID.randomUUID(),null,"",""));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.ACCEPT,RequestSharedLibraryPacket.NONE,null,"",""));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.REMOVE,UUID.randomUUID(),pattern(),"",""));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.SHARE,UUID.randomUUID(),pattern(),"","Recipient"));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.SHARE,RequestSharedLibraryPacket.NONE,null,"","Recipient"));
      rejects(h,()->request(RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.NONE,null,"secret",""));h.succeed();
   }
   @GameTest(template="empty") public static void libraryShareRejectsUnsafeProseAndTargets(GameTestHelper h){
      for(String name:new String[]{""," "," Recipient","Recipient\n","\u00a7cRecipient","x".repeat(49)})rejects(h,()->request(RequestSharedLibraryPacket.Action.SHARE,RequestSharedLibraryPacket.NONE,pattern(),"",name));
      for(String note:new String[]{"\u00a7cText","Text\n"," Text","x".repeat(161)})rejects(h,()->request(RequestSharedLibraryPacket.Action.SHARE,RequestSharedLibraryPacket.NONE,pattern(),note,"Recipient"));h.succeed();
   }
   @GameTest(template="empty") public static void libraryRequestsRejectZeroAndNegativeIdentity(GameTestHelper h){
      rejects(h,()->new RequestSharedLibraryPacket(RequestSharedLibraryPacket.NONE,UUID.randomUUID(),0,RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.NONE,null,"",""));
      rejects(h,()->new RequestSharedLibraryPacket(UUID.randomUUID(),RequestSharedLibraryPacket.NONE,0,RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.NONE,null,"",""));
      rejects(h,()->new RequestSharedLibraryPacket(UUID.randomUUID(),UUID.randomUUID(),-1,RequestSharedLibraryPacket.Action.REQUEST,RequestSharedLibraryPacket.NONE,null,"",""));h.succeed();
   }
   @GameTest(template="empty") public static void librarySnapshotRoundTripAndRequestBinding(GameTestHelper h){
      var p=snapshot(1,List.of(entry(UUID.randomUUID())),List.of(new SharedLibrarySnapshotPacket.Source(pattern(),"My note")),3,false,false);var b=buffer();
      try{SharedLibrarySnapshotPacket.encode(p,b);var decoded=SharedLibrarySnapshotPacket.decode(b);h.assertTrue(p.equals(decoded)&&b.readableBytes()==0&&p.matches(p.bookId(),p.requestId())&&!p.matches(p.bookId(),null)&&!p.matches(p.bookId(),UUID.randomUUID())&&!p.matches(UUID.randomUUID(),p.requestId()),"Shared-library snapshot identity changed or stale response accepted");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void librarySnapshotsEnforceOneRecipientAndUniqueIds(GameTestHelper h){
      var row=entry(UUID.randomUUID());rejects(h,()->snapshot(2,List.of(row,row),List.of(),4,false,false));
      rejects(h,()->snapshot(2,List.of(row,entry(UUID.randomUUID())),List.of(),4,false,false));
      rejects(h,()->snapshot(0,List.of(row),List.of(),4,false,false));h.succeed();
   }
   @GameTest(template="empty") public static void libraryReadonlySnapshotsHideUnconfirmedRecordsAndQuota(GameTestHelper h){
      rejects(h,()->snapshot(1,List.of(entry(UUID.randomUUID())),List.of(),0,true,false));
      rejects(h,()->snapshot(0,List.of(),List.of(),4,true,false));
      rejects(h,()->snapshot(0,List.of(),List.of(new SharedLibrarySnapshotPacket.Source(pattern(),"")),0,false,true));h.succeed();
   }
   @GameTest(template="empty") public static void librarySourcesRejectDuplicateStableKeys(GameTestHelper h){
      var source=new SharedLibrarySnapshotPacket.Source(pattern(),"");var newer=new SpellCombinationNotebook.Pattern(pattern().spells(),List.of(5),2,50,pattern().dimension());
      rejects(h,()->snapshot(0,List.of(),List.of(source,new SharedLibrarySnapshotPacket.Source(newer,"new")),4,false,false));h.succeed();
   }
   @GameTest(template="empty") public static void libraryListsAreDefensiveAndQuotaBounded(GameTestHelper h){
      var rows=new ArrayList<>(List.of(entry(UUID.randomUUID())));var sources=new ArrayList<>(List.of(new SharedLibrarySnapshotPacket.Source(pattern(),"")));var p=snapshot(1,rows,sources,4,false,false);rows.clear();sources.clear();
      h.assertTrue(p.entries().size()==1&&p.sources().size()==1,"Mutable library lists leaked");rejects(h,()->p.entries().clear());rejects(h,()->p.sources().clear());
      rejects(h,()->snapshot(0,List.of(),List.of(),5,false,false));rejects(h,()->snapshot(0,List.of(),List.of(),-1,false,false));h.succeed();
   }
   @GameTest(template="empty") public static void librarySourceProofRequiresActualOwnerAndExactSavedEvidence(GameTestHelper h){
      var sources=new SpellNotebookBookmarks();UUID owner=UUID.randomUUID(),other=UUID.randomUUID();var saved=pattern();sources.pin(owner,saved);sources.annotate(owner,saved,"","My note");
      h.assertTrue(RequestSharedLibraryPacket.ownsSource(sources,owner,saved,"My note"),"Own saved evidence rejected");
      h.assertTrue(!RequestSharedLibraryPacket.ownsSource(sources,other,saved,"My note")&&!RequestSharedLibraryPacket.ownsSource(sources,owner,saved,"")&&!RequestSharedLibraryPacket.ownsSource(sources,owner,new SpellCombinationNotebook.Pattern(saved.spells(),List.of(5),2,40,saved.dimension()),"My note"),"Copied, stale note or sequence-key-only evidence accepted");h.succeed();
   }
   @GameTest(template="empty") public static void libraryRemovedAndReadonlySourcesCannotBeShared(GameTestHelper h){
      var sources=new SpellNotebookBookmarks();UUID owner=UUID.randomUUID();var saved=pattern();sources.pin(owner,saved);sources.remove(owner,saved);
      h.assertTrue(!RequestSharedLibraryPacket.ownsSource(sources,owner,saved,""),"Removed source accepted");var future=new net.minecraft.nbt.CompoundTag();future.putInt("Version",999);var preserved=SpellNotebookBookmarks.load(future);
      h.assertTrue(preserved.readOnly()&&!RequestSharedLibraryPacket.ownsSource(preserved,owner,saved,""),"Preserved source accepted");h.succeed();
   }
   @GameTest(template="empty") public static void libraryShareUsesLiveActorAndDoesNotGrantRecipientCasts(GameTestHelper h){
      var actor=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"LibraryActor"));var recipient=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"LibraryReader"));actor.setHealth(20);var sources=new SpellNotebookBookmarks();var data=new SharedResearchLibrary();sources.pin(actor.getUUID(),pattern());
      try{var result=RequestSharedLibraryPacket.applyShare(actor,recipient,data,sources,pattern(),"");h.assertTrue(result.success()&&data.rows(actor.getUUID()).isEmpty()&&data.rows(recipient.getUUID()).size()==1&&data.rows(recipient.getUUID()).get(0).sender().equals(actor.getUUID())&&sources.rows(recipient.getUUID()).isEmpty(),"Share copied source ownership or invented recipient observations");}finally{actor.discard();recipient.discard();}h.succeed();
   }
   @GameTest(template="empty") public static void libraryDeadActorAndUnknownRecipientCannotConsumeQuota(GameTestHelper h){
      var actor=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"DeadLibrary"));var data=new SharedResearchLibrary();var sources=new SpellNotebookBookmarks();sources.pin(actor.getUUID(),pattern());actor.setHealth(0);
      try{
         h.assertTrue(!RequestSharedLibraryPacket.applyShare(actor,null,data,sources,pattern(),"").success(),"Dead actor shared research");actor.setHealth(20);
         h.assertTrue(!RequestSharedLibraryPacket.applyShare(actor,null,data,sources,pattern(),"").success()
            &&!RequestSharedLibraryPacket.applyShare(actor,actor,data,sources,pattern(),"").success()
            &&data.sharesRemaining(actor.getUUID(),h.getLevel().getGameTime())==4,"Unknown/self recipient or rejected actor consumed library quota");
      }finally{actor.discard();}h.succeed();
   }
   @GameTest(template="empty") public static void libraryOversizedWireCountsRejectBeforeAllocation(GameTestHelper h){var b=buffer();try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(17);b.writeVarInt(4);b.writeBoolean(false);b.writeBoolean(false);b.writeUtf("");b.writeVarInt(17);rejects(h,()->SharedLibrarySnapshotPacket.decode(b));}finally{b.release();}h.succeed();}
}
