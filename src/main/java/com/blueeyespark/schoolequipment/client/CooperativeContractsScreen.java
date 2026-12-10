package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Private consent and contribution board. Source contracts are inspected only by the server. */
public final class CooperativeContractsScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId,paintedRequest;private CooperativeContracts.Team painted;
   private CooperativeContractsSnapshotPacket snapshot;
   private EditBox target;private Button invite,accept,decline,review,cancel,previous,next,refresh;
   private int pending,index,offset;private Button textPrevious,textNext;
   private String status="Requesting your private cooperative records...";
   private List<FormattedCharSequence> lines=List.of();
   public CooperativeContractsScreen(Screen parent,UUID bookId){super(Component.literal("Cooperative Research"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   private void clearPainted(){painted=null;paintedRequest=null;}
   private CooperativeContracts.Team current(){if(snapshot==null||snapshot.readOnly()||snapshot.rows().isEmpty())return null;index=Math.min(index,snapshot.rows().size()-1);return snapshot.rows().get(index);}
   public void applySnapshot(CooperativeContractsSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;snapshot=packet;index=0;offset=0;clearPainted();status=packet.notice();
   }
   private boolean validPainted(){return pending==0&&snapshot!=null&&!snapshot.readOnly()&&painted!=null&&painted.equals(current())&&snapshot.requestId().equals(paintedRequest);}
   private void send(RequestCooperativeContractsPacket.Action action){
      if(pending>0)return;
      boolean selection=action!=RequestCooperativeContractsPacket.Action.REQUEST&&action!=RequestCooperativeContractsPacket.Action.INVITE;
      if(selection&&!validPainted())return;
      if((action==RequestCooperativeContractsPacket.Action.CANCEL||action==RequestCooperativeContractsPacket.Action.DISMISS)&&!hasShiftDown()){status=action==RequestCooperativeContractsPacket.Action.DISMISS?"Hold Shift and click DISMISS to remove this unaccepted invitation and free invitation capacity.":"Hold Shift and click CANCEL to close the selected partnership without rewards.";return;}
      UUID nextRequest=UUID.randomUUID();RequestCooperativeContractsPacket packet;
      try{packet=new RequestCooperativeContractsPacket(bookId,nextRequest,action,selection?painted.id():CooperativeContracts.NONE,selection?painted.revision():0,action==RequestCooperativeContractsPacket.Action.INVITE?target.getValue().strip():"");}
      catch(IllegalArgumentException invalid){status="Enter the exact online player name (up to 16 letters, digits or underscores), or REFRESH your selected record.";clearPainted();return;}
      requestId=nextRequest;pending=60;clearPainted();offset=0;
      if(action==RequestCooperativeContractsPacket.Action.REQUEST)snapshot=null;
      status="Waiting for the server to confirm your cooperative request...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      String name=target==null?"":target.getValue();beginBook();clearPainted();
      target=addRenderableWidget(new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Online player name")));target.setMaxLength(16);target.setBordered(false);target.setTextColor(0xFF3B2118);target.setHint(Component.literal("Online player name..."));target.setValue(name);
      invite=bookButton("INVITE",17,80,168,()->send(RequestCooperativeContractsPacket.Action.INVITE));accept=bookButton("ACCEPT",17,105,168,()->send(RequestCooperativeContractsPacket.Action.ACCEPT));decline=bookButton("DECLINE",17,130,168,()->send(RequestCooperativeContractsPacket.Action.DECLINE));review=bookButton("REVIEW CONTRIBUTION",17,155,168,()->send(RequestCooperativeContractsPacket.Action.REVIEW));cancel=bookButton("CANCEL (SHIFT)",17,180,168,()->send(dismissible(current())?RequestCooperativeContractsPacket.Action.DISMISS:RequestCooperativeContractsPacket.Action.CANCEL));
      previous=bookButton("<",211,45,22,()->choose(-1));next=bookButton(">",357,45,22,()->choose(1));refresh=bookButton("REFRESH RECORDS",17,231,168,()->send(RequestCooperativeContractsPacket.Action.REQUEST));bookButton("RETURN",17,255,76,this::onClose);
      textPrevious=bookButton("<",211,255,22,()->turn(-1));textNext=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&requestId==null&&pending==0)send(RequestCooperativeContractsPacket.Action.REQUEST);
   }
   private void choose(int delta){index=Math.max(0,Math.min(snapshot==null?0:snapshot.rows().size()-1,index+delta));offset=0;clearPainted();}
   private void turn(int delta){offset=CompactLeafLayout.page(offset/15+delta,lines.size(),15)*15;}
   private boolean dismissible(CooperativeContracts.Team team){return team!=null&&snapshot!=null&&minecraft.player!=null&&team.participant(minecraft.player.getUUID())&&team.startedAt()<0&&team.proofs().isEmpty()&&(team.phase()==CooperativeContracts.Phase.DECLINED||team.phase()==CooperativeContracts.Phase.CANCELED||CooperativeContracts.expired(team,snapshot.now()));}
   private String report(CooperativeContracts.Team team){
      String help="\n\nHOW TO COOPERATE\nInvite another online living player carrying a Master Grimoire. The invited player must open this page and ACCEPT while the leader is still online with a book. The invitation lasts two game minutes.\n\nAfter acceptance, wait until a later game tick before each player accepts a fresh original Research Contract. Each must complete a different contract and press REVIEW here to cite their own current supported completion. A prior or same-tick accepted contract does not count. Your partner's private contract list is never inspected by your REVIEW.\n\nTwo individual contributions complete the partnership. Completion grants no items, Insight, native research, mastery or permissions. Saved citations are dated historical records. Native contract rewards keep their original rules.\n\nEither participant may Shift-CANCEL an active partnership. Only the invited player may DECLINE; the leader may cancel a pending invitation. Either participant may Shift-DISMISS an expired or closed invitation that was never accepted, freeing invitation capacity. Accepted research and contributions cannot be dismissed. Capacity is bounded; no automatic history deletion is performed.";
      if(team==null)return(snapshot==null?status:snapshot.readOnly()?"Cooperative data is unavailable and preserved read-only. No confirmed partnership counts are shown.":"No private partnerships recorded yet.")+help;
      boolean expired=CooperativeContracts.expired(team,snapshot.now());
      StringBuilder out=new StringBuilder("TWO-PLAYER RESEARCH PARTNERSHIP\n"+team.leaderName()+" + "+team.partnerName()+"\n"+(expired?"Invitation expired":team.phase().name())+"\n\nINDIVIDUAL CONTRIBUTIONS\n");
      for(UUID actor:List.of(team.leader(),team.partner())){String name=actor.equals(team.leader())?team.leaderName():team.partnerName();var proof=team.proofs().stream().filter(p->p.actor().equals(actor)).findFirst();out.append(name).append(": ");if(proof.isEmpty())out.append("no citation recorded\n\n");else{var p=proof.get();out.append(p.title()).append("\n").append(p.contract()).append("\nAccepted: ").append(p.acceptedAt()).append(" | completed evidence: ").append(p.completedAt()).append("\nCited: ").append(p.citedAt()).append("\n\n");}}
      out.append("Created: ").append(team.createdAt()).append(team.startedAt()>=0?"\nJoint consent: "+team.startedAt():"\nAwaiting invited-player consent").append("\nLast update: ").append(team.updatedAt()).append("\nRecord revision: ").append(team.revision());
      return out+help;
   }
   @Override public void tick(){super.tick();if(target!=null)target.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;clearPainted();status="Response not received. REFRESH to verify; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;snapshot=null;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/15,CompactLeafLayout.pages(lines.size(),15)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+75||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Cooperative Research","Partnership evidence");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);
      var team=current();boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();UUID actor=minecraft.player==null?CooperativeContracts.NONE:minecraft.player.getUUID();
      lines=font.split(Component.literal(report(team)),168);offset=CompactLeafLayout.page(offset/15,lines.size(),15)*15;int end=Math.min(lines.size(),offset+15);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+79+(i-offset)*11);
      painted=ready?team:null;paintedRequest=snapshot==null?null:snapshot.requestId();invite.active=ready;target.active=pending==0;target.setEditable(target.active);
      boolean invited=ready&&team!=null&&team.phase()==CooperativeContracts.Phase.INVITED,active=ready&&team!=null&&team.phase()==CooperativeContracts.Phase.ACTIVE;
      accept.active=invited&&team.partner().equals(actor)&&!CooperativeContracts.expired(team,snapshot.now());decline.active=invited&&team.partner().equals(actor);review.active=active&&team.proofs().stream().noneMatch(p->p.actor().equals(actor));cancel.active=ready&&(dismissible(team)||active||invited&&team.leader().equals(actor));cancel.setMessage(Component.literal(dismissible(team)?"DISMISS (SHIFT)":"CANCEL (SHIFT)"));
      previous.active=ready&&index>0;next.active=ready&&index+1<snapshot.rows().size();refresh.active=pending==0;textPrevious.active=offset>0;textNext.active=end<lines.size();pageNumber(g,offset/15,lines.size(),15);
      String position=snapshot==null||snapshot.readOnly()?"Not confirmed":snapshot.rows().isEmpty()?"No partnerships":(index+1)+" / "+snapshot.rows().size();GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,position,112),bookX+295,bookY+50,0xFF743568);
      copy(g,ready&&team!=null?team.proofs().size()+" / 2 contributions":ready?"Invite another book user.":"Awaiting server evidence.",17,208,11,0xFF71533A);super.renderPage(g,mx,my,tick);
      if(refresh.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(status),210));if(review.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Cite only your own fresh completed contract after joint consent. Your partner submits their own contribution."),210));
   }
}
