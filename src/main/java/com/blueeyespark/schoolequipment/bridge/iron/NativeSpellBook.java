package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.world.item.Item;

/** Modern native implementation. Historical builds select the matching source bridge. */
public class NativeSpellBook extends SpellBook {
    public NativeSpellBook(int slots, Item.Properties properties) { super(slots, properties); }
    public NativeSpellBook withSpellbookBonuses(SpellbookBonus... bonuses) {
        AttributeContainer[] nativeBonuses = java.util.Arrays.stream(bonuses)
            .map(b -> new AttributeContainer(b.attribute(), b.value(), b.operation()))
            .toArray(AttributeContainer[]::new);
        super.withSpellbookAttributes(nativeBonuses);
        return this;
    }
    public java.util.Optional<net.minecraft.resources.ResourceLocation> simpleTextureOverride(net.minecraft.world.item.ItemStack stack) {
        return java.util.Optional.empty();
    }
}
