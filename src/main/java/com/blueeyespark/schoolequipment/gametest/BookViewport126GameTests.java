package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BookViewport126GameTests {
   @GameTest(template="empty") public static void highGuiScaleShowsChapterCollectionAndMultipleNotebookRows(GameTestHelper h){
      var v=BookViewport.of(480,252);int height=Math.min(390,v.height()-16);
      h.assertTrue(ChapterDirectoryLayout.of(600,height).capacity()>=4&&NotebookCardLayout.of(650,height).rows()>=4&&v.scale()<1,"High GUI scale still exposes only one oversized card");h.succeed();
   }
   @GameTest(template="empty") public static void pointerMappingMatchesRenderedButtonsAndDragDistances(GameTestHelper h){
      for(int[] size:new int[][]{{480,252},{640,360},{960,540},{320,180}}){var v=BookViewport.of(size[0],size[1]);for(double point:new double[]{0,14,50.25,120,260,500})h.assertTrue(Math.abs(v.local(point*v.scale())-point)<0.00001,"Mouse, hover or drag coordinates diverge from the scaled page");}
      h.succeed();
   }
   @GameTest(template="empty") public static void pageScalingIsBoundedAndDoesNotUpscaleLargerWindows(GameTestHelper h){
      for(int[] size:new int[][]{{0,0},{1,1},{320,180},{480,252},{640,360},{700,390},{1920,1080}}){var v=BookViewport.of(size[0],size[1]);h.assertTrue(v.scale()>=0.65f&&v.scale()<=1&&v.width()>0&&v.height()>0&&v.width()*v.scale()<=Math.max(1,size[0])+0.01&&v.height()*v.scale()<=Math.max(1,size[1])+0.01,"Viewport escapes its physical bounds or makes text arbitrarily small");}
      h.assertTrue(BookViewport.of(960,540).scale()==1,"Large GUI viewport was needlessly rescaled");h.succeed();
   }
}
