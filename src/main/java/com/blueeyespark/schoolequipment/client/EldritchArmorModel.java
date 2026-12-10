package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.item.EldritchArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class EldritchArmorModel extends GeoModel<EldritchArmorItem> {
   public ResourceLocation getModelResource(EldritchArmorItem item) {
      return new ResourceLocation("school_equipment_complements", "geo/sec_mage_armor.geo.json");
   }

   public ResourceLocation getTextureResource(EldritchArmorItem item) {
      return new ResourceLocation("school_equipment_complements", "textures/models/armor/eldritch_seer.png");
   }

   public ResourceLocation getAnimationResource(EldritchArmorItem item) {
      return new ResourceLocation("school_equipment_complements", "animations/sec_mage_armor.animation.json");
   }
}
