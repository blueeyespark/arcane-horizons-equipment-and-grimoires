package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem;
import com.blueeyespark.schoolequipment.research.BookMarketReputation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;

/** Book-owned offers. Never mutates a real villager or Forge's registered trade arrays. */
public final class VillagerInsightMarket {
   public static final ResourceLocation WANDERING_TRADER = new ResourceLocation("minecraft", "wandering_trader");
   public static final String STATE = "VillagerBookMarketV2";
   private static final int MAX_FACTORY_ATTEMPTS = 64;
   private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
   private static final java.util.Set<String> WARNED_FACTORIES = new java.util.HashSet<>();
   private VillagerInsightMarket() {}

   /** Slot and token, not result name or sorting position, identify a purchase. */
   public record Entry(ResourceLocation profession, int level, int slot, UUID token,
                       ItemStack result, ItemStack costA, ItemStack costB, int insightCost,
                       int maxUses, int uses, int villagerXp, int demand) {
      public boolean inStock() { return uses < maxUses; }
      public String key() { return profession + ":" + level + ":" + slot + ":" + token; }
   }

   public static List<ResourceLocation> professions() {
      var normal = BuiltInRegistries.VILLAGER_PROFESSION.stream().filter(VillagerTrades.TRADES::containsKey)
         .map(BuiltInRegistries.VILLAGER_PROFESSION::getKey);
      return Stream.concat(normal, VillagerTrades.WANDERING_TRADER_TRADES.isEmpty()
            ? Stream.empty() : Stream.of(WANDERING_TRADER))
         .distinct().sorted(Comparator.comparing(ResourceLocation::toString)).toList();
   }

   private static VillagerTrades.ItemListing[] pool(ResourceLocation profession, int level) {
      if (level < 1 || level > (WANDERING_TRADER.equals(profession) ? 2 : 5)) return new VillagerTrades.ItemListing[0];
      if (!WANDERING_TRADER.equals(profession) && !BuiltInRegistries.VILLAGER_PROFESSION.containsKey(profession))
         return new VillagerTrades.ItemListing[0];
      var pools = WANDERING_TRADER.equals(profession) ? VillagerTrades.WANDERING_TRADER_TRADES
         : VillagerTrades.TRADES.get(BuiltInRegistries.VILLAGER_PROFESSION.get(profession));
      if (pools == null || pools.get(level) == null) return new VillagerTrades.ItemListing[0];
      return pools.get(level);
   }

   /** Only a server may initialize/restock offers; client rendering never invokes factories. */
   public static List<Entry> snapshot(ItemStack book, ResourceLocation profession, Player player) {
      if (!(player.level() instanceof ServerLevel) || !professions().contains(profession)) return List.of();
      CompoundTag state = state(book, profession, player);
      List<Entry> entries = new ArrayList<>();
      int discount=reputationDiscount(player);
      for (Tag tag : state.getList("Rows", Tag.TAG_COMPOUND)) entries.add(entry(profession, (CompoundTag) tag,Math.max(0,discount)));
      return List.copyOf(entries);
   }

   private static CompoundTag state(ItemStack book, ResourceLocation profession, Player player) {
      CompoundTag root = GrimoireData.root(book), market = root.getCompound(STATE);
      CompoundTag state = market.getCompound(profession.toString());
      long cycle = Math.max(0L, player.level().getGameTime()) / 12000L;
      boolean initialized = state.contains("Rows", Tag.TAG_LIST);
      ListTag rows = state.getList("Rows", Tag.TAG_COMPOUND);
      boolean changed = false;
      java.util.Set<String> seen = new java.util.HashSet<>();
      // Invalid/stale optional items must not crash snapshots or keep a broken checkout alive.
      for (int i = rows.size()-1; i >= 0; i--) {
         CompoundTag row = rows.getCompound(i);
         int tier = row.getInt("Level"), slot = row.getInt("Slot");
         int tierLimit = WANDERING_TRADER.equals(profession) ? 2 : 5;
         int slotLimit = WANDERING_TRADER.equals(profession) && tier == 1 ? 5 : WANDERING_TRADER.equals(profession) ? 1 : 2;
         boolean keep = tier >= 1 && tier <= tierLimit && slot >= 0 && slot < slotLimit
            && row.hasUUID("Token") && row.contains("Offer", Tag.TAG_COMPOUND)
            && row.contains("Insight", Tag.TAG_INT) && row.getInt("Insight") >= 0 && row.getInt("Insight") <= 1000000;
         if (keep) try { keep = valid(new MerchantOffer(row.getCompound("Offer"))); }
         catch (RuntimeException | LinkageError invalidOffer) { keep = false; }
         if (!keep || !seen.add(tier+":"+slot)) { rows.remove(i); changed = true; }
         else if(!row.hasUUID("ReputationToken")||row.getUUID("ReputationToken").equals(new UUID(0,0))){row.putUUID("ReputationToken",UUID.randomUUID());changed=true;}
      }
      if (!initialized || state.getLong("Cycle") != cycle) {
         // Book schedule, not workstation AI. Only restocks may retry unavailable factories.
         for (int i = rows.size()-1; i >= 0; i--) {
            CompoundTag row = rows.getCompound(i);
            try {
               MerchantOffer offer = new MerchantOffer(row.getCompound("Offer"));
               long demand = (long)offer.getDemand() + 2L * offer.getUses() - offer.getMaxUses();
               CompoundTag refreshed = offer.createTag();
               refreshed.putInt("demand", (int)Math.max(-1000000L, Math.min(1000000L, demand)));
               offer = new MerchantOffer(refreshed); offer.resetUses(); store(row, offer);
            } catch (RuntimeException | LinkageError invalidProvider) { rows.remove(i); }
         }
         fillMissingRows(rows, profession, player);
         state.putLong("Cycle", cycle); changed = true;
      }
      if (changed) {
         state.put("Rows", rows); market.put(profession.toString(), state); root.put(STATE, market);
         GrimoireData.touch(book);
      }
      return state;
   }

   private static void fillMissingRows(ListTag rows, ResourceLocation profession, Player player) {
      for (int level = 1; level <= (WANDERING_TRADER.equals(profession) ? 2 : 5); level++) {
         int slots = Math.min(pool(profession, level).length,
            WANDERING_TRADER.equals(profession) ? (level == 1 ? 5 : 1) : 2);
         for (int slot = 0; slot < slots; slot++) {
            boolean occupied = false;
            for (Tag tag : rows) {
               CompoundTag other = (CompoundTag)tag;
               if (other.getInt("Level") == level && other.getInt("Slot") == slot) occupied = true;
            }
            if (occupied) continue;
            CompoundTag row = new CompoundTag(); row.putInt("Level", level); row.putInt("Slot", slot);
            if (replace(row, rows, profession, player)) rows.add(row);
         }
      }
   }

   public static long ticksUntilRestock(long gameTime) { return 12000L - Math.floorMod(gameTime, 12000L); }

   private static Entity factoryContext(Player player, ResourceLocation profession, int level) {
      ServerLevel world = (ServerLevel) player.level();
      // Unspawned and unticked: no existing NPC, gossip, stock or workstation is touched.
      if (WANDERING_TRADER.equals(profession)) {
         var trader = new WanderingTrader(EntityType.WANDERING_TRADER, world);
         trader.setPos(player.getX(), player.getY(), player.getZ()); return trader;
      }
      var villager = new Villager(EntityType.VILLAGER, world);
      villager.setPos(player.getX(), player.getY(), player.getZ());
      villager.setVillagerData(villager.getVillagerData().setProfession(BuiltInRegistries.VILLAGER_PROFESSION.get(profession))
         .setLevel(level).setType(VillagerType.byBiome(world.getBiome(player.blockPosition()))));
      return villager;
   }

   /** Replace only this row, preferring a different factory from the exact same tier. */
   private static boolean replace(CompoundTag row, ListTag rows, ResourceLocation profession, Player player) {
      int level = row.getInt("Level"), oldFactory = row.contains("Factory") ? row.getInt("Factory") : -1;
      var listings = pool(profession, level);
      List<Integer> candidates = new ArrayList<>();
      for (int i = 0; i < listings.length; i++) if (i != oldFactory) candidates.add(i);
      Collections.shuffle(candidates);
      if (oldFactory >= 0 && oldFactory < listings.length) candidates.add(oldFactory);
      if (candidates.isEmpty()) return false;
      Entity context;
      try { context = factoryContext(player, profession, level); }
      catch (RuntimeException | LinkageError incompatibleContext) { return false; }
      MerchantOffer previous = row.contains("Offer", Tag.TAG_COMPOUND) ? new MerchantOffer(row.getCompound("Offer")) : null;
      int attempts = 0;
      for (int index : candidates) {
         if (++attempts > MAX_FACTORY_ATTEMPTS) break;
         boolean occupiedFactory = false;
         for (Tag tag : rows) {
            CompoundTag other = (CompoundTag) tag;
            if (other != row && other.getInt("Level") == level && other.getInt("Factory") == index) occupiedFactory = true;
         }
         if (occupiedFactory) continue;
         try {
            MerchantOffer offer = listings[index].getOffer(context, RandomSource.create());
            if (!valid(offer) || previous != null && sameTransaction(previous, offer)) continue;
            boolean duplicate = false;
            for (Tag tag : rows) {
               CompoundTag other = (CompoundTag) tag;
               if (other != row && other.getInt("Level") == level
                     && sameTransaction(new MerchantOffer(other.getCompound("Offer")), offer)) duplicate = true;
            }
            if (duplicate) continue;
            store(row, offer); row.putInt("Factory", index); return true;
         } catch (RuntimeException | LinkageError incompatibleFactory) {
            String key = profession + ":" + level + ":" + listings[index].getClass().getName();
            if (WARNED_FACTORIES.size() < 256 && WARNED_FACTORIES.add(key))
               LOGGER.warn("Book market skipped optional trade factory {}: {}", key, incompatibleFactory.toString());
         }
      }
      return false; // Single-outcome tiers stay sold out rather than borrow another tier.
   }

   private static boolean valid(MerchantOffer offer) {
      if (offer == null || offer.getResult().isEmpty() || offer.getCostA().isEmpty()
            || offer.getMaxUses() <= 0 || offer.getUses() < 0) return false;
      for (ItemStack stack : List.of(offer.getResult(), offer.getCostA(), offer.getCostB())) {
         if (!stack.isEmpty() && (stack.getCount() > stack.getMaxStackSize()
               || GrimoireRelicShop.isForbiddenMasterBook(stack.getItem(), BuiltInRegistries.ITEM.getKey(stack.getItem())))) return false;
      }
      return true;
   }

   private static boolean sameTransaction(MerchantOffer a, MerchantOffer b) {
      return ItemStack.matches(a.getBaseCostA(), b.getBaseCostA()) && ItemStack.matches(a.getCostB(), b.getCostB())
         && ItemStack.matches(a.getResult(), b.getResult());
   }

   private static void store(CompoundTag row, MerchantOffer offer) {
      int quote = price(offer, row.getInt("Level"));
      CompoundTag serialized = offer.createTag();
      row.put("Offer", serialized); row.putUUID("Token", UUID.randomUUID()); row.putUUID("ReputationToken",UUID.randomUUID()); row.putInt("Insight", quote);
   }

   private static Entry entry(ResourceLocation profession, CompoundTag row) {
      return entry(profession,row,0);
   }

   private static Entry entry(ResourceLocation profession, CompoundTag row,int discount) {
      MerchantOffer offer = new MerchantOffer(row.getCompound("Offer"));
      return new Entry(profession, row.getInt("Level"), row.getInt("Slot"), row.getUUID("Token"),
         offer.getResult().copy(), offer.getCostA().copy(), offer.getCostB().copy(), nativeOnly(offer) ? 0 : discountedPrice(offer,row.getInt("Insight"),discount),
         offer.getMaxUses(), offer.getUses(), offer.getXp(), offer.getDemand());
   }

   /** Reputation is optional for native barter; an unsupported ledger cannot authorize an Insight price. */
   private static int reputationDiscount(Player player){
      if(!(player.level() instanceof ServerLevel level))return -1;
      try{var reputation=BookMarketReputation.get(level).view(player.getUUID(),player.level().getGameTime());return reputation.readOnly()?-1:reputation.discountPercent();}
      catch(RuntimeException|LinkageError unavailable){return -1;}
   }

   /** Preserve the existing salvage floor as well as zero/native-only policy after applying a discount. */
   public static int discountedPrice(MerchantOffer offer,int base,int discount){
      return discountedPrice(offer,base,discount,RelicBuybackService::quote);
   }

   /** Inject only the provider callback so isolated tests do not mutate frozen item registries. */
   public static int discountedPrice(MerchantOffer offer,int base,int discount,java.util.function.ToIntFunction<ItemStack> salvageQuote){
      java.util.Objects.requireNonNull(salvageQuote);
      if(base<=0||discount==0)return Math.max(0,base);
      int discounted=BookMarketReputation.discount(base,discount);
      long floor;
      try{floor=(long)salvageQuote.applyAsInt(offer.getResult())*offer.getResult().getCount()*2L+1L;}
      catch(RuntimeException|LinkageError unsafeProvider){return base;} // Cannot verify a safe reduction; preserve the original quote and native barter.
      return (int)Math.min(base,Math.max((long)discounted,floor));
   }

   public enum Payment { ITEMS, INSIGHT }
   public record Purchase(boolean success, boolean replaced, String message) {}

   /** Validation/payment commit run on the server thread against one persisted row. */
   public static Purchase purchase(ItemStack book, ResourceLocation profession, int level, int slot, UUID token,
                                   Payment payment, Player player) {
      return purchase(book,profession,level,slot,token,payment,player,-1);
   }

   /** A wire caller supplies the exact painted Insight quote; -1 is reserved for trusted server callers. */
   public static Purchase purchase(ItemStack book, ResourceLocation profession, int level, int slot, UUID token,
                                   Payment payment, Player player,int quotedInsight) {
      if (!(player.level() instanceof ServerLevel) || !professions().contains(profession)
            || payment == null || level < 1 || level > 5 || slot < 0 || slot > 4||quotedInsight < -1||quotedInsight>1000000)
         return new Purchase(false, false, "Invalid market request.");
      CompoundTag state = state(book, profession, player);
      ListTag rows = state.getList("Rows", Tag.TAG_COMPOUND);
      for (Tag tag : rows) {
         CompoundTag row = (CompoundTag) tag;
         if (row.getInt("Level") != level || row.getInt("Slot") != slot) continue;
         if (!row.getUUID("Token").equals(token)) break;
         MerchantOffer offer = new MerchantOffer(row.getCompound("Offer"));
         if (!valid(offer) || offer.isOutOfStock()) return new Purchase(false, false, "That row is sold out until restock.");
         int discount=reputationDiscount(player);
         if(payment==Payment.INSIGHT&&discount<0)return new Purchase(false,false,"Market reputation is unavailable; no Insight was charged. Original-item trades remain available.");
         int price = discountedPrice(offer,row.getInt("Insight"),Math.max(0,discount));
         if(payment==Payment.INSIGHT&&quotedInsight>=0&&quotedInsight!=price)return new Purchase(false,false,"That Insight quote changed; review the current server offers. Nothing was charged.");
         // Capture original terms before receipts/use counts/replacement change the output.
         var journalEntry=BookTradeJournal.capture(entry(profession,row,Math.max(0,discount)),payment,player.level().getGameTime());
         UUID reputationToken=row.getUUID("ReputationToken");
         if (payment == Payment.INSIGHT) {
            if (price <= 0 || nativeOnly(offer)) return new Purchase(false, false, "This offer requires native items.");
            if (!GrimoireData.spendInsight(book, price, "Villager Market: " + profession + " level " + level))
               return new Purchase(false, false, "Not enough Insight; no items were taken.");
         } else if (!takeInputs(player, offer.getCostA(), offer.getCostB(), true)) {
            return new Purchase(false, false, "Missing original inputs; no Insight or items were taken.");
         }
         ItemStack result = offer.getResult().copy();
         // Native purchases must not fabricate an Insight spending/refund receipt.
         if (payment == Payment.INSIGHT) RelicBuybackService.markPurchase(result, price, "villager_market:" + profession);
         offer.increaseUses(); row.put("Offer", offer.createTag());
         boolean replaced = offer.isOutOfStock() && replace(row, rows, profession, player);
         if (!replaced) row.putUUID("Token", UUID.randomUUID()); // Reject replays even before sellout.
         GrimoireData.touch(book);
         if (!player.getInventory().add(result)) player.drop(result, false);
         BookTradeJournal.append(book,journalEntry); // Best-effort evidence only; never gates or repeats payment.
         player.getInventory().setChanged(); player.containerMenu.broadcastChanges();
         try{BookMarketReputation.get((ServerLevel)player.level()).recordPurchase(player.getUUID(),reputationToken,player.level().getGameTime());}
         catch(RuntimeException|LinkageError unavailable){LOGGER.warn("Completed book trade could not record optional reputation: {}",unavailable.toString());}
         return new Purchase(true, replaced, "Trade completed using " + (payment == Payment.ITEMS ? "original items" : price + " Insight")
            + (replaced ? "; same-level replacement ready." : offer.isOutOfStock() ? "; row sold out until restock." : "."));
      }
      return new Purchase(false, false, "That offer changed; review the current server offers.");
   }

   /** Plan both costs before touching inventory, including overlapping NBT predicates. */
   public static boolean takeInputs(Player player, ItemStack a, ItemStack b, boolean commit) {
      if(commit && player.level().isClientSide)return false;
      var plan=BarterInputs.plan(player,a,b);
      if(!plan.ready())return false;
      if(commit)for(var use:plan.uses())player.getInventory().getItem(use.slot()).shrink(use.count());
      return true;
   }

   /** Whole-transaction Insight alternative, not an additional material surcharge. */
   public static int price(MerchantOffer offer, int level) {
      if (nativeOnly(offer)) return 0;
      long input = value(offer.getCostA()) + value(offer.getCostB()), output = value(offer.getResult());
      long refundFloor = (long)RelicBuybackService.quote(offer.getResult()) * offer.getResult().getCount() * 2 + 1;
      long quote = Math.max(25L, Math.max(refundFloor, Math.max(input, output) + 8L));
      return quote > 1000000L ? 0 : (int)quote;
   }

   private static boolean nativeOnly(MerchantOffer offer) {
      for (ItemStack stack : List.of(offer.getCostA(), offer.getCostB(), offer.getResult()))
         if (!stack.isEmpty()) {
            String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (configuredUnitValue(item) < 0 || ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.get()
                  .stream().anyMatch(id -> id.trim().equals(item))) return true;
         }
      return false;
   }

   private static long value(ItemStack stack) {
      if (stack.isEmpty()) return 0;
      String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(); long unit = configuredUnitValue(id);
      if (unit < 0) return -1;
      if (stack.getItem() instanceof ArcaneInsightCrystalItem crystal) unit = Math.max(unit, crystal.insightValue());
      unit += EnchantmentHelper.getEnchantments(stack).values().stream().mapToLong(n -> 12L * n).sum();
      return Math.min(1000001L, unit) * stack.getCount();
   }

   /** Malformed explicit valuations disable Insight, never silently become cheap goods. */
   private static long configuredUnitValue(String id) {
      long unit = 8;
      for (String setting : ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.get()) {
         String[] pair = setting.split("=", 2);
         if (pair[0].trim().equals(id)) {
            if (pair.length != 2) return -1;
            try {
               long amount = Long.parseLong(pair[1].trim());
               if (amount < 1 || amount > 1000000) return -1;
               unit = amount;
            } catch (NumberFormatException invalid) { return -1; }
         }
      }
      return unit;
   }
}
