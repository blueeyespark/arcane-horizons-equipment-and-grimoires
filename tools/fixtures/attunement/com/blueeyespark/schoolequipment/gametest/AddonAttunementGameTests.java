package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.recipe.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.*;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

/** Uses the original Order Quarter jar and its real school, focus tag and spell data. */
@GameTestHolder("school_equipment_attunement") @PrefixGameTestTemplate(false)
public final class AddonAttunementGameTests {
 private static BlockPos center(GameTestHelper h){return h.absolutePos(new BlockPos(11,2,11));}
 private static AbstractSpell spell(){return SpellRegistry.REGISTRY.get().getValues().stream().filter(s->s.isEnabled()&&s.getSpellResource().getNamespace().equals("order_quarter_spell")).findFirst().orElseThrow();}
 private static ItemStack rune(){var school=spell().getSchoolType().getId();return ForgeRegistries.ITEMS.getValues().stream().map(ItemStack::new).filter(s->SchoolAttunement.schoolForRune(s).filter(school::equals).isPresent()).findFirst().orElseThrow();}
 private static FakePlayer player(GameTestHelper h){var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"AttunementTest"));var c=center(h);p.setPos(c.getX()+.5,c.getY()+1,c.getZ()+.5);p.getAbilities().mayBuild=true;p.getAttribute(AttributeRegistry.MAX_MANA.get()).setBaseValue(2550);MagicData.getPlayerMagicData(p).setMana(2550);p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(ForgeRegistries.ITEMS.getValues().stream().filter(i->i instanceof StaffItem).findFirst().orElseThrow()));return p;}
 private static ItemStack book(){var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.root(b).putInt("ConvergenceRitualVersion",2);return b;}
 private static List<BlockPos> positions(GameTestHelper h,int rotation){
  // Independent literal copy of the player's twenty-pedestal third row.
  int[][] offsets={{-7,-7},{-5,-7},{-3,-7},{-1,-7},{1,-7},{3,-7},{5,-7},{7,-7},{-7,-5},{7,-5},{-7,-3},{7,-3},{-7,-1},{7,-1},{-7,1},{7,1},{-7,3},{7,3},{-7,5},{7,5}};
  List<BlockPos> out=new ArrayList<>();out.add(center(h));for(var o:offsets){int x=o[0],z=o[1];for(int r=0;r<rotation;r++){int old=x;x=-z;z=old;}out.add(center(h).offset(x,2,z));}return out;
 }
 private static PedestalTile tile(GameTestHelper h,BlockPos pos){return (PedestalTile)h.getLevel().getBlockEntity(pos);}
 private static List<BlockPos> place(GameTestHelper h,int rotation,ItemStack b){var positions=positions(h,rotation);var pedestal=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
  for(int i=0;i<positions.size();i++){var p=positions.get(i);if(i>0){h.getLevel().setBlockAndUpdate(p.below(),shelf.defaultBlockState());h.getLevel().setBlockAndUpdate(p.below(2),shelf.defaultBlockState());}h.getLevel().setBlockAndUpdate(p,pedestal.defaultBlockState());tile(h,p).setHeldItem(i==0?b.copy():ItemStack.EMPTY);}tile(h,positions.get(1)).setHeldItem(rune());return positions;}
 @GameTest(template="ritual_arena") public static void providerFocusAndDuplicateRejection(GameTestHelper h){
  var p=player(h);var r=rune();h.assertTrue(spell().getSchoolType().isFocus(r),"Rune not from provider's native focus tag");
  for(int rotation=0;rotation<4;rotation++){var positions=place(h,rotation,book());tile(h,positions.get(2)).setHeldItem(r.copy());h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.INVALID,"Duplicate school rune accepted");tile(h,positions.get(2)).setHeldItem(ItemStack.EMPTY);
   h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.STARTED,"Third row rotation rejected");GrimoireConvergenceRitual.logout(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p));}
  h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void attunesAndRestoresPreservedInscriptionWithoutFreeSpells(GameTestHelper h){
  var p=player(h);var s=spell();var grid=GrimoireRecipe501Checks.ritual();var payload=ISpellContainer.create(1,false,false).mutableCopy();payload.addSpellAtIndex(s,s.getMaxLevel(),0,false);ISpellContainer.set(grid.getItem(1),payload.toImmutable());
  var recipe=new MasterGrimoireRecipe(new ResourceLocation("school_equipment_complements","master_grimoire"),net.minecraft.world.item.crafting.CraftingBookCategory.MISC);var b=recipe.assemble(grid,h.getLevel().registryAccess());GrimoireData.root(b).putInt("ConvergenceRitualVersion",2);
  h.assertTrue(GrimoireData.spellLevel(b,s.getSchoolType().getId(),s.getSpellResource())==0&&!GrimoireData.schools(b).contains(s.getSchoolType().getId()),"Locked school bypassed attunement");
  var positions=place(h,0,b);var r=rune();r.setCount(3);tile(h,positions.get(1)).setHeldItem(r);
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.STARTED,"Cannot start attunement");
  h.runAfterDelay(100,()->h.assertTrue(!SchoolAttunement.accessible(tile(h,center(h)).getHeldItem(),s.getSchoolType().getId()),"Attunement finished before 45 seconds"));
  h.runAfterDelay(920,()->{var out=tile(h,center(h)).getHeldItem();h.assertTrue(GrimoireData.spellLevel(out,s.getSchoolType().getId(),s.getSpellResource())==s.getMaxLevel(),"Preserved spell tier not restored");
   h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==1950&&tile(h,positions.get(1)).getHeldItem().getCount()==2,"Mana or rune consumption wrong");
   h.assertTrue(GrimoireData.insight(out)==0&&GrimoireData.learnedSpells(out,s.getSchoolType().getId()).size()==1,"Attunement minted Insight or catalog spells");
   out=ItemStack.of(out.save(new net.minecraft.nbt.CompoundTag()));GrimoireData.repairLegacyImports(out);h.assertTrue(SchoolAttunement.accessible(out,s.getSchoolType().getId()),"Reload/repair lost attunement");
   h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.INVALID,"Already-attuned rune accepted");h.succeed();});
 }
 @GameTest(template="ritual_arena") public static void rejectsCoreRunesAndLockedAbsorptionWithoutMutation(GameTestHelper h){
  var p=player(h);var b=book();var positions=place(h,0,b);tile(h,positions.get(1)).setHeldItem(new ItemStack(ForgeRegistries.ITEMS.getValue(GrimoireConvergenceRitual.CORE_RUNES.get(0))));
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.INVALID&&MagicData.getPlayerMagicData(p).getMana()==2550,"Core rune started addon attunement");
  var source=new ItemStack(Items.PAPER);var payload=ISpellContainer.create(1,false,false).mutableCopy();payload.addSpellAtIndex(spell(),1,0,false);ISpellContainer.set(source,payload.toImmutable());var before=source.save(new net.minecraft.nbt.CompoundTag());
  var preview=GrimoireBindingTransaction.preview(b,source);h.assertTrue(!preview.success()&&preview.reason().equals("school_locked")&&before.equals(source.save(new net.minecraft.nbt.CompoundTag())),"Locked absorption consumed or lost source");h.succeed();
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void changedRuneCancelsWithoutUnlockOrBookLoss(GameTestHelper h){
  var p=player(h);var b=book();var positions=place(h,0,b);h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.STARTED,"Cannot start interruption fixture");
  h.runAfterDelay(300,()->tile(h,positions.get(1)).setHeldItem(ItemStack.EMPTY));
  h.runAfterDelay(920,()->{h.assertTrue(ItemStack.matches(b,tile(h,center(h)).getHeldItem()),"Interrupted attunement altered book");h.assertTrue(tile(h,positions.get(1)).getHeldItem().isEmpty(),"Rune duplicated back");h.assertTrue(MagicData.getPlayerMagicData(p).getMana()==2250,"Interrupted attunement charged later pulses");h.succeed();});
 }

 private static ItemStack windRune(){return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("wind_spellbooks","wind_rune")));}
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void windRuneAttunesExistingBook(GameTestHelper h){
  var school=new ResourceLocation("wind_spellbooks","wind");var r=windRune();
  h.assertTrue(!r.isEmpty()&&SchoolAttunement.schoolForRune(r).filter(school::equals).isPresent(),"Real Wind rune mapping missing");
  var positions=place(h,0,book());tile(h,positions.get(1)).setHeldItem(r);var p=player(h);
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.STARTED,"Wind rune rejected after creation");
  h.runAfterDelay(920,()->{var out=tile(h,center(h)).getHeldItem();h.assertTrue(SchoolAttunement.accessible(out,school)&&GrimoireData.schools(out).contains(school),"Wind page not unlocked");h.assertTrue(tile(h,positions.get(1)).getHeldItem().isEmpty()&&GrimoireData.learnedSpells(out,school).isEmpty(),"Rune consumption or free spells");h.succeed();});
 }
 @GameTest(template="ritual_arena",timeoutTicks=1000) public static void creationIncludesThirdRingAndPreservesExtraRunes(GameTestHelper h){
  var outer=place(h,0,book());var r=windRune();r.setCount(3);tile(h,outer.get(1)).setHeldItem(r);
  var base=GrimoireConvergenceRitual.positions(center(h),0,true);var g=GrimoireRecipe501Checks.ritual();
  var pedestal=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
  for(int i=0;i<20;i++){var pos=base.get(i);if(i>=9)h.getLevel().setBlockAndUpdate(pos.below(),shelf.defaultBlockState());h.getLevel().setBlockAndUpdate(pos,pedestal.defaultBlockState());tile(h,pos).setHeldItem(i<9?g.getItem(i).copy():new ItemStack(ForgeRegistries.ITEMS.getValue(GrimoireConvergenceRitual.CORE_RUNES.get(i-9))));}
  var p=player(h);
  tile(h,outer.get(1)).setHeldItem(new ItemStack(Items.DIRT));
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.INVALID&&MagicData.getPlayerMagicData(p).getMana()==2550,"Creation silently ignored invalid outer offering");
  tile(h,outer.get(1)).setHeldItem(r);
  h.getLevel().setBlockAndUpdate(outer.get(1).below(2),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.INVALID,"Creation ignored missing outer support");
  h.getLevel().setBlockAndUpdate(outer.get(1).below(2),shelf.defaultBlockState());
  h.assertTrue(GrimoireConvergenceRitual.start(p,center(h))==GrimoireConvergenceRitual.Start.STARTED,"Creation with third ring rejected");
  h.runAfterDelay(100,()->h.assertTrue(tile(h,outer.get(1)).getHeldItem().getCount()==3,"Rune consumed before completion"));
  h.runAfterDelay(920,()->{var out=tile(h,center(h)).getHeldItem();var school=new ResourceLocation("wind_spellbooks","wind");h.assertTrue(out.is(ModItems.MASTER_GRIMOIRE.get())&&SchoolAttunement.accessible(out,school),"Creation lost addon attunement");h.assertTrue(tile(h,outer.get(1)).getHeldItem().getCount()==2&&MagicData.getPlayerMagicData(p).getMana()==1950,"Combined ritual must consume one rune and only 600 mana");h.succeed();});
 }
}
