package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket.Payment;
import com.blueeyespark.schoolequipment.network.PurchaseVillagerMarketPacket;
import com.blueeyespark.schoolequipment.network.VillagerMarketSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class VillagerMarketGameTests {
   private static final ResourceLocation PROFESSION = new ResourceLocation("minecraft", "librarian");
   private VillagerMarketGameTests() {}

   private static ItemStack book() {
      ItemStack book = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(book, UUID.randomUUID()); GrimoireData.setInsight(book, 100000); return book;
   }

   @GameTest(template = "empty")
   public static void stackedPurchaseReceiptCannotMultiplyRefunds(GameTestHelper helper) {
      ItemStack stack = new ItemStack(Items.ARROW, 16);
      RelicBuybackService.markPurchase(stack, 200, "market_test");
      helper.assertTrue((long)RelicBuybackService.quote(stack) * stack.getCount() <= 100,
         "Splitting a purchased stack refunds the whole transaction repeatedly");
      ItemStack commission = new ItemStack(Items.ARROW, 16);
      RelicBuybackService.markCommission(List.of(commission), 200, PROFESSION);
      helper.assertTrue((long)RelicBuybackService.quote(commission) * commission.getCount() <= 100,
         "Commission stacks multiply the order refund");
      ItemStack cheap = new ItemStack(Items.ARROW, 64);
      RelicBuybackService.markPurchase(cheap, 2, "tiny_refund_test");
      helper.assertTrue(RelicBuybackService.quote(cheap) == 0, "Zero rounded refund created minimum-one Insight per item");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void paperBuyOrderSupportsBothPaymentModes(GameTestHelper helper) {
      var original = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var pools = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
      AtomicInteger calls = new AtomicInteger();
      pools.put(1, new VillagerTrades.ItemListing[]{(entity, random) -> {
         calls.incrementAndGet();
         return new MerchantOffer(new ItemStack(Items.PAPER, 24), new ItemStack(Items.EMERALD), 16, 2, 0.05F);
      }});
      VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, pools);
      try {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var row = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         player.getInventory().setItem(0, new ItemStack(Items.PAPER, 24)); int balance = GrimoireData.insight(book);
         helper.assertTrue(VillagerInsightMarket.purchase(book, PROFESSION, 1, 0, row.token(), Payment.ITEMS, player).success(),
            "Paper-to-emerald buy order is missing");
         helper.assertTrue(player.getInventory().countItem(Items.PAPER)==0 && player.getInventory().countItem(Items.EMERALD)==1
            && GrimoireData.insight(book)==balance, "Native buy order reversed payment or generated Insight");
         var second = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         helper.assertTrue(second.uses()==1 && !second.token().equals(row.token()), "Payment modes do not share stock/replay protection");
         helper.assertTrue(VillagerInsightMarket.purchase(book, PROFESSION, 1, 0, second.token(), Payment.INSIGHT, player).success()
            && GrimoireData.insight(book)==balance-second.insightCost(), "Insight alternative is unavailable for the same buy-order row");
         helper.assertTrue(calls.get() == 1, "Checkout regenerated a stored offer before sellout");
      } finally { VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, original); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void failingOptionalFactoriesDoNotBreakOtherOffers(GameTestHelper helper) {
      var original = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var pools = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
      pools.put(1, new VillagerTrades.ItemListing[]{(entity, random) -> { throw new ClassCastException("fixture"); },
         (entity, random) -> null, (entity, random) -> new MerchantOffer(new ItemStack(Items.EMERALD), new ItemStack(Items.STONE), 12, 1, 0F)});
      VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, pools);
      try {
         var offers = VillagerInsightMarket.snapshot(book(), PROFESSION, helper.makeMockPlayer());
         helper.assertTrue(offers.size()==1 && offers.get(0).result().is(Items.STONE), "One incompatible factory disabled the entire tier");
      } finally { VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, original); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void nativeOnlyPolicyCannotChargeInsight(GameTestHelper helper) {
      var config = com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.MARKET_NATIVE_ONLY;
      var previous = config.get();
      try {
         fixture(calls -> {
            config.set(List.of("minecraft:stone", "minecraft:dirt", "minecraft:cobblestone"));
            var player = helper.makeMockPlayer(); ItemStack book = book();
            var row = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0); int balance = GrimoireData.insight(book);
            var paid = VillagerInsightMarket.purchase(book, PROFESSION, row.level(), row.slot(), row.token(), Payment.INSIGHT, player);
            helper.assertTrue(row.insightCost()==0 && !paid.success()
               && GrimoireData.insight(book)==balance, "Native-only progression item was purchasable with Insight: result="+row.result()+", quote="+row.insightCost()+", paid="+paid+", policy="+config.get()+", before="+balance+", after="+GrimoireData.insight(book));
         });
      } finally { config.set(previous); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void sameInputTwiceCannotDoubleSpendOneStack(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); player.getInventory().setItem(0, new ItemStack(Items.EMERALD, 3));
      helper.assertTrue(!VillagerInsightMarket.takeInputs(player, new ItemStack(Items.EMERALD, 2), new ItemStack(Items.EMERALD, 2), true)
         && player.getInventory().countItem(Items.EMERALD)==3, "Overlapping costs used the same three emeralds twice");
      player.getInventory().setItem(0, new ItemStack(Items.EMERALD, 4));
      helper.assertTrue(VillagerInsightMarket.takeInputs(player, new ItemStack(Items.EMERALD, 2), new ItemStack(Items.EMERALD, 2), true)
         && player.getInventory().countItem(Items.EMERALD)==0, "Combined same-item costs were not consumed exactly");
      helper.succeed();
   }

   /** Temporary deterministic source pools; always restored synchronously on the server thread. */
   private static void fixture(Consumer<AtomicInteger> test) {
      var original = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var nativePolicy = com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.MARKET_NATIVE_ONLY;
      var valuations = com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES;
      var previousNative = List.copyOf(nativePolicy.get());
      var previousValues = List.copyOf(valuations.get());
      var pools = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
      AtomicInteger calls = new AtomicInteger();
      Item[] outputs = {Items.STONE, Items.DIRT, Items.COBBLESTONE};
      for (int level = 1; level <= 2; level++) {
         int tier = level;
         pools.put(level, java.util.Arrays.stream(outputs).map(item -> (VillagerTrades.ItemListing)(entity, random) -> {
            calls.incrementAndGet();
            if (!(entity instanceof Villager villager) || villager.getVillagerData().getLevel() != tier)
               throw new IllegalStateException("Missing real profession/tier context");
            ItemStack result = new ItemStack(item, tier); result.getOrCreateTag().putString("ExactVariant", item.toString());
            return new MerchantOffer(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.BOOK), result, 1, 3, 0.05F);
         }).toArray(VillagerTrades.ItemListing[]::new));
      }
      VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, pools);
      // Pack policies are intentionally configurable; deterministic fixtures must
      // not depend on values left in the dedicated harness's persisted config.
      nativePolicy.set(List.of());
      valuations.set(List.of("minecraft:emerald=64", "minecraft:book=8", "minecraft:stone=8",
         "minecraft:dirt=8", "minecraft:cobblestone=8"));
      try { test.accept(calls); } finally {
         VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, original);
         nativePolicy.set(previousNative); valuations.set(previousValues);
      }
   }

   @GameTest(template = "empty")
   public static void storedOffersDoNotRunFactoriesAgain(GameTestHelper helper) {
      fixture(calls -> {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var first = VillagerInsightMarket.snapshot(book, PROFESSION, player); int count = calls.get();
         var again = VillagerInsightMarket.snapshot(book.copy(), PROFESSION, player);
         helper.assertTrue(first.size() == 4 && calls.get() == count, "Reopen or NBT reload re-ran factories");
         for (int i = 0; i < first.size(); i++) helper.assertTrue(first.get(i).token().equals(again.get(i).token())
            && ItemStack.matches(first.get(i).result(), again.get(i).result()), "Stored variant changed across reload");
      }); helper.succeed();
   }

   @GameTest(template = "empty")
   public static void selloutReplacesOnlyTheSameTierRowAndRejectsReplay(GameTestHelper helper) {
      fixture(calls -> {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var before = VillagerInsightMarket.snapshot(book, PROFESSION, player); var row = before.get(0);
         int balance = GrimoireData.insight(book);
         var result = VillagerInsightMarket.purchase(book, PROFESSION, row.level(), row.slot(), row.token(), Payment.INSIGHT, player);
         helper.assertTrue(result.success() && result.replaced(), "Sellout did not replace a row with a valid alternative: "
            + result.message() + " | tier=" + row.level() + " slot=" + row.slot() + " price=" + row.insightCost()
            + " uses=" + row.uses() + "/" + row.maxUses() + " result=" + row.result());
         var after = VillagerInsightMarket.snapshot(book, PROFESSION, player);
         helper.assertTrue(after.get(0).level() == row.level() && after.get(0).slot() == row.slot()
            && !after.get(0).result().is(row.result().getItem()), "Replacement crossed a tier or retained the exhausted item");
         for (int i = 1; i < before.size(); i++) helper.assertTrue(before.get(i).token().equals(after.get(i).token()),
            "Sellout rerolled an unrelated row");
         helper.assertTrue(GrimoireData.insight(book) == balance-row.insightCost(), "Insight charged incorrectly");
         int afterPayment = GrimoireData.insight(book);
         helper.assertTrue(!VillagerInsightMarket.purchase(book, PROFESSION, row.level(), row.slot(), row.token(), Payment.INSIGHT, player).success()
            && GrimoireData.insight(book) == afterPayment, "Stale checkout bought another offer");
      }); helper.succeed();
   }

   @GameTest(template = "empty")
   public static void nativeTradeConsumesBothInputsWithoutInsightReceipt(GameTestHelper helper) {
      fixture(calls -> {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var row = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         player.getInventory().setItem(0, new ItemStack(Items.EMERALD));
         player.getInventory().setItem(1, new ItemStack(Items.EMERALD));
         player.getInventory().setItem(2, new ItemStack(Items.BOOK));
         int balance = GrimoireData.insight(book);
         var result = VillagerInsightMarket.purchase(book, PROFESSION, row.level(), row.slot(), row.token(), Payment.ITEMS, player);
         helper.assertTrue(result.success() && GrimoireData.insight(book) == balance, "Native trade spent Insight");
         helper.assertTrue(player.getInventory().countItem(Items.EMERALD) == 0 && player.getInventory().countItem(Items.BOOK) == 0,
            "Native trade failed to consume both split-stack inputs");
         var reward = player.getInventory().items.stream().filter(s -> s.is(row.result().getItem())).findFirst().orElseThrow();
         helper.assertTrue(ItemStack.matches(reward, row.result()) && !RelicBuybackService.isOrdered(reward),
            "Native reward lost exact NBT or fabricated a paid Insight receipt");
      }); helper.succeed();
   }

   @GameTest(template = "empty")
   public static void missingSecondInputDoesNotPartiallyPay(GameTestHelper helper) {
      fixture(calls -> {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var row = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         player.getInventory().setItem(0, new ItemStack(Items.EMERALD, 10));
         int balance = GrimoireData.insight(book);
         var result = VillagerInsightMarket.purchase(book, PROFESSION, row.level(), row.slot(), row.token(), Payment.ITEMS, player);
         helper.assertTrue(!result.success() && player.getInventory().countItem(Items.EMERALD) == 10
            && GrimoireData.insight(book) == balance, "Missing second input partially charged the player");
         helper.assertTrue(VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0).uses() == 0,
            "Failed payment consumed stock");
      }); helper.succeed();
   }

   @GameTest(template = "empty")
   public static void inputPlanningRespectsOverlappingNbtAndEquippedArmor(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack named = new ItemStack(Items.BOOK);
      named.setHoverName(Component.literal("Required title"));
      player.getInventory().setItem(0, named.copy()); player.getInventory().setItem(1, new ItemStack(Items.BOOK));
      helper.assertTrue(VillagerInsightMarket.takeInputs(player, new ItemStack(Items.BOOK), named, true),
         "Generic first cost consumed the only NBT-specific second input");
      player.getInventory().setItem(36, new ItemStack(Items.IRON_BOOTS));
      helper.assertTrue(!VillagerInsightMarket.takeInputs(player, new ItemStack(Items.IRON_BOOTS), ItemStack.EMPTY, true),
         "Native checkout removed equipped armor"); helper.succeed();
   }

   @GameTest(template = "empty")
   public static void singletonTierWaitsForRestockAndPreservesResult(GameTestHelper helper) {
      var original = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var pools = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
      AtomicInteger calls = new AtomicInteger();
      pools.put(5, new VillagerTrades.ItemListing[]{(entity, random) -> {
         calls.incrementAndGet(); return new MerchantOffer(new ItemStack(Items.EMERALD, 20), new ItemStack(Items.NAME_TAG), 1, 30, 0.05F);
      }});
      VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, pools);
      try {
         var player = helper.makeMockPlayer(); ItemStack book = book();
         var row = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         var bought = VillagerInsightMarket.purchase(book, PROFESSION, 5, 0, row.token(), Payment.INSIGHT, player);
         helper.assertTrue(bought.success() && !bought.replaced(), "Single-outcome tier invented a different item");
         var sold = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         helper.assertTrue(!sold.inStock(), "Single-outcome tier immediately refilled infinite stock");
         CompoundTag state = GrimoireData.root(book).getCompound(VillagerInsightMarket.STATE).getCompound(PROFESSION.toString());
         state.putLong("Cycle", -1L); int count = calls.get();
         var fresh = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
         helper.assertTrue(fresh.inStock() && calls.get() == count && ItemStack.matches(fresh.result(), row.result()),
            "Restock regenerated a stateful factory instead of retaining its result");
         helper.assertTrue(fresh.demand() == 1 && !fresh.token().equals(sold.token()), "Restock lost demand or failed to invalidate old quotes");
      } finally { VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, original); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void bookActivityDoesNotChangeNormalVillagerOffers(GameTestHelper helper) {
      var npc = new Villager(net.minecraft.world.entity.EntityType.VILLAGER, helper.getLevel());
      npc.setVillagerData(npc.getVillagerData().setProfession(VillagerProfession.LIBRARIAN));
      CompoundTag originalNpc = npc.getOffers().createTag();
      var registered = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var player = helper.makeMockPlayer(); ItemStack book = book();
      var offers = VillagerInsightMarket.snapshot(book, PROFESSION, player);
      helper.assertTrue(!offers.isEmpty(), "Real registered librarian pools yielded no offers");
      var first = offers.get(0);
      VillagerInsightMarket.purchase(book, PROFESSION, first.level(), first.slot(), first.token(), Payment.INSIGHT, player);
      helper.assertTrue(originalNpc.equals(npc.getOffers().createTag())
         && registered == VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN), "Book activity changed NPC stock or global pools");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void tradePacketsPreserveNativeCostsAndExactVariant(GameTestHelper helper) {
      fixture(calls -> {
         var player = helper.makeMockPlayer(); ItemStack book = book(); var offers = VillagerInsightMarket.snapshot(book, PROFESSION, player);
         var snapshot = new VillagerMarketSnapshotPacket(GrimoireData.bookId(book), List.of(PROFESSION), PROFESSION, offers);
         FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
         try {
            VillagerMarketSnapshotPacket.encode(snapshot, buffer); var decoded = VillagerMarketSnapshotPacket.decode(buffer);
            helper.assertTrue(decoded.entries().size() == offers.size()
               && ItemStack.matches(decoded.entries().get(0).result(), offers.get(0).result())
               && ItemStack.matches(decoded.entries().get(0).costB(), offers.get(0).costB()), "Snapshot lost NBT or second input");
            buffer.clear(); var row=offers.get(0);
            var purchase = new PurchaseVillagerMarketPacket(snapshot.bookId(), PROFESSION, row.level(), row.slot(), row.token(), Payment.ITEMS);
            PurchaseVillagerMarketPacket.encode(purchase, buffer);
            helper.assertTrue(purchase.equals(PurchaseVillagerMarketPacket.decode(buffer)), "Purchase packet lost explicit payment mode/token");
         } finally { buffer.release(); }
      }); helper.succeed();
   }
}
