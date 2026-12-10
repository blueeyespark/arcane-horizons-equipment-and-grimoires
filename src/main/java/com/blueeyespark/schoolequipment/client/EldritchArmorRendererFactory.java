package com.blueeyespark.schoolequipment.client;

import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/** Keeps client model classes out of common item registration on dedicated servers. */
@OnlyIn(Dist.CLIENT)
public final class EldritchArmorRendererFactory {
   private EldritchArmorRendererFactory() {}

   public static GeoArmorRenderer<?> create() {
      return new GenericCustomArmorRenderer(new EldritchArmorModel());
   }
}
