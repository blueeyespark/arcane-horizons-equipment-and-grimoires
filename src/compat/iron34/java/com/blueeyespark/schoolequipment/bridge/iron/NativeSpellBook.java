package com.blueeyespark.schoolequipment.bridge.iron;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.item.SpellBook;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/** Iron 3.4 native inheritance and constructor; never substitutes native classes. */
public class NativeSpellBook extends SpellBook {
    private List<SpellbookBonus> bonuses = List.of();
    public NativeSpellBook(int slots, Item.Properties properties) { super(slots, SpellRarity.LEGENDARY, properties); }
    public NativeSpellBook withSpellbookBonuses(SpellbookBonus... bonuses) {
        this.bonuses = List.of(bonuses.clone());
        return this;
    }
    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
        var result = ImmutableMultimap.<Attribute, AttributeModifier>builder();
        result.putAll(super.getAttributeModifiers(context, uuid, stack));
        if (io.redspace.ironsspellbooks.compat.Curios.SPELLBOOK_SLOT.equals(context.identifier())) {
            for (int i = 0; i < bonuses.size(); i++) {
                var bonus = bonuses.get(i);
                UUID id = UUID.nameUUIDFromBytes((uuid + ":arcane_horizons:book:" + i).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                result.put(bonus.attribute().get(), new AttributeModifier(id, "Arcane Horizons spellbook bonus", bonus.value(), bonus.operation()));
            }
        }
        return result.build();
    }
    public java.util.Optional<net.minecraft.resources.ResourceLocation> simpleTextureOverride(ItemStack stack) {
        return java.util.Optional.empty();
    }
}
