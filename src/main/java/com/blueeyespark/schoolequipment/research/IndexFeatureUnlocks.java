package com.blueeyespark.schoolequipment.research;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
public final class IndexFeatureUnlocks {
   public static BookServices.Result purchase(ServerPlayer actor,UUID book,IndexFeature feature,BookUnlockRules.Payment payment,int revision,IndexFeatureAccess data){
      if(feature==null||payment==null)return new BookServices.Result(false,"Choose a valid feature and payment. Nothing spent.");
      if(!IndexAccess.allowed(actor)||!BookServices.accessible(actor,book))return new BookServices.Result(false,"Earn the Index milestone and carry this book or use its lectern.");
      UUID owner=actor.getUUID();if(data.owned(owner,feature))return new BookServices.Result(true,"Already unlocked. Nothing spent.");
      if(!data.writable(owner)||data.revision(owner)!=revision)return new BookServices.Result(false,"Unlock state changed or is read-only. Refresh; nothing spent.");
      if(feature.parent()!=null&&!data.owned(owner,feature.parent()))return new BookServices.Result(false,"Unlock "+feature.parent().title()+" first. Nothing spent.");
      if(feature.automatic())return new BookServices.Result(false,"This feature follows its prerequisite automatically.");
      if(payment==BookUnlockRules.Payment.ITEMS)return UnlockMaterials.pay(actor,feature.costs(),()->data.grant(owner,feature,revision));
      ItemStack original;CompoundTag tag;
      try{
         original=BookServices.paymentBook(actor,book).orElse(ItemStack.EMPTY);if(original.isEmpty())return new BookServices.Result(false,"Carry or equip this book for Insight payment; lectern access can use items.");var saved=original.save(new CompoundTag());var copy=original.copy();if(!saved.equals(copy.save(new CompoundTag()))||!GrimoireData.spendInsight(copy,feature.insight(),"Index unlock: "+feature.title()))return new BookServices.Result(false,"Insufficient or unsupported Insight. No items spent.");GrimoireData.touch(copy);tag=copy.getTag().copy();if(BookServices.paymentBook(actor,book).orElse(null)!=original||!saved.equals(original.save(new CompoundTag())))return new BookServices.Result(false,"Book changed. Refresh; nothing spent.");
      }catch(RuntimeException|LinkageError unavailable){return new BookServices.Result(false,"Item/provider inspection unavailable. Nothing spent.");}
      if(!data.grant(owner,feature,revision))return new BookServices.Result(false,"Unlock state changed. Nothing spent.");
      original.setTag(tag);actor.getInventory().setChanged();return new BookServices.Result(true,feature.title()+" permanently unlocked. Paid with "+payment.name()+".");
   }
   private IndexFeatureUnlocks(){}
}
