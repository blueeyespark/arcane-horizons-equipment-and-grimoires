package com.blueeyespark.schoolequipment.research;

/** Readable lines and navigation remain in separate bands, including at high GUI scale. */
public record BookReadingLayout(int rows,int bottom){
   public static BookReadingLayout of(int height){return new BookReadingLayout(Math.max(0,(height-110)/11),height-52);}
   public boolean usable(int width){return width>=240&&rows>0;}
   public int clamp(int offset,int count){return Math.max(0,Math.min(Math.max(0,count-rows),offset));}
   public int scroll(int offset,int count,int delta){return clamp(offset+delta,count);}
}
