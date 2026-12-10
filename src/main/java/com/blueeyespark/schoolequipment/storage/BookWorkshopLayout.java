package com.blueeyespark.schoolequipment.storage;

/** All selectors, the detail panel and footer occupy disjoint logical rectangles. */
public record BookWorkshopLayout(int width,int height){
   public boolean usable(){return width>=320&&height>=340;}
   public boolean wide(){return width>=500;}
   public int selectorX(int index){check(index);return wide()?14:14+(index%2)*((width-36)/2+8);}
   public int selectorY(int index){check(index);return wide()?76+index*52:44+(index/2)*28;}
   public int selectorWidth(){return wide()?132:(width-36)/2;}
   public int selectorHeight(){return wide()?44:24;}
   public int detailX(){return wide()?158:14;}
   public int detailY(){return wide()?76:108;}
   public int detailWidth(){return width-detailX()-14;}
   public int detailHeight(){return footerY()-12-detailY();}
   public int actionY(){return detailY()+detailHeight()-32;}
   public int footerY(){return height-42;}
   private static void check(int index){if(index<0||index>=4)throw new IllegalArgumentException("Workshop selector");}
}
