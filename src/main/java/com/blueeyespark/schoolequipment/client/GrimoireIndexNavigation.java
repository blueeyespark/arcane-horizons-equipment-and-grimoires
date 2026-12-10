package com.blueeyespark.schoolequipment.client;

/** Logical Index sidebar coordinates, independent of window/GUI scale. */
public final class GrimoireIndexNavigation {
   public static final int VISIBLE=9, STEP=27, ROW_HEIGHT=23, HEIGHT=(VISIBLE-1)*STEP+ROW_HEIGHT;
   public static final String[] LABELS={"OVERVIEW","SOURCE LIBRARY","CASTING LOADOUT","STATISTICS","INSIGHT SHOP","SPELL ARCHIVE","ADVANCEMENT","RELIC LEDGER","FIELD NOTES",
      "BESTIARY","CASE FILES","RUMORS & LEADS","MY PLACES","EXPEDITIONS","CONTRACTS","PRACTICAL TRIALS","TRAINING CHAMBER","COOPERATIVE RESEARCH","MENTORSHIP","ARCANE STORAGE","SPELL NOTEBOOK","SHARED LIBRARY","RELIC APPRAISAL","RESTORATION","SHOWCASE","TROPHIES & TITLES","BUILD PLANNING"};
   private GrimoireIndexNavigation(){}
   public static int maxOffset(){return Math.max(0,LABELS.length-VISIBLE);}
   public static int clamp(int offset){return Math.max(0,Math.min(maxOffset(),offset));}
   public static int entryAt(int offset,double localY){if(localY<0||localY>=HEIGHT)return -1;int row=(int)localY/STEP;if(localY-row*STEP>=ROW_HEIGHT)return -1;int index=clamp(offset)+row;return index<LABELS.length?index:-1;}
   public static int thumbHeight(){return Math.max(24,HEIGHT*VISIBLE/LABELS.length);}
   public static int thumbTop(int offset){return Math.round((HEIGHT-thumbHeight())*clamp(offset)/(float)Math.max(1,maxOffset()));}
   public static int fromThumb(double top){return clamp((int)Math.round(Math.max(0,Math.min(HEIGHT-thumbHeight(),top))*maxOffset()/(HEIGHT-thumbHeight())));}
}
