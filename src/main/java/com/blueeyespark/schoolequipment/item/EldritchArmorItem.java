package com.blueeyespark.schoolequipment.item;

import com.blueeyespark.schoolequipment.client.EldritchArmorRendererFactory;
import com.blueeyespark.schoolequipment.bridge.iron.NativeImbuableArmorItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class EldritchArmorItem extends NativeImbuableArmorItem {
   public EldritchArmorItem(ArmorItem.Type type) {
      super(new SchoolArmorMaterial(type), type, (new Item.Properties()).stacksTo(1));
   }

   public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
      return "school_equipment_complements:textures/models/armor/eldritch_seer.png";
   }

   public GeoArmorRenderer<?> supplyRenderer() {
      return EldritchArmorRendererFactory.create();
   }
}
