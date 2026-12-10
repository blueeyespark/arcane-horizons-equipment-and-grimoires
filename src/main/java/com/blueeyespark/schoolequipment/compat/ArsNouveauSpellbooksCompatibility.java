package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/** Optional bridge for Ars Nouveau Spellbooks' payload-bearing Iron proxies.
 * Each glyph recipe needs its own identity even though the addon deliberately
 * reuses one of seven Iron spell ids for casting. */
public final class ArsNouveauSpellbooksCompatibility {
   public static final String MOD_ID = "ars_nouveau_spellbooks";
   public static final ResourceLocation SCHOOL = new ResourceLocation(MOD_ID, "ars_nouveau");
   private static final String DATA = "com.inolia_zaicek.ars_nouveau_spellbooks.util.ArsScrollData";
   private static final String SYNTHETIC_PREFIX = "ars_recipe_";

   private ArsNouveauSpellbooksCompatibility() {}

   public static Optional<RecipeSpell> read(ItemStack source) {
      if (source == null || source.isEmpty() || !ModList.get().isLoaded(MOD_ID)) return Optional.empty();
      try {
         Class<?> data = Class.forName(DATA, false, ArsNouveauSpellbooksCompatibility.class.getClassLoader());
         if (!Boolean.TRUE.equals(data.getMethod("isArsScroll", ItemStack.class).invoke(null, source))) return Optional.empty();
         CompoundTag payload = (CompoundTag)data.getMethod("get", ItemStack.class).invoke(null, source);
         if (payload == null || !payload.contains("spell", net.minecraft.nbt.Tag.TAG_COMPOUND)) return Optional.empty();
         Object program = data.getMethod("spell", ItemStack.class).invoke(null, source);
         if (program == null || Boolean.TRUE.equals(program.getClass().getMethod("isEmpty").invoke(program)))
            return Optional.empty();
         String variant = clean((String)data.getMethod("variant", ItemStack.class).invoke(null, source));
         String display = (String)data.getMethod("display", ItemStack.class).invoke(null, source);
         if (display == null || display.isBlank()) display = "Ars Glyph Recipe";
         ResourceLocation proxy = new ResourceLocation(MOD_ID,
            "normal".equals(variant) ? "source_scroll" : "source_scroll_" + variant);
         String digest = digest(payload.toString() + "|" + variant);
         ResourceLocation identity = new ResourceLocation(MOD_ID, SYNTHETIC_PREFIX + variant + "_" + digest);
         return Optional.of(new RecipeSpell(identity, proxy, SCHOOL, display, source.copy()));
      } catch (ReflectiveOperationException | LinkageError ignored) {
         return Optional.empty();
      }
   }

   public static boolean owns(ResourceLocation id) {
      return id != null && MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith(SYNTHETIC_PREFIX);
   }

   /** Decode only real native per-slot payloads. Guard empty slots before
    * extraction so the addon's default-spell helper cannot invent recipes. */
   public static java.util.List<RecipeSpell> readAll(ItemStack source) {
      var single = read(source);
      if (single.isPresent()) return java.util.List.of(single.get());
      if (source == null || source.isEmpty() || !source.hasTag() || !ModList.get().isLoaded(MOD_ID))
         return java.util.List.of();
      var result = new java.util.LinkedHashMap<ResourceLocation, RecipeSpell>();
      try {
         Class<?> data = Class.forName(DATA, false, ArsNouveauSpellbooksCompatibility.class.getClassLoader());
         String root = (String)data.getField("BOOK_ROOT").get(null);
         CompoundTag slots = source.getTag().getCompound(root).getCompound("slots");
         Method extract = data.getMethod("spellbookScroll", ItemStack.class, int.class,
            io.redspace.ironsspellbooks.api.spells.AbstractSpell.class);
         if (!io.redspace.ironsspellbooks.api.spells.ISpellContainer.isSpellContainer(source)) return java.util.List.of();
         var container = io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(source.copy());
         Method nativeSlot = io.redspace.ironsspellbooks.api.spells.ISpellContainer.class.getMethod("getSpellAtIndex", int.class);
         for (String key : new java.util.TreeSet<>(slots.getAllKeys())) {
            try {
               int slot = Integer.parseInt(key);
               if (slot < 0 || slot >= 64 || !Integer.toString(slot).equals(key)) continue;
               if (!slots.getCompound(key).contains("spell", net.minecraft.nbt.Tag.TAG_COMPOUND)) continue;
               var entry = com.blueeyespark.schoolequipment.bridge.iron.NativeSpellContainers.entry(nativeSlot.invoke(container, slot));
               if (entry == null || entry.spell() == null) continue;
               // Native extraction selects the correct proxy variant before
               // restoring its slot payload. A blank scroll has no variant.
               ItemStack decoded = (ItemStack)extract.invoke(null, source.copy(), slot, entry.spell());
               read(decoded).ifPresent(spell -> result.putIfAbsent(spell.id(), spell));
            } catch (NumberFormatException | ReflectiveOperationException | LinkageError malformedSlot) {
               // One bad slot cannot discard the other native payloads.
            }
         }
      } catch (ReflectiveOperationException | LinkageError unavailableApi) {
         return java.util.List.of();
      }
      return java.util.List.copyOf(result.values());
   }

   public static String fallbackName(ResourceLocation id) {
      if (!owns(id)) return id == null ? "Unknown Ars Spell" : id.getPath();
      String path = id.getPath().substring(SYNTHETIC_PREFIX.length());
      int digest = path.lastIndexOf('_');
      if (digest > 0) path = path.substring(0, digest);
      return "Ars Recipe (" + path.replace('_', ' ') + ")";
   }

   public static ResourceLocation proxy(ItemStack source) {
      return read(source).map(RecipeSpell::proxy).orElse(null);
   }

   /** Writes the addon's native recipe payload into the same physical slot as
    * its Iron proxy after Arcane Horizons rebuilds the container. */
   public static boolean restoreSlot(ItemStack master, int slot, ItemStack source) {
      if (master == null || source == null || source.isEmpty() || !ModList.get().isLoaded(MOD_ID)) return false;
      try {
         Class<?> data = Class.forName(DATA, false, ArsNouveauSpellbooksCompatibility.class.getClassLoader());
         Method store = data.getMethod("storeInSpellbook", ItemStack.class, int.class, ItemStack.class);
         return Boolean.TRUE.equals(store.invoke(null, master, slot, source));
      } catch (ReflectiveOperationException | LinkageError ignored) {
         return false;
      }
   }

   private static String clean(String variant) {
      if (variant == null || variant.isBlank()) return "normal";
      String value = variant.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_]+", "_");
      return value.isBlank() ? "normal" : value;
   }

   private static String digest(String value) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
            .digest(value.getBytes(StandardCharsets.UTF_8))).substring(0, 16);
      } catch (java.security.NoSuchAlgorithmException impossible) {
         throw new IllegalStateException(impossible);
      }
   }

   public record RecipeSpell(ResourceLocation id, ResourceLocation proxy, ResourceLocation school,
                             String name, ItemStack source) {}
}
