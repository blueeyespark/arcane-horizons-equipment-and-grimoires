package com.blueeyespark.schoolequipment.storage;

import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Native smithing templates, base items, additions and recipe hooks; no remote-stock debit. */
public final class BookSmithingMenu extends SmithingMenu {
   private final UUID book,owner;private final Level openedLevel;
   public BookSmithingMenu(int id,Inventory inventory,UUID book){this(id,inventory,book,false);}
   public BookSmithingMenu(int id,Inventory inventory,UUID book,boolean embedded){
      // A real level access is required for native grid updates AND returning inputs on close.
      super(id,inventory,ContainerLevelAccess.create(inventory.player.level(),inventory.player.blockPosition()));
      this.book=book;owner=inventory.player.getUUID();openedLevel=inventory.player.level();if(!embedded&&!stillValid(inventory.player))throw new IllegalArgumentException("Smithing unlock/book unavailable");
   }
   @Override public boolean stillValid(Player player){return player.level()==openedLevel&&owner.equals(player.getUUID())&&BookServices.allowed(player,book,BookServices.Service.SMITHING);}
   @Override public void clicked(int slot,int button,ClickType type,Player player){if(stillValid(player))super.clicked(slot,button,type,player);}
   @Override public ItemStack quickMoveStack(Player player,int index){return stillValid(player)&&index>=0&&index<slots.size()?super.quickMoveStack(player,index):ItemStack.EMPTY;}
}
