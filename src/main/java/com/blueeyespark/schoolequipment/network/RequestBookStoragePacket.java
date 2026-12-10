package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.*;

/** Authenticated actor authority only; book/owner/item NBT never supplies vault contents or unlocks. */
public record RequestBookStoragePacket(UUID book,UUID request,Action action,int revision,int rule,BookUnlockRules.Payment payment){
   public enum Action { REQUEST, UNLOCK_VAULT, OPEN_VAULT, UNLOCK_CRAFTING, OPEN_CRAFTING, UNLOCK_SMITHING, OPEN_SMITHING, SORT_VAULT, UNLOCK_ANVIL, OPEN_ANVIL, OPEN_ARCHIVE }
   public RequestBookStoragePacket(UUID book,UUID request,Action action,int revision,int rule){this(book,request,action,revision,rule,BookUnlockRules.Payment.ITEMS);}
   private static final Map<ServerPlayer,BookServiceRequestBudget> REQUESTS=new WeakHashMap<>();
   public RequestBookStoragePacket {Objects.requireNonNull(book);Objects.requireNonNull(request);Objects.requireNonNull(action);Objects.requireNonNull(payment);if(book.equals(new UUID(0,0))||request.equals(new UUID(0,0))||revision<0||rule!=BookServices.RULE_VERSION)throw new IllegalArgumentException("Storage request");}
   public static void encode(RequestBookStoragePacket p,FriendlyByteBuf b){b.writeUUID(p.book);b.writeUUID(p.request);b.writeEnum(p.action);b.writeVarInt(p.revision);b.writeVarInt(p.rule);b.writeEnum(p.payment);}
   public static RequestBookStoragePacket decode(FriendlyByteBuf b){return new RequestBookStoragePacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readVarInt(),b.readVarInt(),b.readEnum(BookUnlockRules.Payment.class));}
   public static void handle(RequestBookStoragePacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var actor=context.getSender();if(actor==null)return;var data=BookVaults.get(actor.serverLevel());String notice="Personal storage is owned by you in this world; copied books share no items or permissions.";boolean open=false;
         long now=actor.level().getGameTime();
         if(!BookServices.accessible(actor,p.book))notice="Carry the book or use its nearby lectern to access storage/workspaces.";
         else if(!REQUESTS.computeIfAbsent(actor,key->new BookServiceRequestBudget()).accept(budgetKind(p.action),now))notice="Please wait briefly, then refresh.";
         else{
            if(p.action==Action.UNLOCK_VAULT||p.action==Action.UNLOCK_CRAFTING||p.action==Action.UNLOCK_SMITHING||p.action==Action.UNLOCK_ANVIL){
               var service=p.action==Action.UNLOCK_VAULT?BookServices.Service.VAULT:p.action==Action.UNLOCK_CRAFTING?BookServices.Service.CRAFTING:p.action==Action.UNLOCK_SMITHING?BookServices.Service.SMITHING:BookServices.Service.ANVIL;
               boolean wasOwned=BookServices.unlocked(data.view(actor.getUUID()),service);var result=BookServices.unlock(actor,p.book,service,p.revision,p.rule,p.payment);notice=result.notice();
               if(result.success()&&!wasOwned)com.blueeyespark.schoolequipment.research.ResearchLedger.record(actor,com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.ACQUISITION,"book_service_unlocked",new net.minecraft.resources.ResourceLocation("school_equipment_complements",service.name().toLowerCase(java.util.Locale.ROOT)),1,"Server-confirmed permanent unlock; payment="+p.payment.name());
            }
            else if(p.action==Action.SORT_VAULT)notice="Use the main storage Name/Amount sort control. No separate vault is available.";
            else if(p.action!=Action.REQUEST){var service=p.action==Action.OPEN_VAULT||p.action==Action.OPEN_ARCHIVE?BookServices.Service.VAULT:p.action==Action.OPEN_CRAFTING?BookServices.Service.CRAFTING:p.action==Action.OPEN_SMITHING?BookServices.Service.SMITHING:BookServices.Service.ANVIL;open=BookServices.allowed(actor,p.book,service);if(!open)notice="This book service is locked or preserved read-only. Review its unlock requirements.";else if(!BookArchiveData.get(actor.serverLevel()).ensure(actor.getUUID())){open=false;notice="Archive unavailable or preserved read-only. Existing contents are retained; ask the world host to review storage access.";}}
         }
         var view=data.view(actor.getUUID());var counts=new ArrayList<Integer>();try{for(var cost:BookServices.costs(BookServices.Service.VAULT))counts.add(BookServices.held(actor,cost.item()));for(var cost:BookServices.costs(BookServices.Service.CRAFTING))counts.add(BookServices.held(actor,cost.item()));for(var cost:BookServices.costs(BookServices.Service.SMITHING))counts.add(BookServices.held(actor,cost.item()));for(var cost:BookServices.costs(BookServices.Service.ANVIL))counts.add(BookServices.held(actor,cost.item()));}catch(RuntimeException|LinkageError unavailable){counts=new ArrayList<>(List.of(0,0,0,0,0,0,0,0,0,0,0));notice="Material/provider inspection unavailable. Existing storage is retained.";open=false;}
         CHANNEL(actor,new BookStorageSnapshotPacket(p.book,p.request,view.readOnly(),view.vault(),view.crafting(),view.smithing(),view.anvil(),view.revision(),view.occupied(),counts,notice,BookServices.paymentBook(actor,p.book).map(com.blueeyespark.schoolequipment.grimoire.GrimoireData::insight).orElse(0),BookServices.paymentBook(actor,p.book).isPresent()));
         if(p.payment==BookUnlockRules.Payment.INSIGHT)BookServices.paymentBook(actor,p.book).ifPresent(master->GrimoireSync.send(actor,master,false));
         if(open&&p.action==Action.OPEN_ARCHIVE)BookWorkshopMenus.openArchive(actor,p.book);
         else if(open)BookWorkshopMenus.open(actor,p.book,p.action==Action.OPEN_VAULT?BookServices.Service.VAULT:p.action==Action.OPEN_CRAFTING?BookServices.Service.CRAFTING:p.action==Action.OPEN_SMITHING?BookServices.Service.SMITHING:BookServices.Service.ANVIL);

      });context.setPacketHandled(true);
   }
   public static BookServiceRequestBudget.Kind budgetKind(Action action){return switch(action){
      case REQUEST->BookServiceRequestBudget.Kind.VIEW;
      case SORT_VAULT,UNLOCK_VAULT,UNLOCK_CRAFTING,UNLOCK_SMITHING,UNLOCK_ANVIL->BookServiceRequestBudget.Kind.UPDATE;
      default->BookServiceRequestBudget.Kind.OPEN;
   };}
   private static void CHANNEL(ServerPlayer actor,BookStorageSnapshotPacket packet){ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),packet);}
}
