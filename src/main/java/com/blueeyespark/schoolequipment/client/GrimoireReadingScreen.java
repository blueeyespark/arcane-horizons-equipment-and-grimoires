package com.blueeyespark.schoolequipment.client;

import java.util.*;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Frozen reports become numbered facing pages; every line remains reachable. */
public final class GrimoireReadingScreen extends CompactBookScreen {
   private final Screen parent;private final String text;private int page;
   private List<FormattedCharSequence> lines=List.of();private Button previous,next;
   private static final int ROWS=CompactLeafLayout.REPORT_ROWS*2;
   public GrimoireReadingScreen(Screen parent,String title,String text){super(Component.literal(title));this.parent=parent;this.text=text;}
   @Override public Screen unlockParent(){return parent;}
   @Override protected void initPage(){
      beginBook();lines=font.split(Component.literal(text),CompactLeafLayout.TEXT_WIDTH);page=CompactLeafLayout.page(page,lines.size(),ROWS);
      bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
   }
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,lines.size(),ROWS);}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(lines.size(),ROWS)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX||mx>=bookX+392||my<bookY+35||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,getTitle().getString(),"Recorded details");
      int start=CompactLeafLayout.start(page,lines.size(),ROWS),end=CompactLeafLayout.end(page,lines.size(),ROWS);
      for(int i=start;i<end;i++){int n=i-start;GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+CompactLeafLayout.reportX(n),bookY+CompactLeafLayout.reportY(n));}
      if(lines.isEmpty())copy(g,"No recorded details yet.",17,45,44,0xFF71533A);
      previous.active=page>0;next.active=page+1<CompactLeafLayout.pages(lines.size(),ROWS);pageNumber(g,page,lines.size(),ROWS);
      super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+8,bookY+10,178,22))deferVisualTooltip(font.split(getTitle(),210));
   }
}
