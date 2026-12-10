package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Discovered author guidance is private history, never hidden-world or native-unlock authority. */
public final class ResearchLeadsScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private enum Filter {ALL,UNREAD,PINNED}
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,paintedRequest;
   private ResearchLeadsSnapshotPacket snapshot;
   private ResearchLeads.Row painted;
   private int knownRevision,paintedRevision,pending,index,textOffset;
   private Filter filter=Filter.ALL;
   private EditBox search;
   private Button read,pin,open,previous,next,refresh,textPrevious,textNext;
   private final Map<Filter,Button> filters=new EnumMap<>(Filter.class);
   private String status="Requesting your discovered research leads...";
   private List<FormattedCharSequence> lines=List.of();

   public ResearchLeadsScreen(Screen parent,UUID bookId){super(Component.literal("Rumors and Research Leads"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   public void applySnapshot(ResearchLeadsSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());resetSelection();
      status=ResearchTrophies.clean(packet.notice());
      if(status.isEmpty())status=packet.readOnly()?"Leads unavailable or preserved read-only.":"Server-confirmed personal leads. Guidance grants no unlocks or rewards.";
   }
   private void clearPainted(){painted=null;paintedRequest=null;}
   private void resetSelection(){index=0;textOffset=0;lines=List.of();clearPainted();}
   private void openBestiary(){
      requestId=null;pending=0;snapshot=null;resetSelection();
      minecraft.setScreen(new ResearchToolsScreen(this,bookId));
   }
   private List<ResearchLeads.Row> filtered(){
      if(snapshot==null||snapshot.readOnly())return List.of();
      String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      return snapshot.rows().stream().filter(row->filter==Filter.ALL||filter==Filter.UNREAD&&!row.lead().read()||filter==Filter.PINNED&&row.lead().pinned())
         .filter(row->{var d=row.lead().definition();return query.isEmpty()||(d.title()+" "+d.clue()+" "+d.id()+" "+d.requiresContract()).toLowerCase(Locale.ROOT).contains(query);}).toList();
   }
   private ResearchLeads.Row current(){var rows=filtered();if(rows.isEmpty())return null;index=Math.min(index,rows.size()-1);return rows.get(index);}
   private boolean validPainted(){return pending==0&&snapshot!=null&&!snapshot.readOnly()&&painted!=null&&painted.equals(current())&&snapshot.requestId().equals(paintedRequest)&&paintedRevision==snapshot.revision();}
   private void send(RequestResearchLeadsPacket.Action action){
      if(pending>0)return;
      if(action!=RequestResearchLeadsPacket.Action.REQUEST&&!validPainted())return;
      String id=action==RequestResearchLeadsPacket.Action.REQUEST?"":painted.lead().definition().id().toString();
      UUID nextRequest=UUID.randomUUID();RequestResearchLeadsPacket packet;
      try{packet=new RequestResearchLeadsPacket(bookId,nextRequest,knownRevision,action,id);}
      catch(IllegalArgumentException invalid){clearPainted();status="Lead selection could not be validated. REFRESH before retrying.";return;}
      requestId=nextRequest;pending=60;clearPainted();
      if(action==RequestResearchLeadsPacket.Action.REQUEST){snapshot=null;resetSelection();}
      status=action==RequestResearchLeadsPacket.Action.REQUEST?"Checking completed research for personal leads...":"Waiting for the server to confirm your lead change.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private void markRead(){if(validPainted()&&!painted.lead().read())send(RequestResearchLeadsPacket.Action.MARK_READ);}
   private void togglePin(){
      if(!validPainted())return;
      if(!painted.lead().pinned()&&snapshot.rows().stream().filter(row->row.lead().pinned()).count()>=8){status="Eight leads are already pinned. Unpin one before saving another.";return;}
      send(painted.lead().pinned()?RequestResearchLeadsPacket.Action.UNPIN:RequestResearchLeadsPacket.Action.PIN);
   }
   private MasterGrimoireScreen grimoireParent(){
      var seen=Collections.newSetFromMap(new IdentityHashMap<Screen,Boolean>());Screen cursor=parent;
      while(cursor!=null&&seen.add(cursor)){if(cursor instanceof MasterGrimoireScreen master)return master;if(cursor instanceof CartographyScreen map)return map.grimoireParent();cursor=cursor instanceof GrimoireBookScreen page?page.unlockParent():null;}return null;
   }
   private boolean canOpen(ResearchLeads.Row row){
      if(row==null||!row.available())return false;
      return switch(row.lead().definition().destination()){
         case CONTRACTS -> true;
         case FIELD_NOTES -> parent instanceof CartographyScreen;
         case BUILD_PLANNING -> grimoireParent()!=null;
      };
   }
   private void open(){
      if(!validPainted()||!canOpen(painted))return;
      var destination=painted.lead().definition().destination();
      snapshot=null;requestId=null;resetSelection();
      switch(destination){
         case CONTRACTS -> minecraft.setScreen(new ResearchContractsScreen(this,bookId));
         case FIELD_NOTES -> minecraft.setScreen(parent);
         case BUILD_PLANNING -> minecraft.setScreen(new BuildPlanningScreen(grimoireParent(),bookId,this));
      }
      clearPainted();
   }
   private String report(ResearchLeads.Row row){
      if(row==null)return snapshot==null?status:snapshot.readOnly()?"Personal leads are unavailable or preserved read-only. No discovered clues are confirmed."
         :!search.getValue().isBlank()?"No discovered leads match this search.":filter==Filter.UNREAD?"No unread leads match this view.":filter==Filter.PINNED?"No leads are pinned. Choose a discovered lead in ALL, then PIN."
         :"No research leads are recorded yet. Complete accepted research contracts, then REFRESH to check for authored guidance.";
      var lead=row.lead();var d=lead.definition();
      return d.title()+"\n"+(lead.read()?"Read":"Unread")+(lead.pinned()?" | Pinned":"")+"\n\n"+d.clue()
         +"\n\nNEXT SECTION\n"+d.destination().name().replace('_',' ')
         +"\n\nSOURCE\nCompleted contract: "+d.requiresContract()+"\nDiscovered at game tick "+lead.discoveredAt()+"\nLead: "+d.id()
         +"\n\n"+(row.available()?"Current author guidance.":"Archived guidance: current author rules are unavailable or changed. OPEN is disabled; your personal note remains readable.")
         +"\n\nThis is authored guidance, not a scanned location or a verified spell interaction. Opening a section grants no items, research, mastery, or rewards.";
   }
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();clearPainted();filters.clear();
      bookButton("RETURN",17,255,76,this::onClose);bookButton("RESEARCH",105,255,80,this::openBestiary);
      for(var value:Filter.values())filters.put(value,bookTab(value.name(),17,45+value.ordinal()*22,168,()->filter==value,()->{filter=value;resetSelection();}));
      search=new GrimoireEditBox(font,bookX+23,bookY+126,156,16,Component.literal("Search discovered leads"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search discovered leads..."));search.setValue(query);search.setResponder(value->resetSelection());addRenderableWidget(search);
      read=bookButton("MARK READ",17,155,168,this::markRead);pin=bookButton("PIN",17,180,168,this::togglePin);open=bookButton("OPEN SECTION",17,205,168,this::open);
      previous=bookButton("<",211,45,22,()->{index=Math.max(0,index-1);textOffset=0;clearPainted();});next=bookButton(">",357,45,22,()->{index=Math.min(Math.max(0,filtered().size()-1),index+1);textOffset=0;clearPainted();});
      refresh=bookButton("REFRESH LEADS",17,231,168,()->send(RequestResearchLeadsPacket.Action.REQUEST));textPrevious=bookButton("<",211,255,22,()->turnText(-1));textNext=bookButton(">",357,255,22,()->turnText(1));
      if(snapshot==null&&requestId==null&&pending==0)send(RequestResearchLeadsPacket.Action.REQUEST);
   }
   private void turnText(int delta){textOffset=CompactLeafLayout.page(textOffset/15+delta,lines.size(),15)*15;}
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;resetSelection();status="Response not received. REFRESH to verify; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turnText,textOffset/15,CompactLeafLayout.pages(lines.size(),15)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+75||my>=bookY+249)return false;turnText(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Research Leads","Discovered guidance");boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();var row=current();var rows=filtered();filters.forEach((value,b)->b.active=pending==0);search.active=pending==0;search.setEditable(search.active);GrimoirePageStyle.panel(g,bookX+17,bookY+120,168,27);
      lines=font.split(Component.literal(report(row)),168);textOffset=CompactLeafLayout.page(textOffset/15,lines.size(),15)*15;int end=Math.min(lines.size(),textOffset+15);for(int i=textOffset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+79+(i-textOffset)*11);
      painted=ready?row:null;paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();
      read.active=ready&&row!=null&&!row.lead().read();pin.active=ready&&row!=null&&(row.lead().pinned()||snapshot.rows().stream().filter(r->r.lead().pinned()).count()<8);pin.setMessage(Component.literal(row!=null&&row.lead().pinned()?"UNPIN":"PIN"));open.active=ready&&canOpen(row);
      previous.active=pending==0&&index>0;next.active=pending==0&&index+1<rows.size();refresh.active=pending==0;textPrevious.active=textOffset>0;textNext.active=end<lines.size();pageNumber(g,textOffset/15,lines.size(),15);
      String range=ready?(rows.isEmpty()?"No leads":"Lead "+(index+1)+" / "+rows.size()):"Awaiting evidence";GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,range,110),bookX+295,bookY+50,0xFF743568);super.renderPage(g,mx,my,tick);
      if(read.isMouseOver(mx,my))deferVisualTooltip(font.split(Component.literal("Mark this personal lead as read. No progression or reward is granted."),210));
      if(pin.isMouseOver(mx,my))deferVisualTooltip(font.split(Component.literal("Pin up to eight discovered leads. Archived guidance remains readable."),210));
      if(open.isMouseOver(mx,my))deferVisualTooltip(font.split(Component.literal(row==null?"Choose a discovered lead.":!row.available()?"Archived author guidance cannot open a stale destination.":"Open the suggested section; its own progression requirements apply."),210));
      if(refresh.isMouseOver(mx,my))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
