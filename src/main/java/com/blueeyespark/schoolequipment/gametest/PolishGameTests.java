package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireValidation;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService.SaleStatus;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import com.blueeyespark.schoolequipment.network.SellGrimoireRelicPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PolishGameTests {
   private static final ResourceLocation PROFESSION = new ResourceLocation("minecraft", "librarian");
   private PolishGameTests() {}

   private static ItemStack book(int insight) {
      ItemStack book = new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(book, UUID.randomUUID()); GrimoireData.setInsight(book, insight); return book;
   }

   private static RelicBuybackService.Sale sell(Player player, ItemStack book, int slot, int price) {
      ItemStack stack = player.getInventory().getItem(slot);
      return RelicBuybackService.sell(player, book, slot, BuiltInRegistries.ITEM.getKey(stack.getItem()),
         RelicBuybackService.fingerprint(stack), price);
   }

   @GameTest(template = "empty")
   public static void buybackKeepsItemWhenFullPayoutWillNotFit(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(Integer.MAX_VALUE - 1);
      ItemStack gear = new ItemStack(Items.IRON_SWORD); RelicBuybackService.markPurchase(gear, 100, "test");
      player.getInventory().setItem(0, gear);
      var sale = sell(player, book, 0, 50);
      helper.assertTrue(sale.status() == SaleStatus.INSIGHT_FULL && gear.getCount() == 1
         && GrimoireData.insight(book) == Integer.MAX_VALUE - 1, "Full balance partially consumed an item or payout");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void buybackCreditsExactlyOneItemAndRejectsStackReplay(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(0);
      ItemStack arrows = new ItemStack(Items.ARROW, 16); RelicBuybackService.markPurchase(arrows, 320, "test");
      player.getInventory().setItem(0, arrows); String fingerprint = RelicBuybackService.fingerprint(arrows);
      var sale = RelicBuybackService.sell(player, book, 0, new ResourceLocation("minecraft", "arrow"), fingerprint, 10);
      helper.assertTrue(sale.success() && arrows.getCount() == 15 && GrimoireData.insight(book) == 10,
         "One-item sale did not credit its exact per-item refund");
      helper.assertTrue(RelicBuybackService.sell(player, book, 0, new ResourceLocation("minecraft", "arrow"), fingerprint, 10)
         .status() == SaleStatus.ITEM_CHANGED && arrows.getCount() == 15 && GrimoireData.insight(book) == 10,
         "Replayed pre-sale stack fingerprint sold another item");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void changedBuybackQuoteKeepsItemAndBalance(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(15);
      ItemStack gear = new ItemStack(Items.IRON_SWORD); RelicBuybackService.markPurchase(gear, 100, "test");
      player.getInventory().setItem(0, gear);
      helper.assertTrue(sell(player, book, 0, 49).status() == SaleStatus.PRICE_CHANGED
         && gear.getCount() == 1 && GrimoireData.insight(book) == 15, "Sale accepted a price the player did not confirm");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void equippedArmorIsProtectedInCatalogAndServerSale(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(0);
      ItemStack armor = new ItemStack(Items.IRON_CHESTPLATE); player.getInventory().setItem(38, armor);
      helper.assertTrue(RelicBuybackService.entries(player).stream().noneMatch(e -> e.inventorySlot() == 38),
         "Buyback offered equipped armor");
      helper.assertTrue(sell(player, book, 38, RelicBuybackService.quote(armor)).status() == SaleStatus.PROTECTED_SLOT
         && armor.getCount() == 1, "Direct packet could bypass worn-armor protection");
      player.getInventory().setItem(38, ItemStack.EMPTY); player.getInventory().setItem(0, armor);
      helper.assertTrue(sell(player, book, 0, RelicBuybackService.quote(armor)).success(), "Unequipped vanilla armor cannot be sold");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void largeRefundMathDoesNotOverflow(GameTestHelper helper) {
      ItemStack wings = new ItemStack(Items.ELYTRA); RelicBuybackService.markPurchase(wings, Integer.MAX_VALUE, "test");
      wings.setDamageValue(wings.getMaxDamage() / 2);
      long original = Integer.MAX_VALUE / 2L;
      int expected = (int)(original * (wings.getMaxDamage() - wings.getDamageValue()) / wings.getMaxDamage());
      helper.assertTrue(RelicBuybackService.quote(wings) == expected, "Durability multiplication overflowed a large valid receipt");
      ItemStack reward = new ItemStack(Items.ARROW);
      RelicBuybackService.markCommission(List.of(reward), Integer.MAX_VALUE, PROFESSION);
      helper.assertTrue(RelicBuybackService.quote(reward) == Integer.MAX_VALUE / 2, "Commission refund multiplication overflowed");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void freeCommissionDoesNotCreateInsightRefund(GameTestHelper helper) {
      ItemStack reward = new ItemStack(Items.ARROW);
      RelicBuybackService.markCommission(List.of(reward), 0, PROFESSION);
      helper.assertTrue(RelicBuybackService.quote(reward) == 0, "A free commission created a minimum-one Insight receipt");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void unavailableMarketTierRecoversAtRestockNotEverySnapshot(GameTestHelper helper) {
      var original = VillagerTrades.TRADES.get(VillagerProfession.LIBRARIAN);
      var pools = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
      AtomicBoolean available = new AtomicBoolean(); AtomicInteger calls = new AtomicInteger();
      pools.put(1, new VillagerTrades.ItemListing[]{(entity, random) -> {
         calls.incrementAndGet(); return available.get()
            ? new MerchantOffer(new ItemStack(Items.EMERALD), new ItemStack(Items.STONE), 12, 1, 0F) : null;
      }});
      VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, pools);
      try {
         var player = helper.makeMockPlayer(); ItemStack book = book(1000);
         helper.assertTrue(VillagerInsightMarket.snapshot(book, PROFESSION, player).isEmpty(), "Unavailable listing was invented");
         int firstCalls = calls.get(); available.set(true);
         helper.assertTrue(VillagerInsightMarket.snapshot(book, PROFESSION, player).isEmpty() && calls.get() == firstCalls,
            "Snapshot re-ran an unavailable/stateful factory before restock");
         GrimoireData.root(book).getCompound(VillagerInsightMarket.STATE).getCompound(PROFESSION.toString()).putLong("Cycle", -1L);
         helper.assertTrue(VillagerInsightMarket.snapshot(book, PROFESSION, player).size() == 1 && calls.get() == firstCalls + 1,
            "Market tier remained empty forever after its provider recovered");
      } finally { VillagerTrades.TRADES.put(VillagerProfession.LIBRARIAN, original); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void malformedMarketRowsCannotCrashSnapshotOrCharge(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(10000);
      var first = VillagerInsightMarket.snapshot(book, PROFESSION, player).get(0);
      CompoundTag state = GrimoireData.root(book).getCompound(VillagerInsightMarket.STATE).getCompound(PROFESSION.toString());
      var rows = state.getList("Rows", Tag.TAG_COMPOUND); CompoundTag broken = rows.getCompound(0);
      int tier = broken.getInt("Level"), slot = broken.getInt("Slot"); broken.remove("Token");
      var surviving = VillagerInsightMarket.snapshot(book, PROFESSION, player);
      helper.assertTrue(surviving.stream().noneMatch(e -> e.level() == tier && e.slot() == slot), "Corrupt row remained purchasable");
      helper.assertTrue(!VillagerInsightMarket.purchase(book, PROFESSION, first.level(), first.slot(), first.token(),
         VillagerInsightMarket.Payment.INSIGHT, player).success() && GrimoireData.insight(book) == 10000,
         "Malformed/stale offer consumed Insight");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void marketRestockBoundsOverflowingDemand(GameTestHelper helper) {
      var player = helper.makeMockPlayer(); ItemStack book = book(10000);
      VillagerInsightMarket.snapshot(book, PROFESSION, player);
      CompoundTag state = GrimoireData.root(book).getCompound(VillagerInsightMarket.STATE).getCompound(PROFESSION.toString());
      CompoundTag row = state.getList("Rows", Tag.TAG_COMPOUND).getCompound(0), offer = row.getCompound("Offer");
      int tier = row.getInt("Level"), slot = row.getInt("Slot");
      offer.putInt("demand", Integer.MAX_VALUE); offer.putInt("uses", offer.getInt("maxUses")); state.putLong("Cycle", -1L);
      var fresh = VillagerInsightMarket.snapshot(book, PROFESSION, player).stream()
         .filter(e -> e.level() == tier && e.slot() == slot).findFirst().orElseThrow();
      helper.assertTrue(fresh.demand() == 1000000 && fresh.uses() == 0 && fresh.insightCost() >= 0,
         "A large demand counter overflowed or prevented restocking");
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void marketPolicyReportsTyposAndDisablesInvalidValuations(GameTestHelper helper) {
      var values = ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.get(); var nativeOnly = ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.get();
      try {
         ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.set(List.of("minecraft:emerald=-1", "minecraft:emerald=64", "bad value"));
         ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.set(List.of("bad id"));
         helper.assertTrue(GrimoireValidation.checkMarketPolicy().size() >= 4, "Policy diagnostics ignored invalid/duplicate entries");
         var offer = new MerchantOffer(new ItemStack(Items.EMERALD), new ItemStack(Items.STONE), 12, 1, 0F);
         helper.assertTrue(VillagerInsightMarket.price(offer, 1) == 0, "Invalid explicit currency valuation became cheap Insight stock");
         ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.set(values); ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.set(List.of(" minecraft:stone "));
         helper.assertTrue(VillagerInsightMarket.price(offer, 1) == 0, "Whitespace disabled a pack's native-only safeguard");
      } finally { ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.set(values); ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.set(nativeOnly); }
      helper.succeed();
   }

   @GameTest(template = "empty")
   public static void buybackPacketPreservesConfirmedPrice(GameTestHelper helper) {
      var packet = new SellGrimoireRelicPacket(UUID.randomUUID(), 0, new ResourceLocation("minecraft", "arrow"), "a".repeat(64), 123);
      FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try {
         SellGrimoireRelicPacket.encode(packet, buffer);
         helper.assertTrue(packet.equals(SellGrimoireRelicPacket.decode(buffer)), "Sale packet lost exact price or stack identity");
      } finally { buffer.release(); }
      helper.assertTrue(VillagerInsightMarket.ticksUntilRestock(11999L) == 1
         && VillagerInsightMarket.ticksUntilRestock(12000L) == 12000, "Restock countdown disagrees with cycle boundaries");
      helper.succeed();
   }
}
