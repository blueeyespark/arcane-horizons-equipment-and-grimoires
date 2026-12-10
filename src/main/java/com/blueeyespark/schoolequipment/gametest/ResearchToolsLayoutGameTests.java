package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ResearchToolsLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchToolsLayoutGameTests{
   @GameTest(template="empty") public static void researchNavigationRowsClearFooterAtEverySupportedHeight(GameTestHelper h){
      for(int height=220;height<=330;height++){var layout=ResearchToolsLayout.of(240,height);h.assertTrue(layout.usable()&&layout.rows()>=4&&layout.rows()<=7,"Navigation lost compact pages");
         for(int row=0;row<layout.rows();row++)h.assertTrue(layout.rowY(row)>=50&&layout.rowY(row)+20<=layout.pagerY()-8,"Research section overlaps pager");
      }h.succeed();
   }
   @GameTest(template="empty") public static void researchNavigationPagesReachEverySectionAtCompactSizes(GameTestHelper h){
      for(int height:new int[]{220,242,300,330}){var layout=ResearchToolsLayout.of(480,height);boolean[] visited=new boolean[7];int pages=(7+layout.rows()-1)/layout.rows();
         for(int page=0;page<pages;page++)for(int row=0;row<layout.rows();row++){int index=page*layout.rows()+row;if(index<7)visited[index]=true;}
         for(boolean reachable:visited)h.assertTrue(reachable,"Research section became inaccessible");
      }h.succeed();
   }
   @GameTest(template="empty") public static void researchNavigationClampsExtremeAndUnsupportedWindows(GameTestHelper h){
      h.assertTrue(!ResearchToolsLayout.of(239,330).usable()&&!ResearchToolsLayout.of(480,219).usable()&&ResearchToolsLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).rows()==0
         &&ResearchToolsLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(ResearchToolsLayout.of(10000,10000)),"Navigation dimensions overflowed or allowed overlapping controls");h.succeed();
   }
}
