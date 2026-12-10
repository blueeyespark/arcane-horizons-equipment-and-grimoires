package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Four ledger catalogues on real leaves; complete evidence opens as numbered reports. */
public final class CompactRelicLedgerScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private int mode,page,revision=-1;private Object observed;private boolean requested;
   private List<MasterGrimoireScreen.IndexLedgerRow> rows=List.of();private Button previous,next;
   public CompactRelicLedgerScreen(MasterGrimoireScreen owner,Screen parent,UUID book){super(Component.literal("Relic Ledger"));this.owner=owner;this.parent=parent;this.book=book;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   @Override public void onClose(){minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,rows.size(),4);rebuildWidgets();}
   private void select(int target){mode=target;page=0;if(mode==3)refresh();rebuildWidgets();}
   private void refresh(){if(mode==3)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestCompatibilitySnapshotPacket(book));else rebuildWidgets();}
   @Override protected void initPage(){
      beginBook();revision=com.blueeyespark.schoolequipment.grimoire.GrimoireData.revision(owner.indexBookStack());observed=ClientCompatibilitySync.snapshot(book);
      if(!requested){requested=true;if(mode==3)refresh();}rows=owner.indexLedgerRows(mode);page=CompactLeafLayout.page(page,rows.size(),4);
      String[] labels={"CATALOG","ORBS","ADDONS","CONFLICTS"};for(int i=0;i<4;i++){int target=i;bookTab(labels[i],17,45+i*25,168,()->mode==target,()->select(target));}
      bookButton("WORN RELICS",17,150,168,()->minecraft.setScreen(new GrimoireReadingScreen(this,"Worn Relics",owner.indexWornRelicReport())));
      bookButton("APPRAISE",17,175,168,()->minecraft.setScreen(new OwnedAppraisalScreen(this,book)));
      bookButton("RESTORE",17,200,168,()->minecraft.setScreen(new ArtifactRestorationScreen(this,book)));
      bookButton("REFRESH",17,231,168,this::refresh);bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=page*4;i<CompactLeafLayout.end(page,rows.size(),4);i++){
         var row=rows.get(i);var box=CompactLeafLayout.catalogRow(i-page*4);boolean action=!row.action().isEmpty();
         addRenderableWidget(new Button(Button.builder(Component.literal(row.title()+". Read report"),b->minecraft.setScreen(new GrimoireReadingScreen(this,row.title(),row.report()))).bounds(bookX+box.x(),bookY+box.y(),168,action?17:36)){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){int x=getX(),y=getY();if(isHoveredOrFocused())g.fill(x,y,x+168,y+height,0x33B99155);GrimoirePageStyle.itemIcon(g,row.icon(),x+1,y);g.drawString(font,GrimoirePageStyle.ellipsis(font,row.title(),146),x+22,y+3,0xFF3B2118,false);if(!action)g.drawString(font,GrimoirePageStyle.ellipsis(font,row.summary(),164),x+2,y+20,0xFF71533A,false);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(row.title()+"\n"+row.summary()+"\nRead full report"),210));}
         });
         if(action)bookButton(row.action(),211,box.y()+18,168,()->owner.openIndexLedgerAction(row,this));
      }
   }
   @Override public void tick(){super.tick();if(revision!=com.blueeyespark.schoolequipment.grimoire.GrimoireData.revision(owner.indexBookStack())||observed!=ClientCompatibilitySync.snapshot(book))rebuildWidgets();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(rows.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+45||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Relic Ledger",new String[]{"Source volumes","Upgrade orbs","Addon coverage","Interactions"}[mode]);
      copy(g,rows.size()+" entries. Select a title to read its full report.",211,45,22,0xFF743568);
      if(rows.isEmpty())copy(g,owner.indexLedgerSummary(mode),211,82,143,0xFF71533A);
      if(visualHover(bookX+17,bookY+10,168,24))deferVisualTooltip(font.split(Component.literal(owner.indexLedgerSummary(mode)),210));
      previous.active=page>0;next.active=(page+1)*4<rows.size();pageNumber(g,page,rows.size(),4);super.renderPage(g,mx,my,tick);
   }
}
