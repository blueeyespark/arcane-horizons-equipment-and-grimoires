package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.ResearchContracts;
import com.blueeyespark.schoolequipment.research.ContractBoard;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Server-observed contracts with explicit, one-time reward claims. */
public final class ResearchContractsScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private UUID requestId;private List<ResearchContracts.Row> rows=List.of();private int pending,offset;
   private String message="Loading server contracts..."; private boolean received,sourceReadOnly;
   private Button previous,next;private final List<Button> accept=new ArrayList<>();
   private final Map<ContractBoard.Filter,Button> filters=new EnumMap<>(ContractBoard.Filter.class);
   private ContractBoard.Filter filter=ContractBoard.Filter.ALL;
   private List<ResearchContracts.Row> painted=List.of();
   public ResearchContractsScreen(Screen parent,UUID bookId){super(Component.literal("Research Contracts"));this.parent=parent;this.bookId=bookId;}
   public void apply(ResearchContractsSnapshotPacket p){if(!p.matches(bookId,requestId))return;
      requestId=null;rows=p.rows();painted=List.of();pending=0;sourceReadOnly=p.readOnly();received=!sourceReadOnly;message=p.message();}
   private List<ResearchContracts.Row> displayed(){return ContractBoard.select(rows,filter);}
   @Override protected void initPage(){
      beginBook();accept.clear();filters.clear();painted=List.of();bookButton("RETURN",17,255,76,this::onClose);
      for(var value:ContractBoard.Filter.values())filters.put(value,bookTab(value.name(),17,45+value.ordinal()*22,168,()->filter==value,()->{filter=value;offset=0;painted=List.of();}));
      bookButton("TROPHIES",17,155,168,()->openChild(new ResearchTrophiesScreen(this,bookId)));bookButton("RESEARCH",17,180,168,()->openChild(new ResearchToolsScreen(this,bookId)));bookButton("TRIALS",17,205,168,()->{if(parent instanceof PracticalTrialsScreen){onClose();return;}openChild(new PracticalTrialsScreen(this,bookId));});
      bookButton("REFRESH CONTRACTS",17,231,168,()->send(""));previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=0;i<4;i++){int row=i;accept.add(bookButton("ACCEPT",303,83+i*42,76,()->{if(received&&pending==0&&row<painted.size()){var state=painted.get(row);if(state.claimed()||!state.available()||state.active()&&!ContractBoard.ready(state))return;if(state.active()&&!hasShiftDown()){message="Shift-click CLAIM to confirm the one-time Insight reward.";return;}send(state.id());}}));}
      if(!received&&requestId==null)send("");
   }
   private void turn(int delta){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,displayed().size(),4)*4;painted=List.of();}
   private String details(ResearchContracts.Row state){var d=state.definition();return d.title()+"\n"+d.description()
            +"\nSTATE: "+ContractBoard.status(state)+"\n"+d.id()+" | "+d.objective()+" | subject: "+(d.subject().isEmpty()?"any observed":d.subject())
            +(d.objective()==ResearchContracts.Objective.PRACTICAL_TRIAL?"\nThis is a retained-evidence citation. Complete the selected Practical Trial, then REFRESH this board. Earlier completed trial proof is eligible; cast counts and partial trials are not. Native mastery is unchanged.":"")
            +(d.objective()==ResearchContracts.Objective.FIELD_EXPEDITION?"\nOrdered sites: Survey -> Casting -> Defense. Next: "
               +com.blueeyespark.schoolequipment.research.FieldExpeditionProgress.nextLabel(state.progress())
               +". Existing operator-created default sites only; no automatic generation. Complete each as a participant after accepting; out-of-order completions are not banked. For the extended kit-gated journey and final report, use Chapters > Practice > Expedition Journey. This older contract retains its own three-stage rules.":"")
            +(!state.available()?"\nPAUSED: definition removed or changed. Original progress is retained; restore matching rules to resume.":"")
            +(state.active()?"\nAccepted at world tick "+state.evidence().acceptedAt():"")
            +(state.evidence().gain()>0?"\nLast counted: "+state.evidence().subject()+" | +"+state.evidence().gain()+" at world tick "+state.evidence().tick():"\nNo detailed counted evidence recorded yet.")
            +"\n"+(state.claimed()?"Payment receipt retained. This contract ID cannot pay out again.":d.insightReward()>0?"One-time reward: "+d.insightReward()+" Insight. Shift-click CLAIM when complete.":"Completion record only; no Insight reward.")
            +"\nPlayer/world-owned. Switching books does not reset claims.";}
   @Override public boolean clickPage(double mx,double my,int mouseButton){if(mouseButton==0&&received&&pending==0&&mx>=bookX+211&&mx<bookX+379)for(int i=0;i<painted.size();i++){int top=bookY+66+i*42;if(my>=top&&my<top+16){var row=painted.get(i);openChild(new GrimoireReadingScreen(this,row.definition().title(),details(row)));return true;}}return super.clickPage(mx,my,mouseButton);}
   private void send(String id){if(pending>0)return;requestId=UUID.randomUUID();pending=60;
      String rules=rows.stream().filter(row->row.id().equals(id)).map(row->row.definition().ruleToken()).findFirst().orElse("");
      boolean claim=!id.isEmpty() && rows.stream().anyMatch(row->row.id().equals(id) && row.active());
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageResearchContractsPacket(bookId,requestId,id,rules,claim));}
   @Override public void tick(){super.tick();if(pending>0 && --pending==0){requestId=null;painted=List.of();received=false;message="No response. REFRESH before accepting or claiming contracts.";}}
   private void openChild(Screen child){requestId=null;pending=0;received=false;painted=List.of();minecraft.setScreen(child);}
   @Override public void onClose(){requestId=null;pending=0;painted=List.of();if(parent instanceof MasterGrimoireScreen book)book.resumeAfterShopService();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(displayed().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Research Contracts","Objectives & rewards");var shown=displayed();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,shown.size(),4)*4;painted=List.copyOf(shown.subList(offset,Math.min(shown.size(),offset+4)));filters.forEach((value,b)->b.active=pending==0);
      copy(g,shown.size()+" contracts",211,45,11,0xFF743568);for(int i=0;i<accept.size();i++){var b=accept.get(i);b.visible=i<painted.size();if(!b.visible)continue;var state=painted.get(i);int ry=bookY+66+i*42;g.drawString(font,GrimoirePageStyle.ellipsis(font,state.definition().title(),168),bookX+211,ry+3,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,!received?"Awaiting":ContractBoard.status(state),86),bookX+211,ry+21,0xFF47733A,false);g.fill(bookX+211,ry+39,bookX+379,ry+40,0x55CAB585);boolean claimable=ContractBoard.ready(state);b.active=received&&pending==0&&state.available()&&!state.claimed()&&(!state.active()||claimable);b.setMessage(Component.literal(claimable?"CLAIM":state.claimed()?"CLAIMED":state.active()?"RECORDED":"ACCEPT"));if(visualHover(bookX+211,ry,168,16))deferVisualTooltip(font.split(Component.literal(state.definition().title()+"\n"+ContractBoard.status(state)+"\nClick the name to read complete objectives, evidence and reward terms."),210));}
      if(shown.isEmpty())copy(g,sourceReadOnly?"Contract records are unavailable; the original save is preserved.":!received?"Waiting for confirmed contracts...":"No contracts match this view.",211,79,110,0xFF71533A);
      GrimoirePageStyle.status(g,font,message,bookX+211,bookY+237,168,0xFF71533A);previous.active=offset>0;next.active=offset+4<shown.size();pageNumber(g,offset/4,shown.size(),4);super.renderPage(g,mx,my,tick);if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(message),210));
   }
}
