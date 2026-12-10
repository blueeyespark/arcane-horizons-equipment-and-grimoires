package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import com.blueeyespark.schoolequipment.research.IndexFeature;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Facing-page catalogue of server-provided field evidence; reports never mutate research. */
public final class CompactFieldNotesScreen extends CompactBookScreen {
   private final MasterGrimoireScreen owner;
   private final Screen parent;
   private final UUID book;
   private int section, page, domain = -1;
   private boolean requested;
   private Object observed;
   private List<Row> rows = List.of();
   private final List<Button> cards = new ArrayList<>();
   private Button previous, next, filter;
   private record Row(String title, String subtitle, String metadata, String report) {}

   public CompactFieldNotesScreen(MasterGrimoireScreen owner, Screen parent, UUID book) {
      super(Component.literal("Field Notes"));
      this.owner=owner; this.parent=parent; this.book=book;
   }
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   @Override public String chapterLabel(){return "FIELD NOTES";}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){minecraft.setScreen(parent);}
   private Object snapshot(){return switch(section){case 1->ClientResearchLedgerSync.snapshot(book);case 2->ClientArcaneAdversarySync.snapshot(book);default->ClientFieldResearchSync.snapshot(book);};}
   private boolean received(){return switch(section){
      case 1->{var s=ClientResearchLedgerSync.snapshot(book);yield s.bookId().equals(book)&&s.filterOrdinal()==domain;}
      case 2->ClientArcaneAdversarySync.snapshot(book).bookId().equals(book);
      default->ClientFieldResearchSync.snapshot(book).bookId().equals(book);
   };}
   private boolean accessible(){return ClientFeatureAccess.owned(IndexFeature.packet(switch(section){case 1->RequestResearchLedgerSnapshotPacket.class;case 2->RequestArcaneAdversarySnapshotPacket.class;default->RequestFieldResearchSnapshotPacket.class;}));}
   private void refresh(){
      if(!accessible())return;
      switch(section){
         case 1->ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchLedgerSnapshotPacket(book,domain));
         case 2->ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestArcaneAdversarySnapshotPacket(book));
         default->ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestFieldResearchSnapshotPacket(book));
      }
   }
   private void select(int target){section=target;page=0;refresh();rebuildWidgets();}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,rows.size(),4);rebuildWidgets();}
   private void cycleDomain(){domain=domain>=ResearchLedger.Domain.values().length-1?-1:domain+1;page=0;refresh();rebuildWidgets();}
   @Override protected void initPage(){
      beginBook();cards.clear();
      if(!requested){requested=true;refresh();}
      observed=snapshot();rows=buildRows();page=CompactLeafLayout.page(page,rows.size(),4);
      String[] tabs={"SITES","LEDGER","ADVERSARIES"};
      for(int i=0;i<tabs.length;i++){int target=i;bookTab(tabs[i],17,45+i*25,168,()->section==target,()->select(target));}
      filter=bookButton(domain<0?"ALL DOMAINS":humanize(ResearchLedger.Domain.values()[domain].name()).toUpperCase(Locale.ROOT),17,125,168,this::cycleDomain);
      filter.visible=section==1;
      bookButton("MY MAP",17,155,168,()->minecraft.setScreen(new CartographyScreen(owner,this,book)));
      bookButton("REFRESH",17,231,168,this::refresh).active=accessible();
      bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=page*4;i<CompactLeafLayout.end(page,rows.size(),4);i++){
         Row row=rows.get(i);var box=CompactLeafLayout.catalogRow(i-page*4);
         cards.add(addRenderableWidget(new Button(Button.builder(Component.literal(row.title()+". "+row.subtitle()+". Read full report"),b->minecraft.setScreen(new GrimoireReadingScreen(this,row.title(),row.report()))).bounds(bookX+box.x(),bookY+box.y(),box.width(),box.height())){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
               boolean hot=isHoveredOrFocused();if(hot)g.fill(getX(),getY(),getX()+width,getY()+height,0x33B99155);
               g.drawString(font,GrimoirePageStyle.ellipsis(font,row.title(),width-8),getX()+3,getY()+2,hot?0xFF743568:0xFF3B2118,false);
               g.drawString(font,GrimoirePageStyle.ellipsis(font,row.subtitle(),width-8),getX()+3,getY()+13,0xFF71533A,false);
               g.drawString(font,GrimoirePageStyle.ellipsis(font,row.metadata(),width-8),getX()+3,getY()+24,0xFF743568,false);
               g.fill(getX()+3,getY()+height-1,getX()+width,getY()+height,0x55CAB585);
            }
         }));
      }
   }
   @Override public void tick(){super.tick();if(snapshot()!=observed)rebuildWidgets();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(rows.size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Field Notes",new String[]{"Research sites","Evidence ledger","Adversary dossiers"}[section]);
      rule(g,17,184);
      String context=section==0?siteSummary():section==1?"Recorded evidence only. Choose a domain; open an entry for its complete record.":adversarySummary();
      copy(g,context,17,192,35,0xFF71533A);
      copy(g,received()?rows.size()+" records | select to read":"Awaiting server records",211,45,11,0xFF743568);
      if(rows.isEmpty())copy(g,!accessible()?"This research service is locked. Return to the Index to review its requirements.":!received()?"Waiting for the server snapshot. REFRESH requests the current records.":emptyMessage(),211,75,165,0xFF71533A);
      previous.active=page>0;next.active=page+1<CompactLeafLayout.pages(rows.size(),4);pageNumber(g,page,rows.size(),4);
      super.renderPage(g,mx,my,tick);
      for(int i=0;i<cards.size();i++)if(cards.get(i).isHoveredOrFocused()){
         Row row=rows.get(page*4+i);deferVisualTooltip(font.split(Component.literal(row.title()+"\n"+row.subtitle()+"\n"+row.metadata()+"\nSelect for full details"),210));
      }
      if(section==1&&visualHover(bookX+17,bookY+125,168,19))deferVisualTooltip(font.split(Component.literal("Domain: "+(domain<0?"All domains":humanize(ResearchLedger.Domain.values()[domain].name()))+". Select to cycle."),210));
   }
   private String siteSummary(){var s=ClientFieldResearchSync.snapshot(book);if(!received())return "World-owned research. Open a site for progress, location and participation.";if(s.readOnly())return "Research data is preserved read-only. No sites or rewards were changed.";return s.sites().stream().filter(x->x.status().name().equals("ACTIVE")).count()+" active | "+s.sites().stream().filter(x->x.status().name().equals("COMPLETED")).count()+" completed\n"+s.sites().stream().map(x->x.school().getNamespace()).distinct().count()+" providers";}
   private String adversarySummary(){var s=ClientArcaneAdversarySync.snapshot(book);if(!received())return "Personally observed encounters. Open a dossier to read known clues and weaknesses.";return s.entries().stream().filter(x->x.status().equals("ACTIVE")).count()+" active | "+s.entries().stream().filter(x->x.status().equals("DEFEATED")).count()+" defeated\n"+s.entries().stream().map(x->x.provider().toString()).distinct().count()+" providers | select to read";}
   private String emptyMessage(){return switch(section){
      case 1->"No evidence has been recorded for this domain. Cast, craft, explore, discover, or complete Field Research to extend the ledger.";
      case 2->"No Arcane Adversaries have been personally observed. Hidden identities, locations, clues and weaknesses remain server-side until you participate in an encounter.";
      default->ClientFieldResearchSync.snapshot(book).readOnly()?"Field Research storage has an unsupported or malformed format and is preserved read-only. Restore a matching backup or inspect the server data; no sites or rewards were changed.":"No Field Research sites are currently known. Operators can begin a survey or defense objective with /arcane_horizons field start.";
   };}
   private List<Row> buildRows(){
      if(!received()||!accessible())return List.of();
      var result=new ArrayList<Row>();
      if(section==0){var s=ClientFieldResearchSync.snapshot(book);for(var site:s.sites()){
         long remaining=site.expiryGameTime()<=0?-1:Math.max(0,site.expiryGameTime()-s.serverGameTime());
         String state=humanize(site.status().name());
         String progress=site.progress()+" / "+site.required()+" | yours "+site.playerContribution();
         String report=site.title()+"\n\n"+site.description()+"\n\nSchool: "+site.school()+"\nProvider: "+site.school().getNamespace()+"\nDefinition: "+site.definitionId()+"\nObjective: "+humanize(site.objective().name())+"\nStatus: "+state+"\nProgress: "+progress+"\nReward: +"+site.insightReward()+" Insight\nExpiry tick: "+site.expiryGameTime()+"\nRemaining at snapshot: "+(remaining<0?"no expiry":remaining+" ticks ("+remaining/1200+" min)")+"\nDimension: "+site.dimension()+"\nPosition: "+site.position().toShortString()+"\nRadius: "+site.radius()+"\nSite: "+site.id()+"\nSnapshot tick: "+s.serverGameTime()+(s.readOnly()?"\n\nPreserved read-only; no sites or rewards were changed.":"");
         result.add(new Row(site.title(),progress,state+" | "+humanize(site.school().getPath()),report));
      }}else if(section==1){var s=ClientResearchLedgerSync.snapshot(book);for(var e:s.entries()){
         String title=humanize(e.domain().name())+" | "+humanize(e.action());
         String amount=(e.amount()>0?"+":"")+e.amount();
         String report=title+"\n\nAction: "+e.action()+"\nDomain: "+e.domain()+"\nProvider: "+e.provider()+"\nSubject: "+e.subject()+"\nAmount: "+amount+"\nDimension: "+e.dimension()+"\nRecorded tick: "+e.gameTime()+"\nSnapshot tick: "+s.serverGameTime()+"\nAge at snapshot: "+Math.max(0,s.serverGameTime()-e.gameTime())/1200+" min\n\nEvidence\n"+e.evidence();
         result.add(new Row(title,e.subject(),amount+" | "+e.provider(),report));
      }}else{var s=ClientArcaneAdversarySync.snapshot(book);for(var e:s.entries()){
         String report=e.name()+"\n\nStatus: "+humanize(e.status())+"\nProvider: "+e.provider()+"\nSchool: "+e.school()+"\nEntity type: "+e.entityType()+"\nEncounter: "+e.id()+"\nDimension: "+e.dimension()+"\nPosition: "+e.position().toShortString()+"\nDistance at snapshot: "+(e.distance()<0?"another dimension":e.distance()+" blocks")+"\nSnapshot tick: "+s.serverGameTime()+"\n\nTraits\n"+joined(e.traits(),"none verified")+"\n\nClues\n"+joined(e.clues(),"research incomplete")+"\n\nWeaknesses\n"+joined(e.weaknesses(),"not established")+"\n\n"+e.explanation();
         result.add(new Row(e.name(),humanize(e.status())+" | "+humanize(e.school().getPath()),e.provider().toString(),report));
      }}
      return List.copyOf(result);
   }
   private static String joined(List<String> values,String empty){return values.isEmpty()?empty:String.join("\n",values);}
   private static String humanize(String value){String s=value.replace('_',' ').toLowerCase(Locale.ROOT);return s.isEmpty()?s:Character.toUpperCase(s.charAt(0))+s.substring(1);}
}

