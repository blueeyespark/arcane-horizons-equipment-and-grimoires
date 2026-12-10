package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.CompactLeafLayout;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Compact casting controls. All mutations still use the original server packet handlers. */
public final class CompactLoadoutScreen extends CompactBookScreen {
   private enum View {PROFILES,AVAILABLE,LOADOUT}
   private final MasterGrimoireScreen owner;private final Screen parent;private final UUID book;
   private ResourceLocation school;private View view=View.PROFILES;private int page,revision=-1,pending,paintedRevision=-1,beforeSave=-1;
   private UUID selected,deleteId;private int deleteRevision=-1;private boolean loaded,needsRefresh;
   private List<GrimoireLoadoutProfiles.Profile> paintedProfiles=List.of();private List<ResourceLocation> paintedSpells=List.of();
   private Button previous,next,schoolPrevious,schoolNext,save,apply,delete,refresh;private final List<Button> rowButtons=new ArrayList<>();
   private String status="Requesting current casting profiles...";
   public CompactLoadoutScreen(MasterGrimoireScreen owner,Screen parent,UUID book,ResourceLocation school){super(Component.literal("Casting Loadout"));this.owner=owner;this.parent=parent;this.book=book;this.school=school;}
   @Override public Screen unlockParent(){return parent;}
   @Override public UUID unlockBook(){return book;}
   public boolean matches(UUID id){return book.equals(id);}
   private ItemStack stack(){return owner.indexBookStack();}
   private List<ResourceLocation> schools(){return new ArrayList<>(GrimoireData.schools(stack()));}
   private List<GrimoireLoadoutProfiles.Profile> profiles(){return GrimoireLoadoutProfiles.list(stack());}
   private List<ResourceLocation> spells(){if(school==null)return List.of();return view==View.LOADOUT?GrimoireData.activeLoadoutSlots(stack(),school).stream().filter(Objects::nonNull).toList():GrimoireCatalog.entries(stack(),school).stream().filter(GrimoireCatalog.Entry::learned).map(GrimoireCatalog.Entry::id).sorted(Comparator.comparing(owner::indexSpellName,String.CASE_INSENSITIVE_ORDER)).toList();}
   private int count(){return view==View.PROFILES?profiles().size():spells().size();}
   private boolean ready(){return loaded&&!needsRefresh&&pending==0;}
   private void invalidate(){paintedProfiles=List.of();paintedSpells=List.of();paintedRevision=-1;deleteId=null;}
   public void acceptSnapshot(ItemStack live,int nextRevision){owner.applySnapshot(live,nextRevision);revision=nextRevision;pending=0;loaded=true;needsRefresh=false;invalidate();school=GrimoireData.activeSchool(live);if(beforeSave>=0){var rows=profiles();if(rows.size()>beforeSave){page=(rows.size()-1)/4;selected=rows.get(rows.size()-1).id();}beforeSave=-1;}if(selected!=null&&profiles().stream().noneMatch(p->p.id().equals(selected)))selected=null;status="Server snapshot received. Review the current casting loadout.";rebuildWidgets();}
   private void refresh(){if(pending>0)return;invalidate();pending=60;status="Refreshing casting records...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestGrimoireSnapshotPacket(book,false));}
   private void chooseSchool(int delta){if(!ready())return;var list=schools();if(list.size()<2)return;var next=list.get(Math.floorMod(Math.max(0,list.indexOf(school))+delta,list.size()));invalidate();selected=null;page=0;pending=60;status="Changing active school...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(new SetGrimoireSchoolPacket(book,next));}
   private void profileAction(ManageLoadoutProfilePacket.Action action){
      if(!ready()||paintedRevision!=GrimoireData.revision(stack())||!GrimoireLoadoutProfiles.supported(stack()))return;
      if(action!=ManageLoadoutProfilePacket.Action.SAVE_CURRENT&&(selected==null||profiles().stream().noneMatch(p->p.id().equals(selected))))return;
      if(action==ManageLoadoutProfilePacket.Action.DELETE&&(!selected.equals(deleteId)||deleteRevision!=paintedRevision)){deleteId=selected;deleteRevision=paintedRevision;status="Click CONFIRM DELETE again to remove only this saved casting profile.";return;}
      if(action==ManageLoadoutProfilePacket.Action.SAVE_CURRENT)beforeSave=profiles().size();
      var outgoing=new ManageLoadoutProfilePacket(book,action,action==ManageLoadoutProfilePacket.Action.SAVE_CURRENT?null:selected,paintedRevision);invalidate();pending=60;status="Waiting for confirmed profile changes...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(outgoing);
   }
   private void activate(int row){if(!ready()||paintedRevision!=GrimoireData.revision(stack()))return;if(view==View.PROFILES){if(row>=paintedProfiles.size())return;selected=paintedProfiles.get(row).id();deleteId=null;return;}if(row>=paintedSpells.size()||school==null)return;var spell=paintedSpells.get(row);boolean equipped=GrimoireData.activeLoadoutSlots(stack(),school).contains(spell);var outgoing=new ToggleGrimoireSpellPacket(book,school,spell,!equipped);invalidate();pending=60;status=equipped?"Removing from casting loadout...":"Adding to casting loadout...";ArcaneHorizonsNetwork.CHANNEL.sendToServer(outgoing);}
   private void turn(int delta){page=CompactLeafLayout.page(page+delta,count(),4);selected=null;invalidate();}
   @Override protected void initPage(){
      beginBook();invalidate();rowButtons.clear();var list=schools();if(!list.contains(school))school=list.isEmpty()?null:list.get(0);revision=GrimoireData.revision(stack());
      for(var mode:View.values())bookTab(mode.name(),17,45+mode.ordinal()*25,168,()->view==mode,()->{view=mode;page=0;selected=null;invalidate();});
      schoolPrevious=bookButton("<",17,125,22,()->chooseSchool(-1));schoolNext=bookButton(">",163,125,22,()->chooseSchool(1));
      save=bookButton("SAVE CURRENT",17,155,168,()->profileAction(ManageLoadoutProfilePacket.Action.SAVE_CURRENT));apply=bookButton("APPLY PROFILE",17,180,168,()->profileAction(ManageLoadoutProfilePacket.Action.APPLY));delete=bookButton("DELETE PROFILE",17,205,168,()->profileAction(ManageLoadoutProfilePacket.Action.DELETE));
      bookButton("NOTEBOOK",17,231,80,()->minecraft.setScreen(new SpellNotebookScreen(this,book)));bookButton("BUILD PLAN",105,231,80,()->minecraft.setScreen(new BuildPlanningScreen(owner,book,this)));
      bookButton("CONTENTS",17,255,76,this::onClose);refresh=bookButton("REFRESH",105,255,80,this::refresh);previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=0;i<4;i++){int row=i;var rect=CompactLeafLayout.catalogRow(i);rowButtons.add(addRenderableWidget(new Button(Button.builder(Component.literal("Casting record"),b->activate(row)).bounds(bookX+rect.x(),bookY+rect.y(),168,36)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){if(view==View.PROFILES){if(row>=paintedProfiles.size())return;var p=paintedProfiles.get(row);boolean chosen=p.id().equals(selected);if(chosen||isHoveredOrFocused())g.fill(getX(),getY(),getX()+168,getY()+36,chosen?0x33743568:0x33B99155);g.drawString(font,GrimoirePageStyle.ellipsis(font,p.name(),164),getX()+2,getY()+4,0xFF3B2118,false);g.drawString(font,p.slots().size()+" spells"+(chosen?" | SELECTED":""),getX()+2,getY()+20,0xFF743568,false);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(p.name()+"\nSchool: "+p.school()+"\nSelect, then APPLY PROFILE or DELETE PROFILE. Deletion requires confirmation."),210));}else{if(row>=paintedSpells.size())return;var id=paintedSpells.get(row);owner.indexSpellIcon(g,id,getX()+2,getY()+9,16);g.drawString(font,GrimoirePageStyle.ellipsis(font,owner.indexSpellName(id),140),getX()+24,getY()+4,0xFF3B2118,false);boolean equipped=GrimoireData.activeLoadoutSlots(stack(),school).contains(id);g.drawString(font,equipped?"EQUIPPED | remove":"ADD TO LOADOUT",getX()+24,getY()+20,0xFF743568,false);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(owner.indexSpellName(id)+"\n"+id+"\nClick to "+(equipped?"remove":"equip")+" this inscription. Native casting restrictions still apply."),210));}g.fill(getX(),getY()+35,getX()+168,getY()+36,0x55CAB585);}
      }));}
      if(!loaded&&pending==0&&!needsRefresh)refresh();
   }
   @Override public void tick(){super.tick();if(pending>0&&--pending==0){needsRefresh=true;invalidate();status="No confirmation received. REFRESH before changing profiles again.";}int current=GrimoireData.revision(stack());if(current!=revision){revision=current;invalidate();rebuildWidgets();}}
   @Override public void onClose(){invalidate();pending=0;minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(turnKey(key,this::turn,page,CompactLeafLayout.pages(count(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Casting Loadout",view==View.PROFILES?"Saved profiles":view==View.AVAILABLE?"Available inscriptions":"Equipped inscriptions");page=CompactLeafLayout.page(page,count(),4);
      var profiles=profiles();var spells=spells();paintedProfiles=view==View.PROFILES?List.copyOf(profiles.subList(Math.min(page*4,profiles.size()),Math.min(profiles.size(),page*4+4))):List.of();paintedSpells=view==View.PROFILES?List.of():List.copyOf(spells.subList(Math.min(page*4,spells.size()),Math.min(spells.size(),page*4+4)));paintedRevision=GrimoireData.revision(stack());
      for(int i=0;i<rowButtons.size();i++){rowButtons.get(i).visible=i<(view==View.PROFILES?paintedProfiles.size():paintedSpells.size());rowButtons.get(i).active=ready();}
      var type=school==null?null:SchoolRegistry.getSchool(school);GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,type==null?"No school":type.getDisplayName().getString(),112),bookX+101,bookY+130,0xFF743568);
      boolean supported=GrimoireLoadoutProfiles.supported(stack());save.visible=apply.visible=delete.visible=view==View.PROFILES;save.active=ready()&&supported&&school!=null&&profiles.size()<GrimoireLoadoutProfiles.MAX_PROFILES;apply.active=delete.active=ready()&&supported&&selected!=null;delete.setMessage(Component.literal(deleteId==null?"DELETE PROFILE":"CONFIRM DELETE"));
      if(view!=View.PROFILES)copy(g,"Select a spell on the facing page to add or remove it. Manage ordering and native spell selection in Archive.",17,160,60,0xFF71533A);
      schoolPrevious.active=schoolNext.active=ready()&&schools().size()>1;previous.active=page>0;next.active=(page+1)*4<count();refresh.active=pending==0;
      copy(g,view==View.PROFILES?profiles.size()+" / 12 profiles":spells.size()+" inscriptions",211,45,11,0xFF743568);if(count()==0)copy(g,!loaded?"Waiting for confirmed casting records...":view==View.PROFILES?"No saved profiles. SAVE CURRENT records the active school and its casting circle.":"No inscriptions in this view.",211,79,110,0xFF71533A);
      GrimoirePageStyle.status(g,font,status,bookX+211,bookY+237,168,0xFF743568);pageNumber(g,page,count(),4);super.renderPage(g,mx,my,tick);if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
