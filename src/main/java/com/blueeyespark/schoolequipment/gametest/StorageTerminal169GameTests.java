package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class StorageTerminal169GameTests {
   @GameTest(template="empty") public static void expandedCardsUseBothSidesAndKeepNativeInventoryClear(GameTestHelper h){
      var terminal=new WorkshopDockLayout.Box(145,6,190,246);var anchor=new WorkshopDockLayout.Box(117,9,26,26);
      var left=TerminalPanelLayout.expand(anchor,terminal,List.of(),480,258);var right=TerminalPanelLayout.expand(anchor,terminal,List.of(left.box()),480,258);
      h.assertTrue(!left.modal()&&!right.modal()&&TerminalPanelLayout.clear(left.box(),terminal,List.of(right.box()),480,258),"Cards covered each other or the live inventory");h.succeed();
   }
   @GameTest(template="empty") public static void narrowWindowUsesAnExplicitBoundedModalInsteadOfHiddenInventoryOverlap(GameTestHelper h){
      var terminal=new WorkshopDockLayout.Box(65,6,190,246);var p=TerminalPanelLayout.expand(new WorkshopDockLayout.Box(37,8,26,26),terminal,List.of(),320,258);
      h.assertTrue(p.modal()&&p.box().fits(320,258),"Narrow layout silently hid a card or used an unmarked slot overlay");h.succeed();
   }
   @GameTest(template="empty") public static void draggedCardsCannotCoverInventoryOrOtherOpenCards(GameTestHelper h){
      var terminal=new WorkshopDockLayout.Box(145,6,190,246);var left=new WorkshopDockLayout.Box(3,6,140,116);var right=new WorkshopDockLayout.Box(337,6,140,116);
      h.assertTrue(TerminalPanelLayout.move(left,terminal,List.of(right),480,258,160,80).equals(left),"Drag covered native inventory");
      h.assertTrue(TerminalPanelLayout.move(left,terminal,List.of(right),480,258,337,6).equals(left),"Drag covered another card");
      h.assertTrue(TerminalPanelLayout.move(left,terminal,List.of(right),480,258,-999,-999).fits(480,258),"Card escaped the viewport");h.succeed();
   }
   @GameTest(template="empty") public static void scrollbarGrabKeepsPositionAndCanReachBothEnds(GameTestHelper h){
      int top=36,track=108,thumb=36,max=9;double grab=12;
      h.assertTrue(TerminalPanelLayout.row(top+24+grab,grab,top,track,thumb,max)==3,"Thumb jumped on initial grab");
      h.assertTrue(TerminalPanelLayout.row(top+grab,grab,top,track,thumb,max)==0&&TerminalPanelLayout.row(top+track-thumb+grab,grab,top,track,thumb,max)==max,"Scrollbar cannot reach an end");
      h.assertTrue(TerminalPanelLayout.row(-10000,grab,top,track,thumb,max)==0&&TerminalPanelLayout.row(10000,grab,top,track,thumb,max)==max&&TerminalPanelLayout.row(20,0,top,track,track,0)==0,"Scrollbar clamping or empty state failed");h.succeed();
   }
}
