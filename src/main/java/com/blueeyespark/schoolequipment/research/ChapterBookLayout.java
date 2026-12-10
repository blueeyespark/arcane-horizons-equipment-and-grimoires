package com.blueeyespark.schoolequipment.research;

/** Book directory furniture: context on the left, destinations on the right. */
public record ChapterBookLayout(int width,int height,boolean spread,ChapterDirectoryLayout compact){
   public static ChapterBookLayout of(int width,int height){return new ChapterBookLayout(width,height,width>=520&&height>=300,ChapterDirectoryLayout.of(width,height));}
   public boolean usable(){return compact.usable();}
   public int footerY(){return compact.footerY();}
   public int capacity(){return spread?Math.max(1,(footerY()-88)/34):compact.capacity();}
   public int cardWidth(){return spread?width-width/2-28:compact.cardWidth();}
   public int cardX(int index){return spread?width/2+14:compact.cardX(index);}
   public int cardY(int index){return spread?80+index*34:compact.cardY(index);}
   public int cardHeight(){return spread?30:42;}
   public int tabX(int index){return spread?14:14+index*((width-36)/3+4);}
   public int tabY(int index){return spread?76+index*28:44;}
   public int tabWidth(){return spread?width/2-28:(width-36)/3;}
   public int searchX(){return 14;}
   public int searchY(){return spread?168:72;}
   public int searchWidth(){return spread?width/2-28:width-28;}
   public int previousX(){return spread?width/2+14:14;}
   public int nextX(){return previousX()+58;}
   public int bodyY(){return spread?80:112;}
}
