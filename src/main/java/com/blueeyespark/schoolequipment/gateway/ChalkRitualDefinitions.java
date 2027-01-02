package com.blueeyespark.schoolequipment.gateway;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

/**
 * Bounded, reloadable nine-mark layouts. Existing rituals retain fallback
 * patterns when datapacks are absent or invalid. Further expansion to a
 * namespaced block entity is required before addon glyph layouts are accepted.
 */
public final class ChalkRitualDefinitions extends SimpleJsonResourceReloadListener {
    public static final ChalkRitualDefinitions INSTANCE = new ChalkRitualDefinitions();
    private static final Logger LOGGER = LogUtils.getLogger();

    public record Layout(int center, List<Integer> cardinal) {
        public Layout {
            if (center < 0 || center >= 9 || cardinal == null || cardinal.size() != 4 ||
                    cardinal.stream().anyMatch(v -> v == null || v < 0 || v >= 9))
                throw new IllegalArgumentException("Layout requires five valid Gateway school glyphs");
            cardinal = List.copyOf(cardinal);
        }
        public int at(int directionIndex) { return cardinal.get(directionIndex); }
    }

    private volatile Map<ChalkRitualPattern.Pattern, Layout> layouts = defaults();

    private ChalkRitualDefinitions() {
        super(new Gson(), "arcane_horizons/chalk_rituals");
    }

    public Layout layout(ChalkRitualPattern.Pattern pattern) {
        return layouts.getOrDefault(pattern, defaults().get(pattern));
    }

    @Override protected void apply(Map<ResourceLocation, JsonElement> entries,
                                   ResourceManager manager, ProfilerFiller profiler) {
        Map<ChalkRitualPattern.Pattern, Layout> next =
                new EnumMap<>(ChalkRitualPattern.Pattern.class);
        next.putAll(defaults());
        for (var entry : entries.entrySet()) {
            ChalkRitualPattern.Pattern pattern = match(entry.getKey());
            if (pattern == null) {
                LOGGER.warn("Unknown chalk ritual definition {}; ignored", entry.getKey());
                continue;
            }
            try {
                next.put(pattern, parse(GsonHelper.convertToJsonObject(
                        entry.getValue(), "chalk ritual definition")));
            } catch (RuntimeException bad) {
                LOGGER.warn("Invalid chalk ritual definition {}: {}. Keeping safe default.",
                        entry.getKey(), bad.getMessage());
            }
        }
        // No two ritual centers may become ambiguous, even after a datapack
        // modifies one layout. Fail closed to validated built-in defaults.
        if (next.get(ChalkRitualPattern.Pattern.CONVERGENCE_WARD).center()
                == next.get(ChalkRitualPattern.Pattern.RESTORATION_BLOOM).center()) {
            LOGGER.warn("Two chalk rituals use the same center; reverting layouts to defaults");
            next.clear();
            next.putAll(defaults());
        }
        layouts = Map.copyOf(next);
    }

    private static ChalkRitualPattern.Pattern match(ResourceLocation id) {
        if (!id.getNamespace().equals(GatewayRunestones.MODID)) return null;
        return switch (id.getPath()) {
            case "convergence_ward" -> ChalkRitualPattern.Pattern.CONVERGENCE_WARD;
            case "restoration_bloom" -> ChalkRitualPattern.Pattern.RESTORATION_BLOOM;
            default -> null;
        };
    }

    private static Layout parse(JsonObject object) {
        int center = index(GsonHelper.getAsString(object, "center"));
        JsonObject cardinal = GsonHelper.getAsJsonObject(object, "cardinal");
        return new Layout(center, List.of(
            index(GsonHelper.getAsString(cardinal, "north")),
            index(GsonHelper.getAsString(cardinal, "east")),
            index(GsonHelper.getAsString(cardinal, "south")),
            index(GsonHelper.getAsString(cardinal, "west"))));
    }

    private static int index(String serializedSchool) {
        ResourceLocation id = ResourceLocation.tryParse(serializedSchool);
        if (id == null) throw new IllegalArgumentException("Invalid school resource ID");
        return SchoolFeatureRegistry.legacyIndex(id)
                .orElseThrow(() -> new IllegalArgumentException(
                    "School is not yet renderable as a legacy chalk glyph: " + id));
    }

    private static Map<ChalkRitualPattern.Pattern, Layout> defaults() {
        return Map.of(
            ChalkRitualPattern.Pattern.CONVERGENCE_WARD,
                new Layout(5, List.of(0, 1, 2, 3)),
            ChalkRitualPattern.Pattern.RESTORATION_BLOOM,
                new Layout(7, List.of(3, 7, 1, 5))
        );
    }
}
