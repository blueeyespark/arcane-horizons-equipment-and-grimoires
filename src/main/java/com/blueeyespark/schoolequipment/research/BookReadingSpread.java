package com.blueeyespark.schoolequipment.research;

/** Facing text pages, with a single-page fallback when two columns would be cramped. */
public record BookReadingSpread(int width,int rowsPerPage,int columns,int textWidth){
   public static BookReadingSpread of(int width,int height){
      int columns=width>=480?2:1;
      return new BookReadingSpread(width,Math.max(0,(height-110)/11),columns,Math.max(1,columns==2?(width-68)/2:width-56));
   }
   public int visibleRows(){return rowsPerPage*columns;}
   public boolean usable(int width){return width>=240&&rowsPerPage>0;}
   public int columnX(int visibleLine){return columns==2&&visibleLine>=rowsPerPage?width/2+14:24;}
   public int lineY(int visibleLine){return 49+(rowsPerPage==0?0:visibleLine%rowsPerPage)*11;}
   public int clamp(int offset,int count){return Math.max(0,Math.min(Math.max(0,count-visibleRows()),offset));}
   public int scroll(int offset,int count,int delta){return clamp((int)Math.max(0,Math.min(Integer.MAX_VALUE,(long)offset+delta)),count);}
}
