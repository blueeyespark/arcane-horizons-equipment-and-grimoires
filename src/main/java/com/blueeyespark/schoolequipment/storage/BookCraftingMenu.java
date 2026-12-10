package com.blueeyespark.schoolequipment.storage;

import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Native crafting grid, recipe book, result/remainder hooks and close recovery; no network-stock debit. */
public final class BookCraftingMenu extends CraftingMenu {
   private final UUID book,owner;private final Level openedLevel;
   public BookCraftingMenu(int id,Inventory inventory,UUID book){
      // A real level access is required for native grid updates AND returning inputs on close.
      super(id,inventory,ContainerLevelAccess.create(inventory.player.level(),inventory.player.blockPosition()));
      this.book=book;owner=inventory.player.getUUID();openedLevel=inventory.player.level();if(!stillValid(inventory.player))throw new IllegalArgumentException("Crafting unlock/book unavailable");
   }
   @Override public boolean stillValid(Player player){return player.level()==openedLevel&&owner.equals(player.getUUID())&&BookServices.allowed(player,book,BookServices.Service.CRAFTING);}
   @Override public void clicked(int slot,int button,ClickType type,Player player){if(stillValid(player))super.clicked(slot,button,type,player);}
   @Override public ItemStack quickMoveStack(Player player,int index){return stillValid(player)&&index>=0&&index<slots.size()?super.quickMoveStack(player,index):ItemStack.EMPTY;}
}
