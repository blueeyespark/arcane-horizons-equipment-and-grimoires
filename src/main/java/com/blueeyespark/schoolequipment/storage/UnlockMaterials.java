package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** Shared plain-material accounting for Index and workshop unlocks. Never scans equipment or other owners. */
public final class UnlockMaterials {
   public static final int DISPLAY_LIMIT=2304;
   private UnlockMaterials(){}
   private static BookArchiveData.View archive(Player player){
      if(!(player.level() instanceof ServerLevel level))return null;
      var access=BookVaults.get(level).view(player.getUUID());if(!access.vault()||access.readOnly())return null;
      var view=BookArchiveData.get(level).view(player.getUUID());return view.readOnly()?null:view;
   }
   /** Counts are bounded by the existing snapshot contract; the UI displays the ceiling with a plus. */
   public static int available(Player player,Item item){
      long count=0;for(int i=0;i<36;i++){var stack=player.getInventory().getItem(i);if(BookServices.plain(stack,item))count+=stack.getCount();}
      var view=archive(player);if(view!=null)for(var entry:view.items())if(BookServices.plain(entry.sample(),item))count=Math.min(DISPLAY_LIMIT,count+Math.min(DISPLAY_LIMIT,entry.amount()));
      return (int)Math.min(DISPLAY_LIMIT,count);
   }
   public static String display(int count){return String.format(Locale.ROOT,"%,d",count)+(count>=DISPLAY_LIMIT?"+":"");}
   /** The grant must be our own pure entitlement operation: no provider/user callbacks or inventory edits. */
   public static BookServices.Result pay(Player player,List<BookServices.Cost> costs,BooleanSupplier grant){
      if(!(player.level() instanceof ServerLevel level))return new BookServices.Result(false,"Materials must be checked by the server. Nothing spent.");
      var before=new LinkedHashMap<Integer,CompoundTag>();var after=new LinkedHashMap<Integer,ItemStack>();
      var requests=new ArrayList<BookArchiveData.Withdrawal>();var totals=new LinkedHashMap<Item,Integer>();
      BookArchiveData.View view;
      try{
         for(var cost:costs){if(cost==null||cost.item()==null||cost.count()<1||cost.count()>64)return new BookServices.Result(false,"Unsupported material requirement. Nothing spent.");totals.merge(cost.item(),cost.count(),Math::addExact);}
         if(totals.isEmpty()||totals.size()>3||totals.values().stream().anyMatch(n->n>64))return new BookServices.Result(false,"Unsupported material requirement. Nothing spent.");
         view=archive(player);
         for(var cost:totals.entrySet()){
            int missing=cost.getValue();
            for(int slot=0;slot<36&&missing>0;slot++){
               var stack=player.getInventory().getItem(slot);if(!BookServices.plain(stack,cost.getKey()))continue;
               before.put(slot,stack.save(new CompoundTag()));var next=stack.copy();int take=Math.min(missing,next.getCount());next.shrink(take);after.put(slot,next);missing-=take;
            }
            if(view!=null)for(var entry:view.items()){
               if(missing==0)break;if(!BookServices.plain(entry.sample(),cost.getKey()))continue;
               int take=(int)Math.min(missing,Math.min(64,entry.amount()));requests.add(new BookArchiveData.Withdrawal(entry.id(),take));missing-=take;
            }
            if(missing>0)return new BookServices.Result(false,"Plain materials are missing from inventory and Arcane Storage. Nothing spent.");
         }
         for(var entry:before.entrySet())if(!entry.getValue().equals(player.getInventory().getItem(entry.getKey()).save(new CompoundTag())))return new BookServices.Result(false,"Inventory changed. Refresh; nothing spent.");
      }catch(RuntimeException|LinkageError unavailable){return new BookServices.Result(false,"Material inspection unavailable. Nothing spent.");}
      BooleanSupplier checkedGrant=()->{
         for(var entry:before.entrySet())if(!entry.getValue().equals(player.getInventory().getItem(entry.getKey()).save(new CompoundTag())))return false;
         return (requests.isEmpty()||BookArchiveData.get(level).revision(player.getUUID())==view.revision())&&grant.getAsBoolean();
      };
      boolean paid;
      try{paid=requests.isEmpty()?checkedGrant.getAsBoolean():BookArchiveData.get(level).consumeBatchExact(player.getUUID(),view.revision(),requests,checkedGrant);}
      catch(RuntimeException|LinkageError unavailable){return new BookServices.Result(false,"Material inspection unavailable. Nothing spent.");}
      if(!paid)return new BookServices.Result(false,"Unlock or storage changed. Refresh; nothing spent.");
      after.forEach((slot,stack)->player.getInventory().setItem(slot,stack));player.getInventory().setChanged();
      return new BookServices.Result(true,"Unlocked using plain materials from inventory and Arcane Storage.");
   }
}
