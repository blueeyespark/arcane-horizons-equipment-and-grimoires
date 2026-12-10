package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A read-only briefing. Crafting and the native recipe UI remain authoritative. */
public final class PlanMaterialsScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId,planId;private final int revision;
   private UUID requestId;private PlanMaterials.Report report;private EditBox search;private Button previous,next,refresh;
   private int pending,page;private boolean received;
   private List<FormattedCharSequence> lines=List.of();private String status="Loading a shared material preview...";
   public PlanMaterialsScreen(Screen parent,UUID bookId,UUID planId,int revision){super(Component.literal("Plan Materials"));this.parent=parent;this.bookId=bookId;this.planId=planId;this.revision=revision;}
   public void applySnapshot(PlanMaterialsSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId,planId,revision))return;
      requestId=null;pending=0;received=true;report=packet.report();page=0;status=report.available()?"Snapshot only. Native crafting unverified; refresh after inventory changes.":"Materials unavailable. Return and refresh the plan if its revision changed.";wrap();
   }
   private void request(){
      if(pending>0)return;requestId=UUID.randomUUID();pending=60;report=null;page=0;status="Inspecting current saved targets, inventory and registered recipes...";wrap();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestPlanMaterialsPacket(bookId,requestId,planId,revision));
   }
   private void wrap(){
      if(font==null)return;String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);List<FormattedCharSequence> wrapped=new ArrayList<>();
      for(String line:report==null?List.of(status,"No current material counts are confirmed."):report.lines())if(query.isEmpty()||line.toLowerCase(Locale.ROOT).contains(query))wrapped.addAll(font.split(Component.literal(line.isEmpty()?" ":line),168));
      if(wrapped.isEmpty())wrapped.addAll(font.split(Component.literal("No report lines match this filter."),168));lines=List.copyOf(wrapped);
   }
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;report=null;status="Response not received. REFRESH to retry; late replies are ignored.";wrap();}}
   @Override public void onClose(){requestId=null;pending=0;report=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();
      search=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Filter report")));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Filter report..."));search.setValue(query);search.setResponder(value->{page=0;wrap();});
      bookButton("RETURN",17,255,76,this::onClose);refresh=bookButton("REFRESH REPORT",17,231,168,this::request);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));wrap();if(!received&&pending==0)request();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Plan Materials","Confirmed report");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);copy(g,"Review current saved targets, inventory and registered recipe ingredients. This preview does not craft items.",17,95,99,0xFF71533A);GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF743568);
      page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,lines.size(),18);int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      previous.active=page>0;next.active=end<lines.size();refresh.active=pending==0;pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
