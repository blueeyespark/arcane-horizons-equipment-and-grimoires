package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record RequestResearchTrophiesPacket(UUID bookId,UUID requestId,ResearchCosmetics.Action action,ResearchTrophies.Badge badge) {
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestResearchTrophiesPacket(UUID bookId,UUID requestId){this(bookId,requestId,ResearchCosmetics.Action.REQUEST,null);}
   public RequestResearchTrophiesPacket {Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);
      if(ResearchCosmetics.selection(action)!=(badge!=null))throw new IllegalArgumentException("Invalid title action");}
   public static void encode(RequestResearchTrophiesPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeBoolean(p.badge!=null);if(p.badge!=null)b.writeEnum(p.badge);}
   public static RequestResearchTrophiesPacket decode(FriendlyByteBuf b){return new RequestResearchTrophiesPacket(b.readUUID(),b.readUUID(),b.readEnum(ResearchCosmetics.Action.class),b.readBoolean()?b.readEnum(ResearchTrophies.Badge.class):null);}
   /** Feedback reflects the server mutation result, never the requested choice alone. */
   public static String actionNotice(ResearchCosmetics.Action action,boolean readOnly,boolean changed,ResearchTrophies.Badge badge){
      Objects.requireNonNull(action);
      if(readOnly)return "Cosmetic preferences are preserved read-only because their saved format is unsupported or invalid. No preference was changed.";
      if(action==ResearchCosmetics.Action.REQUEST)return "";
      String label=switch(action){case SELECT,CLEAR->"Title";case SELECT_COVER,CLEAR_COVER->"Cover";case SELECT_BOOKMARK,CLEAR_BOOKMARK->"Bookmark";case SELECT_DISPLAY_1,CLEAR_DISPLAY_1->"Showcase slot 1";case SELECT_DISPLAY_2,CLEAR_DISPLAY_2->"Showcase slot 2";case SELECT_DISPLAY_3,CLEAR_DISPLAY_3->"Showcase slot 3";case REQUEST->"Preference";};
      if(!changed)return label+" change rejected: completion evidence, showcase uniqueness or preference capacity prevented the change. Your prior selection is retained.";
      if(ResearchCosmetics.clear(action))return label+" cleared. This changes only your cosmetic preference.";
      return label+" selected: "+Objects.requireNonNull(badge).title()+". This changes only your cosmetic preference.";
   }
   public static void handle(RequestResearchTrophiesPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).filter(book->com.blueeyespark.schoolequipment.grimoire.GrimoireData.hasPersistentBookId(book)&&com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(book).equals(p.bookId)).ifPresent(book->{
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);boolean throttled=last!=null&&now>=last&&now-last<4;
            var contracts=ResearchContracts.get(player.serverLevel());var trophies=ResearchTrophies.observe(contracts.rows(player.getUUID()));var cosmetics=ResearchCosmetics.get(player.serverLevel());String notice;
            if(throttled)notice="Please wait a moment, then REFRESH. No preference was changed.";
            else if(p.action!=ResearchCosmetics.Action.REQUEST&&(!player.isAlive()||player.isSpectator()))notice="Cosmetic edits require a living, non-spectator player.";
            else{REQUESTS.put(player,now);boolean changed=(!contracts.readOnly()||ResearchCosmetics.clear(p.action))&&cosmetics.change(player.getUUID(),p.action,p.badge,trophies);
               notice=contracts.readOnly()?"Contract evidence is unavailable or preserved read-only; no trophy completion is confirmed. Your saved cosmetic preference is retained unless explicitly cleared.":actionNotice(p.action,cosmetics.readOnly(),changed,p.badge);}
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ResearchTrophiesSnapshotPacket(p.bookId,p.requestId,trophies,cosmetics.selected(player.getUUID(),trophies),notice,cosmetics.selectedCover(player.getUUID(),trophies),cosmetics.selectedBookmark(player.getUUID(),trophies),cosmetics.display(player.getUUID(),trophies)));
         });
      });context.setPacketHandled(true);
   }
}
