package com.blueeyespark.schoolequipment.storage;
import java.util.*;
/** Screen-space panel placement. A small-window modal is explicit, never an invisible slot overlay. */
public final class TerminalPanelLayout {
   public record Placement(WorkshopDockLayout.Box box,boolean modal){}
   private TerminalPanelLayout(){}
   public static boolean clear(WorkshopDockLayout.Box box,WorkshopDockLayout.Box terminal,List<WorkshopDockLayout.Box> others,int width,int height){return box.fits(width,height)&&!box.overlaps(terminal)&&others.stream().noneMatch(box::overlaps);}
   public static Placement expand(WorkshopDockLayout.Box anchor,WorkshopDockLayout.Box terminal,List<WorkshopDockLayout.Box> others,int width,int height){
      return expand(anchor,terminal,others,width,height,116);
   }
   public static Placement expand(WorkshopDockLayout.Box anchor,WorkshopDockLayout.Box terminal,List<WorkshopDockLayout.Box> others,int width,int height,int cardHeight){
      int w=Math.min(ArchivePanelGeometry.WIDTH,width-4),h=Math.min(cardHeight,height-4);
      var choices=new ArrayList<WorkshopDockLayout.Box>();
      choices.add(new WorkshopDockLayout.Box(anchor.x(),anchor.y(),w,h));
      // Prefer a regular left-hand stack, keeping the recipe-browser side clear when space allows.
      for(int yy=Math.max(2,terminal.y());yy+h<=height-2;yy+=h+6)choices.add(new WorkshopDockLayout.Box(terminal.x()-w-6,yy,w,h));
      for(int yy=Math.max(2,terminal.y());yy+h<=height-2;yy+=h+6)choices.add(new WorkshopDockLayout.Box(terminal.x()+terminal.width()+6,yy,w,h));
      choices.add(new WorkshopDockLayout.Box(terminal.x(),terminal.y()-h-4,w,h));choices.add(new WorkshopDockLayout.Box(terminal.x(),terminal.y()+terminal.height()+4,w,h));
      for(var box:choices)if(clear(box,terminal,others,width,height))return new Placement(box,false);
      return new Placement(new WorkshopDockLayout.Box((width-w)/2,(height-h)/2,w,h),true);
   }
   /** Reserved inside the reported container bounds, so recipe browsers leave this strip clear. */
   public static List<WorkshopDockLayout.Box> insetRail(int left,int top,int count){
      if(count<0||count>8)throw new IllegalArgumentException("Visible workstation tabs");
      var result=new ArrayList<WorkshopDockLayout.Box>();
      for(int i=0;i<count;i++)result.add(new WorkshopDockLayout.Box(left+188,top+16+i*28,26,26));
      return List.copyOf(result);
   }
   public static WorkshopDockLayout.Box move(WorkshopDockLayout.Box old,WorkshopDockLayout.Box terminal,List<WorkshopDockLayout.Box> others,int width,int height,int x,int y){
      var box=new WorkshopDockLayout.Box(Math.max(2,Math.min(width-old.width()-2,x)),Math.max(2,Math.min(height-old.height()-2,y)),old.width(),old.height());
      return clear(box,terminal,others,width,height)?box:old;
   }
   /** Keep automatic tabs in one contiguous rail, rather than scattering individual free icons. */
   public static java.util.List<WorkshopDockLayout.Box> rail(WorkshopDockLayout.Box terminal,java.util.List<WorkshopDockLayout.Box> occupied,int count,int width,int height){
      if(count<0||count>32)throw new IllegalArgumentException("Tab count");if(count==0)return java.util.List.of();
      for(int x:new int[]{terminal.x()-28,terminal.x()+terminal.width()+2}){
         for(int y=Math.max(2,terminal.y()+18);y+count*28-2<=height-2;y+=28){var result=new java.util.ArrayList<WorkshopDockLayout.Box>();boolean fits=true;
            for(int i=0;i<count;i++){var box=new WorkshopDockLayout.Box(x,y+i*28,26,26);if(!clear(box,terminal,occupied,width,height)){fits=false;break;}result.add(box);}
            if(fits)return java.util.List.copyOf(result);
         }
      }
      var result=new java.util.ArrayList<WorkshopDockLayout.Box>();
      for(int x:new int[]{terminal.x()-28,terminal.x()+terminal.width()+2})for(int y=2;y+26<=height-2;y+=28){var b=new WorkshopDockLayout.Box(x,y,26,26);if(clear(b,terminal,occupied,width,height)&&result.stream().noneMatch(b::overlaps)){result.add(b);if(result.size()==count)return java.util.List.copyOf(result);}}
      return java.util.List.of();
   }
   /** Matches the rendered thumb: the grabbed point stays under the pointer, including both ends. */
   public static int row(double pointer,double grab,int top,int track,int thumb,int max){return max<=0?0:(int)Math.round(Math.max(0,Math.min(1,(pointer-grab-top)/Math.max(1,track-thumb)))*max);}
}
