package com.blueeyespark.schoolequipment.storage;

import java.util.ArrayList;
import java.util.List;

/** Catalog geometry only; storage ownership and prices stay on the server. */
public record ArchiveUpgradeLayout(WorkshopDockLayout.Box frame, WorkshopDockLayout.Box catalog,
      WorkshopDockLayout.Box details, WorkshopDockLayout.Box status, WorkshopDockLayout.Box refresh,
      WorkshopDockLayout.Box buy, List<WorkshopDockLayout.Box> sizes) {
   public ArchiveUpgradeLayout { sizes=List.copyOf(sizes); }
   public WorkshopDockLayout.Box help(){var last=sizes.get(sizes.size()-1);return new WorkshopDockLayout.Box(last.x()+last.width()+2,last.y(),last.width(),last.height());}
   public static ArchiveUpgradeLayout at(int width,int height) {
      int w=Math.min(386,width-20),h=Math.min(250,height-16);
      int x=(width-w)/2,y=(height-h)/2,left=Math.min(156,w/2-10),bottom=h-58;
      var frame=new WorkshopDockLayout.Box(x,y,w,h);
      var catalog=new WorkshopDockLayout.Box(x+10,y+48,left,bottom-48);
      var details=new WorkshopDockLayout.Box(x+left+20,y+48,w-left-30,bottom-48);
      var tiles=new ArrayList<WorkshopDockLayout.Box>();
      int tileWidth=(left-6)/4,step=(catalog.height()-18)/5;
      for(int i=0;i<ArchiveCapacityTier.values().length;i++)
         tiles.add(new WorkshopDockLayout.Box(catalog.x()+(i%4)*(tileWidth+2),catalog.y()+18+(i/4)*step,tileWidth,step-2));
      return new ArchiveUpgradeLayout(frame,catalog,details,
         new WorkshopDockLayout.Box(x+10,y+bottom+5,w-20,20),
         new WorkshopDockLayout.Box(x+10,y+h-27,72,18),
         new WorkshopDockLayout.Box(x+90,y+h-27,w-100,18),tiles);
   }
}
