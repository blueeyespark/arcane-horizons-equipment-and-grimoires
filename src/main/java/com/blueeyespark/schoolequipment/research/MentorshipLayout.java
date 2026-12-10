package com.blueeyespark.schoolequipment.research;

public record MentorshipLayout(boolean usable,int rows){
   public static final int BODY_Y=124;
   public static MentorshipLayout of(int width,int height){int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));boolean usable=w>=320&&h>=242;return new MentorshipLayout(usable,usable?Math.max(1,(h-174)/11):0);}
}
