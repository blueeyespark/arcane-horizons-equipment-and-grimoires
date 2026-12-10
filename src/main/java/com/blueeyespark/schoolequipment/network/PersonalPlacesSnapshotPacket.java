package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Private server-owned coordinates only; never terrain, teleport or another player's discovery authority. */
public record PersonalPlacesSnapshotPacket(UUID bookId,UUID requestId,int revision,ResourceLocation dimension,BlockPos origin,
      List<PersonalResearchPlaces.Place> places,boolean readOnly,String notice) {
   private record Location(ResourceLocation dimension,BlockPos position){}
   public PersonalPlacesSnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(dimension);Objects.requireNonNull(origin);
      places=List.copyOf(places);origin=origin.immutable();notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
      if(revision<places.size()||dimension.getPath().isEmpty()||dimension.toString().length()>192||!validPosition(origin)
            ||places.size()>PersonalResearchPlaces.MAX_PLACES||readOnly&&!places.isEmpty()
            ||places.stream().map(PersonalResearchPlaces.Place::id).distinct().count()!=places.size()
            ||places.stream().map(p->new Location(p.dimension(),p.position())).distinct().count()!=places.size())throw new IllegalArgumentException("Invalid personal places snapshot");
   }
   public static boolean validPosition(BlockPos pos){return pos!=null&&pos.getX()>=-33554432&&pos.getX()<=33554431&&pos.getZ()>=-33554432&&pos.getZ()<=33554431&&pos.getY()>=-2048&&pos.getY()<=2047;}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(PersonalPlacesSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeUtf(p.dimension.toString(),192);b.writeBlockPos(p.origin);
      b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.places.size());
      for(var place:p.places){b.writeUUID(place.id());b.writeUtf(place.label(),PersonalResearchPlaces.MAX_LABEL);b.writeUtf(place.dimension().toString(),192);b.writeBlockPos(place.position());b.writeVarLong(place.time());}
   }
   private static int bounded(FriendlyByteBuf b,int min,int max){int value=b.readVarInt();if(value<min||value>max)throw new IllegalArgumentException("Personal places wire bound");return value;}
   private static ResourceLocation id(FriendlyByteBuf b){String raw=b.readUtf(192);var id=ResourceLocation.tryParse(raw);if(id==null||id.getPath().isEmpty()||!raw.equals(id.toString()))throw new IllegalArgumentException("Invalid personal map dimension");return id;}
   public static PersonalPlacesSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=bounded(b,0,Integer.MAX_VALUE);var dimension=id(b);var origin=b.readBlockPos();boolean readOnly=b.readBoolean();String notice=b.readUtf(192);
      int count=bounded(b,0,PersonalResearchPlaces.MAX_PLACES);List<PersonalResearchPlaces.Place> places=new ArrayList<>();
      for(int i=0;i<count;i++)places.add(new PersonalResearchPlaces.Place(b.readUUID(),b.readUtf(PersonalResearchPlaces.MAX_LABEL),id(b),b.readBlockPos(),b.readVarLong()));
      return new PersonalPlacesSnapshotPacket(book,request,revision,dimension,origin,places,readOnly,notice);
   }
   public static void handle(PersonalPlacesSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.PersonalPlacesScreen screen)screen.apply(p);
      }));context.setPacketHandled(true);
   }
}
