package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** The actor and source ownership always come from the live server player. */
public record RequestSharedLibraryPacket(UUID bookId,UUID requestId,int revision,Action action,UUID entryId,
      SpellCombinationNotebook.Pattern pattern,String expectedNote,String recipientName,String newNote) {
   public enum Action { REQUEST, SHARE, ACCEPT, REMOVE, ANNOTATE }
   public static final UUID NONE=new UUID(0,0);
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestSharedLibraryPacket(UUID bookId,UUID requestId,int revision,Action action,UUID entryId,
         SpellCombinationNotebook.Pattern pattern,String expectedNote,String recipientName){
      this(bookId,requestId,revision,action,entryId,pattern,expectedNote,recipientName,"");
   }
   public RequestSharedLibraryPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(entryId);
      Objects.requireNonNull(expectedNote);Objects.requireNonNull(recipientName);Objects.requireNonNull(newNote);
      if(bookId.equals(NONE)||requestId.equals(NONE)||revision<0)throw new IllegalArgumentException("Invalid library request identity");
      if(action!=Action.ANNOTATE&&!newNote.isEmpty())throw new IllegalArgumentException("Unexpected private annotation");
      if(action==Action.SHARE){
         if(!entryId.equals(NONE)||pattern==null||recipientName.isEmpty()||recipientName.length()>SharedResearchLibrary.MAX_NAME
               ||!recipientName.equals(SharedResearchLibrary.cleanName(recipientName)))throw new IllegalArgumentException("Invalid library share");
         SpellNotebookSnapshotPacket.validatePattern(pattern);SpellNotebookSnapshotPacket.validateNote(expectedNote);
      }else if(action==Action.ANNOTATE){
         if(entryId.equals(NONE)||pattern!=null||!recipientName.isEmpty())throw new IllegalArgumentException("Invalid library annotation");
         SpellNotebookSnapshotPacket.validateNote(expectedNote);SpellNotebookSnapshotPacket.validateNote(newNote);
      }else if(pattern!=null||!expectedNote.isEmpty()||!recipientName.isEmpty()
            ||(action==Action.REQUEST?!entryId.equals(NONE):entryId.equals(NONE)))throw new IllegalArgumentException("Contradictory library action");
   }
   public static void encode(RequestSharedLibraryPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUUID(p.entryId);
      b.writeBoolean(p.pattern!=null);if(p.pattern!=null)SpellNotebookSnapshotPacket.writePattern(b,p.pattern);
      b.writeUtf(p.expectedNote,SpellNotebookBookmarks.MAX_NOTE);b.writeUtf(p.recipientName,SharedResearchLibrary.MAX_NAME);b.writeUtf(p.newNote,SpellNotebookBookmarks.MAX_NOTE);
   }
   public static RequestSharedLibraryPacket decode(FriendlyByteBuf b){return new RequestSharedLibraryPacket(b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(Action.class),b.readUUID(),b.readBoolean()?SpellNotebookSnapshotPacket.readPattern(b):null,b.readUtf(SpellNotebookBookmarks.MAX_NOTE),b.readUtf(SharedResearchLibrary.MAX_NAME),b.readUtf(SpellNotebookBookmarks.MAX_NOTE));}
   /** Pure source proof, also used by regression tests. A matching sequence key alone is insufficient. */
   public static boolean ownsSource(SpellNotebookBookmarks sources,UUID actor,SpellCombinationNotebook.Pattern pattern,String note){
      return sources!=null&&!sources.readOnly()&&actor!=null&&pattern!=null&&note!=null
         &&sources.rows(actor).contains(pattern)&&sources.note(actor,pattern).equals(note);
   }
   public static SharedResearchLibrary.Result applyShare(ServerPlayer actor,ServerPlayer recipient,SharedResearchLibrary data,SpellNotebookBookmarks sources,SpellCombinationNotebook.Pattern pattern,String note){
      if(!actor.isAlive()||actor.isSpectator())return new SharedResearchLibrary.Result(false,false,"Sharing requires a living, non-spectator player.");
      if(recipient==null||actor.getUUID().equals(recipient.getUUID()))return new SharedResearchLibrary.Result(false,false,"Choose another online player.");
      if(!ownsSource(sources,actor.getUUID(),pattern,note))return new SharedResearchLibrary.Result(false,false,"Your saved notebook entry changed or is unavailable. Refresh before sharing.");
      return data.share(actor.getUUID(),recipient.getUUID(),actor.getGameProfile().getName(),pattern,note,actor.level().getGameTime());
   }
   public static void handle(RequestSharedLibraryPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var data=SharedResearchLibrary.get(player.serverLevel());var sources=SpellNotebookBookmarks.get(player.serverLevel());
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);String notice="Shared notes are observations, not verified interactions or spell unlocks.";
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then refresh your library.";
            else{
               REQUESTS.put(player,now);
               if(p.action!=Action.REQUEST&&(!player.isAlive()||player.isSpectator()))notice="Library edits require a living, non-spectator player.";
               else switch(p.action){
                  case REQUEST -> {}
                  case SHARE -> notice=applyShare(player,player.getServer().getPlayerList().getPlayerByName(p.recipientName),data,sources,p.pattern,p.expectedNote).message();
                  case ACCEPT -> notice=data.accept(player.getUUID(),p.revision,p.entryId).message();
                  case REMOVE -> notice=data.remove(player.getUUID(),p.revision,p.entryId).message();
                  case ANNOTATE -> notice=data.annotate(player.getUUID(),p.revision,p.entryId,p.expectedNote,p.newNote).message();
               }
            }
            List<SharedLibrarySnapshotPacket.Source> saved=sources.rows(player.getUUID()).stream().map(pattern->new SharedLibrarySnapshotPacket.Source(pattern,sources.note(player.getUUID(),pattern))).toList();
            var entries=data.rows(player.getUUID());
            List<SharedLibrarySnapshotPacket.Annotation> annotations=entries.stream().filter(entry->entry.status()==SharedResearchLibrary.Status.ACCEPTED)
               .map(entry->new AbstractMap.SimpleImmutableEntry<>(entry.id(),data.annotation(player.getUUID(),entry.id())))
               .filter(entry->!entry.getValue().isEmpty()).map(entry->new SharedLibrarySnapshotPacket.Annotation(entry.getKey(),entry.getValue())).toList();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SharedLibrarySnapshotPacket(p.bookId,p.requestId,data.revision(player.getUUID()),entries,saved,annotations,data.sharesRemaining(player.getUUID(),now),data.readOnly(),sources.readOnly(),notice));
         }catch(RuntimeException|LinkageError unsafeProvider){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SharedLibrarySnapshotPacket(p.bookId,p.requestId,0,List.of(),List.of(),0,true,true,"Shared library unavailable. No changes are confirmed; refresh to verify."));
         }
      });context.setPacketHandled(true);
   }
}
