package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.NotebookAnnotationLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookAnnotationLayoutGameTests {
   @GameTest(template="empty") public static void compactNotesKeepSelectableCardsAndSeparateEditor(GameTestHelper h){
      for(int height:new int[]{192,200,208,220,240,320,390}){
         var l=NotebookAnnotationLayout.of(240,height);
         h.assertTrue(l.rows()>=1&&l.rowHeight()>=14&&100+(l.rows()-1)*l.stride()+l.rowHeight()<=l.listBottom(),"Saved cards overflow list");
         h.assertTrue(l.listBottom()+6==l.noteY()&&l.noteY()+20<=height-52,"Saved editor overlaps list or footer");
      }h.succeed();
   }
   @GameTest(template="empty") public static void noteFieldNeverTouchesSaveButton(GameTestHelper h){
      for(int width:new int[]{240,320,480,650}){var l=NotebookAnnotationLayout.of(width,390);
         h.assertTrue(l.fieldWidth()>12&&14+l.fieldWidth()+6==l.buttonX()&&l.buttonX()+92==width-14,"Note editor controls overlap");
      }h.succeed();
   }
   @GameTest(template="empty") public static void normalNotesRetainFullHeightSequenceCards(GameTestHelper h){
      var l=NotebookAnnotationLayout.of(650,390);h.assertTrue(l.rows()==4&&l.stride()==44&&l.rowHeight()==40,"Normal saved notebook lost cards");h.succeed();
   }
   @GameTest(template="empty") public static void annotationGeometryIsBounded(GameTestHelper h){
      h.assertTrue(NotebookAnnotationLayout.of(Integer.MIN_VALUE,Integer.MIN_VALUE).equals(NotebookAnnotationLayout.of(240,192))
         &&NotebookAnnotationLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE).equals(NotebookAnnotationLayout.of(10000,10000)),"Note geometry overflow");h.succeed();
   }
}
