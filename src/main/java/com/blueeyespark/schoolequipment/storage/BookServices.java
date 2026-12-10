package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** New, independently owned unlocks. Old/copy/imported book tags never grant access. */
public final class BookServices {
   public enum Service { VAULT, CRAFTING, SMITHING, ANVIL }
   public record Cost(Item item,int count){}
   public record Result(boolean success,String notice){}
   public static final int RULE_VERSION=1;
   private BookServices(){}
   public static List<Cost> costs(Service service){return BookUnlockRules.rule(service).items();}
   public static int insightCost(Service service){return BookUnlockRules.rule(service).insight();}
   /** Currency is drawn only from the explicitly addressed carried/equipped book. */
   public static Optional<ItemStack> paymentBook(Player player,UUID book){return carries(player,book)?GrimoireLocator.findMaster(player,book).filter(BookFinancialState::supported):Optional.empty();}
   public static boolean unlocked(BookVaults.View view,Service service){return switch(service){case VAULT->view.vault();case CRAFTING->view.crafting();case SMITHING->view.smithing();case ANVIL->view.anvil();};}
   public static boolean carries(Player player,UUID book){return player!=null&&!player.level().isClientSide&&player.isAlive()&&!player.isSpectator()&&book!=null&&GrimoireLocator.findMaster(player,book).filter(stack->GrimoireData.hasPersistentBookId(stack)&&GrimoireData.bookId(stack).equals(book)).isPresent();}
   public static boolean accessible(Player player,UUID book){return carries(player,book)||player!=null&&book!=null&&LecternBookAccess.available(player,book);}
   public static boolean allowed(Player player,UUID book,Service service){if(!accessible(player,book)||!(player.level() instanceof ServerLevel level))return false;var data=BookVaults.get(level);var view=data.view(player.getUUID());return !view.readOnly()&&unlocked(view,service);}
   public static boolean plain(ItemStack stack,Item item){
      if(!stack.is(item)||stack.hasTag()||stack.getCount()<1||stack.getCount()>Math.min(64,stack.getMaxStackSize()))return false;
      var baseline=new ItemStack(item,stack.getCount());stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);baseline.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);
      stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM);baseline.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM);
      // Empty compounds are semantically plain, but ItemStack.save retains them.
      // Compare copies; never remove metadata from the player's actual stack.
      var actual=stack.save(new net.minecraft.nbt.CompoundTag());
      var expected=baseline.save(new net.minecraft.nbt.CompoundTag());
      if(actual.contains("tag",net.minecraft.nbt.Tag.TAG_COMPOUND)&&actual.getCompound("tag").isEmpty())actual.remove("tag");
      if(expected.contains("tag",net.minecraft.nbt.Tag.TAG_COMPOUND)&&expected.getCompound("tag").isEmpty())expected.remove("tag");
      return !stack.hasTag()&&actual.equals(expected);
   }
   public static int held(Player player,Item item){return UnlockMaterials.available(player,item);}
   public static Result unlock(Player player,UUID book,Service service,int revision,int rule){return unlock(player,book,service,revision,rule,BookUnlockRules.Payment.ITEMS);}
   public static Result unlock(Player player,UUID book,Service service,int revision,int rule,BookUnlockRules.Payment payment){
      if(!(player instanceof net.minecraft.server.level.ServerPlayer actor)||!com.blueeyespark.schoolequipment.research.IndexAccess.allowed(actor))return new Result(false,"Earn the Index milestone before unlocking workshop services.");
      var data=BookVaults.get(actor.serverLevel());
      return payment==BookUnlockRules.Payment.ITEMS?unlock(player,book,service,revision,rule,data):unlockInsight(player,book,service,revision,rule,data);
   }
   /** Main-thread staged debit: no item fallback and no client-supplied price. */
   public static Result unlockInsight(Player player,UUID book,Service service,int revision,int rule,BookVaults data){
      if(!accessible(player,book)||rule!=RULE_VERSION)return new Result(false,"Carry the addressed book and refresh the unlock rules.");
      var owner=player.getUUID();var view=data.view(owner);
      if(view.readOnly()||view.revision()!=revision)return new Result(false,"Unlock state changed or is read-only. Refresh; no Insight spent.");
      if(unlocked(view,service))return new Result(true,"Already unlocked. No Insight spent.");
      if(!BookUnlockRules.prerequisiteMet(service,view.vault(),view.crafting()))return new Result(false,"Unlock the prerequisite workspace first. No Insight spent.");
      if(service==Service.VAULT&&!data.canCreate(owner))return new Result(false,"World vault capacity reached. No Insight spent.");
      var original=paymentBook(player,book).orElse(ItemStack.EMPTY);
      if(original.isEmpty())return new Result(false,"Carry or equip this book to pay Insight. Lectern access can use the item recipe.");
      net.minecraft.nbt.CompoundTag after;int price=insightCost(service);
      try{
         var before=original.save(new net.minecraft.nbt.CompoundTag());var staged=original.copy();
         if(!before.equals(staged.save(new net.minecraft.nbt.CompoundTag())))return new Result(false,"Book copy did not preserve item data. No Insight spent.");
         if(!GrimoireData.spendInsight(staged,price,"Workshop unlock: "+service.name()))return new Result(false,"Insufficient or unsupported Insight. No items spent.");
         GrimoireData.touch(staged);after=staged.getTag().copy();
         if(paymentBook(player,book).orElse(null)!=original||!before.equals(original.save(new net.minecraft.nbt.CompoundTag())))return new Result(false,"Book changed. Refresh before paying.");
      }catch(RuntimeException|LinkageError unavailable){return new Result(false,"Book/provider inspection unavailable. Refresh before retrying.");}
      boolean granted=service==Service.VAULT?data.create(owner):service==Service.CRAFTING?data.unlockCrafting(owner,revision):service==Service.SMITHING?data.unlockSmithing(owner,revision):data.unlockAnvil(owner,revision);
      if(!granted)return new Result(false,"Unlock state changed. No Insight spent.");
      original.setTag(after);player.getInventory().setChanged();
      return new Result(true,service.name()+" unlocked for "+price+" Insight. No items spent.");
   }

   /** Trusted server/test entry point. No client-supplied inventory/costs or owner UUID. */
   public static Result unlock(Player player,UUID book,Service service,int revision,int rule,BookVaults data){
      if(!accessible(player,book)||rule!=RULE_VERSION)return new Result(false,"Carry the book or use its nearby lectern, then refresh unlock rules.");
      var owner=player.getUUID();var view=data.view(owner);if(view.readOnly())return new Result(false,"Vault/progression data is preserved read-only; unlocks are unavailable.");if(view.revision()!=revision)return new Result(false,"Vault or unlock state changed. Refresh before spending materials.");
      if(unlocked(view,service))return new Result(true,"Already unlocked. No materials spent.");
      if(!BookUnlockRules.prerequisiteMet(service,view.vault(),view.crafting()))return new Result(false,"Unlock the prerequisite workspace first. No materials spent.");if(service==Service.VAULT&&!data.canCreate(owner))return new Result(false,"World vault capacity is reached. Existing vaults are retained; no materials spent.");
      return UnlockMaterials.pay(player,costs(service),()->service==Service.VAULT?data.create(owner):service==Service.CRAFTING?data.unlockCrafting(owner,revision):service==Service.SMITHING?data.unlockSmithing(owner,revision):data.unlockAnvil(owner,revision));
   }
}
