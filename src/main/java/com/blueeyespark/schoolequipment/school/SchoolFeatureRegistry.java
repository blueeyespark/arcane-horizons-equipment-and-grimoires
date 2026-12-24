package com.blueeyespark.schoolequipment.school;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.SchoolDescriptor;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

/**
 * Shared school identity and feature-capability catalogue.
 *
 * Legacy fixed nine-school IDs and chalk ordinal states are immutable save
 * contracts. Discovered addon schools are separately enumerated by their
 * namespaced Iron registry IDs, never assumed to have a valid rune or texture.
 *
 * The catalogue makes missing feature coverage visible; it does NOT create
 * unregistered blocks, recipes or support for unverified addon mechanics.
 */
public final class SchoolFeatureRegistry {
    public enum Coverage {
        LEGACY_IMPLEMENTED, GENERIC_ADDON_IMPLEMENTED, VERIFIED_ADDON_IMPLEMENTED, DISCOVERED_NOT_IMPLEMENTED
    }
    public record SchoolFeature(ResourceLocation id, String displayName,
                                Optional<Integer> legacyChalkIndex,
                                Coverage chalk, Coverage runestone) {
        public boolean hasChalkGlyph() { return chalk != Coverage.DISCOVERED_NOT_IMPLEMENTED; }
        public boolean hasRunestone() { return runestone != Coverage.DISCOVERED_NOT_IMPLEMENTED; }
    }

    // Ordinal order is part of V1 blockstates, textures, NBT and existing worlds.
    private static final List<String> LEGACY_PATHS = List.of(
        "fire", "ice", "lightning", "holy", "blood",
        "evocation", "ender", "nature", "eldritch"
    );
    private static final List<ResourceLocation> LEGACY_IDS =
        LEGACY_PATHS.stream().map(path -> new ResourceLocation("irons_spellbooks", path)).toList();
    private static final Map<ResourceLocation, Integer> LEGACY_INDEX = indexes();

    private SchoolFeatureRegistry() {}

    private static Map<ResourceLocation, Integer> indexes() {
        Map<ResourceLocation, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < LEGACY_IDS.size(); i++) result.put(LEGACY_IDS.get(i), i);
        return Map.copyOf(result);
    }

    public static List<ResourceLocation> legacySchools() { return LEGACY_IDS; }

    /** Safe when an optional addon is absent. Only namespaced registered IDs enter the list. */
    public static List<SchoolFeature> discovered() {
        Map<ResourceLocation, SchoolFeature> found = new LinkedHashMap<>();
        for (ResourceLocation id : LEGACY_IDS) found.put(id, describe(id));
        for (SchoolDescriptor school : IronSpellBridge.INSTANCE.schools()) {
            if (school != null && school.id() != null)
                found.putIfAbsent(school.id(), describe(school.id()));
        }
        // Server bridge refresh can lag a client-side tooltip. The live Iron
        // school registry is authoritative on both logical sides once loaded.
        // Do not promote discovered addon schools to functional support.
        for (var school : SchoolRegistry.REGISTRY.get().getValues()) {
            if (school != null && school.getId() != null)
                found.putIfAbsent(school.getId(), describe(school.getId()));
        }
        return found.values().stream()
            .sorted(Comparator.comparing(s -> s.id().toString())).toList();
    }

    public static Optional<SchoolFeature> find(ResourceLocation school) {
        if (school == null) return Optional.empty();
        return discovered().stream().filter(s -> s.id().equals(school)).findFirst();
    }

    public static Optional<Integer> legacyIndex(ResourceLocation school) {
        return Optional.ofNullable(LEGACY_INDEX.get(school));
    }

    public static ResourceLocation legacySchool(int index) {
        return LEGACY_IDS.get(Math.floorMod(index, LEGACY_IDS.size()));
    }

    public static String legacyPath(int index) {
        return LEGACY_PATHS.get(Math.floorMod(index, LEGACY_PATHS.size()));
    }

    public static int legacyCount() { return LEGACY_IDS.size(); }

    private static SchoolFeature describe(ResourceLocation id) {
        Integer index = LEGACY_INDEX.get(id);
        // A loaded addon can draw our save-stable generic thin rune glyph,
        // but doesn't yet have a hand-authored, school-specific glyph texture.
        Coverage chalk = index == null
            ? Coverage.GENERIC_ADDON_IMPLEMENTED : Coverage.LEGACY_IMPLEMENTED;
        // The Wind provider's exact 1.0.3 JAR registers wind_spellbooks:wind,
        // and we now ship a dedicated rune block for it. Other addon schools
        // must not be falsely reported supported just because they're present.
        Coverage rune = index != null ? Coverage.LEGACY_IMPLEMENTED
            : id.equals(new ResourceLocation("wind_spellbooks", "wind"))
              && net.minecraftforge.fml.ModList.get().isLoaded("wind_spellbooks")
                ? Coverage.VERIFIED_ADDON_IMPLEMENTED
                : Coverage.DISCOVERED_NOT_IMPLEMENTED;
        String raw = id.getPath().replace('-', ' ').replace('_', ' ');
        StringBuilder readable = new StringBuilder();
        for (String word : raw.split(" ")) {
            if (word.isEmpty()) continue;
            if (!readable.isEmpty()) readable.append(' ');
            readable.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return new SchoolFeature(id, readable.toString(), Optional.ofNullable(index),
                                 chalk, rune);
    }
}
