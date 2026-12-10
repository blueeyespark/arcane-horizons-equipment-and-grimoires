package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.research.TradeJournalLayout;
import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only bounded server snapshot. Journal observations cannot be replayed as transactions. */
public final class TradeJournalScreen extends CompactBookScreen{
   @Override public net.minecraft.client.gui.screens.Screen unlockParent(){return returnScreen;}
   @Override public java.util.UUID unlockBook(){return bookId;}

   private final MasterGrimoireScreen parent;private final Screen returnScreen;
   private final UUID bookId;
   private UUID requestId;
   private TradeJournalSnapshotPacket snapshot;
   private EditBox search;
   private int section,offset,pending;
   private String status="Loading the owned book's journal...";
   private List<net.minecraft.util.FormattedCharSequence> lines=List.of();
   private Button previous,next,refreshButton;
   private final List<Button> tabs=new ArrayList<>();
   public TradeJournalScreen(MasterGrimoireScreen parent,UUID bookId){this(parent,bookId,parent);}
   public TradeJournalScreen(MasterGrimoireScreen parent,UUID bookId,Screen returnScreen){super(Component.literal("Master Grimoire - Trade Journal"));this.parent=parent;this.returnScreen=returnScreen;this.bookId=bookId;}
   public void apply(TradeJournalSnapshotPacket next){
      if(pending<=0 || requestId==null || !bookId.equals(next.bookId()) || !requestId.equals(next.requestId()))return;
      requestId=null;snapshot=next;pending=0;offset=0;
      status=ResearchTrophies.clean(next.notice())+(next.shopNotice().isBlank()?"":" | "+ResearchTrophies.clean(next.shopNotice()));
      if(status.isBlank())status="Server-confirmed retained book observations; not a complete financial audit.";
      wrap();
   }
   private int rows(){return 18;}
   private void refresh(){
      if(pending>0)return;requestId=UUID.randomUUID();pending=60;snapshot=null;offset=0;status="Requesting a fresh server snapshot...";wrap();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestTradeJournalPacket(bookId,requestId));
   }
   @Override protected void initPage(){
      String query=search==null?"":search.getValue();boolean focused=search!=null&&search.isFocused();int cursor=search==null?0:search.getCursorPosition();beginBook();tabs.clear();
      String[] names={"MARKET","RELIC ORDERS","INSIGHT LOG"};
      for(int i=0;i<names.length;i++){int tab=i;tabs.add(bookTab(names[i],17,45+i*25,168,()->section==tab,()->{section=tab;offset=0;wrap();}));}
      search=new GrimoireEditBox(font,bookX+23,bookY+132,156,16,Component.literal("Search journal"));search.setBordered(false);search.setTextColor(0xFF3B2118);
      search.setMaxLength(96);search.setHint(Component.literal("Search journal..."));search.setValue(query);search.setResponder(value->{offset=0;wrap();});addRenderableWidget(search);
      if(focused){setFocused(search);search.setFocused(true);search.setCursorPosition(Math.min(cursor,query.length()));}
      bookButton("RETURN",17,255,76,this::onClose);
      previous=bookButton("<",211,255,22,()->turn(-1));next=bookButton(">",357,255,22,()->turn(1));
      refreshButton=bookButton("REFRESH RECORDS",17,231,168,this::refresh);wrap();if(snapshot==null&&requestId==null&&pending==0)refresh();
   }
   private void turn(int delta){offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/rows()+delta,lines.size(),rows())*rows();}
   private static String inputs(BookTradeJournal.Entry e){return e.amountA()+" "+e.inputA()+(e.amountB()==0?"":" + "+e.amountB()+" "+e.inputB());}
   private void wrap(){
      if(font==null)return;List<String> text=new ArrayList<>();String query=search==null?"":search.getValue().strip().toLowerCase(Locale.ROOT);int matched=0;
      if(snapshot==null)text.add(status);
      else if(!snapshot.available()){
         text.add("No confirmed journal snapshot is available. No balance or transaction history is shown.");
         text.add(snapshot.notice());
         if(!snapshot.shopNotice().isBlank())text.add(snapshot.shopNotice());
         text.add("Choose REFRESH to retry. This response does not mean your book's balance or history is empty.");
      }
      else if(section==0){
         text.add("Book-market purchases only, newest first; at most 24 retained. Legacy purchases and other shops are not reconstructed.");
         for(int i=0;i<snapshot.trades().size();i++){
            var e=snapshot.trades().get(i);List<String> group=new ArrayList<>();
            group.add("Tick "+e.time()+" | "+e.profession()+" | tier "+e.level()+" | payment "+e.payment());
            group.add("Received: "+e.count()+" "+e.result()+" | variant "+e.variant().toString().substring(0,8));
            group.add(e.payment()==VillagerInsightMarket.Payment.ITEMS?"Paid original items: "+inputs(e)+" | Insight paid: 0":"Insight paid: "+e.insightPaid()+" | original items paid: none");
            group.add("Quoted original inputs: "+inputs(e));
            group.add(e.insightQuote()>0?"Quoted complete Insight alternative: "+e.insightQuote():"Insight alternative: unavailable for this recorded offer.");
            var old=BookTradeJournal.previous(snapshot.trades(),i);
            group.add(old==null?"No earlier retained purchase of this exact trade variant.":"Versus prior retained purchase: input A "+signed(e.amountA()-old.amountA())+", input B "+signed(e.amountB()-old.amountB())
               +"; Insight quote "+(e.insightQuote()>0 && old.insightQuote()>0?signed(e.insightQuote()-old.insightQuote()):"not comparable (items-only observation)"));
            if(!query.isEmpty() && !String.join(" ",group).toLowerCase(Locale.ROOT).contains(query))continue;
            matched++;text.addAll(group);text.add("");
         }
         text.add("Price changes compare completed purchases, not every market refresh. Variant digest distinguishes item/tag requirements without retaining raw NBT; enchantment names/details are not retained here.");
      }else if(section==1){
         text.add("RELIC ORDER HISTORY | newest first | at most 24 observations retained by this owned book. Earlier purchases and other books are not reconstructed.");
         if(!snapshot.shopNotice().isBlank())text.add("RECORDING STATUS: "+snapshot.shopNotice());
         text.add("Completed catalog orders, commissions, returns and found-gear salvage only. This is history, not a quote, refund receipt authority, lifetime total or complete financial audit.");
         for(var entry:snapshot.shops()){
            List<String> group=new ArrayList<>();
            group.add("["+entry.action().name().replace('_',' ')+"] Tick "+entry.time());
            group.add("Order / item: "+entry.subject());
            group.add("Insight change: "+signed(entry.insightDelta())+(entry.insightDelta()<0?" | paid "+(-(long)entry.insightDelta()):entry.insightDelta()>0?" | received "+entry.insightDelta():" | no Insight movement"));
            String direction=switch(entry.action()){case CATALOG,COMMISSION->"Received";case RETURN,SALVAGE->"Surrendered";};
            for(var item:entry.items())group.add(direction+": "+item.count()+" "+item.item()+" | variant digest "+item.variant());
            group.add("Observation: "+entry.observation());
            if(!query.isEmpty()&&!String.join(" ",group).toLowerCase(Locale.ROOT).contains(query))continue;
            matched++;text.addAll(group);text.add("");
         }
         text.add("Variant digests distinguish recorded stack properties without sending raw NBT. Counts are actual items involved, not advertised kit contents. Unlike variants are not price-comparable; no current prices or refund eligibility are inferred.");
      }else{
         var totals=InsightJournalTotals.of(snapshot.insight());
         text.add("Retained Insight log: "+totals.retained()+" / at most 12 entries, NOT lifetime totals. Earned "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(totals.earned())+" | spent "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(totals.spent())+" | current balance "+com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(snapshot.balance()));
         for(int i=snapshot.insight().size()-1;i>=0;i--){var e=snapshot.insight().get(i);String line=signed(e.amount())+" Insight | "+e.reason();
            if(query.isEmpty() || line.toLowerCase(Locale.ROOT).contains(query)){text.add(line);text.add("");matched++;}}
         text.add("Insight entries also include research/refunds and other book activity. Native-item barter does not create an Insight debit. Older entries age out; balances need not equal this limited log's net total.");
      }
      if(snapshot!=null && snapshot.available() && matched==0)text.add(query.isEmpty()?"No retained entries in this view.":"No entries match this search.");
      List<net.minecraft.util.FormattedCharSequence> wrapped=new ArrayList<>();for(String line:text){wrapped.addAll(font.split(Component.literal(line),168));wrapped.add(net.minecraft.util.FormattedCharSequence.EMPTY);}lines=List.copyOf(wrapped);
   }
   private static String signed(long value){return value>0?"+"+value:Long.toString(value);}
   @Override public void tick(){super.tick();if(search!=null)search.tick();if(pending>0 && --pending==0){requestId=null;snapshot=null;offset=0;status="Response not received. REFRESH to retry; late replies are ignored.";wrap();}}
   @Override public boolean isPauseScreen(){return false;}
   @Override public void onClose(){requestId=null;pending=0;minecraft.setScreen(returnScreen);}
   @Override public boolean keyPressed(int key,int scan,int modifiers){if(search!=null&&hasControlDown()&&key==70){setFocused(search);search.setFocused(true);return true;}if(!(getFocused() instanceof EditBox)&&turnKey(key,this::turn,offset/rows(),com.blueeyespark.schoolequipment.research.CompactLeafLayout.pages(lines.size(),rows())))return true;return super.keyPressed(key,scan,modifiers);}
   @Override public boolean scrollPage(double mx,double my,double delta){if(delta==0||mx<bookX+211||mx>=bookX+379||my<bookY+40||my>=bookY+249)return false;turn(delta<0?1:-1);return true;}
   @Override public void renderPage(GuiGraphics g,int mx,int my,float tick){
      bookFrame(g,"Trade Journal",section==0?"Market purchases":section==1?"Relic order history":"Insight ledger");
      GrimoirePageStyle.panel(g,bookX+17,bookY+126,168,27);
      copy(g,"Search retained records by item, profession, payment or reason.\n\nThese observations are history, not current purchase quotes.",17,164,60,0xFF71533A);
      offset=com.blueeyespark.schoolequipment.research.CompactLeafLayout.page(offset/rows(),lines.size(),rows())*rows();
      previous.active=offset>0;next.active=offset+rows()<lines.size();refreshButton.active=pending==0;
      for(int i=offset;i<Math.min(lines.size(),offset+rows());i++)GrimoirePageStyle.reportLine(g,font,lines.get(i),bookX+211,bookY+45+(i-offset)*11);
      pageNumber(g,offset/rows(),lines.size(),rows());super.renderPage(g,mx,my,tick);
      if(visualHover(bookX+17,bookY+231,168,19))deferVisualTooltip(font.split(Component.literal(status),210));
   }
}
