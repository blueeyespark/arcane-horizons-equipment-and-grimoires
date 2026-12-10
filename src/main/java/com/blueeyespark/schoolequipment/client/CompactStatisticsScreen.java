package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Live totals on the left, individually reachable practice records on the right. */
public final class CompactStatisticsScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private int summaryPage,practicePage,revision=-1;
   private List<FormattedCharSequence> summary=List.of();
   private List<MasterGrimoireScreen.IndexPracticeRow> practice=List.of();
   private Button previous,next,summaryPrevious,summaryNext;
   public CompactStatisticsScreen(MasterGrimoireScreen owner,Screen parent,UUID book){super(Component.literal("Statistics"));this.owner=owner;this.parent=parent;this.book=book;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   @Override protected void initPage(){
      beginBook();revision=GrimoireData.revision(owner.indexBookStack());summary=font.split(Component.literal(owner.indexStatisticsText()),168);practice=owner.indexPracticeRows();
      summaryPage=CompactLeafLayout.page(summaryPage,summary.size(),16);practicePage=CompactLeafLayout.page(practicePage,practice.size(),4);
      bookButton("CONTENTS",17,231,168,this::onClose);
      summaryPrevious=bookButton("<",17,255,22,()->{summaryPage=CompactLeafLayout.page(summaryPage-1,summary.size(),16);});
      summaryNext=bookButton(">",163,255,22,()->{summaryPage=CompactLeafLayout.page(summaryPage+1,summary.size(),16);});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=practicePage*4;i<CompactLeafLayout.end(practicePage,practice.size(),4);i++){
         var row=practice.get(i);var rect=CompactLeafLayout.catalogRow(i-practicePage*4);
         addRenderableWidget(new Button(Button.builder(Component.literal(owner.indexSpellName(row.spell())),b->owner.openArchiveSpellFromIndex(row.school(),row.spell(),this)).bounds(bookX+rect.x(),bookY+rect.y(),rect.width(),rect.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();if(isHoveredOrFocused())g.fill(x,y,x+168,y+36,0x33B99155);owner.indexSpellIcon(g,row.spell(),x+2,y+8,16);g.drawString(font,GrimoirePageStyle.ellipsis(font,owner.indexSpellName(row.spell()),140),x+24,y+5,0xFF3B2118,false);g.drawString(font,row.casts()+" verified casts",x+24,y+19,0xFF743568,false);g.fill(x+24,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(owner.indexSpellName(row.spell())+"\n"+row.school()+"\nOpen this inscription in Archive"),210));}
         });
      }
   }
   private void turn(int delta){practicePage=CompactLeafLayout.page(practicePage+delta,practice.size(),4);rebuildWidgets();}
   @Override public void tick(){super.tick();if(GrimoireData.revision(owner.indexBookStack())!=revision)rebuildWidgets();}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,practicePage,CompactLeafLayout.pages(practice.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||my<bookY+40||my>=bookY+230)return false;if(mx>=bookX+211&&mx<bookX+379){turn(delta<0?1:-1);return true;}if(mx>=bookX+17&&mx<bookX+185){summaryPage=CompactLeafLayout.page(summaryPage+(delta<0?1:-1),summary.size(),16);return true;}return false;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Statistics","Spell practice");int start=summaryPage*16,end=Math.min(summary.size(),start+16);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,summary.get(i),bookX+17,bookY+45+(i-start)*11);
      copy(g,"Most practiced first",211,45,11,0xFF743568);if(practice.isEmpty())copy(g,"No recorded inscriptions yet. Verified casts appear here as you practise.",211,79,110,0xFF71533A);
      summaryPrevious.active=summaryPage>0;summaryNext.active=end<summary.size();previous.active=practicePage>0;next.active=(practicePage+1)*4<practice.size();
      GrimoirePageStyle.centered(g,font,(summaryPage+1)+" / "+CompactLeafLayout.pages(summary.size(),16),bookX+101,bookY+261,0xFF71533A);pageNumber(g,practicePage,practice.size(),4);super.renderPage(g,mx,my,tick);
   }
}
