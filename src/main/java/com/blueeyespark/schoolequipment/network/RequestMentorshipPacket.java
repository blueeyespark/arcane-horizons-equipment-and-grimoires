package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** No alleged lesson evidence, owner ID, amount or spell arrives from the client. */
public record RequestMentorshipPacket(UUID bookId,UUID requestId,Action action,int revision,UUID lesson,String target,PracticalTrials.Kind kind){
   public RequestMentorshipPacket(UUID bookId,UUID requestId,Action action,int revision,UUID lesson,String target){this(bookId,requestId,action,revision,lesson,target,PracticalTrials.Kind.FINISHER);}
   public enum Action{REQUEST,INVITE,ACCEPT,REVIEW,LEAVE,CLAIM}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestMentorshipPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(lesson);Objects.requireNonNull(target);Objects.requireNonNull(kind);
      if(!Mentorship.identity(bookId)||!Mentorship.identity(requestId)||revision<0||target.length()>16
         ||(action==Action.REQUEST?(revision!=0||!lesson.equals(Mentorship.NONE)||!target.isEmpty()):action==Action.INVITE?(!lesson.equals(Mentorship.NONE)||!target.matches("[A-Za-z0-9_]{1,16}")):(!Mentorship.identity(lesson)||!target.isEmpty())))throw new IllegalArgumentException("Invalid mentorship request");
   }
   public static void encode(RequestMentorshipPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeVarInt(p.revision);b.writeUUID(p.lesson);b.writeUtf(p.target,16);b.writeEnum(p.kind);}
   public static RequestMentorshipPacket decode(FriendlyByteBuf b){return new RequestMentorshipPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readVarInt(),b.readUUID(),b.readUtf(16),b.readEnum(PracticalTrials.Kind.class));}
   public static boolean nearby(ServerPlayer a,ServerPlayer b){return a!=null&&b!=null&&a!=b&&a.isAlive()&&b.isAlive()&&!a.isSpectator()&&!b.isSpectator()&&a.level()==b.level()&&a.distanceToSqr(b)<=1024;}
   public static void handle(RequestMentorshipPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var actor=context.getSender();if(actor==null)return;var carried=GrimoireLocator.findMaster(actor,p.bookId);if(carried.isEmpty())return;
         try{
            var data=Mentorship.get(actor.serverLevel());var finisher=PracticalTrials.get(actor.serverLevel());var marksman=PracticalTrials.get(actor.serverLevel(),PracticalTrials.Kind.MARKSMAN);var trials=p.kind==PracticalTrials.Kind.FINISHER?finisher:marksman;long now=actor.level().getGameTime();Long last=REQUESTS.get(actor);String notice="Private "+p.kind.title+" lessons. Mentors need that completed trial; student consent shares only a new matching lesson citation.";
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then REFRESH Mentorship.";
            else{
               REQUESTS.put(actor,now);
               if(p.action!=Action.REQUEST){
                  if(!actor.isAlive()||actor.isSpectator())notice="Mentorship changes require a living non-spectator player.";
                  else if(p.action==Action.INVITE){
                     var target=actor.server.getPlayerList().getPlayerByName(p.target);
                     notice=!nearby(actor,target)||GrimoireLocator.findMaster(target).isEmpty()?"Invite a nearby online book user within 32 blocks in this dimension.":data.invite(actor.getUUID(),actor.getGameProfile().getName(),target.getUUID(),target.getGameProfile().getName(),p.revision,p.kind,finisher,marksman,now);
                  }else{
                     var lesson=data.find(actor.getUUID(),p.lesson);
                     if(lesson==null||lesson.kind()!=p.kind)notice="This lesson or selected trial is unavailable to you. REFRESH.";
                     else if(p.action==Action.CLAIM){var result=data.claim(actor.getUUID(),p.lesson,p.revision,carried.get());notice=result.message();if(result.paid()>0){actor.getInventory().setChanged();actor.containerMenu.broadcastChanges();GrimoireSync.send(actor,carried.get(),false);}}
                     else if(p.action==Action.LEAVE)notice=data.leave(actor.getUUID(),p.lesson,p.revision);
                     else{
                        var partner=actor.server.getPlayerList().getPlayer(lesson.mentor().equals(actor.getUUID())?lesson.student():lesson.mentor());
                        if(!nearby(actor,partner))notice="Both participants must be online and within 32 blocks in the same dimension for consent or review.";
                        else notice=p.action==Action.ACCEPT?data.accept(actor.getUUID(),p.lesson,p.revision,finisher,marksman,now):data.review(actor.getUUID(),p.lesson,p.revision,finisher,marksman,now);
                     }
                  }
               }
            }
            boolean available=!data.readOnly()&&!trials.readOnly();
            var rows=data.rows(actor.getUUID()).stream().filter(row->row.kind()==p.kind).toList();var paid=new HashSet<UUID>();for(var row:rows)if(data.rewarded(actor.getUUID(),row.id()))paid.add(row.id());
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new MentorshipSnapshotPacket(p.bookId,p.requestId,data.revision(actor.getUUID()),rows,data.readOnly(),available,available&&Mentorship.eligible(trials,actor.getUUID()),notice,p.kind,paid));
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new MentorshipSnapshotPacket(p.bookId,p.requestId,0,List.of(),true,false,false,"Mentorship unavailable. No lesson change is confirmed; REFRESH.",p.kind));
         }
      });context.setPacketHandled(true);
   }
}
