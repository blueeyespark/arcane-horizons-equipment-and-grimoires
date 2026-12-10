package com.blueeyespark.schoolequipment.research;

/** Original in-book cover accents earned from the same verified contract trophies as titles. */
public final class ResearchCovers{
   public record Palette(int header,int border,int ribbon){}
   public static final Palette DEFAULT=new Palette(0xFF281747,0xFFB58C49,0xFF80618C);
   private ResearchCovers(){}
   public static Palette palette(ResearchTrophies.Badge badge){
      if(badge==null)return DEFAULT;
      return switch(badge){
         case RESEARCHER->new Palette(0xFF30214D,0xFFC3A05B,0xFF9773AA);
         case SPELL_SCHOLAR->new Palette(0xFF17334D,0xFF8CB9CE,0xFF4B829D);
         case FIELD_RESEARCHER->new Palette(0xFF243D2C,0xFFB2AD67,0xFF668763);
         case EXPEDITIONER->new Palette(0xFF153D3F,0xFFC6B57A,0xFF5B9998);
         case EQUIPMENT_SCHOLAR->new Palette(0xFF41291E,0xFFC19B63,0xFF9D7652);
         case FABRICATOR->new Palette(0xFF3D2334,0xFFD0A06C,0xFFA56C86);
      };
   }
}
