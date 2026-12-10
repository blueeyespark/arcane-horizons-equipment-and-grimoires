package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.OwnedAppraisalLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class OwnedAppraisalLayoutGameTests {
   @GameTest(template="empty") public static void gearPickerCompactAndNormalRowsStayInsidePanel(GameTestHelper h){
      for(int[] size:new int[][]{{240,192},{320,240},{538,320},{650,390}}){var l=OwnedAppraisalLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rowWidth()==size[0]-28&&100+(l.rows()-1)*44+40<=size[1]-52,"Gear picker overlaps panel or footer");}h.succeed();
   }
   @GameTest(template="empty") public static void gearPickerTinyViewportUsesFallback(GameTestHelper h){
      h.assertTrue(!OwnedAppraisalLayout.of(239,390).usable()&&!OwnedAppraisalLayout.of(650,191).usable()&&!OwnedAppraisalLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).usable(),"Tiny gear picker exposed overlapping controls");h.succeed();
   }
   @GameTest(template="empty") public static void gearPickerExtremeGeometryIsBounded(GameTestHelper h){
      h.assertTrue(OwnedAppraisalLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(OwnedAppraisalLayout.of(10000,10000)),"Gear picker geometry overflow");h.succeed();
   }
}
