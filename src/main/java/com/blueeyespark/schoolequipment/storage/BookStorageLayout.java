package com.blueeyespark.schoolequipment.storage;

public record BookStorageLayout(boolean usable,int width,int height,int footerY){
   public static BookStorageLayout of(int width,int height){return new BookStorageLayout(width>=320&&height>=360,width,height,height-42);}
   public int cardY(int card){if(card<0||card>1)throw new IllegalArgumentException("Storage card");return 76+card*112;}
   public int buttonY(int card){return cardY(card)+80;}
}
