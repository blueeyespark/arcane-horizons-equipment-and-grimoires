package com.blueeyespark.schoolequipment.recipe;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireImportService;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.registry.ModRecipes;
import io.redspace.ironsspellbooks.api.item.ISpellbook;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.stream.Stream;

/** Pedestal convergence ritual with three canonical Iron volumes and four
 * player-chosen high-capacity books from any compatible provider. */
public final class MasterGrimoireRecipe extends CustomRecipe {
   public static final int MINIMUM_SPELL_SLOTS = 8;
   public static final int REQUIRED_CHOSEN_BOOKS = 4;
   public static final TagKey<Item> QUALIFYING_OVERRIDE = TagKey.create(
      ForgeRegistries.ITEMS.getRegistryKey(),
      new ResourceLocation(ArcaneHorizons.MODID, "master_grimoire_high_level_books"));

   public MasterGrimoireRecipe(ResourceLocation id, CraftingBookCategory category) {
      super(id, category);
   }

   @Override
   public boolean matches(CraftingContainer grid, Level level) {
      if (grid.getWidth() != 3 || grid.getHeight() != 3) return false;
      int[] chosen = {1, 2, 6, 7};
      for (int slot : chosen) {
         if (!isChosenHighLevelSpellbook(grid.getItem(slot))) return false;
      }
      return grid.getItem(0).is(item("irons_spellbooks:eldritch_manuscript"))
         && grid.getItem(3).is(item("irons_spellbooks:ruined_book"))
         && grid.getItem(4).is(item("irons_spellbooks:netherite_spell_book"))
         && grid.getItem(5).is(item("irons_spellbooks:rotten_spell_book"))
         && grid.getItem(8).is(Items.NETHER_STAR);
   }

   public static boolean isHighLevelSpellbook(ItemStack stack) {
      if (stack == null || stack.isEmpty() || stack.is(ModItems.MASTER_GRIMOIRE.get())) return false;
      if (stack.is(QUALIFYING_OVERRIDE)) return true;
      if (!(stack.getItem() instanceof ISpellbook)) return false;
      try {
         if (stack.getItem() instanceof SpellBook book) return book.getMaxSpellSlots() >= MINIMUM_SPELL_SLOTS;
         if (ISpellContainer.isSpellContainer(stack))
            return ISpellContainer.get(stack).getMaxSpellCount() >= MINIMUM_SPELL_SLOTS;
      } catch (Throwable ignored) {
         // A malformed optional addon item simply does not qualify.
      }
      return false;
   }

   private static boolean isChosenHighLevelSpellbook(ItemStack stack) {
      if (!isHighLevelSpellbook(stack)) return false;
      return !stack.is(item("irons_spellbooks:ruined_book"))
         && !stack.is(item("irons_spellbooks:rotten_spell_book"))
         && !stack.is(item("irons_spellbooks:netherite_spell_book"));
   }

   @Override
   public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
      ItemStack result = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      for (int slot : new int[]{1, 2, 3, 4, 5, 6, 7}) {
         // Preserve inscriptions from all seven consumed books, including the
         // canonical low-capacity volumes. Preview never mutates the inputs.
         result = GrimoireImportService.importBook(result, grid.getItem(slot), false).result();
      }
      return result;
   }

   @Override
   public boolean canCraftInDimensions(int width, int height) {
      return width == 3 && height == 3;
   }

   @Override
   public ItemStack getResultItem(RegistryAccess access) {
      return new ItemStack(ModItems.MASTER_GRIMOIRE.get());
   }

   @Override
   public NonNullList<Ingredient> getIngredients() {
      ItemStack[] books = ForgeRegistries.ITEMS.getValues().stream()
         .map(ItemStack::new)
         .filter(MasterGrimoireRecipe::isChosenHighLevelSpellbook)
         .toArray(ItemStack[]::new);
      NonNullList<Ingredient> ingredients = NonNullList.create();
      ingredients.add(Ingredient.of(item("irons_spellbooks:eldritch_manuscript")));
      ingredients.add(Ingredient.of(Stream.of(books)));
      ingredients.add(Ingredient.of(Stream.of(books)));
      ingredients.add(Ingredient.of(item("irons_spellbooks:ruined_book")));
      ingredients.add(Ingredient.of(item("irons_spellbooks:netherite_spell_book")));
      ingredients.add(Ingredient.of(item("irons_spellbooks:rotten_spell_book")));
      ingredients.add(Ingredient.of(Stream.of(books)));
      ingredients.add(Ingredient.of(Stream.of(books)));
      ingredients.add(Ingredient.of(Items.NETHER_STAR));
      return ingredients;
   }

   private static Item item(String id) {
      Item value = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
      return value == null ? Items.AIR : value;
   }

   @Override
   public boolean isSpecial() {
      return true;
   }

   @Override public RecipeType<?> getType() { return ModRecipes.MASTER_GRIMOIRE_RITUAL.get(); }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return ModRecipes.MASTER_GRIMOIRE.get();
   }
}
