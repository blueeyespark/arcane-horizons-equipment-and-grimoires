package com.blueeyespark.schoolequipment.storage;

import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Native chest protocol/layout with server-owned persistent custody and book-access checks. */
public final class BookVaultMenu extends ChestMenu {
   private final UUID book,owner;private final Level openedLevel;private BookVaults.VaultInventory source;
   public BookVaultMenu(int id,Inventory inventory,BookVaults.VaultInventory vault,UUID book){
      super(MenuType.GENERIC_9x6,id,inventory,vault,6);this.book=book;owner=vault.owner();openedLevel=inventory.player.level();source=vault;
      if(!owner.equals(inventory.player.getUUID())||!stillValid(inventory.player))throw new IllegalArgumentException("Vault access unavailable");
   }
   @Override protected Slot addSlot(Slot slot){
      if(slot.container instanceof BookVaults.VaultInventory vault)slot=new Slot(slot.container,slot.getContainerSlot(),slot.x,slot.y){
         @Override public boolean mayPlace(ItemStack stack){return vault.accepts(stack);}
         @Override public boolean mayPickup(Player player){return BookVaultMenu.this.stillValid(player);}
      };return super.addSlot(slot);
   }
   @Override public boolean stillValid(Player player){return source!=null&&source.active()&&player.level()==openedLevel&&owner.equals(player.getUUID())&&BookServices.allowed(player,book,BookServices.Service.VAULT);}
   @Override public void clicked(int slot,int button,ClickType type,Player player){if(stillValid(player))super.clicked(slot,button,type,player);}
   @Override public ItemStack quickMoveStack(Player player,int index){if(!stillValid(player)||index<0||index>=slots.size()||index>=BookVaults.SLOTS&&!BookVaults.storable(slots.get(index).getItem()))return ItemStack.EMPTY;return super.quickMoveStack(player,index);}
}
