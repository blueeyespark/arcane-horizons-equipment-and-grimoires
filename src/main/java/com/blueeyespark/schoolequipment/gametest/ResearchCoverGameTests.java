package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchCoverGameTests{
   private static List<ResearchTrophies.Trophy> proof(){var d=new ResearchContracts.Definition("test:variety","Scholar","Distinct casting",1,ResearchContracts.Objective.CAST_VARIETY,"",1);return ResearchTrophies.observe(List.of(new ResearchContracts.Row(d,true,1,true)));}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid cover state accepted");}
   @GameTest(template="empty") public static void earnedCoversAndTitlesHaveIndependentSavedSelections(GameTestHelper h){
      var data=new ResearchCosmetics();UUID player=UUID.randomUUID();var proof=proof();
      h.assertTrue(data.change(player,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,proof)&&data.change(player,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.SPELL_SCHOLAR,proof),"Earned independent choices rejected");
      data=ResearchCosmetics.load(data.save(new CompoundTag()));
      h.assertTrue(!data.readOnly()&&data.selected(player,proof)==ResearchTrophies.Badge.RESEARCHER&&data.selectedCover(player,proof)==ResearchTrophies.Badge.SPELL_SCHOLAR,"Reload mixed title and cover");
      data.change(player,ResearchCosmetics.Action.CLEAR,null,proof);h.assertTrue(data.selectedCover(player,proof)==ResearchTrophies.Badge.SPELL_SCHOLAR&&data.selected(player,proof)==null,"Clearing title deleted cover");
      data.change(player,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,proof);data.change(player,ResearchCosmetics.Action.CLEAR_COVER,null,proof);
      h.assertTrue(data.selected(player,proof)==ResearchTrophies.Badge.RESEARCHER&&data.selectedCover(player,proof)==null,"Clearing cover deleted title");h.succeed();
   }
   @GameTest(template="empty") public static void oldTitlePreferencesMigrateWithoutInventingCover(GameTestHelper h){
      UUID player=UUID.randomUUID();var root=new CompoundTag();root.putInt("Version",1);var players=new ListTag();var row=new CompoundTag();row.putUUID("Player",player);row.putString("Badge","RESEARCHER");players.add(row);root.put("Players",players);
      var data=ResearchCosmetics.load(root);var saved=data.save(new CompoundTag());
      h.assertTrue(!data.readOnly()&&data.selected(player,proof())==ResearchTrophies.Badge.RESEARCHER&&data.selectedCover(player,proof())==null&&saved.getInt("Version")==ResearchCosmetics.VERSION&&!saved.getList("Players",Tag.TAG_COMPOUND).getCompound(0).contains("Cover"),"Old title migration lost state or granted cover");h.succeed();
   }
   @GameTest(template="empty") public static void coverEligibilityIsActorOwnedAndUnearnedChangesPreservePriorChoice(GameTestHelper h){
      var data=new ResearchCosmetics();UUID player=UUID.randomUUID(),other=UUID.randomUUID();var proof=proof();data.change(player,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.RESEARCHER,proof);var before=data.save(new CompoundTag());
      h.assertTrue(!data.change(player,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.FABRICATOR,proof)&&before.equals(data.save(new CompoundTag()))&&data.selectedCover(other,proof)==null,"Unearned cover changed preference or leaked to another actor");
      h.assertTrue(data.selectedCover(player,ResearchTrophies.observe(List.of()))==null&&data.selectedCover(player,proof)==ResearchTrophies.Badge.RESEARCHER,"Missing proof remained active or destroyed retained preference");h.succeed();
   }
   @GameTest(template="empty") public static void malformedCoverDataAndDowngradeShapesRemainReadOnly(GameTestHelper h){
      var data=new ResearchCosmetics();data.change(UUID.randomUUID(),ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.RESEARCHER,proof());var valid=data.save(new CompoundTag());
      for(int mode=0;mode<4;mode++){var root=valid.copy();var row=root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);
         if(mode==0)row.putString("Cover","FORGED");if(mode==1)row.putInt("Cover",1);if(mode==2)root.putInt("Version",1);if(mode==3)row.putString("Unknown","preserve");
         var loaded=ResearchCosmetics.load(root);h.assertTrue(loaded.readOnly()&&!loaded.change(UUID.randomUUID(),ResearchCosmetics.Action.CLEAR_COVER,null,proof())&&root.equals(loaded.save(new CompoundTag())),"Malformed/downgraded cover preference was partially decoded or rewritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void sharedCosmeticOwnerCapacityDoesNotEvictOrDoubleCountSelections(GameTestHelper h){
      var data=new ResearchCosmetics();var proof=proof();UUID first=new UUID(37,1);for(int i=1;i<=ResearchCosmetics.MAX_PLAYERS;i++)h.assertTrue(data.change(new UUID(37,i),ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.RESEARCHER,proof),"Cover capacity filled early");
      UUID extra=UUID.randomUUID();h.assertTrue(!data.change(extra,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,proof)&&data.change(first,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,proof),"New actor bypassed shared bound or existing owner could not add title");
      data.change(first,ResearchCosmetics.Action.CLEAR_COVER,null,proof);h.assertTrue(!data.change(extra,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.RESEARCHER,proof),"Clearing cover freed owner still holding a title");
      data.change(first,ResearchCosmetics.Action.CLEAR,null,proof);h.assertTrue(data.change(extra,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.RESEARCHER,proof),"Clearing final preference did not free capacity");h.succeed();
   }
   @GameTest(template="empty") public static void coverSnapshotsAndActionsRoundTripAndRejectContradictoryClaims(GameTestHelper h){
      UUID book=UUID.randomUUID(),request=UUID.randomUUID();var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{var snapshot=new ResearchTrophiesSnapshotPacket(book,request,proof(),ResearchTrophies.Badge.RESEARCHER,"Cover selected",ResearchTrophies.Badge.SPELL_SCHOLAR);
         ResearchTrophiesSnapshotPacket.encode(snapshot,b);h.assertTrue(snapshot.equals(ResearchTrophiesSnapshotPacket.decode(b))&&b.readableBytes()==0,"Independent title/cover lost on wire");b.clear();
         var packet=new RequestResearchTrophiesPacket(book,request,ResearchCosmetics.Action.SELECT_COVER,ResearchTrophies.Badge.SPELL_SCHOLAR);RequestResearchTrophiesPacket.encode(packet,b);h.assertTrue(packet.equals(RequestResearchTrophiesPacket.decode(b))&&b.readableBytes()==0,"Cover selection action lost on wire");
      }finally{b.release();}
      rejects(h,()->new RequestResearchTrophiesPacket(book,request,ResearchCosmetics.Action.SELECT_COVER,null));rejects(h,()->new RequestResearchTrophiesPacket(book,request,ResearchCosmetics.Action.CLEAR_COVER,ResearchTrophies.Badge.RESEARCHER));
      rejects(h,()->new ResearchTrophiesSnapshotPacket(book,request,proof(),null,"",ResearchTrophies.Badge.FABRICATOR));h.succeed();
   }
}
