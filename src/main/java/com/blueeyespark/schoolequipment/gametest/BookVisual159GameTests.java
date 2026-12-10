package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.storage.BookWorkshopLayout;
import com.blueeyespark.schoolequipment.research.BookVisualRules;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookVisual159GameTests {
   private record Rect(int x,int y,int w,int h){boolean overlaps(Rect other){return x<other.x+other.w&&other.x<x+w&&y<other.y+other.h&&other.y<y+h;}}
   @GameTest(template="empty") public static void workshopSelectorsDetailAndFooterNeverOverlap(GameTestHelper h){
      for(int width:new int[]{320,360,480,499,500,650})for(int height:new int[]{340,360,374,390,500}){
         var layout=new BookWorkshopLayout(width,height);var body=new Rect(layout.detailX(),layout.detailY(),layout.detailWidth(),layout.detailHeight());
         h.assertTrue(layout.usable()&&body.x>=14&&body.x+body.w<=width-14&&body.y+body.h<=layout.footerY()-12,"Workshop detail exceeds reading bounds");
         for(int a=0;a<4;a++){var selector=new Rect(layout.selectorX(a),layout.selectorY(a),layout.selectorWidth(),layout.selectorHeight());h.assertTrue(!selector.overlaps(body)&&selector.x>=14&&selector.x+selector.w<=width-14&&selector.y+selector.h<layout.footerY(),"Selector overlaps detail/footer");for(int b=a+1;b<4;b++)h.assertTrue(!selector.overlaps(new Rect(layout.selectorX(b),layout.selectorY(b),layout.selectorWidth(),layout.selectorHeight())),"Station selectors overlap");}
         h.assertTrue(layout.actionY()>=layout.detailY()+145&&layout.actionY()+20<=body.y+body.h-12&&layout.footerY()+20<height-13,"Action overlaps instruction/card/status bounds");
      }h.assertTrue(!new BookWorkshopLayout(319,390).usable()&&!new BookWorkshopLayout(650,339).usable(),"Undersized reading pane accepted");h.succeed();
   }
   @GameTest(template="empty") public static void longHeaderCopyCannotEnterHeaderControls(GameTestHelper h){
      for(int width:new int[]{80,320,480,650})for(int control:new int[]{32,70,120,200,300,550}){int available=BookVisualRules.headerWidth(width,control);h.assertTrue(available>=0&&(available==0||38+available<=Math.min(width-14,control-8)),"Header text can intersect a shortcut or right margin");}h.succeed();
   }
   @GameTest(template="empty") public static void wrappedLinesAndDossierFactsStayInsideHeightBudget(GameTestHelper h){
      for(int height=0;height<=300;height++){int lines=BookVisualRules.lines(height);h.assertTrue(lines==0||(lines-1)*11+9<=height,"Text baseline exceeds clipping budget");int facts=BookVisualRules.dossierFacts(height);h.assertTrue(facts>=0&&facts<=3&&(facts==0||43+(facts-1)*33+22<=height-12),"Summary facts overlap remaining space");}h.succeed();
   }
}
