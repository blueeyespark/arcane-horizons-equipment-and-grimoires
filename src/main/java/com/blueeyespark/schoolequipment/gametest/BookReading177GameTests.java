package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.storage.ArchiveGrid;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookReading177GameTests {
   @GameTest(template="empty") public static void draggedReadingReachesBothEndsWithoutLosingGrab(GameTestHelper h){
      var bar=new BookReadingScroll(420,78,200,500,18,137);double grab=4;
      h.assertTrue(Math.abs(bar.dragged(bar.top()+grab,grab)-bar.offset())<=3,"Beginning a drag jumped away from the painted thumb");
      h.assertTrue(bar.dragged(-100,grab)==0&&bar.dragged(9999,grab)==482,"Dragging beyond the track failed to clamp");h.succeed();
   }
   @GameTest(template="empty") public static void trackClicksCenterThumbAndExcludeAdjacentControls(GameTestHelper h){
      var bar=new BookReadingScroll(420,78,200,500,18,0);
      h.assertTrue(bar.grab(170)==bar.thumb()/2d&&bar.dragged(170,bar.grab(170))>0,"Track click did not move toward its position");
      h.assertTrue(bar.contains(420,78)&&!bar.contains(419,78)&&!bar.contains(426,78)&&!bar.contains(420,278),"Track captured report text, adjacent controls or footer");h.succeed();
   }
   @GameTest(template="empty") public static void shortAndEmptyReportsHaveNoTravel(GameTestHelper h){
      for(int count:new int[]{0,5,18}){var bar=new BookReadingScroll(10,20,180,count,18,999);h.assertTrue(bar.offset()==0&&bar.maximum()==0&&bar.thumb()==180&&bar.dragged(999,5)==0&&bar.key(269)==0,"Short report invented offscreen lines");}h.succeed();
   }
   @GameTest(template="empty") public static void reportKeysClampAndKeepOnePageOfContext(GameTestHelper h){
      var bar=new BookReadingScroll(10,20,180,200,18,50);
      h.assertTrue(bar.key(266)==32&&bar.key(267)==68&&bar.key(268)==0&&bar.key(269)==182&&bar.key(65)==50,"Reading keys used wrong boundaries or changed an unrelated key");h.succeed();
   }
   @GameTest(template="empty") public static void nonFiniteDragCannotCorruptReadingState(GameTestHelper h){
      var bar=new BookReadingScroll(10,20,180,200,18,50);
      h.assertTrue(bar.dragged(Double.NaN,0)==50&&bar.dragged(50,Double.POSITIVE_INFINITY)==50,"Invalid pointer changed reading state");
      var tiny=new BookReadingScroll(10,20,3,200,18,50);h.assertTrue(tiny.thumb()==3&&tiny.dragged(999,0)==50,"Tiny viewport created negative thumb travel");h.succeed();
   }
   @GameTest(template="empty") public static void resizedReportClampsStalePosition(GameTestHelper h){
      var bar=new BookReadingScroll(10,20,180,24,18,400);
      h.assertTrue(bar.offset()==6&&bar.top()+bar.thumb()==200,"Changed filter or viewport retained an unreachable offset");h.succeed();
   }
   @GameTest(template="empty") public static void scaledPointerHitsPaintedReadingRail(GameTestHelper h){
      for(int width:new int[]{420,700,1280}){var viewport=BookViewport.of(width,390);var bar=new BookReadingScroll(380,80,180,200,18,50);double px=382*viewport.scale(),py=100*viewport.scale();h.assertTrue(bar.contains(viewport.local(px),viewport.local(py)),"Scaled mouse and reading rail disagreed");}h.succeed();
   }
   @GameTest(template="empty") public static void archiveKeysBrowseRowsRatherThanItemQuantities(GameTestHelper h){
      h.assertTrue(ArchiveGrid.readingKey(267,0,128)==6&&ArchiveGrid.readingKey(269,0,128)==9&&ArchiveGrid.readingKey(266,9,128)==3&&ArchiveGrid.readingKey(268,9,128)==0,"Archive page navigation did not respect 9 columns and 6 visible rows");h.succeed();
   }
   @GameTest(template="empty") public static void archiveKeysClampAfterFiltering(GameTestHelper h){
      h.assertTrue(ArchiveGrid.readingKey(267,99,4)==0&&ArchiveGrid.readingKey(269,99,0)==0&&ArchiveGrid.readingKey(267,8,128)==9,"Filtered archive retained a stale page or crossed its last row");h.succeed();
   }
}
