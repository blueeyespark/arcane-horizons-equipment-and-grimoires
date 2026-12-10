package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.training.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class TrainingDummyRenderer{
   private TrainingDummyRenderer(){}
   @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event){
      event.registerEntityRenderer(TrainingEntities.DUMMY.get(),context->new HumanoidMobRenderer<TrainingDummy,HumanoidModel<TrainingDummy>>(context,new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),0.3F){
         @Override public ResourceLocation getTextureLocation(TrainingDummy entity){return new ResourceLocation("minecraft","textures/entity/armorstand/wood.png");}
      });
   }
}
