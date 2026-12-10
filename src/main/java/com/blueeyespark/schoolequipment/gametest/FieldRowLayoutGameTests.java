package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.FieldRowLayout;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class FieldRowLayoutGameTests {
    @GameTest(template="empty") public static void currentAtlasColumnsNeverOverlap(GameTestHelper h) {
        var layout=FieldRowLayout.of(538);
        h.assertTrue(layout.leftX()+layout.leftWidth()+12==layout.rightX(), "Atlas columns lost their gutter");
        h.assertTrue(layout.rightX()+layout.rightWidth()==510, "Text crossed the row's right padding");
        h.succeed();
    }
    @GameTest(template="empty") public static void compactAndWideRowsKeepPositiveDisjointColumns(GameTestHelper h) {
        for(int width:new int[]{80,120,240,320,538,700,1200,10000}) {
            var layout=FieldRowLayout.of(width);
            h.assertTrue(layout.leftWidth()>0 && layout.rightWidth()>0 && layout.cardWidth()>0, "Nonpositive layout width");
            h.assertTrue(layout.leftX()+layout.leftWidth()+12<=layout.rightX(), "Columns overlap");
            h.assertTrue(layout.rightX()+layout.rightWidth()<=width-28, "Right column spills out");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void summaryCardsRemainInsideContent(GameTestHelper h) {
        for(int width:new int[]{80,240,538,700,1200}) {
            var layout=FieldRowLayout.of(width);
            h.assertTrue(38+3*layout.cardWidth()<=width-14, "Summary cards cross content edge");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void hostileWidthInputsAreBounded(GameTestHelper h) {
        h.assertTrue(FieldRowLayout.of(Integer.MIN_VALUE).equals(FieldRowLayout.of(80)), "Negative width not bounded");
        h.assertTrue(FieldRowLayout.of(Integer.MAX_VALUE).equals(FieldRowLayout.of(10000)), "Huge width overflowed");
        h.succeed();
    }
}
