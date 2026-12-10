package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Readable private dossier board; no client-supplied proof or optimistic completion. */
public final class ArcaneCaseFilesScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private ArcaneCaseFilesSnapshotPacket snapshot;private ArcaneCaseFiles.Row painted;
   private UUID requestId,paintedRequest;private int knownRevision,paintedRevision,pending,index,offset;
   private Button accept,review,close,previous,next,refresh,textPrevious,textNext;
   private String status="Loading your personal case files...";private List<FormattedCharSequence> lines=List.of();
   public ArcaneCaseFilesScreen(Screen parent,UUID bookId){super(Component.literal("Arcane Case Files"));this.parent=parent;this.bookId=Objects.requireNonNull(bookId);}
   private void clearPainted(){painted=null;paintedRequest=null;}
   private ArcaneCaseFiles.Row current(){if(snapshot==null||snapshot.readOnly()||snapshot.rows().isEmpty())return null;index=Math.min(index,snapshot.rows().size()-1);return snapshot.rows().get(index);}
   public void applySnapshot(ArcaneCaseFilesSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());offset=0;clearPainted();status=packet.notice();
   }
   private boolean validPainted(){return pending==0&&snapshot!=null&&!snapshot.readOnly()&&painted!=null&&painted.equals(current())&&paintedRevision==snapshot.revision()&&snapshot.requestId().equals(paintedRequest);}
   private void send(RequestArcaneCaseFilesPacket.Action action){
      if(pending>0||action!=RequestArcaneCaseFilesPacket.Action.REQUEST&&!validPainted())return;
      if(action==RequestArcaneCaseFilesPacket.Action.CLOSE&&!hasShiftDown()){status="Hold Shift and click CLOSE to retain this completed dossier as closed.";return;}
      UUID nextRequest=UUID.randomUUID();var packet=new RequestArcaneCaseFilesPacket(bookId,nextRequest,knownRevision,action,action==RequestArcaneCaseFilesPacket.Action.REQUEST?"":painted.definition().id().toString());
      requestId=nextRequest;pending=60;clearPainted();if(action==RequestArcaneCaseFilesPacket.Action.REQUEST)snapshot=null;
      status=action==RequestArcaneCaseFilesPacket.Action.REQUEST?"Refreshing your private case board...":"Waiting for the server to verify your investigation change.";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      beginBook();clearPainted();bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",17,45,22,()->{index=Math.max(0,index-1);offset=0;clearPainted();});next=bookButton(">",163,45,22,()->{index=Math.min(snapshot==null?0:Math.max(0,snapshot.rows().size()-1),index+1);offset=0;clearPainted();});
      accept=bookButton("ACCEPT CASE",17,155,168,()->send(RequestArcaneCaseFilesPacket.Action.ACCEPT));review=bookButton("REVIEW EVIDENCE",17,180,168,()->send(RequestArcaneCaseFilesPacket.Action.REVIEW));close=bookButton("CLOSE CASE (SHIFT)",17,205,168,()->send(RequestArcaneCaseFilesPacket.Action.CLOSE));refresh=bookButton("REFRESH CASES",17,231,168,()->send(RequestArcaneCaseFilesPacket.Action.REQUEST));
      textPrevious=bookButton("<",211,255,22,()->turn(-1));textNext=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&pending==0)send(RequestArcaneCaseFilesPacket.Action.REQUEST);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/18+delta,lines.size(),18)*18;}
   private String report(ArcaneCaseFiles.Row row){
      if(row==null)return snapshot==null?status:snapshot.readOnly()?"Case files are unavailable or preserved read-only. No accepted cases or evidence counts are confirmed.":"No authored case files are currently available.";
      var definition=row.definition();var file=row.file();StringBuilder out=new StringBuilder(definition.title()+"\n"+(file==null?"Not accepted":file.closedAt()>=0?"Closed dossier":"Open investigation")+"\n\nQUESTION\n"+definition.question()+"\n\n");
      if(!row.available())out.append("ARCHIVED\nThe case definition changed or was removed. Your original dated evidence remains readable; edits are paused.\n\n");
      if(file==null)out.append("ACCEPT to start this personal dossier. REVIEW checks one evidence step at a time, in the order shown. Existing verified research may be cited; this case does not claim it happened after acceptance.\n\n");
      for(int i=0;i<definition.steps().size();i++){
         boolean recorded=file!=null&&file.proofs().size()>i;out.append(i+1).append(recorded?". RECORDED\n":". REQUIRED\n").append(definition.steps().get(i).instruction()).append('\n');
         if(recorded){var proof=file.proofs().get(i);out.append("Evidence: ").append(proof.summary()).append("\nFiled at game tick ").append(proof.tick()).append('\n');}out.append('\n');
      }
      if(file!=null)out.append("Accepted at game tick ").append(file.acceptedAt()).append(file.closedAt()>=0?"\nClosed at game tick "+file.closedAt():"\nRecorded evidence: "+file.proofs().size()+" / "+definition.steps().size()).append("\n\n");
      return out+"Evidence is a dated historical citation of your accepted current contract completion or your own recorded specimens. It grants no items, spells, mastery, rewards or native permissions. Later source removal does not rewrite already filed evidence. Case: "+definition.id();
   }
   @Override public void tick(){super.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;clearPainted();status="Response not received. REFRESH before editing; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Arcane Case Files","Case dossier");var row=current();boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();var file=row==null?null:row.file();
      copy(g,row==null?"No selected case":row.definition().title(),17,80,33,0xFF743568);copy(g,row==null?"Awaiting evidence":(file==null?"Not accepted":file.closedAt()>=0?"Closed dossier":"Open investigation")+"\n"+(file==null?0:file.proofs().size())+" / "+row.definition().steps().size()+" evidence filed",17,120,26,0xFF71533A);
      lines=font.split(Component.literal(report(row)),168);offset=CompactLeafLayout.page(offset/18,lines.size(),18)*18;int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      painted=ready?row:null;paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();
      accept.active=ready&&row!=null&&row.available()&&file==null;review.active=ready&&row!=null&&row.available()&&file!=null&&file.closedAt()<0&&file.proofs().size()<row.definition().steps().size();close.active=ready&&row!=null&&row.available()&&file!=null&&file.closedAt()<0&&file.proofs().size()==row.definition().steps().size();
      previous.active=pending==0&&index>0;next.active=ready&&index+1<snapshot.rows().size();refresh.active=pending==0;textPrevious.active=offset>0;textNext.active=end<lines.size();
      GrimoirePageStyle.centered(g,font,ready?"Case "+(snapshot.rows().isEmpty()?0:index+1)+" / "+snapshot.rows().size():"Awaiting",bookX+101,bookY+50,0xFF743568);pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+80,168,65)&&row!=null)deferVisualTooltip(font.split(Component.literal(row.definition().title()),210));if(review.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Verify the next ordered requirement using current personal research records. No evidence is supplied by the client."),210));if(close.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Hold Shift to close a fully evidenced dossier. Original dated evidence remains readable; no reward is granted."),210));if(refresh.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
