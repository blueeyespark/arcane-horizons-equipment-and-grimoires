package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Read-only, sectioned server briefing. Reading state never changes plan or equipment state. */
public final class BuildOverviewScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId,planId;private final int revision;
   private final BookReportReading reading=new BookReportReading(0);
   private final List<Button> tabs=new ArrayList<>();
   private BuildPlanOverview.Mode mode=BuildPlanOverview.Mode.OWNED_UNIQUE;
   private Button scenario,gear,previous,next,refresh;private UUID requestId;private BuildPlanOverview.Report report;private EditBox search;
   private int pending,cooldown,offset;private boolean received;
   private List<FormattedCharSequence> lines=List.of();private String status="Loading a combined build preview...";
   public BuildOverviewScreen(Screen parent,UUID bookId,UUID planId,int revision){super(Component.literal("Build Preview"));this.parent=parent;this.bookId=bookId;this.planId=planId;this.revision=revision;}
   public void applySnapshot(BuildOverviewSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId,planId,revision)||packet.report().mode()!=mode)return;
      requestId=null;pending=0;received=true;report=packet.report();status=report.available()?"Read-only preview. Each tab remembers its filter and reading position; refresh after gear changes.":"Preview unavailable. Review the report, or return and refresh the saved plan.";wrap();
   }
   private void position(int value){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(Math.max(0,value)/18,lines.size(),18)*18;reading.offset(offset);}
   private void select(int section){reading.select(section);search.setValue(reading.query());wrap();}
   private void request(){
      if(pending>0||cooldown>0)return;requestId=UUID.randomUUID();pending=60;cooldown=20;report=null;received=false;offset=0;status="Inspecting current saved targets, inventory and equipment modifiers...";wrap();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestBuildOverviewPacket(bookId,requestId,planId,revision,mode));
   }
   private void wrap(){
      if(font==null)return;String query=reading.query().strip().toLowerCase(Locale.ROOT);List<FormattedCharSequence> wrapped=new ArrayList<>();
      var source=report==null?List.of(status,"No current build totals are confirmed."):BookReportSections.build(report,BookReportSections.Build.values()[reading.section()]);
      for(String line:source)if(query.isEmpty()||line.toLowerCase(Locale.ROOT).contains(query)){
         wrapped.addAll(font.split(Component.literal(line.isEmpty()?" ":line),168));wrapped.add(FormattedCharSequence.EMPTY);
      }
      lines=List.copyOf(wrapped);if(received&&pending==0){position(reading.offset());}else offset=0;
   }
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;report=null;received=false;status="Response not received. REFRESH to retry; late replies are ignored.";wrap();}}
   @Override public void onClose(){requestId=null;pending=0;report=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){position(offset+delta*18);}
   @Override protected void initPage(){
      beginBook();String[] labels={"SUMMARY","ATTRIBUTES","CONDITIONS","TARGETS","ALL"};tabs.clear();
      for(int i=0;i<labels.length;i++){int section=i;tabs.add(bookTab(labels[i],17,45+i*22,168,()->reading.section()==section,()->select(section)));}
      search=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+167,156,16,Component.literal("Filter selected report section")));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Filter this section..."));search.setValue(reading.query());search.setResponder(value->{reading.query(value);wrap();});
      scenario=bookButton("OWNED GEAR",17,207,168,()->{if(pending>0||cooldown>0)return;mode=mode==BuildPlanOverview.Mode.OWNED_UNIQUE?BuildPlanOverview.Mode.BASE_EXAMPLES:BuildPlanOverview.Mode.OWNED_UNIQUE;reading.resetPositions();request();});
      gear=bookButton("SAVED GEAR",17,231,168,()->{if(pending>0||cooldown>0)return;requestId=null;report=null;received=false;pending=0;minecraft.setScreen(new PlanGearScreen(this,bookId,planId,revision));});
      bookButton("RETURN",17,255,76,this::onClose);refresh=bookButton("REFRESH",105,255,80,this::request);previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));wrap();if(!received&&pending==0)request();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Build Preview",BookReportSections.Build.values()[reading.section()].name());GrimoirePageStyle.panel(g,bookX+17,bookY+161,168,27);GrimoirePageStyle.status(g,font,status,bookX+17,bookY+192,168,0xFF743568);
      position(offset);int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);if(lines.isEmpty())copy(g,"No matching lines. Try a shorter filter for this section.",211,79,99,0xFF71533A);
      gear.active=pending==0&&cooldown==0;scenario.active=gear.active;scenario.setMessage(Component.literal(mode==BuildPlanOverview.Mode.OWNED_UNIQUE?"OWNED GEAR":"BASE EXAMPLES"));previous.active=received&&pending==0&&offset>0;next.active=received&&pending==0&&end<lines.size();refresh.active=pending==0&&cooldown==0;pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
   }
}
