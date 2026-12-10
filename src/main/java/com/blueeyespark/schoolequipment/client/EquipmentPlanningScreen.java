package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.EquipmentPlanning;
import com.blueeyespark.schoolequipment.grimoire.BookReportSections;
import com.blueeyespark.schoolequipment.research.BookReportReading;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

/** Bounded, server-produced report. No foreign item NBT or client-side stat simulation. */
public final class EquipmentPlanningScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final BuildPlanningScreen parent;
   private final Screen returnScreen;
   private final boolean heldMode;
   private final UUID catalogToken;
   private final int catalogIndex;
   private int hand;
   private final UUID bookId, planId;
   private int revision;
   private int target;
   private final net.minecraft.resources.ResourceLocation itemId;
   private UUID requestId;
   private UUID saveRequestId;
   private EquipmentPlanning.Report report = EquipmentPlanning.unavailable("Loading server equipment report...");
   private EditBox search;
   private List<net.minecraft.util.FormattedCharSequence> lines = List.of();
   private int section,offset,variant,slot=-1,pending;
   private boolean received;
   private final BookReportReading reading=new BookReportReading(0);
   private Button shopOrGoal;
   private Button previous, next;
   private final List<Button> tabs = new ArrayList<>();
   private boolean saving;
   private boolean needsRefresh;
   private String goalFeedback = "";

   public EquipmentPlanningScreen(BuildPlanningScreen parent, UUID bookId, UUID planId, int revision, int target) {
      this(parent, bookId, planId, revision, target, false);
   }
   public EquipmentPlanningScreen(BuildPlanningScreen parent, UUID bookId, UUID planId, int revision, int target, boolean orbGoals) {
      super(Component.literal("Equipment Planning")); this.parent = parent; this.bookId = bookId;
      this.returnScreen = parent; this.heldMode = false;
      this.catalogToken = null; this.catalogIndex = -1;
      this.planId = planId; this.revision = revision; this.target = target;
      String item = parent.itemTargetId(planId, target);
      this.itemId = item == null ? null : net.minecraft.resources.ResourceLocation.tryParse(item);
      this.section = orbGoals ? 2 : 0; reading.select(section);
   }
   /** Direct appraisal has no saved plan and cannot save upgrade goals or invoke plan/shop actions. */
   public EquipmentPlanningScreen(Screen parent, UUID bookId) {
      super(Component.literal("Held Relic Appraisal")); this.parent = null; this.returnScreen = parent;
      this.heldMode = true; this.bookId = bookId; this.planId = null; this.itemId = null;
      this.catalogToken = null; this.catalogIndex = -1;
      this.section = 3; reading.select(section);
   }
   /** Exact server catalog selection; no inventory index or item identity is supplied by client code. */
   public EquipmentPlanningScreen(Screen parent, UUID bookId, UUID token, int catalogIndex) {
      super(Component.literal("Owned Gear Appraisal")); this.parent=null;this.returnScreen=parent;
      this.heldMode=true;this.bookId=bookId;this.planId=null;this.itemId=null;
      this.catalogToken=Objects.requireNonNull(token);this.catalogIndex=catalogIndex;this.section=3;reading.select(section);
   }
   public void apply(UUID book, UUID request, EquipmentPlanning.Report next) {
      if (saving || requestId == null || !bookId.equals(book) || !Objects.equals(requestId, request)) return;
      requestId = null;
      report = next; variant = next.variant(); pending = 0; offset = reading.offset(); received = true; needsRefresh = false; wrap();
   }
   public void applyPlanChanges(BuildPlanSnapshotPacket response) {
      if (heldMode) return;
      if (!saving || !response.matches(bookId, saveRequestId, revision)) return;
      saveRequestId = null;
      var snapshot = response.snapshot(); String message = response.message();
      boolean changed = snapshot.revision() != revision;
      revision = snapshot.revision(); saving = false; pending = 0; goalFeedback = message;
      target = com.blueeyespark.schoolequipment.grimoire.PlanningSelection.itemIndex(snapshot, planId, itemId);
      parent.applyConfirmedPlanChanges(snapshot, message);
      if (snapshot.readOnly() || target < 0 || changed) {
         requestId = null; // Invalidate any outstanding old inspection response.
         received = false; needsRefresh = true;
         report = EquipmentPlanning.unavailable(snapshot.readOnly()?"Planning data is unavailable or preserved read-only. Return to Build Planning.":target < 0 ? "The planned item was removed. Return to Build Planning."
            : "Plan changed. Choose REFRESH for current equipment and orb options.");
         offset = 0; wrap();
      }
   }
   public void saveOrbGoal(net.minecraft.resources.ResourceLocation orb, int desired) {
      if (heldMode) return;
      if (pending > 0 || saving) return;
      if (!received || needsRefresh) { goalFeedback = "Refresh the equipment report before saving another goal."; return; }
      String item = parent.itemTargetId(planId, target);
      if (itemId == null || item == null || !itemId.toString().equals(item) || item.length() + orb.toString().length() + 1 > 256) { goalFeedback = "Item reference unavailable or changed. Return to the plan and reopen it."; return; }
      saving = true; pending = 60; goalFeedback = "Saving upgrade goal...";
      requestId = null; saveRequestId = UUID.randomUUID();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageBuildPlanPacket(bookId, saveRequestId, revision,
         com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.Action.ADD_UPGRADE, planId, item + "|" + orb, desired));
   }
   private int rows(){return 18;}
   private void position(int value){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(Math.max(0,value)/18,lines.size(),18)*18;reading.offset(offset);}
   private void selectSection(int tab){reading.select(tab);section=tab;offset=reading.offset();if(search!=null)search.setValue(reading.query());wrap();}
   @Override protected void initPage(){
      beginBook();String query=reading.query();String[] labels={"ATTRIBUTES","CONDITIONS","ORB ROUTES","APPRAISE","ACQUIRE"};tabs.clear();
      for(int i=0;i<labels.length;i++){int tab=i;tabs.add(bookTab(labels[i],17,45+i*22,168,()->section==tab,()->selectSection(tab)));}
      search=new GrimoireEditBox(font,bookX+23,bookY+167,156,16,Component.literal("Filter equipment report"));search.setHint(Component.literal("Filter report..."));search.setMaxLength(96);search.setBordered(false);search.setTextColor(0xFF3B2118);search.setTextColorUneditable(0xFF71533A);search.setValue(query);search.setResponder(value->{reading.query(value);offset=reading.offset();wrap();});addRenderableWidget(search);
      bookButton(catalogToken!=null?"CHOOSE GEAR":heldMode?"SWITCH HAND":"VARIANT",17,191,80,()->{if(catalogToken!=null){onClose();return;}if(pending==0){reading.resetPositions();if(heldMode)hand=1-hand;else variant=(variant+1)%Math.max(1,report.variants());refresh();}});
      bookButton("SLOT",105,191,80,()->{if(pending==0){reading.resetPositions();slot=slot>=EquipmentSlot.values().length-1?-1:slot+1;refresh();}});
      previous=bookButton("<",211,255,22,()->position(offset-18));next=bookButton(">",357,255,22,()->position(offset+18));
      bookButton("RETURN",17,255,76,this::onClose);bookButton("REFRESH",105,255,80,this::refresh);
      shopOrGoal=bookButton("FIND IN SHOP",17,231,168,()->{if(heldMode||pending>0||saving||!received||needsRefresh)return;if(section==2&&!report.choices().isEmpty())minecraft.setScreen(new OrbGoalPickerScreen(this,report.choices()));else if(section!=2)parent.openTargetShop(planId,target);});
      wrap();if(!received&&requestId==null&&pending==0&&!needsRefresh)refresh();
   }
   private String basis(){return (catalogToken!=null?"Exact owned gear":heldMode?(hand==0?"Main hand":"Offhand"):"Planned item")+"\n"+(section==4?"Base-ID recipe guidance":(report.variant()==0?heldMode?"No owned evidence":"Base example":"Owned variant "+report.variant())+" | slot "+(slot<0?"auto / ":"")+report.slot());}
   private void wrap() {
      if (font == null) return;
      var source = BookReportSections.equipment(report,BookReportSections.Equipment.values()[section]);
      String query = search == null ? "" : search.getValue().strip().toLowerCase(Locale.ROOT);
      List<net.minecraft.util.FormattedCharSequence> wrapped = new ArrayList<>();
      for (String line : java.util.stream.Stream.concat(java.util.stream.Stream.of(report.title(),basis(),""),source.stream()).toList()) if (query.isEmpty() || line.toLowerCase(Locale.ROOT).contains(query)) {
         wrapped.addAll(font.split(Component.literal(line), 168));
         wrapped.add(net.minecraft.util.FormattedCharSequence.EMPTY);
      }
      lines = List.copyOf(wrapped);
      if(received&&pending==0){position(reading.offset());}else offset=0;
   }
   private void refresh() {
      if (pending > 0) return;
      if (!heldMode && (target < 0 || itemId == null)) { goalFeedback = "The planned item is no longer available. Return to Build Planning."; return; }
      saving = false;
      saveRequestId = null;
      goalFeedback = "";
      requestId = UUID.randomUUID(); pending = 60;
      // Do not display old hand/slot evidence beneath the new selection while a reply is pending.
      received = false; report = EquipmentPlanning.unavailable("Waiting for current server item evidence..."); offset = 0; wrap();
      if(catalogToken!=null)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestOwnedAppraisalPacket(bookId,requestId,catalogToken,catalogIndex,slot));
      else if (heldMode) ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestHeldAppraisalPacket(bookId, requestId, hand, slot));
      else ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestEquipmentPlanningPacket(bookId, requestId, planId, revision, target, variant, slot));
   }
   @Override public void tick() {
      if(search!=null)search.tick();
      if (pending > 0 && --pending == 0) {
         requestId = null; saveRequestId = null;
         needsRefresh = true;
         if (saving) { saving = false; goalFeedback = "Save response not received. Refresh to verify before retrying."; }
         else goalFeedback = "Report response not received. Choose REFRESH before editing.";
      }
   }
   @Override public void onClose() { requestId=null;saveRequestId=null;pending=0; minecraft.setScreen(returnScreen); }
   @Override public boolean isPauseScreen() { return false; }
   @Override public boolean scrollPage(double mx,double my,double delta){if(!received||pending>0||delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;position(offset+(delta<0?18:-18));return true;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&received&&pending==0&&turnKey(key,d->position(offset+d*18),offset/18,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),18)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Equipment Planning",BookReportSections.Equipment.values()[section].name());GrimoirePageStyle.panel(g,bookX+17,bookY+161,168,27);
      shopOrGoal.setMessage(Component.literal(heldMode?"READ ONLY":section==2?"PLAN ORB":"FIND IN SHOP"));shopOrGoal.active=!heldMode&&pending==0&&received&&!needsRefresh&&(section!=2||!report.choices().isEmpty());
      position(offset);int end=Math.min(lines.size(),offset+18);for(int i=offset;i<end;i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      previous.active=received&&pending==0&&offset>0;next.active=received&&pending==0&&end<lines.size();pageNumber(g,offset/18,lines.size(),18);
      String status=!goalFeedback.isEmpty()?goalFeedback:pending>0?"Refreshing server evidence...":!received?"Report not received. REFRESH to retry.":section==2?"Orb goals share caps; verify at the Arcane Anvil.":section==4?"Recipe evidence only; counts do not guarantee craftability.":"Read-only snapshot; no equipment is applied.";
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+215,168,0xFF71533A);if(lines.isEmpty())copy(g,"No matching report lines. Try a shorter filter for this section.",211,79,110,0xFF71533A);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+191,168,35))deferVisualTooltip(font.split(Component.literal(basis()+"\n"+status),210));
   }
}
