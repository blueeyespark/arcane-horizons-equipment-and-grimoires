package com.blueeyespark.schoolequipment.research;

/** A real page turn changes the visible destination range; every hit area remains on its leaf. */
public final class CompactIndexLayout {
   public static final int WIDTH=392,HEIGHT=286,ENTRIES=27,CONTENTS_ROWS=7,SCHOOL_ROWS=4;
   private CompactIndexLayout(){}
   public static int pages(int count,int rows){return count<=0?1:1+(count-1)/Math.max(1,rows);}
   public static int page(int page,int count,int rows){return Math.max(0,Math.min(pages(count,rows)-1,page));}
   public static int entry(int page,int row){if(row<0||row>=CONTENTS_ROWS)return -1;int entry=page(page,ENTRIES,CONTENTS_ROWS)*CONTENTS_ROWS+row;return entry<ENTRIES?entry:-1;}
   public static IndexWorkspaceLayout.Rect contentsRow(int row){if(row<0||row>=CONTENTS_ROWS)throw new IllegalArgumentException("Contents row");return new IndexWorkspaceLayout.Rect(211,66+row*25,158,22);}
   public static IndexWorkspaceLayout.Rect schoolRow(int row){if(row<0||row>=SCHOOL_ROWS)throw new IllegalArgumentException("School row");return new IndexWorkspaceLayout.Rect(211,66+row*42,158,36);}
   public static IndexWorkspaceLayout.Rect previous(){return new IndexWorkspaceLayout.Rect(211,255,22,19);}
   public static IndexWorkspaceLayout.Rect next(){return new IndexWorkspaceLayout.Rect(347,255,22,19);}
   public static IndexWorkspaceLayout.Rect open(){return new IndexWorkspaceLayout.Rect(17,239,168,20);}
}
