package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookStorage157GameTests {
   private record Fixture(FakePlayer actor,UUID book,BookVaults data){}
   private static Fixture fixture(GameTestHelper h,boolean persistent){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"SmithingTest"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);return new Fixture(actor,id,persistent?BookVaults.get(h.getLevel()):new BookVaults());}
   private static void supplies(Fixture f,BookServices.Service service){int slot=1;for(var cost:BookServices.costs(service))f.actor.getInventory().setItem(slot++,new ItemStack(cost.item(),cost.count()));}
   private static void unlock(GameTestHelper h,Fixture f,BookServices.Service service){supplies(f,service);var result=BookServices.unlock(f.actor,f.book,service,f.data.view(f.actor.getUUID()).revision(),BookServices.RULE_VERSION,f.data);h.assertTrue(result.success(),result.notice());}
   private static Fixture smithing(GameTestHelper h){var f=fixture(h,true);unlock(h,f,BookServices.Service.VAULT);unlock(h,f,BookServices.Service.CRAFTING);unlock(h,f,BookServices.Service.SMITHING);return f;}
   private static int count(Fixture f,Item item){int result=0;for(int slot=0;slot<f.actor.getInventory().getContainerSize();slot++){var stack=f.actor.getInventory().getItem(slot);if(stack.is(item))result+=stack.getCount();}return result;}
   private static void recipe(BookSmithingMenu menu){menu.slots.get(0).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));var base=new ItemStack(Items.DIAMOND_CHESTPLATE);base.setHoverName(Component.literal("Retain my name"));menu.slots.get(1).set(base);menu.slots.get(2).set(new ItemStack(Items.NETHERITE_INGOT));}
   @GameTest(template="empty") public static void smithingRequiresCraftingAndSpendsOnlyOnce(GameTestHelper h){
      var f=fixture(h,false);unlock(h,f,BookServices.Service.VAULT);supplies(f,BookServices.Service.SMITHING);var before=f.actor.getInventory().save(new ListTag());
      h.assertTrue(!BookServices.unlock(f.actor,f.book,BookServices.Service.SMITHING,f.data.view(f.actor.getUUID()).revision(),1,f.data).success()&&before.equals(f.actor.getInventory().save(new ListTag())),"Smithing skipped crafting or spent on failure");
      unlock(h,f,BookServices.Service.CRAFTING);unlock(h,f,BookServices.Service.SMITHING);supplies(f,BookServices.Service.SMITHING);int revision=f.data.view(f.actor.getUUID()).revision();before=f.actor.getInventory().save(new ListTag());
      h.assertTrue(BookServices.unlock(f.actor,f.book,BookServices.Service.SMITHING,revision,1,f.data).success()&&before.equals(f.actor.getInventory().save(new ListTag()))&&f.data.view(f.actor.getUUID()).revision()==revision,"Repeated unlock spent again");h.succeed();
   }
   @GameTest(template="empty") public static void versionOneVaultMigrationPreservesExactItemsAndLocksSmithing(GameTestHelper h){
      var data=new BookVaults();UUID owner=UUID.randomUUID();data.create(owner);var item=new ItemStack(Items.BOOKSHELF,21);item.setHoverName(Component.literal("History"));data.inventory(owner).orElseThrow().setItem(7,item);data.unlockCrafting(owner,data.view(owner).revision());var old=data.save(new CompoundTag());old.putInt("Version",1);old.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).remove("Smithing");old.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).remove("Anvil");var original=old.copy();
      var migrated=BookVaults.load(old);h.assertTrue(!migrated.readOnly()&&migrated.view(owner).crafting()&&!migrated.view(owner).smithing()&&ItemStack.matches(item,migrated.inventory(owner).orElseThrow().getItem(7))&&old.equals(original),"Migration rewrote input, lost items or granted new workspace");
      h.assertTrue(BookVaults.load(migrated.save(new CompoundTag())).view(owner).crafting(),"Migrated save did not reload");h.succeed();
   }
   @GameTest(template="empty") public static void invalidSmithingFlagsRemainPreservedReadOnly(GameTestHelper h){
      var data=new BookVaults();UUID owner=UUID.randomUUID();data.create(owner);var saved=data.save(new CompoundTag());saved.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).putBoolean("Smithing",true);var loaded=BookVaults.load(saved);
      h.assertTrue(loaded.readOnly()&&loaded.save(new CompoundTag()).equals(saved),"Smithing without crafting was silently accepted/erased");h.succeed();
   }
   @GameTest(template="empty") public static void nativeSmithingConsumesTemplateAndInputsAndRetainsBaseData(GameTestHelper h){
      var f=smithing(h);var menu=new BookSmithingMenu(9,f.actor.getInventory(),f.book);recipe(menu);
      h.assertTrue(menu.slots.get(3).getItem().is(Items.NETHERITE_CHESTPLATE)&&menu.slots.get(3).getItem().getHoverName().getString().equals("Retain my name"),"Native upgrade or base metadata missing");
      menu.quickMoveStack(f.actor,3);menu.removed(f.actor);h.assertTrue(count(f,Items.NETHERITE_CHESTPLATE)==1&&count(f,Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)==0&&count(f,Items.DIAMOND_CHESTPLATE)==0&&count(f,Items.NETHERITE_INGOT)==0,"Smithing output/input conservation failed");h.succeed();
   }
   @GameTest(template="empty") public static void smithingCloseReturnsAllUnusedInputsExactlyOnce(GameTestHelper h){
      var f=smithing(h);var menu=new BookSmithingMenu(9,f.actor.getInventory(),f.book);recipe(menu);menu.removed(f.actor);menu.removed(f.actor);
      h.assertTrue(count(f,Items.DIAMOND_CHESTPLATE)==1&&count(f,Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)==1&&count(f,Items.NETHERITE_INGOT)==1&&count(f,Items.NETHERITE_CHESTPLATE)==0,"Closing lost inputs or granted preview");h.succeed();
   }
   @GameTest(template="empty") public static void lostBookCannotTakeSmithingResultButRawInputsReturn(GameTestHelper h){
      var f=smithing(h);var menu=new BookSmithingMenu(9,f.actor.getInventory(),f.book);recipe(menu);f.actor.getInventory().setItem(0,ItemStack.EMPTY);menu.clicked(3,0,ClickType.PICKUP,f.actor);
      h.assertTrue(!menu.stillValid(f.actor)&&menu.getCarried().isEmpty()&&menu.quickMoveStack(f.actor,3).isEmpty(),"Lost book retained smithing access");menu.removed(f.actor);h.assertTrue(count(f,Items.DIAMOND_CHESTPLATE)==1&&count(f,Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)==1&&count(f,Items.NETHERITE_CHESTPLATE)==0,"Revocation lost or duplicated inputs");h.succeed();
   }
   @GameTest(template="empty") public static void sortPreservesExactVariantsAndRejectsStaleRevision(GameTestHelper h){
      var data=new BookVaults();UUID owner=UUID.randomUUID();data.create(owner);var inv=data.inventory(owner).orElseThrow();var named=new ItemStack(Items.BOOKSHELF,14);named.setHoverName(Component.literal("Unmerged"));inv.setItem(0,new ItemStack(Items.ZOMBIE_HEAD));inv.setItem(7,named);inv.setItem(8,new ItemStack(Items.BOOKSHELF,32));int old=data.view(owner).revision();inv.setItem(11,new ItemStack(Items.AMETHYST_SHARD,64));var before=data.save(new CompoundTag());
      h.assertTrue(!data.sort(owner,old)&&data.save(new CompoundTag()).equals(before),"Stale sort changed stored items");h.assertTrue(data.sort(owner,data.view(owner).revision()),"Current sort rejected");
      h.assertTrue(inv.getItem(0).is(Items.AMETHYST_SHARD)&&inv.getItem(0).getCount()==64&&inv.getItem(3).is(Items.ZOMBIE_HEAD)&&ItemStack.matches(named,inv.getItem(2))&&inv.getItem(1).getCount()==32&&data.view(owner).occupied()==4,"Sorting changed quantities, metadata or order");
      var saved=data.save(new CompoundTag());h.assertTrue(BookVaults.load(saved).save(new CompoundTag()).equals(saved)&&!data.sort(UUID.randomUUID(),0),"Sorted persistence/owner validation failed");h.succeed();
   }
}
