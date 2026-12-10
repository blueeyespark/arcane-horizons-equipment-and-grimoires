package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MarketReputationPacketGameTests {
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid reputation payload accepted");}
   private static MarketReputationSnapshotPacket snapshot(int points,int earned,int left,int discount,String rank,boolean readOnly){
      return new MarketReputationSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),points,earned,left,discount,rank,readOnly,"");
   }
   @GameTest(template="empty") public static void reputationRequestRoundTripHasNoOwnerOrPoints(GameTestHelper h){
      var p=new RequestMarketReputationPacket(UUID.randomUUID(),UUID.randomUUID());var b=buffer();
      try{RequestMarketReputationPacket.encode(p,b);h.assertTrue(b.readableBytes()==32&&p.equals(RequestMarketReputationPacket.decode(b))&&b.readableBytes()==0,"Reputation request accepted actor data or changed identity");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void reputationRequestsRejectMissingIdentity(GameTestHelper h){
      rejects(h,()->new RequestMarketReputationPacket(new UUID(0,0),UUID.randomUUID()));rejects(h,()->new RequestMarketReputationPacket(UUID.randomUUID(),new UUID(0,0)));h.succeed();
   }
   @GameTest(template="empty") public static void reputationSnapshotsRoundTripRanksAndUnavailable(GameTestHelper h){
      var b=buffer();try{for(var p:List.of(snapshot(0,0,4,0,"Newcomer",false),snapshot(10,2,2,1,"Regular",false),snapshot(30,4,0,2,"Trusted",false),snapshot(100,0,0,3,"Patron",false),snapshot(0,0,0,0,"Unavailable",true))){MarketReputationSnapshotPacket.encode(p,b);h.assertTrue(p.equals(MarketReputationSnapshotPacket.decode(b))&&b.readableBytes()==0,"Standing changed on wire");b.clear();}}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void reputationSnapshotCorrelationRejectsLateAndOtherBooks(GameTestHelper h){
      var p=snapshot(0,0,4,0,"Newcomer",false);h.assertTrue(p.matches(p.bookId(),p.requestId())&&!p.matches(UUID.randomUUID(),p.requestId())&&!p.matches(p.bookId(),UUID.randomUUID())&&!p.matches(p.bookId(),null),"Wrong reputation response matched");h.succeed();
   }
   @GameTest(template="empty") public static void reputationSnapshotsRejectImpossibleBounds(GameTestHelper h){
      rejects(h,()->snapshot(-1,0,4,0,"Newcomer",false));rejects(h,()->snapshot(101,0,0,3,"Patron",false));rejects(h,()->snapshot(2,3,1,0,"Newcomer",false));rejects(h,()->snapshot(5,5,0,0,"Newcomer",false));rejects(h,()->snapshot(0,0,5,0,"Newcomer",false));h.succeed();
   }
   @GameTest(template="empty") public static void reputationSnapshotCannotInventDiscountRankOrCapacity(GameTestHelper h){
      rejects(h,()->snapshot(0,0,4,3,"Patron",false));rejects(h,()->snapshot(10,1,3,0,"Regular",false));rejects(h,()->snapshot(30,0,4,2,"Regular",false));rejects(h,()->snapshot(100,0,4,3,"Patron",false));rejects(h,()->snapshot(30,2,4,2,"Trusted",false));h.succeed();
   }
   @GameTest(template="empty") public static void unavailableReputationCannotClaimAnyConfirmedProgress(GameTestHelper h){
      rejects(h,()->snapshot(1,0,0,0,"Unavailable",true));rejects(h,()->snapshot(0,0,4,0,"Unavailable",true));rejects(h,()->snapshot(0,0,0,0,"Newcomer",true));h.succeed();
   }
}
