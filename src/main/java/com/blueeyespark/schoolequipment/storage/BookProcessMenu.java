package com.blueeyespark.schoolequipment.storage;
import com.blueeyespark.schoolequipment.registry.ArchiveMenus;
import java.util.UUID;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ComposterBlock;

/** Compact real input/output menu for stations that have no vanilla screen. */
public final class BookProcessMenu extends AbstractContainerMenu {
   public final BookStation station;private final UUID book,owner;private final net.minecraft.world.level.Level level;private final ContainerData data;
   public BookProcessMenu(int id,Inventory inv,UUID book,BookStation station){this(id,inv,book,station,new SimpleContainer(5),new SimpleContainerData(4));}
   public BookProcessMenu(int id,Inventory inv,UUID book,BookStation station,Container items,ContainerData data){
      super(ArchiveMenus.PROCESS.get(),id);if(station!=BookStation.CAMPFIRE&&station!=BookStation.COMPOSTER)throw new IllegalArgumentException("Station menu");this.station=station;this.book=book;owner=inv.player.getUUID();level=inv.player.level();this.data=data;
      addSlot(new Slot(items,0,44,35){@Override public boolean mayPlace(ItemStack s){return BookVaults.storable(s)&&(station==BookStation.CAMPFIRE||ComposterBlock.COMPOSTABLES.getFloat(s.getItem())>0);}});
      addSlot(new Slot(items,4,116,35){@Override public boolean mayPlace(ItemStack s){return false;}@Override public void onTake(Player p,ItemStack s){s.onCraftedBy(p.level(),p,s.getCount());super.onTake(p,s);}});
      for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,col+row*9+9,8+col*18,84+row*18));for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,142));addDataSlots(data);
   }
   public int progress(){return data.get(2);}public int duration(){return Math.max(1,data.get(3));}
   @Override public boolean stillValid(Player p){return p.level()==level&&p.getUUID().equals(owner)&&station.allowed(p,book);}
   @Override public void clicked(int slot,int button,ClickType type,Player p){if(stillValid(p))super.clicked(slot,button,type,p);}
   @Override public ItemStack quickMoveStack(Player p,int slot){if(!stillValid(p)||slot<0||slot>=slots.size())return ItemStack.EMPTY;var source=slots.get(slot);if(!source.hasItem())return ItemStack.EMPTY;var stack=source.getItem();var before=stack.copy();if(slot<2){if(!moveItemStackTo(stack,2,slots.size(),true))return ItemStack.EMPTY;}else if(!slots.get(0).mayPlace(stack)||!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;if(stack.isEmpty())source.set(ItemStack.EMPTY);else source.setChanged();source.onTake(p,before.copyWithCount(before.getCount()-stack.getCount()));return before;}
}
