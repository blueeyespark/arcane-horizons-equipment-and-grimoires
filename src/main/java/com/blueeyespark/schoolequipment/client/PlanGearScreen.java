package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

/** Select existing server-owned gear for a reference plan; no item NBT or equip action crosses from the client. */
public final class PlanGearScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return book;}

   private final Screen parent;private final UUID book,plan;private final int revision;
   private UUID request,painted;private PlanGearSnapshotPacket packet;private ResourceLocation target;
   private int pending,cooldown,offset,selected=-1,role=-1;
   private String status="Reading item goals and owned variants...";
   private Button previousGoal,nextGoal,refresh,slot,save,clear,previous,next;
   private final List<Button> candidates=new ArrayList<>();
   public PlanGearScreen(Screen parent,UUID book,UUID plan,int revision){super(Component.literal("Saved Plan Gear"));this.parent=parent;this.book=book;this.plan=plan;this.revision=revision;}
   private int rows(){return 4;}
   public void applySnapshot(PlanGearSnapshotPacket reply){if(pending<=0||!reply.matches(book,request,plan,revision))return;request=null;pending=0;packet=reply;painted=null;target=reply.snapshot().selected();offset=0;selected=-1;role=-1;status=reply.snapshot().notice();}
   private boolean ready(){return pending==0&&packet!=null&&packet.snapshot().available();}
   private PlanGearCatalog.Candidate selection(){return packet==null?null:packet.snapshot().candidates().stream().filter(c->c.index()==selected).findFirst().orElse(null);}
   private PlanGearCatalog.Target goal(){return packet==null?null:packet.snapshot().targets().stream().filter(t->t.id().equals(target)).findFirst().orElse(null);}
   private void send(RequestPlanGearPacket.Action action){
      if(pending>0||cooldown>0)return;var chosen=selection();if(action!=RequestPlanGearPacket.Action.REQUEST&&(!ready()||!packet.requestId().equals(painted)||goal()==null||action==RequestPlanGearPacket.Action.SELECT&&chosen==null))return;
      int choice=action==RequestPlanGearPacket.Action.REQUEST?0:packet.snapshot().choiceRevision();UUID token=action==RequestPlanGearPacket.Action.SELECT?packet.snapshot().token():GrimoireBuildPlans.NONE;int index=action==RequestPlanGearPacket.Action.SELECT?chosen.index():-1;
      request=UUID.randomUUID();pending=60;cooldown=20;painted=null;var outgoing=new RequestPlanGearPacket(book,request,plan,revision,choice,action,target,token,index,action==RequestPlanGearPacket.Action.SELECT&&role<6?role:-1,action==RequestPlanGearPacket.Action.SELECT&&role>=6?chosen.curios().get(role-6):null);
      packet=null;selected=-1;role=-1;status="Waiting for server-confirmed saved gear...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(outgoing);
   }
   private void cycleGoal(int delta){if(!ready()||cooldown>0||packet.snapshot().targets().isEmpty())return;var targets=packet.snapshot().targets();int index=0;for(int i=0;i<targets.size();i++)if(targets.get(i).id().equals(target))index=i;target=targets.get(Math.floorMod(index+delta,targets.size())).id();send(RequestPlanGearPacket.Action.REQUEST);}
   private void cycleRole(){var c=selection();if(!ready()||c==null)return;for(int i=0;i<7+c.curios().size();i++){role++;if(role>=6+c.curios().size())role=-1;if(role==-1||role>=6||(c.allowedSlots()&(1<<role))!=0)break;}}
   @Override protected void initPage(){
      beginBook();painted=null;candidates.clear();bookButton("RETURN",17,255,76,this::onClose);
      previousGoal=bookButton("<",17,45,22,()->cycleGoal(-1));nextGoal=bookButton(">",163,45,22,()->cycleGoal(1));refresh=bookButton("REFRESH GEAR",17,231,168,()->send(RequestPlanGearPacket.Action.REQUEST));
      slot=bookButton("ROLE: NONE",17,105,168,this::cycleRole);save=bookButton("SAVE CHOICE",17,130,168,()->send(RequestPlanGearPacket.Action.SELECT));clear=bookButton("CLEAR CHOICE",17,155,168,()->send(RequestPlanGearPacket.Action.CLEAR));
      for(int i=0;i<4;i++){final int row=i;var box=com.blueeyespark.schoolequipment.research.CompactLeafLayout.catalogRow(i);
         candidates.add(addRenderableWidget(new Button(Button.builder(Component.literal("Owned variant"),b->{if(!ready()||!packet.requestId().equals(painted))return;int at=offset+row;if(at>=packet.snapshot().candidates().size())return;var c=packet.snapshot().candidates().get(at);selected=c.index();var goal=goal();role=goal!=null&&goal.fingerprint().equals(c.fingerprint())&&(goal.slot()<0||(c.allowedSlots()&(1<<goal.slot()))!=0)?goal.slot():c.suggested();if(goal!=null&&goal.fingerprint().equals(c.fingerprint())&&goal.curio()!=null){int atRole=c.curios().indexOf(goal.curio());role=atRole<0?-1:6+atRole;}else if((goal==null||!goal.fingerprint().equals(c.fingerprint()))&&role<0&&c.curios().size()==1)role=6;}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){if(!ready()||offset+row>=packet.snapshot().candidates().size())return;var c=packet.snapshot().candidates().get(offset+row);int x=getX(),y=getY();boolean chosen=c.index()==selected;if(chosen||isHoveredOrFocused())g.fill(x,y,x+168,y+36,chosen?0x33743568:0x33B99155);g.drawString(font,GrimoirePageStyle.ellipsis(font,c.name(),164),x+2,y+4,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,c.location(),164),x+2,y+20,0xFF71533A,false);g.fill(x,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(c.name()+" | "+c.location()+"\n"+c.detail()+"\nVariant "+c.fingerprint()),210));}
         }));
      }
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(packet==null&&pending==0&&cooldown==0)send(RequestPlanGearPacket.Action.REQUEST);
   }
   private void turn(int delta){int count=ready()?packet.snapshot().candidates().size():0;offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,count,4)*4;painted=null;}
   @Override public void tick(){super.tick();if(cooldown>0)cooldown--;if(pending>0&&--pending==0){request=null;packet=null;painted=null;status="Response not received. REFRESH to retry; late replies are ignored.";}}
   @Override public void onClose(){request=null;pending=0;painted=null;packet=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(ready()?packet.snapshot().candidates().size():0,4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(!ready()||delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Saved Plan Gear","Owned variants");boolean ready=ready();var goal=goal();var list=ready?packet.snapshot().candidates():List.<PlanGearCatalog.Candidate>of();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,list.size(),4)*4;
      copy(g,goal==null?"Select an item goal":goal.name(),17,75,22,0xFF743568);copy(g,list.size()+" owned variants",211,45,11,0xFF743568);
      String assigned=goal==null?"No goal confirmed":goal.fingerprint().isEmpty()?"Automatic unique-variant preview":"Saved: "+(goal.curio()!=null?goal.curio().label():goal.slot()<0?"unassigned":EquipmentSlot.values()[goal.slot()].getName())+"\nVariant "+goal.fingerprint().substring(0,12);
      copy(g,assigned,17,185,33,0xFF71533A);for(int i=0;i<candidates.size();i++){candidates.get(i).visible=offset+i<list.size();candidates.get(i).active=ready;}
      if(ready&&list.isEmpty())copy(g,goal==null?"Add an item goal to your plan, then return here.":"No safely readable owned copies match. Refresh after acquiring or moving gear.",211,79,110,0xFF71533A);
      painted=ready?packet.requestId():null;previousGoal.active=ready&&cooldown==0&&packet.snapshot().targets().size()>1;nextGoal.active=previousGoal.active;refresh.active=pending==0&&cooldown==0;
      var chosen=selection();String roleName=role<0||chosen==null?"UNASSIGNED":role>=6?chosen.curios().get(role-6).label():EquipmentSlot.values()[role].getName().toUpperCase(Locale.ROOT);
      slot.active=ready&&chosen!=null;slot.setMessage(Component.literal(GrimoirePageStyle.ellipsis(font,"ROLE: "+roleName,156)));save.active=ready&&cooldown==0&&chosen!=null;clear.active=ready&&cooldown==0&&goal!=null&&!goal.fingerprint().isEmpty();previous.active=ready&&offset>0;next.active=ready&&offset+4<list.size();
      pageNumber(g,offset/4,list.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+105,168,19))deferVisualTooltip(font.split(Component.literal("Current role: "+roleName+". Choose a validated native or functional Curio role. No gear is equipped."),210));
      if(visualHover(bookX+17,bookY+130,168,44))deferVisualTooltip(font.split(Component.literal("Save or clear only this reference variant and role. No item is equipped, reserved, consumed or deleted."),210));
      if(visualHover(bookX+17,bookY+180,168,43))deferVisualTooltip(font.split(Component.literal(assigned),210));
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
