package com.blueeyespark.schoolequipment.storage;
import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
/** Native recipes, registered content and Forge hooks; no replacement world block. */
public final class BookCartographyTableMenu extends CartographyTableMenu {
   private final UUID book,owner;private final net.minecraft.world.level.Level level;
   public BookCartographyTableMenu(int id,Inventory inventory,UUID book){this(id,inventory,book,false);}
   public BookCartographyTableMenu(int id,Inventory inventory,UUID book,boolean embedded){super(id,inventory,ContainerLevelAccess.create(inventory.player.level(),inventory.player.blockPosition()));this.book=book;owner=inventory.player.getUUID();level=inventory.player.level();if(!embedded&&!stillValid(inventory.player))throw new IllegalArgumentException("Station locked");}
   @Override public boolean stillValid(Player p){return p.level()==level&&owner.equals(p.getUUID())&&BookStation.CARTOGRAPHY.allowed(p,book);}
   @Override public void clicked(int slot,int button,ClickType type,Player p){if(stillValid(p))super.clicked(slot,button,type,p);}
   @Override public boolean clickMenuButton(Player p,int id){return stillValid(p)&&super.clickMenuButton(p,id);}
   @Override public ItemStack quickMoveStack(Player p,int slot){return stillValid(p)&&slot>=0&&slot<slots.size()?super.quickMoveStack(p,slot):ItemStack.EMPTY;}
}
