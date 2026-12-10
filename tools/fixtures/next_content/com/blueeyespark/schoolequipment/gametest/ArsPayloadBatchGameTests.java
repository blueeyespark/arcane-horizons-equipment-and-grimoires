package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.ArsNouveauSpellbooksCompatibility;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.bridge.iron.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

@GameTestHolder("school_equipment_arsbatch") @PrefixGameTestTemplate(false)
public final class ArsPayloadBatchGameTests {
 private static Class<?> data() throws Exception{return Class.forName("com.inolia_zaicek.ars_nouveau_spellbooks.util.ArsScrollData");}
 private static ItemStack scroll(boolean touch) throws Exception {
  Class<?> part=Class.forName("com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart");
  Object parts=java.lang.reflect.Array.newInstance(part,2);
  java.lang.reflect.Array.set(parts,0,Class.forName("com.hollingsworth.arsnouveau.common.spell.method."+(touch?"MethodTouch":"MethodProjectile")).getField("INSTANCE").get(null));
  java.lang.reflect.Array.set(parts,1,Class.forName("com.hollingsworth.arsnouveau.common.spell.effect.EffectHarm").getField("INSTANCE").get(null));
  Class<?> spell=Class.forName("com.hollingsworth.arsnouveau.api.spell.Spell");
  Object recipe=spell.getConstructor(parts.getClass()).newInstance(parts);
  ItemStack out=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","scroll")));
  data().getMethod("write",ItemStack.class,spell,String.class).invoke(null,out,recipe,"normal");
  data().getMethod("normalizeBridgeContainer",ItemStack.class).invoke(null,out);return out;
 }
 private static ItemStack book() throws Exception {
  ItemStack out=new ItemStack(ModItems.STORMBOUND_CODEX.get());
  var writer=NativeSpellContainers.writer(out,4,false,false);
  for(int index:new int[]{0,2}){
   var scroll=scroll(index==2);var proxy=ArsNouveauSpellbooksCompatibility.read(scroll).orElseThrow().proxy();
   writer.add(GrimoireCatalog.exactIronSpell(proxy),1,index,false);
  }writer.commit();
  for(int index:new int[]{0,2})data().getMethod("storeInSpellbook",ItemStack.class,int.class,ItemStack.class).invoke(null,out,index,scroll(index==2));
  return out;
 }
 @GameTest(template="empty") public static void twoRecipesInSparseBookRemainDistinct(GameTestHelper h) throws Exception {
  var source=book();var before=source.save(new CompoundTag());var recipes=MagicProviderRegistry.readAll(source);
  h.assertTrue(recipes.size()==2&&!recipes.get(0).id().equals(recipes.get(1).id()),"Sparse book lost or collapsed distinct glyph programs");
  var result=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
  h.assertTrue(result.discovered()==2&&result.spellsRead()==2&&result.insight()==0&&before.equals(source.save(new CompoundTag())),"Book import lost payloads, rewarded proxies or mutated source");
  for(var recipe:recipes)h.assertTrue(GrimoireData.externalPayload(result.result(),recipe.id()).save(new CompoundTag()).equals(recipe.payload().save(new CompoundTag())),"Stored glyph payload changed");
  h.succeed();
 }
 @GameTest(template="empty") public static void importedRecipesSurviveNativeLoadoutAndPersistence(GameTestHelper h) throws Exception {
  var source=book();var recipes=MagicProviderRegistry.readAll(source);
  var master=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false).result();
  master=ItemStack.of(master.save(new CompoundTag()));
  h.assertTrue(GrimoireData.setActiveLoadout(master,ArsNouveauSpellbooksCompatibility.SCHOOL,recipes.stream().map(r->r.id()).toList(),10),"Cannot equip imported recipes");
  GrimoireCastingAdapter.activateSchool(master,ArsNouveauSpellbooksCompatibility.SCHOOL);
  h.assertTrue(MagicProviderRegistry.readAll(master).stream().map(r->r.id()).collect(java.util.stream.Collectors.toSet()).equals(recipes.stream().map(r->r.id()).collect(java.util.stream.Collectors.toSet())),"Native loadout restoration lost a glyph program");h.succeed();
 }
 @GameTest(template="empty") public static void payloadlessProxyDoesNotGrantDefaultRecipe(GameTestHelper h) throws Exception {
  var source=book();source.getOrCreateTag().remove((String)data().getField("BOOK_ROOT").get(null));
  var result=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source,false);
  h.assertTrue(result.discovered()==0&&result.spellsRead()==0&&result.noProgress(),"Payloadless proxy became a learned default recipe");
  for(boolean emptyProgram:new boolean[]{false,true}){
   var malformed=scroll(false);var root=malformed.getOrCreateTag().getCompound((String)data().getField("ROOT").get(null));
   if(emptyProgram)root.put("spell",new CompoundTag());else root.remove("spell");
   var rejected=GrimoireImportService.importBook(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),malformed,false);
   h.assertTrue(rejected.discovered()==0&&rejected.spellsRead()==0&&rejected.noProgress(),"Empty glyph program became a default recipe");
  }
  h.succeed();
 }
}
