package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A participant-only server overview. Pixels are not terrain/path/portal evidence. */
public final class CartographyScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final MasterGrimoireScreen owner;
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,selected;
   private ResearchCartography.Snapshot snapshot;
   private int offset,pending,zoom=1;private boolean mapView;
   private boolean needsRefresh;
   private String status="Loading personal field-site evidence...";
   private final List<Button> rowButtons=new ArrayList<>();
   private List<Row> painted=List.of();
   private Button previous,next,pin,unpin,refresh,range;
   private record Row(UUID id,ResearchCartography.Site site,boolean pinned){}
   private static final int[] RADII={32,128,512,2048};
   public CartographyScreen(MasterGrimoireScreen parent,UUID bookId){this(parent,parent,bookId);}
   public CartographyScreen(MasterGrimoireScreen owner,Screen parent,UUID bookId){super(Component.literal("Master Grimoire - Research Map"));this.owner=owner;this.parent=parent;this.bookId=bookId;}
   public MasterGrimoireScreen grimoireParent(){return owner;}
   private void openLeads(){
      openChild(new ResearchLeadsScreen(this,bookId));
   }
   private void openChild(Screen child){
      requestId=null;pending=0;snapshot=null;needsRefresh=false;painted=List.of();
      minecraft.setScreen(child);
   }
   public void apply(CartographySnapshotPacket packet){
      if(pending<=0||!packet.matches(bookId,requestId,snapshot==null?0:snapshot.revision()))return;
      snapshot=packet.snapshot();requestId=null;pending=0;needsRefresh=false;painted=List.of();status=snapshot.notice();
      if(selected!=null && rows().stream().noneMatch(r->r.id().equals(selected)))selected=null;
   }
   private List<Row> rows(){
      if(snapshot==null)return List.of();List<Row> rows=new ArrayList<>();
      for(var site:snapshot.sites())rows.add(new Row(site.id(),site,snapshot.pins().contains(site.id())));
      for(var id:snapshot.pins())if(rows.stream().noneMatch(r->r.id().equals(id)))rows.add(new Row(id,null,true));
      return List.copyOf(rows);
   }
   private Row selection(){return rows().stream().filter(r->r.id().equals(selected)).findFirst().orElse(null);}
   private void send(ResearchCartography.Action action){
      if(pending>0 || action!=ResearchCartography.Action.REQUEST && (snapshot==null || needsRefresh || selected==null))return;
      requestId=UUID.randomUUID();pending=60;painted=List.of();status=action==ResearchCartography.Action.REQUEST?"Requesting personal map snapshot...":"Saving a site reference, not moving the player...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageCartographyPacket(bookId,requestId,snapshot==null?0:snapshot.revision(),action,selected==null?new UUID(0,0):selected));
   }
   @Override protected void initPage(){
      beginBook();painted=List.of();rowButtons.clear();bookButton("RETURN",17,255,76,this::onClose);bookButton("LEADS",17,45,168,this::openLeads);bookButton("MY PLACES",17,70,168,()->openChild(new PersonalPlacesScreen(this,bookId)));
      pin=bookButton("PIN SITE",17,105,168,()->send(ResearchCartography.Action.PIN));unpin=bookButton("UNPIN SITE",17,130,168,()->send(ResearchCartography.Action.UNPIN));range=bookButton("RANGE "+RADII[zoom],17,180,168,()->zoom=(zoom+1)%RADII.length);
      bookTab("LIST / MAP",17,205,168,()->mapView,()->{mapView=!mapView;selected=null;painted=List.of();});refresh=bookButton("REFRESH MAP",17,231,168,()->send(ResearchCartography.Action.REQUEST));
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      for(int i=0;i<4;i++){int row=i;var box=CompactLeafLayout.catalogRow(i);rowButtons.add(addRenderableWidget(new Button(Button.builder(Component.literal("Select field site"),b->{if(pending==0&&!needsRefresh&&row<painted.size())selected=painted.get(row).id();}).bounds(bookX+box.x(),bookY+box.y(),168,36)){
         @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){if(row>=painted.size())return;var r=painted.get(row);var site=r.site();int x=getX(),y=getY();boolean chosen=r.id().equals(selected);if(chosen||isHoveredOrFocused())g.fill(x,y,x+168,y+36,chosen?0x33743568:0x33B99155);String title=(r.pinned()?"* ":"")+(site==null?"Unavailable pinned reference":site.title());g.drawString(font,GrimoirePageStyle.ellipsis(font,title,164),x+2,y+4,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,site==null?r.id().toString():site.status()+" | "+site.dimension(),164),x+2,y+20,0xFF71533A,false);g.fill(x,y+35,x+168,y+36,0x55CAB585);if(isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal(details(r)),210));}
      }));}
      if(snapshot==null&&requestId==null&&!needsRefresh)send(ResearchCartography.Action.REQUEST);
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/4+delta,rows().size(),4)*4;selected=null;painted=List.of();}
   private String details(Row row){var site=row.site();if(site==null)return "Unavailable pinned reference: "+row.id()+". No authorized current site coordinates are available. You may remove this saved UUID reference.";String text=site.title()+"\n"+site.dimension()+" "+site.position().toShortString()+"\nYour contribution: "+site.contribution();if(snapshot!=null){double distance=ResearchMapProjection.distance(snapshot.dimension(),snapshot.playerPosition(),site.dimension(),site.position());text+="\n"+(distance<0?"Other dimension: no direct distance or portal route inferred.":Math.round(distance)+" horizontal blocks from snapshot position.");}return text;}
   @Override public void tick(){if(pending>0 && --pending==0){requestId=null;needsRefresh=true;painted=List.of();status="No response yet. REFRESH before changing pins.";}}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){requestId=null;pending=0;painted=List.of();minecraft.setScreen(parent);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!mapView&&turnKey(key,this::turn,offset/4,CompactLeafLayout.pages(rows().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(mapView||delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Research Cartography",mapView?"Participant map":"Contributed sites");var all=rows();offset=CompactLeafLayout.page(offset/4,all.size(),4)*4;painted=mapView?List.of():List.copyOf(all.subList(offset,Math.min(all.size(),offset+4)));
      var chosen=selection();copy(g,chosen==null?"Select a site to pin":chosen.site()==null?"Unavailable pinned reference":chosen.site().title(),17,155,22,0xFF743568);
      for(int i=0;i<rowButtons.size();i++){var b=rowButtons.get(i);b.visible=!mapView&&i<painted.size();b.active=pending==0&&!needsRefresh;}
      if(mapView){int mapX=bookX+211,mapY=bookY+79,mw=168,mh=150;GrimoirePageStyle.panel(g,mapX,mapY,mw,mh);g.fill(mapX+mw/2,mapY+3,mapX+mw/2+1,mapY+mh-3,0x44715539);g.fill(mapX+3,mapY+mh/2,mapX+mw-3,mapY+mh/2+1,0x44715539);g.drawString(font,"N",mapX+4,mapY+3,0xFF71533A,false);boolean markerHovered=false;
         if(snapshot!=null){for(var site:snapshot.sites())if(site.dimension().equals(snapshot.dimension())){var point=ResearchMapProjection.project(snapshot.playerPosition(),site.position(),mw-8,mh-8,RADII[zoom]);if(!point.inside())continue;int px=mapX+4+(int)Math.round(point.x()),py=mapY+4+(int)Math.round(point.y());int color=snapshot.pins().contains(site.id())?0xFFB48825:site.status()==ResearchSiteStatus.ACTIVE?0xFF47733A:0xFF7D7565;g.fill(px-2,py-2,px+3,py+3,color);if(visualHover(px-3,py-3,7,7)){markerHovered=true;deferVisualTooltip(font.split(Component.literal(details(new Row(site.id(),site,snapshot.pins().contains(site.id())))),210));}}}
         GrimoirePageStyle.centered(g,font,"+",mapX+mw/2,mapY+mh/2-3,0xFF315477);if(!markerHovered&&visualHover(mapX,mapY,mw,mh))deferVisualTooltip(font.split(Component.literal(snapshot==null?"No confirmed map snapshot":snapshot.dimension()+" | north up | + snapshot position | gold = pinned. Personally contributed sites only. No terrain, path or portal route is loaded."),210));copy(g,"N up | range "+RADII[zoom],211,45,11,0xFF743568);
      }else{copy(g,all.size()+" contributed references",211,45,11,0xFF743568);if(all.isEmpty())copy(g,snapshot==null?"Requesting participant-only evidence...":"No contributed sites recorded. Only sites you personally contributed to can appear here.",211,79,110,0xFF71533A);pageNumber(g,offset/4,all.size(),4);}
      pin.active=chosen!=null&&chosen.site()!=null&&!chosen.pinned()&&pending==0&&!needsRefresh;unpin.active=chosen!=null&&chosen.pinned()&&pending==0&&!needsRefresh;refresh.active=pending==0;range.setMessage(Component.literal("RANGE "+RADII[zoom]+" BLOCKS"));previous.visible=next.visible=!mapView;previous.active=offset>0;next.active=offset+4<all.size();GrimoirePageStyle.status(g,font,status,bookX+211,bookY+237,168,0xFF743568);super.renderPage(g,mx,my,tick);
      if(chosen!=null&&visualHover(bookX+17,bookY+155,168,22))deferVisualTooltip(font.split(Component.literal(details(chosen)),210));if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
