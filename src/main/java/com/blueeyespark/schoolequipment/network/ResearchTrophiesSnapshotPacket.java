package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import com.blueeyespark.schoolequipment.research.ResearchCosmetics;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ResearchTrophiesSnapshotPacket(UUID bookId,UUID requestId,List<ResearchTrophies.Trophy> trophies,ResearchTrophies.Badge selectedBadge,String notice,ResearchTrophies.Badge selectedCover,ResearchTrophies.Badge selectedBookmark,List<ResearchCosmetics.Display> display){
   public ResearchTrophiesSnapshotPacket(UUID bookId,UUID requestId,List<ResearchTrophies.Trophy> trophies,ResearchTrophies.Badge selectedBadge,String notice,ResearchTrophies.Badge selectedCover){this(bookId,requestId,trophies,selectedBadge,notice,selectedCover,null,List.of());}
   public ResearchTrophiesSnapshotPacket(UUID bookId,UUID requestId,List<ResearchTrophies.Trophy> trophies,ResearchTrophies.Badge selectedBadge,String notice){this(bookId,requestId,trophies,selectedBadge,notice,null);}
   public static final int MAX_NOTICE=192;
   public ResearchTrophiesSnapshotPacket(UUID bookId,UUID requestId,List<ResearchTrophies.Trophy> trophies){this(bookId,requestId,trophies,null,"");}
   public ResearchTrophiesSnapshotPacket(UUID bookId,UUID requestId,List<ResearchTrophies.Trophy> trophies,ResearchTrophies.Badge selectedBadge){this(bookId,requestId,trophies,selectedBadge,"");}
   public ResearchTrophiesSnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);trophies=List.copyOf(trophies);
      if(trophies.size()!=ResearchTrophies.MAX_TROPHIES)throw new IllegalArgumentException("Trophy snapshot bound");
      for(int i=0;i<trophies.size();i++)if(trophies.get(i).badge().ordinal()!=i)throw new IllegalArgumentException("Trophy order/duplicate");
      if(selectedBadge!=null && !trophies.get(selectedBadge.ordinal()).earned())throw new IllegalArgumentException("Unearned selected title");
      if(selectedCover!=null&&!trophies.get(selectedCover.ordinal()).earned())throw new IllegalArgumentException("Unearned selected cover");
      if(selectedBookmark!=null&&!trophies.get(selectedBookmark.ordinal()).earned())throw new IllegalArgumentException("Unearned bookmark");
      display=List.copyOf(display);if(display.size()>3||display.stream().map(ResearchCosmetics.Display::slot).distinct().count()!=display.size()||display.stream().map(ResearchCosmetics.Display::badge).distinct().count()!=display.size())throw new IllegalArgumentException("Unearned or duplicate showcase");for(var choice:display)if(!trophies.get(choice.badge().ordinal()).earned())throw new IllegalArgumentException("Unearned showcase");
      notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
   }
   public boolean matches(UUID book,UUID request){return request!=null && bookId.equals(book) && requestId.equals(request);}
   public static void encode(ResearchTrophiesSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.trophies.size());
      for(var trophy:p.trophies){b.writeEnum(trophy.badge());b.writeBoolean(trophy.earned());b.writeUtf(trophy.evidence(),ResearchTrophies.MAX_EVIDENCE);}
      b.writeBoolean(p.selectedBadge!=null);if(p.selectedBadge!=null)b.writeEnum(p.selectedBadge);
      b.writeUtf(p.notice,MAX_NOTICE);b.writeBoolean(p.selectedCover!=null);if(p.selectedCover!=null)b.writeEnum(p.selectedCover);b.writeBoolean(p.selectedBookmark!=null);if(p.selectedBookmark!=null)b.writeEnum(p.selectedBookmark);b.writeVarInt(p.display.size());for(var d:p.display){b.writeVarInt(d.slot());b.writeEnum(d.badge());}
   }
   public static ResearchTrophiesSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int size=b.readVarInt();
      if(size!=ResearchTrophies.MAX_TROPHIES)throw new IllegalArgumentException("Trophy wire bound");
      List<ResearchTrophies.Trophy> trophies=new ArrayList<>();
      for(int i=0;i<size;i++)trophies.add(new ResearchTrophies.Trophy(b.readEnum(ResearchTrophies.Badge.class),b.readBoolean(),b.readUtf(ResearchTrophies.MAX_EVIDENCE)));
      var selected=b.readBoolean()?b.readEnum(ResearchTrophies.Badge.class):null;
      String notice=b.readUtf(MAX_NOTICE);var cover=b.readBoolean()?b.readEnum(ResearchTrophies.Badge.class):null;var bookmark=b.readBoolean()?b.readEnum(ResearchTrophies.Badge.class):null;int count=b.readVarInt();if(count<0||count>3)throw new IllegalArgumentException("Showcase wire bound");var display=new ArrayList<ResearchCosmetics.Display>();for(int i=0;i<count;i++)display.add(new ResearchCosmetics.Display(b.readVarInt(),b.readEnum(ResearchTrophies.Badge.class)));
      return new ResearchTrophiesSnapshotPacket(book,request,trophies,selected,notice,cover,bookmark,display);
   }
   public static void handle(ResearchTrophiesSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.GrimoireShowcaseScreen showcase)showcase.apply(p);
         else if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ResearchTrophiesScreen screen)screen.apply(p);
         else if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.MasterGrimoireScreen screen)screen.applyResearchTrophies(p);
      }));context.setPacketHandled(true);
   }
}
