package com.blueeyespark.schoolequipment.research;

/** Migrated original Index sections must not fall back to the wide Master workspace. */
public final class CompactCoreSections {
   private CompactCoreSections(){}
   public static boolean rebuilt(int destination){return destination==0||destination==1||destination==2||destination==3||destination==4||destination==5||destination==6||destination==7||destination==8;}
   public static IndexWorkspaceLayout.Rect sourceRow(int row){
      if(row<0||row>=4)throw new IllegalArgumentException("Source row");
      return new IndexWorkspaceLayout.Rect(17,106+row*30,168,26);
   }
}
