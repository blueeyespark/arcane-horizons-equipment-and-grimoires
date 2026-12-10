package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.BestiaryLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BestiaryLayoutGameTests {
   @GameTest(template="empty") public static void bestiaryBodyClearsStudyAndNavigation(GameTestHelper h){for(int[] size:new int[][]{{240,220},{320,240},{480,220},{650,390}}){var l=BestiaryLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rows()>0&&BestiaryLayout.BODY_Y>120&&BestiaryLayout.BODY_Y+(l.rows()-1)*11+9<=l.bodyBottom()&&l.bodyBottom()<size[1]-42,"Bestiary text overlaps controls");}h.succeed();}
   @GameTest(template="empty") public static void bestiaryCompactFiltersAndStudyRemainSeparate(GameTestHelper h){for(int width:new int[]{240,320,480,650}){var l=BestiaryLayout.of(width,220);h.assertTrue(l.filterWidth()>=66&&l.filterX(1)>l.filterX(0)+l.filterWidth()&&l.filterX(2)>l.filterX(1)+l.filterWidth()&&l.filterX(2)+l.filterWidth()<=width-14&&20+l.actionWidth()>14+l.actionWidth()&&20+l.actionWidth()*2<=width-14,"Bestiary controls overlap");}h.succeed();}
   @GameTest(template="empty") public static void bestiarySmallWindowsFallBack(GameTestHelper h){for(int[] size:new int[][]{{239,220},{240,219},{0,0},{Integer.MIN_VALUE,Integer.MIN_VALUE}}){var l=BestiaryLayout.of(size[0],size[1]);h.assertTrue(!l.usable()&&l.rows()==0,"Unusable bestiary exposes controls");}h.succeed();}
   @GameTest(template="empty") public static void bestiaryGeometryClampsBeforeArithmetic(GameTestHelper h){h.assertTrue(BestiaryLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(BestiaryLayout.of(10000,10000)),"Bestiary geometry overflow");h.succeed();}
   @GameTest(template="empty") public static void bestiaryFilterIndexRejectsUnknownControls(GameTestHelper h){for(int index:new int[]{-1,3,Integer.MAX_VALUE}){boolean rejected=false;try{BestiaryLayout.of(240,220).filterX(index);}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Unknown bestiary filter index accepted");}h.succeed();}
}
