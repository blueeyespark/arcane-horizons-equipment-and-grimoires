package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.NotebookAnnotationDraft;
import com.blueeyespark.schoolequipment.research.SpellCombinationNotebook.Pattern;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Saved sequences are historical evidence, never new casts or proof of a mechanical synergy. */
public final class SpellNotebookScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private static final String HELP="Observed Master casts include Iron events and successful direct native-provider casts since 5.6.97. Older native casts and unsupported paths are not reconstructed. Sequences contain 2-4 spells, at least two different IDs, with up to 100 ticks between casts. Foreign-source casts, travel, broken timing and uncertain same-tick order break chains. Duplicate same-tick callbacks are collapsed conservatively. Observed counts are overlapping windows from at most 128 retained events and 16 pattern groups, not lifetime totals. Saved bookmarks freeze historical evidence; they never count as new casts, grant mastery, or prove targeting, damage, healing or special synergy. Hover a card for all recorded IDs and timing. REACTIONS (Ctrl+R) reads Atlas-owned discoveries and current effect rules separately; a cast sequence never proves a reaction triggered.";
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId;
   private SpellNotebookSnapshotPacket snapshot;
   private EditBox search,note;
   private int page,pending;
   private boolean saved;
   private Pattern selected,paintedActionTarget;
   private boolean paintedSaved;
   private UUID paintedSnapshot;
   private Pattern draftPattern,paintedNotePattern;
   private String draftExpected="",paintedExpected="";
   private UUID paintedNoteSnapshot;
   private record PaintedRow(Pattern pattern,int top,int height) {}
   private List<PaintedRow> paintedRows=List.of();
   private Button previous,next,refreshButton,observedButton,savedButton,actionButton,saveNoteButton,detailsButton,reactionsButton;
   private String status="Requesting your retained server cast observations...";

   public SpellNotebookScreen(Screen parent,UUID bookId) {
      super(Component.literal("Spell Combination Notebook")); this.parent=parent;this.bookId=bookId;
   }
   public void apply(SpellNotebookSnapshotPacket packet) {
      if (!packet.matches(bookId,requestId)) return;
      requestId=null; pending=0; snapshot=packet; page=0;resetSelection(false);clearPainted();
      status=sanitize(packet.notice());
      if(status.isEmpty())status=packet.bookmarksReadOnly()?"Saved notebook format is unsupported; preserved read-only."
         :packet.ledgerReadOnly()?"Ledger preserved read-only; saved historical bookmarks remain separate."
         :"Server confirmed | "+packet.retainedEvents()+" / 128 retained events | "+packet.bookmarks().size()+" / 8 saved";
   }
   private static String sanitize(String text) {
      if(text==null)return "";
      String clean=com.blueeyespark.schoolequipment.research.ResearchTrophies.clean(text).strip();
      return clean.substring(0,Math.min(256,clean.length()));
   }
   private void clearPainted(){paintedRows=List.of();paintedActionTarget=null;paintedSnapshot=null;paintedNotePattern=null;paintedNoteSnapshot=null;paintedExpected="";}
   private void resetSelection(boolean warn){
      if(warn&&note!=null&&draftPattern!=null&&NotebookAnnotationDraft.prepare(note.getValue(),draftExpected).dirty())status="Unsaved note draft discarded; the saved annotation was not changed.";
      selected=null;draftPattern=null;draftExpected="";
      if(note!=null)note.setValue("");
   }
   private void select(Pattern pattern){
      if(pattern.equals(selected))return;
      resetSelection(true);selected=pattern;
      if(saved&&snapshot!=null){draftPattern=pattern;draftExpected=snapshot.noteFor(pattern);if(note!=null)note.setValue(draftExpected);}
   }
   private List<Pattern> filtered(){
      if(snapshot==null)return List.of();
      String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      return (saved?snapshot.bookmarks():snapshot.patterns()).stream().filter(p->query.isEmpty()
         ||(sequence(p,true)+" "+sequence(p,false)+" "+p.dimension()+(saved?" "+snapshot.noteFor(p):"")).toLowerCase(Locale.ROOT).contains(query)).toList();
   }
   private void switchView(boolean value){resetSelection(true);saved=value;page=0;clearPainted();if(!value&&note!=null){note.visible=false;note.active=false;note.setFocused(false);if(getFocused()==note)setFocused(null);}}
   private void refresh(){send(RequestSpellNotebookPacket.Action.REQUEST,null);}
   private void send(RequestSpellNotebookPacket.Action action,Pattern pattern){
      if(pending>0)return;
      if(action==RequestSpellNotebookPacket.Action.REQUEST)resetSelection(true);
      requestId=UUID.randomUUID();pending=60;clearPainted();
      status=action==RequestSpellNotebookPacket.Action.REQUEST?"Waiting for server observations and saved bookmarks...":"Waiting for server confirmation; no local bookmark changes made.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSpellNotebookPacket(bookId,requestId,action,pattern));
   }
   private void saveNote(){
      if(pending>0||!saved||snapshot==null||snapshot.bookmarksReadOnly()||selected==null||draftPattern==null
            ||!selected.equals(draftPattern)||!selected.equals(paintedNotePattern)||!snapshot.requestId().equals(paintedNoteSnapshot)
            ||!snapshot.bookmarks().contains(selected)||!snapshot.noteFor(selected).equals(paintedExpected)
            ||!draftExpected.equals(paintedExpected)||note==null)return;
      // Re-read and canonicalize at click time, not just render time: text can change between frames.
      var draft=NotebookAnnotationDraft.prepare(note.getValue(),draftExpected);
      note.setValue(draft.note());
      if(!draft.dirty()){clearPainted();status="Normalized note already matches the saved annotation. No request was sent.";return;}
      UUID nextRequest=UUID.randomUUID();RequestSpellNotebookPacket packet;
      try {
         packet=new RequestSpellNotebookPacket(bookId,nextRequest,RequestSpellNotebookPacket.Action.ANNOTATE,paintedNotePattern,paintedExpected,draft.note());
      } catch(IllegalArgumentException rejected){
         clearPainted();status="Annotation could not be validated. Refresh the notebook before retrying.";return;
      }
      requestId=nextRequest;pending=60;clearPainted();
      status=draft.normalized()?"Note normalized to plain text; waiting for server confirmation."
         :"Saving note on the server; the previous annotation remains unchanged until confirmed.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private void actOnPaintedSelection(){
      Pattern target=paintedActionTarget;
      if(pending>0 || snapshot==null || target==null || !snapshot.requestId().equals(paintedSnapshot)
            || saved!=paintedSaved || !target.equals(selected) || snapshot.bookmarksReadOnly())return;
      if(saved){if(!snapshot.bookmarks().contains(target))return;send(RequestSpellNotebookPacket.Action.REMOVE,target);}
      else {
         if(snapshot.ledgerReadOnly() || !snapshot.patterns().contains(target) || snapshot.bookmarks().size()>=8)return;
         send(RequestSpellNotebookPacket.Action.PIN,target);
      }
   }
   @Override public void tick(){
      super.tick();if(search!=null)search.tick();if(note!=null)note.tick();
      if(pending>0&&--pending==0){requestId=null;snapshot=null;resetSelection(false);clearPainted();status="Response not received. REFRESH to retry; late replies are ignored.";}
   }
   @Override public void onClose(){requestId=null;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private String spellName(net.minecraft.resources.ResourceLocation id){
      return GrimoireDisplayNames.spell(id);
   }
   private String sequence(Pattern pattern,boolean exact){
      return String.join(" > ",pattern.spells().stream().map(id->exact?id.toString():spellName(id)).toList());
   }
   private String details(Pattern pattern,boolean saved){
      return (saved?"SAVED HISTORICAL SEQUENCE":"OBSERVED SEQUENCE")+"\n"+sequence(pattern,true)
         +"\nDimension: "+pattern.dimension()+"\nRecorded windows: "+pattern.observations()
         +"\nLatest end tick: "+pattern.latestTick()+"\nLatest gaps: "+pattern.gaps()+" ticks"
         +(saved?"\nFrozen bookmark; not new casts or lifetime totals.":"\nRetained overlapping windows; not lifetime totals.")
         +(saved&&snapshot!=null?"\nYour note: "+(snapshot.noteFor(pattern).isEmpty()?"(none)":snapshot.noteFor(pattern)):"")
         +"\nNo special synergy or combat effect is inferred.";
   }
   private boolean dirty(){return note!=null&&draftPattern!=null&&NotebookAnnotationDraft.prepare(note.getValue(),draftExpected).dirty();}
   private void showDetails(){if(pending==0&&snapshot!=null&&selected!=null&&snapshot.requestId().equals(paintedSnapshot)&&filtered().contains(selected)&&!dirty())minecraft.setScreen(new GrimoireReadingScreen(this,"Spell sequence",details(selected,saved)));}
   private void turn(int delta){int nextPage=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,filtered().size(),4);if(page!=nextPage){page=nextPage;resetSelection(true);clearPainted();}}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue(),annotation=note==null?"":note.getValue();beginBook();clearPainted();
      observedButton=bookTab("OBSERVED",17,45,80,()->!saved,()->switchView(false));savedButton=bookTab("SAVED",105,45,80,()->saved,()->switchView(true));
      search=new GrimoireEditBox(font,bookX+23,bookY+80,156,16,Component.literal("Search spells, dimension or saved note"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search sequences..."));search.setValue(query);search.setResponder(value->{page=0;resetSelection(true);clearPainted();});addRenderableWidget(search);
      detailsButton=bookButton("DETAILS",17,108,52,this::showDetails);
      reactionsButton=bookButton("REACTIONS",74,108,66,()->minecraft.setScreen(new NotebookInteractionsScreen(this,bookId)));
      bookButton("HELP",145,108,40,()->{if(dirty())status="Save your annotation before opening the guide.";else minecraft.setScreen(new GrimoireReadingScreen(this,"Notebook observation guide",HELP));});
      note=new GrimoireEditBox(font,bookX+23,bookY+187,156,16,Component.literal("Saved bookmark annotation"));note.setBordered(false);note.setTextColor(0xFF3B2118);note.setMaxLength(160);note.setHint(Component.literal("Your saved note..."));note.setValue(annotation);note.visible=false;addRenderableWidget(note);
      saveNoteButton=bookButton("SAVE NOTE",17,209,80,this::saveNote);actionButton=bookButton("PIN",105,209,80,this::actOnPaintedSelection);
      refreshButton=bookButton("REFRESH",17,231,168,this::refresh);
      bookButton("RETURN",17,255,76,this::onClose);bookButton("LIBRARY",105,255,80,()->{if(dirty())status="Save your annotation before opening the Library.";else minecraft.setScreen(new SharedLibraryScreen(this,bookId));});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      if(snapshot==null&&requestId==null&&pending==0)refresh();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(reactionsButton!=null&&reactionsButton.active&&hasControlDown()&&key==82){minecraft.setScreen(new NotebookInteractionsScreen(this,bookId));return true;}
      if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}
      if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(filtered().size(),4)))return true;
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean clickPage(double mx,double my,int button){
      if(button==0&&pending==0&&snapshot!=null&&snapshot.requestId().equals(paintedSnapshot)&&mx>=bookX+211&&mx<bookX+379)for(var row:paintedRows)if(my>=row.top()&&my<row.top()+row.height()){select(row.pattern());paintedActionTarget=null;paintedNotePattern=null;return true;}
      return super.clickPage(mx,my,button);
   }
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Spell Notebook",saved?"Saved sequences":"Observed sequences");GrimoirePageStyle.panel(g,bookX+17,bookY+74,168,27);
      var records=filtered();page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,records.size(),4);int start=page*4,end=Math.min(records.size(),start+4);
      reactionsButton.active=pending==0&&!dirty();detailsButton.active=pending==0&&snapshot!=null&&selected!=null&&records.contains(selected)&&!dirty();
      observedButton.active=pending==0&&saved;savedButton.active=pending==0&&!saved;refreshButton.active=pending==0;
      previous.active=pending==0&&page>0;next.active=pending==0&&end<records.size();actionButton.setMessage(Component.literal(saved?"REMOVE":"PIN"));
      actionButton.active=pending==0&&snapshot!=null&&selected!=null&&records.contains(selected)&&!snapshot.bookmarksReadOnly()&&(saved||!snapshot.ledgerReadOnly()&&snapshot.bookmarks().size()<8);
      paintedActionTarget=actionButton.active?selected:null;paintedSaved=saved;paintedSnapshot=snapshot==null?null:snapshot.requestId();
      note.visible=saved;saveNoteButton.visible=saved;boolean edit=saved&&pending==0&&snapshot!=null&&!snapshot.bookmarksReadOnly()&&selected!=null&&selected.equals(draftPattern)&&snapshot.bookmarks().contains(selected);
      note.setEditable(edit);note.active=edit;saveNoteButton.active=edit&&NotebookAnnotationDraft.prepare(note.getValue(),draftExpected).dirty();
      paintedNotePattern=saveNoteButton.active?selected:null;paintedNoteSnapshot=saveNoteButton.active?snapshot.requestId():null;paintedExpected=saveNoteButton.active?snapshot.noteFor(selected):"";
      copy(g,selected==null?"Choose a sequence":sequence(selected,false),17,140,22,0xFF743568);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+166,168,0xFF71533A);
      if(saved){GrimoirePageStyle.panel(g,bookX+17,bookY+181,168,23);}else copy(g,"PIN keeps a historical bookmark. REACTIONS reads native discoveries.",17,178,28,0xFF71533A);
      copy(g,records.size()+" sequences",211,45,11,0xFF743568);
      List<PaintedRow> rows=new ArrayList<>();String hover=null;
      for(int i=start;i<end;i++){
         Pattern pattern=records.get(i);var box=com.blueeyespark.schoolequipment.research.CompactLeafLayout.catalogRow(i-start);int rx=bookX+box.x(),ry=bookY+box.y();boolean chosen=pattern.equals(selected),hot=mx>=rx&&mx<rx+168&&my>=ry&&my<ry+36;
         if(chosen||hot)g.fill(rx,ry,rx+168,ry+36,chosen?0x33743568:0x33B99155);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,sequence(pattern,false),158),rx+5,ry+5,0xFF3B2118,false);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,pattern.spells().size()+" spells | "+pattern.observations()+" windows",158),rx+5,ry+20,0xFF71533A,false);
         g.fill(rx+5,ry+35,rx+168,ry+36,0x55CAB585);rows.add(new PaintedRow(pattern,ry,36));if(hot)hover=details(pattern,saved);
      }
      paintedRows=List.copyOf(rows);
      if(records.isEmpty())copy(g,snapshot==null?status:saved?"No saved sequence matches. Select an observed sequence, then PIN.":"Cast two different supported spells on separate ticks within five seconds, then refresh. Choose a sequence to keep it.",211,79,143,0xFF71533A);
      pageNumber(g,page,records.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+140,168,33))hover=selected==null?status:details(selected,saved);
      if(saved&&visualHover(bookX+17,bookY+181,168,23))hover="Saved note: up to 160 plain-text characters. SAVE NOTE confirms it on the server. Changing view, page, search or selection discards an unsaved draft.";
      if(hover!=null)deferVisualTooltip(font.split(Component.literal(hover),210));
   }
}
