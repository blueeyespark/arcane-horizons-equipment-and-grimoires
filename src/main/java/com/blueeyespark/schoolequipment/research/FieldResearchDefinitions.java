package com.blueeyespark.schoolequipment.research;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Reloadable registry for data/&lt;namespace&gt;/arcane_horizons/field_research/*.json. */
public final class FieldResearchDefinitions extends SimpleJsonResourceReloadListener {
    public static final ResourceLocation SURVEY = new ResourceLocation("school_equipment_complements", "survey");
    public static final ResourceLocation DEFEND = new ResourceLocation("school_equipment_complements", "defend");
    public static final ResourceLocation CAST = new ResourceLocation("school_equipment_complements", "cast");
    public static final ResourceLocation DISCOVER = new ResourceLocation("school_equipment_complements", "discover");
    public static final ResourceLocation CRAFT = new ResourceLocation("school_equipment_complements", "craft");
    public static final ResourceLocation COLLECT = new ResourceLocation("school_equipment_complements", "collect");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_DEFINITIONS = 512;
    // Construct the reload listener only after every ID used by defaults() exists.
    // INSTANCE used to appear above these constants, passing six null IDs into
    // FieldResearchDefinition during class initialization and crashing world load.
    public static final FieldResearchDefinitions INSTANCE = new FieldResearchDefinitions();
    private volatile Map<ResourceLocation, FieldResearchDefinition> definitions = defaults();

    private FieldResearchDefinitions() { super(new Gson(), "arcane_horizons/field_research"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> input, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, FieldResearchDefinition> next = new LinkedHashMap<>(defaults());
        int accepted = 0;
        for (var entry : input.entrySet()) {
            if (accepted >= MAX_DEFINITIONS) {
                LOGGER.warn("Ignoring Field Research definitions after the {} entry safety limit", MAX_DEFINITIONS);
                break;
            }
            try {
                FieldResearchDefinition value = parse(entry.getKey(), GsonHelper.convertToJsonObject(entry.getValue(), "field research definition"));
                next.put(entry.getKey(), value);
                accepted++;
            } catch (RuntimeException problem) {
                LOGGER.warn("Ignoring invalid Field Research definition {}: {}", entry.getKey(), problem.getMessage());
            }
        }
        definitions = Map.copyOf(next);
        LOGGER.info("Loaded {} Field Research definitions ({} datapack entries)", definitions.size(), accepted);
    }

    public Map<ResourceLocation, FieldResearchDefinition> all() { return definitions; }
    public Optional<FieldResearchDefinition> get(ResourceLocation id) { return Optional.ofNullable(definitions.get(id)); }
    public FieldResearchDefinition resolve(ResourceLocation id, ResearchObjectiveType fallback) {
        FieldResearchDefinition found = definitions.get(id);
        if (found != null) return found;
        FieldResearchDefinition standard = definitions.get(defaultId(fallback));
        if (standard != null) return standard;
        // A datapack reload must never make the server dereference a missing
        // definition. Recreate the built-in value without mutating the map.
        return defaults().get(defaultId(fallback));
    }
    public ResourceLocation defaultId(ResearchObjectiveType type) {
        return switch (type) { case DEFEND -> DEFEND; case CAST -> CAST; case DISCOVER -> DISCOVER;
            case CRAFT -> CRAFT; case COLLECT -> COLLECT; default -> SURVEY; };
    }

    private static FieldResearchDefinition parse(ResourceLocation id, JsonObject json) {
        String rawType = GsonHelper.getAsString(json, "objective");
        ResearchObjectiveType type;
        try { type = ResearchObjectiveType.valueOf(rawType.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException badType) { throw new JsonParseException("objective must be survey, defend, cast, discover, craft, or collect"); }
        double defaultRadius = type == ResearchObjectiveType.SURVEY ? 12.0D : 32.0D;
        return new FieldResearchDefinition(id, type,
                GsonHelper.getAsString(json, "title", titleCase(type)),
                GsonHelper.getAsString(json, "description", "Observe and document arcane activity."),
                GsonHelper.getAsDouble(json, "radius", defaultRadius),
                GsonHelper.getAsInt(json, "required_progress", 25),
                GsonHelper.getAsLong(json, "lifetime_ticks", 72_000L),
                GsonHelper.getAsInt(json, "insight_reward", 25),
                stringSet(json, "providers"), stringSet(json, "exclude_providers"),
                optionalId(json, "target_spell"), optionalId(json, "target_item"), optionalId(json, "target_item_tag"));
    }

    private static Map<ResourceLocation, FieldResearchDefinition> defaults() {
        return Map.of(
                SURVEY, new FieldResearchDefinition(SURVEY, ResearchObjectiveType.SURVEY, "Arcane Survey",
                        "Chart distinct locations around the research site.", 12, 25, 72_000, 25, Set.of(), Set.of(), null, null, null),
                DEFEND, new FieldResearchDefinition(DEFEND, ResearchObjectiveType.DEFEND, "Site Defense",
                        "Defeat hostile creatures threatening the research site.", 32, 20, 72_000, 25, Set.of(), Set.of(), null, null, null),
                CAST, new FieldResearchDefinition(CAST, ResearchObjectiveType.CAST, "Casting Trial",
                        "Cast matching spells near the research site.", 48, 12, 72_000, 25, Set.of(), Set.of(), null, null, null),
                DISCOVER, new FieldResearchDefinition(DISCOVER, ResearchObjectiveType.DISCOVER, "Inscription Study",
                        "Discover matching spells near the research site.", 48, 3, 72_000, 30, Set.of(), Set.of(), null, null, null),
                CRAFT, new FieldResearchDefinition(CRAFT, ResearchObjectiveType.CRAFT, "Arcane Fabrication",
                        "Craft matching items near the research site.", 48, 8, 72_000, 25, Set.of(), Set.of(), null, null, null),
                COLLECT, new FieldResearchDefinition(COLLECT, ResearchObjectiveType.COLLECT, "Material Recovery",
                        "Collect matching materials near the research site.", 48, 16, 72_000, 25, Set.of(), Set.of(), null, null, null));
    }

    private static ResourceLocation optionalId(JsonObject json, String key) {
        if (!json.has(key)) return null;
        String value = GsonHelper.getAsString(json, key).strip();
        ResourceLocation id = ResourceLocation.tryParse(value.startsWith("#") ? value.substring(1) : value);
        if (id == null) throw new JsonParseException(key + " must be namespace:path");
        return id;
    }

    private static Set<String> stringSet(JsonObject json, String key) {
        if (!json.has(key)) return Set.of();
        var array = GsonHelper.getAsJsonArray(json, key);
        if (array.size() > 128) throw new JsonParseException(key + " exceeds 128 entries");
        java.util.LinkedHashSet<String> result = new java.util.LinkedHashSet<>();
        for (JsonElement element : array) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString())
                throw new JsonParseException(key + " entries must be strings");
            result.add(element.getAsString());
        }
        return result;
    }

    private static String titleCase(ResearchObjectiveType type) {
        String name = type.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
