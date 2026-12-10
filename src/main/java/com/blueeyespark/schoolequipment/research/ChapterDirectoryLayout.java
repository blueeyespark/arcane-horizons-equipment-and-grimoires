package com.blueeyespark.schoolequipment.research;

/** Distinct navigation, card and footer bands at every supported reading scale. */
public record ChapterDirectoryLayout(boolean usable,int columns,int rows,int cardWidth,int footerY){
   public static ChapterDirectoryLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));boolean usable=w>=320&&h>=220;
      int columns=w>=520?2:1,rows=usable?Math.max(1,(h-160)/48):0;
      return new ChapterDirectoryLayout(usable,columns,rows,Math.max(1,(w-28-(columns-1)*8)/columns),Math.max(0,h-42));
   }
   public int capacity(){return rows*columns;}
   public int cardX(int index){return 14+index%columns*(cardWidth+8);}
   public int cardY(int index){return 112+index/columns*48;}
   /** Space-separated terms can match either the name or the explanatory subtitle. */
   public static boolean matches(String title,String description,String query){
      String text=(title+" "+description).toLowerCase(java.util.Locale.ROOT);
      for(String term:query.strip().toLowerCase(java.util.Locale.ROOT).split("\\s+"))if(!text.contains(term))return false;
      return true;
   }
}
