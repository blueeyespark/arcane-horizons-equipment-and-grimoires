package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/**
 * Datapack-readable index of future academy wing and realm exploration content.
 * Entries are never placed or loaded merely because they were discovered.
 * Consumers must resolve an actual registered school + provider + structure
 * before enabling any world generation. No external JAR mutation is needed.
 */
public final class AcademyAddonExtensions extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX = 256;
    public static final AcademyAddonExtensions INSTANCE = new AcademyAddonExtensions();

    public enum Kind { SCHOOL_EXHIBIT, ACADEMY_WING, ACADEMY_STUDIO, SECRET_ROOM, ACADEMY_DUNGEON, TRIAL_CHAMBER, UNDERCROFT, OUTER_RUIN, DUNGEON, SANCTUARY_TRIAL }

    public record Extension(ResourceLocation id, ResourceLocation school,
                            Kind kind, ResourceLocation structure, String requiredMod,
                            int weight) {
        public Extension {
            if (id == null || school == null || kind == null || structure == null
                    || weight < 1 || weight > 100)
                throw new IllegalArgumentException("Incomplete academy extension definition");
        }
    }

    private volatile Map<ResourceLocation, Extension> definitions = Map.of();

    private AcademyAddonExtensions() {
        super(new Gson(), "arcane_horizons/academy_extensions");
    }

    @Override protected void apply(Map<ResourceLocation, JsonElement> input,
                                   ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, Extension> next = new LinkedHashMap<>();
        for (var entry : input.entrySet()) {
            if (next.size() >= MAX) {
                LOGGER.warn("Academy extension catalog limit {} reached", MAX);
                break;
            }
            try {
                JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), "academy extension");
                ResourceLocation school = parseId(GsonHelper.getAsString(json, "school"));
                ResourceLocation structure = parseId(GsonHelper.getAsString(json, "structure"));
                Kind kind = Kind.valueOf(GsonHelper.getAsString(json, "kind").toUpperCase(java.util.Locale.ROOT));
                String requiredMod = GsonHelper.getAsString(json, "required_mod", "");
                if (!requiredMod.matches("[a-z0-9_.-]{0,64}"))
                    throw new IllegalArgumentException("Invalid optional mod ID");
                int weight = GsonHelper.getAsInt(json, "weight", 10);
                next.put(entry.getKey(),
                    new Extension(entry.getKey(), school, kind, structure, requiredMod, weight));
            } catch (RuntimeException bad) {
                LOGGER.warn("Skipping malformed academy extension {}: {}", entry.getKey(), bad.getMessage());
            }
        }
        definitions = Map.copyOf(next);
        LOGGER.info("Indexed {} addon-capable academy extension definitions (not generated)", definitions.size());
    }

    public Map<ResourceLocation, Extension> all() { return definitions; }

    /**
     * The provider and school must be genuinely present. Structure references
     * are STILL design intent until an actual worldgen integration resolves
     * and validates their registry IDs, spacing and save compatibility.
     */
    public List<Extension> available() {
        List<Extension> result = new ArrayList<>();
        for (Extension extension : definitions.values()) {
            if (!extension.requiredMod().isEmpty()
                    && !ModList.get().isLoaded(extension.requiredMod())) continue;
            if (SchoolFeatureRegistry.find(extension.school()).isEmpty()) continue;
            result.add(extension);
        }
        result.sort(java.util.Comparator.comparing(e -> e.id().toString()));
        return List.copyOf(result);
    }

    private static ResourceLocation parseId(String raw) {
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || !raw.contains(":"))
            throw new IllegalArgumentException("Requires a namespaced resource ID: " + raw);
        return id;
    }
}
