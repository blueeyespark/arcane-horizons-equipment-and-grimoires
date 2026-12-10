package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Server-verifiable exchange returns, equipment salvage and ordinary item buyback. */
public final class RelicBuybackService {
   public static final String ROOT = "ArcaneHorizonsExchangeOrder";
   private static final int PURCHASE_REFUND_PERCENT = 50;
   private static final int SALVAGE_PERCENT = 10;
   private static final int SALVAGE_CAP = 300;
   public static final int SLOT_UPGRADE_SALVAGE = 60;
   private RelicBuybackService() {}

   public record Entry(int inventorySlot, ItemStack stack, int value, boolean ordered) {}
   public enum SaleStatus { SUCCESS, SERVER_ONLY, INVALID_BOOK, PROTECTED_SLOT, ITEM_CHANGED, PRICE_CHANGED, INELIGIBLE, INSIGHT_FULL }
   public record Sale(SaleStatus status, int value, ResourceLocation item, String name, boolean ordered) {
      public boolean success() { return status == SaleStatus.SUCCESS; }
   }

   /** The same safety rule is used by the catalog and by the server transaction. */
   public static boolean sellableSlot(Player player, int slot) {
      return slot >= 0 && slot < player.getInventory().getContainerSize() && (slot < 36 || slot == 40);
   }

   public static Sale sell(Player player, ItemStack master, int slot, ResourceLocation expectedItem,
                           String expectedFingerprint, int expectedPrice) {
      if (player.level().isClientSide) return rejected(SaleStatus.SERVER_ONLY);
      if (!sellableSlot(player, slot)) return rejected(SaleStatus.PROTECTED_SLOT);
      ItemStack stack,stagedBook;Sale sale;
      try {
         if (!BookFinancialState.supported(master)) return rejected(SaleStatus.INVALID_BOOK);
         stack = player.getInventory().getItem(slot);
         if (stack.isEmpty() || !BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(expectedItem)
               || !fingerprint(stack).equals(expectedFingerprint)) return rejected(SaleStatus.ITEM_CHANGED);
         int value = quote(stack);
         if (value <= 0) return rejected(SaleStatus.INELIGIBLE);
         if (value != expectedPrice) return rejected(SaleStatus.PRICE_CHANGED);
         int balance=GrimoireData.insight(master);
         if ((long)balance + value > Integer.MAX_VALUE) return rejected(SaleStatus.INSIGHT_FULL);
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
         String name = stack.getHoverName().getString(); boolean ordered = isOrdered(stack);
         ItemStack sold=stack.copy();sold.setCount(1);
         var observation=BookShopJournal.capture(ordered?BookShopJournal.Action.RETURN:BookShopJournal.Action.SALVAGE,id,value,List.of(sold),player.level().getGameTime(),UUID.randomUUID());
         stagedBook=master.copy();
         if(GrimoireData.addInsight(stagedBook,value,(ordered?"Returned exchange order: ":"Salvaged item: ")+id)!=balance+value
               ||!BookFinancialState.supported(stagedBook))return rejected(SaleStatus.INVALID_BOOK);
         BookShopJournal.append(stagedBook,observation);GrimoireData.touch(stagedBook);
         sale=new Sale(SaleStatus.SUCCESS,value,id,name,ordered);
      }catch(RuntimeException|LinkageError unsafeProvider){return rejected(SaleStatus.INELIGIBLE);}
      // No item/provider inspection remains after committing the staged book credit.
      master.setTag(stagedBook.getTag());
      stack.shrink(1);
      player.getInventory().setChanged();
      try{player.containerMenu.broadcastChanges();}catch(RuntimeException|LinkageError ignored){}
      return sale;
   }

   private static Sale rejected(SaleStatus status) { return new Sale(status, 0, null, "", false); }

   public static void markPurchase(ItemStack stack, int paid, String source) {
      // Buyback consumes ONE item, not the complete result stack. A sixteen-arrow
      // trade must not give sixteen refunds for the price of one transaction.
      int count = Math.max(1, stack.getCount());
      int perItemRefund = (int)Math.max(0L, (long)paid * PURCHASE_REFUND_PERCENT / 100L / count);
      mark(stack, Math.max(0, paid / count), perItemRefund, source, UUID.randomUUID().toString());
   }

   public static void markCommission(List<ItemStack> rewards, int paid, ResourceLocation commission) {
      if (rewards.isEmpty()) return;
      String order = UUID.randomUUID().toString();
      int pool = (int)Math.max(0L, (long)paid * PURCHASE_REFUND_PERCENT / 100L);
      int remaining = pool;
      for (int i = 0; i < rewards.size(); i++) {
         ItemStack stack = rewards.get(i);
         int value = i == rewards.size() - 1 ? remaining
            : pool / rewards.size();
         value = Math.min(remaining, value); remaining -= value;
         int count = Math.max(1, stack.getCount());
         mark(stack, Math.max(0, paid / count), value / count, commission.toString(), order);
      }
   }

   private static void mark(ItemStack stack, int paid, int buyback, String source, String order) {
      CompoundTag tag = new CompoundTag();
      tag.putInt("Paid", Math.max(0, paid)); tag.putInt("Buyback", Math.max(0, buyback));
      tag.putString("Source", source == null ? "provider_exchange" : source); tag.putString("Order", order);
      stack.getOrCreateTag().put(ROOT, tag);
      normalizeStackableReceipt(stack);
   }

   /** Remove only our old transaction identity from fungible receipts. Refund value and
    * every other item tag remain intact; differently valued returns must not merge. */
   public static boolean normalizeStackableReceipt(ItemStack stack) {
      if(stack==null || stack.isEmpty() || !isOrdered(stack))return false;
      try {
         if(stack.getMaxStackSize()<=1)return false;
         var receipt=stack.getTag().getCompound(ROOT);
         if(receipt.contains("Version"))return false; // Current/future receipts are already settled or unknown.
         if(receiptRefund(receipt)<0)return false;
         if(!receipt.getAllKeys().equals(java.util.Set.of("Paid","Buyback","Source","Order"))
            || !receipt.contains("Paid",3) || !receipt.contains("Buyback",3) || !receipt.contains("Source",8) || !receipt.contains("Order",8)
            || receipt.getInt("Paid")<0 || receipt.getInt("Buyback")<0)return false;
         UUID.fromString(receipt.getString("Order"));
         CompoundTag canonical=new CompoundTag();canonical.putInt("Version",2);canonical.putInt("Buyback",receipt.getInt("Buyback"));
         stack.getTag().put(ROOT,canonical);return true;
      }catch(RuntimeException | LinkageError unsupportedItem){return false;}
   }

   /** Owned inventory only; opening the book repairs old purchases without touching save files,
    * moving slots, merging counts or altering native item data. Players can then combine them. */
   public static int normalizeInventoryReceipts(Player player) {
      if(player.level().isClientSide)return 0;
      int changed=0;
      for(int slot=0;slot<player.getInventory().getContainerSize();slot++)
         if(sellableSlot(player,slot) && normalizeStackableReceipt(player.getInventory().getItem(slot)))changed++;
      if(changed>0){player.getInventory().setChanged();player.containerMenu.broadcastChanges();}
      return changed;
   }

   public static List<Entry> entries(Player player) {
      List<Entry> result = new ArrayList<>();
      for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
         try{
            if (!sellableSlot(player, slot)) continue;
            ItemStack stack = player.getInventory().getItem(slot); int value = quote(stack);
            if (value > 0) result.add(new Entry(slot, stack.copy(), value, isOrdered(stack)));
         }catch(RuntimeException|LinkageError unsafeProvider){
            // One unsafe item must not hide unrelated eligible gear. Inspection never sells it.
         }
      }
      return List.copyOf(result);
   }

   public static int quote(ItemStack stack) {
      if (stack == null || stack.isEmpty()) return 0;
      // Native item/capability inspection may initialize tags (e.g. Modonomicon books).
      // Price the exact copy so merely viewing buyback cannot rewrite owned item data.
      return quoteSnapshot(stack.copy());
   }

   private static int quoteSnapshot(ItemStack stack) {
      if (stack == null || stack.isEmpty() || stack.is(ModItems.MASTER_GRIMOIRE.get()) || OrdinaryItemBuyback.excluded(stack)) return 0;
      if (stack.hasTag()&&stack.getTag().contains(ROOT)) {
         if(!stack.getTag().contains(ROOT,CompoundTag.TAG_COMPOUND))return 0;
         int base = receiptRefund(stack.getTag().getCompound(ROOT));
         if (base <= 0) return 0;
         return durabilityAdjusted(stack, base);
      }
      // Crafted, traded and legacy upgrades have no purchase receipt. They still
      // have a conservative salvage value, including after an installed-slot undo.
      if (stack.is(ModItems.ACCESSORY_SLOT_UPGRADE.get())) return SLOT_UPGRADE_SALVAGE;
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      var offer = GrimoireRelicShop.find(id);
      if (offer.isEmpty()) {int equipment=conventionalEquipmentQuote(stack,id);return equipment>0?equipment:OrdinaryItemBuyback.quote(stack);}
      if (offer.get().kind() == GrimoireRelicShop.Kind.SERVICE) return 0;
      // Saved provenance may contain any positive int count. Widen before multiplying
      // and summing (at most 32 entries), then apply the existing bonus cap.
      int provenanceBonus = (int)Math.min(100L, RelicProvenance.read(stack).stream()
         .mapToLong(e -> Math.max(0L, (long)e.appliedCount()) * 20L).sum());
      int base = catalogSalvageBase(offer.get().insightCost(),provenanceBonus);
      return durabilityAdjusted(stack, base);
   }

   /**
    * Conservative one-item quote for conventional registered equipment from
    * Minecraft or an optional provider. Type checks intentionally exclude
    * backpacks, spellbooks, currencies, keys and other progression objects.
    */
   private static int conventionalEquipmentQuote(ItemStack stack, ResourceLocation id) {
      if (id == null) return 0;
      boolean equipment = stack.getItem() instanceof ArmorItem || stack.getItem() instanceof TieredItem
         || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
         || stack.getItem() instanceof ShieldItem || stack.getItem() instanceof ElytraItem;
      if (!equipment) return 0;
      String path = id.getPath();
      int base = path.contains("netherite") ? 180 : path.contains("diamond") ? 120
         : path.contains("golden") ? 48 : path.contains("iron") ? 42
         : path.contains("chainmail") ? 38 : path.contains("stone") ? 18
         : path.contains("wooden") || path.contains("leather") ? 12 : 32;
      if (!"minecraft".equals(id.getNamespace())) {
         // Foreign materials have no universal tier scale. Keep salvage useful
         // but deliberately below catalog-order refunds and progression rewards.
         base = Math.max(base, 32);
         switch (stack.getRarity()) {
            case UNCOMMON -> base += 18;
            case RARE -> base += 42;
            case EPIC -> base += 78;
            default -> { }
         }
      }
      var enchantments = EnchantmentHelper.getEnchantments(stack);
      return durabilityAdjusted(stack,conventionalEnchantmentBase(base,enchantments.values()));
   }

   /** Pure bounded quote arithmetic; a large configured catalog cost must not wrap before the cap. */
   public static int catalogSalvageBase(int cost,int provenanceBonus) {
      return (int)Math.min(SALVAGE_CAP,Math.max(1L,Math.max(0L,(long)cost)*SALVAGE_PERCENT/100L+Math.max(0L,(long)provenanceBonus)));
   }

   /** Ignore nonpositive invalid levels, including their per-enchantment bonus. Positive normal quotes are unchanged. */
   public static int conventionalEnchantmentBase(int base,java.util.Collection<Integer> levels) {
      long quote=Math.max(0L,Math.min((long)SALVAGE_CAP,base));
      for(Integer level:levels) {
         if(level==null||level<=0)continue;
         quote+=18L+(long)level*6L;
         if(quote>=SALVAGE_CAP)return SALVAGE_CAP;
      }
      return (int)quote;
   }

   private static int durabilityAdjusted(ItemStack stack, int base) {
      if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
         int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
         base = (int)Math.max(1L, (long)base * remaining / stack.getMaxDamage());
      }
      return base;
   }

   public static boolean isOrdered(ItemStack stack) {
      return stack != null && stack.hasTag() && stack.getTag().contains(ROOT, CompoundTag.TAG_COMPOUND);
   }

   /** Unknown receipt formats are preserved but cannot be interpreted as payment authority. */
   private static int receiptRefund(CompoundTag receipt){
      if(receipt.contains("Version")){
         return receipt.getAllKeys().equals(java.util.Set.of("Version","Buyback"))&&receipt.contains("Version",3)&&receipt.getInt("Version")==2
            &&receipt.contains("Buyback",3)&&receipt.getInt("Buyback")>=0?receipt.getInt("Buyback"):-1;
      }
      if(!receipt.getAllKeys().equals(java.util.Set.of("Paid","Buyback","Source","Order"))||!receipt.contains("Paid",3)||!receipt.contains("Buyback",3)
            ||!receipt.contains("Source",8)||!receipt.contains("Order",8)||receipt.getInt("Paid")<0||receipt.getInt("Buyback")<0
            ||receipt.getInt("Buyback")>receipt.getInt("Paid")/2)return -1;
      try{UUID.fromString(receipt.getString("Order"));return receipt.getInt("Buyback");}catch(IllegalArgumentException invalid){return -1;}
   }

   /**
    * Stable identity for the exact submitted stack. This deliberately includes
    * count, damage, enchantments and all provider NBT (for example Spore armor
    * mutations and Elytra/Curios data) without sending that potentially large
    * or nested data through the buyback packet.
    */
   public static String fingerprint(ItemStack stack) {
      if (stack == null || stack.isEmpty()) return "empty";
      CompoundTag serialized = new CompoundTag();
      stack.save(serialized);
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256")
            .digest(serialized.toString().getBytes(StandardCharsets.UTF_8));
         StringBuilder result = new StringBuilder(64);
         for (byte value : digest) result.append(String.format("%02x", value & 0xff));
         return result.toString();
      } catch (NoSuchAlgorithmException impossible) {
         throw new IllegalStateException("Every supported Java runtime provides SHA-256", impossible);
      }
   }
}
