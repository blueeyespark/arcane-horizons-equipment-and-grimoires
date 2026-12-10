package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class ArchiveRecipe176GameTests {
   private static TransientCraftingContainer inputs(){var menu=new AbstractContainerMenu(null,0){@Override public boolean stillValid(Player actor){return true;}@Override public ItemStack quickMoveStack(Player actor,int index){return ItemStack.EMPTY;}};var grid=new TransientCraftingContainer(menu,3,3);grid.setItem(0,new ItemStack(Items.OAK_LOG,8));return grid;}
   private static ShapelessRecipe recipe(String name,Item result){return new ShapelessRecipe(ResourceLocation.tryParse("test:"+name),"",CraftingBookCategory.MISC,new ItemStack(result),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_LOG)));}
   private static NonNullList<ItemStack> emptyRemainders(){return NonNullList.withSize(9,ItemStack.EMPTY);}

   @GameTest(template="empty") public static void matchingAlternativesNeverAssembleOrConsumeOnSelection(GameTestHelper h){
      var grid=inputs();var calls=new AtomicInteger();var alternate=new ShapelessRecipe(ResourceLocation.tryParse("test:alternate"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_LOG))){@Override public ItemStack assemble(CraftingContainer input,RegistryAccess access){calls.incrementAndGet();return new ItemStack(Items.STICK);}};
      var choices=ArchiveRecipeChoices.matching(List.of(recipe("first",Items.OAK_PLANKS),alternate),grid,h.getLevel(),emptyRemainders());
      h.assertTrue(choices.size()==2&&ArchiveRecipeChoices.selected(choices,alternate.getId())==1&&calls.get()==0&&grid.getItem(0).getCount()==8,"Recipe selection assembled output or consumed inputs");h.succeed();
   }
   @GameTest(template="empty") public static void incompatibleCustomRemaindersAreExcluded(GameTestHelper h){
      var grid=inputs();var unusual=new ShapelessRecipe(ResourceLocation.tryParse("test:unusual"),"",CraftingBookCategory.MISC,new ItemStack(Items.DIAMOND),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_LOG))){@Override public NonNullList<ItemStack> getRemainingItems(CraftingContainer input){var rest=emptyRemainders();rest.set(0,new ItemStack(Items.BUCKET));return rest;}};
      var choices=ArchiveRecipeChoices.matching(List.of(unusual,recipe("native",Items.OAK_PLANKS)),grid,h.getLevel(),emptyRemainders());
      h.assertTrue(choices.size()==1&&choices.get(0).getId().getPath().equals("native")&&grid.getItem(0).getCount()==8,"Selected recipe could disagree with native ResultSlot consumption");h.succeed();
   }
   @GameTest(template="empty") public static void remainderIdentityIncludesCountAndTags(GameTestHelper h){
      var first=emptyRemainders();first.set(0,new ItemStack(Items.PAPER,2));first.get(0).getOrCreateTag().putString("Provider","alpha");var same=emptyRemainders();same.set(0,first.get(0).copy());
      h.assertTrue(ArchiveRecipeChoices.sameRemainders(first,same),"Identical remainder rejected");same.get(0).setCount(1);h.assertTrue(!ArchiveRecipeChoices.sameRemainders(first,same),"Different remainder count accepted");same.get(0).setCount(2);same.get(0).getOrCreateTag().putString("Provider","beta");h.assertTrue(!ArchiveRecipeChoices.sameRemainders(first,same),"Different provider remainder data accepted");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateAndExcessRecipeChoicesAreBounded(GameTestHelper h){
      var recipes=new ArrayList<CraftingRecipe>();var duplicate=recipe("duplicate",Items.STICK);recipes.add(duplicate);recipes.add(duplicate);for(int i=0;i<80;i++)recipes.add(recipe("choice_"+i,Items.OAK_PLANKS));
      var choices=ArchiveRecipeChoices.matching(recipes,inputs(),h.getLevel(),emptyRemainders());h.assertTrue(choices.size()==64&&choices.stream().map(CraftingRecipe::getId).distinct().count()==64&&ArchiveRecipeChoices.selected(choices,ResourceLocation.tryParse("test:removed"))==0&&ArchiveRecipeChoices.selected(List.of(),null)==-1,"Choice bound, identity or stale-selection fallback failed");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedRecipeMatcherCannotHideValidChoices(GameTestHelper h){
      var broken=new ShapelessRecipe(ResourceLocation.tryParse("test:broken"),"",CraftingBookCategory.MISC,new ItemStack(Items.DIAMOND),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_LOG))){@Override public boolean matches(CraftingContainer input,net.minecraft.world.level.Level level){throw new IllegalStateException("unsupported provider fixture");}};
      var grid=inputs();var choices=ArchiveRecipeChoices.matching(List.of(broken,recipe("valid",Items.STICK)),grid,h.getLevel(),emptyRemainders());h.assertTrue(choices.size()==1&&choices.get(0).getId().getPath().equals("valid")&&grid.getItem(0).getCount()==8,"Unsupported matcher affected valid choices or ingredients");h.succeed();
   }
   private record F(FakePlayer actor,ArchiveMenu menu){}
   private static F fixture(GameTestHelper h,boolean crafting){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RecipeChoice"));UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);var vault=BookVaults.get(h.getLevel());h.assertTrue(vault.create(actor.getUUID()),"Vault fixture failed");if(crafting)h.assertTrue(vault.unlockCrafting(actor.getUUID(),vault.view(actor.getUUID()).revision()),"Crafting fixture failed");h.assertTrue(BookWorkshopMenus.openArchive(actor,id),"Archive fixture failed");return new F(actor,(ArchiveMenu)actor.containerMenu);}
   @GameTest(template="empty") public static void lockedForeignAndClosedMenusCannotSelectRecipes(GameTestHelper h){
      var f=fixture(h,false);h.assertTrue(!f.menu.clickMenuButton(f.actor,3)&&f.menu.recipeCount()==0,"Locked crafting selected a recipe");var other=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ForeignRecipe"));h.assertTrue(!f.menu.clickMenuButton(other,3),"Foreign player selected a recipe");f.actor.doCloseContainer();h.assertTrue(!f.menu.clickMenuButton(f.actor,3),"Closed menu selected a recipe");h.succeed();
   }
   @GameTest(template="empty") public static void liveRecipeCyclingLeavesInputsAndCursorUntouched(GameTestHelper h){
      var f=fixture(h,true);h.assertTrue(f.menu.clickMenuButton(f.actor,0),"Crafting did not open");h.assertTrue(!f.menu.clickMenuButton(f.actor,3)&&f.menu.recipeCount()==0,"Empty inputs exposed a result");f.menu.slots.get(ArchiveMenu.CRAFT_START).set(new ItemStack(Items.OAK_LOG,2));
      h.assertTrue(f.menu.recipeCount()>0&&f.menu.recipePosition()>0,"Native matching recipe was not exposed");var before=f.menu.slots.get(ArchiveMenu.CRAFT_START).getItem().save(new CompoundTag());f.menu.clickMenuButton(f.actor,3);
      h.assertTrue(before.equals(f.menu.slots.get(ArchiveMenu.CRAFT_START).getItem().save(new CompoundTag()))&&f.menu.getCarried().isEmpty()&&!f.menu.clickMenuButton(f.actor,3),"Preview cycling consumed inputs, granted output or bypassed pacing");
      f.menu.clickMenuButton(f.actor,1);h.assertTrue(f.menu.recipeCount()==0&&f.menu.recipePosition()==0,"Closing crafting retained recipe choices");int logs=0;for(var stack:f.actor.getInventory().items)if(stack.is(Items.OAK_LOG))logs+=stack.getCount();h.assertTrue(logs==2,"Closing recipe selection lost ingredients");f.actor.doCloseContainer();h.succeed();
   }
}
