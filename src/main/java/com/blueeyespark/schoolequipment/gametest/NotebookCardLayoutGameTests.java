package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.NotebookCardLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookCardLayoutGameTests {
   @GameTest(template="empty") public static void compactNotebookUsesOneColumn(GameTestHelper h){
      var l=NotebookCardLayout.of(240,200);h.assertTrue(l.usable()&&l.rows()==1&&l.listWidth()==212&&l.detailWidth()==0,"Compact notebook lost list bounds");h.succeed();
   }
   @GameTest(template="empty") public static void normalNotebookSeparatesDetailPane(GameTestHelper h){
      var l=NotebookCardLayout.of(650,390);h.assertTrue(l.usable()&&l.rows()==5&&14+l.listWidth()+14==l.detailX()&&l.detailX()+l.detailWidth()==636,"Notebook pane gutter or edge wrong");h.succeed();
   }
   @GameTest(template="empty") public static void notebookRowsNeverReachFooter(GameTestHelper h){
      for(int height:new int[]{192,200,240,320,390,600}){var l=NotebookCardLayout.of(538,height);h.assertTrue(100+(l.rows()-1)*44+40<=height-52,"Cards overlap footer");}h.succeed();
   }
   @GameTest(template="empty") public static void insufficientNotebookViewportHasSafeFallback(GameTestHelper h){
      for(int[] size:new int[][]{{239,390},{650,191},{-1,-1},{Integer.MIN_VALUE,Integer.MIN_VALUE}})h.assertTrue(!NotebookCardLayout.of(size[0],size[1]).usable(),"Tiny notebook exposed overlapping controls");h.succeed();
   }
   @GameTest(template="empty") public static void notebookExtremeGeometryDoesNotOverflow(GameTestHelper h){
      var l=NotebookCardLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE);h.assertTrue(l.equals(NotebookCardLayout.of(10000,10000))&&l.listWidth()>0&&l.detailWidth()>0,"Unbounded geometry overflow");h.succeed();
   }
}
