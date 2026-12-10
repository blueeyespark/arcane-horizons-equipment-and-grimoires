package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Accepts no player UUID, dimension or coordinates. Capture uses the live sender's server position. */
public record RequestPersonalPlacesPacket(UUID bookId,UUID requestId,int revision,PersonalResearchPlaces.Action action,UUID placeId,String label) {
   public static final UUID NONE=new UUID(0,0);
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestPersonalPlacesPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(placeId);Objects.requireNonNull(label);
      if(revision<0||(action==PersonalResearchPlaces.Action.REMOVE?placeId.equals(NONE):!placeId.equals(NONE))
            ||action==PersonalResearchPlaces.Action.CAPTURE&&(label.isEmpty()||label.length()>PersonalResearchPlaces.MAX_LABEL||!label.equals(PersonalResearchPlaces.cleanLabel(label)))
            ||action!=PersonalResearchPlaces.Action.CAPTURE&&!label.isEmpty())throw new IllegalArgumentException("Invalid personal places action");
   }
   public static void encode(RequestPersonalPlacesPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUUID(p.placeId);b.writeUtf(p.label,PersonalResearchPlaces.MAX_LABEL);}
   public static RequestPersonalPlacesPacket decode(FriendlyByteBuf b){return new RequestPersonalPlacesPacket(b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(PersonalResearchPlaces.Action.class),b.readUUID(),b.readUtf(PersonalResearchPlaces.MAX_LABEL));}
   /** Trusted server helper after book ownership validation. All location/owner values come from the live actor. */
   public static PersonalResearchPlaces.Result applyAction(ServerPlayer player,PersonalResearchPlaces data,int revision,PersonalResearchPlaces.Action action,UUID placeId,String label){
      if(action==PersonalResearchPlaces.Action.CAPTURE&&(!player.isAlive()||player.isSpectator()))return new PersonalResearchPlaces.Result(false,false,"Capture requires a living, non-spectator player. No location was saved.");
      return data.change(player.getUUID(),revision,action,placeId,label,player.level().dimension().location(),player.blockPosition(),player.level().getGameTime());
   }
   public static void handle(RequestPersonalPlacesPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try {
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);boolean throttled=last!=null&&now>=last&&now-last<4;
            var data=PersonalResearchPlaces.get(player.serverLevel());String message;
            if(throttled)message="Please wait a moment, then refresh your personal places.";
            else{REQUESTS.put(player,now);message=applyAction(player,data,p.revision,p.action,p.placeId,p.label).message();}
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new PersonalPlacesSnapshotPacket(p.bookId,p.requestId,data.revision(player.getUUID()),
               player.level().dimension().location(),player.blockPosition(),data.rows(player.getUUID()),data.readOnly(),message));
         }catch(RuntimeException|LinkageError unsafeProvider){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new PersonalPlacesSnapshotPacket(p.bookId,p.requestId,0,
               new ResourceLocation("minecraft:overworld"),BlockPos.ZERO,List.of(),true,"Personal map unavailable. No saved locations or changes are confirmed; refresh to verify."));
         }
      });context.setPacketHandled(true);
   }
}
