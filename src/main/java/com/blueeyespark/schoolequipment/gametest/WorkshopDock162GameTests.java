package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class WorkshopDock162GameTests {
   private record Fixture(FakePlayer actor,UUID book,BookVaults data){}
   private static Fixture fixture(GameTestHelper h,boolean all){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"DockTest"));UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);var data=BookVaults.get(h.getLevel());h.assertTrue(data.create(actor.getUUID()),"Fixture owner limit reached");if(all){data.unlockCrafting(actor.getUUID(),data.view(actor.getUUID()).revision());data.unlockSmithing(actor.getUUID(),data.view(actor.getUUID()).revision());data.unlockAnvil(actor.getUUID(),data.view(actor.getUUID()).revision());}return new Fixture(actor,id,data);}
   private static int count(Fixture f,Item item){int count=0;for(int i=0;i<f.actor.getInventory().getContainerSize();i++){var stack=f.actor.getInventory().getItem(i);if(stack.is(item))count+=stack.getCount();}return count;}
   @GameTest(template="empty") public static void dockFitsNativeMenusAndUsesOnlyExplicitEmbeddedFallback(GameTestHelper h){
      for(int w:new int[]{304,320,480,640,854})for(int height:new int[]{230,240,258,390}){
         var vault=new VaultScreenLayout(w,height);var menu=new WorkshopDockLayout.Box(vault.left(),vault.top(),vault.width(),222);var embedded=new WorkshopDockLayout.Box(vault.toolsX()+4,vault.top()+164,104,26);
         var placement=WorkshopDockLayout.choose(w,height,menu,embedded,null,null,false);h.assertTrue(placement!=null,"Vault tabs became unreachable");h.assertTrue(placement.embedded()?placement.box().equals(embedded):WorkshopDockLayout.safe(placement.box(),menu,w,height),"Dock covers native slots");
         var station=new WorkshopDockLayout.Box((w-176)/2,(height-166)/2,176,166);var normal=WorkshopDockLayout.choose(w,height,station,null,null,null,false);h.assertTrue(normal!=null&&WorkshopDockLayout.safe(normal.box(),station,w,height),"Station dock not outside its inputs");
      }h.succeed();
   }
   @GameTest(template="empty") public static void dockDragRejectsInventoryAndKeepsWindowBounds(GameTestHelper h){
      var menu=new WorkshopDockLayout.Box(150,40,176,166);var old=new WorkshopDockLayout.Box(116,40,26,104);
      h.assertTrue(WorkshopDockLayout.drag(old,menu,480,258,160,60).equals(old),"Drag covered native input slots");
      var right=WorkshopDockLayout.drag(old,menu,480,258,340,30);h.assertTrue(right.x()==340&&WorkshopDockLayout.safe(right,menu,480,258),"Drag could not move across the inventory to a safe side");
      var clamped=WorkshopDockLayout.drag(old,menu,480,258,-200,-100);h.assertTrue(clamped.x()==2&&clamped.y()==2,"Drag escaped window");h.succeed();
   }
   @GameTest(template="empty") public static void dockHitMappingSeparatesAllFiveTabsFromGrip(GameTestHelper h){
      var vertical=new WorkshopDockLayout.Placement(new WorkshopDockLayout.Box(10,10,26,104),false,false);var horizontal=new WorkshopDockLayout.Placement(new WorkshopDockLayout.Box(10,10,104,26),true,true);
      for(int i=0;i<5;i++)h.assertTrue(WorkshopDockLayout.tab(vertical,18,14+i*20)==i&&WorkshopDockLayout.tab(horizontal,14+i*20,18)==i,"Wrong tab target");
      h.assertTrue(WorkshopDockLayout.tab(vertical,34,20)==-1&&WorkshopDockLayout.tab(horizontal,20,34)==-1&&WorkshopDockLayout.tab(vertical,0,0)==-1,"Grip or outside click became a station action");h.succeed();
   }
   @GameTest(template="empty") public static void realNativeStationSwitchesRecoverCursorAndInputsWithoutPreviewRewards(GameTestHelper h){
      var f=fixture(h,true);h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.VAULT),"Vault open failed");var vault=f.data.inventory(f.actor.getUUID()).orElseThrow();vault.setItem(0,new ItemStack(Items.DIAMOND,5));f.actor.containerMenu.clicked(0,0,ClickType.PICKUP,f.actor);
      h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.CRAFTING)&&f.actor.containerMenu instanceof BookCraftingMenu&&count(f,Items.DIAMOND)==5&&f.actor.containerMenu.getCarried().isEmpty(),"Vault cursor was not recovered when switching");f.actor.containerMenu.slots.get(1).set(new ItemStack(Items.OAK_LOG,2));
      h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.ANVIL)&&count(f,Items.OAK_LOG)==2&&count(f,Items.OAK_PLANKS)==0,"Crafting switch lost input or granted preview output");f.actor.experienceLevel=20;var anvil=(BookAnvilMenu)f.actor.containerMenu;anvil.slots.get(0).set(new ItemStack(Items.IRON_SWORD));anvil.setItemName("Unclaimed preview");
      h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.SMITHING)&&count(f,Items.IRON_SWORD)==1&&f.actor.experienceLevel==20,"Anvil switch spent preview XP or lost input");f.actor.containerMenu.slots.get(0).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));f.actor.containerMenu.slots.get(1).set(new ItemStack(Items.DIAMOND_CHESTPLATE));f.actor.containerMenu.slots.get(2).set(new ItemStack(Items.NETHERITE_INGOT));
      h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.VAULT)&&count(f,Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)==1&&count(f,Items.DIAMOND_CHESTPLATE)==1&&count(f,Items.NETHERITE_INGOT)==1&&count(f,Items.NETHERITE_CHESTPLATE)==0&&count(f,Items.DIAMOND)==5,"Smithing switch duplicated or consumed resources");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void lockedOrLostBookSwitchLeavesCurrentMenuAndResourcesUntouched(GameTestHelper h){
      var f=fixture(h,false);h.assertTrue(BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.VAULT),"Vault open failed");var before=f.actor.containerMenu;
      h.assertTrue(!BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.ANVIL)&&f.actor.containerMenu==before,"Locked station replaced the active vault");f.actor.getInventory().setItem(0,ItemStack.EMPTY);h.assertTrue(!BookWorkshopMenus.open(f.actor,f.book,BookServices.Service.VAULT)&&f.actor.containerMenu==before,"Lost book still opened a service");f.actor.doCloseContainer();h.succeed();
   }
}
