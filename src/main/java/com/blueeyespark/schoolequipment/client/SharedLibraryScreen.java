package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Explicitly shared historical observations, never spell unlocks or mastery authority. */
public final class SharedLibraryScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private static final UUID NONE=new UUID(0,0);
   private enum View {INBOX,LIBRARY,SHARE}
   private record Row(Object key,SharedResearchLibrary.Entry entry,SharedLibrarySnapshotPacket.Source source,int top){}
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,paintedRequest;
   private int knownRevision,paintedRevision,pending,page;
   private View view=View.INBOX;
   private Object selected;
   private SharedLibrarySnapshotPacket snapshot;
   private List<Row> painted=List.of();
   private Row paintedSelection;
   private EditBox search,target;
   private Button inbox,library,share,review,keep,remove,send,previous,next,refresh;
   private String status="Requesting your shared research...";

   public SharedLibraryScreen(Screen parent,UUID bookId){super(Component.literal("Shared Research Library"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(SharedLibrarySnapshotPacket packet){
      if(pending<=0||requestId==null||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());resetSelection();
      status=ResearchTrophies.clean(packet.notice());
      if(status.isBlank())status=packet.readOnly()?"Shared research unavailable or preserved read-only.":"Server-confirmed copies of observations; no mastery or unlocks are transferred.";
   }
   private void clearPainted(){painted=List.of();paintedSelection=null;paintedRequest=null;}
   private void resetSelection(){selected=null;page=0;clearPainted();}
   private void switchView(View next){view=next;resetSelection();if(next!=View.SHARE&&target!=null){target.visible=false;target.active=false;target.setFocused(false);if(getFocused()==target)setFocused(null);}}
   private List<Row> rows(){
      if(snapshot==null||snapshot.readOnly())return List.of();
      List<Row> result=new ArrayList<>();String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      if(view==View.SHARE){if(!snapshot.sourceReadOnly())for(var source:snapshot.sources()){
         Row row=new Row(source.pattern(),null,source,0);if(matches(row,query))result.add(row);
      }}else for(var entry:snapshot.entries())if((view==View.INBOX)==(entry.status()==SharedResearchLibrary.Status.PENDING)){
         Row row=new Row(entry.id(),entry,null,0);if(matches(row,query))result.add(row);
      }
      return List.copyOf(result);
   }
   private SpellCombinationNotebook.Pattern pattern(Row row){return row.entry()!=null?row.entry().pattern():row.source().pattern();}
   private String note(Row row){return row.entry()!=null?row.entry().note():row.source().note();}
   private String sequence(Row row){return String.join(" > ",pattern(row).spells().stream().map(GrimoireDisplayNames::spell).toList());}
   private String exactSequence(Row row){return String.join(" > ",pattern(row).spells().stream().map(Object::toString).toList());}
   private boolean matches(Row row,String query){return query.isEmpty()||(sequence(row)+" "+exactSequence(row)+" "+pattern(row).dimension()+" "+note(row)+" "+(row.entry()==null?"":row.entry().senderName()+" "+snapshot.annotationFor(row.entry().id()))).toLowerCase(Locale.ROOT).contains(query);}
   private boolean validSelection(){return pending==0&&snapshot!=null&&!snapshot.readOnly()&&paintedSelection!=null&&Objects.equals(selected,paintedSelection.key())&&snapshot.requestId().equals(paintedRequest)&&paintedRevision==snapshot.revision()&&rows().stream().anyMatch(r->r.key().equals(paintedSelection.key())&&Objects.equals(r.entry(),paintedSelection.entry())&&Objects.equals(r.source(),paintedSelection.source()));}
   private void request(){send(RequestSharedLibraryPacket.Action.REQUEST,NONE,null,"","");}
   private void send(RequestSharedLibraryPacket.Action action,UUID entry,SpellCombinationNotebook.Pattern pattern,String note,String recipient){
      if(pending>0)return;UUID nextRequest=UUID.randomUUID();RequestSharedLibraryPacket packet;
      try{packet=new RequestSharedLibraryPacket(bookId,nextRequest,knownRevision,action,entry,pattern,note,recipient);}
      catch(IllegalArgumentException invalid){status="Selection or recipient could not be validated. Refresh before retrying.";return;}
      requestId=nextRequest;pending=60;clearPainted();
      if(action==RequestSharedLibraryPacket.Action.REQUEST){snapshot=null;resetSelection();}
      status=action==RequestSharedLibraryPacket.Action.REQUEST?"Requesting your shared research...":"Waiting for server confirmation; no local change is confirmed.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private void keep(){if(validSelection()&&view==View.INBOX)send(RequestSharedLibraryPacket.Action.ACCEPT,paintedSelection.entry().id(),null,"","");}
   private void review(boolean edit){
      if(!validSelection()||paintedSelection.entry()==null)return;
      Row row=paintedSelection;var confirmed=snapshot;
      // Returning from the reader always fetches a fresh list; an uncertain edit cannot leave stale actions armed.
      snapshot=null;requestId=null;resetSelection();
      minecraft.setScreen(new SharedLibraryEntryScreen(this,bookId,confirmed,row.entry(),edit));
   }
   private void remove(){
      if(!hasShiftDown()){status="Hold Shift and click REMOVE to confirm deleting your received copy.";return;}
      if(validSelection()&&view!=View.SHARE)send(RequestSharedLibraryPacket.Action.REMOVE,paintedSelection.entry().id(),null,"","");
   }
   private void share(){
      if(!validSelection()||view!=View.SHARE||snapshot.sourceReadOnly()||snapshot.sharesRemaining()==0)return;
      String name=SharedResearchLibrary.cleanName(target.getValue());target.setValue(name);
      if(name.isBlank()){status="Enter an online player's name before SHARE.";return;}
      var source=paintedSelection.source();send(RequestSharedLibraryPacket.Action.SHARE,NONE,source.pattern(),source.note(),name);
   }
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(target!=null)target.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;resetSelection();status="Response not received. REFRESH to verify; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private String details(Row row){var p=pattern(row);return (row.entry()==null?"Your saved source observation":row.entry().senderName()+" | "+row.entry().status()+" | shared tick "+row.entry().created())+"\n"+exactSequence(row)+"\nDimension: "+p.dimension()+"\nGaps: "+p.gaps()+" | observations: "+p.observations()+"\nSaved note: "+(note(row).isBlank()?"(none)":note(row))+"\nHistorical observation only. No synergy, spell unlock, mastery, or rewards are granted.";}
   private void turn(int delta){int nextPage=CompactLeafLayout.page(page+delta,rows().size(),4);if(nextPage!=page){page=nextPage;selected=null;clearPainted();}}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue(),recipient=target==null?"":target.getValue();beginBook();clearPainted();
      inbox=bookTab("INBOX",17,45,52,()->view==View.INBOX,()->switchView(View.INBOX));library=bookTab("LIBRARY",75,45,52,()->view==View.LIBRARY,()->switchView(View.LIBRARY));share=bookTab("SHARE",133,45,52,()->view==View.SHARE,()->switchView(View.SHARE));
      search=new GrimoireEditBox(font,bookX+23,bookY+80,156,16,Component.literal("Search spells, notes or sender"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search observations..."));search.setValue(query);search.setResponder(value->resetSelection());addRenderableWidget(search);
      target=new GrimoireEditBox(font,bookX+23,bookY+187,156,16,Component.literal("Online recipient name"));target.setBordered(false);target.setTextColor(0xFF3B2118);target.setMaxLength(48);target.setHint(Component.literal("Online player name..."));target.setValue(recipient);addRenderableWidget(target);
      send=bookButton("SHARE SELECTED",17,209,168,this::share);
      review=bookButton("READ",17,209,52,()->review(false));keep=bookButton("KEEP",75,209,52,()->{if(view==View.INBOX)keep();else review(true);});remove=bookButton("REMOVE",133,209,52,this::remove);
      bookButton("DISCOVERIES",17,231,168,()->{requestId=null;pending=0;snapshot=null;resetSelection();minecraft.setScreen(new DiscoveryLibraryScreen(this,bookId));});
      bookButton("RETURN",17,255,76,this::onClose);refresh=bookButton("REFRESH",105,255,80,this::request);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      if(snapshot==null&&requestId==null&&pending==0)request();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}
      if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,CompactLeafLayout.pages(rows().size(),4)))return true;
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean clickPage(double mx,double my,int button){
      if(button==0&&pending==0&&snapshot!=null&&!snapshot.readOnly()&&snapshot.requestId().equals(paintedRequest)&&mx>=bookX+211&&mx<bookX+379)for(var row:painted)if(my>=row.top()&&my<row.top()+36){selected=row.key();paintedSelection=null;return true;}
      return super.clickPage(mx,my,button);
   }
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Shared Library",view==View.INBOX?"Your inbox":view==View.SHARE?"Saved sources":"Kept observations");
      boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly(),sharing=view==View.SHARE;
      inbox.active=pending==0&&view!=View.INBOX;library.active=pending==0&&view!=View.LIBRARY;share.active=pending==0&&view!=View.SHARE;refresh.active=pending==0;
      target.visible=sharing;target.active=ready&&!snapshot.sourceReadOnly();target.setEditable(target.active);send.visible=sharing;review.visible=!sharing;keep.visible=!sharing;keep.setMessage(Component.literal(view==View.INBOX?"KEEP":"MY NOTE"));remove.visible=!sharing;
      GrimoirePageStyle.panel(g,bookX+17,bookY+74,168,27);
      copy(g,sharing?"Share a saved observation":view==View.INBOX?"Review received research":"Your kept observations",17,112,22,0xFF743568);
      copy(g,sharing?"Choose a saved source, then name an online recipient. Sharing grants no spells or mastery.":view==View.INBOX?"Select an observation. Read before keeping it, or Shift-click REMOVE to delete your copy.":"Read a kept observation or edit your private note. The original sender's note stays intact.",17,139,44,0xFF71533A);
      if(sharing)GrimoirePageStyle.panel(g,bookX+17,bookY+181,168,23);else GrimoirePageStyle.status(g,font,status,bookX+17,bookY+189,168,0xFF71533A);
      var visible=rows();page=CompactLeafLayout.page(page,visible.size(),4);int start=page*4,end=Math.min(visible.size(),start+4);List<Row> cards=new ArrayList<>();String hover=null;
      copy(g,sharing&&ready?snapshot.sharesRemaining()+" / 4 shares today":visible.size()+" observations",211,45,11,0xFF743568);
      for(int i=start;i<end;i++){
         var row=visible.get(i);var box=CompactLeafLayout.catalogRow(i-start);int rx=bookX+box.x(),ry=bookY+box.y();boolean chosen=Objects.equals(selected,row.key()),hot=mx>=rx&&mx<rx+168&&my>=ry&&my<ry+36;
         if(chosen||hot)g.fill(rx,ry,rx+168,ry+36,chosen?0x33743568:0x33B99155);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,sequence(row),158),rx+5,ry+5,0xFF3B2118,false);
         String subtitle=(row.entry()==null?"Saved source":row.entry().senderName())+" | "+(note(row).isBlank()?"No note":note(row));
         g.drawString(font,GrimoirePageStyle.ellipsis(font,subtitle,158),rx+5,ry+20,0xFF71533A,false);
         g.fill(rx+5,ry+35,rx+168,ry+36,0x55CAB585);cards.add(new Row(row.key(),row.entry(),row.source(),ry));if(hot)hover=details(row);
      }
      painted=List.copyOf(cards);paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();paintedSelection=ready?painted.stream().filter(r->Objects.equals(r.key(),selected)).findFirst().orElse(null):null;
      review.active=ready&&!sharing&&paintedSelection!=null;keep.active=review.active;remove.active=review.active;send.active=ready&&sharing&&!snapshot.sourceReadOnly()&&snapshot.sharesRemaining()>0&&paintedSelection!=null&&!SharedResearchLibrary.cleanName(target.getValue()).isBlank();
      if(visible.isEmpty())copy(g,snapshot==null?status:snapshot.readOnly()?"Library unavailable or preserved read-only.":sharing?"Save a sequence in the Notebook before sharing an observation.":view==View.INBOX?"No pending observations. Use SHARE to send one of your saved notes.":"No kept observations match. Use KEEP in your inbox to retain a received copy.",211,79,143,0xFF71533A);
      previous.active=pending==0&&page>0;next.active=pending==0&&end<visible.size();pageNumber(g,page,visible.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+112,168,92))hover=status;
      if(!sharing&&remove.isMouseOver(mx,my))hover="Shift-click REMOVE to delete your received copy and private note. The sender's source is unchanged.";
      if(view==View.LIBRARY&&keep.isMouseOver(mx,my))hover="Edit the private note on your own kept copy.";
      if(hover!=null)deferVisualTooltip(font.split(Component.literal(hover),210));
   }
}
