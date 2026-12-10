package com.blueeyespark.schoolequipment.compat.jei;
import com.blueeyespark.schoolequipment.client.BookArchiveScreen;
import com.blueeyespark.schoolequipment.storage.ArchiveMenu;
import java.util.*;
import mezz.jei.api.*;
import mezz.jei.api.constants.*;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.transfer.*;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
/** Optional JEI API entrypoint. REI's installed JEI bridge discovers the same plugin. */
@JeiPlugin
public final class ArcaneStorageJeiPlugin implements IModPlugin {
 private IIngredientManager ingredients;
 @Override public ResourceLocation getPluginUid(){return new ResourceLocation("school_equipment_complements","arcane_storage");}
 @Override public void onRuntimeAvailable(IJeiRuntime runtime){ingredients=runtime.getIngredientManager();}
 @Override public void onRuntimeUnavailable(){ingredients=null;}
 @Override public void registerGuiHandlers(IGuiHandlerRegistration registration){
  registration.addGuiContainerHandler(BookArchiveScreen.class,new IGuiContainerHandler<BookArchiveScreen>(){
   @Override public List<Rect2i> getGuiExtraAreas(BookArchiveScreen screen){return screen.recipeBrowserAreas().stream().map(b->new Rect2i(Math.max(0,b.x()),Math.max(0,b.y()),b.width(),b.height())).toList();}
   @Override public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(BookArchiveScreen screen,double x,double y){
    var item=screen.recipeBrowserItem(x,y);if(ingredients==null||item==null)return Optional.empty();var b=item.area();var typed=ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK,item.stack());return typed.map(t->new Clickable(t,new Rect2i(b.x(),b.y(),b.width(),b.height())));
   }
  });
 }
 private record Clickable(ITypedIngredient<ItemStack> typed,Rect2i area) implements IClickableIngredient<ItemStack>{public ITypedIngredient<ItemStack> getTypedIngredient(){return typed;}public Rect2i getArea(){return area;}}
 @Override public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration){
  // REI has a direct adapter: its native display objects are not always JEI recipe values.
  if(net.minecraftforge.fml.ModList.get().isLoaded("roughlyenoughitems"))return;
  register(registration,RecipeTypes.CRAFTING);register(registration,RecipeTypes.SMITHING);register(registration,RecipeTypes.SMELTING);register(registration,RecipeTypes.BLASTING);register(registration,RecipeTypes.SMOKING);register(registration,RecipeTypes.CAMPFIRE_COOKING);register(registration,RecipeTypes.STONECUTTING);
 }
 private <R extends net.minecraft.world.item.crafting.Recipe<?>> void register(IRecipeTransferRegistration registration,mezz.jei.api.recipe.RecipeType<R> type){var helper=registration.getTransferHelper();registration.addRecipeTransferHandler(new IRecipeTransferHandler<ArchiveMenu,R>(){
  public Class<ArchiveMenu> getContainerClass(){return ArchiveMenu.class;}
  public Optional<MenuType<ArchiveMenu>> getMenuType(){return Optional.empty();}
  public mezz.jei.api.recipe.RecipeType<R> getRecipeType(){return type;}
  public IRecipeTransferError transferRecipe(ArchiveMenu menu,R recipe,IRecipeSlotsView slots,net.minecraft.world.entity.player.Player player,boolean maximum,boolean transfer){
   var screen=BookArchiveScreen.liveScreen(menu);if(screen==null)return helper.createUserErrorWithTooltip(Component.literal("Return to Arcane Storage first."));
   String problem=screen.recipeTransferProblem(recipe.getId());if(!problem.isEmpty())return helper.createUserErrorWithTooltip(Component.literal(problem));
   if(transfer)screen.transferRecipe(recipe.getId(),maximum);return null;
  }
 },type);}
}
