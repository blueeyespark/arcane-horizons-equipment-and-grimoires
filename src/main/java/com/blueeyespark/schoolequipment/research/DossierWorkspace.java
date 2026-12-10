package com.blueeyespark.schoolequipment.research;

/** A fixed current-state card beside independently scrollable evidence/instructions. */
public record DossierWorkspace(int summaryWidth,int textX,int textWidth){
   public static DossierWorkspace of(int width,int height,int bodyY){
      boolean split=width>=560&&height-bodyY-48>=190;
      return new DossierWorkspace(split?174:0,split?202:14,Math.max(1,width-(split?216:28)));
   }
}
