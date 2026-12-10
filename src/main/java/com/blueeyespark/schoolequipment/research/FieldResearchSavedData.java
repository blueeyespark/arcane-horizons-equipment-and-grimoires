package com.blueeyespark.schoolequipment.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Versioned server-wide storage, intentionally anchored in the overworld data storage. */
public final class FieldResearchSavedData extends SavedData {
    public static final int DATA_VERSION = 2;
    public static final int MAX_SITES = 8192;
    public static final String STORAGE_NAME = "arcane_horizons_field_research";
    private final Map<UUID, ResearchSite> sites = new LinkedHashMap<>();
    private CompoundTag preserved;

    public static FieldResearchSavedData get(ServerLevel level) {
        ServerLevel root = level.getServer().overworld();
        return root.getDataStorage().computeIfAbsent(FieldResearchSavedData::load,
                FieldResearchSavedData::new, STORAGE_NAME);
    }

    public boolean readOnly() { return preserved != null; }
    public boolean canCreate() { return !readOnly() && sites.size() < MAX_SITES; }
    public int remainingCapacity() { return readOnly() ? 0 : MAX_SITES - sites.size(); }
    public Collection<ResearchSite> sites() { return readOnly() ? java.util.List.of() : java.util.List.copyOf(sites.values()); }
    public Optional<ResearchSite> site(UUID id) { return readOnly() ? Optional.empty() : Optional.ofNullable(sites.get(id)); }

    void add(ResearchSite site) {
        if (!canCreate() || site == null || sites.containsKey(site.id()))
            throw new IllegalStateException("Field research storage is read-only, full, or already contains this site; no changes made.");
        sites.put(site.id(), site);
        setDirty();
    }

    void changed() { if (!readOnly()) setDirty(); }

    @Override
    public CompoundTag save(CompoundTag root) {
        if (readOnly()) return preserved.copy();
        root.putInt("DataVersion", DATA_VERSION);
        ListTag list = new ListTag();
        sites.values().forEach(site -> list.add(site.save()));
        root.put("Sites", list);
        return root;
    }

    public static FieldResearchSavedData load(CompoundTag root) {
        FieldResearchSavedData data = new FieldResearchSavedData();
        if ((root.contains("DataVersion") && (!root.contains("DataVersion", Tag.TAG_INT)
                || root.getInt("DataVersion") < 0 || root.getInt("DataVersion") > DATA_VERSION))
                || (root.contains("Sites") && !compoundList(root, "Sites"))) return preserve(root);
        ListTag list = root.getList("Sites", Tag.TAG_COMPOUND);
        if (list.size() > MAX_SITES) return preserve(root);
        for (int i = 0; i < list.size(); i++) {
            try {
                CompoundTag entry = list.getCompound(i);
                if (root.getInt("DataVersion") >= 2 && "SURVEY".equals(entry.getString("Objective"))
                        && !entry.contains("SurveyCells")) return preserve(root);
                ResearchSite site = ResearchSite.load(entry);
                if (data.sites.putIfAbsent(site.id(), site) != null) return preserve(root);
            } catch (RuntimeException ignored) {
                // Never discard unreadable progress or one-time reward receipts.
                return preserve(root);
            }
        }
        return data;
    }

    static boolean compoundList(CompoundTag root, String key) {
        return root.get(key) instanceof ListTag list && (list.isEmpty() || list.getElementType() == Tag.TAG_COMPOUND);
    }

    private static FieldResearchSavedData preserve(CompoundTag root) {
        FieldResearchSavedData data = new FieldResearchSavedData();
        data.preserved = root.copy();
        return data;
    }
}
