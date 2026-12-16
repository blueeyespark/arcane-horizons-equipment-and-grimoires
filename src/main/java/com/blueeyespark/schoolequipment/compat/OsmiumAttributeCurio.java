package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/** Own adapter for Osmium's missing one-attribute curio constructor contract. */
public final class OsmiumAttributeCurio extends CurioBaseItem {
    private final Attribute attribute;
    private final AttributeModifier modifier;
    public OsmiumAttributeCurio(Item.Properties properties, Attribute attribute, AttributeModifier modifier) {
        super(properties);
        this.attribute = Objects.requireNonNull(attribute);
        this.modifier = Objects.requireNonNull(modifier);
    }
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID slotId, ItemStack stack) {
        return modifiersForSlot(attribute, modifier, slotId);
    }
    public static Multimap<Attribute, AttributeModifier> modifiersForSlot(Attribute attribute, AttributeModifier modifier, UUID slotId) {
        return ImmutableMultimap.of(attribute, new AttributeModifier(slotId, modifier.getName(), modifier.getAmount(), modifier.getOperation()));
    }
}
