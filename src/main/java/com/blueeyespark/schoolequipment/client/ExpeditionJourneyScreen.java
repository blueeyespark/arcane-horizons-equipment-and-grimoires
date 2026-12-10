package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** One coherent dossier: next action, retained route evidence and preparation rules. */
public final class ExpeditionJourneyScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return book;}

   private final Screen parent;private final UUID book;private UUID request,painted;private ExpeditionJourneySnapshotPacket snapshot;
   private int pending,cooldown,knownRevision,offset;private Button action,refresh,previous,next;private String status="Reading expedition evidence...";private List<FormattedCharSequence> lines=List.of();
   public ExpeditionJourneyScreen(Screen parent,UUID book){super(Component.literal("Expedition Journey"));this.parent=parent;this.book=book;}
   public void applySnapshot(ExpeditionJourneySnapshotPacket reply){if(pending<=0||!reply.matches(book,request)||reply.view().phase()!=ExpeditionJourneys.Phase.UNAVAILABLE&&reply.view().revision()<knownRevision)return;pending=0;request=null;painted=null;snapshot=reply;knownRevision=Math.max(knownRevision,reply.view().revision());offset=0;status=reply.notice();}
   private RequestExpeditionJourneyPacket.Action nextAction(){if(snapshot==null)return RequestExpeditionJourneyPacket.Action.REQUEST;return switch(snapshot.view().phase()){case NOT_STARTED->RequestExpeditionJourneyPacket.Action.BEGIN;case PREPARE->RequestExpeditionJourneyPacket.Action.PREPARE;case DEBRIEF->RequestExpeditionJourneyPacket.Action.DEBRIEF;default->RequestExpeditionJourneyPacket.Action.REQUEST;};}
   private void send(RequestExpeditionJourneyPacket.Action action){
      if(pending>0||cooldown>0)return;if(action!=RequestExpeditionJourneyPacket.Action.REQUEST&&(snapshot==null||!snapshot.requestId().equals(painted)||action!=nextAction()))return;
      if(action==RequestExpeditionJourneyPacket.Action.DEBRIEF&&!hasShiftDown()){status="Review the evidence, then Shift-click FILE REPORT to confirm.";return;}
      int revision=action==RequestExpeditionJourneyPacket.Action.REQUEST?0:snapshot.view().revision();request=UUID.randomUUID();pending=60;cooldown=10;painted=null;snapshot=null;offset=0;status="Waiting for server-confirmed expedition state...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestExpeditionJourneyPacket(book,request,action,revision));
   }
   @Override protected void initPage(){
      beginBook();painted=null;bookButton("RETURN",17,255,76,this::onClose);
      action=bookButton("BEGIN",17,45,168,()->send(nextAction()));refresh=bookButton("REFRESH JOURNEY",17,231,168,()->send(RequestExpeditionJourneyPacket.Action.REQUEST));
      bookButton("KIT GUIDE",17,80,168,()->{request=null;pending=0;snapshot=null;painted=null;cooldown=0;minecraft.setScreen(new GrimoireReadingScreen(this,"Expedition Kit Guide","Open Index > Overview > BUILD PLANNING to create a named equipment and supplies plan. Add food and armor goals, then inspect MATERIALS and GUIDE for supported acquisition routes.\n\nOpen Index > Casting Loadout to equip a learned native spell in the investigated school. Return to Expedition Journey and choose CHECK KIT after preparing.\n\nThe kit check reads your actual native armor value, four nourishing food items in main inventory and the investigated school loadout. Planned goals alone do not satisfy readiness. Nothing is consumed."));});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(pending==0&&cooldown==0)send(RequestExpeditionJourneyPacket.Action.REQUEST);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/18+delta,lines.size(),18)*18;}
   private String report(){
      String rules="\n\nROUTE RULES\nUse the default authored Survey, Casting and Defense sites shown in Index > Field Notes. Sites are supplied by the world operator/modpack; this page does not generate them. Each site must be created after its preceding journey step, completed with your positive participation, and have a distinct site ID. Casting and Defense must match your Survey's school and dimension. Out-of-order, older, expired, active or unrelated sites are not banked.\n\nPREPARATION CHECK\nAfter Survey, return to its dimension. Select that school in the Grimoire and place at least one learned, enabled native Iron spell in its Casting Loadout. Have at least 1 native armor attribute and 4 nourishing food items in main inventory. CHECK KIT snapshots readiness without consuming anything. It does not promise enough mana, cooldown readiness or permission from every foreign mod. KIT GUIDE explains how Build Planning helps organize missing equipment and supplies.\n\nTHE FINAL REPORT\nAfter verified Defense, review the evidence and Shift-click FILE REPORT. The world/player record survives book switching and reloads; this journey is completed once. Native research, mastery, spells and currencies are unchanged. The older three-site contract continues independently.";
      if(snapshot==null)return status+"\n\nNo journey state is confirmed."+rules;var v=snapshot.view();String next=switch(v.phase()){
         case NOT_STARTED->"Choose BEGIN, then investigate a new Survey site.";
         case INVESTIGATE->"Investigate: complete a Survey site created after enrollment, in a school with an enabled native Iron spell. Unsupported provider schools do not lock your route.";
         case PREPARE->"Prepare your kit for the recorded school/dimension, then CHECK KIT.";
         case PRACTICE->"Gather practical evidence: complete a new matching Casting site after your kit check.";
         case RESOLVE->"Resolve the expedition: complete a new matching Defense site created after Casting.";
         case DEBRIEF->"Review your three site records and kit evidence, then Shift-click FILE REPORT.";
         case COMPLETE->"Expedition report complete. All five journey steps are retained.";
         case UNAVAILABLE->"Journey data unavailable. Existing evidence is preserved; no progress is confirmed.";
      };
      var text=new StringBuilder("NEXT STEP\n"+next+"\n");if(v.acceptedAt()>0)text.append("Enrolled at tick ").append(v.acceptedAt()).append('\n');
      for(int i=0;i<v.proofs().size();i++){var p=v.proofs().get(i);text.append("\n").append(i==0?"INVESTIGATION":i==1?"PRACTICE":"RESOLUTION").append("\n").append(p.definition()).append("\nSchool: ").append(p.school()).append("\n").append(p.dimension()).append(" | ").append(p.position().toShortString()).append("\nSite ").append(p.site()).append("\nCreated ").append(p.created()).append(" | completed ").append(p.tick()).append('\n');}
      if(v.kit()!=null){var k=v.kit();text.append("\nVERIFIED KIT\nNative armor: ").append(String.format(Locale.ROOT,"%.2f",k.armor())).append("\nNourishing food: ").append(k.food()).append("\nLoadout spell: ").append(k.spell()).append("\nChecked at tick ").append(k.tick()).append("; items were not consumed.\n");}
      if(v.finishedAt()>0)text.append("\nREPORT FILED | tick ").append(v.finishedAt()).append('\n');return text+rules;
   }
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(pending>0&&--pending==0){request=null;painted=null;snapshot=null;status="No response. REFRESH before acting; late replies are ignored.";}}
   @Override public void onClose(){request=null;pending=0;snapshot=null;painted=null;if(parent instanceof MasterGrimoireScreen master)master.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Expedition Journey","Route & retained evidence");lines=font.split(Component.literal(report()),168);offset=CompactLeafLayout.page(offset/18,lines.size(),18)*18;int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      var v=pending==0&&snapshot!=null?snapshot.view():null;int done=v==null||v.phase()==ExpeditionJourneys.Phase.UNAVAILABLE?0:Math.max(0,v.phase().ordinal()-1);
      copy(g,"Journey: "+(v==null?"Not confirmed":v.phase().name().replace('_',' '))+"\n\nSteps: "+(v==null?"--":done+" / 5")+"\nField records: "+(v==null?"--":v.proofs().size()+" / 3")+"\nKit: "+(v==null?"Not confirmed":v.kit()==null?"Not verified":"Verified"),17,120,99,0xFF71533A);
      painted=v==null?null:snapshot.requestId();var nextAction=nextAction();action.setMessage(Component.literal(nextAction==RequestExpeditionJourneyPacket.Action.BEGIN?"BEGIN":nextAction==RequestExpeditionJourneyPacket.Action.PREPARE?"CHECK KIT":nextAction==RequestExpeditionJourneyPacket.Action.DEBRIEF?"FILE REPORT (SHIFT)":"FIELDWORK"));action.active=pending==0&&cooldown==0&&v!=null&&nextAction!=RequestExpeditionJourneyPacket.Action.REQUEST;refresh.active=pending==0&&cooldown==0;previous.active=offset>0;next.active=end<lines.size();pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(action.isHoveredOrFocused()||refresh.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(action.isHoveredOrFocused()&&nextAction==RequestExpeditionJourneyPacket.Action.DEBRIEF?"Shift-click to file the verified report. No currency or native progression is granted.":status),210));
   }
}
