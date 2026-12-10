package com.blueeyespark.schoolequipment.grimoire;

import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Bounded book-owned observations, never receipts or reward/checkout authority. */
public final class BookTradeJournal {
   public static final String ROOT="BookTradeJournal";
   public static final int MAX_ENTRIES=24, MAX_ID=192;
   private BookTradeJournal(){}
   public record Entry(long time,ResourceLocation profession,int level,VillagerInsightMarket.Payment payment,
                       ResourceLocation result,int count,ResourceLocation inputA,int amountA,ResourceLocation inputB,int amountB,
                       int insightQuote,UUID variant){
      public Entry{
         for(var id:List.of(profession,result,inputA,inputB))if(id.getPath().isEmpty() || id.toString().length()>MAX_ID)throw new IllegalArgumentException("Invalid journal ID");
         if(time<0 || level<1 || level>5 || count<1 || count>1000000 || amountA<1 || amountA>1000000 || amountB<0 || amountB>1000000
            || insightQuote<0 || insightQuote>1000000 || payment==null || variant==null
            || result.toString().equals("minecraft:air") || inputA.toString().equals("minecraft:air")
            || (amountB==0)!=inputB.toString().equals("minecraft:air")
            || payment==VillagerInsightMarket.Payment.INSIGHT && insightQuote==0)throw new IllegalArgumentException("Invalid journal observation");
      }
      public int insightPaid(){return payment==VillagerInsightMarket.Payment.INSIGHT?insightQuote:0;}
   }
   public record View(List<Entry> entries,String notice){public View{entries=List.copyOf(entries);}}
   public static Entry capture(VillagerInsightMarket.Entry offer,VillagerInsightMarket.Payment payment,long time){
      try{
         String key=offer.profession()+"|"+offer.level()+"|"+unitFingerprint(offer.result())+"|"+offer.result().getCount()
            +"|"+unitFingerprint(offer.costA())+"|"+unitFingerprint(offer.costB());
         return new Entry(Math.max(0,time),offer.profession(),offer.level(),payment,id(offer.result()),offer.result().getCount(),id(offer.costA()),offer.costA().getCount(),
            id(offer.costB()),offer.costB().getCount(),offer.insightCost(),UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)));
      }catch(RuntimeException | LinkageError unsupportedData){return null;}
   }
   private static String unitFingerprint(ItemStack stack){var copy=stack.copy();if(!copy.isEmpty())copy.setCount(1);return RelicBuybackService.fingerprint(copy);}
   private static ResourceLocation id(ItemStack stack){return BuiltInRegistries.ITEM.getKey(stack.getItem());}
   private static CompoundTag saved(ItemStack book){
      return book.hasTag()?book.getTag().getCompound(GrimoireData.ROOT).getCompound(ROOT):new CompoundTag();
   }
   private static boolean present(ItemStack book){return book.hasTag() && book.getTag().getCompound(GrimoireData.ROOT).contains(ROOT);}
   private static boolean validRoot(CompoundTag root){
      if(!root.getAllKeys().equals(Set.of("Version","Entries")) || !root.contains("Version",Tag.TAG_INT) || root.getInt("Version")!=1
         || !root.contains("Entries",Tag.TAG_LIST))return false;
      var list=(ListTag)root.get("Entries");return list.size()<=MAX_ENTRIES && (list.isEmpty() || list.getElementType()==Tag.TAG_COMPOUND);
   }
   public static View read(ItemStack book){
      if(!present(book))return new View(List.of(),"No retained book-market trades yet. Earlier purchases cannot be reconstructed.");
      var root=saved(book);
      if(!validRoot(root))return new View(List.of(),"Journal format unavailable or malformed; preserved unchanged. New observations will not overwrite it.");
      List<Entry> out=new ArrayList<>();boolean bad=false;var list=root.getList("Entries",Tag.TAG_COMPOUND);
      for(int i=list.size()-1;i>=0;i--)try{out.add(decode(list.getCompound(i)));}catch(IllegalArgumentException invalid){bad=true;}
      return new View(out,bad?"Some journal entries are malformed; preserved unchanged. Recording paused for this journal."
         :"Latest "+out.size()+" / at most 24 book-market purchases; newest first. Not a complete financial audit.");
   }
   public static boolean append(ItemStack book,Entry entry){
      if(entry==null)return false;
      try{
         CompoundTag root=saved(book);
         if(present(book) && !validRoot(root))return false;
         var list=present(book)?root.getList("Entries",Tag.TAG_COMPOUND).copy():new ListTag();
         for(int i=0;i<list.size();i++)decode(list.getCompound(i)); // Never rewrite unknown/malformed records.
         list.add(encode(entry));while(list.size()>MAX_ENTRIES)list.remove(0);
         CompoundTag next=new CompoundTag();next.putInt("Version",1);next.put("Entries",list);
         GrimoireData.root(book).put(ROOT,next);return true;
      }catch(RuntimeException | LinkageError unsupportedData){return false;}
   }
   public static Entry previous(List<Entry> newestFirst,int index){
      if(index<0 || index>=newestFirst.size())return null;
      var current=newestFirst.get(index);
      for(int i=index+1;i<newestFirst.size();i++){var old=newestFirst.get(i);
         if(current.profession().equals(old.profession()) && current.level()==old.level() && current.variant().equals(old.variant())
            && current.result().equals(old.result()) && current.count()==old.count() && current.inputA().equals(old.inputA()) && current.inputB().equals(old.inputB()))return old;}
      return null;
   }
   private static CompoundTag encode(Entry e){
      var t=new CompoundTag();t.putLong("Time",e.time());t.putString("Profession",e.profession().toString());t.putInt("Level",e.level());t.putString("Payment",e.payment().name());
      t.putString("Result",e.result().toString());t.putInt("Count",e.count());t.putString("InputA",e.inputA().toString());t.putInt("AmountA",e.amountA());
      t.putString("InputB",e.inputB().toString());t.putInt("AmountB",e.amountB());t.putInt("InsightQuote",e.insightQuote());t.putUUID("Variant",e.variant());return t;
   }
   private static Entry decode(CompoundTag t){
      if(!t.getAllKeys().equals(Set.of("Time","Profession","Level","Payment","Result","Count","InputA","AmountA","InputB","AmountB","InsightQuote","Variant")))
         throw new IllegalArgumentException("Unknown journal fields");
      if(!t.contains("Time",Tag.TAG_LONG) || !t.hasUUID("Variant"))throw new IllegalArgumentException("Invalid journal identity");
      for(String key:List.of("Level","Count","AmountA","AmountB","InsightQuote"))if(!t.contains(key,Tag.TAG_INT))throw new IllegalArgumentException("Invalid journal number");
      for(String key:List.of("Profession","Payment","Result","InputA","InputB"))if(!t.contains(key,Tag.TAG_STRING))throw new IllegalArgumentException("Invalid journal text");
      try{return new Entry(t.getLong("Time"),new ResourceLocation(t.getString("Profession")),t.getInt("Level"),VillagerInsightMarket.Payment.valueOf(t.getString("Payment")),
         new ResourceLocation(t.getString("Result")),t.getInt("Count"),new ResourceLocation(t.getString("InputA")),t.getInt("AmountA"),new ResourceLocation(t.getString("InputB")),
         t.getInt("AmountB"),t.getInt("InsightQuote"),t.getUUID("Variant"));}
      catch(RuntimeException bad){throw new IllegalArgumentException("Invalid journal record",bad);}
   }
}
