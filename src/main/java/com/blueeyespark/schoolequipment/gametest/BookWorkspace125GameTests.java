package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BookWorkspace125GameTests {
   @GameTest(template="empty") public static void directorySearchMatchesPurposeAcrossMultipleTerms(GameTestHelper h){
      h.assertTrue(ChapterDirectoryLayout.matches("Spell Notebook","Retain casting sequences and add your notes.","  NOTES spell  ")&&ChapterDirectoryLayout.matches("Practical Trials","Verified spell outcomes","")&&!ChapterDirectoryLayout.matches("Spell Notebook","Casting sequences","spell equipment"),"Directory search ignored terms, case or explanatory text");h.succeed();
   }
   @GameTest(template="empty") public static void directoryCardsClearSearchAndFooterAtAllSupportedSizes(GameTestHelper h){
      for(int width:new int[]{320,400,519,520,600})for(int height=220;height<=420;height++){
         var layout=ChapterDirectoryLayout.of(width,height);
         for(int i=0;i<layout.capacity();i++)h.assertTrue(layout.cardY(i)>=112&&layout.cardY(i)+42<layout.footerY()&&layout.cardX(i)+layout.cardWidth()<=width-14,"Directory card overlaps search, footer or page edge");
      }h.succeed();
   }
   @GameTest(template="empty") public static void readerLinesClearFooterAndNavigationClamps(GameTestHelper h){
      for(int height=80;height<=420;height++){
         var layout=BookReadingLayout.of(height);if(layout.usable(240))h.assertTrue(49+(layout.rows()-1)*11+9<=layout.bottom(),"Last readable line overlaps footer");
         h.assertTrue(layout.scroll(0,100,-100)==0&&layout.scroll(0,100,1000)==Math.max(0,100-layout.rows())&&layout.clamp(30,0)==0&&layout.clamp(30,1)==Math.max(0,1-layout.rows()),"Reader paging exceeded available text");
      }h.succeed();
   }
}
