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
public final class SupportLessonsScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId,paintedRequest;private SupportLessonsSnapshotPacket snapshot;
   private int pending,knownRevision,offset;
   private Button accept,refresh,previous,next,trial;
   private SupportLessons.Kind kind=SupportLessons.Kind.HEALER;
   private List<FormattedCharSequence> lines=List.of();
   private String status="Requesting practical trial evidence...";
   public SupportLessonsScreen(Screen parent,UUID bookId){super(Component.literal("Support Lessons"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(SupportLessonsSnapshotPacket packet){
      if(pending<=0||packet.kind()!=kind||!packet.matches(bookId,requestId)||packet.view().phase()!=SupportLessons.Phase.UNAVAILABLE&&packet.view().revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;paintedRequest=null;knownRevision=Math.max(knownRevision,packet.view().revision());offset=0;status=packet.notice();
   }
   private void send(boolean enrolling){
      if(pending>0)return;
      if(enrolling&&(snapshot==null||snapshot.view().phase()!=SupportLessons.Phase.NOT_STARTED||!snapshot.requestId().equals(paintedRequest)))return;
      requestId=UUID.randomUUID();pending=60;paintedRequest=null;
      var packet=new RequestSupportLessonsPacket(bookId,requestId,enrolling?RequestSupportLessonsPacket.Action.ACCEPT:RequestSupportLessonsPacket.Action.REQUEST,enrolling?snapshot.view().revision():0,kind);
      snapshot=null;offset=0;status=enrolling?"Waiting for the server to confirm enrollment...":"Refreshing confirmed practical evidence...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      beginBook();paintedRequest=null;bookButton("RETURN",17,255,76,this::onClose);
      trial=bookButton("CHOOSE TRIAL",17,45,168,()->{kind=kind==SupportLessons.Kind.HEALER?SupportLessons.Kind.WARDEN:SupportLessons.Kind.HEALER;snapshot=null;requestId=null;paintedRequest=null;knownRevision=0;offset=0;send(false);});
      accept=bookButton("ENROLL",17,80,168,()->send(true));refresh=bookButton("REFRESH EVIDENCE",17,231,168,()->send(false));
      
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(pending==0)send(false);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/18+delta,lines.size(),18)*18;}
   private String report(){
      String rules="\n\n"+kind.title.toUpperCase(Locale.ROOT)+"\n"+kind.goal+"\n\n"+(kind==SupportLessons.Kind.HEALER
         ?"Recipients must be non-hostile and at or below half maximum health. One native heal must restore at least min(4, 25% of maximum health), with an actual matching health gain. Self-healing can supply the player type. No exact spell ID is available from this native event; the school is recorded. Full-health casts, generic healing, effigy resets and ambiguous/mixed healing windows do not count."
         :"Cast native Oakskin after enrollment with the identified book carried. Survive actual damaging attacks from three distinct hostile types while that owned effect reduces the native hurt-stage amount. Actual health loss must confirm the attack. The stored reduction is the native handler's amount change, not final health saved after armor or other modifiers. Potion-granted buffs, friendly attacks, canceled/ambiguous hits and reduced events without an actual hit do not count.")
         +"\n\nCarry the same identified Master Grimoire through confirmation. Each lesson keeps a private durable enrollment and three distinct subject/type records. Repeating a recorded type does not advance it. Native research, mastery, spell levels and currencies remain unchanged. Completion records are lessons, with no automatic Insight reward. Unsupported providers require integration. REFRESH after practice.";
      if(snapshot==null)return status+"\n\nNo enrollment or progress is confirmed."+rules;
      var view=snapshot.view();if(view.phase()==SupportLessons.Phase.UNAVAILABLE)return "LESSON DATA UNAVAILABLE\n"+status+rules;
      var out=new StringBuilder(kind.title.toUpperCase(Locale.ROOT)+" | "+view.phase()+"\n"+view.proofs().size()+" / 3 distinct creature types\n");
      if(view.phase()!=SupportLessons.Phase.NOT_STARTED)out.append("Enrolled at game tick ").append(view.acceptedAt()).append("\n");
      for(var proof:view.proofs())out.append("\n").append(proof.creature()).append("\n").append(kind.sourceLabel).append(": ").append(proof.source()).append("\n").append(kind.amountLabel).append(": ").append(String.format(Locale.ROOT,"%.3f",proof.amount())).append("\nConfirmed outcome tick: ").append(proof.tick()).append("\n");
      return out+"\n"+status+rules;
   }
   @Override public void tick(){super.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;paintedRequest=null;status="Response not received. REFRESH before enrolling; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;snapshot=null;paintedRequest=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Support Lessons","Evidence & requirements");lines=font.split(Component.literal(report()),168);offset=CompactLeafLayout.page(offset/18,lines.size(),18)*18;int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      boolean ready=pending==0&&snapshot!=null&&snapshot.view().phase()!=SupportLessons.Phase.UNAVAILABLE;paintedRequest=ready?snapshot.requestId():null;
      trial.active=pending==0;trial.setMessage(Component.literal(GrimoirePageStyle.ellipsis(font,kind.title+" >",156)));accept.active=ready&&snapshot.view().phase()==SupportLessons.Phase.NOT_STARTED;refresh.active=pending==0;previous.active=offset>0;next.active=end<lines.size();
      copy(g,ready?snapshot.view().phase().name().replace('_',' ')+"\n"+snapshot.view().proofs().size()+" / 3 confirmed types":"Evidence not confirmed",17,120,33,0xFF743568);
      copy(g,"Enroll before practice. Demonstrate real healing or an owned Oakskin defense against distinct creature types.",17,157,66,0xFF71533A);pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));if(trial.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(kind.title),210));
   }
}
