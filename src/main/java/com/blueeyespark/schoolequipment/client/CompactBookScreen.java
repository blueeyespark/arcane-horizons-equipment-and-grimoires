package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.research.BookViewport;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Common Archive-sized furniture for deeper Index pages. Slots and gameplay remain in their own screens. */
public abstract class CompactBookScreen extends GrimoireBookScreen {
   protected int bookX,bookY;
   protected CompactBookScreen(Component title){super(title);}
   @Override protected BookViewport pageViewport(int width,int height){return BookViewport.codex(width,height);}
   protected void beginBook(){bookX=Math.round(width/2f-196);bookY=Math.round(height/2f-131);}
   protected Button bookButton(String label,int x,int y,int width,Runnable action){
      return bookTab(label,x,y,width,()->false,action);
   }
   protected Button bookTab(String label,int x,int y,int width,java.util.function.BooleanSupplier selected,Runnable action){
      Button control=addRenderableWidget(new Button(Button.builder(Component.literal(label),b->action.run()).bounds(bookX+x,bookY+y,width,19)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){GrimoirePageStyle.button(g,font,this,selected.getAsBoolean());}
      });
      String hint=switch(label){case "<","PREV"->"Previous page";case ">","NEXT"->"Next page";case "RETURN"->"Return to the previous section (Escape)";default->null;};
      if(hint!=null)control.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(hint)));
      return control;
   }
   protected void bookFrame(GuiGraphics g,String left,String right){
      renderBackground(g);GrimoirePageStyle.codexFrame(g,font,bookX,bookY,"INDEX / F1 HELP");
      GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,left,164),bookX+97,bookY+17,0xFF4B294E);
      GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,right,164),bookX+295,bookY+17,0xFF4B294E);
      if(visualHover(bookX+8,bookY+10,178,22)&&font.width(left)>164)deferVisualTooltip(font.split(Component.literal(left),210));
      if(visualHover(bookX+207,bookY+10,177,22)&&font.width(right)>164)deferVisualTooltip(font.split(Component.literal(right),210));
   }
   protected void copy(GuiGraphics g,String text,int x,int y,int height,int color){GrimoirePageStyle.wrapped(g,font,text,bookX+x,bookY+y,168,height,color);}
   protected void rule(GuiGraphics g,int x,int y){g.fill(bookX+x,bookY+y,bookX+x+168,bookY+y+1,0xFFCAB585);}
   protected void pageNumber(GuiGraphics g,int page,int count,int rows){GrimoirePageStyle.centered(g,font,(page+1)+" / "+com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(count,rows),bookX+295,bookY+261,0xFF71533A);}
   protected boolean turnKey(int key,java.util.function.IntConsumer turn,int page,int pages){
      // Arrow keys belong to the caret while editing a plan name, search or note.
      if(getFocused() instanceof net.minecraft.client.gui.components.EditBox edit&&edit.isFocused())return false;
      int delta=switch(key){case 263,266->-1;case 262,267->1;case 268->-page;case 269->pages-1-page;default->0;};
      if(key==263||key==262||key>=266&&key<=269){turn.accept(delta);return true;}return false;
   }
}
