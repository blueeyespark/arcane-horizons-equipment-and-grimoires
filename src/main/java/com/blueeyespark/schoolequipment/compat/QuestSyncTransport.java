package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.ResourceLocation;

/** Keep the native FTB codec and Architectury splitter within vanilla packet limits. */
public final class QuestSyncTransport {
 private QuestSyncTransport() {}
 private record Access(Method collect,Method packets,Object s2c){}
 private static final ClassValue<Access> ACCESS=new ClassValue<>(){
  @Override protected Access computeValue(Class<?> type){try{
   ClassLoader loader=type.getClassLoader();Class<?> manager=Class.forName("dev.architectury.networking.NetworkManager",false,loader),side=Class.forName("dev.architectury.networking.NetworkManager$Side",false,loader),sink=Class.forName("dev.architectury.networking.transformers.PacketSink",false,loader);
   return new Access(manager.getMethod("collectPackets",sink,side,ResourceLocation.class,FriendlyByteBuf.class),manager.getMethod("toPackets",side,ResourceLocation.class,FriendlyByteBuf.class),side.getField("S2C").get(null));
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Unsupported Architectury packet API",e);}}
 };
 @SuppressWarnings("unchecked") public static void collect(Object sink,Object side,ResourceLocation id,FriendlyByteBuf data){
  try{
   Access access=ACCESS.get(side.getClass());
   if(side==access.s2c()&&id.getNamespace().equals("ftbquests")&&id.getPath().equals("sync_quests")){
    int bytes=data.readableBytes();List<Packet<ClientGamePacketListener>> parts=(List<Packet<ClientGamePacketListener>>)access.packets().invoke(null,side,id,data);
    if(parts.isEmpty()||parts.size()>4096)throw new IllegalStateException("Invalid native quest packet bundle size: "+parts.size());
    Packet<?> packet=parts.size()==1?parts.get(0):new ClientboundBundlePacket(List.copyOf(parts));
    sink.getClass().getMethod("accept",Packet.class).invoke(sink,packet);
    if(parts.size()>1)System.out.println("AH_FTB_QUEST_SYNC_SPLIT bytes="+bytes+" native_parts="+parts.size());
   }else access.collect().invoke(null,sink,side,id,data);
  }catch(InvocationTargetException e){if(e.getCause() instanceof RuntimeException runtime)throw runtime;if(e.getCause() instanceof Error error)throw error;throw new IllegalStateException("Native quest transport failed",e.getCause());
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Unsupported Architectury packet API",e);}
 }
}
