package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
public final class Workshop232Checks {
 public static void compactCardsStayWithinBounds(GameTestHelper h){
  for(var kind:ArchivePanelGeometry.Kind.values())for(boolean owned:new boolean[]{false,true}){
   int height=ArchivePanelGeometry.height(kind,owned);var controls=ArchivePanelGeometry.controls(kind,owned);
   for(var b:controls)h.assertTrue(b.x()>=1&&b.y()>=ArchivePanelGeometry.HEADER&&b.x()+b.width()<ArchivePanelGeometry.WIDTH&&b.y()+b.height()<height,"Control outside "+kind);
   if(!owned)continue;var slots=ArchivePanelGeometry.slots(kind);
   for(int i=0;i<slots.size();i++){var b=ArchivePanelGeometry.slot(kind,slots.get(i));h.assertTrue(b.x()>=2&&b.y()>ArchivePanelGeometry.HEADER&&b.x()+b.width()<ArchivePanelGeometry.WIDTH&&b.y()+b.height()<height,"Slot outside "+kind);
    for(var c:controls)h.assertTrue(!b.overlaps(c),"Slot/control overlap "+kind);
    for(int j=0;j<i;j++)h.assertTrue(!b.overlaps(ArchivePanelGeometry.slot(kind,slots.get(j))),"Slot overlap "+kind);
   }
  }h.succeed();
 }
 public static void compactCardsStackOrUseModal(GameTestHelper h){
  for(int width:new int[]{320,427,480,700}){int height=260;var terminal=new WorkshopDockLayout.Box((width-216)/2,7,216,246);var used=new ArrayList<WorkshopDockLayout.Box>();
   for(var kind:ArchivePanelGeometry.Kind.values()){var p=TerminalPanelLayout.expand(new WorkshopDockLayout.Box(0,0,26,26),terminal,used,width,height,ArchivePanelGeometry.height(kind,true));h.assertTrue(p.box().fits(width,height),"Panel outside viewport "+kind);if(!p.modal()){h.assertTrue(!p.box().overlaps(terminal)&&used.stream().noneMatch(p.box()::overlaps),"Stack collision "+kind);used.add(p.box());}}
  }h.succeed();
 }
 public static void combinedFiltersPreserveCustody(GameTestHelper h){
  var chest=new ItemStack(Items.CHEST);chest.setHoverName(net.minecraft.network.chat.Component.literal("Workshop Supplies"));var oak=new ItemStack(Items.OAK_PLANKS);var birch=new ItemStack(Items.BIRCH_PLANKS);
  var oakId=UUID.randomUUID();var birchId=UUID.randomUUID();var view=new BookArchiveData.View(false,1,90,List.of(new BookArchiveData.Item(oakId,oak,64),new BookArchiveData.Item(birchId,birch,25),new BookArchiveData.Item(UUID.randomUUID(),chest,1)));
  var page=ArchiveGrid.page(view,"@MINECRAFT #planks oak",ArchiveGrid.Sort.NAME,99);h.assertTrue(page.total()==1&&page.row()==0&&page.items().get(0).id().equals(oakId)&&page.items().get(0).amount()==64,"Combined filter failed");
  h.assertTrue(ArchiveGrid.page(view,"#minecraft:planks",ArchiveGrid.Sort.QUANTITY,0).total()==2,"Qualified tag failed");
  h.assertTrue(ArchiveGrid.page(view,"#missing:tag",ArchiveGrid.Sort.NAME,0).total()==0,"Unknown tag returned items");
  h.assertTrue(ArchiveGrid.page(view,"@minecraft workshop supplies",ArchiveGrid.Sort.NAME,0).total()==1,"Multiword custom name failed");
  h.assertTrue(view.stored()==90&&view.items().get(0).sample().getCount()==1&&view.items().get(1).id().equals(birchId),"Search changed custody");h.succeed();
 }
}
