package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ContractBoardLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractLayoutGameTests {
   @GameTest(template="empty") public static void contractWindowBoundsRejectOverlappingHeaderAndFilterControls(GameTestHelper h){
      h.assertTrue(ContractBoardLayout.usable(320,213)&&!ContractBoardLayout.usable(319,390)&&!ContractBoardLayout.usable(650,212),"Unsupported contract editor bounds accepted");
      h.assertTrue(ContractBoardLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).rows()==0&&ContractBoardLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(ContractBoardLayout.of(10000,10000)),"Extreme board dimensions overflow geometry");h.succeed();
   }
   @GameTest(template="empty") public static void contractCardsAlwaysClearFooterAcrossSupportedSizes(GameTestHelper h){
      for(int height=170;height<=390;height++){var layout=ContractBoardLayout.of(224,height);
         for(int row=0;row<layout.rows();row++)h.assertTrue(layout.rowBottom(row)<=layout.footerY()-6,"Contract card overlaps footer at height "+height);
      }h.succeed();
   }
   @GameTest(template="empty") public static void shortBoardsHideCardsInsteadOfDrawingOverFooter(GameTestHelper h){
      h.assertTrue(ContractBoardLayout.of(304,198).rows()==0 && ContractBoardLayout.of(304,213).rows()==1
         && ContractBoardLayout.of(650,390).rows()==3,"Compact row threshold incorrect");h.succeed();
   }
   @GameTest(template="empty") public static void compactFooterControlsStayInsideAndSeparate(GameTestHelper h){
      for(int width=224;width<=650;width++){var layout=ContractBoardLayout.of(width,242);
         h.assertTrue(layout.controlX(0)>=14 && layout.controlX(2)+layout.controlWidth()<=width-14,"Footer escaped panel");
         for(int i=0;i<2;i++)h.assertTrue(layout.controlX(i)+layout.controlWidth()<layout.controlX(i+1),"Footer controls overlap");
      }h.succeed();
   }
}
