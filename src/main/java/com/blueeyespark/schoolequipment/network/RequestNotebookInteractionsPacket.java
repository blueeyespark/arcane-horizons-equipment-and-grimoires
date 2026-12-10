package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.NotebookInteractions;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Only a carried book identity is accepted. Native records are read on the server. */
public record RequestNotebookInteractionsPacket(UUID bookId,UUID requestId){
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestNotebookInteractionsPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE))throw new IllegalArgumentException("Invalid reaction request identity");
   }
   public static void encode(RequestNotebookInteractionsPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);}
   public static RequestNotebookInteractionsPacket decode(FriendlyByteBuf b){return new RequestNotebookInteractionsPacket(b.readUUID(),b.readUUID());}
   public static void handle(RequestNotebookInteractionsPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var actor=context.getSender();if(actor==null)return;NotebookInteractions.Report report;
         try{
            var book=GrimoireLocator.findMaster(actor,p.bookId).filter(stack->GrimoireData.hasPersistentBookId(stack)&&GrimoireData.bookId(stack).equals(p.bookId));
            long now=actor.level().getGameTime();Long previous=REQUESTS.get(actor);
            if(book.isEmpty())report=NotebookInteractions.unavailable("The identified Master Grimoire is no longer carried.");
            else if(previous!=null&&now>=previous&&now-previous<20)report=NotebookInteractions.unavailable("Please wait one game second, then REFRESH the reaction report.");
            else{REQUESTS.put(actor,now);report=NotebookInteractions.inspect(actor);}
         }catch(RuntimeException|LinkageError unavailable){report=NotebookInteractions.unavailable("Native reactions could not be safely inspected.");}
         ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new NotebookInteractionsSnapshotPacket(p.bookId,p.requestId,report));
      });context.setPacketHandled(true);
   }
}
