package com.blueeyespark.schoolequipment.grimoire;

/** Report lines remain between the order controls and the footer at supported GUI sizes. */
public record SpecialOrderLayout(boolean supported,int rows){
   public static SpecialOrderLayout of(int width,int height){
      boolean supported=width>=320&&height>=224;
      return new SpecialOrderLayout(supported,supported?Math.max(1,(height-164)/11):0);
   }
}
