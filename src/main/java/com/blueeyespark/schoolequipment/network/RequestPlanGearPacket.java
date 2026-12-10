package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Client references a server-owned catalog row, never sends item data or a fingerprint as authority. */
public record RequestPlanGearPacket(UUID bookId,UUID requestId,UUID planId,int planRevision,int choiceRevision,Action action,ResourceLocation target,UUID token,int index,int slot,CurioPlanInspection.Address curio){
   public RequestPlanGearPacket(UUID bookId,UUID requestId,UUID planId,int planRevision,int choiceRevision,Action action,ResourceLocation target,UUID token,int index,int slot){this(bookId,requestId,planId,planRevision,choiceRevision,action,target,token,index,slot,null);}
   public enum Action{REQUEST,SELECT,CLEAR}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestPlanGearPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(planId);Objects.requireNonNull(action);Objects.requireNonNull(token);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||planId.equals(GrimoireBuildPlans.NONE)||planRevision<0||choiceRevision<0||target!=null&&target.toString().length()>192
         ||curio!=null&&(action!=Action.SELECT||slot!= -1)
         ||action==Action.REQUEST&&(choiceRevision!=0||!token.equals(GrimoireBuildPlans.NONE)||index!= -1||slot!= -1)
         ||action==Action.CLEAR&&(target==null||!token.equals(GrimoireBuildPlans.NONE)||index!= -1||slot!= -1)
         ||action==Action.SELECT&&(target==null||token.equals(GrimoireBuildPlans.NONE)||index<0||index>=OwnedAppraisalCatalog.MAX_ROWS||slot< -1||slot>=net.minecraft.world.entity.EquipmentSlot.values().length))throw new IllegalArgumentException("Invalid plan gear request");
   }
   public static void writeCurio(FriendlyByteBuf b,CurioPlanInspection.Address address){b.writeBoolean(address!=null);if(address!=null){b.writeUtf(address.identifier(),64);b.writeVarInt(address.index());}}
   public static CurioPlanInspection.Address readCurio(FriendlyByteBuf b){return b.readBoolean()?new CurioPlanInspection.Address(b.readUtf(64),b.readVarInt()):null;}
   static ResourceLocation readId(FriendlyByteBuf b){String s=b.readUtf(192);var id=ResourceLocation.tryParse(s);if(id==null||!id.toString().equals(s))throw new IllegalArgumentException("Plan gear ID");return id;}
   public static void encode(RequestPlanGearPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.planId);b.writeVarInt(p.planRevision);b.writeVarInt(p.choiceRevision);b.writeEnum(p.action);b.writeBoolean(p.target!=null);if(p.target!=null)b.writeUtf(p.target.toString(),192);b.writeUUID(p.token);b.writeVarInt(p.index);b.writeVarInt(p.slot);writeCurio(b,p.curio);}
   public static RequestPlanGearPacket decode(FriendlyByteBuf b){return new RequestPlanGearPacket(b.readUUID(),b.readUUID(),b.readUUID(),b.readVarInt(),b.readVarInt(),b.readEnum(Action.class),b.readBoolean()?readId(b):null,b.readUUID(),b.readVarInt(),b.readVarInt(),readCurio(b));}
   public static void handle(RequestPlanGearPacket p,Supplier<NetworkEvent.Context> supplier){var ctx=supplier.get();ctx.enqueueWork(()->{
      var actor=ctx.getSender();if(actor==null)return;PlanGearCatalog.Snapshot snapshot;
      try{var book=GrimoireLocator.findMaster(actor,p.bookId).filter(b->GrimoireData.hasPersistentBookId(b)&&GrimoireData.bookId(b).equals(p.bookId));long now=actor.level().getGameTime();Long last=REQUESTS.get(actor);
         if(book.isEmpty())snapshot=PlanGearCatalog.unavailable(p.planRevision,"The identified Master Grimoire is no longer carried.");
         else if(last!=null&&now>=last&&now-last<20)snapshot=PlanGearCatalog.unavailable(p.planRevision,"Please wait one game second, then REFRESH saved gear.");
         else{REQUESTS.put(actor,now);GrimoireBuildPlans.Result result=null;
            if(p.action==Action.SELECT)result=PlanGearCatalog.select(actor,book.get(),p.bookId,p.planId,p.planRevision,p.choiceRevision,p.target,p.token,p.index,p.slot,p.curio);
            else if(p.action==Action.CLEAR)result=PlanEquipmentChoices.save(actor,book.get(),p.planId,p.planRevision,p.choiceRevision,p.target,null,-1);
            snapshot=PlanGearCatalog.capture(actor,book.get(),p.bookId,p.planId,p.planRevision,p.target);
            if(result!=null)snapshot=new PlanGearCatalog.Snapshot(snapshot.available(),snapshot.planRevision(),snapshot.choiceRevision(),snapshot.token(),snapshot.selected(),snapshot.targets(),snapshot.candidates(),OwnedAppraisalCatalog.clean(result.message(),192));
         }
      }catch(RuntimeException|LinkageError unsafe){snapshot=PlanGearCatalog.unavailable(p.planRevision,"Saved gear could not be safely inspected. Existing choices were retained.");}
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new PlanGearSnapshotPacket(p.bookId,p.requestId,p.planId,p.planRevision,snapshot));
   });ctx.setPacketHandled(true);}
}
