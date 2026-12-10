package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class CompactLeaves183GameTests {
   @GameTest(template="empty") public static void reportTurnsReadEveryLineOnce(GameTestHelper h){
      for(int count:new int[]{0,1,18,35,36,37,71,72,73,2048}){
         var read=new java.util.HashSet<Integer>();
         for(int page=0;page<CompactLeafLayout.pages(count,36);page++)for(int line=CompactLeafLayout.start(page,count,36);line<CompactLeafLayout.end(page,count,36);line++)h.assertTrue(read.add(line),"A facing-page turn repeats report text");
         h.assertTrue(read.size()==count,"A report line is unreachable");
      }h.succeed();
   }
   @GameTest(template="empty") public static void shortFinalCatalogPageDoesNotRepeatEarlierEquipment(GameTestHelper h){
      h.assertTrue(CompactLeafLayout.start(2,9,4)==8&&CompactLeafLayout.end(2,9,4)==9,"Last gear page overlaps earlier equipment");h.succeed();
   }
   @GameTest(template="empty") public static void shrinkingCatalogClampsToValidPage(GameTestHelper h){
      h.assertTrue(CompactLeafLayout.page(9,1,4)==0&&CompactLeafLayout.page(9,0,4)==0&&CompactLeafLayout.end(9,0,4)==0&&CompactLeafLayout.page(-1,17,4)==0,"Search or refreshed catalog retains an invalid page");h.succeed();
   }
   @GameTest(template="empty") public static void facingReportStaysWithinBothLeaves(GameTestHelper h){
      for(int line=0;line<36;line++){
         int x=CompactLeafLayout.reportX(line),y=CompactLeafLayout.reportY(line);
         h.assertTrue((x>=17&&x+168<=185||x>=211&&x+168<=379)&&y>=45&&y+10<255,"Report text crosses binding or page controls");
      }h.succeed();
   }
   @GameTest(template="empty") public static void appraisalCardsHaveSeparateClickableRows(GameTestHelper h){
      for(int row=0;row<4;row++){
         var box=CompactLeafLayout.catalogRow(row);h.assertTrue(box.x()>=211&&box.x()+box.width()<=379&&box.y()+box.height()<255,"Appraisal hit area crosses book leaf or footer");
         if(row<3)h.assertTrue(box.y()+box.height()<CompactLeafLayout.catalogRow(row+1).y(),"Appraisal rows share a clickable edge");
      }h.succeed();
   }
   @GameTest(template="empty") public static void restorationInstructionsRemainReachableAcrossShortPages(GameTestHelper h){
      int count=89,last=-1;
      for(int page=0;page<CompactLeafLayout.pages(count,18);page++)for(int line=CompactLeafLayout.start(page,count,18);line<CompactLeafLayout.end(page,count,18);line++){h.assertTrue(line==last+1,"Restoration instructions repeat or omit text");last=line;}
      h.assertTrue(last==88,"Restoration final instructions cannot be read");h.succeed();
   }
   @GameTest(template="empty") public static void compactCatalogPointerMatchesArchiveViewport(GameTestHelper h){
      for(int[] size:new int[][]{{320,240},{420,300},{640,344},{960,540}}){
         var viewport=BookViewport.codex(size[0],size[1]);var row=CompactLeafLayout.catalogRow(3);
         int x=Math.round(viewport.width()/2f-196),y=Math.round(viewport.height()/2f-131);
         double mx=(x+row.x()+2)*viewport.scale(),my=(y+row.y()+2)*viewport.scale();
         h.assertTrue(row.contains(viewport.local(mx)-x,viewport.local(my)-y),"Scaled gear row and pointer disagree");
      }h.succeed();
   }
   @GameTest(template="empty") public static void longReportsKeepSafeLastPageArithmetic(GameTestHelper h){
      int count=Integer.MAX_VALUE,page=CompactLeafLayout.pages(count,36)-1;
      h.assertTrue(CompactLeafLayout.start(page,count,36)>0&&CompactLeafLayout.end(page,count,36)==count&&CompactLeafLayout.page(Integer.MAX_VALUE,count,36)==page,"Large report pagination overflows");h.succeed();
   }
}
