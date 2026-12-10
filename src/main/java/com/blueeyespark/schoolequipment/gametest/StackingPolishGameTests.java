package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class StackingPolishGameTests {
   private static ItemStack bought(Item item,int count,int paid,String source){var stack=new ItemStack(item,count);RelicBuybackService.markPurchase(stack,paid,source);return stack;}
   private static ItemStack legacy(Item item,int count,int refund){
      var stack=new ItemStack(item,count);var tag=new CompoundTag();tag.putInt("Paid",refund*2);tag.putInt("Buyback",refund);tag.putString("Source","legacy_market");tag.putString("Order",UUID.randomUUID().toString());stack.getOrCreateTag().put(RelicBuybackService.ROOT,tag);return stack;
   }
   @GameTest(template="empty") public static void equalRefundBookshelvesFromDifferentPurchasesStack(GameTestHelper h){
      var a=bought(Items.BOOKSHELF,1,100,"first");var b=bought(Items.BOOKSHELF,1,101,"second");
      h.assertTrue(a.getMaxStackSize()==64 && ItemStack.isSameItemSameTags(a,b) && RelicBuybackService.quote(a)==50 && RelicBuybackService.quote(b)==50,"Unique receipt still separates fungible purchases");h.succeed();
   }
   @GameTest(template="empty") public static void boughtBookshelvesActuallyMergeThroughVanillaInventory(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().setItem(0,bought(Items.BOOKSHELF,1,100,"one"));var next=bought(Items.BOOKSHELF,1,100,"two");
      player.getInventory().add(next);h.assertTrue(player.getInventory().getItem(0).getCount()==2 && next.isEmpty(),"Inventory insertion did not merge bought bookshelves");h.succeed();
   }
   @GameTest(template="empty") public static void differentRefundValuesDoNotMergeAndChangeReturns(GameTestHelper h){
      var cheap=bought(Items.BOOKSHELF,1,100,"same");var expensive=bought(Items.BOOKSHELF,1,200,"same");
      h.assertTrue(!ItemStack.isSameItemSameTags(cheap,expensive) && RelicBuybackService.quote(cheap)==50 && RelicBuybackService.quote(expensive)==100,"Different refund values conflated");h.succeed();
   }
   @GameTest(template="empty") public static void customNamesAndProviderDataStillSeparateStacks(GameTestHelper h){
      var a=bought(Items.BOOKSHELF,1,100,"same");var b=bought(Items.BOOKSHELF,1,100,"same");b.getOrCreateTag().putString("ProviderFixture","keep");
      h.assertTrue(!ItemStack.isSameItemSameTags(a,b) && b.getTag().getString("ProviderFixture").equals("keep"),"Native item data stripped");h.succeed();
   }
   @GameTest(template="empty") public static void nonStackableToolsKeepTheirNativeBehaviorAndOrderIdentity(GameTestHelper h){
      var a=bought(Items.IRON_SHOVEL,1,100,"one");var b=bought(Items.IRON_SHOVEL,1,100,"one");
      h.assertTrue(a.getMaxStackSize()==1 && !ItemStack.isSameItemSameTags(a,b) && !RelicBuybackService.normalizeStackableReceipt(a),"Nonstackable tool was changed");h.succeed();
   }
   @GameTest(template="empty") public static void legacyNormalizationKeepsCountRefundAndAllNonReceiptNbt(GameTestHelper h){
      var a=legacy(Items.BOOKSHELF,12,42);a.getOrCreateTag().putString("NativeFixture","preserve");
      h.assertTrue(RelicBuybackService.normalizeStackableReceipt(a) && a.getCount()==12 && RelicBuybackService.quote(a)==42 && a.getTag().getString("NativeFixture").equals("preserve"),"Legacy normalization changed economic/native data");
      h.assertTrue(!RelicBuybackService.normalizeStackableReceipt(a),"Normalization not idempotent");h.succeed();
   }
   @GameTest(template="empty") public static void existingInventoryPurchasesAreRepairedWithoutMovingOrMergingSlots(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().setItem(0,legacy(Items.BOOKSHELF,3,42));player.getInventory().setItem(8,legacy(Items.BOOKSHELF,2,42));
      h.assertTrue(RelicBuybackService.normalizeInventoryReceipts(player)==2 && player.getInventory().getItem(0).getCount()==3 && player.getInventory().getItem(8).getCount()==2
         && ItemStack.isSameItemSameTags(player.getInventory().getItem(0),player.getInventory().getItem(8)),"Owned legacy repair moved/lost items or left random order IDs");h.succeed();
   }
   @GameTest(template="empty") public static void unknownReceiptFieldsAndFutureFormatsStayUntouched(GameTestHelper h){
      for(String key:List.of("FutureField","Version")){
         var stack=legacy(Items.BOOKSHELF,1,42);stack.getTag().getCompound(RelicBuybackService.ROOT).putInt(key,999);var before=stack.save(new CompoundTag());
         h.assertTrue(!RelicBuybackService.normalizeStackableReceipt(stack) && before.equals(stack.save(new CompoundTag())),"Unknown receipt format overwritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void malformedLegacyReceiptCannotBeSilentlyRewritten(GameTestHelper h){
      var stack=legacy(Items.BOOKSHELF,1,42);stack.getTag().getCompound(RelicBuybackService.ROOT).putString("Order","broken");var before=stack.save(new CompoundTag());
      h.assertTrue(!RelicBuybackService.normalizeStackableReceipt(stack) && before.equals(stack.save(new CompoundTag())),"Malformed receipt rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void freeOrTinyStackedOrdersCannotCreateRefunds(GameTestHelper h){
      var stack=bought(Items.ARROW,64,2,"tiny");var free=bought(Items.ARROW,64,0,"free");
      h.assertTrue(RelicBuybackService.quote(stack)==0 && ItemStack.isSameItemSameTags(stack,free),"Rounded-zero refund became a positive receipt");h.succeed();
   }
   @GameTest(template="empty") public static void canonicalCommissionReceiptsCannotMultiplyTheRefundPool(GameTestHelper h){
      var a=new ItemStack(Items.ARROW,16);var b=new ItemStack(Items.ARROW,16);RelicBuybackService.markCommission(List.of(a,b),200,ResourceLocation.tryParse("test:commission"));
      h.assertTrue(ItemStack.isSameItemSameTags(a,b) && (long)RelicBuybackService.quote(a)*32<=100,"Stackable commission multiplied total returns");h.succeed();
   }
   @GameTest(template="empty") public static void mergedStackBuybackConsumesOneAndRejectsOldFingerprint(GameTestHelper h){
      var player=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.root(book);
      player.getInventory().setItem(0,bought(Items.BOOKSHELF,1,100,"first"));player.getInventory().add(bought(Items.BOOKSHELF,1,100,"second"));
      var stack=player.getInventory().getItem(0);var fingerprint=RelicBuybackService.fingerprint(stack);var id=ResourceLocation.tryParse("minecraft:bookshelf");
      var result=RelicBuybackService.sell(player,book,0,id,fingerprint,50);
      h.assertTrue(result.success() && stack.getCount()==1 && GrimoireData.insight(book)==50 && !RelicBuybackService.sell(player,book,0,id,fingerprint,50).success(),"Merged receipt sale duplicated payout or lost whole stack");h.succeed();
   }
   @GameTest(template="empty") public static void normalUnreceiptedItemsAreNotConvertedIntoRefundableOrders(GameTestHelper h){
      var plain=new ItemStack(Items.BOOKSHELF,4);var before=plain.save(new CompoundTag());
      h.assertTrue(!RelicBuybackService.normalizeStackableReceipt(plain) && before.equals(plain.save(new CompoundTag())) && !RelicBuybackService.isOrdered(plain),"Plain blocks acquired a refund entitlement");h.succeed();
   }
   @GameTest(template="empty") public static void compactWorkspaceShowsThreeRowsInsteadOfOne(GameTestHelper h){
      var layout=PlanningWorkspaceLayout.of(242,false);h.assertTrue(layout.rows()==3 && layout.listTop()==94,"High-GUI-scale workspace still wastes target area");h.succeed();
   }
   @GameTest(template="empty") public static void workspaceRejectsWindowsThatCannotFitItsEditor(GameTestHelper h){
      for(int width:new int[]{80,160,319})h.assertTrue(!PlanningWorkspaceLayout.supported(width,390),"Narrow editor allowed negative-width fields");
      for(int height:new int[]{80,160,223})h.assertTrue(!PlanningWorkspaceLayout.supported(650,height),"Short editor overlaps footer");
      h.assertTrue(PlanningWorkspaceLayout.supported(320,224),"Smallest supported workspace rejected");h.succeed();
   }
   @GameTest(template="empty") public static void workspaceWheelOnlyTargetsVisibleList(GameTestHelper h){
      for(boolean editing:new boolean[]{false,true}){
         var layout=PlanningWorkspaceLayout.of(390,editing);
         h.assertTrue(layout.containsList(14,layout.listTop(),650),"First target not scrollable");
         h.assertTrue(!layout.containsList(13,layout.listTop(),650)&&!layout.containsList(636,layout.listTop(),650)
            &&!layout.containsList(40,layout.listTop()-1,650)&&!layout.containsList(40,layout.pagerY(),650)
            &&!layout.containsList(40,66,650),"Wheel over editor/header/footer scrolls targets");
      }
      h.assertTrue(!PlanningWorkspaceLayout.of(224,true).containsList(40,208,650),"Hidden list accepts wheel input");h.succeed();
   }
   @GameTest(template="empty") public static void layoutCardsNeverOverlapPagingAtSupportedGuiHeights(GameTestHelper h){
      for(int height:new int[]{224,242,300,390})for(boolean editing:new boolean[]{false,true}){
         var layout=PlanningWorkspaceLayout.of(height,editing);
         for(int row=0;row<layout.rows();row++)h.assertTrue(layout.listTop()+row*PlanningWorkspaceLayout.ROW_STEP+PlanningWorkspaceLayout.CARD_HEIGHT<=layout.pagerY()-6,"Card overlaps footer");
      }h.succeed();
   }
   @GameTest(template="empty") public static void editingCanHideRowsInsteadOfDrawingControlsOverThem(GameTestHelper h){
      h.assertTrue(PlanningWorkspaceLayout.of(224,true).rows()==0 && PlanningWorkspaceLayout.of(390,true).rows()==4
         && PlanningWorkspaceLayout.of(390,false).rows()==7,"Editor/list mode does not adapt to available space");h.succeed();
   }
   @GameTest(template="empty") public static void sourceLabelsUseGenericItemDescriptionsInsteadOfEmptySpellContainers(GameTestHelper h){
      var id=ResourceLocation.tryParse("irons_spellbooks:scroll");
      h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id) && SourcePresentation.name(id).equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id).getDescription().getString()),"Source label reconstructed an empty spell container");h.succeed();
   }
   @GameTest(template="empty") public static void unavailableSourceLabelsRetainReadableReferences(GameTestHelper h){
      h.assertTrue(SourcePresentation.name(ResourceLocation.tryParse("absent_mod:lost_tome")).equals("lost tome") && SourcePresentation.name(null).equals("Unknown source"),"Missing source naming failed");h.succeed();
   }
}
