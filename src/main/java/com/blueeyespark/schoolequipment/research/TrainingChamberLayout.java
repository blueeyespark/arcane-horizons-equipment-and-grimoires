package com.blueeyespark.schoolequipment.research;

public record TrainingChamberLayout(boolean supported,int rows){
   public static TrainingChamberLayout of(int width,int height){boolean supported=width>=320&&height>=224;return new TrainingChamberLayout(supported,supported?Math.max(1,(height-128)/11):0);}
}
