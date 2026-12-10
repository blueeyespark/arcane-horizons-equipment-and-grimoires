package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.item.armor.ImbuableChestplateArmorItem;
import io.redspace.ironsspellbooks.item.armor.IronsExtendedArmorMaterial;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** Keeps native armor initialization and rendering contracts. */
public abstract class NativeImbuableArmorItem extends ImbuableChestplateArmorItem {
    protected NativeImbuableArmorItem(IronsExtendedArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
        super(material, type, properties, new AttributeContainer[0]);
    }
}
