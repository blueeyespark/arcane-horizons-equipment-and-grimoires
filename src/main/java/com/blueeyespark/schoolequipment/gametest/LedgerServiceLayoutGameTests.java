package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.LedgerServiceLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class LedgerServiceLayoutGameTests {
   @GameTest(template="empty") public static void ledgerServicesClearGlobalHeaderTabsAndSummaryCards(GameTestHelper h){
      for(int pageWidth:new int[]{240,320,359,360,538,650})for(int service=0;service<2;service++)if(LedgerServiceLayout.shown(pageWidth,service)){
         h.assertTrue(LedgerServiceLayout.Y>=78&&LedgerServiceLayout.Y+LedgerServiceLayout.HEIGHT<=98,"Service overlaps header, tabs or summary text");
         h.assertTrue(LedgerServiceLayout.x(pageWidth,service)>=14&&LedgerServiceLayout.x(pageWidth,service)+LedgerServiceLayout.width(service)<=pageWidth-14,"Service leaves content page");
         h.assertTrue(14+LedgerServiceLayout.headingWidth(pageWidth)+8<=LedgerServiceLayout.x(pageWidth,service),"Page heading overlaps a service");
      }h.succeed();
   }
   @GameTest(template="empty") public static void ledgerServicesUseContentCoordinatesForBothDrawingAndClicking(GameTestHelper h){
      int x=152,y=27,w=538;
      for(int service=0;service<2;service++){
         int bx=x+LedgerServiceLayout.x(w,service),by=y+LedgerServiceLayout.Y;
         h.assertTrue(LedgerServiceLayout.contains(bx,by,x,y,w,service)&&LedgerServiceLayout.contains(bx+LedgerServiceLayout.width(service)-1,by+19,x,y,w,service),"Visible service not clickable");
         h.assertTrue(!LedgerServiceLayout.contains(bx,by-1,x,y,w,service)&&!LedgerServiceLayout.contains(bx+LedgerServiceLayout.width(service),by,x,y,w,service)&&!LedgerServiceLayout.contains(bx,y+12,x,y,w,service),"Service accepts click outside drawn bounds");
      }h.succeed();
   }
   @GameTest(template="empty") public static void hiddenLedgerServiceCannotInterceptOtherControls(GameTestHelper h){
      int w=359;h.assertTrue(!LedgerServiceLayout.shown(w,1)&&!LedgerServiceLayout.contains(LedgerServiceLayout.x(w,1),LedgerServiceLayout.Y,0,0,w,1),"Hidden restore control consumed a click");
      h.assertTrue(LedgerServiceLayout.x(538,1)+LedgerServiceLayout.width(1)+6<=LedgerServiceLayout.x(538,0),"Service buttons overlap each other");h.succeed();
   }
}
