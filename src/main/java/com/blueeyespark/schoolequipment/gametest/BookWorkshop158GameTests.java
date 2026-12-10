package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookWorkshop158GameTests {
   private record Fixture(FakePlayer actor,UUID book,BookVaults data,BlockPos pos){}
   private static Fixture fixture(GameTestHelper h){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"WorkshopTest"));var pos=h.absolutePos(new BlockPos(1,2,1));actor.setPos(pos.getX()+0.5,pos.getY(),pos.getZ()+1.5);var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);book.setHoverName(Component.literal("Stationary workshop"));actor.setItemInHand(InteractionHand.MAIN_HAND,book);return new Fixture(actor,id,BookVaults.get(h.getLevel()),pos);}
   private static void unlock(GameTestHelper h,Fixture f,BookServices.Service service){int slot=2;for(var cost:BookServices.costs(service))f.actor.getInventory().setItem(slot++,new ItemStack(cost.item(),cost.count()));var result=BookServices.unlock(f.actor,f.book,service,f.data.view(f.actor.getUUID()).revision(),1,f.data);h.assertTrue(result.success(),result.notice());}
   private static LecternBlockEntity place(GameTestHelper h,Fixture f){h.getLevel().setBlockAndUpdate(f.pos,Blocks.LECTERN.defaultBlockState());var event=new PlayerInteractEvent.RightClickBlock(f.actor,InteractionHand.MAIN_HAND,f.pos,new BlockHitResult(Vec3.atCenterOf(f.pos),Direction.UP,f.pos,false));LecternBookAccess.interact(event);h.assertTrue(event.isCanceled()&&f.actor.getMainHandItem().isEmpty(),"Book placement failed or duplicated held book");return (LecternBlockEntity)h.getLevel().getBlockEntity(f.pos);}
   private static int count(Fixture f,Item item){int result=0;for(int slot=0;slot<f.actor.getInventory().getContainerSize();slot++){var stack=f.actor.getInventory().getItem(slot);if(stack.is(item))result+=stack.getCount();}return result;}
   @GameTest(template="empty") public static void lecternPlacementRenderingPersistenceAndRetrievalKeepExactBook(GameTestHelper h){
      var f=fixture(h);var original=f.actor.getMainHandItem().copy();var lectern=place(h,f);h.assertTrue(lectern.hasBook()&&h.getLevel().getBlockState(f.pos).getValue(LecternBlock.HAS_BOOK)&&ItemStack.matches(original,lectern.getBook()),"Native lectern recognition or exact placed book data missing");
      var saved=lectern.saveWithFullMetadata();var loaded=new LecternBlockEntity(f.pos,h.getLevel().getBlockState(f.pos));loaded.load(saved);h.assertTrue(ItemStack.matches(original,loaded.getBook()),"Lectern save lost Master Grimoire metadata");
      f.actor.setShiftKeyDown(true);var event=new PlayerInteractEvent.RightClickBlock(f.actor,InteractionHand.MAIN_HAND,f.pos,new BlockHitResult(Vec3.atCenterOf(f.pos),Direction.UP,f.pos,false));LecternBookAccess.interact(event);
      h.assertTrue(lectern.getBook().isEmpty()&&!h.getLevel().getBlockState(f.pos).getValue(LecternBlock.HAS_BOOK)&&ItemStack.matches(original,f.actor.getMainHandItem()),"Retrieval lost, changed or duplicated the book");h.succeed();
   }
   @GameTest(template="empty") public static void anchoredVaultWorksWithoutCarriedBookAndRevokesOnRemoval(GameTestHelper h){
      var f=fixture(h);unlock(h,f,BookServices.Service.VAULT);var lectern=place(h,f);h.assertTrue(!BookServices.carries(f.actor,f.book)&&LecternBookAccess.bind(f.actor,f.pos,f.book)&&BookServices.allowed(f.actor,f.book,BookServices.Service.VAULT),"Stationary book could not authorize personal vault");
      var menu=new BookVaultMenu(4,f.actor.getInventory(),f.data.inventory(f.actor.getUUID()).orElseThrow(),f.book);f.data.inventory(f.actor.getUUID()).orElseThrow().setItem(0,new ItemStack(Items.DIAMOND,3));lectern.setBook(ItemStack.EMPTY);menu.clicked(0,0,ClickType.PICKUP,f.actor);
      h.assertTrue(!menu.stillValid(f.actor)&&menu.getCarried().isEmpty()&&f.data.inventory(f.actor.getUUID()).orElseThrow().getItem(0).getCount()==3,"Removed book retained vault transfer access");h.succeed();
   }
   @GameTest(template="empty") public static void lecternDistanceAndBookIdentityAreRechecked(GameTestHelper h){
      var f=fixture(h);place(h,f);h.assertTrue(!LecternBookAccess.bind(f.actor,f.pos,UUID.randomUUID())&&LecternBookAccess.bind(f.actor,f.pos,f.book),"Forged book identifier bound to lectern");
      double px=f.actor.getX(),py=f.actor.getY(),pz=f.actor.getZ();f.actor.setPos(px+20,py,pz);h.assertTrue(!LecternBookAccess.available(f.actor,f.book),"Remote lectern access allowed");f.actor.setPos(px,py,pz);h.assertTrue(!LecternBookAccess.available(f.actor,f.book),"Expired anchor revived without interaction");h.succeed();
   }
   @GameTest(template="empty") public static void publicLecternDoesNotGrantAnotherPlayersUnlocksOrItems(GameTestHelper h){
      var f=fixture(h);unlock(h,f,BookServices.Service.VAULT);f.data.inventory(f.actor.getUUID()).orElseThrow().setItem(0,new ItemStack(Items.DIAMOND,16));place(h,f);var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"OtherReader"));other.setPos(f.actor.getX(),f.actor.getY(),f.actor.getZ());
      h.assertTrue(LecternBookAccess.bind(other,f.pos,f.book)&&!BookServices.allowed(other,f.book,BookServices.Service.VAULT)&&!f.data.view(other.getUUID()).vault()&&f.data.inventory(f.actor.getUUID()).orElseThrow().getItem(0).getCount()==16,"Lectern shared someone else's vault/unlocks");h.succeed();
   }
   @GameTest(template="empty") public static void craftingUnlockCanBeEarnedFromStationaryBook(GameTestHelper h){
      var f=fixture(h);unlock(h,f,BookServices.Service.VAULT);place(h,f);h.assertTrue(LecternBookAccess.bind(f.actor,f.pos,f.book),"Anchor failed");unlock(h,f,BookServices.Service.CRAFTING);var menu=new BookCraftingMenu(5,f.actor.getInventory(),f.book);menu.slots.get(1).set(new ItemStack(Items.OAK_LOG));h.assertTrue(menu.slots.get(0).getItem().is(Items.OAK_PLANKS),"Stationary workspace failed");menu.removed(f.actor);h.assertTrue(count(f,Items.OAK_LOG)==1,"Stationary crafting lost unused input");h.succeed();
   }
   @GameTest(template="empty") public static void anvilUsesNativeXpRenamingAndDoesNotDamageWorldAnvil(GameTestHelper h){
      var f=fixture(h);unlock(h,f,BookServices.Service.VAULT);unlock(h,f,BookServices.Service.CRAFTING);unlock(h,f,BookServices.Service.ANVIL);f.actor.experienceLevel=20;var standing=f.actor.blockPosition();h.getLevel().setBlockAndUpdate(standing,Blocks.ANVIL.defaultBlockState());f.actor.getRandom().setSeed(4096L);
      var menu=new BookAnvilMenu(8,f.actor.getInventory(),f.book);menu.slots.get(0).set(new ItemStack(Items.IRON_SWORD));menu.setItemName("Workshop blade");int cost=menu.getCost();h.assertTrue(cost>0&&menu.slots.get(2).getItem().getHoverName().getString().equals("Workshop blade"),"Native rename preview/cost missing");menu.quickMoveStack(f.actor,2);menu.removed(f.actor);
      h.assertTrue(count(f,Items.IRON_SWORD)==1&&f.actor.experienceLevel==20-cost&&h.getLevel().getBlockState(standing).is(Blocks.ANVIL),"Anvil consumed wrong XP/items or damaged a world block");h.succeed();
   }
   @GameTest(template="empty") public static void anvilCannotTakeWithoutXpAndReturnsUnusedInputs(GameTestHelper h){
      var f=fixture(h);unlock(h,f,BookServices.Service.VAULT);unlock(h,f,BookServices.Service.CRAFTING);unlock(h,f,BookServices.Service.ANVIL);f.actor.experienceLevel=0;var menu=new BookAnvilMenu(8,f.actor.getInventory(),f.book);menu.slots.get(0).set(new ItemStack(Items.IRON_SWORD));menu.setItemName("Unpaid");menu.clicked(2,0,ClickType.PICKUP,f.actor);
      h.assertTrue(menu.getCarried().isEmpty()&&menu.quickMoveStack(f.actor,2).isEmpty()&&!menu.slots.get(0).getItem().isEmpty(),"Unpaid rename granted output");menu.removed(f.actor);menu.removed(f.actor);h.assertTrue(count(f,Items.IRON_SWORD)==1,"Closing anvil lost or duplicated raw input");h.succeed();
   }
   @GameTest(template="empty") public static void schemaTwoMigrationKeepsSmithingButDoesNotGrantAnvil(GameTestHelper h){
      var data=new BookVaults();UUID owner=UUID.randomUUID();data.create(owner);data.unlockCrafting(owner,data.view(owner).revision());data.unlockSmithing(owner,data.view(owner).revision());var saved=data.save(new CompoundTag());saved.putInt("Version",2);saved.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).remove("Anvil");var source=saved.copy();var migrated=BookVaults.load(saved);
      h.assertTrue(!migrated.readOnly()&&migrated.view(owner).smithing()&&!migrated.view(owner).anvil()&&saved.equals(source),"Migration granted new anvil or modified source");h.succeed();
   }
}
