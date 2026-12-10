package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Consented lessons expose only the agreed citation, not the student's earlier trial records. */
public final class MentorshipScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private MentorshipSnapshotPacket snapshot;private Mentorship.Row painted;
   private UUID requestId,paintedRequest;private int knownRevision,paintedRevision,pending,index,offset;
   private Button textPrevious,textNext;private EditBox target;private Button invite,accept,review,leave,previous,next,refresh,trial;
   private PracticalTrials.Kind kind=PracticalTrials.Kind.FINISHER;
   private String status="Loading your mentorship records...";private List<FormattedCharSequence> lines=List.of();
   public MentorshipScreen(Screen parent,UUID bookId){super(Component.literal("Mentorship"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   private void clearPainted(){painted=null;paintedRequest=null;}
   private Mentorship.Row current(){if(snapshot==null||snapshot.readOnly()||snapshot.rows().isEmpty())return null;index=Math.min(index,snapshot.rows().size()-1);return snapshot.rows().get(index);}
   public void applySnapshot(MentorshipSnapshotPacket packet){
      if(pending<=0||packet.kind()!=kind||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      pending=0;requestId=null;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());offset=0;clearPainted();status=packet.notice();
   }
   private boolean validPainted(){return pending==0&&snapshot!=null&&!snapshot.readOnly()&&painted!=null&&painted.equals(current())&&paintedRevision==snapshot.revision()&&snapshot.requestId().equals(paintedRequest);}
   private boolean actor(UUID actor){return minecraft.player!=null&&minecraft.player.getUUID().equals(actor);}
   private void send(RequestMentorshipPacket.Action action){
      if(pending>0)return;
      if(action==RequestMentorshipPacket.Action.INVITE){
         if(snapshot==null||snapshot.readOnly()||!snapshot.eligibilityAvailable()||!snapshot.mentorEligible())return;
         if(!target.getValue().matches("[A-Za-z0-9_]{1,16}")){status="Enter the nearby student's exact online player name.";return;}
      }else if(action!=RequestMentorshipPacket.Action.REQUEST&&!validPainted())return;
      if((action==RequestMentorshipPacket.Action.LEAVE||action==RequestMentorshipPacket.Action.REVIEW||action==RequestMentorshipPacket.Action.CLAIM)&&!hasShiftDown()){
         status=action==RequestMentorshipPacket.Action.LEAVE?"Hold Shift and click LEAVE to remove this unfinished lesson.":action==RequestMentorshipPacket.Action.CLAIM?"Hold Shift and click CLAIM to receive your one-time role/type reward.":"Hold Shift and click REVIEW to file the student's new practical citation.";return;
      }
      UUID nextRequest=UUID.randomUUID();var packet=new RequestMentorshipPacket(bookId,nextRequest,action,action==RequestMentorshipPacket.Action.REQUEST?0:knownRevision,
         action==RequestMentorshipPacket.Action.REQUEST||action==RequestMentorshipPacket.Action.INVITE?Mentorship.NONE:painted.id(),action==RequestMentorshipPacket.Action.INVITE?target.getValue():"",kind);
      requestId=nextRequest;pending=60;clearPainted();if(action==RequestMentorshipPacket.Action.REQUEST)snapshot=null;
      status=action==RequestMentorshipPacket.Action.REQUEST?"Refreshing private mentorship records...":"Waiting for the server to verify this lesson change.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      String name=target==null?"":target.getValue();beginBook();clearPainted();bookButton("RETURN",17,255,76,this::onClose);
      target=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Nearby student name"));target.setBordered(false);target.setTextColor(0xFF3B2118);target.setMaxLength(16);target.setHint(Component.literal("Nearby student name"));target.setValue(name);addRenderableWidget(target);
      invite=bookButton("INVITE STUDENT",17,80,168,()->send(RequestMentorshipPacket.Action.INVITE));trial=bookButton("FINISHER >",17,105,168,()->{kind=kind==PracticalTrials.Kind.FINISHER?PracticalTrials.Kind.MARKSMAN:PracticalTrials.Kind.FINISHER;index=0;offset=0;snapshot=null;clearPainted();send(RequestMentorshipPacket.Action.REQUEST);});
      accept=bookButton("ACCEPT LESSON",17,130,168,()->send(RequestMentorshipPacket.Action.ACCEPT));review=bookButton("REVIEW (SHIFT)",17,155,168,()->send(painted!=null&&painted.phase()==Mentorship.Phase.COMPLETE?RequestMentorshipPacket.Action.CLAIM:RequestMentorshipPacket.Action.REVIEW));leave=bookButton("LEAVE (SHIFT)",17,180,168,()->send(RequestMentorshipPacket.Action.LEAVE));
      previous=bookButton("<",211,45,22,()->choose(-1));next=bookButton(">",357,45,22,()->choose(1));refresh=bookButton("REFRESH LESSONS",17,231,168,()->send(RequestMentorshipPacket.Action.REQUEST));
      textPrevious=bookButton("<",211,255,22,()->turn(-1));textNext=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&pending==0)send(RequestMentorshipPacket.Action.REQUEST);
   }
   private void choose(int delta){index=Math.max(0,Math.min(snapshot==null?0:snapshot.rows().size()-1,index+delta));offset=0;clearPainted();}
   private void turn(int delta){offset=CompactLeafLayout.page(offset/15+delta,lines.size(),15)*15;}
   private String report(Mentorship.Row row){
      String outcome=kind==PracticalTrials.Kind.FINISHER?"native spell defeat":"damaging native spell projectile hit";
      String how="\n\nHOW THE LESSON WORKS\nThe mentor must complete "+kind.title+" in Practical Trials. Invite a nearby book user who still has evidence to earn in that same trial. Both players must be online and within 32 blocks in the same dimension for invitation, acceptance and review.\n\nThe student chooses ACCEPT to share one future lesson citation. Enroll in the matching trial if needed, then earn a new "+outcome+" after the acceptance game tick. Earlier and same-tick outcomes do not count. Other trial types never substitute for this lesson.\n\nThe nearby mentor holds Shift and chooses REVIEW to cite that new student-owned proof. Completion records the lesson. Each participant may then Shift-CLAIM a small Insight reward: 25 for mentoring or 15 for studying, once per role and trial type in this world. Another student, book, reload or repeated citation cannot repeat that role/type award. Native mastery, spell levels and permissions are unchanged. Earlier student proof identities stay private.\n\nInvitations expire after five game minutes. Either participant can Shift-LEAVE an unfinished invitation or lesson. Completed evidence cannot be reset. A mentor retains four lessons total; a student retains one lesson per trial kind. Switch the trial selector to see the other lesson type.";
      if(snapshot==null)return status+"\n\nNo lesson state or eligibility is confirmed.";
      if(snapshot.readOnly())return "Mentorship data is unavailable or preserved read-only. No lesson changes are confirmed.";
      String eligibility=!snapshot.eligibilityAvailable()?"Current mentor eligibility is unavailable.":snapshot.mentorEligible()?"Your "+kind.title+" evidence qualifies you to invite a student.":"Complete "+kind.title+" before inviting as a mentor. You may accept a student lesson.";
      if(row==null)return eligibility+"\n\nNo mentorship lessons are retained for you."+how;
      StringBuilder out=new StringBuilder(row.mentorName()+" teaches "+row.studentName()+"\n"+row.kind().title+" | "+row.phase().name()+" | You are the "+(actor(row.mentor())?"mentor":"student")+"\n\n"+eligibility+"\n\n");
      if(row.phase()==Mentorship.Phase.INVITED)out.append("STUDENT CONSENT REQUIRED\nThe named student must ACCEPT nearby before new evidence can be cited. Accepting shares the eventual new lesson citation, not earlier trial history.\n\n");
      if(row.phase()==Mentorship.Phase.ACTIVE)out.append("NEW PRACTICAL EVIDENCE REQUIRED\nThe student earns a new verified "+outcome+" in "+row.kind().title+" after acceptance. The nearby mentor then Shift-REVIEWs it.\n\n");
      out.append("Invited at game tick ").append(row.invitedAt());if(row.acceptedAt()>=0)out.append("\nAccepted at game tick ").append(row.acceptedAt());
      if(row.proof()!=null){var proof=row.proof();out.append("\nCompleted at game tick ").append(row.completedAt()).append("\n\nSTUDENT'S AGREED CITATION\nCreature: ").append(proof.creature()).append("\nSpell: ").append(proof.spell()).append("\nConfirmed at game tick ").append(proof.tick());}
      if(row.phase()==Mentorship.Phase.COMPLETE)out.append("\n\nYOUR REWARD\n").append(snapshot.rewarded().contains(row.id())?"Already claimed for this role and trial type in this world.":"Available: "+(actor(row.mentor())?Mentorship.MENTOR_REWARD:Mentorship.STUDENT_REWARD)+" Insight. Hold Shift and choose CLAIM. Your partner claims independently; no nearby partner is required after completion.");
      return out+how;
   }
   @Override public void tick(){super.tick();if(target!=null)target.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;clearPainted();status="Response not received. REFRESH before editing; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/15,CompactLeafLayout.pages(lines.size(),15)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+75||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Mentorship","Agreed lesson evidence");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);var row=current();boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();
      trial.active=pending==0;trial.setMessage(Component.literal(kind==PracticalTrials.Kind.FINISHER?"FINISHER >":"MARKSMAN >"));target.setEditable(pending==0);invite.active=ready&&snapshot.eligibilityAvailable()&&snapshot.mentorEligible();
      lines=font.split(Component.literal(report(row)),168);offset=CompactLeafLayout.page(offset/15,lines.size(),15)*15;int end=Math.min(lines.size(),offset+15);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+79+(i-offset)*11);
      painted=ready?row:null;paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();accept.active=ready&&snapshot.eligibilityAvailable()&&row!=null&&actor(row.student())&&row.phase()==Mentorship.Phase.INVITED;
      boolean completed=ready&&row!=null&&row.phase()==Mentorship.Phase.COMPLETE;review.setMessage(Component.literal(completed?snapshot.rewarded().contains(row.id())?"CLAIMED":"CLAIM (SHIFT)":"REVIEW (SHIFT)"));review.active=ready&&row!=null&&(completed?!snapshot.rewarded().contains(row.id()):snapshot.eligibilityAvailable()&&actor(row.mentor())&&row.phase()==Mentorship.Phase.ACTIVE);leave.active=ready&&row!=null&&row.phase()!=Mentorship.Phase.COMPLETE;
      previous.active=pending==0&&index>0;next.active=ready&&index+1<snapshot.rows().size();refresh.active=pending==0;textPrevious.active=offset>0;textNext.active=end<lines.size();pageNumber(g,offset/15,lines.size(),15);
      String position=ready?(snapshot.rows().isEmpty()?"No lessons":"Lesson "+(index+1)+" / "+snapshot.rows().size()):"Not confirmed";GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,position,112),bookX+295,bookY+50,0xFF743568);
      copy(g,row==null?"Both players must consent.":row.phase().name().replace('_',' '),17,208,11,0xFF71533A);super.renderPage(g,mx,my,tick);
      if(refresh.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(status),210));if(review.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(completed?"Shift-CLAIM grants your one-time role/type reward. Your partner claims independently.":"The nearby mentor Shift-REVIEWs new student proof after acceptance. Earlier proof remains private."),210));
   }
}
