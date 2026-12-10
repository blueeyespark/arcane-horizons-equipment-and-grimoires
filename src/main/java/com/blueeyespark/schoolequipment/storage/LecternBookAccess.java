package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Server-issued proximity access to a real placed book, never to another player's vault. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class LecternBookAccess {
   private record Anchor(ResourceKey<Level> dimension,BlockPos pos,UUID book){}
   private static final Map<Player,Anchor> ACCESS=new WeakHashMap<>();
   private LecternBookAccess(){}
   private static boolean nearby(Player player,BlockPos pos){return player!=null&&!player.level().isClientSide&&player.isAlive()&&!player.isSpectator()&&player.level().hasChunkAt(pos)&&player.distanceToSqr(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5)<=64;}
   public static boolean bind(Player player,BlockPos pos,UUID book){
      if(book==null||!nearby(player,pos)||!(player.level().getBlockEntity(pos) instanceof LecternBlockEntity lectern))return false;
      var stack=lectern.getBook();if(!GrimoireLocator.isMaster(stack)||!GrimoireData.hasPersistentBookId(stack)||!book.equals(GrimoireData.bookId(stack)))return false;
      ACCESS.put(player,new Anchor(player.level().dimension(),pos.immutable(),book));return true;
   }
   public static boolean available(Player player,UUID book){
      var anchor=ACCESS.get(player);if(anchor==null||!anchor.book.equals(book))return false;
      boolean valid=player.level().dimension().equals(anchor.dimension)&&nearby(player,anchor.pos)&&player.level().getBlockEntity(anchor.pos) instanceof LecternBlockEntity lectern&&GrimoireLocator.isMaster(lectern.getBook())&&GrimoireData.hasPersistentBookId(lectern.getBook())&&anchor.book.equals(GrimoireData.bookId(lectern.getBook()));
      if(!valid)ACCESS.remove(player);return valid;
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void interact(PlayerInteractEvent.RightClickBlock event){
      var player=event.getEntity();var level=event.getLevel();var pos=event.getPos();
      if(!(level.getBlockEntity(pos) instanceof LecternBlockEntity lectern))return;
      var held=player.getItemInHand(event.getHand());var placed=lectern.getBook();
      if(placed.isEmpty()&&GrimoireLocator.isMaster(held)){
         if(level.isClientSide){event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);return;}
         if(!nearby(player,pos)||!player.getAbilities().mayBuild||!level.mayInteract(player,pos))return;
         if(!GrimoireData.hasPersistentBookId(held))GrimoireData.persistBookId(held,UUID.randomUUID());
         if(LecternBlock.tryPlaceBook(player,level,pos,level.getBlockState(pos),held)){event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);}return;
      }
      if(!GrimoireLocator.isMaster(placed))return;
      // Consume both hands on both sides. Letting offhand fall through can open
      // the native lectern reader during our server-confirmed open/retrieval.
      event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
      if(event.getHand()!=InteractionHand.MAIN_HAND)return;
      event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
      if(level.isClientSide||!nearby(player,pos)||!level.mayInteract(player,pos))return;
      if(player.isShiftKeyDown()&&held.isEmpty()&&player.getAbilities().mayBuild){
         var removed=placed.copy();lectern.setBook(ItemStack.EMPTY);LecternBlock.resetBookState(player,level,pos,level.getBlockState(pos),false);lectern.setChanged();player.setItemInHand(event.getHand(),removed);player.getInventory().setChanged();player.containerMenu.broadcastChanges();ACCESS.remove(player);return;
      }
      if(!GrimoireData.hasPersistentBookId(placed)){GrimoireData.persistBookId(placed,UUID.randomUUID());lectern.setChanged();}
      UUID id=GrimoireData.bookId(placed);
      if(player instanceof ServerPlayer actor&&!com.blueeyespark.schoolequipment.research.IndexAccess.observe(actor,placed)){
         var progress=com.blueeyespark.schoolequipment.research.IndexAccess.progress(placed);
         actor.displayClientMessage(net.minecraft.network.chat.Component.literal("Index locked: "+progress.spells()+"/10 unlocked spells; "+progress.masters()+"/4 spells at Mastery Rank 5. Pick up the book to practise."),true);return;
      }
      if(bind(player,pos,id)&&player instanceof ServerPlayer actor)ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new OpenBookStoragePacket(id));
   }
}
