package com.blueeyespark.schoolequipment.research;

/** Scrollable specimen reports remain separate from filtering, study and page controls. */
public record BestiaryLayout(boolean usable,int rows,int bodyBottom,int filterWidth,int actionWidth) {
   public static final int BODY_Y=130;
   public static BestiaryLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<220)return new BestiaryLayout(false,0,0,0,0);
      int bottom=h-52;
      return new BestiaryLayout(true,Math.max(1,(bottom-BODY_Y)/11),bottom,(w-40)/3,(w-34)/2);
   }
   public int filterX(int index){if(index<0||index>2)throw new IllegalArgumentException("Bestiary filter index");return 14+index*(filterWidth+6);}
}
