package com.blueeyespark.schoolequipment.research;

/** Separate preview plates, earned-badge picker and footer at each supported scale. */
public record GrimoireShowcaseLayout(boolean usable,int columns,int rows,int cellWidth,int cardWidth,int footerY){
   public static GrimoireShowcaseLayout of(int width,int height){boolean usable=width>=320&&height>=300;int columns=width>=540?2:1;return new GrimoireShowcaseLayout(usable,columns,usable?Math.min(3,Math.max(1,(height-52-194)/36)):0,Math.max(1,(width-46)/4),Math.max(1,(width-28-(columns-1)*8)/columns),height-42);}
   public int capacity(){return columns*rows;}public int cellX(int slot){if(slot<0||slot>3)throw new IllegalArgumentException("Cosmetic role");return 14+slot*(cellWidth+6);}public int cardX(int at){return 14+at%columns*(cardWidth+8);}public int cardY(int at){return 194+at/columns*36;}
}
