package com.blueeyespark.schoolequipment.compat.magic;

import com.blueeyespark.schoolequipment.compat.ArsNouveauSpellbooksCompatibility;
import com.blueeyespark.schoolequipment.compat.WizardryGrimoireCompatibility;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Central extension point for optional magic engines. Core grimoire code only
 * talks to this registry, so an absent addon can never become a load-time dependency.
 */
public final class MagicProviderRegistry {
   private static final CopyOnWriteArrayList<MagicProvider> PROVIDERS = new CopyOnWriteArrayList<>();

   static {
      // Optional, reflection-only adapters. Their classes do not link against
      // either mod, so a missing magic engine remains safe at load time.
      register(new ArsProvider());
      register(new WizardryProvider());
   }

   private MagicProviderRegistry() {}

   public static void register(MagicProvider provider) {
      if (provider != null && PROVIDERS.stream().noneMatch(existing -> existing.id().equals(provider.id())))
         PROVIDERS.add(provider);
   }

   public static List<MagicProvider> availableProviders() {
      List<MagicProvider> result = new ArrayList<>();
      for (MagicProvider provider : PROVIDERS) if (safeAvailable(provider)) result.add(provider);
      return List.copyOf(result);
   }

   public static Optional<MagicProvider.ImportedSpell> read(ItemStack source) {
      for (MagicProvider provider : availableProviders()) {
         try {
            Optional<MagicProvider.ImportedSpell> spell = provider.read(source);
            if (spell.isPresent()) return spell;
         } catch (Throwable ignored) {}
      }
      return Optional.empty();
   }

   public static List<MagicProvider.ImportedSpell> readAll(ItemStack source) {
      var result = new java.util.LinkedHashMap<ResourceLocation, MagicProvider.ImportedSpell>();
      for (MagicProvider provider : availableProviders()) {
         try {
            for (var spell : provider.readAll(source)) result.putIfAbsent(spell.id(), spell);
         } catch (RuntimeException | LinkageError unreadable) { /* Other providers remain readable. */ }
      }
      return List.copyOf(result.values());
   }

   public static boolean requiresPayload(ResourceLocation ironSpellId) {
      for (MagicProvider provider : availableProviders()) {
         try { if (provider.requiresPayload(ironSpellId)) return true; }
         catch (RuntimeException | LinkageError unreadable) { /* Optional provider unavailable. */ }
      }
      return false;
   }

   public static Optional<MagicProvider> provider(ResourceLocation spellId) {
      if (spellId == null) return Optional.empty();
      for (MagicProvider provider : availableProviders()) {
         try { if (provider.owns(spellId)) return Optional.of(provider); }
         catch (Throwable ignored) {}
      }
      return Optional.empty();
   }

   public static boolean owns(ResourceLocation spellId) { return provider(spellId).isPresent(); }

   public static boolean validForPage(ResourceLocation spellId, ResourceLocation school) {
      try { return provider(spellId).map(provider -> provider.validForPage(spellId, school)).orElse(false); }
      catch (RuntimeException | LinkageError unsafeProvider) { return false; }
   }
   public static boolean canCastNatively(ResourceLocation spellId) {
      try { return provider(spellId).map(MagicProvider::canCastNatively).orElse(false); }
      catch (RuntimeException | LinkageError unsafeProvider) { return false; }
   }

   public static String displayName(ResourceLocation spellId, ItemStack payload) {
      return provider(spellId).map(provider -> provider.displayName(spellId, payload))
         .orElseGet(() -> humanize(spellId));
   }

   public static ResourceLocation icon(ResourceLocation spellId, ItemStack payload) {
      return provider(spellId).map(provider -> provider.icon(spellId, payload)).orElse(null);
   }

   public static ResourceLocation ironProxy(ResourceLocation spellId, ItemStack payload) {
      return provider(spellId).map(provider -> provider.ironProxy(payload)).orElse(null);
   }

   public static void restoreProxyPayload(ResourceLocation spellId, ItemStack master, int slot, ItemStack payload) {
      provider(spellId).ifPresent(provider -> {
         try { provider.restoreProxyPayload(master, slot, payload); } catch (Throwable ignored) {}
      });
   }

   public static boolean cast(Player player, InteractionHand hand, ItemStack master, ResourceLocation spellId) {
      if (player == null || player.level().isClientSide || hand == null || master == null || master.isEmpty() || spellId == null) return false;
      try {
         return provider(spellId).filter(MagicProvider::canCastNatively)
            .map(provider -> provider.cast(player, hand, master, spellId)).orElse(false);
      } catch (RuntimeException | LinkageError unsafeProvider) {
         com.mojang.logging.LogUtils.getLogger().warn("Native spell provider failed for {}; AH cast evidence was not awarded", spellId, unsafeProvider);
         return false;
      }
   }

   private static boolean safeAvailable(MagicProvider provider) {
      try { return provider.available(); } catch (Throwable ignored) { return false; }
   }

   private static String humanize(ResourceLocation id) {
      if (id == null) return "Unknown Spell";
      StringBuilder result = new StringBuilder();
      for (String word : id.getPath().replace('-', '_').split("_")) if (!word.isBlank()) {
         if (!result.isEmpty()) result.append(' ');
         result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }
      return result.toString();
   }

   private static final class ArsProvider implements MagicProvider {
      public String id() { return ArsNouveauSpellbooksCompatibility.MOD_ID; }
      public boolean available() { return net.minecraftforge.fml.ModList.get().isLoaded(id()); }
      public boolean owns(ResourceLocation spellId) { return ArsNouveauSpellbooksCompatibility.owns(spellId); }
      public Optional<ImportedSpell> read(ItemStack source) {
         return ArsNouveauSpellbooksCompatibility.read(source).map(spell -> new ImportedSpell(
            spell.id(), spell.school(), 1, spell.name(), spell.source(), spell.proxy()));
      }
      public List<ImportedSpell> readAll(ItemStack source) {
         return ArsNouveauSpellbooksCompatibility.readAll(source).stream().map(spell -> new ImportedSpell(
            spell.id(), spell.school(), 1, spell.name(), spell.source(), spell.proxy())).toList();
      }
      public boolean requiresPayload(ResourceLocation id) {
         return id != null && ArsNouveauSpellbooksCompatibility.MOD_ID.equals(id.getNamespace())
            && (id.getPath().equals("source_scroll") || id.getPath().startsWith("source_scroll_"));
      }
      public String displayName(ResourceLocation spellId, ItemStack payload) {
         return ArsNouveauSpellbooksCompatibility.read(payload).map(ArsNouveauSpellbooksCompatibility.RecipeSpell::name)
            .orElseGet(() -> ArsNouveauSpellbooksCompatibility.fallbackName(spellId));
      }
      public boolean validForPage(ResourceLocation spellId, ResourceLocation schoolId) {
         return ArsNouveauSpellbooksCompatibility.SCHOOL.equals(schoolId);
      }
      public ResourceLocation ironProxy(ItemStack payload) { return ArsNouveauSpellbooksCompatibility.proxy(payload); }
      public boolean restoreProxyPayload(ItemStack master, int slot, ItemStack payload) {
         return ArsNouveauSpellbooksCompatibility.restoreSlot(master, slot, payload);
      }
   }

   private static final class WizardryProvider implements MagicProvider {
      public String id() { return WizardryGrimoireCompatibility.MOD_ID; }
      public boolean available() { return net.minecraftforge.fml.ModList.get().isLoaded(id()); }
      public boolean owns(ResourceLocation spellId) { return WizardryGrimoireCompatibility.owns(spellId); }
      public Optional<ImportedSpell> read(ItemStack source) {
         return WizardryGrimoireCompatibility.read(source).map(spell -> new ImportedSpell(
            spell.id(), spell.school(), spell.level(), spell.name(), source.copy(), null));
      }
      public String displayName(ResourceLocation spellId, ItemStack payload) {
         return WizardryGrimoireCompatibility.displayName(spellId);
      }
      public boolean validForPage(ResourceLocation spellId, ResourceLocation schoolId) {
         return schoolId != null && WizardryGrimoireCompatibility.MOD_ID.equals(schoolId.getNamespace());
      }
      public ResourceLocation icon(ResourceLocation spellId, ItemStack payload) {
         return spellId == null ? null : new ResourceLocation(WizardryGrimoireCompatibility.MOD_ID,
            "textures/spells/" + spellId.getPath() + ".png");
      }
      public boolean canCastNatively() { return true; }
      public boolean cast(Player player, InteractionHand hand, ItemStack master, ResourceLocation spellId) {
         return WizardryGrimoireCompatibility.cast(player, hand, master, spellId);
      }
   }
}
