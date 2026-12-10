package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.SharedLibraryReaderLayout;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SharedLibraryReaderGameTests {
   @GameTest(template="empty") public static void libraryReaderTextClearsEditorAndFooter(GameTestHelper h){
      for(int[] size:new int[][]{{240,220},{320,240},{480,220},{650,390}})for(boolean edit:new boolean[]{false,true}){
         var l=SharedLibraryReaderLayout.of(size[0],size[1],edit);
         h.assertTrue(l.usable()&&l.rows()>0&&48+(l.rows()-1)*11+9<=l.bodyBottom(),"Reader text overflows its body");
         h.assertTrue(l.bodyBottom()<size[1]-48&&(!edit||l.bodyBottom()<l.editorY()-13),"Reader overlaps editor/footer");
      }h.succeed();
   }
   @GameTest(template="empty") public static void libraryReaderCompactEditorClearsSaveButton(GameTestHelper h){
      for(int width:new int[]{240,320,480,650}){var l=SharedLibraryReaderLayout.of(width,220,true);
         h.assertTrue(l.editorWidth()-12>=96&&14+l.editorWidth()<width-106&&l.editorY()+20<220-48,"Editor or save control overlaps");
      }h.succeed();
   }
   @GameTest(template="empty") public static void libraryReaderReadonlyUsesAvailableReportSpace(GameTestHelper h){
      var edit=SharedLibraryReaderLayout.of(650,390,true);var read=SharedLibraryReaderLayout.of(650,390,false);
      h.assertTrue(read.rows()>edit.rows()&&read.bodyBottom()>edit.bodyBottom(),"Readonly reader reserves a hidden editor");h.succeed();
   }
   @GameTest(template="empty") public static void libraryReaderRejectsUnusableWindows(GameTestHelper h){
      for(int[] size:new int[][]{{239,220},{240,219},{0,0},{Integer.MIN_VALUE,Integer.MIN_VALUE}}){var l=SharedLibraryReaderLayout.of(size[0],size[1],true);h.assertTrue(!l.usable()&&l.rows()==0,"Unusable reader enabled controls");}h.succeed();
   }
   @GameTest(template="empty") public static void libraryReaderClampsGeometryBeforeArithmetic(GameTestHelper h){
      h.assertTrue(SharedLibraryReaderLayout.of(Integer.MAX_VALUE,Integer.MAX_VALUE,true).equals(SharedLibraryReaderLayout.of(10000,10000,true)),"Unbounded reader arithmetic");h.succeed();
   }
}
