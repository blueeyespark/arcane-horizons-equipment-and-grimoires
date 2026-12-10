package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.DossierWorkspace;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class DossierWorkspace130GameTests {
   @GameTest(template="empty") public static void deepSummaryAndReaderNeverOverlap(GameTestHelper h){
      for(int width:new int[]{320,538,560,600,650})for(int height=220;height<=410;height++)for(int top:new int[]{76,82,108,112,124}){
         var layout=DossierWorkspace.of(width,height,top);
         h.assertTrue(layout.textX()+layout.textWidth()==width-14&&layout.textWidth()>=width-216,"Reader leaves page bounds");
         if(layout.summaryWidth()>0)h.assertTrue(14+layout.summaryWidth()+14==layout.textX()&&height-top-48>=190&&top-4+158+11+9<=height-59,"Summary facts/instructions overlap reader or footer");
      }h.succeed();
   }
   @GameTest(template="empty") public static void compactPagesKeepFullReportAndNoSummaryColumn(GameTestHelper h){
      for(int[] size:new int[][]{{320,224,76},{538,390,82},{650,300,124},{560,300,108}}){var layout=DossierWorkspace.of(size[0],size[1],size[2]);h.assertTrue(layout.summaryWidth()==0&&layout.textX()==14&&layout.textWidth()==size[0]-28,"Compact evidence report was squeezed into a narrow column");}h.succeed();
   }
}
