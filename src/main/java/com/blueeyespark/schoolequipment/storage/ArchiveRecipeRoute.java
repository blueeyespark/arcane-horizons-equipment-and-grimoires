package com.blueeyespark.schoolequipment.storage;
import net.minecraft.world.item.crafting.*;
/** Recipe ID routing shared by browser UI and authenticated server transactions. */
public enum ArchiveRecipeRoute {
 CRAFTING(0,37,38,39,40,41,42,43,44,45),UNCRAFTING(6,49),SMITHING(26,75,76,77),FURNACE(4,46),BLAST_FURNACE(41,88),SMOKER(44,93),CAMPFIRE(50,103),STONECUTTER(12,70);
 private final int button;private final int[] inputs;
 ArchiveRecipeRoute(int button,int...inputs){this.button=button;this.inputs=inputs;}
 public int button(){return button;}public int[] inputs(){return inputs.clone();}
 public static ArchiveRecipeRoute of(Recipe<?> recipe){return recipe instanceof CraftingRecipe?CRAFTING:recipe instanceof SmithingRecipe?SMITHING:recipe instanceof SmeltingRecipe?FURNACE:recipe instanceof BlastingRecipe?BLAST_FURNACE:recipe instanceof SmokingRecipe?SMOKER:recipe instanceof CampfireCookingRecipe?CAMPFIRE:recipe instanceof StonecutterRecipe?STONECUTTER:null;}
 public boolean open(ArchiveMenu menu){return switch(this){case CRAFTING->menu.craftingOpen();case UNCRAFTING->menu.uncraftOpen();case SMITHING->menu.combinerOpen(true);case FURNACE->menu.furnaceOpen();case STONECUTTER->menu.processingOpen(false);default->menu.stations().open(BookStation.valueOf(name()));};}
}
