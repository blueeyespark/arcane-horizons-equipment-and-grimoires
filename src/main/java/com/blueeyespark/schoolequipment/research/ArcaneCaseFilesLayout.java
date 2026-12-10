package com.blueeyespark.schoolequipment.research;

/** Independent compact report bounds for the case board. */
public record ArcaneCaseFilesLayout(boolean usable,int rows){
   public static final int BODY_Y=82;
   public static ArcaneCaseFilesLayout of(int width,int height){boolean usable=width>=320&&height>=224;return new ArcaneCaseFilesLayout(usable,usable?Math.max(1,(height-132)/11):0);}
}
