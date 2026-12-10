package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.RestorationReadingLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class RestorationWorkspace129GameTests {
   @GameTest(template="empty") public static void summaryAndReaderClearEachOtherAndFooter(GameTestHelper h){
      for(int width:new int[]{500,538,600,650})for(int height=330;height<=390;height++){
         var layout=RestorationReadingLayout.of(width,height);
         h.assertTrue(14+layout.summaryWidth()+14==layout.textX()&&layout.textX()+layout.textWidth()==width-14&&layout.textWidth()-16>=244,"Artifact summary overlaps or crowds the reader");
         h.assertTrue(72+177+9<=height-52&&76+(layout.rows()-1)*11+9<=height-52,"Quote summary or report text overlaps footer");
      }h.succeed();
   }
   @GameTest(template="empty") public static void compactRestorationKeepsFullWidthReport(GameTestHelper h){
      for(int[] size:new int[][]{{240,220},{320,236},{499,390},{650,329}}){var layout=RestorationReadingLayout.of(size[0],size[1]);h.assertTrue(layout.summaryWidth()==0&&layout.textX()==14&&layout.textWidth()==size[0]-28&&layout.rows()>0,"Compact restoration loses full-width costs and instructions");}h.succeed();
   }
}
