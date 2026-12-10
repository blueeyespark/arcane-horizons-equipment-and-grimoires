package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record RequestSpellNotebookPacket(UUID bookId, UUID requestId,Action action,SpellCombinationNotebook.Pattern pattern,String expectedNote,String note) {
   public enum Action {REQUEST,PIN,REMOVE,ANNOTATE}
   private static final Map<ServerPlayer, Long> REQUESTS = new WeakHashMap<>();
   public RequestSpellNotebookPacket(UUID bookId,UUID requestId){this(bookId,requestId,Action.REQUEST,null);}
   public RequestSpellNotebookPacket(UUID bookId,UUID requestId,Action action,SpellCombinationNotebook.Pattern pattern){this(bookId,requestId,action,pattern,"","");}
   public RequestSpellNotebookPacket { Objects.requireNonNull(bookId); Objects.requireNonNull(requestId);Objects.requireNonNull(action);
      if((action==Action.REQUEST)!=(pattern==null))throw new IllegalArgumentException("Invalid notebook action");
      if(pattern!=null)SpellNotebookSnapshotPacket.validatePattern(pattern);
      validateNotes(action,expectedNote,note);
   }
   private static void validateNotes(Action action,String expected,String note){
      SpellNotebookSnapshotPacket.validateNote(expected);SpellNotebookSnapshotPacket.validateNote(note);
      if(action!=Action.ANNOTATE&&(!expected.isEmpty()||!note.isEmpty()))throw new IllegalArgumentException("Unexpected notebook annotation");
   }
   public static void encode(RequestSpellNotebookPacket p, FriendlyByteBuf b) { b.writeUUID(p.bookId); b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeBoolean(p.pattern!=null);if(p.pattern!=null)SpellNotebookSnapshotPacket.writePattern(b,p.pattern);b.writeUtf(p.expectedNote,SpellNotebookBookmarks.MAX_NOTE);b.writeUtf(p.note,SpellNotebookBookmarks.MAX_NOTE); }
   public static RequestSpellNotebookPacket decode(FriendlyByteBuf b) { return new RequestSpellNotebookPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readBoolean()?SpellNotebookSnapshotPacket.readPattern(b):null,b.readUtf(SpellNotebookBookmarks.MAX_NOTE),b.readUtf(SpellNotebookBookmarks.MAX_NOTE)); }
   public static String applyAction(SpellNotebookBookmarks bookmarks,UUID owner,Action action,SpellCombinationNotebook.Pattern pattern,List<SpellCombinationNotebook.Pattern> current){
      return applyAction(bookmarks,owner,action,pattern,current,"","");
   }
   public static String applyAction(SpellNotebookBookmarks bookmarks,UUID owner,Action action,SpellCombinationNotebook.Pattern pattern,List<SpellCombinationNotebook.Pattern> current,String expectedNote,String note){
      Objects.requireNonNull(bookmarks);Objects.requireNonNull(owner);Objects.requireNonNull(action);Objects.requireNonNull(current);
      if((action==Action.REQUEST)!=(pattern==null))throw new IllegalArgumentException("Invalid notebook action");
      if(pattern!=null)SpellNotebookSnapshotPacket.validatePattern(pattern);
      validateNotes(action,expectedNote,note);
      if(bookmarks.readOnly())return "Saved notebook bookmarks are preserved read-only because their saved format is unsupported or invalid. No bookmark was changed.";
      if(action==Action.REQUEST)return "";
      if(action==Action.ANNOTATE)return bookmarks.annotate(owner,pattern,expectedNote,note)
         ?"Personal note saved. Your annotation is not verified spell interaction evidence."
         :"The saved bookmark or its note changed or is missing. Refresh before editing; no newer note was overwritten.";
      if(action==Action.REMOVE)return bookmarks.remove(owner,pattern)?"Bookmark removed. Your observed cast history is unchanged.":"Bookmark was not found in your saved notebook. Refresh to view your current bookmarks.";
      if(!current.contains(pattern))return "This observation is stale or no longer retained. Refresh and pin a current server-confirmed pattern.";
      if(bookmarks.rows(owner).stream().anyMatch(p->p.spells().equals(pattern.spells()) && p.dimension().equals(pattern.dimension())))return "This spell sequence and dimension are already bookmarked. Remove the old bookmark before saving a newer observation.";
      return bookmarks.pin(owner,pattern)?"Pattern bookmarked. This records observed casts, not a verified special interaction.":"Bookmark could not be saved: your notebook or world bookmark capacity is full. No existing bookmark was replaced.";
   }
   public static void handle(RequestSpellNotebookPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender(); if (player == null) return;
         try{
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            long now = player.level().getGameTime(); Long last = REQUESTS.get(player);
            if (last != null && now >= last && now-last < 4) return;
            REQUESTS.put(player, now);
            var ledger = ResearchLedger.get(player.serverLevel());
            var entries = ledger.recent(player.getUUID(), SpellCombinationNotebook.MAX_EVENTS);
            var patterns=SpellCombinationNotebook.observe(entries,now);var bookmarks=SpellNotebookBookmarks.get(player.serverLevel());
            String notice=applyAction(bookmarks,player.getUUID(),p.action,p.pattern,patterns,p.expectedNote,p.note);
            var saved=bookmarks.rows(player.getUUID());var notes=saved.stream().map(pattern->bookmarks.note(player.getUUID(),pattern)).toList();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SpellNotebookSnapshotPacket(p.bookId, p.requestId,
               now,entries.size(),ledger.readOnly(),patterns,saved,bookmarks.readOnly(),notice,notes));
         });
         }catch(RuntimeException|LinkageError unsafeProvider){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SpellNotebookSnapshotPacket(p.bookId,p.requestId,
               Math.max(0,player.level().getGameTime()),0,true,List.of(),List.of(),true,"Notebook is unavailable because a provider could not be read safely. No observations or bookmark changes are confirmed."));
         }
      }); context.setPacketHandled(true);
   }
}
