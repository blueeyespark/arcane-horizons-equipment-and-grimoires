package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** One recipient's private inbox, accepted library and own shareable source notes. */
public record SharedLibrarySnapshotPacket(UUID bookId,UUID requestId,int revision,List<SharedResearchLibrary.Entry> entries,
      List<Source> sources,List<Annotation> annotations,int sharesRemaining,boolean readOnly,boolean sourceReadOnly,String notice) {
   public record Source(SpellCombinationNotebook.Pattern pattern,String note){
      public Source {SpellNotebookSnapshotPacket.validatePattern(pattern);SpellNotebookSnapshotPacket.validateNote(note);}
   }
   public record Annotation(UUID entryId,String note){
      public Annotation {
         Objects.requireNonNull(entryId);SpellNotebookSnapshotPacket.validateNote(note);
         if(entryId.equals(RequestSharedLibraryPacket.NONE)||note.isEmpty())throw new IllegalArgumentException("Invalid private library annotation");
      }
   }
   public SharedLibrarySnapshotPacket(UUID bookId,UUID requestId,int revision,List<SharedResearchLibrary.Entry> entries,
         List<Source> sources,int sharesRemaining,boolean readOnly,boolean sourceReadOnly,String notice){
      this(bookId,requestId,revision,entries,sources,List.of(),sharesRemaining,readOnly,sourceReadOnly,notice);
   }
   private record SourceKey(List<net.minecraft.resources.ResourceLocation> spells,net.minecraft.resources.ResourceLocation dimension){}
   public SharedLibrarySnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);entries=List.copyOf(entries);sources=List.copyOf(sources);annotations=List.copyOf(annotations);
      notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
      if(bookId.equals(RequestSharedLibraryPacket.NONE)||requestId.equals(RequestSharedLibraryPacket.NONE)||revision<entries.size()
            ||entries.size()>SharedResearchLibrary.MAX_ENTRIES||sources.size()>SpellNotebookBookmarks.MAX_PINS
            ||sharesRemaining<0||sharesRemaining>SharedResearchLibrary.MAX_SHARES||readOnly&&(!entries.isEmpty()||sharesRemaining!=0)
            ||sourceReadOnly&&!sources.isEmpty()||entries.stream().map(SharedResearchLibrary.Entry::id).distinct().count()!=entries.size()
            ||entries.stream().map(SharedResearchLibrary.Entry::recipient).distinct().count()>1)throw new IllegalArgumentException("Invalid shared library snapshot");
      Set<SourceKey> keys=new HashSet<>();for(var source:sources)if(!keys.add(new SourceKey(source.pattern.spells(),source.pattern.dimension())))throw new IllegalArgumentException("Duplicate shareable source");
      Set<UUID> kept=new HashSet<>();for(var entry:entries)if(entry.status()==SharedResearchLibrary.Status.ACCEPTED)kept.add(entry.id());
      Set<UUID> annotated=new HashSet<>();
      if(annotations.size()>entries.size()||readOnly&&!annotations.isEmpty())throw new IllegalArgumentException("Invalid private annotation count");
      for(var annotation:annotations)if(!kept.contains(annotation.entryId())||!annotated.add(annotation.entryId()))throw new IllegalArgumentException("Private annotation must reference one kept entry");
   }
   public String annotationFor(UUID entryId){return entryId==null?"":annotations.stream().filter(annotation->annotation.entryId().equals(entryId)).map(Annotation::note).findFirst().orElse("");}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(SharedLibrarySnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeVarInt(p.sharesRemaining);b.writeBoolean(p.readOnly);b.writeBoolean(p.sourceReadOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.entries.size());
      for(var e:p.entries){b.writeUUID(e.id());b.writeUUID(e.sender());b.writeUUID(e.recipient());b.writeUtf(e.senderName(),SharedResearchLibrary.MAX_NAME);SpellNotebookSnapshotPacket.writePattern(b,e.pattern());b.writeUtf(e.note(),SpellNotebookBookmarks.MAX_NOTE);b.writeVarLong(e.created());b.writeEnum(e.status());}
      b.writeVarInt(p.sources.size());for(var source:p.sources){SpellNotebookSnapshotPacket.writePattern(b,source.pattern);b.writeUtf(source.note,SpellNotebookBookmarks.MAX_NOTE);}
      b.writeVarInt(p.annotations.size());for(var annotation:p.annotations){b.writeUUID(annotation.entryId);b.writeUtf(annotation.note,SpellNotebookBookmarks.MAX_NOTE);}
   }
   private static int bounded(FriendlyByteBuf b,int max){int n=b.readVarInt();if(n<0||n>max)throw new IllegalArgumentException("Shared library wire bound");return n;}
   public static SharedLibrarySnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=bounded(b,Integer.MAX_VALUE),remaining=bounded(b,SharedResearchLibrary.MAX_SHARES);boolean readOnly=b.readBoolean(),sourceReadOnly=b.readBoolean();String notice=b.readUtf(192);
      int count=bounded(b,SharedResearchLibrary.MAX_ENTRIES);List<SharedResearchLibrary.Entry> entries=new ArrayList<>();
      for(int i=0;i<count;i++)entries.add(new SharedResearchLibrary.Entry(b.readUUID(),b.readUUID(),b.readUUID(),b.readUtf(SharedResearchLibrary.MAX_NAME),SpellNotebookSnapshotPacket.readPattern(b),b.readUtf(SpellNotebookBookmarks.MAX_NOTE),b.readVarLong(),b.readEnum(SharedResearchLibrary.Status.class)));
      int saved=bounded(b,SpellNotebookBookmarks.MAX_PINS);List<Source> sources=new ArrayList<>();for(int i=0;i<saved;i++)sources.add(new Source(SpellNotebookSnapshotPacket.readPattern(b),b.readUtf(SpellNotebookBookmarks.MAX_NOTE)));
      int annotated=bounded(b,SharedResearchLibrary.MAX_ENTRIES);List<Annotation> annotations=new ArrayList<>();for(int i=0;i<annotated;i++)annotations.add(new Annotation(b.readUUID(),b.readUtf(SpellNotebookBookmarks.MAX_NOTE)));
      return new SharedLibrarySnapshotPacket(book,request,revision,entries,sources,annotations,remaining,readOnly,sourceReadOnly,notice);
   }
   public static void handle(SharedLibrarySnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SharedLibraryScreen screen)screen.applySnapshot(p);
         else if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SharedLibraryEntryScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
