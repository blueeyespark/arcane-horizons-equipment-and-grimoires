package com.blueeyespark.schoolequipment.research;

/** Shared logical coordinates for the Index's paper, controls and pointer routing. */
public record IndexWorkspaceLayout(boolean overview){
   public record Rect(int x,int y,int width,int height){
      public boolean contains(double px,double py){return px>=x&&px<x+width&&py>=y&&py<y+height;}
   }
   public static final int SCHOOL_Y=176,SCHOOL_STEP=33,SCHOOL_HEIGHT=28,SCHOOL_VISIBLE=5,SCHOOL_TRACK_HEIGHT=160;
   public static IndexWorkspaceLayout of(int section){return new IndexWorkspaceLayout(section==0);}
   public int sidebarWidth(){return overview?334:132;}
   public int contentX(){return overview?356:152;}
   public int contentWidth(){return 690-contentX();}
   public int rightRailX(){return contentX()+contentWidth()-13;}
   public int contentRailX(int offset){return contentX()+offset;}
   public Rect navigation(){return new Rect(16,70,sidebarWidth()-18,239);}
   public Rect navigationTrack(){return new Rect(10+sidebarWidth()-11,70,9,239);}
   public Rect navigationWheel(){return new Rect(16,50,sidebarWidth()-8,259);}
   public Rect returnButton(){return new Rect(18,360,sidebarWidth()-16,26);}
   public Rect content(){return new Rect(contentX(),45,contentWidth(),345);}
   public Rect planningButton(){return new Rect(contentX()+14,362,contentWidth()-28,20);}
   public Rect schoolRow(int index){if(index<0||index>=SCHOOL_VISIBLE)throw new IllegalArgumentException("School row");return new Rect(contentX()+14,SCHOOL_Y+index*SCHOOL_STEP,contentWidth()-32,SCHOOL_HEIGHT);}
   public Rect summaryCard(int index){if(index<0||index>1)throw new IllegalArgumentException("Summary card");int width=(contentWidth()-42)/2;return new Rect(contentX()+14+index*(width+14),86,width,58);}
}
