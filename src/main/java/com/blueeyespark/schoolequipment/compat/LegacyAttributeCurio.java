package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/** Atlas's inspected single-attribute constructor on Iron's retained Curio API.
 * The registry-provided modifier (including UUID and operation) stays authoritative.
 * This class is ours; no missing Iron class is injected into Iron's namespace. */
public class LegacyAttributeCurio extends CurioBaseItem {
    private final Multimap<Attribute, AttributeModifier> modifiers;
    public LegacyAttributeCurio(Item.Properties properties, Attribute attribute, AttributeModifier modifier) {
        super(properties);
        modifiers = ImmutableMultimap.of(attribute, modifier);
    }
    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID id, ItemStack stack) {
        return modifiers;
    }
}
