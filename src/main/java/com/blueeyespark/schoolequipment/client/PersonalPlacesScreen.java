package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Personal current-location records, not terrain discovery, paths, portal routes or teleport actions. */
public final class PersonalPlacesScreen extends CompactBookScreen {
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return parent;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private static final UUID NONE=new UUID(0,0);
   private static final int[] RADII={32,128,512,2048};
   private final Screen parent;
   private final UUID bookId;
   private UUID requestId,selected,paintedRequest;
   private int knownRevision,offset,pending,zoom=1;private boolean mapView;
   private PersonalPlacesSnapshotPacket snapshot;
   private EditBox label,search;
   private Button refresh,range,remove,capture,previous,next;
   private record Painted(PersonalResearchPlaces.Place place,int top){}
   private List<Painted> painted=List.of();
   private PersonalResearchPlaces.Place paintedSelection;
   private int paintedRevision;
   private String status="Requesting your personal places...";

   public PersonalPlacesScreen(Screen parent,UUID bookId){super(Component.literal("My Research Places"));this.parent=parent;this.bookId=bookId;}
   public void apply(PersonalPlacesSnapshotPacket packet){
      if(pending<=0||requestId==null||!packet.matches(bookId,requestId)||!packet.readOnly()&&packet.revision()<knownRevision)return;
      requestId=null;pending=0;snapshot=packet;knownRevision=Math.max(knownRevision,packet.revision());offset=0;selected=null;clearPainted();
      status=ResearchTrophies.clean(packet.notice());
      if(status.isBlank())status=packet.readOnly()?"Personal places are unavailable or preserved read-only.":"Your server-confirmed personal places. No terrain is loaded.";
   }
   private void clearPainted(){painted=List.of();paintedSelection=null;paintedRequest=null;}
   private List<PersonalResearchPlaces.Place> rows(){
      if(snapshot==null||snapshot.readOnly())return List.of();
      String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);
      return snapshot.places().stream().filter(p->query.isEmpty()||(p.label()+" "+p.dimension()+" "+p.position().toShortString()).toLowerCase(Locale.ROOT).contains(query)).toList();
   }
   private void request(){send(PersonalResearchPlaces.Action.REQUEST,NONE,"");}
   private void send(PersonalResearchPlaces.Action action,UUID place,String text){
      if(pending>0)return;
      UUID nextRequest=UUID.randomUUID();RequestPersonalPlacesPacket packet;
      try{packet=new RequestPersonalPlacesPacket(bookId,nextRequest,knownRevision,action,place,text);}
      catch(IllegalArgumentException invalid){status="That label or place selection could not be validated. Refresh before retrying.";return;}
      requestId=nextRequest;pending=60;clearPainted();
      if(action==PersonalResearchPlaces.Action.REQUEST){snapshot=null;selected=null;offset=0;}
      status=action==PersonalResearchPlaces.Action.CAPTURE?"Capturing your current server position; no local marker is confirmed yet.":action==PersonalResearchPlaces.Action.REMOVE?"Waiting for server removal confirmation...":"Requesting your current personal places...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(packet);
   }
   private void captureHere(){
      if(pending>0||snapshot==null||snapshot.readOnly()||label==null)return;
      String clean=PersonalResearchPlaces.cleanLabel(label.getValue());label.setValue(clean);
      if(clean.isBlank()){status="Enter a place name before CAPTURE HERE. Your current server position will be recorded.";return;}
      send(PersonalResearchPlaces.Action.CAPTURE,NONE,clean);
   }
   private void removeSelected(){
      if(!hasShiftDown()){status="Hold Shift and click REMOVE to confirm deleting the selected personal place.";return;}
      if(pending>0||snapshot==null||snapshot.readOnly()||paintedSelection==null||selected==null
         ||!paintedSelection.id().equals(selected)||!snapshot.requestId().equals(paintedRequest)||paintedRevision!=snapshot.revision()
         ||!snapshot.places().contains(paintedSelection))return;
      send(PersonalResearchPlaces.Action.REMOVE,paintedSelection.id(),"");
   }
   @Override protected void initPage(){
      String query=search==null?"":search.getValue(),draft=label==null?"":label.getValue();beginBook();clearPainted();bookButton("RETURN",17,255,76,this::onClose);
      refresh=bookButton("REFRESH PLACES",17,231,168,this::request);range=bookButton("RANGE "+RADII[zoom],17,180,168,()->zoom=(zoom+1)%RADII.length);remove=bookButton("REMOVE (SHIFT)",17,155,168,this::removeSelected);
      label=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Name your current location"));label.setBordered(false);label.setTextColor(0xFF3B2118);label.setMaxLength(48);label.setHint(Component.literal("Name this place..."));label.setValue(draft);addRenderableWidget(label);capture=bookButton("CAPTURE HERE",17,80,168,this::captureHere);
      search=new GrimoireEditBox(font,bookX+23,bookY+121,156,16,Component.literal("Search personal places"));search.setBordered(false);search.setTextColor(0xFF3B2118);search.setMaxLength(96);search.setHint(Component.literal("Search your places..."));search.setValue(query);search.setResponder(value->{offset=0;selected=null;clearPainted();});addRenderableWidget(search);
      bookTab("LIST / MAP",17,205,168,()->mapView,()->{mapView=!mapView;selected=null;clearPainted();});
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));if(snapshot==null&&requestId==null&&pending==0)request();
   }
   private void turn(int delta){offset=CompactLeafLayout.page(offset/4+delta,rows().size(),4)*4;selected=null;clearPainted();}
   @Override public void tick(){super.tick();if(label!=null)label.tick();if(search!=null)search.tick();if(pending>0&&--pending==0){requestId=null;snapshot=null;selected=null;clearPainted();status="Response not received. REFRESH before changing personal places; late replies are ignored.";}}
   @Override public void onClose(){requestId=null;clearPainted();minecraft.setScreen(parent);}
   @Override public boolean isPauseScreen(){return false;}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!mapView&&!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/4,CompactLeafLayout.pages(rows().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean clickPage(double mx,double my,int button){if(!mapView&&button==0&&pending==0&&snapshot!=null&&!snapshot.readOnly()&&snapshot.requestId().equals(paintedRequest)&&mx>=bookX+211&&mx<bookX+379)for(var row:painted)if(my>=row.top()&&my<row.top()+36){selected=row.place().id();paintedSelection=null;return true;}return super.clickPage(mx,my,button);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(mapView||delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   private String details(PersonalResearchPlaces.Place p){String text=p.label()+"\n"+p.dimension()+" "+p.position().toShortString()+"\nCaptured at game tick "+p.time()+"\nPersonal observation; no terrain, route or teleport authority.";if(snapshot!=null&&!snapshot.readOnly()){double distance=ResearchMapProjection.distance(snapshot.dimension(),snapshot.origin(),p.dimension(),p.position());text+="\n"+(distance<0?"Other dimension; no direct distance or portal route inferred.":Math.round(distance)+" horizontal blocks from refreshed snapshot position.");}return text;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"My Research Places",mapView?"Personal map":"Visited places");boolean ready=pending==0&&snapshot!=null&&!snapshot.readOnly();refresh.active=pending==0;range.active=ready;label.active=ready;label.setEditable(ready);capture.active=ready&&!PersonalResearchPlaces.cleanLabel(label.getValue()).isBlank();
      GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);GrimoirePageStyle.panel(g,bookX+17,bookY+115,168,27);
      var visible=rows();offset=CompactLeafLayout.page(offset/4,visible.size(),4)*4;int end=Math.min(visible.size(),offset+4);List<Painted> drawn=new ArrayList<>();
      if(mapView){
         copy(g,"N up | range "+RADII[zoom],211,45,11,0xFF743568);int mapX=bookX+211,top=bookY+79,mw=168,mh=150;GrimoirePageStyle.panel(g,mapX,top,mw,mh);
         if(ready){boolean markerHovered=false;for(var place:snapshot.places())if(place.dimension().equals(snapshot.dimension())){var point=ResearchMapProjection.project(snapshot.origin(),place.position(),mw-8,mh-8,RADII[zoom]);if(!point.inside())continue;int px=mapX+4+(int)Math.round(point.x()),py=top+4+(int)Math.round(point.y());g.fill(px-2,py-2,px+3,py+3,0xFFB48825);if(visualHover(px-3,py-3,7,7)){markerHovered=true;deferVisualTooltip(font.split(Component.literal(details(place)),210));}}GrimoirePageStyle.centered(g,font,"+",mapX+mw/2,top+mh/2-3,0xFF315477);if(!markerHovered&&visualHover(mapX,top,mw,mh))deferVisualTooltip(font.split(Component.literal("Personally captured places in "+snapshot.dimension()+". North up; + is the refreshed snapshot position. No terrain or routes are loaded."),210));}
         else copy(g,"No confirmed map snapshot. Refresh to retry.",211,95,66,0xFF71533A);
      }else{
         copy(g,visible.size()+" recorded places",211,45,11,0xFF743568);
         for(int i=offset;i<end;i++){var place=visible.get(i);int ry=bookY+66+(i-offset)*42;if(place.id().equals(selected)||visualHover(bookX+211,ry,168,36))g.fill(bookX+211,ry,bookX+379,ry+36,place.id().equals(selected)?0x33743568:0x33B99155);g.drawString(font,GrimoirePageStyle.ellipsis(font,place.label(),164),bookX+213,ry+4,0xFF3B2118,false);g.drawString(font,GrimoirePageStyle.ellipsis(font,place.dimension()+" | "+place.position().toShortString(),164),bookX+213,ry+20,0xFF71533A,false);g.fill(bookX+211,ry+35,bookX+379,ry+36,0x55CAB585);drawn.add(new Painted(place,ry));if(visualHover(bookX+211,ry,168,36))deferVisualTooltip(font.split(Component.literal(details(place)),210));}
         if(visible.isEmpty())copy(g,snapshot==null?status:snapshot.readOnly()?"Personal places are unavailable or preserved read-only.":search.getValue().isBlank()?"Name your current location on the facing page, then CAPTURE HERE.":"No places match this search.",211,79,110,0xFF71533A);
      }
      painted=List.copyOf(drawn);paintedRequest=snapshot==null?null:snapshot.requestId();paintedRevision=snapshot==null?0:snapshot.revision();paintedSelection=ready?painted.stream().map(Painted::place).filter(p->p.id().equals(selected)).findFirst().orElse(null):null;remove.active=ready&&paintedSelection!=null;
      previous.visible=next.visible=!mapView;previous.active=pending==0&&offset>0;next.active=pending==0&&offset+4<visible.size();range.setMessage(Component.literal("RANGE "+RADII[zoom]+" BLOCKS"));if(!mapView)pageNumber(g,offset/4,visible.size(),4);GrimoirePageStyle.status(g,font,status,bookX+211,bookY+237,168,0xFF743568);super.renderPage(g,mx,my,tick);
      if(remove.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Hold Shift to remove only the selected personal location. No research site or terrain changes."),210));if(capture.isHoveredOrFocused())deferVisualTooltip(font.split(Component.literal("Record your current server dimension and position, not a client-supplied coordinate. These records are private to you in this world."),210));if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
