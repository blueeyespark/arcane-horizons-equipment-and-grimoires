package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout;
import com.blueeyespark.schoolequipment.client.GrimoireIndexNavigation;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class IndexWorkspace181GameTests {
   @GameTest(template="empty") public static void overviewHasEqualFacingLeavesAndClearBinding(GameTestHelper h){
      var layout=IndexWorkspaceLayout.of(0);h.assertTrue(layout.overview()&&layout.sidebarWidth()==layout.contentWidth()&&10+layout.sidebarWidth()+12==layout.contentX()&&layout.contentX()+layout.contentWidth()==690,"Overview leaves are unbalanced or cross the binding");h.succeed();
   }
   @GameTest(template="empty") public static void denseWorkspacesRetainRequiredWidth(GameTestHelper h){
      for(int section=1;section<9;section++){var layout=IndexWorkspaceLayout.of(section);h.assertTrue(!layout.overview()&&layout.sidebarWidth()==132&&layout.contentX()==152&&layout.contentWidth()==538,"Dense shop or ledger controls lost their established width");}h.succeed();
   }
   @GameTest(template="empty") public static void everyContentsDestinationIsReachableInBothWidths(GameTestHelper h){
      for(int section:new int[]{0,4}){var layout=IndexWorkspaceLayout.of(section);var reached=new java.util.HashSet<Integer>();for(int offset=0;offset<=GrimoireIndexNavigation.maxOffset();offset++)for(int row=0;row<GrimoireIndexNavigation.VISIBLE;row++){double px=layout.navigation().x()+layout.navigation().width()-1,py=70+row*27+10;h.assertTrue(layout.navigation().contains(px,py)&&!layout.content().contains(px,py),"Contents pointer reaches the facing page");reached.add(GrimoireIndexNavigation.entryAt(offset,py-70));}h.assertTrue(reached.size()==27&&!reached.contains(-1),"A section became unreachable");}h.succeed();
   }
   @GameTest(template="empty") public static void contentsTrackAndRowsHaveSeparatePointerBands(GameTestHelper h){
      for(int section:new int[]{0,4}){var layout=IndexWorkspaceLayout.of(section);var rows=layout.navigation();var track=layout.navigationTrack();h.assertTrue(rows.x()+rows.width()<track.x()&&track.x()+track.width()<=10+layout.sidebarWidth()&&track.contains(track.x()+4,100)&&!rows.contains(track.x()+4,100)&&!track.contains(track.x()+4,309),"Contents thumb covers a link, binding or footer");}h.succeed();
   }
   @GameTest(template="empty") public static void overviewSchoolSelectionMatchesVisibleCards(GameTestHelper h){
      var layout=IndexWorkspaceLayout.of(0);for(int i=0;i<5;i++){var row=layout.schoolRow(i);h.assertTrue(row.contains(row.x()+4,row.y()+4)&&row.y()>=176&&row.y()+row.height()<=336&&row.x()>=layout.contentX()+14&&row.x()+row.width()<layout.rightRailX(),"School click bounds cross another region");if(i<4)h.assertTrue(!row.contains(row.x()+4,layout.schoolRow(i+1).y()),"School click selects an adjacent row");}h.succeed();
   }
   @GameTest(template="empty") public static void summariesFeedbackAndPlanningDoNotCoverSchools(GameTestHelper h){
      var layout=IndexWorkspaceLayout.of(0);var first=layout.summaryCard(0);var second=layout.summaryCard(1);var planning=layout.planningButton();h.assertTrue(first.x()+first.width()<second.x()&&first.y()+first.height()==144&&second.y()+second.height()==144&&156<layout.schoolRow(0).y()&&layout.schoolRow(4).y()+layout.schoolRow(4).height()<346&&planning.y()>355&&planning.y()+planning.height()<390,"Summary, feedback, school or planning bands overlap");h.succeed();
   }
   @GameTest(template="empty") public static void scrollDragTargetsUseContentOriginRatherThanCoverOrigin(GameTestHelper h){
      for(int section=0;section<9;section++){var layout=IndexWorkspaceLayout.of(section);h.assertTrue(layout.rightRailX()==layout.contentX()+layout.contentWidth()-13&&layout.contentRailX(251)==layout.contentX()+251&&layout.contentRailX(259)==layout.contentX()+259&&layout.contentRailX(268)==layout.contentX()+268,"Painted track and drag region use different page origins");}h.succeed();
   }
   @GameTest(template="empty") public static void contentsWheelAndReturnCannotCaptureWorkingPage(GameTestHelper h){
      for(int section:new int[]{0,7}){var layout=IndexWorkspaceLayout.of(section);var back=layout.returnButton();h.assertTrue(back.x()+back.width()<layout.contentX()&&back.y()==360&&back.height()==26&&layout.navigationWheel().x()+layout.navigationWheel().width()<layout.contentX()&&!layout.navigationWheel().contains(back.x()+2,back.y()+2),"Contents wheel or Return covers a working control");}h.succeed();
   }
}
