package com.blueeyespark.schoolequipment.research;

/** Paged navigation keeps all seven sections reachable at compact GUI scales. */
public record ResearchToolsLayout(boolean usable,int rows,int pagerY){
   public static ResearchToolsLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      boolean usable=w>=240&&h>=220;
      return new ResearchToolsLayout(usable,usable?Math.min(7,(h-98)/28):0,Math.max(0,h-48));
   }
   public int rowY(int row){if(row<0||row>=rows)throw new IllegalArgumentException("Research navigation row");return 50+row*28;}
}
