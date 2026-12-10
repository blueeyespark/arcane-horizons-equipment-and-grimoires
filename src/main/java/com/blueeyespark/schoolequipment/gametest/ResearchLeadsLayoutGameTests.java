package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ResearchLeadsLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchLeadsLayoutGameTests {
   @GameTest(template="empty") public static void researchLeadTextClearsActionsAndFooter(GameTestHelper h){
      for(int[] size:new int[][]{{240,220},{320,240},{480,220},{650,390}}){var l=ResearchLeadsLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rows()>0&&ResearchLeadsLayout.BODY_Y>120&&ResearchLeadsLayout.BODY_Y+(l.rows()-1)*11+9<=l.bodyBottom()&&l.bodyBottom()<size[1]-42,"Lead text overlaps controls");}h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadCompactControlsRemainSeparate(GameTestHelper h){
      for(int width:new int[]{240,320,480,650}){var l=ResearchLeadsLayout.of(width,220);h.assertTrue(l.controlWidth()>=66&&l.controlX(0)==14&&l.controlX(1)>l.controlX(0)+l.controlWidth()&&l.controlX(2)>l.controlX(1)+l.controlWidth()&&l.controlX(2)+l.controlWidth()<=width-14,"Lead controls overlap");}h.succeed();
   }
   @GameTest(template="empty") public static void researchLeadSmallWindowsFallBack(GameTestHelper h){for(int[] size:new int[][]{{239,220},{240,219},{0,0},{Integer.MIN_VALUE,Integer.MIN_VALUE}}){var l=ResearchLeadsLayout.of(size[0],size[1]);h.assertTrue(!l.usable()&&l.rows()==0,"Unusable lead window exposed controls");}h.succeed();}
   @GameTest(template="empty") public static void researchLeadGeometryClampsBeforeArithmetic(GameTestHelper h){h.assertTrue(ResearchLeadsLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(ResearchLeadsLayout.of(10000,10000)),"Lead geometry overflow");h.succeed();}
   @GameTest(template="empty") public static void researchLeadControlIndexRejectsUnknownActions(GameTestHelper h){for(int index:new int[]{-1,3,Integer.MAX_VALUE}){boolean rejected=false;try{ResearchLeadsLayout.of(240,220).controlX(index);}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Unknown lead control index accepted");}h.succeed();}
}
