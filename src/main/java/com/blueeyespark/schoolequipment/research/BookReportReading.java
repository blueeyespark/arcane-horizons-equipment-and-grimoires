package com.blueeyespark.schoolequipment.research;

/** Independent filters and scroll positions for five report tabs, without network or gameplay state. */
public final class BookReportReading {
   private final String[] queries={"","","","",""};
   private final int[] offsets=new int[5];
   private int section;
   public BookReportReading(int section){select(section);}
   public int section(){return section;}
   public void select(int section){if(section<0||section>=queries.length)throw new IllegalArgumentException("Report tab");this.section=section;}
   public String query(){return queries[section];}
   public void query(String query){if(query==null||query.length()>96)throw new IllegalArgumentException("Report filter");if(!queries[section].equals(query)){queries[section]=query;offsets[section]=0;}}
   public int offset(){return offsets[section];}
   public void offset(int offset){offsets[section]=Math.max(0,offset);}
   public void clamp(int lines,int rows){offsets[section]=Math.min(offsets[section],Math.max(0,lines-Math.max(1,rows)));}
   public void resetPositions(){java.util.Arrays.fill(offsets,0);}
}
