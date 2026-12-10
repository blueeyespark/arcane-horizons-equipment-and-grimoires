package com.blueeyespark.schoolequipment.research;

/** Shared logical-pixel rules for book UI; contains no client classes. */
public final class BookVisualRules {
   public static final int INSET=14,GAP=8,BUTTON=20,LINE=11;
   public static final int INK=0xFF3B2118,MUTED=0xFF71533A,ACCENT=0xFF743568,READY=0xFF52753A,WARNING=0xFF8A4E38;
   private BookVisualRules(){}
   public static String quantity(long count,String singular,String plural){return String.format(java.util.Locale.ROOT,"%,d",count)+" "+(count==1?singular:plural);}
   public static int lines(int height){return Math.max(0,(height+2)/LINE);}
   public static int headerWidth(int width,int firstControl){return Math.max(0,Math.min(width-52,firstControl-46));}
   public static int dossierFacts(int height){return Math.max(0,Math.min(3,(height-88)/33));}
}
