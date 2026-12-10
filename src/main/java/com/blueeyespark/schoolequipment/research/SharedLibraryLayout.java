package com.blueeyespark.schoolequipment.research;

/** Geometry only; all entry details remain available through wrapped hover text. */
public record SharedLibraryLayout(boolean usable,int rows,int stride,int rowHeight,int tabWidth,int targetWidth) {
   public static final int BODY_Y=130;
   public static SharedLibraryLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new SharedLibraryLayout(false,0,0,0,0,0);
      return new SharedLibraryLayout(true,Math.max(1,(h-52-BODY_Y)/34),34,30,(w-40)/3,w-126);
   }
}
