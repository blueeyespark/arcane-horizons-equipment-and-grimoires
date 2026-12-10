package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.TrainingChamber;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record RequestTrainingChamberPacket(UUID bookId,UUID requestId,Action action,UUID session,TrainingChamber.Settings settings){
   public RequestTrainingChamberPacket(UUID bookId,UUID requestId,Action action,UUID session){this(bookId,requestId,action,session,TrainingChamber.Settings.DEFAULT);}
   public enum Action{REQUEST,START,STOP}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestTrainingChamberPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(session);Objects.requireNonNull(settings);
      if(action!=Action.START&&!settings.equals(TrainingChamber.Settings.DEFAULT))throw new IllegalArgumentException("Training settings belong only to START");
      if(bookId.equals(TrainingChamber.NONE)||requestId.equals(TrainingChamber.NONE)||action==Action.REQUEST&&!session.equals(TrainingChamber.NONE)||action==Action.STOP&&session.equals(TrainingChamber.NONE))throw new IllegalArgumentException("Invalid training request");
   }
   public static void encode(RequestTrainingChamberPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeUUID(p.session);b.writeEnum(p.settings.preset());b.writeVarInt(p.settings.seconds());}
   public static RequestTrainingChamberPacket decode(FriendlyByteBuf b){return new RequestTrainingChamberPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readUUID(),new TrainingChamber.Settings(b.readEnum(TrainingChamber.Preset.class),b.readVarInt()));}
   public static void handle(RequestTrainingChamberPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null||GrimoireLocator.findMaster(player,p.bookId).filter(book->GrimoireData.hasPersistentBookId(book)&&GrimoireData.bookId(book).equals(p.bookId)).isEmpty())return;
         try{
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);String notice="REFRESH after practice to read confirmed measurements.";
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then REFRESH.";
            else{REQUESTS.put(player,now);if(p.action==Action.START)notice=TrainingChamber.start(player,p.bookId,p.session,p.settings);else if(p.action==Action.STOP)notice=TrainingChamber.stop(player,p.session);}
            var view=TrainingChamber.view(player);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new TrainingChamberSnapshotPacket(p.bookId,p.requestId,view.withNotice(notice)));
         }catch(RuntimeException|LinkageError failure){ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new TrainingChamberSnapshotPacket(p.bookId,p.requestId,TrainingChamber.unavailable("Practice unavailable. No session or measurement is confirmed; REFRESH.")));}
      });context.setPacketHandled(true);
   }
}
