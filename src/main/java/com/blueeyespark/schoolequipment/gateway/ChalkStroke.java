package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.util.StringRepresentable;

/** Two first-class inscription shapes. Erasing is a tool action, not a block state. */
public enum ChalkStroke implements StringRepresentable {
    GLYPH("glyph"), LINE("line"), ARC("arc"), CIRCLE("circle");
    private final String name;
    ChalkStroke(String name) { this.name = name; }
    @Override public String getSerializedName() { return name; }
}
