package com.blueeyespark.schoolequipment.storage;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
/** Fixed server prices; upgrade grant and staged debit are one main-thread operation, never a physical disk. */
public final class ArchiveCapacityShop {
   private ArchiveCapacityShop(){}
   public static BookServices.Result purchase(ServerPlayer actor,UUID book,ArchiveCapacityTier target,int revision){return purchase(actor,book,target,revision,BookArchiveData.get(actor.serverLevel()));}
   public static BookServices.Result purchase(ServerPlayer actor,UUID book,ArchiveCapacityTier target,int revision,BookArchiveData data){
      if(!IndexAccess.allowed(actor)||!BookServices.allowed(actor,book,BookServices.Service.VAULT))return new BookServices.Result(false,"Unlock the Index and Storage, then carry this book or use its lectern.");
      if(!IndexFeatureAccess.get(actor.serverLevel()).owned(actor.getUUID(),IndexFeature.INSIGHT_SHOP))return new BookServices.Result(false,"Unlock Insight Shop in the Index before buying capacity.");
      var view=data.view(actor.getUUID());if(view.readOnly()||view.revision()!=revision)return new BookServices.Result(false,"Storage changed or is read-only. Refresh; no Insight spent.");
      if(target==null||view.capacity()>BookArchiveData.MAX_CAPACITY-target.capacity())return new BookServices.Result(false,"Storage capacity limit reached. No Insight spent.");
      var original=BookServices.paymentBook(actor,book).orElse(ItemStack.EMPTY);if(original.isEmpty())return new BookServices.Result(false,"Carry or equip this same book to pay Insight; no other book is charged.");
      int price=target.purchasePrice();CompoundTag after;
      try{var before=original.save(new CompoundTag());var staged=original.copy();if(!before.equals(staged.save(new CompoundTag())))return new BookServices.Result(false,"Book data could not be copied safely. No Insight spent.");
         if(!GrimoireData.spendInsight(staged,price,"Archive expansion +"+target.label()))return new BookServices.Result(false,"Not enough supported Insight. No upgrade or debit was made.");
         GrimoireData.touch(staged);after=staged.getTag().copy();
         if(BookServices.paymentBook(actor,book).orElse(null)!=original||!before.equals(original.save(new CompoundTag())))return new BookServices.Result(false,"Book changed. Refresh before paying.");
      }catch(RuntimeException|LinkageError unavailable){return new BookServices.Result(false,"Book/provider inspection unavailable. No Insight spent.");}
      if(!data.addCapacity(actor.getUUID(),revision,target))return new BookServices.Result(false,"Storage changed. No Insight spent.");
      original.setTag(after);actor.getInventory().setChanged();
      return new BookServices.Result(true,"Added "+target.label()+" for "+price+" Insight. Buy this expansion again anytime.");
   }
}
