package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Practical proof is read from the server; the client can only request enrollment. */
public final class PracticalTrialsScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId,paintedRequest;private PracticalTrialsSnapshotPacket snapshot;
   private int pending,knownRevision,offset;
   private Button accept,refresh,previous,next,trial;
   private PracticalTrials.Kind kind=PracticalTrials.Kind.FINISHER;
   private List<FormattedCharSequence> lines=List.of();
   private String status="Requesting practical trial evidence...";
   public PracticalTrialsScreen(Screen parent,UUID bookId){super(Component.literal("Practical Mastery Trials"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(PracticalTrialsSnapshotPacket packet){
      if(pending<=0||packet.kind()!=kind||!packet.matches(bookId,requestId)||packet.view().phase()!=PracticalTrials.Phase.UNAVAILABLE&&packet.view().revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;paintedRequest=null;knownRevision=Math.max(knownRevision,packet.view().revision());offset=0;status=packet.notice();
   }
   private void send(boolean enrolling){
      if(pending>0)return;
      if(enrolling&&(snapshot==null||snapshot.view().phase()!=PracticalTrials.Phase.NOT_STARTED||!snapshot.requestId().equals(paintedRequest)))return;
      requestId=UUID.randomUUID();pending=60;paintedRequest=null;
      var packet=new RequestPracticalTrialsPacket(bookId,requestId,enrolling?RequestPracticalTrialsPacket.Action.ACCEPT:RequestPracticalTrialsPacket.Action.REQUEST,enrolling?snapshot.view().revision():0,kind);
      snapshot=null;offset=0;status=enrolling?"Waiting for the server to confirm enrollment...":"Refreshing confirmed practical evidence...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      beginBook();paintedRequest=null;bookButton("RETURN",17,255,76,this::onClose);
      trial=bookButton("CHOOSE TRIAL",17,45,168,()->{kind=kind==PracticalTrials.Kind.FINISHER?PracticalTrials.Kind.MARKSMAN:PracticalTrials.Kind.FINISHER;snapshot=null;requestId=null;paintedRequest=null;knownRevision=0;offset=0;send(false);});
      accept=bookButton("ENROLL",17,80,168,()->send(true));refresh=bookButton("REFRESH EVIDENCE",17,231,168,()->send(false));
      bookButton("SUPPORT LESSONS",17,105,168,()->{requestId=null;pending=0;snapshot=null;paintedRequest=null;minecraft.setScreen(new SupportLessonsScreen(this,bookId));});
      bookButton("CONTRACTS",17,130,168,()->{if(parent instanceof ResearchContractsScreen){onClose();return;}requestId=null;pending=0;paintedRequest=null;minecraft.setScreen(new ResearchContractsScreen(this,bookId));});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(pending==0)send(false);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/18+delta,lines.size(),18)*18;}
   private String report(){
      String objective=kind==PracticalTrials.Kind.FINISHER
         ?"Defeat three distinct hostile creature types with native Iron's spell damage. The server rejects canceled deaths and revived targets."
         :"Land a damaging native Iron's spell projectile on three distinct hostile creature types. The projectile must belong to you and be present in the world when it hits. A kill is not required. The server confirms net target health loss after the tick; canceled hits, fully healed damage and multiple damage proposals on the same target before confirmation do not count.";
      String rules="\n\n"+kind.title.toUpperCase(Locale.ROOT)+"\n"+objective+"\n\nEnroll separately in each trial before earning evidence. Carry the same identified Master Grimoire through outcome confirmation. Compatible addons require registered native spell damage; Marksman additionally requires native projectile ownership.\n\nPlayers, allies, friendly creatures, practice effigies, generic weapons and unsupported sources do not count. Repeat creatures of an already recorded type do not add progress. Cast counts alone never prove a hit.\n\nREFRESH after combat. Each trial keeps its own private, saved enrollment and three outcome records. Switching trials does not reset either one. These records do not grant native mastery, spell levels or Insight, and do not bypass research. Open SUPPORT for native Healer and Oakskin Warden lessons, with separate enrollment and durable outcome records.";
      if(snapshot==null)return status+"\n\nNo enrollment or progress is confirmed."+rules;
      var view=snapshot.view();if(view.phase()==PracticalTrials.Phase.UNAVAILABLE)return "TRIAL DATA UNAVAILABLE\n"+status+rules;
      StringBuilder out=new StringBuilder(kind.title.toUpperCase(Locale.ROOT)+" | "+view.phase()+"\n"+view.proofs().size()+" / 3 distinct hostile types\n");
      if(view.phase()!=PracticalTrials.Phase.NOT_STARTED)out.append("Enrolled at game tick ").append(view.acceptedAt()).append("\n");
      for(var proof:view.proofs())out.append("\n").append(proof.creature()).append("\nSpell: ").append(proof.spell()).append("\nConfirmed outcome tick: ").append(proof.tick()).append("\n");
      return out+"\n"+status+rules;
   }
   @Override public void tick(){super.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;paintedRequest=null;status="Response not received. REFRESH before enrolling; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;snapshot=null;paintedRequest=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Practical Trials","Evidence & requirements");lines=font.split(Component.literal(report()),168);offset=CompactLeafLayout.page(offset/18,lines.size(),18)*18;int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      boolean ready=pending==0&&snapshot!=null&&snapshot.view().phase()!=PracticalTrials.Phase.UNAVAILABLE;paintedRequest=ready?snapshot.requestId():null;
      trial.active=pending==0;trial.setMessage(Component.literal(GrimoirePageStyle.ellipsis(font,kind.title+" >",156)));accept.active=ready&&snapshot.view().phase()==PracticalTrials.Phase.NOT_STARTED;refresh.active=pending==0;previous.active=offset>0;next.active=end<lines.size();
      copy(g,ready?snapshot.view().phase().name().replace('_',' ')+"\n"+snapshot.view().proofs().size()+" / 3 confirmed types":"Evidence not confirmed",17,165,33,0xFF743568);
      if(visualHover(bookX+17,bookY+165,168,59))deferVisualTooltip(font.split(Component.literal("Enroll, then demonstrate the required native spell outcomes. Cast totals alone do not prove a successful trial."),210));pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));if(trial.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(kind.title),210));
   }
}
