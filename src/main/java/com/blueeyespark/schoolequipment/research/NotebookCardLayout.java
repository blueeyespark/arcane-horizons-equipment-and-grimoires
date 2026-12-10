package com.blueeyespark.schoolequipment.research;

/** Font-independent notebook geometry; compact windows use a single selectable list. */
public record NotebookCardLayout(boolean usable,int rows,int listWidth,int detailX,int detailWidth) {
   public static NotebookCardLayout of(int width,int height){
      int w=Math.max(0,Math.min(10000,width)),h=Math.max(0,Math.min(10000,height));
      if(w<240||h<192)return new NotebookCardLayout(false,0,0,0,0);
      int rows=Math.max(1,(h-152)/44);
      if(w<480)return new NotebookCardLayout(true,rows,w-28,0,0);
      int left=(w-42)/2;
      return new NotebookCardLayout(true,rows,left,28+left,w-42-left);
   }
}
