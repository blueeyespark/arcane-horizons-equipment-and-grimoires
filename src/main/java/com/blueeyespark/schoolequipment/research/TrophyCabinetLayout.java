package com.blueeyespark.schoolequipment.research;

/** Pure geometry shared with boundary regressions; too-short windows show no clipped cards. */
public record TrophyCabinetLayout(int width,int height) {
   public static final int CARD_TOP=84,CARD_HEIGHT=64,CARD_STEP=72;
   public TrophyCabinetLayout {
      if(width<160 || height<140)throw new IllegalArgumentException("Cabinet viewport too small");
   }
   public int columns(){return width>=540?2:1;}
   public int rows(){return Math.max(0,(height-130)/CARD_STEP);}
   public int capacity(){return columns()*rows();}
   public int buttonWidth(){return Math.min(86,(width-40)/3);}
   public int previousX(){return 14;}
   public int nextX(){return 20+buttonWidth();}
   public int refreshX(){return width-14-buttonWidth();}
   public int controlsY(){return height-46;}
   public int pageY(){return height-23;}
   public int statusY(){return height-12;}
   public int cardWidth(){return (width-28-10*(columns()-1))/columns();}
   public int titleButtonX(){return cardWidth()-80;}
   public int titleButtonY(){return 39;}
   public int titleButtonWidth(){return 70;}
   public int evidenceWidth(){return Math.max(1,cardWidth()-98);}
   public int lastPage(int count){return capacity()==0 || count<=0?0:(count-1)/capacity()*capacity();}
}
