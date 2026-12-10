package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A frozen observation reader; only the recipient's separate annotation can be edited. */
public final class SharedLibraryEntryScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;
   private final UUID bookId,entryId;
   private final boolean editing;
   private SharedResearchLibrary.Entry entry;
   private int revision,pending,page;
   private UUID requestId;
   private String expected,status="Original observations and private notes are kept separately.";
   private boolean confirmed=true;
   private EditBox note;
   private Button save,previous,next,refresh;
   private List<FormattedCharSequence> lines=List.of();

   public SharedLibraryEntryScreen(Screen parent,UUID bookId,SharedLibrarySnapshotPacket snapshot,
         SharedResearchLibrary.Entry entry,boolean editing){
      super(Component.literal("Research Observation"));this.parent=parent;this.bookId=bookId;this.entry=Objects.requireNonNull(entry);
      if(snapshot.readOnly()||!snapshot.entries().contains(entry))throw new IllegalArgumentException("Select one confirmed received observation");
      this.entryId=entry.id();this.revision=snapshot.revision();this.expected=snapshot.annotationFor(entry.id());
      this.editing=editing&&entry.status()==SharedResearchLibrary.Status.ACCEPTED;
   }
   private String report(){
      var p=entry.pattern();String senderNote=entry.note();
      StringBuilder text=new StringBuilder("FROM: "+entry.senderName()+"\n"+(confirmed?"":"Last confirmed: ")+(entry.status()==SharedResearchLibrary.Status.ACCEPTED?"Kept in your library":"Pending review"));
      text.append("\n\nSPELL ORDER\n");
      for(int i=0;i<p.spells().size();i++)text.append(i+1).append(". ").append(p.spells().get(i)).append('\n');
      text.append("\nRecorded gaps (ticks): ").append(p.gaps()).append("\nObservation windows: ").append(p.observations())
         .append("\nObserved dimension: ").append(p.dimension()).append("\nLast observed tick: ").append(p.latestTick());
      text.append("\nShared tick: ").append(entry.created());
      text.append("\n\nORIGINAL NOTE\n").append(senderNote.isEmpty()?"(No original note)":senderNote);
      text.append("\n\nYOUR PRIVATE NOTE").append(confirmed?"":" (last confirmed)").append("\n").append(expected.isEmpty()?"(No private note)":expected);
      return text.append("\n\nHistorical observation only. This does not verify spell interactions or transfer spells, casts, mastery, or rewards.").toString();
   }
   private void refresh(){send(RequestSharedLibraryPacket.Action.REQUEST,"");}
   private void save(){
      if(!editing||!confirmed||pending>0||note==null||entry==null||entry.status()!=SharedResearchLibrary.Status.ACCEPTED)return;
      var draft=NotebookAnnotationDraft.prepare(note.getValue(),expected);note.setValue(draft.note());
      if(!draft.dirty()){status="The plain-text note already matches your saved note.";return;}
      send(RequestSharedLibraryPacket.Action.ANNOTATE,draft.note());
   }
   private void send(RequestSharedLibraryPacket.Action action,String replacement){
      if(pending>0)return;
      UUID nextRequest=UUID.randomUUID();RequestSharedLibraryPacket packet;
      try{packet=new RequestSharedLibraryPacket(bookId,nextRequest,revision,action,
            action==RequestSharedLibraryPacket.Action.REQUEST?RequestSharedLibraryPacket.NONE:entryId,null,
            action==RequestSharedLibraryPacket.Action.REQUEST?"":expected,"",replacement);}
      catch(IllegalArgumentException invalid){confirmed=false;status="The note could not be validated. REFRESH before retrying.";return;}
      requestId=nextRequest;pending=60;confirmed=false;
      status=action==RequestSharedLibraryPacket.Action.REQUEST?"Refreshing your received copy...":"Saving your private note; waiting for server confirmation.";
      rebuildLines();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   public void applySnapshot(SharedLibrarySnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<revision)return;
      requestId=null;pending=0;status=ResearchTrophies.clean(packet.notice());
      if(packet.readOnly()){confirmed=false;status="Library unavailable or preserved read-only. REFRESH to verify; no edits are confirmed.";rebuildLines();return;}
      var current=packet.entries().stream().filter(e->e.id().equals(entryId)).findFirst().orElse(null);
      revision=packet.revision();
      if(current==null){confirmed=false;status="This received copy is no longer present. Return to the library and refresh.";rebuildLines();return;}
      entry=current;expected=packet.annotationFor(entryId);confirmed=true;
      if(note!=null)note.setValue(expected);rebuildLines();
   }
   @Override public void tick(){
      super.tick();if(note!=null)note.tick();
      if(pending>0&&--pending==0){requestId=null;confirmed=false;status="Response not received. REFRESH to verify; late replies are ignored.";rebuildLines();}
   }
   @Override public void onClose(){requestId=null;pending=0;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void rebuildLines(){if(font==null)return;lines=font.split(Component.literal(report()),168);page=CompactLeafLayout.page(page,lines.size(),18);}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,lines.size(),18);}
   @Override protected void initPage(){
      String draft=note==null?expected:note.getValue();beginBook();
      if(editing){
         note=new GrimoireEditBox(font,bookX+23,bookY+159,156,16,Component.literal("Your private library note"));note.setBordered(false);note.setTextColor(0xFF3B2118);note.setMaxLength(160);note.setHint(Component.literal("Your private note..."));note.setValue(draft);addRenderableWidget(note);
         save=bookButton("SAVE PRIVATE NOTE",17,185,168,this::save);
      }
      refresh=bookButton("REFRESH RECORD",17,231,168,this::refresh);bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));rebuildLines();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Research Observation","Received record");
      copy(g,"From "+entry.senderName(),17,45,33,0xFF743568);
      copy(g,"Read the full observation on the facing page. The original note stays separate from your private annotation.",17,90,44,0xFF71533A);
      if(editing){copy(g,"YOUR PRIVATE NOTE",17,139,11,0xFF743568);GrimoirePageStyle.panel(g,bookX+17,bookY+153,168,25);note.active=confirmed&&pending==0;note.setEditable(note.active);save.active=note.active&&NotebookAnnotationDraft.prepare(note.getValue(),expected).dirty();}
      else copy(g,"Historical observations grant no spell access or mastery. Return to the Library to keep or remove your copy.",17,153,44,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+213,168,0xFF71533A);
      int start=page*18,end=Math.min(lines.size(),start+18);for(int i=start;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-start)*11);
      previous.active=page>0;next.active=end<lines.size();refresh.active=pending==0;pageNumber(g,page,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(editing&&visualHover(bookX+17,bookY+139,168,39))deferVisualTooltip(font.split(Component.literal("Edit up to 160 plain-text characters. SAVE PRIVATE NOTE updates only your kept copy. Empty text clears it. Returning without saving discards the draft."),210));
   }
}
