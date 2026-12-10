package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.LecternBookAccess;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class TesterFeedback165GameTests {
   private static PlayerInteractEvent.RightClickBlock event(FakePlayer p, BlockPos pos, InteractionHand hand) {
      return new PlayerInteractEvent.RightClickBlock(p,hand,pos,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
   }
   private static void transfer(GameTestHelper h, boolean creative) {
      var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"LecternFeedback"));
      var pos=h.absolutePos(new BlockPos(1,2,1));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+1.5);
      p.getAbilities().instabuild=creative;
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());
      book.getOrCreateTag().putString("TestProof","Retain exact metadata");var original=book.copy();
      p.setItemInHand(InteractionHand.MAIN_HAND,book);h.getLevel().setBlockAndUpdate(pos,Blocks.LECTERN.defaultBlockState());
      var place=event(p,pos,InteractionHand.MAIN_HAND);LecternBookAccess.interact(place);
      var lectern=(LecternBlockEntity)h.getLevel().getBlockEntity(pos);
      h.assertTrue(place.isCanceled()&&p.getMainHandItem().isEmpty()&&ItemStack.matches(original,lectern.getBook()),"Placement did not transfer exactly one book");
      var off=event(p,pos,InteractionHand.OFF_HAND);LecternBookAccess.interact(off);
      h.assertTrue(off.isCanceled()&&ItemStack.matches(original,lectern.getBook())&&p.getOffhandItem().isEmpty(),"Offhand fell through to native reader or moved the book");
      p.setShiftKeyDown(true);var take=event(p,pos,InteractionHand.MAIN_HAND);LecternBookAccess.interact(take);
      h.assertTrue(take.isCanceled()&&lectern.getBook().isEmpty()&&ItemStack.matches(original,p.getMainHandItem()),"Retrieval lost metadata or retained a second book");
      h.assertTrue(!h.getLevel().getBlockState(pos).getValue(LecternBlock.HAS_BOOK),"Lectern still advertises removed book");
      // A repeated pickup with the book still held cannot create another instance.
      LecternBookAccess.interact(event(p,pos,InteractionHand.MAIN_HAND));
      int count=0;for(int i=0;i<p.getInventory().getContainerSize();i++)if(GrimoireLocator.isMaster(p.getInventory().getItem(i)))count+=p.getInventory().getItem(i).getCount();
      count+=lectern.getBook().isEmpty()?0:lectern.getBook().getCount();
      h.assertTrue(count==1,"Repeated interaction duplicated the transferred book");h.succeed();
   }
   @GameTest(template="empty") public static void creativeLecternTransferAndOffhandConserveOneBook(GameTestHelper h){transfer(h,true);}
   @GameTest(template="empty") public static void survivalLecternTransferAndOffhandConserveOneBook(GameTestHelper h){transfer(h,false);}
   @GameTest(template="empty") public static void ordinaryBooksKeepNativeLecternInteraction(GameTestHelper h){
      var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"NativeLectern"));var pos=h.absolutePos(new BlockPos(1,2,1));
      h.getLevel().setBlockAndUpdate(pos,Blocks.LECTERN.defaultBlockState());var lectern=(LecternBlockEntity)h.getLevel().getBlockEntity(pos);lectern.setBook(new ItemStack(Items.WRITABLE_BOOK));
      var e=event(p,pos,InteractionHand.OFF_HAND);LecternBookAccess.interact(e);h.assertTrue(!e.isCanceled(),"Native book was intercepted");h.succeed();
   }
}
