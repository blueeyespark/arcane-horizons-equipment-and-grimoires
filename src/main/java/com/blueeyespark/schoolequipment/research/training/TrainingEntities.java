package com.blueeyespark.schoolequipment.research.training;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import net.minecraft.world.entity.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class TrainingEntities{
   public static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,ArcaneHorizons.MODID);
   public static final RegistryObject<EntityType<TrainingDummy>> DUMMY=TYPES.register("training_effigy",()->EntityType.Builder.of(TrainingDummy::new,MobCategory.MISC)
      .sized(0.6F,1.8F).clientTrackingRange(8).updateInterval(3).noSave().noSummon().build(ArcaneHorizons.MODID+":training_effigy"));
   private TrainingEntities(){}
   @SubscribeEvent public static void attributes(EntityAttributeCreationEvent event){event.put(DUMMY.get(),TrainingDummy.attributes().build());}
}
