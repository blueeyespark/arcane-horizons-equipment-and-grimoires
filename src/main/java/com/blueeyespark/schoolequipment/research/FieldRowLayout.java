package com.blueeyespark.schoolequipment.research;

/** Font-independent bounds for the Field Notes' two text columns. All offsets are row-local. */
public record FieldRowLayout(int leftX, int leftWidth, int rightX, int rightWidth, int cardWidth) {
    public static FieldRowLayout of(int contentWidth) {
        int width = Math.max(80, Math.min(10000, contentWidth));
        int usable = width - 52;
        int rightWidth = Math.max(1, usable * 42 / 100);
        int leftWidth = Math.max(1, usable - rightWidth - 12);
        return new FieldRowLayout(24, leftWidth, width - 28 - rightWidth, rightWidth,
                Math.max(1, (width - 52) / 3));
    }
}
