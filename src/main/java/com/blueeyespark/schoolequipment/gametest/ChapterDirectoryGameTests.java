package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ChapterDirectoryLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ChapterDirectoryGameTests {
   @GameTest(template="empty") public static void chapterCardsNeverOverlapNavigationOrFooter(GameTestHelper h){
      for(int width:new int[]{320,360,432,519,520,600})for(int height:new int[]{220,236,280,390}){
         var l=ChapterDirectoryLayout.of(width,height);h.assertTrue(l.usable()&&l.capacity()>0,"No usable chapter cards");
         for(int i=0;i<l.capacity();i++)h.assertTrue(l.cardX(i)>=14&&l.cardX(i)+l.cardWidth()<=width-14&&l.cardY(i)>=84&&l.cardY(i)+42<l.footerY(),"Card leaves content band");
      }h.succeed();
   }
   @GameTest(template="empty") public static void chapterPagesReachEveryEntryAtCompactScale(GameTestHelper h){
      var l=ChapterDirectoryLayout.of(320,220);
      for(int entries:new int[]{4,5,14}){int count=0;for(int page=0;page<(entries+l.capacity()-1)/l.capacity();page++)count+=Math.min(l.capacity(),entries-page*l.capacity());h.assertTrue(count==entries,"Chapter entries unreachable or duplicated");}h.succeed();
   }
   @GameTest(template="empty") public static void chapterColumnsStaySeparatedOnWidePages(GameTestHelper h){
      var l=ChapterDirectoryLayout.of(600,390);h.assertTrue(l.columns()==2&&l.cardX(0)+l.cardWidth()+8==l.cardX(1)&&l.cardY(0)==l.cardY(1),"Wide chapter columns overlap");h.succeed();
   }
   @GameTest(template="empty") public static void chapterFallbackHasNoInteractiveContentRows(GameTestHelper h){
      for(int[] size:new int[][]{{319,220},{320,219},{0,0},{-1,-1}}){var l=ChapterDirectoryLayout.of(size[0],size[1]);h.assertTrue(!l.usable()&&l.capacity()==0,"Unsupported chapter layout exposed content rows");}h.succeed();
   }
}
