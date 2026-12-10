package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ResearchLeads;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;

/** Bounded, exact provider packages. All items, prices and delivery slots are server-owned. */
public final class SpecialOrders {
   public static final UUID NONE=new UUID(0,0);
   public static final long QUOTE_TICKS=600;
   public enum Package { ARMOR_SET, SPELLBLADE, ACCESSORY_PAIR }
   public record Line(ResourceLocation item,String name,int price){
      public Line{
         Objects.requireNonNull(item);Objects.requireNonNull(name);name=ResearchLeads.clean(name,96);
         if(item.toString().length()>192||item.equals(new ResourceLocation("minecraft","air"))||price<1||price>1000000)throw new IllegalArgumentException("Invalid special-order line");
      }
   }
   public record Report(UUID token,String provider,Package kind,List<Line> lines,int fee,int price,int balance,boolean quoted,String notice){
      public Report{
         Objects.requireNonNull(token);Objects.requireNonNull(provider);Objects.requireNonNull(kind);Objects.requireNonNull(notice);
         lines=List.copyOf(lines);notice=ResearchLeads.clean(notice,192);
         if(fee<0||price<0||price>1000000||balance<0)throw new IllegalArgumentException("Invalid special-order totals");
         if(quoted){
            if(token.equals(NONE)||!validProvider(provider)||lines.size()!=size(kind)||new HashSet<>(lines.stream().map(Line::item).toList()).size()!=lines.size()
               ||lines.stream().anyMatch(l->!l.item.getNamespace().equals(provider)))throw new IllegalArgumentException("Invalid special-order manifest");
            long subtotal=lines.stream().mapToLong(Line::price).sum();
            if(fee!=SpecialOrders.fee(subtotal)||price!=subtotal+fee)throw new IllegalArgumentException("Invalid special-order price");
         }else if(!token.equals(NONE)||!provider.isEmpty()||!lines.isEmpty()||fee!=0||price!=0||balance!=0)throw new IllegalArgumentException("Unconfirmed special-order data");
      }
   }
   private record Prepared(List<Line> lines,List<ItemStack> items,List<CompoundTag> snapshots,int fee,int price){}
   private record Quote(UUID book,UUID token,String provider,Package kind,Prepared prepared,long tick,ResourceLocation dimension){}
   private static final Map<ServerPlayer,Quote> QUOTES=new WeakHashMap<>();
   private SpecialOrders(){}
   public static boolean validProvider(String provider){return provider!=null&&provider.matches("[a-z0-9_.-]{1,64}");}
   public static int size(Package kind){return switch(kind){case ARMOR_SET->4;case SPELLBLADE->3;case ACCESSORY_PAIR->2;};}
   public static int fee(long subtotal){if(subtotal<1||subtotal>1000000)throw new IllegalArgumentException("Special-order subtotal outside bound");return (int)Math.max(100,(subtotal+9)/10);}
   public static Report unavailable(String notice){return new Report(NONE,"",Package.ARMOR_SET,List.of(),0,0,0,false,notice);}
   /** Deterministic category selection from eligible shop offers; no registry-wide scan or random kit. */
   public static List<GrimoireRelicShop.Offer> select(List<GrimoireRelicShop.Offer> catalog,String provider,Package kind){
      if(!validProvider(provider)||kind==null)throw new IllegalArgumentException("Choose a valid provider and package");
      var pool=catalog.stream().filter(o->o.itemId().getNamespace().equals(provider)&&o.kind()!=GrimoireRelicShop.Kind.SERVICE)
         .limit(513).sorted(Comparator.comparingInt(GrimoireRelicShop.Offer::insightCost).thenComparing(o->o.itemId().toString())).toList();
      if(pool.size()>512)throw new IllegalArgumentException("Provider catalog exceeds this service's inspection limit");
      List<GrimoireRelicShop.Offer> result=new ArrayList<>();Set<ResourceLocation> used=new HashSet<>();
      if(kind==Package.ARMOR_SET){
         for(var type:ArmorItem.Type.values()){
            var found=pool.stream().filter(o->o.kind()==GrimoireRelicShop.Kind.ARMOR&&BuiltInRegistries.ITEM.get(o.itemId()) instanceof ArmorItem a&&a.getType()==type).findFirst();
            if(found.isEmpty())throw new IllegalArgumentException("Provider cannot supply a complete four-slot armor set");
            result.add(found.get());used.add(found.get().itemId());
         }
      }else{
         var kinds=kind==Package.SPELLBLADE?List.of(GrimoireRelicShop.Kind.SPELLBOOK,GrimoireRelicShop.Kind.WEAPON,GrimoireRelicShop.Kind.ACCESSORY)
            :List.of(GrimoireRelicShop.Kind.ACCESSORY,GrimoireRelicShop.Kind.ACCESSORY);
         for(var required:kinds){
            var found=pool.stream().filter(o->o.kind()==required&&!used.contains(o.itemId())).findFirst();
            if(found.isEmpty())throw new IllegalArgumentException("Provider cannot supply every distinct item required by this package");
            result.add(found.get());used.add(found.get().itemId());
         }
      }
      if(result.size()!=size(kind)||used.size()!=result.size())throw new IllegalArgumentException("Incomplete special order");
      return List.copyOf(result);
   }
   private static Prepared prepare(String provider,Package kind){
      var selected=select(GrimoireRelicShop.offers(),provider,kind);List<Line> lines=new ArrayList<>();List<ItemStack> items=new ArrayList<>();List<CompoundTag> snapshots=new ArrayList<>();long subtotal=0;
      for(var offer:selected){
         ItemStack stack=offer.create();
         if(stack.isEmpty()||stack.getCount()!=1||!BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(offer.itemId())
            ||GrimoireRelicShop.isForbiddenMasterBook(stack.getItem(),offer.itemId()))throw new IllegalArgumentException("Provider item unavailable");
         // save() alone does not initialize lazy Forge providers. Capture the inspected state now,
         // detached from both the live ItemStack and any mutable NBT returned by a provider.
         stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);
         lines.add(new Line(offer.itemId(),stack.getHoverName().getString(),offer.insightCost()));subtotal+=offer.insightCost();
         CompoundTag serialized=stack.save(new CompoundTag());
         if(serialized.sizeInBytes()>65536)throw new IllegalArgumentException("Provider item data exceeds quote bound");
         snapshots.add(serialized.copy());
         items.add(stack);
      }
      int fee=fee(subtotal);if(subtotal+fee>1000000)throw new IllegalArgumentException("Package exceeds supported price limit");
      return new Prepared(List.copyOf(lines),List.copyOf(items),List.copyOf(snapshots),fee,(int)subtotal+fee);
   }
   public static Report preview(ServerPlayer player,ItemStack book,UUID bookId,String provider,Package kind,long now){
      QUOTES.remove(player);
      try{
         if(bookId==null||bookId.equals(NONE)||now<0||!player.isAlive()||player.isSpectator()||book.getCount()!=1||!BookFinancialState.supported(book))return unavailable("A living player and supported Master Grimoire are required. No order is quoted.");
         Prepared prepared=prepare(provider,kind);UUID token=UUID.randomUUID();
         Report report=new Report(token,provider,kind,prepared.lines,prepared.fee,prepared.price,GrimoireData.insight(book),true,"One of each listed item. A handling fee is included. Keep "+prepared.items.size()+" main-inventory slots empty; Shift-click ORDER to confirm.");
         QUOTES.put(player,new Quote(bookId,token,provider,kind,prepared,now,player.level().dimension().location()));return report;
      }catch(IllegalArgumentException invalid){return unavailable(invalid.getMessage()==null?"This provider package is unavailable.":invalid.getMessage());}
      catch(RuntimeException|LinkageError unsafeProvider){return unavailable("Provider items could not be safely inspected. No order is quoted.");}
   }
   private static boolean same(Prepared before,Prepared after){
      return before.lines.equals(after.lines)&&before.price==after.price&&before.fee==after.fee&&before.snapshots.equals(after.snapshots);
   }
   public static String buy(ServerPlayer player,ItemStack book,UUID bookId,UUID token,long now){
      Quote quote=QUOTES.remove(player);
      if(quote==null||!quote.book.equals(bookId)||!quote.token.equals(token)||now<quote.tick||now-quote.tick>QUOTE_TICKS||!quote.dimension.equals(player.level().dimension().location()))return "Order quote expired or changed. Nothing was charged; QUOTE again.";
      try{
         if(!player.isAlive()||player.isSpectator()||book.getCount()!=1||!BookFinancialState.supported(book))return "Order requirements changed. Nothing was charged.";
         Prepared current=prepare(quote.provider,quote.kind);
         if(!same(quote.prepared,current))return "Exact package or price changed. Nothing was charged; QUOTE again.";
         List<Integer> slots=new ArrayList<>();for(int i=0;i<36&&slots.size()<current.items.size();i++)if(player.getInventory().getItem(i).isEmpty())slots.add(i);
         if(slots.size()!=current.items.size())return "Need "+current.items.size()+" empty main-inventory slots. Nothing was charged.";
         for(int i=0;i<current.items.size();i++)RelicBuybackService.markPurchase(current.items.get(i),current.lines.get(i).price,"special_order:"+quote.provider);
         ItemStack stagedBook=book.copy();
         if(!GrimoireData.spendInsight(stagedBook,current.price,"Special Order: "+quote.provider+" / "+quote.kind))return "Insufficient Insight or unsupported payment data. Nothing was charged.";
         var subject=new ResourceLocation(ArcaneHorizons.MODID,"special_order/"+quote.provider+"/"+quote.kind.name().toLowerCase(Locale.ROOT));
         var observation=BookShopJournal.capture(BookShopJournal.Action.COMMISSION,subject,-current.price,current.items,now,quote.token);
         BookShopJournal.append(stagedBook,observation);GrimoireShopTransactions.rotateToken(stagedBook);GrimoireData.touch(stagedBook);
         // All provider construction, serialization and book staging finish before inventory commit.
         book.setTag(stagedBook.getTag());
         for(int i=0;i<slots.size();i++)player.getInventory().setItem(slots.get(i),current.items.get(i));
         player.getInventory().setChanged();
      }catch(RuntimeException|LinkageError unsafeProvider){return "Order could not be confirmed. Refresh and inspect your inventory before retrying.";}
      try{player.containerMenu.broadcastChanges();}catch(RuntimeException|LinkageError ignored){}
      return "Special Order delivered: "+quote.prepared.items.size()+" exact items for "+quote.prepared.price+" Insight.";
   }
}
