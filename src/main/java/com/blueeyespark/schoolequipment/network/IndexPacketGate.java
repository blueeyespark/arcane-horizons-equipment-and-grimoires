package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.IndexAccess;
import java.util.*;
import java.util.function.*;
import net.minecraftforge.network.NetworkEvent;

/** One main-thread boundary for Index-owned network actions, including child/shortcut routes. */
public final class IndexPacketGate {
   private static final Map<net.minecraft.server.level.ServerPlayer,Long> NOTICES=new WeakHashMap<>();
   public static boolean protects(Class<?> type){return com.blueeyespark.schoolequipment.research.IndexFeature.packet(type)!=null;}
   public static long requiredMask(Object packet){
      var feature=com.blueeyespark.schoolequipment.research.IndexFeature.packet(packet.getClass());long mask=feature==null?0:feature.bit();
      if(packet instanceof ManageBuildPlanPacket p&&p.action()==com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.Action.ADD_UPGRADE)mask|=com.blueeyespark.schoolequipment.research.IndexFeature.ORB_PLANNER.bit();
      if(packet instanceof RequestResearchTrophiesPacket p&&p.action()!=com.blueeyespark.schoolequipment.research.ResearchCosmetics.Action.REQUEST&&p.action()!=com.blueeyespark.schoolequipment.research.ResearchCosmetics.Action.SELECT&&p.action()!=com.blueeyespark.schoolequipment.research.ResearchCosmetics.Action.CLEAR)mask|=com.blueeyespark.schoolequipment.research.IndexFeature.SHOWCASE.bit();
      return mask;
   }
   public static boolean allows(net.minecraft.server.level.ServerPlayer actor,Object packet){long required=requiredMask(packet);return required==0||IndexAccess.allowed(actor)&&(com.blueeyespark.schoolequipment.research.IndexFeatureAccess.get(actor.serverLevel()).mask(actor.getUUID())&required)==required;}
   public static <T> BiConsumer<T,Supplier<NetworkEvent.Context>> wrap(Class<T> type,BiConsumer<T,Supplier<NetworkEvent.Context>> handler){
      if(!protects(type))return handler;
      return (packet,supplier)->{var context=supplier.get();context.enqueueWork(()->{
         var actor=context.getSender();if(actor==null)return;
         var feature=com.blueeyespark.schoolequipment.research.IndexFeature.packet(type);
         long missing=requiredMask(packet)&~com.blueeyespark.schoolequipment.research.IndexFeatureAccess.get(actor.serverLevel()).mask(actor.getUUID());for(var needed:com.blueeyespark.schoolequipment.research.IndexFeature.values())if((missing&needed.bit())!=0){feature=needed;break;}
         if(allows(actor,packet)){handler.accept(packet,supplier);return;}
         long now=actor.level().getGameTime();var last=NOTICES.get(actor);if(last==null||now<last||now-last>=20){NOTICES.put(actor,now);actor.displayClientMessage(net.minecraft.network.chat.Component.literal(IndexAccess.allowed(actor)?"Locked: "+feature.title()+". Open its Index entry to view requirements and unlock it.":"Index locked: unlock 10 distinct spells and reach Mastery Rank 5 with 4 spells. Practise through the main spellbook."),true);}
      });context.setPacketHandled(true);};
   }
   private IndexPacketGate(){}
}
