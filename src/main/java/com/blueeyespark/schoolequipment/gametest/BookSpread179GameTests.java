package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.BookReadingSpread;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookSpread179GameTests {
   @GameTest(template="empty") public static void facingTextStaysInsideEachLeafAndAboveControls(GameTestHelper h){
      for(int w:new int[]{480,540,650})for(int height:new int[]{220,320,390}){
         var spread=BookReadingSpread.of(w,height);h.assertTrue(spread.columns()==2&&spread.usable(w),"Supported spread missing");
         for(int i=0;i<spread.visibleRows();i++){int x=spread.columnX(i),y=spread.lineY(i);h.assertTrue(x>=24&&x+spread.textWidth()<=w-20&&y>=49&&y+9<height-52,"Reader text leaves paper or covers footer");if(i<spread.rowsPerPage())h.assertTrue(x+spread.textWidth()<=w/2-4,"Left text crosses binding");else h.assertTrue(x>=w/2+4,"Right text crosses binding");}
      }h.succeed();
   }
   @GameTest(template="empty") public static void readingFlowsDownLeftThenRightWithoutMissingLines(GameTestHelper h){
      var spread=BookReadingSpread.of(650,390);int rows=spread.rowsPerPage();
      h.assertTrue(spread.columnX(0)==spread.columnX(rows-1)&&spread.columnX(rows)>spread.columnX(rows-1)&&spread.lineY(0)==spread.lineY(rows)&&spread.lineY(rows-1)==spread.lineY(spread.visibleRows()-1),"Spread order repeats or skips a column");h.succeed();
   }
   @GameTest(template="empty") public static void narrowReaderUsesOneReadablePage(GameTestHelper h){
      for(int w:new int[]{240,320,479}){var spread=BookReadingSpread.of(w,320);h.assertTrue(spread.columns()==1&&spread.textWidth()==w-56&&spread.visibleRows()==spread.rowsPerPage()&&spread.columnX(spread.visibleRows()-1)==24,"Narrow reader exposed cramped facing columns");}h.assertTrue(!BookReadingSpread.of(239,320).usable(239)&&!BookReadingSpread.of(650,110).usable(650),"Unsupported reader exposed lines");h.succeed();
   }
   @GameTest(template="empty") public static void pageTurnAdvancesWholeSpreadAndClampsFinalSpread(GameTestHelper h){
      var spread=BookReadingSpread.of(650,390);int visible=spread.visibleRows();
      h.assertTrue(spread.scroll(0,200,visible)==visible&&spread.scroll(visible,200,-visible)==0&&spread.scroll(180,200,visible)==200-visible&&spread.clamp(999,4)==0,"Spread turn lost its boundary or exposed empty pages");h.succeed();
   }
   @GameTest(template="empty") public static void resizeAndLargeNavigationCannotOverflowReader(GameTestHelper h){
      var spread=BookReadingSpread.of(480,220);
      h.assertTrue(spread.clamp(1000,20)==0&&spread.scroll(Integer.MAX_VALUE,80,Integer.MAX_VALUE)==80-spread.visibleRows()&&spread.scroll(5,80,Integer.MIN_VALUE)==0,"Resize or large navigation retained an invalid reading offset");h.succeed();
   }
}
