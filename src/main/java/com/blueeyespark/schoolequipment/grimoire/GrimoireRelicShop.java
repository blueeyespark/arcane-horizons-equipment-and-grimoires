package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.compat.MagicCompatibilityCatalog;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.item.ISpellbook;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.SpellBook;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import top.theillusivec4.curios.api.CuriosApi;

/** Automatic but guarded exchange for equipment from detected magic providers. */
public final class GrimoireRelicShop {
   private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Arcane Horizons/Relic Shop");
   private GrimoireRelicShop() {}
   private static volatile List<Offer> cachedOffers;
   private static volatile java.util.Map<ResourceLocation, Offer> cachedIndex;
   public enum Kind { SERVICE, ACCESSORY, ARMOR, WEAPON, SPELLBOOK }
   public record Offer(ResourceLocation itemId, Kind kind, int insightCost, String displayName, String description) {
      public ItemStack create() { return new ItemStack(BuiltInRegistries.ITEM.get(itemId)); }
      public String name() { return displayName; }
   }

   public static List<Offer> offers() {
      var base = baseOffers();
      var rule = com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy.effectiveSnapshot();
      return rule.enabled() ? base.stream().filter(offer -> !rule.items().contains(offer.itemId())).toList() : base;
   }

   private static List<Offer> baseOffers() {
      List<Offer> cached = cachedOffers;
      if (cached != null) return cached;
      synchronized (GrimoireRelicShop.class) {
         if (cachedOffers == null) cachedOffers = discoverOffers();
         return cachedOffers;
      }
   }

   private static List<Offer> discoverOffers() {
      List<Offer> result = new ArrayList<>();
      ResourceLocation slotId = BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());
      result.add(offer(slotId, Kind.SERVICE, 600,
         "Permanent capacity service; also craftable and traded by master librarians"));

      Set<String> providers = new LinkedHashSet<>(IronSpellBridge.INSTANCE.spellsByNamespace().keySet());
      IronSpellBridge.INSTANCE.candidateBooks().forEach(id -> providers.add(id.getNamespace()));
      MagicCompatibilityCatalog.installed().stream()
         .filter(entry -> entry.has(MagicCompatibilityCatalog.Capability.EQUIPMENT)
            || entry.has(MagicCompatibilityCatalog.Capability.SPELL_CONTENT))
         .map(MagicCompatibilityCatalog.Integration::modId).forEach(providers::add);
      providers.add("irons_spellbooks"); providers.add(ArcaneHorizons.MODID);

      Set<ResourceLocation> candidateBooks = new LinkedHashSet<>(IronSpellBridge.INSTANCE.candidateBooks());
      for (Item item : BuiltInRegistries.ITEM) {
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
         if (id == null || isForbiddenMasterBook(item, id)) continue; // Never list or sell another master-tier grimoire.
         try {
            ItemStack stack = new ItemStack(item);
            if ((candidateBooks.contains(id) && item instanceof ISpellbook) || isExternalMagicBook(stack, id, providers)) {
               int slots = spellSlots(stack);
               int cost = saturatingCost(900L + slots * 300L + rarityTier(stack) * 650L);
               result.add(offer(id, Kind.SPELLBOOK, cost,
                  "Giftable provider spellbook | " + slots + " inscription slots | price reflects capacity and rarity | native data preserved"));
            } else if (item instanceof ArmorItem armor && providers.contains(id.getNamespace())) {
               int cost = saturatingCost(700L + armor.getDefense() * 180L + stack.getMaxDamage() * 2L
                  + rarityTier(stack) * 700L);
               result.add(offer(id, Kind.ARMOR, cost,
                  "Magic-provider armor | price reflects protection, durability, and rarity | upgrades are not included"));
            } else if (providers.contains(id.getNamespace()) && isAccessory(stack)) {
               int cost = saturatingCost(650L + rarityTier(stack) * 850L
                  + Math.max(0, stack.getMaxDamage()) * 2L);
               result.add(offer(id, Kind.ACCESSORY, cost,
                  "Provider accessory | price reflects rarity and durability | ring, necklace, charm, or another detected Curios item"));
            } else if (providers.contains(id.getNamespace()) && isWeapon(item, id)) {
               int cost = saturatingCost(850L + rarityTier(stack) * 900L
                  + Math.max(0, stack.getMaxDamage()) * 2L);
               result.add(offer(id, Kind.WEAPON, cost,
                  "Magic-provider weapon | price reflects rarity and durability | native abilities and restrictions remain authoritative"));
            }
         } catch (RuntimeException | LinkageError failure) {
            LOGGER.warn("Skipping provider item {} during relic catalog discovery: {}", id, failure.toString());
         }
      }
      result.sort(Comparator.comparing(Offer::kind).thenComparing(offer -> offer.itemId().toString()));
      return List.copyOf(result);
   }

   private static Offer offer(ResourceLocation id, Kind kind, int cost, String description) {
      String name = new ItemStack(BuiltInRegistries.ITEM.get(id)).getHoverName().getString();
      return new Offer(id, kind, cost, name, description);
   }
   private static int rarityTier(ItemStack stack) { return Math.max(0, stack.getRarity().ordinal()); }

   public static Optional<Offer> find(ResourceLocation itemId) {
      if (itemId == null || isForbiddenMasterBook(BuiltInRegistries.ITEM.get(itemId), itemId)) return Optional.empty();
      var policy = com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy.effectiveSnapshot();
      if (policy.enabled() && policy.items().contains(itemId)) return Optional.empty();
      var index = cachedIndex;
      if (index == null) synchronized (GrimoireRelicShop.class) {
         if (cachedIndex == null) {
            java.util.Map<ResourceLocation, Offer> built = new java.util.HashMap<>();
            for (Offer offer : baseOffers()) built.put(offer.itemId(), offer);
            cachedIndex = java.util.Map.copyOf(built);
         }
         index = cachedIndex;
      }
      return Optional.ofNullable(index.get(itemId));
   }

   /** Server-safe eligibility guard shared by discovery, purchases, and regression tests. */
   public static boolean isForbiddenMasterBook(Item item, ResourceLocation id) {
      return item == ModItems.MASTER_GRIMOIRE.get() || (id != null && itemLooksLikeMaster(id));
   }

   private static int spellSlots(ItemStack stack) {
      try {
         if (stack.getItem() instanceof SpellBook book) return Math.max(1, book.getMaxSpellSlots());
         if (ISpellContainer.isSpellContainer(stack)) return Math.max(1, ISpellContainer.get(stack).getMaxSpellCount());
      } catch (Throwable ignored) { }
      return 1;
   }
   private static boolean isAccessory(ItemStack stack) {
      try { return !CuriosApi.getItemStackSlots(stack, true).isEmpty() || CuriosApi.getCurio(stack).isPresent(); }
      catch (Throwable ignored) { return false; }
   }
   private static boolean isExternalMagicBook(ItemStack stack, ResourceLocation id, Set<String> providers) {
      if (!providers.contains(id.getNamespace())) return false;
      String path = id.getPath();
      boolean bookName = path.contains("spellbook") || path.contains("spell_book") || path.contains("grimoire")
         || path.contains("codex") || path.contains("tome") || path.contains("spell_tier") || path.endsWith("_book");
      if (!bookName) return false;
      if (itemLooksLikeMaster(id)) return false;
      try {
         return ISpellContainer.isSpellContainer(stack) || MagicProviderRegistry.read(stack).isPresent()
            || MagicCompatibilityCatalog.installed().stream().anyMatch(entry -> entry.modId().equals(id.getNamespace()));
      } catch (Throwable ignored) { return true; }
   }
   private static boolean itemLooksLikeMaster(ResourceLocation id) {
      String path = id.getPath();
      return path.contains("master_grimoire") || path.contains("master_spellbook")
         || (path.contains("master") && (path.contains("book") || path.contains("codex") || path.contains("grimoire")));
   }
   private static boolean isWeapon(Item item, ResourceLocation id) {
      if (item instanceof SwordItem || item instanceof DiggerItem || item instanceof BowItem
         || item instanceof CrossbowItem || item instanceof TridentItem || item instanceof ShieldItem) return true;
      String path = id.getPath();
      return path.contains("staff") || path.contains("wand") || path.contains("scepter")
         || path.contains("sceptre") || path.contains("blade") || path.contains("sword")
         || path.contains("scythe") || path.contains("spear") || path.contains("mace")
         || path.contains("bow") || path.contains("grimoire_weapon");
   }
   private static int saturatingCost(long cost) { return (int)Math.min(99_999_999L, Math.max(1L, cost)); }
}
