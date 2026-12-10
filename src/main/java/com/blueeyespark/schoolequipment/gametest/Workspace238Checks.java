package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
public final class Workspace238Checks {
 public static void everyWorkspaceIsVisibleWithoutCycling(GameTestHelper h){
  for(int[] size:new int[][]{{320,240},{640,360},{1920,1080}}){var p=ArchiveWorkspaceLayout.page(size[0],size[1],0);
   h.assertTrue(p.pages()==1&&p.entries().size()==ArchiveWorkspaceLayout.workspaces().length,"Normal window hides a workstation behind pages");
   for(var entry:p.entries())h.assertTrue(p.at(entry.bounds().x()+8,entry.bounds().y()+8).orElseThrow()==entry.kind(),"Named row opened the wrong workspace");
  }h.succeed();
 }
 public static void smallWindowsRetainAllWorkspaceRows(GameTestHelper h){
  for(int[] size:new int[][]{{180,140},{240,180},{280,220},{320,240}}){var seen=EnumSet.noneOf(ArchivePanelGeometry.Kind.class);var first=ArchiveWorkspaceLayout.page(size[0],size[1],0);
   for(int page=0;page<first.pages();page++){var p=ArchiveWorkspaceLayout.page(size[0],size[1],page);h.assertTrue(p.bounds().fits(size[0],size[1]),"Chooser escaped the window");
    var controls=new ArrayList<WorkshopDockLayout.Box>(List.of(p.close(),p.previous(),p.next()));
    for(var entry:p.entries()){h.assertTrue(seen.add(entry.kind()),"Workspace repeated across pages");var b=entry.bounds();h.assertTrue(b.x()>=p.bounds().x()&&b.y()>=p.bounds().y()&&b.x()+b.width()<=p.bounds().x()+p.bounds().width()&&b.y()+b.height()<=p.bounds().y()+p.bounds().height(),"Row escaped chooser");controls.add(b);}
    for(int i=0;i<controls.size();i++)for(int j=i+1;j<controls.size();j++)h.assertTrue(!controls.get(i).overlaps(controls.get(j)),"Chooser controls overlap");
   }h.assertTrue(seen.size()==ArchiveWorkspaceLayout.workspaces().length,"Small window omitted a workspace");
  }h.succeed();
 }
 public static void chooserWhitespaceCannotSelectAnInventoryItem(GameTestHelper h){
  var p=ArchiveWorkspaceLayout.page(320,240,Integer.MAX_VALUE);h.assertTrue(p.page()==p.pages()-1,"Last chooser page was not clamped");
  h.assertTrue(p.at(-1,-1).isEmpty()&&p.at(p.close().x()+1,p.close().y()+1).isEmpty()&&p.at(p.previous().x()+1,p.previous().y()+1).isEmpty()&&p.at(p.next().x()+1,p.next().y()+1).isEmpty(),"Chooser chrome selected a workspace");
  var first=ArchiveWorkspaceLayout.page(180,140,-99);h.assertTrue(first.page()==0,"Negative chooser page escaped bounds");h.succeed();
 }
}
