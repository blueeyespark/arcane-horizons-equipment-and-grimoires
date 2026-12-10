package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;

/** Grants pack-aware milestones without making optional addons dependencies. */
public final class AddonDiscoveryAdvancements {
   private AddonDiscoveryAdvancements() {}

   private static final Map<String, List<String>> MILESTONES = new LinkedHashMap<>();
   private static final List<List<String>> PROVIDERS = List.of(
      List.of("specs_irons_spellbooks"), List.of("spell_atlas"), List.of("artificers_almanac"),
      List.of("wind_spellbooks", "windswept_spellbooks"), List.of("traveloptics"),
      List.of("ironsbotany", "irons_botany"), List.of("cataclysm", "cataclysm_spellbooks"),
      List.of("legendary_spellbooks"), List.of("goety"), List.of("ars_nouveau"),
      List.of("ebwizardry"), List.of("gtbcs_geomancy_plus"), List.of("somakespells"),
      List.of("irons_spells_js"), List.of("ioticspellbooks"), List.of("alexs_caves_spellbooks"),
      List.of("ashen_grimoire"), List.of("hyper_n_hieis_shenanigans"), List.of("icy_iron_spell"),
      List.of("echo_spellbooks"), List.of("tempest_almanac"), List.of("cursespells"),
      List.of("eclipse_arcana"), List.of("eldritch_arcana"));
   private static final List<List<String>> EXTENDED_PROVIDERS = List.of(
      List.of("advs_spells_arts"), List.of("apprenticecodex"), List.of("arcane_mag"),
      List.of("arcane_manifestation"), List.of("bielgg_spells"), List.of("irons_chronomancy"),
      List.of("constructs_casting"), List.of("cursed_school"), List.of("dacxirons"),
      List.of("draconic_spells", "dragonic_spells"), List.of("ebw_iron"), List.of("elder_tales"),
      List.of("esoteric_spell"), List.of("frierenvoid"), List.of("ias_spellbooks"),
      List.of("irons_epic_spell_slingers"), List.of("iss_csw"), List.of("iss_elden_ring"),
      List.of("pactmagic"), List.of("paladin_spells"), List.of("twilight_spellbooks"),
      List.of("universal_spell"), List.of("vampire_spells_addon"), List.of("wyse"),
      List.of("allthewizardgear"), List.of("ars_n_spells"), List.of("ars_nouveau_spellbooks"),
      List.of("beyond_legendary"), List.of("darkdoppelganger"), List.of("darkermagic"),
      List.of("dnmmod"), List.of("goetyiron"), List.of("goldcrownissb"),
      List.of("ironbound_ars"), List.of("irons_spells_enchantments"), List.of("irons_nouveau"),
      List.of("magicnpcs"), List.of("nomorespellbooks"), List.of("pmmo_spellbooks_compat"),
      List.of("possession_addon"), List.of("spells_gone_wrong"), List.of("stones_irons_bridge"),
      List.of("wizardcompanion"), List.of("wizardshelp"), List.of("ars_artifice"),
      List.of("ars_extensions"), List.of("ars_wa"), List.of("ars_conflux"),
      List.of("occultism"), List.of("botania"), List.of("mna"), List.of("hexcasting"),
      List.of("goety"), List.of("wizards"), List.of("wizards_reborn"),
      List.of("elemental_wizards_rpg"), List.of("lne_wizards"), List.of("spell_engine"));
   private static final List<List<String>> EXPANDED_MAGIC_SYSTEMS = List.of(
      List.of("arcane_mastery"), List.of("ars_additions"), List.of("ars_botania"),
      List.of("ars_controle"), List.of("ars_creo"), List.of("ars_elemental"),
      List.of("ars_ocultas"), List.of("arscurios"), List.of("bloodmagic"),
      List.of("bloodmagicgreaterorbs"), List.of("bloodsmeltery"), List.of("cataclysm_magic_compat"),
      List.of("covenant_of_the_seven"), List.of("create_wizardry"), List.of("dagger_of_bloodletting"),
      List.of("demonology"), List.of("ebwmagicprotection"), List.of("endersourcejars"),
      List.of("even_more_magic"), List.of("golemmagicka"), List.of("grimal"),
      List.of("grounded_ebwiz"), List.of("knightsnmages"), List.of("magictreasures"),
      List.of("more_magic"), List.of("naturesaura"), List.of("osmiumsmagic"),
      List.of("primalmagick"), List.of("tomeofblood"), List.of("wizandfire"),
      List.of("zhongguodaojiao"), List.of("acolyte"), List.of("antimagic"),
      List.of("arcaneascension"), List.of("arcaneessenceblock"), List.of("authentic_wizardry"),
      List.of("blood_works"), List.of("myspellsaddon"), List.of("dynamic_difficulty_k"),
      List.of("easy_villagers_iron_spells_compat"), List.of("ec_isasb_plugin"),
      List.of("elemental_reactions"), List.of("epicspellsnwizards_epicfight_ironsspells_compat"),
      List.of("goetyironlink"), List.of("grandsigil"), List.of("voicespells"),
      List.of("irons_anvil_on_demand"), List.of("irons_spellbooks_epicfight_armor_compat"),
      List.of("irons_epicfight_summon_fix"), List.of("irons_spellbooks_emc"),
      List.of("irons_spellbooks_light_pollution"), List.of("irons_spellbooks_pufferfish_compat"),
      List.of("irons_spellbooks_tweaks"), List.of("irons_spells_balancing"),
      List.of("irons_spells_dynamic_skilltree"), List.of("voicecmd"), List.of("iss_ponder"),
      List.of("bigeater_magic"), List.of("one_mana_bar"), List.of("pufferfish_unofficial_additions"),
      List.of("spellbooks_attributes_reforged"), List.of("spellbooks_craft"), List.of("spellranks"),
      List.of("spell_reaction"), List.of("spiritual_revival"), List.of("summon_guard"),
      List.of("vampirism"), List.of("voicecastaddon"), List.of("warspire_punchy_irons_compat"),
      List.of("wizard_samurai"), List.of("wizard_tower"), List.of("wre"));

   static {
      MILESTONES.put("codex_concord", List.of("specs_irons_spellbooks"));
      MILESTONES.put("atlas_cartographer", List.of("spell_atlas"));
      MILESTONES.put("artificers_peer", List.of("artificers_almanac"));
      MILESTONES.put("wind_reader", List.of("wind_spellbooks", "windswept_spellbooks"));
      MILESTONES.put("far_horizons", List.of("traveloptics"));
      MILESTONES.put("botanical_archive", List.of("ironsbotany", "irons_botany"));
      MILESTONES.put("occult_correspondent", List.of("ashen_grimoire"));
      MILESTONES.put("impossible_archive", List.of("hyper_n_hieis_shenanigans"));
      MILESTONES.put("sorceress_catalogue", List.of("icy_iron_spell"));
      MILESTONES.put("echoing_index", List.of("echo_spellbooks"));
      MILESTONES.put("storm_observer", List.of("tempest_almanac"));
      MILESTONES.put("curse_researcher", List.of("cursespells"));
      MILESTONES.put("time_cartographer", List.of("irons_chronomancy"));
      MILESTONES.put("cursed_librarian", List.of("cursed_school"));
      MILESTONES.put("esoteric_reader", List.of("esoteric_spell"));
      MILESTONES.put("geomantic_surveyor", List.of("gtbcs_geomancy_plus"));
      MILESTONES.put("fusion_theorist", List.of("iss_csw"));
      MILESTONES.put("glintstone_scholar", List.of("iss_elden_ring"));
      MILESTONES.put("twilight_archivist", List.of("twilight_spellbooks"));
      MILESTONES.put("universal_reader", List.of("universal_spell"));
      MILESTONES.put("vampiric_correspondent", List.of("vampire_spells_addon"));
      MILESTONES.put("constructs_lecturer", List.of("constructs_casting"));
      MILESTONES.put("living_world_archive", List.of("magicnpcs", "wizardshelp", "wizardcompanion"));
      MILESTONES.put("bridge_engineer", List.of("ars_n_spells", "irons_nouveau", "ironbound_ars", "pmmo_spellbooks_compat", "stones_irons_bridge"));
      MILESTONES.put("many_magics", List.of("ars_nouveau", "occultism", "botania", "mna", "hexcasting", "goety", "wizards"));
      MILESTONES.put("grand_convergence", List.of("bloodmagic", "naturesaura", "primalmagick", "even_more_magic", "osmiumsmagic", "demonology"));
      MILESTONES.put("total_compatibility", List.of("spellranks", "irons_spells_dynamic_skilltree", "voicespells", "elemental_reactions", "antimagic"));
   }

   public static void joined(PlayerEvent.PlayerLoggedInEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      MILESTONES.forEach((advancement, aliases) -> {
         if (aliases.stream().anyMatch(ModList.get()::isLoaded)) grant(player, advancement);
      });
      long installed = java.util.stream.Stream.concat(
         java.util.stream.Stream.concat(PROVIDERS.stream(), EXTENDED_PROVIDERS.stream()), EXPANDED_MAGIC_SYSTEMS.stream())
         .filter(aliases -> aliases.stream().anyMatch(ModList.get()::isLoaded)).count();
      if (installed >= 5) grant(player, "convergent_world");
      if (installed >= 10) grant(player, "universal_archivist");
   }

   private static void grant(ServerPlayer player, String path) {
      Advancement advancement = player.server.getAdvancements().getAdvancement(
         new ResourceLocation(ArcaneHorizons.MODID, path));
      if (advancement != null && !player.getAdvancements().getOrStartProgress(advancement).isDone())
         player.getAdvancements().award(advancement, "installed");
   }
}
