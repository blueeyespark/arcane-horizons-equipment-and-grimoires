package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.OwnedAppraisalCatalog;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Server labels and exact session catalog selections only; never reads or transmits item NBT. */
public final class OwnedAppraisalScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,paintedToken;
   private OwnedAppraisalSnapshotPacket snapshot;
   private EditBox search;
   private Button previous,next,refresh,restoreShortcut;
   private int page,pending;
   private record Painted(OwnedAppraisalCatalog.Row row,int top){}
   private List<Painted> paintedRows=List.of();
   private String status="Waiting for current server-owned gear...";
   public OwnedAppraisalScreen(Screen parent,UUID bookId){
      super(Component.literal("Owned Gear Appraisal"));this.parent=parent;this.bookId=bookId;
   }
   public void apply(OwnedAppraisalSnapshotPacket packet){
      if(requestId==null||!bookId.equals(packet.bookId())||!requestId.equals(packet.requestId()))return;
      requestId=null;pending=0;snapshot=packet;page=0;clearPainted();
      status=ResearchTrophies.clean(packet.notice());
      if(status.isBlank())status="Choose current gear to inspect. No items or upgrades are applied.";
   }
   private void clearPainted(){paintedRows=List.of();paintedToken=null;}
   private void request(){
      if(pending>0)return;
      snapshot=null;page=0;clearPainted();requestId=UUID.randomUUID();pending=60;
      status="Refreshing current inventory and functional Curios on the server...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestOwnedAppraisalCatalogPacket(bookId,requestId));
   }
   private List<OwnedAppraisalCatalog.Row> filtered(){
      if(snapshot==null)return List.of();
      String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      return snapshot.rows().stream().filter(row->query.isEmpty()
         ||(row.name()+" "+row.itemId()+" "+row.location()).toLowerCase(Locale.ROOT).contains(query)).toList();
   }
   @Override public void tick(){
      super.tick();if(search!=null)search.tick();
      if(pending>0&&--pending==0){requestId=null;snapshot=null;clearPainted();status="Response not received. REFRESH to retry; late replies are ignored.";}
   }
   @Override public void onClose(){requestId=null;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   private void turn(int delta){page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page+delta,filtered().size(),4);clearPainted();}
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();beginBook();clearPainted();
      search=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Search gear, ID or location"));
      search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search your gear..."));
      search.setValue(query);search.setResponder(value->{page=0;clearPainted();});addRenderableWidget(search);
      bookButton("RETURN",17,255,76,this::onClose);
      restoreShortcut=bookButton("RESTORE",105,255,80,()->{if(pending==0)minecraft.setScreen(new ArtifactRestorationScreen(this,bookId));});
      refresh=bookButton("REFRESH GEAR",17,231,168,this::request);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      if(pending==0)request();
   }
   @Override public boolean keyPressed(int key,int scan,int modifiers){
      if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}
      if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,page,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(filtered().size(),4)))return true;
      return super.keyPressed(key,scan,modifiers);
   }
   @Override public boolean clickPage(double mx,double my,int button){
      if(button==0&&pending==0&&snapshot!=null&&snapshot.token().equals(paintedToken)&&mx>=bookX+211&&mx<bookX+379){
         for(var painted:paintedRows)if(my>=painted.top()&&my<painted.top()+36){
            UUID token=paintedToken;int index=painted.row().index();clearPainted();
            minecraft.setScreen(new EquipmentPlanningScreen(this,bookId,token,index));return true;
         }
      }return super.clickPage(mx,my,button);
   }
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+207||mx>=bookX+384||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Relic Appraisal","Your equipment");
      GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);
      copy(g,"Inspect your equipment",17,87,22,0xFF743568);
      copy(g,"Choose a piece on the facing page to compare attributes, inspect upgrade routes and read its provenance.",17,115,66,0xFF71533A);
      rule(g,17,185);
      GrimoirePageStyle.status(g,font,status,bookX+17,bookY+197,168,0xFF71533A);
      var rows=filtered();page=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(page,rows.size(),4);
      int start=page*4,end=Math.min(rows.size(),start+4);copy(g,(snapshot==null?"Reading gear...":rows.size()+" matching items"),211,45,11,0xFF743568);
      previous.active=pending==0&&page>0;next.active=pending==0&&end<rows.size();refresh.active=pending==0;restoreShortcut.active=pending==0;
      List<Painted> painted=new ArrayList<>();String hover=null;
      for(int i=start;i<end;i++){
         var row=rows.get(i);var box=com.blueeyespark.schoolequipment.research.CompactLeafLayout.catalogRow(i-start);int rx=bookX+box.x(),ry=bookY+box.y();
         boolean hot=mx>=rx&&mx<rx+box.width()&&my>=ry&&my<ry+box.height();
         if(hot)g.fill(rx,ry,rx+168,ry+36,0x33B99155);
         GrimoirePageStyle.itemIcon(g,row.itemId(),rx+2,ry+10);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,row.name(),141),rx+24,ry+5,0xFF3B2118,false);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,row.location()+" | "+row.count(),141),rx+24,ry+20,0xFF71533A,false);
         g.fill(rx+24,ry+35,rx+168,ry+36,0x55CAB585);painted.add(new Painted(row,ry));
         if(hot)hover=row.name()+"\n"+row.itemId()+"\n"+row.location()+"\nCount: "+row.count()+"\nOpen a confirmed equipment report. Moving or changing this stack requires a fresh catalog.";
      }
      paintedRows=List.copyOf(painted);paintedToken=snapshot==null?null:snapshot.token();
      if(rows.isEmpty())copy(g,snapshot==null?status:search.getValue().isBlank()?"Carry equipment or wear it in a functional Curios slot, then refresh. Your confirmed gear appears here.":"No matching gear. Try a shorter name, item ID or location.",211,79,143,0xFF71533A);
      pageNumber(g,page,rows.size(),4);super.renderPage(g,mx,my,tick);
      if(hover!=null)deferVisualTooltip(font.split(Component.literal(hover),210));
   }
}
