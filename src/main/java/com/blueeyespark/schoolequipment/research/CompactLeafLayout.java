package com.blueeyespark.schoolequipment.research;

/** Fixed Archive leaves. Pagination advances whole pages, including the final short page. */
public final class CompactLeafLayout {
   private CompactLeafLayout(){}
   public static final int TEXT_WIDTH=168, REPORT_ROWS=18, DETAIL_ROWS=16, CATALOG_ROWS=4;
   public static int pages(int count,int rows){return CompactIndexLayout.pages(count,rows);}
   public static int page(int value,int count,int rows){return CompactIndexLayout.page(value,count,rows);}
   public static int start(int page,int count,int rows){return page(page,count,rows)*Math.max(1,rows);}
   public static int end(int page,int count,int rows){return (int)Math.min(Math.max(0,count),(long)start(page,count,rows)+Math.max(1,rows));}
   public static IndexWorkspaceLayout.Rect catalogRow(int row){return new IndexWorkspaceLayout.Rect(211,66+row*42,168,36);}
   public static int reportX(int line){return line<REPORT_ROWS?17:211;}
   public static int reportY(int line){return 45+Math.floorMod(line,REPORT_ROWS)*11;}
}
