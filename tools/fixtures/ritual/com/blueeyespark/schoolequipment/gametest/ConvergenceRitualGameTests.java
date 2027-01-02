package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.Start;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import net.minecraft.world.entity.EquipmentSlot;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

@GameTestHolder("school_equipment_ritual") @PrefixGameTestTemplate(false)
public final class ConvergenceRitualGameTests {
 private static BlockPos center(GameTestHelper h){return h.absolutePos(new BlockPos(11,2,11));}
 private static FakePlayer player(GameTestHelper h){var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ConvergenceTest"));var c=center(h);p.setPos(c.getX()+.5,c.getY()+1,c.getZ()+.5);p.getAbilities().mayBuild=true;p.getAttribute(AttributeRegistry.MAX_MANA.get()).setBaseValue(1000);MagicData.getPlayerMagicData(p).setMana(1000);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(ForgeRegistries.ITEMS.getValues().stream().filter(i->i instanceof StaffItem).findFirst().orElseThrow()));return p;}
 private static List<ItemStack> place(GameTestHelper h,int rotation){
  var g=GrimoireRecipe501Checks.ritual();g.getItem(0).setCount(3);
  var spell=SpellRegistry.FIREBOLT_SPELL.get();
  for(int slot:new int[]{1,4}){var c=ISpellContainer.create(1,false,false).mutableCopy();c.addSpellAtIndex(spell,slot==1?3:2,0,false);ISpellContainer.set(g.getItem(slot),c.toImmutable());}
  var block=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));
  var positions=GrimoireConvergenceRitual.positions(center(h),rotation);List<ItemStack> inputs=new ArrayList<>();
  for(int slot=0;slot<9;slot++){var pos=positions.get(slot);h.getLevel().setBlockAndUpdate(pos,block.defaultBlockState());var tile=(PedestalTile)h.getLevel().getBlockEntity(pos);tile.setHeldItem(g.getItem(slot).copy());inputs.add(g.getItem(slot).copy());}
  for(int slot=9;slot<positions.size();slot++){var pos=positions.get(slot);h.getLevel().setBlockAndUpdate(pos.below(),ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf")).defaultBlockState());h.getLevel().setBlockAndUpdate(pos,block.defaultBlockState());var rune=new ItemStack(ForgeRegistries.ITEMS.getValue(GrimoireConvergenceRitual.CORE_RUNES.get(slot-9)));((PedestalTile)h.getLevel().getBlockEntity(pos)).setHeldItem(rune.copy());inputs.add(rune);}
  return inputs;
 }
 private static PedestalTile tile(GameTestHelper h,int rotation,int slot){return (PedestalTile)h.getLevel().getBlockEntity(GrimoireConvergenceRitual.positions(center(h),rotation).get(slot));}
 // Literal offsets transcribed from the user's saved Clockwork world (center 6,77,-149).
 // Deliberately independent of positions(), so a wrong layout generator cannot pass this test.
 private static List<BlockPos> savedWorldLayout(GameTestHelper h,int rotation){
  int[][] offsets={{-3,0,-3},{0,0,-3},{3,0,-3},{-3,0,0},{0,0,0},{3,0,0},{-3,0,3},{0,0,3},{3,0,3},
   {-3,1,-5},{0,1,-5},{3,1,-5},{5,1,-4},{5,1,-1},{5,1,2},{5,1,5},{-5,1,5},{-5,1,2},{-5,1,-1},{-5,1,-4}};
  List<BlockPos> out=new ArrayList<>();
  for(var o:offsets){int x=o[0],z=o[2];for(int r=0;r<rotation;r++){int old=x;x=-z;z=old;}out.add(center(h).offset(x,o[1],z));}return out;
 }
 private static void placeSavedWorld(GameTestHelper h,List<BlockPos> positions){
  String[] ids={"eldritch_manuscript","diamond_spell_book","cursed_doll_spell_book","ruined_book","netherite_spell_book","rotten_spell_book","gold_spell_book","villager_spell_book"};
  var block=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));
  for(int i=0;i<20;i++){
   var pos=positions.get(i);if(i>=9)h.getLevel().setBlockAndUpdate(pos.below(),ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf")).defaultBlockState());
   h.getLevel().setBlockAndUpdate(pos,block.defaultBlockState());
   var item=i<8?ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks",ids[i])):i==8?Items.NETHER_STAR:ForgeRegistries.ITEMS.getValue(GrimoireConvergenceRitual.CORE_RUNES.get(i-9));
   ((PedestalTile)h.getLevel().getBlockEntity(pos)).setHeldItem(new ItemStack(item));
  }
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void savedClockworkLayoutStartsWithOrbSizedMana(GameTestHelper h){
  var p=player(h);p.getAttribute(AttributeRegistry.MAX_MANA.get()).setBaseValue(2550);
  for(int r=0;r<4;r++){
   var positions=savedWorldLayout(h,r);placeSavedWorld(h,positions);MagicData.getPlayerMagicData(p).setMana(2550);
   h.assertTrue(GrimoireConvergenceRitual.diagnostics(h.getLevel(),center(h)).isEmpty(),"Saved layout incorrectly diagnosed");
   h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Saved Clockwork layout rejected at rotation "+r);
   if(r<3)GrimoireConvergenceRitual.logout(new PlayerEvent.PlayerLoggedOutEvent(p));
  }
  h.runAfterDelay(100,()->{h.assertTrue(!((PedestalTile)h.getLevel().getBlockEntity(center(h))).getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()),"Ritual finished before its 45-second presentation");h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==2400,"Mana pulses ran too quickly");});
  h.runAfterDelay(920,()->{
   h.assertTrue(((PedestalTile)h.getLevel().getBlockEntity(center(h))).getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()),"Saved layout did not finish");
   h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==1950,"Orb-sized mana must spend exactly 600");h.succeed();
  });
 }
 @GameTest(template="ritual_arena") public static void diagnosticIdentifiesExactBrokenSupportWithoutCharging(GameTestHelper h){
  var positions=savedWorldLayout(h,0);placeSavedWorld(h,positions);var broken=positions.get(10).below();h.getLevel().setBlockAndUpdate(broken,net.minecraft.world.level.block.Blocks.BOOKSHELF.defaultBlockState());
  var p=player(h);var issues=GrimoireConvergenceRitual.diagnostics(h.getLevel(),center(h));
  h.assertTrue(issues.size()==1&&issues.get(0).getString().contains("["+broken.getX()+", "+broken.getY()+", "+broken.getZ()+"]"),"Diagnostics must identify the actual support, not an unrelated rotation");
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID&&MagicData.getPlayerMagicData(p).getMana()==1000,"Invalid layout charged mana");h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void rotationsConsumeOnceAndKeepRealSpells(GameTestHelper h){
  var p=player(h);
  for(int rotation=0;rotation<4;rotation++){
   MagicData.getPlayerMagicData(p).setMana(1000);place(h,rotation);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Rotation rejected: "+rotation);
   h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.BUSY,"Double start accepted");
   if(rotation<3)GrimoireConvergenceRitual.logout(new PlayerEvent.PlayerLoggedOutEvent(p));
  }
  h.runAfterDelay(920,()->{
   h.assertTrue(Math.abs(MagicData.getPlayerMagicData(p).getMana()-400)<.01,"Ritual must spend exactly 600 mana");
   var result=tile(h,3,4).getHeldItem();var spell=SpellRegistry.FIREBOLT_SPELL.get();
   h.assertTrue(result.is(ModItems.MASTER_GRIMOIRE.get())&&result.getCount()==1,"Ritual did not create exactly one center Grimoire");
   h.assertTrue(GrimoireData.spellLevel(result,GrimoireCatalog.schoolId(spell),spell.getSpellResource())==3&&GrimoireData.insight(result)==0,"Ritual lost native tier or granted Insight");
   h.assertTrue(GrimoireData.schools(result).containsAll(GrimoireConvergenceRitual.CORE_SCHOOLS),"Base ritual did not open all original school pages");
   h.assertTrue(GrimoireData.schools(result).stream().mapToInt(s->GrimoireData.learnedSpells(result,s).size()).sum()==1,"Ritual granted the spell catalog");
   for(int slot=0;slot<GrimoireConvergenceRitual.positions(center(h),3).size();slot++)if(slot!=4)h.assertTrue(tile(h,3,slot).getHeldItem().getCount()==(slot==0?2:0),"Ingredient consumption wrong at "+slot);
   for(var pos:GrimoireConvergenceRitual.positions(center(h),3).subList(9,20))h.assertTrue(h.getLevel().getBlockState(pos.below()).is(ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"))),"Successful ritual consumed a supporting bookshelf");
   h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Completed ritual replay accepted");h.succeed();
  });
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void changedPayloadAbortsWithoutEatingInputs(GameTestHelper h){
  var before=place(h,0);var p=player(h);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Cannot start cancellation fixture");
  tile(h,0,1).getHeldItem().getOrCreateTag().putString("changedDuringRitual","retained");
  h.runAfterDelay(920,()->{
   for(int slot=0;slot<before.size();slot++){
    var expected=before.get(slot).copy();if(slot==1)expected.getOrCreateTag().putString("changedDuringRitual","retained");
    h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),expected),"Interrupted ritual lost or duplicated input "+slot);
   }h.succeed();
  });
 }
 @GameTest(template="ritual_arena") public static void oldCenterPermissionsAndLogoutCannotBypassRitual(GameTestHelper h){
  var before=place(h,0);var p=player(h);
  h.assertTrue(h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,GrimoireRecipe501Checks.ritual(),h.getLevel()).isEmpty(),"Crafting-table route remains");
  var swap=tile(h,0,4).getHeldItem();tile(h,0,4).setHeldItem(tile(h,0,5).getHeldItem());tile(h,0,5).setHeldItem(swap);
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Rotten Book still accepted at center");place(h,0);
  p.getAbilities().mayBuild=false;h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.DENIED,"Build permission ignored");p.getAbilities().mayBuild=true;
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Cannot start permitted ritual");
  h.assertTrue(GrimoireConvergenceRitual.start(player(h),center(h))==Start.BUSY,"Second player can claim pending ritual");
  GrimoireConvergenceRitual.logout(new PlayerEvent.PlayerLoggedOutEvent(p));
  for(int slot=0;slot<before.size();slot++)h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),before.get(slot)),"Logout spent ingredient");h.succeed();
 }
 @GameTest(template="ritual_arena") public static void chosenBooksAcceptAllDuplicateAndMixedArrangements(GameTestHelper h){
  var recipe=new com.blueeyespark.schoolequipment.recipe.MasterGrimoireRecipe(new ResourceLocation("school_equipment_complements","master_grimoire"),net.minecraft.world.item.crafting.CraftingBookCategory.MISC);
  var books=recipe.getIngredients().get(1).getItems();h.assertTrue(books.length>=2,"Need multiple qualifying books for mixture checks");
  for(int mask=0;mask<16;mask++){var grid=GrimoireRecipe501Checks.ritual();int[] slots={1,2,6,7};for(int i=0;i<4;i++)grid.setItem(slots[i],books[(mask>>i)&1].copy());h.assertTrue(recipe.matches(grid,h.getLevel()),"Mixed/repeated books rejected: "+mask);}
  var grid=GrimoireRecipe501Checks.ritual();int[] slots={1,2,6,7};for(int i=0;i<4;i++)grid.setItem(slots[i],books[i%books.length].copy());h.assertTrue(recipe.matches(grid,h.getLevel()),"Separate chosen books rejected");h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void insufficientManaCancelsAndRetainsIngredients(GameTestHelper h){
  var before=place(h,0);var p=player(h);var magic=MagicData.getPlayerMagicData(p);
  magic.setMana(149);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.MANA_REQUIRED,"Insufficient starting mana accepted");h.assertTrue(magic.getMana()==149,"Failed start spent mana");
  magic.setMana(150);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"First mana installment rejected");h.assertTrue(magic.getMana()==0,"First installment incorrect");
  h.runAfterDelay(920,()->{for(int slot=0;slot<before.size();slot++)h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),before.get(slot)),"Mana exhaustion consumed ingredients");h.assertTrue(magic.getMana()==0,"Interrupted channel refunded or minted mana");h.succeed();});
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void staffRequiredThroughoutChannel(GameTestHelper h){
  var before=place(h,0);var p=player(h);var staff=p.getMainHandItem().copy();p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STAFF_REQUIRED,"Empty hand started ritual");p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STICK));h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STAFF_REQUIRED,"Ordinary stick started ritual");
  p.setItemSlot(EquipmentSlot.MAINHAND,staff);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Staff rejected");p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
  h.runAfterDelay(920,()->{for(int slot=0;slot<before.size();slot++)h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),before.get(slot)),"Putting staff away consumed ingredients");h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==850,"Staff cancellation charged more than the first installment");h.succeed();});
 }

 @GameTest(template="ritual_arena") public static void runesMustBeElevenDistinctCoreRunes(GameTestHelper h){
  var before=place(h,0);var p=player(h);h.assertTrue(GrimoireConvergenceRitual.CORE_RUNES.size()==11&&before.size()==20,"Wrong rune/pedestal count");
  h.assertTrue(GrimoireConvergenceRitual.positions(center(h),0).stream().skip(9).allMatch(pos->pos.getY()==center(h).getY()+1),"Rune pedestals are not raised");
  for(int slot=9;slot<before.size();slot++){tile(h,0,slot).setHeldItem(ItemStack.EMPTY);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Missing rune accepted: "+slot);tile(h,0,slot).setHeldItem(before.get(slot).copy());}
  tile(h,0,9).setHeldItem(before.get(10).copy());h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Duplicate rune substituted for a different rune");
  tile(h,0,9).setHeldItem(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","blank_rune"))));h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Blank rune substituted for an original rune");
  h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==1000,"Invalid runes spent mana");
  for(int slot=9;slot<before.size();slot++)tile(h,0,slot).setHeldItem(before.get(28-slot).copy());
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Rune order should not matter");GrimoireConvergenceRitual.logout(new PlayerEvent.PlayerLoggedOutEvent(p));h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void changingOuterRuneCancelsWholeRitual(GameTestHelper h){
  var before=place(h,0);var p=player(h);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Cannot start rune cancellation test");
  tile(h,0,19).setHeldItem(ItemStack.EMPTY);
  h.runAfterDelay(920,()->{for(int slot=0;slot<before.size()-1;slot++)h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),before.get(slot)),"Rune interruption consumed ingredients");h.assertTrue(tile(h,0,19).getHeldItem().isEmpty(),"Removed rune was duplicated back");h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==850,"Rune interruption charged later installments");h.succeed();});
 }

 @GameTest(template="ritual_arena") public static void everyRunePedestalNeedsWisewoodSupport(GameTestHelper h){
  var before=place(h,0);var p=player(h);var positions=GrimoireConvergenceRitual.positions(center(h),0);var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
  for(int slot=9;slot<20;slot++){var support=positions.get(slot).below();h.getLevel().setBlockAndUpdate(support,net.minecraft.world.level.block.Blocks.BOOKSHELF.defaultBlockState());h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.INVALID,"Ordinary bookshelf substituted at "+slot);h.getLevel().setBlockAndUpdate(support,shelf.defaultBlockState());}
  h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==1000,"Invalid supports spent mana");h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void breakingSupportCancelsWithoutConsumption(GameTestHelper h){
  var before=place(h,0);var p=player(h);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Cannot start supported ritual");
  h.getLevel().setBlockAndUpdate(GrimoireConvergenceRitual.positions(center(h),0).get(9).below(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
  h.runAfterDelay(920,()->{for(int slot=0;slot<before.size();slot++)h.assertTrue(ItemStack.matches(tile(h,0,slot).getHeldItem(),before.get(slot)),"Broken support consumed ritual ingredients");h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==850,"Broken support charged later installments");h.succeed();});
 }

 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void blankRitualOpensCorePagesWithoutGrantingSpellsOrIndex(GameTestHelper h){
  place(h,0);for(int slot=1;slot<=7;slot++)ISpellContainer.set(tile(h,0,slot).getHeldItem(),ISpellContainer.create(1,false,false));
  var p=player(h);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==Start.STARTED,"Blank source books should qualify for ritual");
  h.runAfterDelay(920,()->{
   var result=tile(h,0,4).getHeldItem();h.assertTrue(result.is(ModItems.MASTER_GRIMOIRE.get()),"Blank ritual did not finish");
   h.assertTrue(GrimoireData.schools(result).equals(new java.util.HashSet<>(GrimoireConvergenceRitual.CORE_SCHOOLS)),"Blank ritual granted non-core pages or omitted core pages");
   result=ItemStack.of(result.save(new net.minecraft.nbt.CompoundTag()));var invalid=new ResourceLocation("missing_test","ghost");GrimoireData.page(result,invalid).putBoolean("ConvergenceAttuned",true);GrimoireData.repairLegacyImports(result);
   h.assertTrue(!GrimoireData.schools(result).contains(invalid),"Attunement marker preserved an invalid non-core page");
   h.assertTrue(GrimoireData.schools(result).containsAll(GrimoireConvergenceRitual.CORE_SCHOOLS),"Attuned pages lost on save or repair");
   for(var school:GrimoireData.schools(result))h.assertTrue(GrimoireData.learnedSpells(result,school).isEmpty()&&GrimoireData.discoveredSpells(result,school).isEmpty()&&GrimoireData.page(result,school).getBoolean("ConvergenceAttuned"),"Page access granted spells or lost attunement");
   h.assertTrue(GrimoireData.insight(result)==0&&!com.blueeyespark.schoolequipment.research.IndexAccess.progress(result).qualifies(),"Base ritual granted Insight or Index access");h.succeed();
  });
 }


 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void raisedFocusSupportsExactRunesAndCompletes(GameTestHelper h){
  var level=h.getLevel();
  var base=center(h);var raised=base.above();
  var positions=GrimoireConvergenceRitual.layoutPositions(raised,0,true,true);
  var outer=GrimoireConvergenceRitual.layoutAddonPositions(raised,0,true);
  h.assertTrue(positions.size()==20&&outer.size()==22&&positions.get(4).equals(raised),"Raised center changed the ritual count");
  h.assertTrue(positions.get(0).equals(savedWorldLayout(h,0).get(0)),"A noncentral pedestal was accidentally raised");
  placeSavedWorld(h,positions);
  level.setBlockAndUpdate(base,com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MANA_FOCUS.get().defaultBlockState());
  var runePos=positions.get(9);var stonePos=runePos.below();
  var wrong=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("school_equipment_complements","ice_runestone"));
  var correct=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("school_equipment_complements","fire_runestone"));
  level.setBlockAndUpdate(stonePos,wrong.defaultBlockState());
  var p=player(h);
  h.assertTrue(GrimoireConvergenceRitual.start(p,raised)==Start.INVALID&&MagicData.getPlayerMagicData(p).getMana()==1000,"Wrong stone funded the ritual");
  level.setBlockAndUpdate(stonePos,correct.defaultBlockState());
  var utility=positions.get(16);
  level.setBlockAndUpdate(utility.below(),com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get().defaultBlockState());
  h.assertTrue(GrimoireConvergenceRitual.diagnostics(level,raised).isEmpty(),"Matching runestone support was rejected");
  for(int deposit=1;deposit<=4;deposit++){
   h.assertTrue(GrimoireConvergenceRitual.start(p,raised)==(deposit==4?Start.STARTED:Start.CHARGING),"Incorrect Mana Focus deposit result "+deposit);
   h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==1000-150*deposit,"Incorrect mana account after deposit "+deposit);
   h.assertTrue(!((PedestalTile)level.getBlockEntity(raised)).getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()),"Mana charging finished the ritual prematurely");
  }
  h.assertTrue(GrimoireConvergenceRitual.start(p,raised)==Start.BUSY,"Fully charged focus accepted another deposit");
  h.runAfterDelay(920,()->{
   h.assertTrue(((PedestalTile)level.getBlockEntity(raised)).getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()),"Raised ritual failed to create the grimoire");
   h.assertTrue(level.getBlockState(base).is(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MANA_FOCUS.get()),"Ritual destroyed the Mana Focus");
   h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==400,"Raised ritual spent a different mana cost");
   h.succeed();
  });
 }
 @GameTest(template="ritual_arena") public static void eldritchPedestalAlignsWithChalkInAllRotations(GameTestHelper h){
  var base=center(h);var raised=base.above();
  for(int r=0;r<4;r++){
   var previous=GrimoireConvergenceRitual.layoutAddonPositions(raised,r,true,false);
   var aligned=GrimoireConvergenceRitual.layoutAddonPositions(raised,r,true);
   int slot=GrimoireConvergenceRitual.FRONT_ELDRITCH_SLOT;
   h.assertTrue(aligned.size()==22&&new HashSet<>(aligned).size()==22,"Expected twenty original outer pedestals plus front seal");
   var glyph=com.blueeyespark.schoolequipment.gateway.ConvergenceChalkLayout.marks(base,r).stream()
     .filter(m->m.school()==8&&m.stroke()==com.blueeyespark.schoolequipment.gateway.ChalkStroke.GLYPH).findFirst().orElseThrow().pos();
   var floor=aligned.get(slot).below();
   h.assertTrue(floor.getY()==glyph.getY()&&Math.abs(floor.getX()-glyph.getX())+Math.abs(floor.getZ()-glyph.getZ())==1,"Front pedestal must sit one stone above floor beside its glyph");
   h.assertTrue(floor.distManhattan(base)==glyph.distManhattan(base)+1,"Eldritch pedestal is not outside its chalk glyph");
   for(int i=0;i<previous.size();i++)h.assertTrue(aligned.get(i).equals(previous.get(i)),"An original pedestal moved");
   var all=new HashSet<>(GrimoireConvergenceRitual.layoutPositions(raised,r,true,true));
   all.addAll(aligned.subList(1,aligned.size()));
   h.assertTrue(all.size()==41,"Ritual must have forty-one distinct pedestals");
  }
  h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=80) public static void blankStoneReversiblyMirrorsActualRune(GameTestHelper h){
  var level=h.getLevel();var pos=center(h);
  var stone=com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get();
  var block=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));
  level.setBlockAndUpdate(pos,stone.defaultBlockState());level.setBlockAndUpdate(pos.above(),block.defaultBlockState());
  var pedestal=(PedestalTile)level.getBlockEntity(pos.above());
  var fire=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","fire_rune")));
  var arcane=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","arcane_rune")));
  pedestal.setHeldItem(fire.copy());
  h.runAfterDelay(15,()->{
   h.assertTrue(level.getBlockState(pos).getValue(com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.FACE)==com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.RuneFace.FIRE,"Blank stone did not mirror Fire");
   h.assertTrue(ItemStack.matches(pedestal.getHeldItem(),fire),"Mirroring consumed the rune");pedestal.setHeldItem(arcane.copy());
  });
  h.runAfterDelay(30,()->{
   h.assertTrue(level.getBlockState(pos).getValue(com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.FACE)==com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.RuneFace.ARCANE,"Same-charge swap did not update glyph");
   pedestal.setHeldItem(ItemStack.EMPTY);
  });
  h.runAfterDelay(45,()->{
   var state=level.getBlockState(pos);
   h.assertTrue(state.is(stone)&&state.getValue(com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.FACE)==com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.RuneFace.NONE&&state.getValue(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.CHARGE)==0,"Removed offering did not restore the original blank stone");
   h.succeed();
  });
 }
}
