package com.blueeyespark.schoolequipment.storage;

/** Safe docking geometry: floating tabs never cover native slots or fields. */
public final class WorkshopDockLayout {
   public record Box(int x,int y,int width,int height){
      public boolean contains(double px,double py){return px>=x&&px<x+width&&py>=y&&py<y+height;}
      public boolean overlaps(Box b){return x<b.x+b.width&&b.x<x+width&&y<b.y+b.height&&b.y<y+height;}
      public boolean fits(int w,int h){return x>=2&&y>=2&&x+width<=w-2&&y+height<=h-2;}
   }
   public record Placement(Box box,boolean horizontal,boolean embedded){}
   private WorkshopDockLayout(){}
   public static boolean safe(Box box,Box menu,int width,int height){return box.fits(width,height)&&!box.overlaps(menu);}
   public static Placement choose(int width,int height,Box menu,Box embedded,Integer savedX,Integer savedY,boolean savedHorizontal){
      if(savedX!=null&&savedY!=null){var saved=new Box(savedX,savedY,savedHorizontal?104:26,savedHorizontal?26:104);if(safe(saved,menu,width,height))return new Placement(saved,savedHorizontal,false);}
      for(var candidate:new Box[]{new Box(menu.x-34,menu.y,26,104),new Box(menu.x+menu.width+8,menu.y,26,104),new Box(menu.x,menu.y-34,104,26),new Box(menu.x,menu.y+menu.height+8,104,26)})
         if(safe(candidate,menu,width,height))return new Placement(candidate,candidate.width==104,false);
      return embedded!=null&&embedded.width>=104&&embedded.height>=26&&embedded.fits(width,height)?new Placement(new Box(embedded.x,embedded.y,104,26),true,true):null;
   }
   public static Box drag(Box old,Box menu,int width,int height,int x,int y){
      var next=new Box(Math.max(2,Math.min(width-old.width-2,x)),Math.max(2,Math.min(height-old.height-2,y)),old.width,old.height);
      return safe(next,menu,width,height)?next:old;
   }
   public static int tab(Placement placement,double mx,double my){
      var b=placement.box;if(!b.contains(mx,my))return -1;
      if(placement.horizontal){if(my>=b.y+22)return -1;return Math.max(0,Math.min(4,(int)(mx-b.x-2)/20));}
      if(mx>=b.x+22)return -1;return Math.max(0,Math.min(4,(int)(my-b.y-2)/20));
   }
}
