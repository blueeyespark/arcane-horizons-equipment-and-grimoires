package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record PlanGearSnapshotPacket(UUID bookId,UUID requestId,UUID planId,int revision,PlanGearCatalog.Snapshot snapshot){
   public PlanGearSnapshotPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(planId);Objects.requireNonNull(snapshot);if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||planId.equals(GrimoireBuildPlans.NONE)||revision<0||revision!=snapshot.planRevision())throw new IllegalArgumentException("Gear reply identity");}
   public boolean matches(UUID book,UUID request,UUID plan,int expected){return request!=null&&bookId.equals(book)&&requestId.equals(request)&&planId.equals(plan)&&revision==expected;}
   public static void encode(PlanGearSnapshotPacket p,FriendlyByteBuf b){var s=p.snapshot;b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.planId);b.writeVarInt(p.revision);b.writeBoolean(s.available());b.writeVarInt(s.choiceRevision());b.writeUUID(s.token());b.writeBoolean(s.selected()!=null);if(s.selected()!=null)b.writeUtf(s.selected().toString(),192);b.writeVarInt(s.targets().size());
      for(var t:s.targets()){b.writeUtf(t.id().toString(),192);b.writeUtf(t.name(),96);b.writeUtf(t.fingerprint(),64);b.writeVarInt(t.slot());RequestPlanGearPacket.writeCurio(b,t.curio());}b.writeVarInt(s.candidates().size());
      for(var c:s.candidates()){b.writeVarInt(c.index());b.writeUtf(c.name(),96);b.writeUtf(c.location(),96);b.writeVarInt(c.count());b.writeUtf(c.fingerprint(),64);b.writeVarInt(c.allowedSlots());b.writeVarInt(c.suggested());b.writeUtf(c.detail(),256);b.writeVarInt(c.curios().size());for(var address:c.curios())RequestPlanGearPacket.writeCurio(b,address);}b.writeUtf(s.notice(),192);
   }
   public static PlanGearSnapshotPacket decode(FriendlyByteBuf b){UUID book=b.readUUID(),request=b.readUUID(),plan=b.readUUID();int revision=b.readVarInt();boolean available=b.readBoolean();int choice=b.readVarInt();UUID token=b.readUUID();var selected=b.readBoolean()?RequestPlanGearPacket.readId(b):null;int count=b.readVarInt();if(count<0||count>GrimoireBuildPlans.MAX_TARGETS)throw new IllegalArgumentException("Gear target bound");var targets=new ArrayList<PlanGearCatalog.Target>();
      for(int i=0;i<count;i++)targets.add(new PlanGearCatalog.Target(RequestPlanGearPacket.readId(b),b.readUtf(96),b.readUtf(64),b.readVarInt(),RequestPlanGearPacket.readCurio(b)));count=b.readVarInt();if(count<0||count>OwnedAppraisalCatalog.MAX_ROWS)throw new IllegalArgumentException("Gear candidate bound");var candidates=new ArrayList<PlanGearCatalog.Candidate>();
      for(int i=0;i<count;i++){int index=b.readVarInt();String name=b.readUtf(96),location=b.readUtf(96);int amount=b.readVarInt();String fingerprint=b.readUtf(64);int mask=b.readVarInt(),suggested=b.readVarInt();String detail=b.readUtf(256);int roles=b.readVarInt();if(roles<0||roles>CurioPlanInspection.MAX_ROLES)throw new IllegalArgumentException("Curio role bound");var addresses=new ArrayList<CurioPlanInspection.Address>();for(int j=0;j<roles;j++)addresses.add(Objects.requireNonNull(RequestPlanGearPacket.readCurio(b)));candidates.add(new PlanGearCatalog.Candidate(index,name,location,amount,fingerprint,mask,suggested,detail,addresses));}return new PlanGearSnapshotPacket(book,request,plan,revision,new PlanGearCatalog.Snapshot(available,revision,choice,token,selected,targets,candidates,b.readUtf(192)));
   }
   public static void handle(PlanGearSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var ctx=supplier.get();ctx.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.PlanGearScreen screen)screen.applySnapshot(p);}));ctx.setPacketHandled(true);}
}
