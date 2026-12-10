package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Source references are re-resolved from the sender's real private discovery records. */
public record RequestDiscoveryLibraryPacket(UUID bookId,UUID requestId,int revision,Action action,UUID entryId,DiscoveryCorrespondence.Reference source,String recipient,String expectedNote,String note){
   public enum Action{REQUEST,SEND,KEEP,REMOVE,ANNOTATE}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestDiscoveryLibraryPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(entryId);Objects.requireNonNull(recipient);Objects.requireNonNull(expectedNote);Objects.requireNonNull(note);
      if(bookId.equals(DiscoveryCorrespondence.NONE)||requestId.equals(DiscoveryCorrespondence.NONE)||revision<0||!recipient.equals(SharedResearchLibrary.cleanName(recipient))||recipient.length()>48||!validNote(expectedNote)||!validNote(note))throw new IllegalArgumentException("Discovery request");
      if(action==Action.SEND){if(source==null||!entryId.equals(DiscoveryCorrespondence.NONE)||recipient.isEmpty()||!expectedNote.isEmpty())throw new IllegalArgumentException("Discovery share");}
      else if(source!=null||!recipient.isEmpty()||action==Action.REQUEST&&(revision!=0||!entryId.equals(DiscoveryCorrespondence.NONE))||action!=Action.REQUEST&&entryId.equals(DiscoveryCorrespondence.NONE)||action!=Action.ANNOTATE&&(!expectedNote.isEmpty()||!note.isEmpty()))throw new IllegalArgumentException("Contradictory discovery action");
   }
   private static boolean validNote(String value){return value.length()<=160&&value.equals(SpellNotebookBookmarks.cleanNote(value));}
   public static void encode(RequestDiscoveryLibraryPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUUID(p.entryId);b.writeBoolean(p.source!=null);if(p.source!=null){b.writeEnum(p.source.kind());b.writeUtf(p.source.key(),192);b.writeUtf(p.source.stamp(),64);}b.writeUtf(p.recipient,48);b.writeUtf(p.expectedNote,160);b.writeUtf(p.note,160);}
   public static RequestDiscoveryLibraryPacket decode(FriendlyByteBuf b){return new RequestDiscoveryLibraryPacket(b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(Action.class),b.readUUID(),b.readBoolean()?new DiscoveryCorrespondence.Reference(b.readEnum(DiscoveryCorrespondence.Kind.class),b.readUtf(192),b.readUtf(64)):null,b.readUtf(48),b.readUtf(160),b.readUtf(160));}
   public static DiscoveryCorrespondence.Result share(ServerPlayer actor,ServerPlayer recipient,DiscoveryCorrespondence data,DiscoveryCorrespondence.Catalog owned,DiscoveryCorrespondence.Reference reference,String note){
      if(!actor.isAlive()||actor.isSpectator()||recipient==null||recipient.getUUID().equals(actor.getUUID()))return new DiscoveryCorrespondence.Result(false,"Choose another online player; sharing requires a living non-spectator sender.");
      if(owned==null||!owned.owner().equals(actor.getUUID()))return new DiscoveryCorrespondence.Result(false,"Only your own authoritative discovery catalog can be shared.");
      var source=DiscoveryCorrespondence.resolve(owned,reference);if(source.isEmpty())return new DiscoveryCorrespondence.Result(false,"The selected owned discovery changed or is unavailable. REFRESH before sharing.");
      var result=data.share(actor.getUUID(),recipient.getUUID(),actor.getGameProfile().getName(),source.get(),note,actor.level().getGameTime());
      if(result.success())recipient.sendSystemMessage(net.minecraft.network.chat.Component.literal("Discovery from "+actor.getGameProfile().getName()+". Open Shared Library > DISCOVERIES to review it; no research was granted."));return result;
   }
   public static void handle(RequestDiscoveryLibraryPacket p,Supplier<NetworkEvent.Context> supplier){var ctx=supplier.get();ctx.enqueueWork(()->{var actor=ctx.getSender();if(actor==null)return;try{
      if(GrimoireLocator.findMaster(actor,p.bookId).filter(b->GrimoireData.hasPersistentBookId(b)&&GrimoireData.bookId(b).equals(p.bookId)).isEmpty()){reply(actor,p,new DiscoveryCorrespondence(),new DiscoveryCorrespondence.Catalog(actor.getUUID(),List.of(),""),true,"The identified Master Grimoire is no longer carried.");return;}
      var data=DiscoveryCorrespondence.get(actor.serverLevel());long now=actor.level().getGameTime();Long last=REQUESTS.get(actor);
      if(last!=null&&now>=last&&now-last<10){reply(actor,p,data,new DiscoveryCorrespondence.Catalog(actor.getUUID(),List.of(),""),true,"Wait half a game second, then REFRESH.");return;}
      REQUESTS.put(actor,now);var catalog=DiscoveryCorrespondence.capture(actor.serverLevel(),actor.getUUID());String notice=catalog.notice();
      {if(p.action!=Action.REQUEST&&(!actor.isAlive()||actor.isSpectator()))notice="Library changes require a living, non-spectator player.";
         else switch(p.action){case REQUEST->{}case SEND->notice=share(actor,actor.getServer().getPlayerList().getPlayerByName(p.recipient),data,catalog,p.source,p.note).message();case KEEP->notice=data.change(actor.getUUID(),p.revision,p.entryId,true).message();case REMOVE->notice=data.change(actor.getUUID(),p.revision,p.entryId,false).message();case ANNOTATE->notice=data.annotate(actor.getUUID(),p.revision,p.entryId,p.expectedNote,p.note).message();}}
      reply(actor,p,data,catalog,data.readOnly(),notice);
   }catch(RuntimeException|LinkageError unsafe){reply(actor,p,new DiscoveryCorrespondence(),new DiscoveryCorrespondence.Catalog(actor.getUUID(),List.of(),""),true,"Discovery data unavailable. Existing records were retained; REFRESH.");}});ctx.setPacketHandled(true);}
   private static void reply(ServerPlayer actor,RequestDiscoveryLibraryPacket p,DiscoveryCorrespondence data,DiscoveryCorrespondence.Catalog catalog,boolean unavailable,String notice){ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new DiscoveryLibrarySnapshotPacket(p.bookId,p.requestId,unavailable?0:data.revision(actor.getUUID()),unavailable?List.of():data.rows(actor.getUUID()),unavailable?List.of():catalog.sources(),unavailable?0:data.remaining(actor.getUUID(),actor.level().getGameTime()),unavailable,notice));}
}
