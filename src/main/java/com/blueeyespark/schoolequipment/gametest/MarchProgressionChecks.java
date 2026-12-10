package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.recipe.MasterGrimoireRecipe;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.IndexAccess;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import java.util.UUID;
public final class MarchProgressionChecks {
 private static int learned(ItemStack book){return GrimoireData.schools(book).stream().mapToInt(s->GrimoireData.learnedSpells(book,s).size()).sum();}
 public static void blankCraftDoesNotGrantCatalogOrIndex(GameTestHelper h){
  var grid=GrimoireRecipe501Checks.ritual();var recipe=new MasterGrimoireRecipe(new ResourceLocation("school_equipment_complements","master_grimoire"),CraftingBookCategory.MISC);
  h.assertTrue(recipe.matches(grid,h.getLevel()),"Existing repeated-book recipe regressed");
  var result=recipe.assemble(grid,h.getLevel().registryAccess());
  h.assertTrue(learned(result)==0&&GrimoireData.insight(result)==0,"Blank crafting ingredients granted spells or Insight");
  var progress=IndexAccess.progress(result);var access=new IndexAccess();var owner=UUID.randomUUID();
  h.assertTrue(progress.spells()==0&&progress.masters()==0&&!access.earn(owner,progress)&&!access.unlocked(owner),"Crafting bypassed Index mastery milestone");h.succeed();
 }
 public static void emptySourceCannotBeAbsorbedForFreeSpells(GameTestHelper h){
  var master=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
  for(int slot=1;slot<=7;slot++){
   var source=GrimoireRecipe501Checks.ritual().getItem(slot);var before=source.save(new net.minecraft.nbt.CompoundTag());
   var imported=GrimoireImportService.importBook(master,source);var preview=GrimoireBindingTransaction.preview(master,source);
   h.assertTrue(!preview.success()&&imported.discovered()==0&&imported.upgraded()==0&&imported.insight()==0&&imported.pagesTouched()==0&&learned(imported.result())==0,"Empty book granted source catalog: "+source);
   h.assertTrue(before.equals(source.save(new net.minecraft.nbt.CompoundTag()))&&learned(master)==0,"Rejected absorption mutated source/master");
  }h.succeed();
 }
 public static void scrollLearnsOnlyActualInscription(GameTestHelper h){
  var master=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var source=new ItemStack(Items.PAPER);var spell=SpellRegistry.FIREBOLT_SPELL.get();
  var container=ISpellContainer.create(1,false,false).mutableCopy();container.addSpellAtIndex(spell,2,0,false);ISpellContainer.set(source,container.toImmutable());
  var preview=GrimoireBindingTransaction.preview(master,source);var result=preview.result();
  h.assertTrue(preview.success()&&preview.discovered()==1&&learned(result)==1&&GrimoireData.spellLevel(result,GrimoireCatalog.schoolId(spell),spell.getSpellResource())==2,"Actual scroll did not teach exactly its inscribed spell/tier");
  h.assertTrue(!IndexAccess.progress(result).qualifies()&&learned(master)==0&&source.getCount()==1,"Scroll granted Index or preview consumed inputs");h.succeed();
 }
}
