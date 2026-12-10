package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** A portable practice session, not a simulated private dimension or client-side damage counter. */
public final class TrainingChamberScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;private final UUID bookId;
   private TrainingChamberSnapshotPacket snapshot;private UUID requestId,paintedRequest;private int pending,offset;
   private Button start,stop,refresh,previous,next,preset,duration;private TrainingChamber.Settings selected=TrainingChamber.Settings.DEFAULT;private List<FormattedCharSequence> lines=List.of();private String status="Requesting your practice session...";
   public TrainingChamberScreen(Screen parent,UUID bookId){super(Component.literal("Training Chamber"));this.parent=parent;this.bookId=bookId;}
   public void applySnapshot(TrainingChamberSnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId))return;
      requestId=null;pending=0;snapshot=packet;paintedRequest=null;offset=0;status=packet.view().notice();if(packet.view().active())selected=packet.view().settings();
   }
   private void send(RequestTrainingChamberPacket.Action action){
      if(pending>0)return;
      if(action!=RequestTrainingChamberPacket.Action.REQUEST&&(snapshot==null||!snapshot.view().available()||!snapshot.requestId().equals(paintedRequest)))return;
      if(action==RequestTrainingChamberPacket.Action.START&&!hasShiftDown()){status="Hold Shift and click START to create a temporary field-practice target nearby.";return;}
      UUID session=action==RequestTrainingChamberPacket.Action.REQUEST?TrainingChamber.NONE:snapshot.view().session();
      requestId=UUID.randomUUID();pending=60;paintedRequest=null;var packet=new RequestTrainingChamberPacket(bookId,requestId,action,session,action==RequestTrainingChamberPacket.Action.START?selected:TrainingChamber.Settings.DEFAULT);
      snapshot=null;status="Waiting for server confirmation...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   @Override protected void initPage(){
      beginBook();paintedRequest=null;bookButton("RETURN",17,255,76,this::onClose);
      preset=bookButton("PRESET",17,45,168,()->selected=new TrainingChamber.Settings(TrainingChamber.Preset.values()[(selected.preset().ordinal()+1)%TrainingChamber.Preset.values().length],selected.seconds()));
      duration=bookButton("DURATION",17,70,168,()->selected=new TrainingChamber.Settings(selected.preset(),selected.seconds()==30?60:selected.seconds()==60?120:30));
      start=bookButton("START (SHIFT)",17,105,168,()->send(RequestTrainingChamberPacket.Action.START));stop=bookButton("STOP PRACTICE",17,130,168,()->send(RequestTrainingChamberPacket.Action.STOP));refresh=bookButton("REFRESH SESSION",17,231,168,()->send(RequestTrainingChamberPacket.Action.REQUEST));
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(pending==0)send(RequestTrainingChamberPacket.Action.REQUEST);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/18+delta,lines.size(),18)*18;}
   private String report(){
      String settings="NEXT SESSION | "+selected.preset().title+" | "+selected.seconds()+" seconds\nUse the target and duration controls before Shift-START. Settings do not alter an active session.\n\n";
      String help="\n\nFIELD PRACTICE\nShift-START creates one temporary wooden effigy on clear solid ground within a few blocks. Close the book and cast normally; reopen and REFRESH to inspect results. STOP removes the target.\n\nCompleted casts count native Iron's successful-cast events during your active session. Spell variety counts distinct registered spells. These include casts that miss or do not damage the effigy; neither number proves healing, accuracy or a mechanical combination.\n\nOnly the owner's registered native Iron's spell damage is accepted. Compatible addons must use that native damage source. Other attacks, friendly players and generic damage do not contribute. Measurements confirm net target health loss at the end of each tick; healing or absorption can reduce the recorded amount. This is not proposed/raw damage or total DPS.\n\nChoose Bare (1000 health, no armor), Armored (1000 health, 20 armor, 8 toughness), or Burst (40 health, no armor). These are native attributes: spells may bypass armor and native maximum-health clamps still apply. Health restores between samples; a lethal burst ends practice. Choose 30, 60 or 120 seconds before starting. It disappears when you leave range, die, lose the identified book, change dimensions, disconnect, or the server stops. It cannot be saved, summoned, traded, looted or studied in the Bestiary.\n\nThis first Training Chamber slice is portable field practice, not a private dimension. Native spell costs, cooldowns and normal effects on nearby terrain and creatures still apply. Choose open space. It adds no rewards or native mastery boosts; ordinary successful-cast rules remain unchanged.\n\nNative healing is counted only when an owner-attributed SpellHealEvent is followed by one matching, uncanceled heal and real health gain before the next sampler. The recipient must remain alive, loaded and nearby. Full-health casts, generic healing, effigy resets, changed maximum health, multiple heals and mixed damage windows do not count. Only the school is provided by this native event; no exact healing spell ID is invented.\n\nMana statistics sample the owner's actual native mana pool once per tick. Decreases and increases are net changes: costs, regeneration, equipment and other native effects can cancel each other within a tick. These are not gross spell costs or refund amounts. Incomplete sampling is labeled; totals cap at 10,000,000.\n\nSession results are temporary and disappear on disconnect/restart. Defense outcomes, arbitrary providers and persistent training history need separate verified integrations.";
      if(snapshot==null||!snapshot.view().available())return settings+status+"\n\nNo active session or measurements are confirmed."+help;var view=snapshot.view();if(view.session().equals(TrainingChamber.NONE))return settings+"No previous practice session is confirmed.\n"+status+help;
      return settings+"PORTABLE PRACTICE | "+(view.active()?"ACTIVE":"STOPPED / IDLE")+"\nConfirmed target preset: "+view.settings().preset().title+" | duration "+view.settings().seconds()+" seconds\nElapsed at snapshot: "+String.format(Locale.ROOT,"%.2f",view.elapsedTicks()/20D)+" seconds\nCompleted native casts: "+view.casts()+"\nDifferent spells cast: "+view.differentSpells()+"\nConfirmed damaging hits: "+view.hits()+"\nConfirmed net health loss: "+String.format(Locale.ROOT,"%.2f",view.damage())+"\nAverage loss per damaging hit: "+(view.hits()==0?"--":String.format(Locale.ROOT,"%.2f",view.damage()/view.hits()))+"\nConfirmed native heals: "+view.support().heals()+"\nConfirmed health restored: "+String.format(Locale.ROOT,"%.2f",view.support().healing())+"\nLast confirmed healing school: "+(view.support().lastSchool().isEmpty()?"none":view.support().lastSchool())+"\nNative mana decreases (net): "+String.format(Locale.ROOT,"%.2f",view.support().manaSpent())+"\nNative mana increases (net): "+String.format(Locale.ROOT,"%.2f",view.support().manaGained())+"\nMana sample intervals: "+view.support().manaSamples()+" | "+(view.support().manaSamples()==0?(view.support().manaComplete()?"baseline captured; awaiting next tick":"no confirmed sampling"):(view.support().manaComplete()?"continuous sampling":"incomplete / unavailable intervals"))+"\nTime remaining at snapshot: "+view.remaining()/20+" seconds\nLast confirmed spell: "+(view.lastSpell().isEmpty()?"none":view.lastSpell())+"\n\n"+status+help;
   }
   @Override public void tick(){super.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;paintedRequest=null;status="Response not received. REFRESH to verify session state; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;pending=0;paintedRequest=null;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,offset/18,CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Training Chamber","Session measurements");lines=font.split(Component.literal(report()),168);offset=CompactLeafLayout.page(offset/18,lines.size(),18)*18;int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      boolean ready=pending==0&&snapshot!=null&&snapshot.view().available();paintedRequest=ready?snapshot.requestId():null;start.active=ready&&!snapshot.view().active();stop.active=ready&&snapshot.view().active();refresh.active=pending==0;preset.active=ready&&!snapshot.view().active();duration.active=preset.active;
      preset.setMessage(Component.literal("PRESET: "+selected.preset().name()));duration.setMessage(Component.literal("DURATION: "+selected.seconds()+"s"));previous.active=offset>0;next.active=end<lines.size();
      copy(g,ready?(snapshot.view().active()?"ACTIVE":"IDLE")+"\n"+snapshot.view().casts()+" casts | "+snapshot.view().hits()+" hits":"Session not confirmed",17,165,33,0xFF743568);copy(g,"Close the book to cast; refresh to inspect results.",17,202,22,0xFF71533A);
      pageNumber(g,offset/18,lines.size(),18);super.renderPage(g,mx,my,tick);if(preset.isHoveredOrFocused()||duration.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Next session: "+selected.preset().title+", "+selected.seconds()+" seconds. Stop before changing settings. Target attributes follow native limits."),210));if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
