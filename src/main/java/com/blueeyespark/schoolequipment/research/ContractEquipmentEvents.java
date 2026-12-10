package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;

/** Inspect real worn slots on the server only, once per second, only for pending contracts. */
public final class ContractEquipmentEvents {
   private static final Map<ServerPlayer,Long> WARNINGS=new WeakHashMap<>();
   private ContractEquipmentEvents() {}
   public static void playerTick(TickEvent.PlayerTickEvent event){
      if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount%20!=0)return;
      observe(player);
   }
   public static void observe(ServerPlayer player){
      if(!player.isAlive() || player.isSpectator())return;
      var data=ResearchContracts.get(player.serverLevel());var catalog=ResearchContractDefinitions.INSTANCE.all();long tick=player.level().getGameTime();
      if(!data.needsWornObservation(player.getUUID(),null,tick,catalog))return;
      try{
         Set<net.minecraft.resources.ResourceLocation> seen=new LinkedHashSet<>();
         for(var stack:GrimoireBuildPlans.worn(player))if(!stack.isEmpty()){
            var id=BuiltInRegistries.ITEM.getKey(stack.getItem());if(id!=null)seen.add(id);
         }
         for(var id:seen){
            if(!data.needsWornObservation(player.getUUID(),id.toString(),tick,catalog))continue;
            ResearchLedger.record(player,ResearchLedger.Domain.WORLD_OBSERVATION,"worn_equipment_observed",id,1,
               "Observed in worn armor or functional Curios; hands, inventory, cosmetics and containers excluded");
         }
      }catch(RuntimeException | LinkageError providerFailure){
         Long last=WARNINGS.get(player);
         if(last==null || tick<last || tick-last>=1200){
            WARNINGS.put(player,tick);
            com.mojang.logging.LogUtils.getLogger().warn("Worn-equipment observation unavailable for {} ({})",player.getUUID(),providerFailure.getClass().getSimpleName());
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("Equipment contract observation unavailable; check addon equipment slots."),true);
         }
      }
   }
}
