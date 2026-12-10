package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** No client player, stack, NBT, item identity or price is accepted. */
public record RequestOwnedAppraisalPacket(UUID bookId,UUID requestId,UUID token,int index,int slot) {
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestOwnedAppraisalPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(token);
      if(index<0||index>=OwnedAppraisalSnapshotPacket.MAX_ROWS||slot< -1||slot>=EquipmentSlot.values().length)throw new IllegalArgumentException("Invalid owned appraisal selection");
   }
   public static void encode(RequestOwnedAppraisalPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.token);b.writeVarInt(p.index);b.writeVarInt(p.slot);}
   public static RequestOwnedAppraisalPacket decode(FriendlyByteBuf b){return new RequestOwnedAppraisalPacket(b.readUUID(),b.readUUID(),b.readUUID(),b.readVarInt(),b.readVarInt());}
   public static void handle(RequestOwnedAppraisalPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         EquipmentPlanning.Report report;
         try{
            var owned=GrimoireLocator.findMaster(player,p.bookId);if(owned.isEmpty())return;var book=owned.get();
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            boolean throttled=last!=null&&now>=last&&now-last<4;
            if(!throttled)REQUESTS.put(player,now);
            report=throttled?EquipmentPlanning.unavailable("Please wait a moment, then REFRESH.")
               :OwnedAppraisalCatalog.inspect(player,book,p.bookId,p.token,p.index,p.slot,now);
         }catch(RuntimeException|LinkageError unsafeProvider){report=EquipmentPlanning.unavailable("Owned-item appraisal is unavailable because a provider could not be read safely. Nothing was changed.");}
         ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new EquipmentPlanningSnapshotPacket(p.bookId,p.requestId,report));
      });context.setPacketHandled(true);
   }
}
