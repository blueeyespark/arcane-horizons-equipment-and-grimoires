package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.recipe.MasterGrimoireRecipe;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.registries.ForgeRegistries;
public final class GrimoireRecipe501Checks {
 private static final MasterGrimoireRecipe RECIPE=new MasterGrimoireRecipe(new ResourceLocation("school_equipment_complements","master_grimoire"),CraftingBookCategory.MISC);
 private static TransientCraftingContainer grid(int w,int h) {
  return new TransientCraftingContainer(new AbstractContainerMenu(null,0) {
   public boolean stillValid(Player p){return true;}
   public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
  },w,h);
 }
 private static ItemStack iron(String name){return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks",name)));}
 static TransientCraftingContainer ritual(){
  var g=grid(3,3);g.setItem(0,iron("eldritch_manuscript"));g.setItem(3,iron("ruined_book"));g.setItem(4,iron("netherite_spell_book"));g.setItem(5,iron("rotten_spell_book"));g.setItem(8,new ItemStack(Items.NETHER_STAR));
  for(int slot:new int[]{1,2,6,7})g.setItem(slot,new ItemStack(ModItems.STORMBOUND_CODEX.get()));return g;
 }
 public static void browserAlternativesActuallyCraft(GameTestHelper h){
  var g=ritual();h.assertTrue(RECIPE.matches(g,h.getLevel()),"Repeated qualifying books rejected");
  var loaded=h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,g,h.getLevel());h.assertTrue(loaded.isEmpty(),"Master Grimoire can still be made at a crafting table");
  h.assertTrue(h.getLevel().getRecipeManager().getRecipeFor(com.blueeyespark.schoolequipment.registry.ModRecipes.MASTER_GRIMOIRE_RITUAL.get(),g,h.getLevel()).isPresent(),"Server ritual recipe missing");
  var swapped=g.getItem(4);g.setItem(4,g.getItem(5));g.setItem(5,swapped);h.assertTrue(!RECIPE.matches(g,h.getLevel()),"Old Rotten Book center still accepted");swapped=g.getItem(4);g.setItem(4,g.getItem(5));g.setItem(5,swapped);
  var alternatives=RECIPE.getIngredients().get(1).getItems();h.assertTrue(alternatives.length>0,"No browser alternatives");
  for(var book:alternatives){for(int slot:new int[]{1,2,6,7})g.setItem(slot,book.copy());h.assertTrue(RECIPE.matches(g,h.getLevel()),"Uncraftable advertised book: "+book);}h.succeed();
 }
 public static void ritualRejectsInvalidInputs(GameTestHelper h){
  var g=ritual();for(int slot=0;slot<9;slot++){var original=g.getItem(slot);g.setItem(slot,ItemStack.EMPTY);h.assertTrue(!RECIPE.matches(g,h.getLevel()),"Missing ingredient accepted: "+slot);g.setItem(slot,original);}
  for(var invalid:new ItemStack[]{new ItemStack(Items.BOOK),new ItemStack(ModItems.MASTER_GRIMOIRE.get()),iron("netherite_spell_book"),iron("rotten_spell_book"),iron("ruined_book")}){g.setItem(1,invalid);h.assertTrue(!RECIPE.matches(g,h.getLevel())&&!RECIPE.getIngredients().get(1).test(invalid),"Reserved/invalid chosen book accepted or advertised");}
  h.assertTrue(!RECIPE.matches(grid(2,2),h.getLevel())&&!RECIPE.matches(grid(4,3),h.getLevel())&&!RECIPE.canCraftInDimensions(4,3),"Invalid grid dimensions accepted");h.succeed();
 }
 public static void consumedVolumesPreserveInscriptions(GameTestHelper h){
  var g=ritual();var spell=SpellRegistry.FIREBOLT_SPELL.get();
  for(int slot=1;slot<=7;slot++){
   var container=ISpellContainer.create(1,false,false).mutableCopy();container.addSpellAtIndex(spell,slot,0,false);ISpellContainer.set(g.getItem(slot),container.toImmutable());
   var result=RECIPE.assemble(g,h.getLevel().registryAccess());h.assertTrue(GrimoireData.spellLevel(result,GrimoireCatalog.schoolId(spell),spell.getSpellResource())==slot,"Lost inscription level from consumed slot "+slot);
   h.assertTrue(GrimoireData.insight(result)==0,"Crafting granted Insight");h.assertTrue(ISpellContainer.get(g.getItem(slot)).getActiveSpells().get(0).getLevel()==slot,"Preview mutated source");ISpellContainer.set(g.getItem(slot),ISpellContainer.create(1,false,false));
  }h.succeed();
 }
}
