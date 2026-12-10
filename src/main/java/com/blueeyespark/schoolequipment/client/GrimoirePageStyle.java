package com.blueeyespark.schoolequipment.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Original shared book furniture. Presentation only; no records or request lifecycle live here. */
public final class GrimoirePageStyle {
   private GrimoirePageStyle(){}
   public static String ellipsis(Font font,String text,int width){
      int available=Math.max(1,width);if(font.width(text)<=available)return text;
      return available<font.width("...")?font.plainSubstrByWidth(text,available):font.plainSubstrByWidth(text,available-font.width("..."))+"...";
   }
   public static void centered(GuiGraphics g,Font font,String text,int center,int y,int color){g.drawString(font,text,center-font.width(text)/2,y,color,false);}
   public static void centered(GuiGraphics g,Font font,Component text,int center,int y,int color){g.drawString(font,text,center-font.width(text)/2,y,color,false);}
   public static void centered(GuiGraphics g,Font font,net.minecraft.util.FormattedCharSequence text,int center,int y,int color){g.drawString(font,text,center-font.width(text)/2,y,color,false);}
   public static void row(GuiGraphics g,int x,int y,int w,int h,boolean selected,boolean hover,int accent){
      g.fill(x,y,x+w,y+h,selected?0xFFB28B61:hover?0xFFC2A46D:0xFFD1BE94);
      g.fillGradient(x+1,y+1,x+w-1,y+h-1,selected?0xFF713A70:hover?0xFFF1E2BD:0xFFE8D7AE,selected?0xFF5A2C58:hover?0xFFE5CEA1:0xFFE0CAA1);
      g.fill(x,y,x+3,y+h,selected?0xFFFFD86A:accent);
   }
   public static void control(GuiGraphics g,int x,int y,int w,int h,boolean selected,boolean hover,boolean enabled){
      g.fill(x,y,x+w,y+h,selected?0xFFE0BC72:enabled?0xFFB79558:0xFFB4A487);
      g.fill(x+1,y+1,x+w-1,y+h-1,selected?0xFF713A70:!enabled?0xFFDBCEAD:hover?0xFF774270:0xFF573052);
      if(selected||enabled&&hover)g.fill(x+3,y+h-3,x+w-3,y+h-2,0xFFFFD86A);
   }
   public static void panel(GuiGraphics g,int x,int y,int w,int h){
      g.fill(x,y,x+w,y+h,0xFFCAB388);g.fillGradient(x+1,y+1,x+w-1,y+h-1,0xFFF5E9CC,0xFFEADBB9);
   }
   /** Shared paper and page edges for the Archive, Index and deeper reading pages. */
   public static void leaf(GuiGraphics g,int x,int y,int w,int h,boolean bindingOnLeft){
      if(w<8||h<8)return;
      g.fill(x,y,x+w,y+h,0xFFEEE1BE);
      g.fillGradient(x+2,y+2,x+w-2,y+h-2,0xFFF5E9CC,0xFFE9DAB4);
      int outer=bindingOnLeft?x+w-4:x+3;
      g.fill(outer,y+5,outer+1,y+h-5,0xFFCAB585);
      int fold=bindingOnLeft?x:x+w-6;
      for(int i=0;i<5;i++){int shade=switch(bindingOnLeft?i:4-i){case 0->0x554F3528;case 1->0x334F3528;case 2->0x224F3528;case 3->0x114F3528;default->0x084F3528;};g.fill(fold+i,y+1,fold+i+1,y+h-1,shade);}
      g.fill(x+5,y+h-3,x+w-5,y+h-2,0xFFCAB585);
      g.fill(x+6,y+2,x+w-6,y+3,0x55FFFFFF);
   }
   public static void binding(GuiGraphics g,int x,int y,int w,int h){
      if(w<4||h<8)return;
      g.fill(x,y,x+w,y+h,BookCoverTheme.palette().header());
      g.fill(x,y+3,x+1,y+h-3,0xFFB88B3E);g.fill(x+w-1,y+3,x+w,y+h-3,0xFFB88B3E);
      for(int top=y+8;top<y+h-8;top+=12)g.fill(x+w/2-1,top,x+w/2+1,top+5,BookCoverTheme.palette().ribbon());
   }
   public static void codexFrame(GuiGraphics g,Font font,int x,int y,String workspace){
      // Reuse the Index's binding, gold keyline, parchment, and ornament artwork.
      g.fill(x - 8, y - 32, x + 392 + 8, y + 286 + 8, 0xEE090712);
      g.fill(x - 6, y - 30, x + 392 + 6, y + 286 + 6, 0xFF3A2250);
      g.fill(x - 5, y - 29, x + 392 + 5, y + 286 + 5, BookCoverTheme.palette().border());
      g.fill(x - 3, y - 27, x + 392 + 3, y + 286 + 3, 0xFF111426);
      g.fill(x - 2, y - 26, x + 392 + 2, y - 3, BookCoverTheme.palette().header());
      g.fill(x - 2, y - 3, x + 392 + 2, y - 2, BookCoverTheme.palette().border());
      g.drawString(font, "MASTER GRIMOIRE", x + 9, y - 18, 0xFFFFD86A, false);
      g.drawString(font, workspace, x + 392 - 9 - font.width(workspace), y - 18, 0xFFBDA8D8, false);
      g.pose().pushPose();
      g.pose().translate(x + 130, y - 25, 0);
      g.pose().scale(0.12f, 0.09f, 1f);
      g.blit(new net.minecraft.resources.ResourceLocation("school_equipment_complements","textures/gui/master_grimoire_ornaments.png"), 0, 0, 82, 1080, 1100, 170, 1280, 1280);
      g.pose().popPose();
      GrimoirePageStyle.leaf(g,x,y,193,286,false);
      GrimoirePageStyle.leaf(g,x+199,y,392-199,286,true);
      GrimoirePageStyle.binding(g,x+193,y,6,286);
      g.fill(x + 8, y + 10, x + 186, y + 32, 0xFFD2B579);
      g.fill(x + 207, y + 10, x + 384, y + 32, 0xFFD2B579);
      g.fill(x+17,y+37,x+185,y+38,0x55CAB585);
      g.fill(x+211,y+37,x+379,y+38,0x55CAB585);
      BookAdornmentTheme.ribbon(g,x+392-5,y+35);
   }
   public static void heading(GuiGraphics g,Font font,String title,int x,int y,int w){
      var active=net.minecraft.client.Minecraft.getInstance().screen;
      String section=active instanceof GrimoireBookScreen page?page.chapterLabel():"GRIMOIRE";
      int reserved=active instanceof GrimoireBookScreen page?page.headingReserve():116;
      var icon=switch(section){case "BUILD PLANNING"->net.minecraft.world.item.Items.WRITABLE_BOOK;case "ARCANE STORAGE"->net.minecraft.world.item.Items.ENDER_CHEST;case "SPELL NOTEBOOK"->net.minecraft.world.item.Items.WRITABLE_BOOK;case "SHARED LIBRARY"->net.minecraft.world.item.Items.BOOKSHELF;case "RELIC APPRAISAL"->net.minecraft.world.item.Items.AMETHYST_SHARD;case "RESTORATION"->net.minecraft.world.item.Items.ANVIL;case "SHOWCASE"->net.minecraft.world.item.Items.ITEM_FRAME;case "TROPHIES & TITLES"->net.minecraft.world.item.Items.GOLDEN_HELMET;case "EXPEDITIONS"->net.minecraft.world.item.Items.COMPASS;case "DISCOVERY"->net.minecraft.world.item.Items.COMPASS;case "PRACTICE"->net.minecraft.world.item.Items.BLAZE_ROD;case "BOOK MARKET"->net.minecraft.world.item.Items.EMERALD;case "COLLECTIONS"->net.minecraft.world.item.Items.BOOKSHELF;default->net.minecraft.world.item.Items.BOOK;};
      g.fill(x+12,y+8,x+32,y+28,0xFF4B3156);g.renderItem(new net.minecraft.world.item.ItemStack(icon),x+14,y+10);
      int available=Math.max(0,w-reserved-38);
      if(active instanceof GrimoireBookScreen page)available=Math.min(available,com.blueeyespark.schoolequipment.research.BookVisualRules.headerWidth(w,page.headerControlLeft(x,y,w)));
      if(available<8)return;
      g.drawString(font,ellipsis(font,"GRIMOIRE / "+section,available),x+38,y+6,0xFFBBA3CB,false);
      g.drawString(font,ellipsis(font,title,available),x+38,y+20,0xFFFFD86A,false);
   }
   public static void reportLine(GuiGraphics g,Font font,net.minecraft.util.FormattedCharSequence line,int x,int y){
      var plain=new StringBuilder();line.accept((index,style,codePoint)->{plain.appendCodePoint(codePoint);return true;});String text=plain.toString();
      boolean heading=text.length()>2&&text.length()<=52&&text.codePoints().anyMatch(Character::isLetter)&&text.equals(text.toUpperCase(java.util.Locale.ROOT))&&!text.contains(":");
      g.drawString(font,line,x,y,heading?0xFF743568:0xFF3B2118,false);
      if(heading)g.fill(x,y+9,x+Math.min(72,font.width(line)),y+10,0xFFD1BE94);
   }
   /** Footer copy remains compact; the entire message is available on hover. */
   public static void status(GuiGraphics g,Font font,String text,int x,int y,int width,int color){
      String visible=ellipsis(font,text,width);g.drawString(font,visible,x,y,color,false);
      if(!visible.equals(text)&&net.minecraft.client.Minecraft.getInstance().screen instanceof GrimoireBookScreen page&&page.visualHover(x,y-2,width,13))page.deferVisualTooltip(font.split(Component.literal(text),Math.max(40,Math.min(330,g.guiWidth()-24))));
   }
   public record Fact(String label,String value){}
   /** Render wrapped copy inside a fixed rectangle, with visible truncation on the last line. */
   public static void wrapped(GuiGraphics g,Font font,String text,int x,int y,int width,int height,int color){
      if(width<8||height<9)return;var lines=font.split(Component.literal(text),width);int count=Math.min(lines.size(),com.blueeyespark.schoolequipment.research.BookVisualRules.lines(height));
      if(count<lines.size()&&net.minecraft.client.Minecraft.getInstance().screen instanceof GrimoireBookScreen page&&page.visualHover(x,y,width,height))page.deferVisualTooltip(font.split(Component.literal(text),210));
      for(int i=0;i<count;i++){
         if(i==count-1&&count<lines.size()){
            var plain=new StringBuilder();lines.get(i).accept((index,style,code)->{plain.appendCodePoint(code);return true;});
            g.drawString(font,ellipsis(font,plain+"...",width),x,y+i*11,color,false);
         }else g.drawString(font,lines.get(i),x,y+i*11,color,false);
      }
   }
   public static void dossier(GuiGraphics g,Font font,int x,int y,int w,int h,net.minecraft.world.item.Item icon,String title,java.util.List<Fact> facts,int complete,int target,String next){
      if(w<48||h<44)return;panel(g,x,y,w,h);g.renderItem(new net.minecraft.world.item.ItemStack(icon),x+10,y+10);
      g.drawString(font,ellipsis(font,title,w-44),x+34,y+14,0xFF64305F,false);g.fill(x+10,y+33,x+w-10,y+34,0xFFD1BE94);
      int count=Math.min(facts.size(),com.blueeyespark.schoolequipment.research.BookVisualRules.dossierFacts(h));
      for(int i=0;i<count;i++){var fact=facts.get(i);int top=y+43+i*33;
         g.fill(x+6,top-3,x+w-6,top+26,0x55D6C299);
         g.drawString(font,ellipsis(font,fact.label(),w-20),x+10,top,0xFF743568,false);g.drawString(font,ellipsis(font,fact.value(),w-20),x+10,top+13,0xFF3B2118,false);
         if((font.width(fact.label())>w-20||font.width(fact.value())>w-20)&&net.minecraft.client.Minecraft.getInstance().screen instanceof GrimoireBookScreen page&&page.visualHover(x+6,top-3,w-12,29))page.deferVisualTooltip(font.split(Component.literal(fact.label()+"\n"+fact.value()),240));
      }
      int bottom=y+43+count*33;
      if(target>0&&bottom+4<=y+h-12){g.fill(x+10,bottom,x+w-10,bottom+4,0xFFD5C4A1);g.fill(x+10,bottom,x+10+(int)((long)(w-20)*Math.max(0,Math.min(target,complete))/target),bottom+4,0xFF977096);bottom+=15;}
      wrapped(g,font,next,x+10,bottom,w-20,y+h-8-bottom,0xFF71533A);
   }
   public static void readingPosition(GuiGraphics g,Font font,int x,int y,int width,int count,int offset,int rows){
      String label=count==0?"No report lines":(offset+1)+"-"+Math.min(count,offset+rows)+" / "+count+" lines";
      g.drawString(font,ellipsis(font,label,width),x,y,0xFF71533A,false);
   }
   public static void itemIcon(GuiGraphics g,net.minecraft.resources.ResourceLocation id,int x,int y){
      g.fill(x-2,y-2,x+18,y+18,0xFFC5B185);
      var registry=net.minecraft.core.registries.BuiltInRegistries.ITEM;
      if(registry.containsKey(id))g.renderItem(new net.minecraft.world.item.ItemStack(registry.get(id)),x,y);
   }
   public static int pageWidth(int screen,int maximum){return Math.max(80,Math.min(maximum,screen-(screen>=400?40:16)));}
   public static void frame(GuiGraphics g,int x,int y,int w,int h){
      g.fill(x-5,y-5,x+w+5,y+h+5,0xB0000000);
      g.fill(x-3,y-3,x+w+3,y+h+3,0xFF191426);
      g.fill(x-2,y-2,x+w+2,y+h+2,BookCoverTheme.palette().border());
      g.fill(x,y,x+w,y+h,0xFFEEE1BE);
      leaf(g,x+5,y+36,w-10,h-41,true);
      g.fill(x,y,x+w,y+35,BookCoverTheme.palette().header());
      g.fill(x,y+34,x+w,y+36,BookCoverTheme.palette().border());
      binding(g,x,y+36,5,h-41);
      if(h>=160){BookAdornmentTheme.ribbon(g,x+w-11,y+38);g.fill(x+14,y+h-22,x+w-14,y+h-21,0xFFD6C299);}
   }
   public static void button(GuiGraphics g,Font font,Button b,boolean selected){
      int x=b.getX(),y=b.getY(),w=b.getWidth(),h=b.getHeight();boolean hover=b.isHoveredOrFocused();
      control(g,x,y,w,h,selected,hover,b.active);
      String full=b.getMessage().getString(),label=ellipsis(font,full,w-10);
      g.drawString(font,label,x+(w-font.width(label))/2,y+(h-8)/2,b.active||selected?0xFFFFE9B4:0xFF77664D,false);
      if(hover&&!full.equals(label)&&b.getTooltip()==null){
         var lines=font.split(Component.literal(full),Math.max(40,Math.min(260,g.guiWidth()-24)));
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof GrimoireBookScreen page)page.deferVisualTooltip(lines);else g.renderTooltip(font,lines,x+w/2,y+h);
      }
   }
   public static void empty(GuiGraphics g,Font font,int x,int y,int w,int h,String title,String instruction){
      if(w<40||h<26)return;
      var lines=font.split(Component.literal(instruction),Math.max(1,w-20));h=Math.min(h,Math.max(38,32+lines.size()*11));
      g.fill(x,y,x+w,y+h,0xFFE4D4AD);g.fill(x,y,x+3,y+h,0xFF977096);
      g.drawString(font,ellipsis(font,title,w-20),x+10,y+9,0xFF64305F,false);
      wrapped(g,font,instruction,x+10,y+24,w-20,h-31,0xFF71533A);
   }
}
