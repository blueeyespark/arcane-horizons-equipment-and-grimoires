package com.blueeyespark.schoolequipment.research;

/** Summary and reading regions separate at normal book sizes; compact pages retain full-width text. */
public record RestorationReadingLayout(int summaryWidth,int textX,int textWidth,int rows){
   public static RestorationReadingLayout of(int width,int height){
      boolean split=width>=500&&height>=330;
      return new RestorationReadingLayout(split?198:0,split?226:14,Math.max(1,width-(split?240:28)),Math.max(1,(height-128)/11));
   }
}
