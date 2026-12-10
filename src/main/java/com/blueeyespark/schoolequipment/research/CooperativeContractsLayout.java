package com.blueeyespark.schoolequipment.research;

/** Invite/action controls stay above the scrolling private partnership report. */
public record CooperativeContractsLayout(boolean usable,int rows){
   public static final int BODY_Y=108;
   public static CooperativeContractsLayout of(int width,int height){boolean usable=width>=320&&height>=224;return new CooperativeContractsLayout(usable,usable?Math.max(1,(height-160)/11):0);}
}
