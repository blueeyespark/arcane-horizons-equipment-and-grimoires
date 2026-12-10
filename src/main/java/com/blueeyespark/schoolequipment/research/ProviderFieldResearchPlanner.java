package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Deterministic, read-only planner that turns the installed provider catalog into research
 * candidates. It never creates foreign mobs or claims foreign progression/rewards.
 */
public final class ProviderFieldResearchPlanner {
    private static final Set<String> RESERVED_OWNERS = Set.of(
            "minecraft", "school_equipment_complements", "arcane_horizons_equipment_and_grimoires",
            "spell_atlas", "artificers_almanac", "spell_codex");

    private ProviderFieldResearchPlanner() {}

    public enum Authority { ARCANE_HORIZONS_OBSERVATION, FOREIGN_SYSTEM_EXCLUDED }
    public record Candidate(ResourceLocation school, String provider, int knownSpells,
                            FieldResearchDefinition definition, Authority authority, String reason) {}

    public static List<Candidate> candidates() {
        List<ProviderSeed> seeds = new ArrayList<>();
        var counts = IronSpellBridge.INSTANCE.spellsByNamespace();
        IronSpellBridge.INSTANCE.schools().stream().map(school -> school.id()).sorted()
                .forEach(school -> seeds.add(new ProviderSeed(school, school.getNamespace(),
                        counts.getOrDefault(school.getNamespace(), 0))));
        MagicProviderRegistry.availableProviders().stream().sorted(Comparator.comparing(provider -> provider.id()))
                .forEach(provider -> seeds.add(new ProviderSeed(
                        new ResourceLocation(provider.id(), "field_research"), provider.id(), 0)));

        Set<ResourceLocation> seen = new HashSet<>();
        List<FieldResearchDefinition> definitions = FieldResearchDefinitions.INSTANCE.all().values().stream()
                .sorted(Comparator.comparing(value -> value.id().toString())).toList();
        List<Candidate> result = new ArrayList<>();
        seeds.stream().sorted(Comparator.comparing(seed -> seed.school().toString())).forEach(seed -> {
            if (!seen.add(seed.school())) return;
            String provider = seed.provider().toLowerCase(java.util.Locale.ROOT);
            if (RESERVED_OWNERS.contains(provider)) {
                result.add(new Candidate(seed.school(), provider, seed.knownSpells(), null,
                        Authority.FOREIGN_SYSTEM_EXCLUDED, "provider owns a separate world/progression system"));
                return;
            }
            List<FieldResearchDefinition> supported = definitions.stream()
                    .filter(definition -> definition.supportsProvider(provider)).toList();
            FieldResearchDefinition selected = supported.isEmpty() ? null
                    : supported.get(Math.floorMod(seed.school().toString().hashCode(), supported.size()));
            if (selected != null) result.add(new Candidate(seed.school(), provider, seed.knownSpells(), selected,
                    Authority.ARCANE_HORIZONS_OBSERVATION,
                    "observational objective; native casting, loot, and progression remain authoritative"));
        });
        return List.copyOf(result);
    }

    public static List<Candidate> creatable() {
        return candidates().stream().filter(candidate -> candidate.authority() == Authority.ARCANE_HORIZONS_OBSERVATION)
                .filter(candidate -> candidate.definition() != null).toList();
    }

    private record ProviderSeed(ResourceLocation school, String provider, int knownSpells) {}
}
