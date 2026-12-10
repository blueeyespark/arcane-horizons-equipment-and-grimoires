package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.VillagerMarketSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BarterPlanningGameTests {
   private static final ResourceLocation JOB=ResourceLocation.tryParse("minecraft:librarian");
   private static VillagerInsightMarket.Entry offer(UUID token){
      return new VillagerInsightMarket.Entry(JOB,1,0,token,new ItemStack(Items.BOOKSHELF),new ItemStack(Items.EMERALD,4),ItemStack.EMPTY,100,8,0,2,0);
   }
   @GameTest(template="empty") public static void originalInputPlanReportsMissingWithoutConsuming(GameTestHelper h){
      var p=h.makeMockPlayer();var paper=new ItemStack(Items.PAPER,16);p.getInventory().setItem(0,paper);var before=paper.save(new CompoundTag());
      var plan=BarterInputs.plan(p,new ItemStack(Items.PAPER,24),ItemStack.EMPTY);
      h.assertTrue(!plan.ready() && plan.requiredA()==24 && plan.allocatedA()==16 && plan.missingA()==8 && plan.missingB()==0
         && before.equals(paper.save(new CompoundTag())),"Planner fabricated supplies or consumed a partial trade");h.succeed();
   }
   @GameTest(template="empty") public static void identicalTwoCostsShareOneSupplyPool(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.EMERALD,3));
      var a=new ItemStack(Items.EMERALD,2);var b=a.copy();var plan=BarterInputs.plan(p,a,b);
      h.assertTrue(!plan.ready() && plan.allocatedA()+plan.allocatedB()==3 && plan.missingA()+plan.missingB()==1
         && plan.uses().size()==1 && plan.uses().get(0).count()==3 && !VillagerInsightMarket.takeInputs(p,a,b,true)
         && p.getInventory().countItem(Items.EMERALD)==3,"Shared input was counted twice or partial allocation committed");h.succeed();
   }
   @GameTest(template="empty") public static void nbtSpecificInputIsReservedBeforeSharedMatches(GameTestHelper h){
      var p=h.makeMockPlayer();var named=new ItemStack(Items.BOOK);named.setHoverName(Component.literal("Reserved"));
      p.getInventory().setItem(0,named.copy());p.getInventory().setItem(1,new ItemStack(Items.BOOK));
      var before=p.getInventory().getItem(0).save(new CompoundTag());var plan=BarterInputs.plan(p,new ItemStack(Items.BOOK),named);
      h.assertTrue(plan.ready() && plan.allocatedA()==1 && plan.allocatedB()==1 && before.equals(p.getInventory().getItem(0).save(new CompoundTag()))
         && VillagerInsightMarket.takeInputs(p,new ItemStack(Items.BOOK),named,true) && p.getInventory().countItem(Items.BOOK)==0,"Planner/checkout lost the scarce NBT-specific input");h.succeed();
   }
   @GameTest(template="empty") public static void matchingBaseIdDoesNotSatisfyDifferentNbtRequirement(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.BOOK,10));var wanted=new ItemStack(Items.BOOK);wanted.setHoverName(Component.literal("Specific"));
      var plan=BarterInputs.plan(p,wanted,ItemStack.EMPTY);
      h.assertTrue(!plan.ready() && plan.allocatedA()==0 && plan.missingA()==1 && !VillagerInsightMarket.takeInputs(p,wanted,ItemStack.EMPTY,false),"Base ID alone passed NBT-specific checkout");h.succeed();
   }
   @GameTest(template="empty") public static void inventoryAndOffhandCountButWornArmorDoesNot(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.EMERALD,2));p.getInventory().setItem(40,new ItemStack(Items.EMERALD,2));
      p.getInventory().setItem(36,new ItemStack(Items.EMERALD,20));
      var plan=BarterInputs.plan(p,new ItemStack(Items.EMERALD,5),ItemStack.EMPTY);
      h.assertTrue(plan.allocatedA()==4 && plan.missingA()==1 && plan.uses().stream().noneMatch(u->u.slot()>=36 && u.slot()<40),"Worn equipment was allocated or offhand ignored");h.succeed();
   }
   @GameTest(template="empty") public static void masterBookCannotBecomeAnAllocatedTradeInput(GameTestHelper h){
      var p=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());p.getInventory().setItem(0,book);var before=book.save(new CompoundTag());
      var plan=BarterInputs.plan(p,new ItemStack(ModItems.MASTER_GRIMOIRE.get()),ItemStack.EMPTY);
      h.assertTrue(!plan.ready() && plan.allocatedA()==0 && before.equals(book.save(new CompoundTag())),"Protected Master Grimoire was allocated for trade");h.succeed();
   }
   @GameTest(template="empty") public static void previewAndCommitUseTheSameExactAllocation(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.EMERALD,3));p.getInventory().setItem(8,new ItemStack(Items.EMERALD,4));
      var a=new ItemStack(Items.EMERALD,2);var b=new ItemStack(Items.EMERALD,3);var plan=BarterInputs.plan(p,a,b);
      h.assertTrue(plan.ready() && plan.uses().stream().mapToInt(BarterInputs.Use::count).sum()==5
         && VillagerInsightMarket.takeInputs(p,a,b,false) && p.getInventory().countItem(Items.EMERALD)==7
         && VillagerInsightMarket.takeInputs(p,a,b,true) && p.getInventory().countItem(Items.EMERALD)==2,"Preview differed from commit or preview consumed materials");h.succeed();
   }
   @GameTest(template="empty") public static void allocationResultIsImmutableAndRequiresPrimaryInput(GameTestHelper h){
      var p=h.makeMockPlayer();p.getInventory().setItem(0,new ItemStack(Items.EMERALD,4));
      var plan=BarterInputs.plan(p,new ItemStack(Items.EMERALD,2),ItemStack.EMPTY);boolean immutable=false;
      try{plan.uses().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      var invalid=BarterInputs.plan(p,ItemStack.EMPTY,new ItemStack(Items.EMERALD));
      h.assertTrue(immutable && !invalid.ready() && !invalid.issue().isEmpty() && !VillagerInsightMarket.takeInputs(p,ItemStack.EMPTY,ItemStack.EMPTY,true),"Empty/externally mutated allocation became ready");h.succeed();
   }
   @GameTest(template="empty") public static void changedTokenNeverSilentlySelectsSameResultReplacement(GameTestHelper h){
      var selected=offer(UUID.randomUUID());var replacement=offer(UUID.randomUUID());
      h.assertTrue(BarterOfferSelection.current(selected,JOB,List.of(replacement))==null
         && BarterOfferSelection.current(selected,JOB,List.of(selected))==selected
         && BarterOfferSelection.current(selected,ResourceLocation.tryParse("minecraft:farmer"),List.of(selected))==null,"Barter planner followed a replacement result or different profession");h.succeed();
   }
   @GameTest(template="empty") public static void marketPaintedRowsInvalidateForSearchScrollAndSnapshot(GameTestHelper h){
      var page=new BarterOfferSelection.Page();var selected=offer(UUID.randomUUID());
      h.assertTrue(page.choose(JOB,"",0,0)==null,"Unpainted market accepted a click");page.paint(JOB,"bookshelf",0,List.of(selected));
      h.assertTrue(page.choose(JOB,"bookshelf",0,0)==selected && page.choose(JOB,"emerald",0,0)==null && page.choose(JOB,"bookshelf",1,0)==null
         && page.choose(JOB,"bookshelf",0,1)==null,"Market click used a different filter/page or hidden row");
      page.clear();h.assertTrue(page.choose(JOB,"bookshelf",0,0)==null,"Snapshot invalidation retained an old market click");h.succeed();
   }
   @GameTest(template="empty") public static void multiwordDisplayNameSearchIsCaseInsensitive(GameTestHelper h){
      var text=BarterOfferSelection.searchText("Iron Axe",ResourceLocation.tryParse("minecraft:iron_axe"),"Minecraft");
      h.assertTrue(text.contains("iron axe") && text.contains("minecraft:iron_axe") && text.equals(text.toLowerCase(Locale.ROOT)),"Multiword result-name search still depends on display-name capitalization");h.succeed();
   }
   @GameTest(template="empty") public static void barterIdentityAndNativeCostsSurviveExistingSnapshotPacket(GameTestHelper h){
      var entry=offer(UUID.randomUUID());var packet=new VillagerMarketSnapshotPacket(UUID.randomUUID(),List.of(JOB),JOB,List.of(entry));
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{VillagerMarketSnapshotPacket.encode(packet,buf);var decoded=VillagerMarketSnapshotPacket.decode(buf);var row=decoded.entries().get(0);
         h.assertTrue(decoded.bookId().equals(packet.bookId()) && BarterOfferSelection.current(entry,JOB,decoded.entries())!=null
            && ItemStack.matches(row.costA(),entry.costA()) && row.insightCost()==100,"Reused snapshot lost exact offer identity or alternative payment data");
      }finally{buf.release();}h.succeed();
   }
}
