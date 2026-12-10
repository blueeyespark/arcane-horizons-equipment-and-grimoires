package com.blueeyespark.schoolequipment.research;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** Validated, datapack-owned description of a Field Notes activity. */
public record FieldResearchDefinition(ResourceLocation id, ResearchObjectiveType objective,
                                      String title, String description, double radius,
                                      int requiredProgress, long lifetimeTicks, int insightReward,
                                      Set<String> providers, Set<String> excludedProviders,
                                      ResourceLocation targetSpell, ResourceLocation targetItem,
                                      ResourceLocation targetItemTag) {
    public static final int MAX_PROGRESS = 100_000;
    public static final long MAX_LIFETIME = 20L * 60L * 24L * 30L;

    public FieldResearchDefinition {
        if (id == null || objective == null) throw new IllegalArgumentException("id and objective are required");
        title = bounded(title, 64, objective.name());
        description = bounded(description, 256, "Field research objective");
        if (!Double.isFinite(radius)) throw new IllegalArgumentException("radius must be finite");
        radius = Math.max(1.0D, Math.min(radius, 256.0D));
        requiredProgress = Math.max(1, Math.min(requiredProgress, MAX_PROGRESS));
        lifetimeTicks = Math.max(0L, Math.min(lifetimeTicks, MAX_LIFETIME));
        insightReward = Math.max(0, Math.min(insightReward, 100_000));
        providers = cleanProviders(providers);
        excludedProviders = cleanProviders(excludedProviders);
    }

    /** Empty allow-list means every provider may use this definition. Deny always wins. */
    public boolean supportsProvider(String provider) {
        String id = provider == null ? "" : provider.strip().toLowerCase(java.util.Locale.ROOT);
        return !id.isEmpty() && !excludedProviders.contains(id)
                && (providers.isEmpty() || providers.contains(id));
    }

    /** A definition without a target is intentionally broad; provider filters still apply. */
    public boolean matchesSpell(ResourceLocation spell) {
        return spell != null && (targetSpell == null || targetSpell.equals(spell)) && supportsTargetProvider(spell);
    }

    public boolean matchesItem(ResourceLocation item) {
        return item != null && (targetItem == null || targetItem.equals(item)) && supportsTargetProvider(item);
    }

    private boolean supportsTargetProvider(ResourceLocation target) {
        String namespace = target.getNamespace().toLowerCase(java.util.Locale.ROOT);
        return !excludedProviders.contains(namespace) && (providers.isEmpty() || providers.contains(namespace));
    }

    private static Set<String> cleanProviders(Set<String> values) {
        if (values == null || values.isEmpty()) return Set.of();
        return values.stream().filter(java.util.Objects::nonNull).map(String::strip)
                .map(value -> value.toLowerCase(java.util.Locale.ROOT)).filter(value -> !value.isEmpty())
                .limit(128).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static String bounded(String value, int max, String fallback) {
        String clean = value == null ? "" : value.strip();
        if (clean.isEmpty()) clean = fallback;
        return clean.length() <= max ? clean : clean.substring(0, max);
    }
}
