package com.blueeyespark.schoolequipment.grimoire;
/** Shared footer geometry for compact spell-guide acceptance checks. */
public final class SpellGuideLayout {
   private SpellGuideLayout(){}
   public static int controlWidth(int width){return Math.max(1,(width-40)/3);}
   public static int controlX(int width,int index){if(index<0||index>2)throw new IllegalArgumentException("Footer index");return 14+index*(controlWidth(width)+6);}
}
