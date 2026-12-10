package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Native item-combiner slots projected into the same authenticated archive menu. */
public final class ArchiveCombiners {
   public static final int ANVIL=72,ANVIL_RESULT=74,SMITHING=75,SMITHING_RESULT=78,END=79;
   private final Player actor;private final AnvilMenu anvil;private final SmithingMenu smithing;
   private final BooleanSupplier anvilAllowed,smithingAllowed;
   private CompoundTag anvilInput=new CompoundTag();
   public ArchiveCombiners(int id,Inventory inventory,UUID book,BooleanSupplier anvilAllowed,BooleanSupplier smithingAllowed){
      actor=inventory.player;this.anvilAllowed=anvilAllowed;this.smithingAllowed=smithingAllowed;
      anvil=actor.level().isClientSide?new AnvilMenu(id,inventory):new BookAnvilMenu(id,inventory,book,true);
      smithing=actor.level().isClientSide?new SmithingMenu(id,inventory):new BookSmithingMenu(id,inventory,book,true);
   }
   public boolean allowed(int index){return index>=ANVIL&&index<END&&(index<SMITHING?anvilAllowed:smithingAllowed).getAsBoolean();}
   public boolean result(int index){return index==ANVIL_RESULT||index==SMITHING_RESULT;}
   private ItemCombinerMenu nativeMenu(boolean smith){return smith?smithing:anvil;}
   public Slot proxy(int index){
      boolean smith=index>=SMITHING;Slot nativeSlot=nativeMenu(smith).slots.get(index-(smith?SMITHING:ANVIL));
      return new Slot(nativeSlot.container,nativeSlot.getContainerSlot(),-10000,-10000){
         @Override public boolean isActive(){return false;}
         @Override public boolean mayPlace(ItemStack item){return allowed(index)&&!result(index)&&BookVaults.storable(item)&&nativeSlot.mayPlace(item);}
         @Override public boolean mayPickup(Player p){return p==actor&&allowed(index)&&(!result(index)||BookVaults.storable(getItem()))&&(actor.level().isClientSide||nativeSlot.mayPickup(p));}
         @Override public int getMaxStackSize(){return nativeSlot.getMaxStackSize();}
         @Override public int getMaxStackSize(ItemStack item){return nativeSlot.getMaxStackSize(item);}
         @Override public void onTake(Player p,ItemStack item){nativeSlot.onTake(p,item);}
      };
   }
   public void update(){
      if(actor.level().isClientSide)return;
      var input=anvil.slots.get(0).getItem();var key=input.isEmpty()?new CompoundTag():input.copyWithCount(1).save(new CompoundTag());
      if(!key.equals(anvilInput)){anvilInput=key;anvil.setItemName(input.isEmpty()?"":input.getHoverName().getString());}
   }
   public int cost(){return anvil.getCost();}
   public boolean rename(String name){if(!anvilAllowed.getAsBoolean()||name.length()>50)return false;update();return anvil.setItemName(net.minecraft.SharedConstants.filterText(name));}
   public void clear(boolean smith){if(!actor.level().isClientSide)nativeMenu(smith).removed(actor);}
   public void close(){clear(false);clear(true);}
   /** Storage capacity is checked before native input/XP consumption. One result per explicit action. */
   public boolean storeResult(boolean smith,BookArchiveData data){
      int index=smith?SMITHING_RESULT:ANVIL_RESULT;if(!allowed(index))return false;
      update();var menu=nativeMenu(smith);menu.createResult();var slot=menu.slots.get(smith?3:2);
      var result=slot.getItem().copy();if(result.isEmpty()||!BookVaults.storable(result)||!slot.mayPickup(actor))return false;
      return data.depositBatchExact(actor.getUUID(),data.revision(actor.getUUID()),List.of(result),()->{
         if(!allowed(index)||!ItemStack.matches(result,slot.getItem())||!slot.mayPickup(actor))return false;
         slot.remove(result.getCount());slot.onTake(actor,result);return true;
      });
   }
}
