package com.blueeyespark.schoolequipment.research;

/** A page-per-lead reader keeps its full text separate from search, actions and navigation. */
public record ResearchLeadsLayout(boolean usable,int rows,int bodyBottom,int controlWidth) {
   public static final int BODY_Y=130;
   public static ResearchLeadsLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new ResearchLeadsLayout(false,0,0,0);
      int bottom=h-52;
      return new ResearchLeadsLayout(true,Math.max(1,(bottom-BODY_Y)/11),bottom,(w-40)/3);
   }
   public int controlX(int index){if(index<0||index>2)throw new IllegalArgumentException("Lead control index");return 14+index*(controlWidth+6);}
}
