package com.blueeyespark.schoolequipment.bridge.iron;

import net.minecraft.resources.ResourceLocation;

public record IronSpellSnapshot(ResourceLocation spellId, ResourceLocation schoolId, int level, boolean locked) {
}
