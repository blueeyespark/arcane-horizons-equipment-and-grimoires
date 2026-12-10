package com.blueeyespark.schoolequipment.item;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellBook;
import com.blueeyespark.schoolequipment.bridge.iron.SpellbookBonus;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.RegistryObject;

public class SchoolSpellBook extends NativeSpellBook {
   public SchoolSpellBook(RegistryObject<Attribute> schoolPower, int slots, double power, double mana) {
      super(slots, (new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC));
      this.withSpellbookBonuses(new SpellbookBonus[]{new SpellbookBonus(schoolPower, power, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.MAX_MANA, mana, Operation.ADDITION)});
   }
}
