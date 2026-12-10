package com.blueeyespark.schoolequipment.research;

public record PracticalTrialLayout(boolean supported,int rows){
   public static PracticalTrialLayout of(int width,int height){boolean supported=width>=260&&height>=220;return new PracticalTrialLayout(supported,supported?Math.max(1,(height-128)/11):0);}
}
