package com.blueeyespark.schoolequipment.research;

/** Saved-note editor has its own band; short viewports use single-line sequence cards. */
public record NotebookAnnotationLayout(int rows,int stride,int rowHeight,int listBottom,int noteY,int fieldWidth,int buttonX) {
   public static NotebookAnnotationLayout of(int width,int height){
      int w=Math.max(240,Math.min(10000,width)),h=Math.max(192,Math.min(10000,height));
      int available=h-178;
      int stride=Math.min(44,available);
      return new NotebookAnnotationLayout(Math.max(1,available/44),stride,Math.min(40,stride),h-78,h-72,w-126,w-106);
   }
}
