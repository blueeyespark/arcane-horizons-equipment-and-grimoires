package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import com.blueeyespark.schoolequipment.storage.WorkshopDockLayout.Box;

/** Named workspace chooser. Drawing and picking use these same bounded rows. */
public final class ArchiveWorkspaceLayout {
   public record Entry(ArchivePanelGeometry.Kind kind,Box bounds){}
   public record Page(Box bounds,int page,int pages,List<Entry> entries,Box close,Box previous,Box next){
      public Page{entries=List.copyOf(entries);}
      public Optional<ArchivePanelGeometry.Kind> at(double x,double y){
         return entries.stream().filter(e->e.bounds().contains(x,y)).map(Entry::kind).findFirst();
      }
   }
   public static ArchivePanelGeometry.Kind[] workspaces(){return Arrays.stream(ArchivePanelGeometry.Kind.values()).filter(k->k!=ArchivePanelGeometry.Kind.VAULT).toArray(ArchivePanelGeometry.Kind[]::new);}
   public static int index(ArchivePanelGeometry.Kind kind){return List.of(workspaces()).indexOf(kind);}
   public static Page page(int screenWidth,int screenHeight,int requested){
      int w=Math.max(80,Math.min(284,screenWidth-8)),h=Math.max(80,Math.min(232,screenHeight-8));
      int x=(screenWidth-w)/2,y=(screenHeight-h)/2;
      int columns=w>=250?2:1,rows=Math.max(1,(h-52)/19),capacity=columns*rows;
      var kinds=workspaces();int pages=(kinds.length+capacity-1)/capacity;
      int page=Math.max(0,Math.min(requested,pages-1)),cell=(w-16-(columns-1)*6)/columns;
      var entries=new ArrayList<Entry>();
      for(int n=page*capacity;n<Math.min(kinds.length,(page+1)*capacity);n++){
         int i=n-page*capacity;entries.add(new Entry(kinds[n],new Box(x+8+(i%columns)*(cell+6),y+26+(i/columns)*19,cell,18)));
      }
      return new Page(new Box(x,y,w,h),page,pages,entries,new Box(x+w-24,y+3,20,17),
         new Box(x+8,y+h-23,22,17),new Box(x+w-30,y+h-23,22,17));
   }
   private ArchiveWorkspaceLayout(){}
}
