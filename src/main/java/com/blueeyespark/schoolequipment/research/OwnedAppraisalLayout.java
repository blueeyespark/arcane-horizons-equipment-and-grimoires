package com.blueeyespark.schoolequipment.research;

/** Server catalog picker geometry, independent of rendering and inventory state. */
public record OwnedAppraisalLayout(boolean usable,int rows,int rowWidth) {
   public static OwnedAppraisalLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      return w<240||h<192?new OwnedAppraisalLayout(false,0,0)
         :new OwnedAppraisalLayout(true,Math.max(1,(h-152)/44),w-28);
   }
}
