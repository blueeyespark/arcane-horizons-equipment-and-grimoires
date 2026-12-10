package com.blueeyespark.schoolequipment.grimoire;

import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Shared, server-thread checkout contract for the Research Exchange. */
public final class GrimoireShopTransactions {
   public static final UUID NO_TOKEN = new UUID(0L, 0L);
   private static final String TOKEN = "ShopCheckoutToken";
   private GrimoireShopTransactions() {}

   /** Read-only on either side: clients never invent checkout identities. */
   public static UUID token(ItemStack book) {
      if (!book.hasTag() || !book.getTag().contains(GrimoireData.ROOT, Tag.TAG_COMPOUND)) return NO_TOKEN;
      var root = book.getTag().getCompound(GrimoireData.ROOT);
      return root.hasUUID(TOKEN) ? root.getUUID(TOKEN) : NO_TOKEN;
   }

   public static UUID ensureToken(ItemStack book) {
      if (NO_TOKEN.equals(token(book))) rotateToken(book);
      return token(book);
   }

   public static void rotateToken(ItemStack book) { GrimoireData.root(book).putUUID(TOKEN, UUID.randomUUID()); }

   /** Empty string means ready. Check again immediately before committing on the server thread. */
   public static String rejection(ItemStack book, UUID expectedToken, int expectedPrice, int actualPrice) {
      if (!BookFinancialState.supported(book)) return "This Master Grimoire has unsupported or malformed financial data. Nothing was charged or changed.";
      if (NO_TOKEN.equals(expectedToken) || !token(book).equals(expectedToken))
         return "That checkout is stale. Review the refreshed shop; nothing was charged.";
      if (actualPrice < 0 || expectedPrice != actualPrice)
         return "The price changed. Review the server quote; nothing was charged.";
      if (GrimoireData.insight(book) < actualPrice)
         return "Need " + (actualPrice - GrimoireData.insight(book)) + " more Insight.";
      return "";
   }

   public record Result(boolean success, int price, int delivered, String message) {}
   private static Result failed(String message) { return new Result(false, 0, 0, message); }

   public static Result buyRelic(Player player, ItemStack book, ResourceLocation id, UUID expectedToken, int expectedPrice) {
      if (!(player.level() instanceof ServerLevel)) return failed("Checkout is server-only.");
      var optional = GrimoireRelicShop.find(id);
      if (optional.isEmpty()) return failed("That provider item is no longer available.");
      var offer = optional.get(); String rejection = rejection(book, expectedToken, expectedPrice, offer.insightCost());
      if (!rejection.isEmpty()) return failed(rejection);
      ItemStack result,stagedBook;StagedShopDelivery.Plan delivery;
      try {
         result = offer.create();
         if (result.isEmpty()) return failed("That provider cannot currently supply this item.");
         RelicBuybackService.markPurchase(result, offer.insightCost(), "provider_exchange:" + id);
         var prepared=StagedShopDelivery.prepare(player,List.of(result));
         if(prepared.isEmpty())return failed("Not enough main-inventory space. Nothing was charged; make room before ordering.");
         delivery=prepared.get();
         rejection=rejection(book,expectedToken,expectedPrice,offer.insightCost());if(!rejection.isEmpty())return failed(rejection);
         stagedBook=book.copy();
         if(!GrimoireData.spendInsight(stagedBook,offer.insightCost(),"Provider exchange: "+id))return failed("Insufficient Insight.");
         var observation=BookShopJournal.capture(BookShopJournal.Action.CATALOG,id,-offer.insightCost(),List.of(result),player.level().getGameTime(),expectedToken);
         BookShopJournal.append(stagedBook,observation);rotateToken(stagedBook);GrimoireData.touch(stagedBook);
      } catch (RuntimeException | LinkageError failure) { return failed("That provider item could not be prepared safely. Nothing was charged."); }
      book.setTag(stagedBook.getTag());delivery.commit();broadcast(player);
      return new Result(true, offer.insightCost(), 1, "Ordered " + offer.name() + " for " + offer.insightCost() + " Insight.");
   }

   public static Result buyCommission(Player player, ItemStack book, ResourceLocation id, UUID expectedToken, int expectedPrice) {
      if (!(player.level() instanceof ServerLevel)) return failed("Checkout is server-only.");
      var optional = GrimoireCommissionShop.find(id);
      if (optional.isEmpty()) return failed("That commission is no longer available.");
      var offer = optional.get(); String rejection = rejection(book, expectedToken, expectedPrice, offer.cost());
      if (!rejection.isEmpty()) return failed(rejection);
      List<ItemStack> rewards;ItemStack stagedBook;StagedShopDelivery.Plan delivery;
      try {
         rewards = GrimoireCommissionShop.fulfill(offer, player.level().registryAccess(), player.getRandom());
         if (rewards.isEmpty()) return failed("This provider cannot fulfill the complete promised kit. Nothing was charged.");
         RelicBuybackService.markCommission(rewards, offer.cost(), id);
         var prepared=StagedShopDelivery.prepare(player,rewards);
         if(prepared.isEmpty())return failed("Not enough main-inventory space. Nothing was charged; make room before ordering.");
         delivery=prepared.get();
         rejection=rejection(book,expectedToken,expectedPrice,offer.cost());if(!rejection.isEmpty())return failed(rejection);
         stagedBook=book.copy();
         if(!GrimoireData.spendInsight(stagedBook,offer.cost(),"Provider commission: "+id))return failed("Insufficient Insight.");
         var observation=BookShopJournal.capture(BookShopJournal.Action.COMMISSION,id,-offer.cost(),rewards,player.level().getGameTime(),expectedToken);
         BookShopJournal.append(stagedBook,observation);rotateToken(stagedBook);GrimoireData.touch(stagedBook);
      } catch (RuntimeException | LinkageError failure) { return failed("This commission could not be prepared safely. Nothing was charged."); }
      book.setTag(stagedBook.getTag());delivery.commit();broadcast(player);int count = rewards.size();
      return new Result(true, offer.cost(), count, "Commission delivered: " + count + " items for " + offer.cost() + " Insight.");
   }

   private static void broadcast(Player player) {try{player.containerMenu.broadcastChanges();}catch(RuntimeException|LinkageError ignored){}}
}
