package com.blueeyespark.schoolequipment.grimoire;

public record PlanMaterialsLayout(boolean usable,int rows){
   public static final int BODY_Y=82;
   public static PlanMaterialsLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));boolean usable=w>=320&&h>=224;
      return new PlanMaterialsLayout(usable,usable?Math.max(1,(h-134)/11):0);
   }
}
