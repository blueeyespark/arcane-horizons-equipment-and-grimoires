package com.blueeyespark.schoolequipment.bridge;

import net.minecraft.resources.ResourceLocation;

public record SchoolDescriptor(ResourceLocation id, String sourceMod, boolean available) {
}
