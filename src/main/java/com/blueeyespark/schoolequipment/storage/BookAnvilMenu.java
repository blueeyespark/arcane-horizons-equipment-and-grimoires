package com.blueeyespark.schoolequipment.storage;

import java.util.UUID;
import java.util.Optional;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Native anvil rules/XP and provider hooks. Virtual station effects cannot damage world anvils. */
public final class BookAnvilMenu extends AnvilMenu {
   private final UUID book,owner;private final Level openedLevel;private final Access nativeAccess;
   private static final class Access implements ContainerLevelAccess {
      final Level level;final BlockPos pos;boolean taking;
      Access(Player player){level=player.level();pos=player.blockPosition();}
      @Override public <T> Optional<T> evaluate(BiFunction<Level,BlockPos,T> function){return Optional.ofNullable(function.apply(level,pos));}
      @Override public void execute(BiConsumer<Level,BlockPos> function){if(!taking)function.accept(level,pos);}
   }
   public BookAnvilMenu(int id,Inventory inventory,UUID book){this(id,inventory,book,new Access(inventory.player),false);}
   public BookAnvilMenu(int id,Inventory inventory,UUID book,boolean embedded){this(id,inventory,book,new Access(inventory.player),embedded);}
   private BookAnvilMenu(int id,Inventory inventory,UUID book,Access access,boolean embedded){super(id,inventory,access);nativeAccess=access;this.book=book;owner=inventory.player.getUUID();openedLevel=inventory.player.level();if(!embedded&&!stillValid(inventory.player))throw new IllegalArgumentException("Anvil unlock/book unavailable");}
   @Override protected void onTake(Player player,ItemStack output){nativeAccess.taking=true;try{super.onTake(player,output);}finally{nativeAccess.taking=false;}openedLevel.levelEvent(1030,player.blockPosition(),0);}
   @Override public boolean stillValid(Player player){return player.level()==openedLevel&&owner.equals(player.getUUID())&&BookServices.allowed(player,book,BookServices.Service.ANVIL);}
   @Override public void clicked(int slot,int button,ClickType type,Player player){if(stillValid(player))super.clicked(slot,button,type,player);}
   @Override public ItemStack quickMoveStack(Player player,int index){return stillValid(player)&&index>=0&&index<slots.size()&&(index!=2||slots.get(2).mayPickup(player))?super.quickMoveStack(player,index):ItemStack.EMPTY;}
}
