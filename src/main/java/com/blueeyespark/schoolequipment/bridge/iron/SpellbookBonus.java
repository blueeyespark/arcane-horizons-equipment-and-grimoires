package com.blueeyespark.schoolequipment.bridge.iron;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** AH-owned declaration; the selected bridge applies it through the native item API. */
public record SpellbookBonus(Supplier<Attribute> attribute, double value, AttributeModifier.Operation operation) {
    public SpellbookBonus {
        Objects.requireNonNull(attribute); Objects.requireNonNull(operation);
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Non-finite spellbook bonus");
    }
}
