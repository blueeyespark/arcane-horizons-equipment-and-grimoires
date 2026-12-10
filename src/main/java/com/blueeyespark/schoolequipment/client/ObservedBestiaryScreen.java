package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Frozen observations of actual specimens; never a guessed species-wide weakness table. */
public final class ObservedBestiaryScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private enum Filter {ALL,FIRE_IMMUNE,UNDEAD}
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,paintedRequest;
   private ObservedBestiary.Entry painted;
   private int paintedRevision;
   private BestiarySnapshotPacket snapshot;
   private int knownRevision,pending,index,textOffset;
   private Filter filter=Filter.ALL;
   private EditBox search;
   private Button study,remove,refresh,previous,next,textPrevious,textNext;
   private final Map<Filter,Button> filters=new EnumMap<>(Filter.class);
   private List<FormattedCharSequence> lines=List.of();
   private BestiarySnapshotPacket wrappedSnapshot;private ObservedBestiary.Entry wrappedEntry;
   private int wrappedWidth=-1;private String wrappedStatus;
   private String status="Requesting your observed specimens...";
   private static final String STUDY_HELP="Look at a living creature before opening the book, then STUDY. The server studies its current aim within 6 blocks, before a solid obstruction. Players are excluded. No target ID or traits are supplied by the client.";

   public ObservedBestiaryScreen(Screen parent,UUID bookId){super(Component.literal("Observed Bestiary"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   public void applySnapshot(BestiarySnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());resetSelection();
      status=ResearchTrophies.clean(packet.notice());
      if(status.isEmpty())status=packet.readOnly()?"Bestiary unavailable or preserved read-only.":"Server-confirmed specimen observations; no weaknesses are inferred.";
   }
   private void clearPainted(){painted=null;paintedRequest=null;}
   private void resetSelection(){index=0;textOffset=0;lines=List.of();invalidateReport();clearPainted();}
   private void invalidateReport(){wrappedSnapshot=null;wrappedEntry=null;wrappedWidth=-1;wrappedStatus=null;}
   private void wrapReport(ObservedBestiary.Entry entry){
      if(wrappedWidth==168&&wrappedSnapshot==snapshot&&wrappedEntry==entry&&Objects.equals(wrappedStatus,status))return;
      lines=font.split(Component.literal(report(entry)),168);wrappedWidth=168;wrappedSnapshot=snapshot;wrappedEntry=entry;wrappedStatus=status;
   }
   private void remove(){
      if(!hasShiftDown()){status="Hold Shift and click REMOVE to delete this type's recorded specimens.";return;}
      if(pending>0||snapshot==null||snapshot.readOnly()||painted==null||!painted.equals(current())||!snapshot.requestId().equals(paintedRequest)||paintedRevision!=snapshot.revision())return;
      UUID nextRequest=UUID.randomUUID();var packet=new RequestBestiaryPacket(bookId,nextRequest,RequestBestiaryPacket.Action.REMOVE,paintedRevision,painted.entityType().toString());
      requestId=nextRequest;pending=60;snapshot=null;resetSelection();status="Removing your recorded type; waiting for server confirmation.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private String name(ObservedBestiary.Entry entry){
      try{return BuiltInRegistries.ENTITY_TYPE.getOptional(entry.entityType()).map(type->ResearchTrophies.clean(Component.translatable(type.getDescriptionId()).getString())).filter(value->!value.isEmpty()).orElse(entry.entityType().toString());}
      catch(RuntimeException|LinkageError unsafeProvider){return entry.entityType().toString();}
   }
   private boolean fireSeen(ObservedBestiary.Entry entry){return entry.specimens().stream().anyMatch(ObservedBestiary.Specimen::fireImmune);}
   private boolean undeadSeen(ObservedBestiary.Entry entry){return entry.specimens().stream().anyMatch(sample->sample.mobKind()==ObservedBestiary.MobKind.UNDEAD);}
   private List<ObservedBestiary.Entry> filtered(){
      if(snapshot==null||snapshot.readOnly())return List.of();
      String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      return snapshot.entries().stream().filter(entry->filter==Filter.ALL||filter==Filter.FIRE_IMMUNE&&fireSeen(entry)||filter==Filter.UNDEAD&&undeadSeen(entry))
         .filter(entry->{String traits=String.join(" ",entry.specimens().stream().map(sample->sample.mobKind().name()+" "+(sample.fireImmune()?"fire immune":"not fire immune")).toList());return query.isEmpty()||(name(entry)+" "+entry.entityType()+" "+traits).toLowerCase(Locale.ROOT).contains(query);}).toList();
   }
   private ObservedBestiary.Entry current(){var entries=filtered();if(entries.isEmpty())return null;index=Math.min(index,entries.size()-1);return entries.get(index);}
   private void send(RequestBestiaryPacket.Action action){
      if(pending>0)return;
      UUID nextRequest=UUID.randomUUID();RequestBestiaryPacket packet;
      try{packet=new RequestBestiaryPacket(bookId,nextRequest,action);}catch(IllegalArgumentException invalid){status="Bestiary request could not be validated. Return to the book and retry.";return;}
      requestId=nextRequest;pending=60;snapshot=null;resetSelection();
      status=action==RequestBestiaryPacket.Action.STUDY?"Studying the server's current target; waiting for confirmation...":"Requesting your observed specimens...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private String report(ObservedBestiary.Entry entry){
      if(entry==null)return snapshot==null?status:snapshot.readOnly()?"Your bestiary is unavailable or preserved read-only. No specimen records are confirmed."
         :!search.getValue().isBlank()?"No observed creature types match this search.":filter==Filter.FIRE_IMMUNE?"No sampled specimen has a recorded native fire-immune trait. Other magical resistances are not inferred.":filter==Filter.UNDEAD?"No sampled specimen has a recorded native undead group.":"No specimens have been studied yet.\n\n"+STUDY_HELP;
      StringBuilder out=new StringBuilder(name(entry)).append('\n').append(entry.entityType()).append("\n\n").append(entry.specimens().size()).append(" / 8 retained specimens\n");
      if(fireSeen(entry))out.append("Native fire immunity was seen on at least one sampled specimen. This does not establish the trait for every member of this creature type.\n");
      else out.append("None of these sampled specimens exposed the native fire-immune trait. This does not prove a damage vulnerability.\n");
      if(entry.specimens().stream().anyMatch(sample->sample.fireImmune())&&entry.specimens().stream().anyMatch(sample->!sample.fireImmune()))out.append("Mixed fire-immunity traits were observed among these specimens.\n");
      int number=0;for(var sample:entry.specimens()){
         out.append("\nSPECIMEN ").append(++number).append("\nNative fire immune: ").append(sample.fireImmune()?"yes":"no")
            .append("\nNative mob group: ").append(sample.mobKind().name().toLowerCase(Locale.ROOT))
            .append("\nObserved maximum health: ").append(Float.toString(sample.maxHealth()))
            .append("\nObserved armor value: ").append(sample.armor()).append("\nObserved at game tick ").append(sample.observedAt()).append('\n');
         out.append("\n").append(NativeDefenseReadings.text(sample.defenses())).append("\n");
         out.append("\nCOMBAT EVIDENCE\n");
         if(!snapshot.combatAvailable())out.append("Combat history is unavailable; no outcome is inferred.\n");
         else{var proofs=snapshot.combat().stream().filter(proof->proof.specimen().equals(sample.entityId())&&proof.creature().equals(entry.entityType())).toList();
            if(proofs.isEmpty())out.append("No confirmed spell hit retained for this specimen. After studying it, use a supported damaging spell with the Grimoire carried, then REFRESH. Supported sources are native casts directly attributed to you and your owned native spell projectiles. One first hit per school is retained.\n");
            for(var proof:proofs)out.append(BestiaryCombatEvidence.text(proof)).append("\n\n");
         }
      }
      return out.append("\nSCOPE\nThese are frozen server observations of individual creatures, including their state when studied. Armor is not converted into a resistance percentage. Native mob groups do not prove weaknesses. Native school coefficients use the verified Iron engine API when available. Confirmed spell hits are recorded separately with observed health loss and the native coefficient at the hit. Their combination does not isolate every damage modifier or prove a species-wide weakness. Unsupported interactions remain unknown.\n\nRevisiting the same specimen does not overwrite its first observation. Studying grants no spells, mastery, items, or rewards.").toString();
   }
   @Override protected void initPage(){
      invalidateReport();String query=search==null?"":search.getValue();beginBook();clearPainted();filters.clear();bookButton("RETURN",17,255,76,this::onClose);bookButton("STUDY HELP",105,255,80,()->minecraft.setScreen(new GrimoireReadingScreen(this,"Studying specimens",STUDY_HELP)));
      for(var value:Filter.values())filters.put(value,bookTab(value==Filter.FIRE_IMMUNE?"FIRE TRAIT":value.name(),17,45+value.ordinal()*22,168,()->filter==value,()->{filter=value;resetSelection();}));
      search=new GrimoireEditBox(font,bookX+23,bookY+126,156,16,Component.literal("Search observed creatures"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search observed creatures..."));search.setValue(query);search.setResponder(value->resetSelection());addRenderableWidget(search);
      study=bookButton("STUDY AIMED CREATURE",17,155,168,()->send(RequestBestiaryPacket.Action.STUDY));remove=bookButton("REMOVE TYPE (SHIFT)",17,180,168,this::remove);refresh=bookButton("REFRESH SPECIMENS",17,231,168,()->send(RequestBestiaryPacket.Action.REQUEST));
      previous=bookButton("<",17,205,22,()->{index=Math.max(0,index-1);textOffset=0;clearPainted();});next=bookButton(">",163,205,22,()->{index=Math.min(Math.max(0,filtered().size()-1),index+1);textOffset=0;clearPainted();});textPrevious=bookButton("<",211,255,22,()->turn(-1));textNext=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&requestId==null&&pending==0)send(RequestBestiaryPacket.Action.REQUEST);
   }
   private void turn(int delta){textOffset=CompactLeafLayout.page(textOffset/18+delta,lines.size(),18)*18;}
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;resetSelection();status="Response not received. REFRESH to verify; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;snapshot=null;resetSelection();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,textOffset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Observed Bestiary","Specimen evidence");boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();var entry=current();var entries=filtered();
      painted=ready?entry:null;paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();remove.active=ready&&entry!=null;filters.forEach((value,b)->b.active=pending==0);search.active=pending==0;search.setEditable(search.active);study.active=ready;refresh.active=pending==0;GrimoirePageStyle.panel(g,bookX+17,bookY+120,168,27);
      wrapReport(entry);textOffset=CompactLeafLayout.page(textOffset/18,lines.size(),18)*18;int end=Math.min(lines.size(),textOffset+18);for(int i=textOffset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-textOffset)*11);
      previous.active=pending==0&&index>0;next.active=pending==0&&index+1<entries.size();textPrevious.active=textOffset>0;textNext.active=end<lines.size();String range=ready?(entries.isEmpty()?"No types":"Type "+(index+1)+" / "+entries.size()):"Awaiting evidence";GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,range,110),bookX+101,bookY+210,0xFF743568);pageNumber(g,textOffset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(study.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(STUDY_HELP),210));if(remove.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Shift-click to delete your retained specimens of this type and free one of 64 type slots. Other players are unchanged."),210));if(filters.get(Filter.FIRE_IMMUNE).isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("At least one sampled specimen exposed native fire immunity. This does not establish a species-wide trait or measured damage resistance."),210));if(filters.get(Filter.UNDEAD).isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("At least one sampled specimen exposed a native undead mob group. No healing or damage vulnerability is inferred."),210));if(refresh.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
