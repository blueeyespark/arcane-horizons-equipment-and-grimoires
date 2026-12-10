package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.network.ArchiveRequestPacket;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraftforge.common.util.FakePlayer;

public final class Workshop230Checks {
   private record Fixture(FakePlayer actor,UUID book,ArchiveMenu menu,BookArchiveData data){}
   private static Fixture fixture(GameTestHelper h,boolean unlock){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Workshop230"));UUID book=UUID.randomUUID();var item=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(item,book);actor.getInventory().setItem(0,item);
      var vault=BookVaults.get(h.getLevel());vault.create(actor.getUUID());vault.unlockCrafting(actor.getUUID(),vault.view(actor.getUUID()).revision());
      if(unlock){vault.unlockSmithing(actor.getUUID(),vault.view(actor.getUUID()).revision());vault.unlockAnvil(actor.getUUID(),vault.view(actor.getUUID()).revision());}
      h.assertTrue(BookWorkshopMenus.openArchive(actor,book),"Archive failed to open");return new Fixture(actor,book,(ArchiveMenu)actor.containerMenu,BookArchiveData.get(h.getLevel()));
   }
   private static void rename(Fixture f,String name,int sequence){f.menu.request(new ArchiveRequestPacket(f.menu.containerId,f.menu.session,sequence,ArchiveRequestPacket.Action.RENAME_ANVIL,f.data.revision(f.actor.getUUID()),0,ArchiveGrid.Sort.NAME,name,new UUID(0,0)));}
   public static void enchantmentSearchKeepsVariants(GameTestHelper h){
      var mending=EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.MENDING,1));var curse=new ItemStack(Items.DIAMOND_SWORD);curse.enchant(Enchantments.VANISHING_CURSE,1);var before=mending.save(new CompoundTag());
      h.assertTrue(VaultSearch.matches(mending,"mending level 1")&&VaultSearch.matches(mending,"minecraft:mending")&&VaultSearch.matches(curse,"curse vanishing"),"Enchantment names, IDs or levels cannot be found");
      h.assertTrue(!VaultSearch.matches(new ItemStack(Items.BOOK),"mending")&&!VaultSearch.matches(mending,"sharpness")&&before.equals(mending.save(new CompoundTag())),"Search misidentifies or mutates enchantments");h.succeed();
   }
   public static void embeddedSmithingStoresNativeOutput(GameTestHelper h){
      var f=fixture(h,true);var m=f.menu;h.assertTrue(m.clickMenuButton(f.actor,26)&&m.combinerOpen(true),"Smithing did not open within archive");
      m.slots.get(75).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));m.slots.get(76).set(new ItemStack(Items.DIAMOND_SWORD));m.slots.get(77).set(new ItemStack(Items.NETHERITE_INGOT));m.broadcastChanges();
      h.assertTrue(m.slots.get(78).getItem().is(Items.NETHERITE_SWORD),"Native smithing preview missing");m.quickMoveStack(f.actor,78);
      h.assertTrue(f.actor.containerMenu==m&&f.data.view(f.actor.getUUID()).items().stream().anyMatch(i->i.sample().is(Items.NETHERITE_SWORD)&&i.amount()==1)&&m.slots.get(75).getItem().isEmpty()&&m.slots.get(76).getItem().isEmpty()&&m.slots.get(77).getItem().isEmpty(),"Smithing lost terminal context, skipped costs or lost result");m.quickMoveStack(f.actor,78);h.assertTrue(f.data.view(f.actor.getUUID()).stored()==1,"Smithing result duplicated");m.removed(f.actor);h.succeed();
   }
   public static void embeddedAnvilChargesOnce(GameTestHelper h){
      var f=fixture(h,true);var m=f.menu;f.actor.setExperienceLevels(20);h.assertTrue(m.clickMenuButton(f.actor,24),"Anvil access failed");m.slots.get(72).set(new ItemStack(Items.IRON_SWORD));m.broadcastChanges();rename(f,"Named sword",1);m.broadcastChanges();
      int cost=m.anvilCost();h.assertTrue(cost>0&&m.slots.get(74).getItem().getHoverName().getString().equals("Named sword"),"Anvil rename preview/cost missing");m.quickMoveStack(f.actor,74);
      h.assertTrue(f.actor.experienceLevel==20-cost&&f.data.view(f.actor.getUUID()).stored()==1&&f.data.view(f.actor.getUUID()).items().get(0).sample().getHoverName().getString().equals("Named sword")&&m.slots.get(72).getItem().isEmpty(),"Native anvil rename skipped XP or lost item");m.quickMoveStack(f.actor,74);h.assertTrue(f.actor.experienceLevel==20-cost&&f.data.view(f.actor.getUUID()).stored()==1,"Repeated result charged or duplicated");m.removed(f.actor);h.succeed();
   }
   public static void fullArchiveKeepsCombinerInputs(GameTestHelper h){
      var f=fixture(h,true);for(int i=0;i<64;i++)h.assertTrue(f.data.deposit(f.actor.getUUID(),f.data.revision(f.actor.getUUID()),new ItemStack(Items.STONE,64)).isEmpty(),"Could not fill archive");var m=f.menu;f.actor.setExperienceLevels(20);m.clickMenuButton(f.actor,24);m.slots.get(72).set(new ItemStack(Items.IRON_SWORD));m.broadcastChanges();rename(f,"Kept sword",1);m.broadcastChanges();m.quickMoveStack(f.actor,74);
      h.assertTrue(f.actor.experienceLevel==20&&m.slots.get(72).getItem().is(Items.IRON_SWORD)&&!m.slots.get(74).getItem().isEmpty()&&f.data.view(f.actor.getUUID()).stored()==4096,"Full archive consumed source or XP");
      m.clickMenuButton(f.actor,25);m.removed(f.actor);m.removed(f.actor);int swords=0;for(var item:f.actor.getInventory().items)if(item.is(Items.IRON_SWORD))swords+=item.getCount();h.assertTrue(swords==1,"Closing/reclosing lost or duplicated inputs");h.succeed();
   }
   public static void combinerLocksAndNormalPickup(GameTestHelper h){
      var locked=fixture(h,false);h.assertTrue(!locked.menu.clickMenuButton(locked.actor,24)&&!locked.menu.clickMenuButton(locked.actor,26)&&!locked.menu.slots.get(72).mayPlace(new ItemStack(Items.IRON_SWORD)),"Locked station accepts inputs");locked.menu.removed(locked.actor);
      var f=fixture(h,true);var m=f.menu;f.actor.setExperienceLevels(20);m.setCarried(new ItemStack(Items.STONE));h.assertTrue(m.clickMenuButton(f.actor,24)&&m.getCarried().is(Items.STONE),"Opening a tab blocks or loses withdrawn cursor items");m.setCarried(ItemStack.EMPTY);m.slots.get(72).set(new ItemStack(Items.IRON_SWORD));m.broadcastChanges();rename(f,"Cursor sword",1);m.broadcastChanges();int cost=m.anvilCost();
      h.assertTrue(!m.canTakeItemForPickAll(m.slots.get(74).getItem(),m.slots.get(74)),"Pick-all can bypass result consumption");m.clicked(74,0,ClickType.PICKUP,f.actor);h.assertTrue(m.getCarried().getHoverName().getString().equals("Cursor sword")&&f.actor.experienceLevel==20-cost&&m.slots.get(72).getItem().isEmpty(),"Normal result pickup skipped native consumption");m.setCarried(ItemStack.EMPTY);
      m.slots.get(72).set(new ItemStack(Items.IRON_SWORD));f.actor.getInventory().setItem(0,ItemStack.EMPTY);m.clicked(72,0,ClickType.PICKUP,f.actor);h.assertTrue(m.getCarried().isEmpty()&&m.slots.get(72).getItem().is(Items.IRON_SWORD),"Revoked book still allows transfers");m.removed(f.actor);h.succeed();
   }
}
