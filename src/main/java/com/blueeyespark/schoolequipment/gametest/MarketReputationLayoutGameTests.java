package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.MarketReputationLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MarketReputationLayoutGameTests {
   @GameTest(template="empty") public static void reputationExplanationClearsFooter(GameTestHelper h){
      for(int[] size:new int[][]{{240,220},{320,240},{480,220},{650,390}}){var l=MarketReputationLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rows()>0&&MarketReputationLayout.BODY_Y+(l.rows()-1)*11+9<=l.bodyBottom()&&l.bodyBottom()<size[1]-42,"Reputation report overlaps footer");}h.succeed();
   }
   @GameTest(template="empty") public static void reputationSmallWindowsFallBack(GameTestHelper h){
      for(int[] size:new int[][]{{239,220},{240,219},{0,0},{Integer.MIN_VALUE,Integer.MIN_VALUE}})h.assertTrue(!MarketReputationLayout.of(size[0],size[1]).usable(),"Unusable market viewport exposed controls");h.succeed();
   }
   @GameTest(template="empty") public static void reputationGeometryClampsBeforeArithmetic(GameTestHelper h){h.assertTrue(MarketReputationLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(MarketReputationLayout.of(10000,10000)),"Reputation geometry overflow");h.succeed();}
   @GameTest(template="empty") public static void reputationMilestonesAdvanceAtTheirExactThresholds(GameTestHelper h){
      for(int[] pair:new int[][]{{0,10},{9,10},{10,30},{29,30},{30,60},{59,60},{60,100},{99,100},{100,100}})h.assertTrue(MarketReputationLayout.nextMilestone(pair[0])==pair[1],"Wrong next reputation milestone");h.succeed();
   }
   @GameTest(template="empty") public static void reputationMilestonesRejectInvalidPoints(GameTestHelper h){
      for(int points:new int[]{-1,101,Integer.MIN_VALUE,Integer.MAX_VALUE}){boolean rejected=false;try{MarketReputationLayout.nextMilestone(points);}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid reputation milestone input accepted");}h.succeed();
   }
}
