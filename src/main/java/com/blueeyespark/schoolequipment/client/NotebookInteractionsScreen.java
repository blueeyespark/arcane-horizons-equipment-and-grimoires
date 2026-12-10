package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.NotebookInteractions;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A read-only native interaction briefing. Atlas retains authority over discovery and effects. */
public final class NotebookInteractionsScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId;private NotebookInteractions.Report report;private EditBox search;private Button previous,next,refresh;
   private int cooldown,pending,page;private boolean received;
   private List<FormattedCharSequence> lines=List.of();private String status="Reading your native interaction history...";
   public NotebookInteractionsScreen(Screen parent,UUID bookId){super(Component.literal("Native Reactions"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(NotebookInteractionsSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;received=true;report=packet.report();page=0;status=report.available()?"Atlas discovery history and current definitions. Casting sequences are separate.":"Native integration unavailable. Your Notebook sequences are unchanged.";wrap();
   }
   private void request(){
      if(pending>0||cooldown>0)return;cooldown=20;requestId=UUID.randomUUID();pending=60;report=null;page=0;status="Reading Atlas discovery records and active definitions...";wrap();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestNotebookInteractionsPacket(bookId,requestId));
   }
   private void wrap(){
      if(font==null)return;String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);List<FormattedCharSequence> wrapped=new ArrayList<>();
      List<String> source=report==null?List.of(status,"No native reaction history is confirmed."):report.lines();
      List<String> visible=new ArrayList<>();
      if(query.isEmpty())visible.addAll(source);
      else{
         // Keep a matching reaction's heading, school groups and effects together.
         int first=0;while(first<source.size()&&!source.get(first).startsWith("REACTION | "))first++;
         if(first==source.size()){for(String line:source)if(line.toLowerCase(Locale.ROOT).contains(query))visible.add(line);}
         else for(int start=first;start<source.size();){
            int end=start+1;while(end<source.size()&&!source.get(end).startsWith("REACTION | "))end++;
            var block=source.subList(start,end);
            if(block.stream().anyMatch(line->line.toLowerCase(Locale.ROOT).contains(query))){
               if(visible.isEmpty())visible.addAll(source.subList(0,first));visible.addAll(block);
            }start=end;
         }
      }
      for(String line:visible)wrapped.addAll(font.split(Component.literal(line.isEmpty()?" ":line),168));
      if(wrapped.isEmpty())wrapped.addAll(font.split(Component.literal("No report lines match this filter."),168));lines=List.copyOf(wrapped);
   }
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;report=null;status="Response not received. REFRESH to retry; late replies are ignored.";wrap();}}
   @Override public void onClose(){requestId=null;pending=0;report=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();
      search=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Filter native reactions")));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Reaction, school, effect..."));search.setValue(query);search.setResponder(value->{page=0;wrap();});
      refresh=bookButton("REFRESH REACTIONS",17,231,168,this::request);bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));wrap();if(!received&&pending==0)request();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}
      if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),18)))return true;
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Native Reactions","Discovery record");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);
      copy(g,"Discovered interactions",17,90,22,0xFF743568);
      copy(g,"Read Atlas-owned discoveries and current effect rules. Filter by reaction, school or effect. Notebook sequences remain separate observations.",17,121,77,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF71533A);
      page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,lines.size(),18);int start=page*18,end=Math.min(lines.size(),start+18);
      for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      previous.active=page>0;next.active=end<lines.size();refresh.active=pending==0&&cooldown==0;pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
