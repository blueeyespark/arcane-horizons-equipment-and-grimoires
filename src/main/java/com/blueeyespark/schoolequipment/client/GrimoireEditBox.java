package com.blueeyespark.schoolequipment.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** Retains vanilla editing, selection and narration; hints use bounded, shadow-free book text. */
public final class GrimoireEditBox extends EditBox {
   private final Font bookFont;private final boolean clearable;private Component bookHint;private boolean bookBordered=true;
   public GrimoireEditBox(Font font,int x,int y,int width,int height,Component narration){this(font,x,y,width,height,narration,true);}
   public GrimoireEditBox(Font font,int x,int y,int width,int height,Component narration,boolean allowClear){super(font,x,y,width,height,narration);bookFont=font;String name=narration.getString().toLowerCase(java.util.Locale.ROOT);clearable=allowClear&&(name.contains("search")||name.contains("filter"));}
   @Override public void setHint(Component hint){bookHint=hint;super.setHint(null);}
   @Override public void setBordered(boolean bordered){bookBordered=bordered;super.setBordered(bordered);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!visible||!active){setFocused(false);return false;}return super.keyPressed(key,scan,modifiers);}
   @Override public boolean charTyped(char character,int modifiers){if(!visible||!active){setFocused(false);return false;}return super.charTyped(character,modifiers);}
   @Override public int getInnerWidth(){return Math.max(1,super.getInnerWidth()-(clearable?14:0));}
   @Override public boolean mouseClicked(double mx,double my,int button){
      if(clearable&&visible&&active&&button==0&&!getValue().isEmpty()&&mx>=getX()+getWidth()-14&&mx<getX()+getWidth()&&my>=getY()&&my<getY()+getHeight()){
         setValue("");setFocused(true);return true;
      }return super.mouseClicked(mx,my,button);
   }
   @Override public void renderWidget(GuiGraphics g,int mx,int my,float tick){
      // Keep vanilla cursor/selection/editing logic, replacing only its shadowed draw calls.
      var clean=new GuiGraphics(net.minecraft.client.Minecraft.getInstance(),g.bufferSource()){
         @Override public int guiWidth(){return g.guiWidth();}
         @Override public int guiHeight(){return g.guiHeight();}
         @Override public int drawString(Font font,net.minecraft.util.FormattedCharSequence text,int x,int y,int color){return g.drawString(font,text,x,y,color,false);}
         @Override public int drawString(Font font,String text,int x,int y,int color){return g.drawString(font,text,x,y,color,false);}
      };
      clean.pose().mulPoseMatrix(g.pose().last().pose());super.renderWidget(clean,mx,my,tick);
      if(clearable&&visible&&!getValue().isEmpty()){
         boolean hover=mx>=getX()+getWidth()-14&&mx<getX()+getWidth()&&my>=getY()&&my<getY()+getHeight();
         if(hover&&active)g.fill(getX()+getWidth()-14,getY(),getX()+getWidth(),getY()+getHeight(),0x33B99155);
         g.drawString(bookFont,"x",getX()+getWidth()-10,getY()+(bookBordered?(getHeight()-8)/2:0),active?0xFF743568:0xFF9D8E72,false);
         if(hover&&net.minecraft.client.Minecraft.getInstance().screen instanceof GrimoireBookScreen page)page.deferVisualTooltip(bookFont.split(Component.literal("Clear this field"),168));
      }
      if(!visible||!getValue().isEmpty()||isFocused()||bookHint==null)return;
      int pad=bookBordered?4:0,space=getInnerWidth();
      String hint=GrimoirePageStyle.ellipsis(bookFont,bookHint.getString(),space);
      g.drawString(bookFont,hint,getX()+pad,getY()+(bookBordered?(getHeight()-8)/2:0),active?0xFF8C7859:0xFF9D8E72,false);
   }
}
