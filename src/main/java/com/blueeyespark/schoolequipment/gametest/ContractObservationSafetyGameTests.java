package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractObservationSafetyGameTests {
   private static final UUID PLAYER=new UUID(83,1);
   private static final ResearchContracts.Definition RULE=new ResearchContracts.Definition("test:proof","Proof","Observe equipment",1,ResearchContracts.Objective.WORN_EQUIPMENT,"minecraft:iron_helmet",1,0);
   private static final Map<String,ResearchContracts.Definition> CATALOG=Map.of(RULE.id(),RULE);
   private static CompoundTag completed(){
      var data=new ResearchContracts();data.accept(PLAYER,RULE.id(),0,CATALOG);
      data.observe(PLAYER,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed","minecraft:iron_helmet",1,1,CATALOG);
      return data.save(new CompoundTag());
   }
   @GameTest(template="empty") public static void malformedLaterOwnerCannotExposeEarlierCompletedProof(GameTestHelper h){
      var root=completed();root.getList("Players",Tag.TAG_COMPOUND).add(new CompoundTag());var expected=root.copy();var data=ResearchContracts.load(root);
      h.assertTrue(data.readOnly()&&data.rows(PLAYER,CATALOG).isEmpty()&&data.save(new CompoundTag()).equals(expected),"Partial contract decoding exposed completion or rewrote unsupported data");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedContractRootCannotGrantCosmeticEvidence(GameTestHelper h){
      var root=completed();var owners=root.getList("Players",Tag.TAG_COMPOUND);owners.add(owners.getCompound(0).copy());var data=ResearchContracts.load(root);
      var trophies=ResearchTrophies.observe(data.rows(PLAYER,CATALOG));var cosmetics=new ResearchCosmetics();
      h.assertTrue(data.readOnly()&&trophies.stream().noneMatch(ResearchTrophies.Trophy::earned)&&!cosmetics.change(PLAYER,ResearchCosmetics.Action.SELECT,ResearchTrophies.Badge.RESEARCHER,trophies),"Unsupported completion granted a title");h.succeed();
   }
   @GameTest(template="empty") public static void validCompletedContractsStillExposeVerifiedEvidence(GameTestHelper h){
      var data=ResearchContracts.load(completed());var rows=data.rows(PLAYER,CATALOG);
      h.assertTrue(!data.readOnly()&&rows.size()==1&&rows.get(0).active()&&rows.get(0).available()&&rows.get(0).progress()==1&&ResearchTrophies.observe(rows).get(0).earned(),"Valid completion was suppressed");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedContractSnapshotRetainsUnavailableFlagOnWire(GameTestHelper h){
      var packet=new com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),List.of(),"Records unavailable",true);
      var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket.encode(packet,buffer);
         var decoded=com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket.decode(buffer);
         h.assertTrue(decoded.equals(packet)&&decoded.readOnly()&&decoded.rows().isEmpty()&&buffer.readableBytes()==0,"Unavailable contract state became a confirmed empty board");
      }finally{buffer.release();}h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedContractSnapshotRejectsPartialDecodedRows(GameTestHelper h){
      var rows=ResearchContracts.load(completed()).rows(PLAYER,CATALOG);boolean rejected=false;
      try{new com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),rows,"Records unavailable",true);}catch(IllegalArgumentException expected){rejected=true;}
      h.assertTrue(rejected,"Unsupported snapshot exposed parsed completion records");h.succeed();
   }
}
