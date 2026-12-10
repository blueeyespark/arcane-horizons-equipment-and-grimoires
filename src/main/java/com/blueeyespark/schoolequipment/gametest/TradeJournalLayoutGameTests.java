package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.TradeJournalLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TradeJournalLayoutGameTests {
   @GameTest(template="empty") public static void journalCompactRowsStayAboveFooter(GameTestHelper h){
      for(int height:new int[]{192,200,240,320,390}){var l=TradeJournalLayout.of(240,height);h.assertTrue(l.usable()&&l.rows()>0&&108+(l.rows()-1)*12+9<height-42,"Journal text touches footer");}h.succeed();
   }
   @GameTest(template="empty") public static void journalTabsAndRangeDoNotTouchControls(GameTestHelper h){
      for(int width:new int[]{240,320,538,650}){var l=TradeJournalLayout.of(width,390);h.assertTrue(14+2*(l.tabWidth()+6)+l.tabWidth()<=width-14&&116+l.rangeWidth()<=width-102,"Journal controls overlap");}h.succeed();
   }
   @GameTest(template="empty") public static void journalTinyAndExtremeGeometryFailSafely(GameTestHelper h){
      h.assertTrue(!TradeJournalLayout.of(239,390).usable()&&!TradeJournalLayout.of(650,191).usable()&&!TradeJournalLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).usable(),"Tiny journal lacks fallback");
      h.assertTrue(TradeJournalLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(TradeJournalLayout.of(10000,10000)),"Journal geometry overflow");h.succeed();
   }
}
