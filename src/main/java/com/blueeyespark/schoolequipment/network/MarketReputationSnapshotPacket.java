package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record MarketReputationSnapshotPacket(UUID bookId,UUID requestId,int points,int earnedToday,int remaining,
      int discountPercent,String rank,boolean readOnly,String notice) {
   public MarketReputationSnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(rank);Objects.requireNonNull(notice);
      notice=ResearchTrophies.clean(notice);
      if(bookId.equals(new UUID(0,0))||requestId.equals(new UUID(0,0))||points<0||points>100||earnedToday<0||earnedToday>4
            ||earnedToday>points||remaining<0||remaining>4||discountPercent<0||discountPercent>3)
         throw new IllegalArgumentException("Invalid market standing bounds");
      int expectedDiscount=points>=60?3:points>=30?2:points>=10?1:0;
      String expectedRank=points>=60?"Patron":points>=30?"Trusted":points>=10?"Regular":"Newcomer";
      if(readOnly?(points!=0||earnedToday!=0||remaining!=0||discountPercent!=0||!rank.equals("Unavailable"))
            :(discountPercent!=expectedDiscount||!rank.equals(expectedRank)||remaining!=(points==100?0:4-earnedToday)))
         throw new IllegalArgumentException("Inconsistent market standing");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(MarketReputationSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.points);b.writeVarInt(p.earnedToday);b.writeVarInt(p.remaining);
      b.writeVarInt(p.discountPercent);b.writeUtf(p.rank,32);b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);
   }
   public static MarketReputationSnapshotPacket decode(FriendlyByteBuf b){return new MarketReputationSnapshotPacket(b.readUUID(),b.readUUID(),
      b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readUtf(32),b.readBoolean(),b.readUtf(192));}
   public static void handle(MarketReputationSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.MarketReputationScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
