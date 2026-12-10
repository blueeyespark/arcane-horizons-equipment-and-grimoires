package com.blueeyespark.schoolequipment.bridge;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

public final class BookSchoolHints {
   private static final Map<ResourceLocation, ResourceLocation> EXACT = new ConcurrentHashMap();

   private BookSchoolHints() {
   }

   public static void register(ResourceLocation book, ResourceLocation school) {
      if (book != null && school != null) {
         EXACT.put(book, school);
      }

   }

   public static Optional<ResourceLocation> schoolFor(ResourceLocation book) {
      return Optional.ofNullable((ResourceLocation)EXACT.get(book));
   }

   public static void registerDefaults() {
      clear();
      register(id("school_equipment_complements", "forbidden_grimoire"), id("irons_spellbooks", "eldritch"));
      register(id("school_equipment_complements", "stormbound_codex"), id("irons_spellbooks", "lightning"));
      register(id("irons_spellbooks", "blaze_spell_book"), id("irons_spellbooks", "fire"));
      register(id("irons_spellbooks", "ice_spell_book"), id("irons_spellbooks", "ice"));
      register(id("irons_spellbooks", "druidic_spell_book"), id("irons_spellbooks", "nature"));
      register(id("irons_spellbooks", "evoker_spell_book"), id("irons_spellbooks", "evocation"));
      register(id("irons_spellbooks", "necronomicon_spell_book"), id("irons_spellbooks", "blood"));
      register(id("wind_spellbooks", "wind_spell_book"), id("wind_spellbooks", "wind"));
      register(id("traveloptics", "chronicles_of_the_firelord"), id("irons_spellbooks", "fire"));
      register(id("ashen_grimoire", "ashen_grimoire"), id("ashen_grimoire", "occult"));
      register(id("cursespells", "cursed_tome"), id("cursespells", "curse"));
      register(id("cursespells", "prohibited_book"), id("cursespells", "curse"));
      register(id("cursespells", "forbidden_tome"), id("cursespells", "curse"));
      register(id("icy_iron_spell", "fire_grimoire"), id("irons_spellbooks", "fire"));
      register(id("icy_iron_spell", "nature_grimoire"), id("irons_spellbooks", "nature"));
      register(id("icy_iron_spell", "lightning_grimoire"), id("irons_spellbooks", "lightning"));
      register(id("icy_iron_spell", "ender_grimoire"), id("irons_spellbooks", "ender"));
      register(id("icy_iron_spell", "blood_grimoire"), id("irons_spellbooks", "blood"));
      register(id("icy_iron_spell", "holy_grimoire"), id("irons_spellbooks", "holy"));
      register(id("icy_iron_spell", "evocation_grimoire"), id("irons_spellbooks", "evocation"));
      register(id("icy_iron_spell", "frost_void_grimoire"), id("irons_spellbooks", "ice"));
      register(id("traveloptics", "archive_of_abyssal_secrets"), id("traveloptics", "aqua"));
      register(id("traveloptics", "codex_of_the_crushing_depths"), id("traveloptics", "aqua"));
      register(id("traveloptics", "tome_of_abyssal_flora"), id("traveloptics", "aqua"));
      register(id("traveloptics", "guide_to_watery_whispers"), id("traveloptics", "aqua"));
      register(id("gtbcs_geomancy_plus", "codex_of_shattered_horizons"), id("gtbcs_geomancy_plus", "geo"));
      register(id("gtbcs_geomancy_plus", "bluff_instruction_manual"), id("gtbcs_geomancy_plus", "geo"));
      register(id("irons_chronomancy", "grimoire_of_ages"), id("irons_chronomancy", "time"));
      register(id("cursed_school", "grimoire_of_decay"), id("cursed_school", "cursed"));
      register(id("esoteric_spell", "esoteric_codex"), id("esoteric_spell", "esoteric"));
      register(id("esoteric_spell", "origin_tome"), id("esoteric_spell", "esoteric"));
      register(id("iss_csw", "high_evoker_spell_book"), id("iss_csw", "fusion"));
      register(id("iss_csw", "forsaken_grimoire"), id("iss_csw", "fusion"));
      register(id("iss_elden_ring", "star_codex"), id("iss_elden_ring", "glintstone"));
      register(id("iss_elden_ring", "origin_codex"), id("iss_elden_ring", "glintstone"));
      register(id("aether_chronicles", "skyroot_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "zanite_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "gravitite_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "aechor_plant_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "zephyr_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "slider_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "sun_spirit_spell_book"), id("aether_chronicles", "aether"));
      register(id("aether_chronicles", "valkyrie_spell_book"), id("aether_chronicles", "aether"));
      register(id("legendary_spellbooks", "stormbound_grimoire"), id("legendary_spellbooks", "annihilation"));
      register(id("somakespells", "aquamancer_spell_book"), id("somakespells", "aqua"));
      register(id("twilight_spellbooks", "ironwood_spell_book"), id("irons_spellbooks", "nature"));
      register(id("twilight_spellbooks", "steeleaf_spell_book"), id("irons_spellbooks", "nature"));
      register(id("twilight_spellbooks", "fiery_spell_book"), id("irons_spellbooks", "fire"));
   }

   private static ResourceLocation id(String namespace, String path) {
      return new ResourceLocation(namespace, path);
   }

   public static void clear() {
      EXACT.clear();
   }
}
