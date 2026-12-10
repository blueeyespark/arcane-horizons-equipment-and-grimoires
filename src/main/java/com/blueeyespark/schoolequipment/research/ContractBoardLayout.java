package com.blueeyespark.schoolequipment.research;

/** Shared compact-board geometry. Hide cards when they cannot clear the footer. */
public record ContractBoardLayout(int rows,int footerY,int controlWidth) {
   public static ContractBoardLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      return new ContractBoardLayout(Math.max(0,(h-135)/78),Math.max(0,h-49),Math.max(1,Math.min(84,(w-40)/3)));
   }
   public static boolean usable(int width,int height){return width>=320&&height>=213;}
   public int controlX(int index){return 14+index*(controlWidth+6);}
   public int rowBottom(int index){return 158+index*78;}
}
