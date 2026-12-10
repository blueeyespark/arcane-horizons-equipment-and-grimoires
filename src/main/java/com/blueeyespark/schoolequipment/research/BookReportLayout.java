package com.blueeyespark.schoolequipment.research;

/** Shared report furniture for planning and appraisal, in the book's logical coordinate space. */
public record BookReportLayout(boolean usable,int width,int height,int tabWidth,int controlWidth,int rows,int footerY) {
   public static final int BODY_Y=140,LINE_HEIGHT=12;
   public static BookReportLayout of(int width,int height){return new BookReportLayout(width>=320&&height>=280,width,height,Math.max(1,(width-52)/5),Math.max(1,(width-40)/3),Math.max(1,(height-198)/LINE_HEIGHT),height-47);}
   public int tabX(int index){if(index<0||index>=5)throw new IllegalArgumentException("Report tab");return 14+index*(tabWidth+6);}
}
