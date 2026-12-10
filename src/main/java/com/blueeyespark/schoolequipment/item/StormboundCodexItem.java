package com.blueeyespark.schoolequipment.item;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellBook;
import com.blueeyespark.schoolequipment.bridge.iron.SpellbookBonus;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class StormboundCodexItem extends NativeSpellBook {
   public StormboundCodexItem() {
      super(12, (new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC));
      this.withSpellbookBonuses(new SpellbookBonus[]{new SpellbookBonus(AttributeRegistry.LIGHTNING_SPELL_POWER, 0.1D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.SPELL_RESIST, 0.1D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.MAX_MANA, 200.0D, Operation.ADDITION)});
   }
}
