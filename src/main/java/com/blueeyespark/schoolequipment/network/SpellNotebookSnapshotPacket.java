package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.SpellCombinationNotebook;
import com.blueeyespark.schoolequipment.research.SpellNotebookBookmarks;
import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record SpellNotebookSnapshotPacket(UUID bookId, UUID requestId, long tick, int retainedEvents, boolean ledgerReadOnly, List<SpellCombinationNotebook.Pattern> patterns,
      List<SpellCombinationNotebook.Pattern> bookmarks,boolean bookmarksReadOnly,String notice,List<String> bookmarkNotes) {
   public static final int MAX_NOTICE=192;
   private record BookmarkKey(List<ResourceLocation> spells,ResourceLocation dimension){}
   public SpellNotebookSnapshotPacket(UUID bookId,UUID requestId,long tick,int retainedEvents,boolean ledgerReadOnly,List<SpellCombinationNotebook.Pattern> patterns){
      this(bookId,requestId,tick,retainedEvents,ledgerReadOnly,patterns,List.of(),false,"");
   }
   public SpellNotebookSnapshotPacket(UUID bookId,UUID requestId,long tick,int retainedEvents,boolean ledgerReadOnly,List<SpellCombinationNotebook.Pattern> patterns,List<SpellCombinationNotebook.Pattern> bookmarks,boolean bookmarksReadOnly,String notice){
      this(bookId,requestId,tick,retainedEvents,ledgerReadOnly,patterns,bookmarks,bookmarksReadOnly,notice,Collections.nCopies(bookmarks.size(),""));
   }
   public SpellNotebookSnapshotPacket {
      Objects.requireNonNull(bookId); Objects.requireNonNull(requestId); patterns = List.copyOf(patterns);
      bookmarks=List.copyOf(bookmarks);notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
      bookmarkNotes=List.copyOf(bookmarkNotes);
      if (tick < 0 || retainedEvents < 0 || retainedEvents > SpellCombinationNotebook.MAX_EVENTS || patterns.size() > SpellCombinationNotebook.MAX_PATTERNS
            || ledgerReadOnly && (retainedEvents != 0 || !patterns.isEmpty())
            || patterns.stream().anyMatch(p -> p.latestTick() > tick)
            || bookmarks.size()>SpellNotebookBookmarks.MAX_PINS || bookmarksReadOnly && !bookmarks.isEmpty() || bookmarkNotes.size()!=bookmarks.size()) throw new IllegalArgumentException("Invalid notebook snapshot");
      bookmarkNotes.forEach(SpellNotebookSnapshotPacket::validateNote);
      patterns.forEach(SpellNotebookSnapshotPacket::validatePattern);bookmarks.forEach(SpellNotebookSnapshotPacket::validatePattern);
      Set<BookmarkKey> keys=new HashSet<>();
      for(var pattern:bookmarks)if(!keys.add(new BookmarkKey(pattern.spells(),pattern.dimension())))throw new IllegalArgumentException("Duplicate notebook bookmark");
   }
   public static void validateNote(String note){
      Objects.requireNonNull(note);
      if(note.length()>SpellNotebookBookmarks.MAX_NOTE||!note.equals(SpellNotebookBookmarks.cleanNote(note)))throw new IllegalArgumentException("Invalid notebook annotation");
   }
   public String noteFor(SpellCombinationNotebook.Pattern pattern){int index=bookmarks.indexOf(pattern);return index<0?"":bookmarkNotes.get(index);}
   public boolean matches(UUID book, UUID request) { return request != null && bookId.equals(book) && requestId.equals(request); }
   public static void encode(SpellNotebookSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarLong(p.tick); b.writeVarInt(p.retainedEvents); b.writeBoolean(p.ledgerReadOnly); b.writeVarInt(p.patterns.size());
      for (var pattern : p.patterns)writePattern(b,pattern);
      b.writeVarInt(p.bookmarks.size());for(var pattern:p.bookmarks)writePattern(b,pattern);
      b.writeBoolean(p.bookmarksReadOnly);b.writeUtf(p.notice,MAX_NOTICE);
      b.writeVarInt(p.bookmarkNotes.size());for(String note:p.bookmarkNotes)b.writeUtf(note,SpellNotebookBookmarks.MAX_NOTE);
   }
   public static void validatePattern(SpellCombinationNotebook.Pattern pattern){
      Objects.requireNonNull(pattern);
      if(pattern.dimension().getPath().isEmpty() || pattern.spells().stream().anyMatch(id->id.getPath().isEmpty()))throw new IllegalArgumentException("Empty notebook ID path");
   }
   public static void writePattern(FriendlyByteBuf b,SpellCombinationNotebook.Pattern pattern){
      validatePattern(pattern);b.writeVarInt(pattern.spells().size());for(var spell:pattern.spells())b.writeUtf(spell.toString(),192);
      for(int gap:pattern.gaps())b.writeVarInt(gap);
      b.writeVarInt(pattern.observations());b.writeVarLong(pattern.latestTick());b.writeUtf(pattern.dimension().toString(),192);
   }
   private static int bounded(FriendlyByteBuf b, int min, int max) { int n = b.readVarInt(); if (n < min || n > max) throw new IllegalArgumentException("Notebook wire bound"); return n; }
   private static ResourceLocation id(FriendlyByteBuf b) { var id = ResourceLocation.tryParse(b.readUtf(192)); if (id == null || id.getPath().isEmpty()) throw new IllegalArgumentException("Invalid notebook ID"); return id; }
   public static SpellCombinationNotebook.Pattern readPattern(FriendlyByteBuf b){
      int length=bounded(b,2,SpellCombinationNotebook.MAX_SPELLS);List<ResourceLocation> spells=new ArrayList<>();List<Integer> gaps=new ArrayList<>();
      for(int j=0;j<length;j++)spells.add(id(b));for(int j=1;j<length;j++)gaps.add(bounded(b,1,SpellCombinationNotebook.MAX_GAP));
      return new SpellCombinationNotebook.Pattern(spells,gaps,bounded(b,1,SpellCombinationNotebook.MAX_EVENTS),b.readVarLong(),id(b));
   }
   public static SpellNotebookSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book = b.readUUID(), request = b.readUUID(); long tick = b.readVarLong();
      int retained = bounded(b, 0, SpellCombinationNotebook.MAX_EVENTS); boolean readOnly = b.readBoolean(); int count = bounded(b, 0, SpellCombinationNotebook.MAX_PATTERNS);
      List<SpellCombinationNotebook.Pattern> patterns = new ArrayList<>();
      for(int i=0;i<count;i++)patterns.add(readPattern(b));
      int savedCount=bounded(b,0,SpellNotebookBookmarks.MAX_PINS);List<SpellCombinationNotebook.Pattern> saved=new ArrayList<>();
      for(int i=0;i<savedCount;i++)saved.add(readPattern(b));
      boolean savedReadOnly=b.readBoolean();String notice=b.readUtf(MAX_NOTICE);int noteCount=bounded(b,0,SpellNotebookBookmarks.MAX_PINS);List<String> notes=new ArrayList<>();
      for(int i=0;i<noteCount;i++)notes.add(b.readUtf(SpellNotebookBookmarks.MAX_NOTE));
      return new SpellNotebookSnapshotPacket(book,request,tick,retained,readOnly,patterns,saved,savedReadOnly,notice,notes);
   }
   public static void handle(SpellNotebookSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
         if (net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SpellNotebookScreen screen) screen.apply(p);
      })); context.setPacketHandled(true);
   }
}
