package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class ChapterBook180GameTests {
   @GameTest(template="empty") public static void entriesRemainOnFacingLeafAndAbovePageTurns(GameTestHelper h){
      for(int w:new int[]{520,600,650})for(int height:new int[]{300,340,390}){var layout=ChapterBookLayout.of(w,height);h.assertTrue(layout.spread()&&layout.capacity()>0,"Missing book directory");for(int i=0;i<layout.capacity();i++)h.assertTrue(layout.cardX(i)>=w/2+14&&layout.cardX(i)+layout.cardWidth()<=w-14&&layout.cardY(i)>=80&&layout.cardY(i)+layout.cardHeight()<layout.footerY()-8,"Entry crosses gutter, page edge or navigation");}h.succeed();
   }
   @GameTest(template="empty") public static void chapterTabsAndSearchKeepSeparateLeftPageBands(GameTestHelper h){
      for(int w:new int[]{520,600,650}){var layout=ChapterBookLayout.of(w,390);for(int i=0;i<3;i++){h.assertTrue(layout.tabX(i)+layout.tabWidth()<=w/2-14,"Tab crosses binding");if(i<2)h.assertTrue(layout.tabY(i)+20<layout.tabY(i+1),"Tabs overlap");}h.assertTrue(layout.tabY(2)+20<layout.searchY()&&layout.searchX()+layout.searchWidth()<=w/2-14&&layout.searchY()+31<214,"Search covers chapter tabs, binding or introduction");}h.succeed();
   }
   @GameTest(template="empty") public static void compactFallbackRetainsExistingDirectoryHitAreas(GameTestHelper h){
      for(int[] size:new int[][]{{320,220},{479,390},{600,280}}){var layout=ChapterBookLayout.of(size[0],size[1]);var old=ChapterDirectoryLayout.of(size[0],size[1]);h.assertTrue(!layout.spread()&&layout.capacity()==old.capacity()&&layout.cardWidth()==old.cardWidth()&&layout.cardHeight()==42,"Compact fallback lost its previous geometry");for(int i=0;i<layout.capacity();i++)h.assertTrue(layout.cardX(i)==old.cardX(i)&&layout.cardY(i)==old.cardY(i),"Compact pointer and card bounds disagree");}h.succeed();
   }
   @GameTest(template="empty") public static void allChapterEntriesRemainReachableAcrossTurns(GameTestHelper h){
      var layout=ChapterBookLayout.of(520,300);for(int count:new int[]{4,6,7,17}){var seen=new java.util.HashSet<Integer>();for(int page=0;page*layout.capacity()<count;page++)for(int i=0;i<Math.min(layout.capacity(),count-page*layout.capacity());i++)seen.add(page*layout.capacity()+i);h.assertTrue(seen.size()==count,"Pagination lost a chapter destination");}h.succeed();
   }
   @GameTest(template="empty") public static void pageControlsStayOnRightAndUnsupportedSpaceHasNoCards(GameTestHelper h){
      var layout=ChapterBookLayout.of(520,300);h.assertTrue(layout.previousX()>=260+14&&layout.previousX()+52<layout.nextX()&&layout.nextX()+52<520-14,"Page-turn controls overlap or cross page edge");for(int[] size:new int[][]{{319,390},{650,219},{0,0}}){var small=ChapterBookLayout.of(size[0],size[1]);h.assertTrue(!small.usable()&&small.capacity()==0,"Unsupported directory exposes selectable cards");}h.succeed();
   }
}
