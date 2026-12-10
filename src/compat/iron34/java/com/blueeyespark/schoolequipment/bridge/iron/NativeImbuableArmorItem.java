package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.item.armor.ImbuableChestplateArmorItem;
import io.redspace.ironsspellbooks.item.armor.IronsExtendedArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** Historical native armor constructor; material bonuses remain native-owned. */
public abstract class NativeImbuableArmorItem extends ImbuableChestplateArmorItem {
    protected NativeImbuableArmorItem(IronsExtendedArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
        super(material, type, properties);
    }
}
