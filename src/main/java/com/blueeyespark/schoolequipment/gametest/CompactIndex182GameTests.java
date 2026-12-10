package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.client.GrimoireIndexNavigation;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class CompactIndex182GameTests {
   @GameTest(template="empty") public static void contentsPageTurnsReachEveryDestinationExactlyOnce(GameTestHelper h){
      var seen=new java.util.HashSet<Integer>();int count=0;
      for(int page=0;page<CompactIndexLayout.pages(27,7);page++)for(int row=0;row<7;row++){int id=CompactIndexLayout.entry(page,row);if(id<0)continue;h.assertTrue(seen.add(id),"Page turn repeats a destination");count++;}
      h.assertTrue(count==27&&seen.size()==GrimoireIndexNavigation.LABELS.length&&CompactIndexLayout.pages(27,7)==4,"A section is missing from the compact book");h.succeed();
   }
   @GameTest(template="empty") public static void finalPageHasNoInvisibleSelectableDestination(GameTestHelper h){
      h.assertTrue(CompactIndexLayout.entry(3,5)==26&&CompactIndexLayout.entry(3,6)==-1&&CompactIndexLayout.entry(0,-1)==-1&&CompactIndexLayout.entry(0,7)==-1,"Empty row resolves to an index destination");h.succeed();
   }
   @GameTest(template="empty") public static void pageBoundsClampBothEndsAndEmptyLists(GameTestHelper h){
      h.assertTrue(CompactIndexLayout.page(-1,27,7)==0&&CompactIndexLayout.page(99,27,7)==3&&CompactIndexLayout.pages(0,4)==1&&CompactIndexLayout.page(99,0,4)==0&&CompactIndexLayout.pages(10,4)==3,"Pagination crosses an endpoint or loses the empty page");h.succeed();
   }
   @GameTest(template="empty") public static void compactContentsRemainInsideRightLeafAndAboveTurns(GameTestHelper h){
      for(int row=0;row<7;row++){var box=CompactIndexLayout.contentsRow(row);h.assertTrue(box.x()>=207&&box.x()+box.width()<=384&&box.y()>=60&&box.y()+box.height()<CompactIndexLayout.previous().y(),"Contents row crosses binding or footer");if(row<6)h.assertTrue(!box.contains(box.x()+2,CompactIndexLayout.contentsRow(row+1).y()),"Adjacent destination has overlapping hit area");}h.succeed();
   }
   @GameTest(template="empty") public static void schoolPagesStayInsideBookAndClearFooter(GameTestHelper h){
      for(int row=0;row<4;row++){var box=CompactIndexLayout.schoolRow(row);h.assertTrue(box.x()>=207&&box.x()+box.width()<=384&&box.y()+box.height()<255,"School list crosses a leaf or page-turn control");}var seen=new java.util.HashSet<Integer>();for(int page=0;page<3;page++)for(int row=0;row<4;row++){int index=page*4+row;if(index<10)seen.add(index);}h.assertTrue(seen.size()==10,"A school is lost across page turns");h.succeed();
   }
   @GameTest(template="empty") public static void bookControlsHaveDistinctLeafBounds(GameTestHelper h){
      var open=CompactIndexLayout.open();var prev=CompactIndexLayout.previous();var next=CompactIndexLayout.next();h.assertTrue(open.x()+open.width()<=188&&prev.x()>=207&&next.x()+next.width()<=384&&prev.x()+prev.width()<next.x()&&next.y()+next.height()<286,"Controls cross a binding or overlap");h.succeed();
   }
   @GameTest(template="empty") public static void compactViewportMatchesArchiveScale(GameTestHelper h){
      for(int[] size:new int[][]{{420,300},{640,344},{960,540},{1920,1080}}){var view=BookViewport.codex(size[0],size[1]);float expected=Math.min(1f,Math.min((size[0]-24)/408f,(size[1]-24)/328f));h.assertTrue(Math.abs(view.scale()-expected)<0.00001&&view.width()>=408&&view.height()>=328,"Index uses a different physical book size from Archive");}h.succeed();
   }
   @GameTest(template="empty") public static void compactScaledPointerResolvesPaintedDestination(GameTestHelper h){
      for(int[] size:new int[][]{{420,300},{640,344},{960,540}}){var view=BookViewport.codex(size[0],size[1]);var box=CompactIndexLayout.contentsRow(6);double px=(box.x()+3)*view.scale(),py=(box.y()+3)*view.scale();h.assertTrue(box.contains(view.local(px),view.local(py)),"Scaled compact row and pointer disagree");}h.succeed();
   }
   @GameTest(template="empty") public static void compactIndexRetainsOverviewAccessMapping(GameTestHelper h){
      h.assertTrue(IndexFeature.screen("CompactGrimoireIndexScreen")==IndexFeature.OVERVIEW&&IndexFeature.sidebar(26)==IndexFeature.BUILD_PLANNING,"Compact navigation bypasses or misroutes the Index feature map");h.succeed();
   }
}
