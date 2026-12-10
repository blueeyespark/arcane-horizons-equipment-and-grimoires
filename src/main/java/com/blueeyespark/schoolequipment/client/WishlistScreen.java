package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Server-owned exact base-item bookmarks; neither purchases nor scans all professions. */
public final class WishlistScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return returnScreen;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final MasterGrimoireScreen parent;private final Screen returnScreen;
   private final UUID bookId;
   private UUID requestId;
   private GrimoireWishlist.Snapshot snapshot;
   private EditBox item;
   private int offset,pending;
   private String status="Loading the owned book's wishlist...";
   private boolean needsRefresh;
   private List<ResourceLocation> painted=List.of();
   private final List<Button> remove=new ArrayList<>();
   private Button previous,next,add,refresh;
   public WishlistScreen(MasterGrimoireScreen parent,UUID bookId){this(parent,bookId,parent);}
   public WishlistScreen(MasterGrimoireScreen parent,UUID bookId,Screen returnScreen){super(Component.literal("Master Grimoire - Wishlist"));this.parent=parent;this.returnScreen=returnScreen;this.bookId=bookId;}
   public void apply(WishlistSnapshotPacket packet){
      if(!bookId.equals(packet.bookId()) || !Objects.equals(requestId,packet.requestId()))return;
      snapshot=packet.snapshot();pending=0;needsRefresh=false;painted=List.of();status=snapshot.notice();
      parent.acceptWishlist(snapshot);
   }
   private int rows(){return 4;}
   private void send(GrimoireWishlist.Action action,ResourceLocation id){
      if(pending>0 || action!=GrimoireWishlist.Action.REQUEST && (snapshot==null || needsRefresh))return;
      requestId=UUID.randomUUID();pending=60;painted=List.of();
      status=action==GrimoireWishlist.Action.REQUEST?"Requesting wishlist...":"Saving wishlist on server...";
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageWishlistPacket(bookId,requestId,snapshot==null?0:snapshot.revision(),action,id));
   }
   @Override protected void initPage(){
      String value=item==null?"":item.getValue();boolean focused=item!=null&&item.isFocused();int cursor=item==null?0:item.getCursorPosition();beginBook();painted=List.of();remove.clear();
      item=new GrimoireEditBox(font,bookX+23,bookY+51,156,16,Component.literal("Exact item ID"));item.setBordered(false);item.setTextColor(0xFF3B2118);
      item.setMaxLength(GrimoireWishlist.MAX_ID);item.setHint(Component.literal("minecraft:bookshelf"));item.setValue(value);addRenderableWidget(item);
      if(focused){setFocused(item);item.setFocused(true);item.setCursorPosition(Math.min(cursor,value.length()));}
      add=bookButton("ADD TO WISHLIST",17,80,168,()->{var id=ResourceLocation.tryParse(item.getValue().strip());if(id==null||id.getPath().isEmpty()){status="Enter an installed exact item ID.";return;}send(GrimoireWishlist.Action.ADD,id);});
      for(int i=0;i<rows();i++){int row=i;remove.add(bookButton("REMOVE",330,83+i*42,49,()->{if(row<painted.size())send(GrimoireWishlist.Action.REMOVE,painted.get(row));}));}
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      refresh=bookButton("REFRESH WISHLIST",17,231,168,()->send(GrimoireWishlist.Action.REQUEST,ResourceLocation.tryParse("minecraft:air")));bookButton("RETURN",17,255,76,this::onClose);
      if(requestId==null)send(GrimoireWishlist.Action.REQUEST,ResourceLocation.tryParse("minecraft:air"));
   }
   private void turn(int delta){int total=snapshot==null?0:snapshot.items().size();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4+delta,total,4)*4;painted=List.of();}
   private String name(ResourceLocation id){
      try{if(BuiltInRegistries.ITEM.containsKey(id))return BuiltInRegistries.ITEM.get(id).getDescription().getString();}catch(RuntimeException | LinkageError unsafeProvider){}
      return id+" (provider unavailable)";
   }
   @Override public void tick(){if(pending>0 && --pending==0){needsRefresh=true;painted=List.of();status="No response yet. REFRESH before editing again.";}}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){minecraft.setScreen(returnScreen);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/4,com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(snapshot==null?0:snapshot.items().size(),4)))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Wishlist","Watched items");GrimoirePageStyle.panel(g,bookX+17,bookY+45,168,27);
      copy(g,"Save up to 16 base-item bookmarks. Enter an exact installed item ID.\n\nMatching stock is flagged as you browse the book market. This does not buy, reserve or scan every profession.",17,115,100,0xFF71533A);
      var items=snapshot==null?List.<ResourceLocation>of():snapshot.items();offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/4,items.size(),4)*4;
      painted=List.copyOf(items.subList(offset,Math.min(items.size(),offset+4)));
      copy(g,items.size()+" / 16 saved",211,45,11,0xFF743568);
      for(int i=0;i<remove.size();i++){
         var b=remove.get(i);b.visible=i<painted.size();b.active=pending==0&&snapshot!=null&&!needsRefresh;
         if(!b.visible)continue;var id=painted.get(i);int ry=bookY+66+i*42;GrimoirePageStyle.itemIcon(g,id,bookX+213,ry+7);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,name(id),140),bookX+235,ry+3,0xFF3B2118,false);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,id.toString(),90),bookX+235,ry+20,0xFF71533A,false);
         g.fill(bookX+235,ry+38,bookX+379,ry+39,0x55CAB585);
         if(visualHover(bookX+211,ry,168,39))deferVisualTooltip(font.split(Component.literal(name(id)+"\n"+id),210));
      }
      if(items.isEmpty())copy(g,snapshot==null?status:"No watched items yet. Add an item from the facing page to watch for its stock.",211,79,110,0xFF71533A);
      add.active=snapshot!=null&&pending==0&&!needsRefresh;refresh.active=pending==0;previous.active=offset>0;next.active=offset+4<items.size();GrimoirePageStyle.status(g,font,status,bookX+211,bookY+237,168,0xFF743568);if(visualHover(bookX+211,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));pageNumber(g,offset/4,items.size(),4);super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
