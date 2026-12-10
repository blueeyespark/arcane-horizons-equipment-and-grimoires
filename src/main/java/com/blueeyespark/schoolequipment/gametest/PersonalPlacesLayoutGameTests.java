package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.PersonalPlacesLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PersonalPlacesLayoutGameTests {
   @GameTest(template="empty") public static void personalPlacesCompactRowsStayAboveFooter(GameTestHelper h){
      for(int[] size:new int[][]{{240,220},{320,240},{480,220},{538,320},{650,390}}){var l=PersonalPlacesLayout.of(size[0],size[1]);h.assertTrue(l.usable()&&l.rows()>0&&PersonalPlacesLayout.BODY_Y+(l.rows()-1)*l.stride()+l.rowHeight()<=size[1]-52,"Personal rows overlap footer");}h.succeed();
   }
   @GameTest(template="empty") public static void personalPlacesNarrowPanelsUseListOnly(GameTestHelper h){var l=PersonalPlacesLayout.of(240,220);h.assertTrue(l.mapWidth()==0&&l.listX()==14&&l.listWidth()==212&&l.rowHeight()==30,"Narrow personal map is not compact");h.succeed();}
   @GameTest(template="empty") public static void personalPlacesWideMapAndListRemainSeparate(GameTestHelper h){var l=PersonalPlacesLayout.of(650,390);h.assertTrue(l.mapWidth()>0&&14+l.mapWidth()+12==l.listX()&&l.listX()+l.listWidth()==636&&l.mapHeight()>=10,"Map and marker list overlap");h.succeed();}
   @GameTest(template="empty") public static void personalPlacesCaptureAndToolbarControlsFit(GameTestHelper h){for(int w:new int[]{240,320,480,650}){var l=PersonalPlacesLayout.of(w,240);h.assertTrue(26+3*l.controlWidth()<=w-14&&20+l.labelWidth()+6<=w-124&&w-124+110<=w-14,"Personal place controls overlap");}h.succeed();}
   @GameTest(template="empty") public static void personalPlacesInsufficientViewportHasFallback(GameTestHelper h){h.assertTrue(!PersonalPlacesLayout.of(239,390).usable()&&!PersonalPlacesLayout.of(650,219).usable()&&!PersonalPlacesLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).usable(),"Unsupported viewport exposes controls");h.succeed();}
   @GameTest(template="empty") public static void personalPlacesExtremeGeometryIsBounded(GameTestHelper h){h.assertTrue(PersonalPlacesLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(PersonalPlacesLayout.of(10000,10000)),"Personal place geometry overflowed");h.succeed();}
}
