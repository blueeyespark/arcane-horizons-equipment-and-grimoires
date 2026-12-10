package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A book workspace, not a crafting block. All progress and edits come from the server. */
public final class BuildPlanningScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return returnScreen;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final MasterGrimoireScreen parent;
   private final Screen returnScreen;
   private final UUID bookId;
   private BuildPlanProgress.Snapshot snapshot = new BuildPlanProgress.Snapshot(0, GrimoireBuildPlans.NONE, List.of());
   private UUID selected = GrimoireBuildPlans.NONE;
   private UUID requestId;
   private GrimoireBuildPlans.Kind kind = GrimoireBuildPlans.Kind.ITEM;
   private EditBox name, target, amount;
   private String message = "Loading server plans...";
   private int offset,pending,editorPage;
   private boolean received;
   private boolean needsRefresh;
   private PlanningRows.Filter filter = PlanningRows.Filter.ALL;
   private Button filterButton;
   private Button previousPlan,nextPlan,previousTargets,nextTargets,refreshButton;
   private Button addTargetButton,editButton,materialsButton,plansButton,previewButton;
   private Button newPlanButton,renamePlanButton,capturePlanButton,pinPlanButton,deletePlanButton;
   private UUID deletePlanId;
   private int deletePlanRevision=-1;
   private final List<Button> editorButtons=new ArrayList<>();
   private boolean editing;
   private List<Integer> painted=List.of();
   private UUID paintedPlan=GrimoireBuildPlans.NONE;
   private int paintedRevision=-1;
   private GrimoireBuildPlans.Action requestedAction;
   private final List<Button> removeButtons = new ArrayList<>(), shopButtons = new ArrayList<>();

   public BuildPlanningScreen(MasterGrimoireScreen parent, UUID bookId) {this(parent,bookId,parent);}
   public BuildPlanningScreen(MasterGrimoireScreen parent,UUID bookId,Screen returnScreen){
      super(Component.literal("Master Grimoire - Build Planning"));
      this.parent=parent;this.bookId=bookId;this.returnScreen=returnScreen;
   }
   public boolean matches(UUID id) { return bookId.equals(id); }
   public boolean selectSavedPlan(UUID id,int revision){
      if(!received||snapshot.readOnly()||pending>0||needsRefresh||snapshot.revision()!=revision||snapshot.plans().stream().noneMatch(p->p.id().equals(id)))return false;
      selected=id;editing=false;offset=0;painted=List.of();deletePlanId=null;
      if(name!=null)name.setValue(view().name());if(target!=null)target.setValue("");if(amount!=null)amount.setValue("1");return true;
   }
   public String itemTargetId(UUID planId, int index) {
      var plan = view();
      if (plan == null || !plan.id().equals(planId) || index < 0 || index >= plan.rows().size()) return null;
      var t = plan.rows().get(index).target(); return t.kind() == GrimoireBuildPlans.Kind.ITEM ? t.id().toString() : null;
   }
   public void openTargetShop(UUID planId, int index) {
      var plan = view();
      if (plan == null || !plan.id().equals(planId) || index < 0 || index >= plan.rows().size()) return;
      var target = plan.rows().get(index).target();
      if (target.kind() != GrimoireBuildPlans.Kind.ITEM) return;
      requestId=null;pending=0;received=false;needsRefresh=false;requestedAction=null;painted=List.of();deletePlanId=null;parent.openPlannedItemShop(target.id(),this);
   }
   public void chooseTarget(GrimoireBuildPlans.Kind selectedKind, PlanningTargetSearch.Entry entry) {
      kind = selectedKind;editing=true;editorPage=1;painted=List.of();
      if (target != null) target.setValue(entry.id().toString());
      if (amount != null) amount.setValue(Integer.toString(PlanningTargetSearch.clampAmount(amount.getValue(), entry.maximum())));
      message = "Selected " + entry.name() + ". Set quantity / level, then choose ADD.";
   }
   public void apply(BuildPlanSnapshotPacket response) {
      if (!response.matches(bookId, requestId, snapshot.revision())) return;
      requestId = null;
      acceptSnapshot(response.snapshot(), response.message());
   }
   /** Only the inspector's exactly correlated save acknowledgement uses this path. */
   public void applyConfirmedPlanChanges(BuildPlanProgress.Snapshot next, String feedback) {
      if (requestId != null || pending > 0) return;
      acceptSnapshot(next, feedback);
   }
   private void acceptSnapshot(BuildPlanProgress.Snapshot next, String feedback) {
      if (received && !next.readOnly() && next.revision() < snapshot.revision()) return;
      boolean created = requestedAction == GrimoireBuildPlans.Action.CREATE && next.revision() > snapshot.revision();
      boolean deleted=requestedAction==GrimoireBuildPlans.Action.DELETE&&next.revision()>snapshot.revision();
      snapshot = next;painted=List.of(); received = true; needsRefresh = false; pending = 0; message = feedback; requestedAction = null;
      boolean hideEditor=next.readOnly()&&editing||created||deleted;if(next.readOnly()||created||deleted)editing=false;deletePlanId=null;
      if (created && !next.plans().isEmpty()) { selected = next.plans().get(next.plans().size() - 1).id(); offset = 0; }
      if (view() == null) {
         selected = next.plans().isEmpty() ? GrimoireBuildPlans.NONE : next.plans().get(next.plans().size() - 1).id();
         offset = 0;
      }
      if (name != null && !name.isFocused() && view() != null) name.setValue(view().name());
      if(hideEditor)rebuildWidgets();
   }
   private BuildPlanProgress.View view() {
      return snapshot.plans().stream().filter(p -> p.id().equals(selected)).findFirst().orElse(null);
   }
   private int visibleRows(){return 4;}
   private List<Integer> indices(){return PlanningRows.indices(view(),filter);}
   private int sourceIndex(int row){return view()==null||!view().id().equals(paintedPlan)||snapshot.revision()!=paintedRevision?-1:PlanningRows.sourceIndex(painted,0,row);}
   private void browse(){
      if(!received || snapshot.readOnly() || pending>0 || needsRefresh){message="Refresh and wait for supported server plans before choosing a target.";return;}
      minecraft.setScreen(new BuildTargetPickerScreen(this,kind));
   }

   @Override protected void initPage(){
      String oldName=name==null?"":name.getValue(),oldTarget=target==null?"":target.getValue(),oldAmount=amount==null?"1":amount.getValue();
      beginBook();removeButtons.clear();shopButtons.clear();editorButtons.clear();painted=List.of();
      name=edit(23,51,156,GrimoireBuildPlans.MAX_NAME,"Plan name",oldName);target=edit(23,51,156,256,"Item or spell ID",oldTarget);amount=edit(23,86,40,2,"Amount",oldAmount);
      bookButton("RETURN",17,255,76,this::onClose);refreshButton=bookButton("REFRESH",105,255,80,()->send(GrimoireBuildPlans.Action.REQUEST,"",0));
      previousPlan=bookButton("<",17,45,22,()->cycle(-1));nextPlan=bookButton(">",163,45,22,()->cycle(1));
      plansButton=bookButton("ALL PLANS",17,231,168,()->{if(received&&!snapshot.readOnly()&&pending==0&&!needsRefresh)minecraft.setScreen(new SavedPlanBrowserScreen(this,snapshot,selected));});
      addTargetButton=bookButton("ADD TARGET",17,95,168,this::browse);
      editButton=bookButton("MANAGE PLAN",17,120,168,()->{if(snapshot.readOnly()||pending>0)return;editing=!editing;editorPage=0;deletePlanId=null;painted=List.of();rebuildWidgets();});
      filterButton=bookButton("VIEW: ALL",17,145,168,()->{filter=filter.next();offset=0;painted=List.of();});
      materialsButton=bookButton("MATERIALS",17,170,168,()->{var plan=view();if(!editable()||plan==null)return;received=false;requestId=null;pending=0;painted=List.of();requestedAction=null;minecraft.setScreen(new PlanMaterialsScreen(this,bookId,plan.id(),snapshot.revision()));});
      previewButton=bookButton("BUILD PREVIEW",17,195,168,()->{var plan=view();if(!editable()||plan==null)return;received=false;requestId=null;pending=0;painted=List.of();requestedAction=null;minecraft.setScreen(new BuildOverviewScreen(this,bookId,plan.id(),snapshot.revision()));});
      newPlanButton=bookButton("NEW PLAN",17,80,168,()->send(GrimoireBuildPlans.Action.CREATE,name.getValue(),0));
      renamePlanButton=bookButton("RENAME",17,105,168,()->send(GrimoireBuildPlans.Action.RENAME,name.getValue(),0));
      capturePlanButton=bookButton("CAPTURE GEAR (SHIFT)",17,130,168,()->{if(hasShiftDown())send(GrimoireBuildPlans.Action.CAPTURE,"",0);else message="Hold Shift to replace targets with current gear and active spells.";});
      pinPlanButton=bookButton("PIN PLAN",17,155,168,()->send(GrimoireBuildPlans.Action.PIN,"",0));
      deletePlanButton=bookButton("DELETE PLAN",17,180,168,()->{var plan=view();if(plan==null)return;if(plan.id().equals(deletePlanId)&&deletePlanRevision==snapshot.revision()){send(GrimoireBuildPlans.Action.DELETE,"",0);deletePlanId=null;}else{deletePlanId=plan.id();deletePlanRevision=snapshot.revision();message="Delete "+plan.name()+"? Click CONFIRM DELETE again. Only the saved plan is removed.";}});
      editorButtons.addAll(List.of(newPlanButton,renamePlanButton,capturePlanButton,pinPlanButton,deletePlanButton));
      var targetMode=bookButton("TARGET ENTRY >",17,205,168,()->{editorPage=1;deletePlanId=null;});editorButtons.add(targetMode);
      var kindButton=bookButton(kind.name(),75,80,110,()->{kind=kind==GrimoireBuildPlans.Kind.ITEM?GrimoireBuildPlans.Kind.SPELL:GrimoireBuildPlans.Kind.ITEM;rebuildWidgets();});
      var add=bookButton("ADD",17,105,168,()->{int value;try{value=Integer.parseInt(amount.getValue());}catch(NumberFormatException invalid){message="Enter a quantity or level from 1 to 64.";return;}send(kind==GrimoireBuildPlans.Kind.ITEM?GrimoireBuildPlans.Action.ADD_ITEM:GrimoireBuildPlans.Action.ADD_SPELL,target.getValue(),value);});
      var browse=bookButton("BROWSE TARGETS",17,130,168,this::browse);var manage=bookButton("< PLAN ACTIONS",17,155,168,()->editorPage=0);
      var done=bookButton("DONE",17,231,168,()->{editing=false;deletePlanId=null;rebuildWidgets();});
      editorButtons.addAll(List.of(kindButton,add,browse,manage,done));
      for(int i=0;i<4;i++){int row=i;
         removeButtons.add(bookButton("X",357,83+i*42,22,()->{int index=sourceIndex(row);if(index<0)return;if(PlanningRows.removesLinkedGoals(view(),index)&&!hasShiftDown()){message="Hold Shift to also remove linked orb goals.";return;}send(GrimoireBuildPlans.Action.REMOVE,"",index);}));
         shopButtons.add(bookButton("INSPECT",288,83+i*42,63,()->{var plan=view();int index=sourceIndex(row);if(!editable()||plan==null||index<0)return;var t=plan.rows().get(index).target();if(t.kind()==GrimoireBuildPlans.Kind.SPELL){minecraft.setScreen(new SpellPlanGuideScreen(this,bookId,plan.id(),snapshot.revision(),index));return;}int itemIndex=PlanningSelection.itemIndex(snapshot,plan.id(),t.id());if(itemIndex>=0)minecraft.setScreen(new EquipmentPlanningScreen(this,bookId,plan.id(),snapshot.revision(),itemIndex,t.kind()==GrimoireBuildPlans.Kind.UPGRADE));}));
      }
      previousTargets=bookButton("<",211,255,22,()->turn(-1));nextTargets=bookButton(">",357,255,22,()->turn(1));
      if(!received&&pending==0)send(GrimoireBuildPlans.Action.REQUEST,"",0);
   }
   private boolean editable(){return received&&!snapshot.readOnly()&&pending==0&&!needsRefresh;}
   private EditBox edit(int dx,int dy,int ew,int max,String hint,String value){var box=new GrimoireEditBox(font,bookX+dx,bookY+dy,ew,16,Component.literal(hint));box.setMaxLength(max);box.setBordered(false);box.setTextColor(0xFF3B2118);box.setTextColorUneditable(0xFF71533A);box.setHint(Component.literal(hint));box.setValue(value);addRenderableWidget(box);return box;}
   private void turn(int delta){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,indices().size(),4)*4;painted=List.of();}
   private void cycle(int direction) {
      if (pending > 0 || snapshot.plans().isEmpty()) return;
      int index = 0;
      for (int i = 0; i < snapshot.plans().size(); i++) if (snapshot.plans().get(i).id().equals(selected)) index = i;
      var plan = snapshot.plans().get(Math.floorMod(index + direction, snapshot.plans().size()));
      selected = plan.id(); offset = 0;painted=List.of(); name.setValue(plan.name());
      deletePlanId=null;
   }
   private void send(GrimoireBuildPlans.Action action, String text, int value) {
      if(action==GrimoireBuildPlans.Action.ADD_UPGRADE&&!ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.ORB_PLANNER)){minecraft.setScreen(new IndexFeatureUnlockScreen(this,bookId,com.blueeyespark.schoolequipment.research.IndexFeature.ORB_PLANNER,()->minecraft.setScreen(this)));return;}
      if (pending > 0 || !received && action != GrimoireBuildPlans.Action.REQUEST) return;
      if(snapshot.readOnly()&&action!=GrimoireBuildPlans.Action.REQUEST){message="Planning data is unavailable or preserved read-only. REFRESH before editing.";return;}
      if (needsRefresh && action != GrimoireBuildPlans.Action.REQUEST) { message = "Refresh and wait for the server before editing again."; return; }
      requestId = UUID.randomUUID();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageBuildPlanPacket(bookId, requestId, snapshot.revision(), action, selected, text, value));
      requestedAction = action;
      painted=List.of();
      pending = 40;
      if (action != GrimoireBuildPlans.Action.REQUEST) message = "Saving plan on server...";
   }
   @Override public void tick() {
      if (pending > 0 && --pending == 0) { requestId = null; needsRefresh = true; requestedAction = null; message = "No response yet. Refresh to check the server before editing."; }
   }
   @Override public void onClose() {
      if (minecraft.player != null) GrimoireLocator.findMaster(minecraft.player, bookId)
         .ifPresent(book -> parent.applySnapshot(book, GrimoireData.revision(book)));
      minecraft.setScreen(returnScreen);
   }
   @Override public boolean isPauseScreen() { return false; }
   @Override public boolean clickPage(double mx,double my,int button){
      if(button==0&&editable()&&mx>=bookX+211&&mx<bookX+379)for(int i=0;i<painted.size();i++){int top=bookY+66+i*42;if(my>=top&&my<top+16){int index=sourceIndex(i);var plan=view();if(plan!=null&&index>=0){var row=plan.rows().get(index);var t=row.target();minecraft.setScreen(new GrimoireReadingScreen(this,label(t),label(t)+"\n\nPROGRESS\n"+(row.available()?row.owned()+" / "+t.amount():"Integration unavailable")+"\n\nACQUISITION ROUTE\n"+row.route()+"\n\nREFERENCE\n"+t.kind()+" | "+t.id()+"\n\nOwned counts cover inventory and functional Curios. Spell counts represent inscribed level, not native casting permission."));return true;}}}
      return super.clickPage(mx,my,button);
   }
   @Override public void removed(){deletePlanId=null;super.removed();}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(indices().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   private String label(GrimoireBuildPlans.Target t){
      try{
         if(t.kind()==GrimoireBuildPlans.Kind.ITEM && BuiltInRegistries.ITEM.containsKey(t.id()))return new ItemStack(BuiltInRegistries.ITEM.get(t.id())).getHoverName().getString();
         if(t.kind()==GrimoireBuildPlans.Kind.SPELL){var spell=GrimoireCatalog.exactIronSpell(t.id());if(spell!=null)return spell.getDisplayName(minecraft.player).getString();}
      }catch(RuntimeException | LinkageError unsafeProvider){ /* The reference stays readable. */ }
      return (t.kind()==GrimoireBuildPlans.Kind.UPGRADE?"Orb: "+t.orb().getPath():t.id().getPath()).replace('_',' ');
   }
   private void icon(GuiGraphics g,GrimoireBuildPlans.Target t,int ix,int iy){
      g.fill(ix-1,iy-1,ix+17,iy+17,0xFFBDA675);
      try{
         if(t.kind()==GrimoireBuildPlans.Kind.ITEM && BuiltInRegistries.ITEM.containsKey(t.id())){g.renderItem(new ItemStack(BuiltInRegistries.ITEM.get(t.id())),ix,iy);return;}
         if(t.kind()==GrimoireBuildPlans.Kind.SPELL){var spell=GrimoireCatalog.exactIronSpell(t.id());var resource=spell==null?null:spell.getSpellIconResource();
            if(resource!=null && minecraft.getResourceManager().getResource(resource).isPresent()){g.blit(resource,ix,iy,0,0,16,16,16,16);return;}}
      }catch(RuntimeException | LinkageError unsafeProvider){ /* Missing addon art must not crash the workspace. */ }
      GrimoirePageStyle.centered(g,font,t.kind()==GrimoireBuildPlans.Kind.UPGRADE?"O":"?",ix+8,iy+4,0xFF64305F);
   }
   private void inputFrame(GuiGraphics g,EditBox box){
      g.fill(box.getX()-4,box.getY()-4,box.getX()+box.getWidth()+4,box.getY()+box.getHeight()+2,0xFFB58C49);
      g.fill(box.getX()-3,box.getY()-3,box.getX()+box.getWidth()+3,box.getY()+box.getHeight()+1,box.isFocused()?0xFFFFF2D0:0xFFF5E8C8);
   }

   @Override public void renderPage(GuiGraphics g,int mouseX,int mouseY,float tick){
      bookFrame(g,"Build Planning","Plan targets");var plan=view();var shown=indices();boolean editable=editable();
      offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,shown.size(),4)*4;
      painted=List.copyOf(shown.subList(offset,Math.min(shown.size(),offset+4)));paintedPlan=plan==null?GrimoireBuildPlans.NONE:plan.id();paintedRevision=snapshot.revision();
      for(var button:List.of(previousPlan,nextPlan,plansButton,addTargetButton,editButton,filterButton,materialsButton,previewButton)){button.visible=!editing;button.active=editable;}
      previousPlan.active=nextPlan.active=editable&&snapshot.plans().size()>1;plansButton.active=editable&&!snapshot.plans().isEmpty();
      addTargetButton.active=filterButton.active=materialsButton.active=previewButton.active=editable&&plan!=null;
      editButton.setMessage(Component.literal(plan==null?"CREATE PLAN":"MANAGE PLAN"));filterButton.setMessage(Component.literal("VIEW: "+filter.name()));
      for(int i=0;i<editorButtons.size();i++){var b=editorButtons.get(i);b.visible=editing&&(i<6?editorPage==0:i<10?editorPage==1:true);b.active=editable&&(i==0||i==10||plan!=null);}
      newPlanButton.active=editable&&!name.getValue().isBlank();pinPlanButton.setMessage(Component.literal(plan!=null&&snapshot.pinned().equals(plan.id())?"UNPIN PLAN":"PIN PLAN"));
      if(plan==null||!plan.id().equals(deletePlanId)||deletePlanRevision!=snapshot.revision()||!editing)deletePlanId=null;
      deletePlanButton.setMessage(Component.literal(deletePlanId==null?"DELETE PLAN":"CONFIRM DELETE"));
      name.visible=editing&&editorPage==0;target.visible=amount.visible=editing&&editorPage==1;
      for(var box:List.of(name,target,amount)){box.setEditable(editable);if(box.visible)inputFrame(g,box);else box.setFocused(false);}
      if(!editing){String title=plan==null?"Your build collection":plan.name()+(snapshot.pinned().equals(plan.id())?" [PIN]":"");copy(g,title,17,75,16,0xFF743568);}
      if(editing&&editorPage==1)copy(g,"Set an exact item or spell ID, then a count or inscribed level. Browse for supported targets.",17,180,44,0xFF71533A);
      for(int i=0;i<4;i++){
         int index=sourceIndex(i);boolean exists=plan!=null&&index>=0;removeButtons.get(i).visible=shopButtons.get(i).visible=exists;removeButtons.get(i).active=shopButtons.get(i).active=editable;if(!exists)continue;
         var row=plan.rows().get(index);var t=row.target();int ry=bookY+66+i*42;icon(g,t,bookX+213,ry+7);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,label(t),140),bookX+235,ry+3,0xFF3B2118,false);
         GrimoirePageStyle.status(g,font,row.available()?row.owned()+" / "+t.amount():"MISSING",bookX+235,ry+20,47,row.ready()?0xFF47733A:0xFF743568);
         g.fill(bookX+235,ry+39,bookX+379,ry+40,0x55CAB585);
         shopButtons.get(i).setMessage(Component.literal(t.kind()==GrimoireBuildPlans.Kind.SPELL?"GUIDE":t.kind()==GrimoireBuildPlans.Kind.UPGRADE?"ORBS":"INSPECT"));
         if(visualHover(bookX+211,ry,168,16))deferVisualTooltip(font.split(Component.literal(label(t)+"\n"+t.id()+"\n"+row.route()+"\nClick the name for full details. X removes this target; linked orb goals require Shift."),210));
      }
      if(shown.isEmpty())copy(g,!received?"Waiting for confirmed saved plans...":plan==null?"Create a named plan on the facing page. Add spells, gear and upgrade goals; then inspect what is missing.":"No targets match this view. Add a target or change the filter.",211,79,125,0xFF71533A);
      copy(g,plan==null?"No selected plan":plan.ready()+" / "+plan.rows().size()+" ready",211,45,11,0xFF743568);
      GrimoirePageStyle.status(g,font,message,bookX+211,bookY+237,168,0xFF743568);if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(message),210));
      refreshButton.active=pending==0;previousTargets.active=editable&&offset>0;nextTargets.active=editable&&offset+4<shown.size();pageNumber(g,offset/4,shown.size(),4);super.renderPage(g,mouseX,mouseY,tick);
      if(visualHover(bookX+105,bookY+255,80,19))deferVisualTooltip(font.split(Component.literal(message),210));
   }
}
