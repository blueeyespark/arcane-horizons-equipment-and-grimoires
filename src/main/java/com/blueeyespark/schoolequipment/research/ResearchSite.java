package com.blueeyespark.schoolequipment.research;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Persistent, loader-agnostic description of one Arcane Horizons field objective. */
public final class ResearchSite {
    static final int MAX_CONTRIBUTORS = 2048;
    public static final int MAX_SURVEY_CELLS = 100000;
    private final UUID id;
    private final ResourceLocation definitionId;
    private final ResearchObjectiveType objective;
    private final ResourceLocation school;
    private final ResourceLocation dimension;
    private final BlockPos position;
    private final long createdGameTime;
    private final long expiryGameTime;
    private final int requiredProgress;
    private final Map<UUID, Integer> contributions;
    private final java.util.Set<UUID> rewardedPlayers;
    private final Map<UUID, java.util.Set<Long>> surveyCells = new HashMap<>();
    private int surveyCellCount;
    private ResearchSiteStatus status;
    private int stage;
    private int currentProgress;

    ResearchSite(UUID id, ResourceLocation definitionId, ResearchObjectiveType objective, ResourceLocation school,
                 ResourceLocation dimension, BlockPos position, int stage,
                 ResearchSiteStatus status, long createdGameTime, long expiryGameTime,
                 int requiredProgress, int currentProgress, Map<UUID, Integer> contributions,
                 java.util.Set<UUID> rewardedPlayers) {
        this.id = id;
        this.definitionId = definitionId == null ? FieldResearchDefinitions.INSTANCE.defaultId(objective) : definitionId;
        this.objective = objective;
        this.school = school;
        this.dimension = dimension;
        this.position = position.immutable();
        this.stage = Math.max(0, stage);
        this.status = status;
        this.createdGameTime = Math.max(0L, createdGameTime);
        this.expiryGameTime = Math.max(0L, expiryGameTime);
        this.requiredProgress = Math.max(1, requiredProgress);
        this.currentProgress = Math.max(0, Math.min(currentProgress, this.requiredProgress));
        this.contributions = new HashMap<>(contributions);
        this.rewardedPlayers = new java.util.HashSet<>(rewardedPlayers);
    }

    public UUID id() { return id; }
    public ResourceLocation definitionId() { return definitionId; }
    public ResearchObjectiveType objective() { return objective; }
    public ResourceLocation school() { return school; }
    public ResourceLocation dimension() { return dimension; }
    public BlockPos position() { return position; }
    public int stage() { return stage; }
    public ResearchSiteStatus status() { return status; }
    public long createdGameTime() { return createdGameTime; }
    public long expiryGameTime() { return expiryGameTime; }
    public int requiredProgress() { return requiredProgress; }
    public int currentProgress() { return currentProgress; }
    public Map<UUID, Integer> contributions() { return Collections.unmodifiableMap(contributions); }
    public java.util.Set<UUID> rewardedPlayers() { return java.util.Set.copyOf(rewardedPlayers); }
    public boolean active() { return status == ResearchSiteStatus.ACTIVE; }

    public java.util.Set<Long> surveyCells(UUID player) {
        return java.util.Set.copyOf(surveyCells.getOrDefault(player, java.util.Set.of()));
    }

    /** Four-block cells use arithmetic shifts, including negative coordinates. No chunks are accessed. */
    public static long surveyCell(BlockPos position) {
        long cell = BlockPos.asLong(position.getX() >> 2, position.getY() >> 2, position.getZ() >> 2);
        if (position.getX() < -33554432 || position.getX() > 33554431
                || position.getZ() < -33554432 || position.getZ() > 33554431
                || position.getY() < -2048 || position.getY() > 2047 || !validSurveyCell(cell))
            throw new IllegalArgumentException("Survey position outside packed block coordinates");
        return cell;
    }

    private static boolean validSurveyCell(long cell) {
        BlockPos decoded = BlockPos.of(cell);
        return decoded.getX() >= -8388608 && decoded.getX() <= 8388607
                && decoded.getZ() >= -8388608 && decoded.getZ() <= 8388607
                && decoded.getY() >= -512 && decoded.getY() <= 511;
    }

    /** Logical-server atomic mutation: rejected progress never consumes a cell. */
    int contributeSurvey(UUID player, long cell) {
        if (!active() || objective != ResearchObjectiveType.SURVEY || player == null
                || !validSurveyCell(cell) || surveyCellCount >= MAX_SURVEY_CELLS
                || surveyCells.getOrDefault(player, java.util.Set.of()).contains(cell)) return 0;
        int accepted = contribute(player, 1);
        if (accepted == 1) {
            surveyCells.computeIfAbsent(player, ignored -> new java.util.HashSet<>()).add(cell);
            surveyCellCount++;
        }
        return accepted;
    }

    int contribute(UUID player, int amount) {
        if (!active() || player == null || amount <= 0
                || (!contributions.containsKey(player) && contributions.size() >= MAX_CONTRIBUTORS)) return 0;
        int accepted = Math.min(amount, requiredProgress - currentProgress);
        if (accepted <= 0) return 0;
        currentProgress += accepted;
        contributions.merge(player, accepted, ResearchSite::saturatingAdd);
        if (currentProgress >= requiredProgress) status = ResearchSiteStatus.COMPLETED;
        return accepted;
    }

    boolean transition(ResearchSiteStatus target) {
        if (!active() || target == ResearchSiteStatus.ACTIVE) return false;
        status = target;
        if (target == ResearchSiteStatus.COMPLETED) currentProgress = requiredProgress;
        return true;
    }

    boolean setStage(int nextStage) {
        if (!active() || nextStage < 0 || nextStage == stage) return false;
        stage = nextStage;
        return true;
    }

    boolean claimReward(UUID player) {
        return status == ResearchSiteStatus.COMPLETED && contributions.containsKey(player)
                && rewardedPlayers.add(player);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("Definition", definitionId.toString());
        tag.putString("Objective", objective.name());
        tag.putString("School", school.toString());
        tag.putString("Dimension", dimension.toString());
        tag.putLong("Position", position.asLong());
        tag.putInt("Stage", stage);
        tag.putString("Status", status.name());
        tag.putLong("Created", createdGameTime);
        tag.putLong("Expires", expiryGameTime);
        tag.putInt("Required", requiredProgress);
        tag.putInt("Progress", currentProgress);
        ListTag players = new ListTag();
        contributions.forEach((player, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", player);
            entry.putInt("Amount", Math.max(0, amount));
            players.add(entry);
        });
        tag.put("Contributions", players);
        ListTag rewarded = new ListTag();
        for (UUID player : rewardedPlayers) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", player);
            rewarded.add(entry);
        }
        tag.put("RewardedPlayers", rewarded);
        if (objective == ResearchObjectiveType.SURVEY) {
            ListTag cells = new ListTag();
            surveyCells.forEach((player, known) -> {
                CompoundTag entry = new CompoundTag();
                entry.putUUID("Player", player);
                entry.putLongArray("Cells", known.stream().mapToLong(Long::longValue).sorted().toArray());
                cells.add(entry);
            });
            tag.put("SurveyCells", cells);
        }
        return tag;
    }

    static ResearchSite load(CompoundTag tag) {
        if (!tag.hasUUID("Id")) throw new IllegalArgumentException("Missing site UUID");
        for (String key : java.util.List.of("School", "Dimension", "Objective", "Status"))
            if (!tag.contains(key, Tag.TAG_STRING)) throw new IllegalArgumentException("Invalid site " + key);
        for (String key : java.util.List.of("Position", "Created", "Expires"))
            if (!tag.contains(key, Tag.TAG_LONG)) throw new IllegalArgumentException("Invalid site " + key);
        for (String key : java.util.List.of("Stage", "Required", "Progress"))
            if (!tag.contains(key, Tag.TAG_INT)) throw new IllegalArgumentException("Invalid site " + key);
        if (tag.getInt("Required") < 1 || tag.getInt("Progress") < 0
                || tag.getInt("Progress") > tag.getInt("Required") || tag.getInt("Stage") < 0
                || tag.getLong("Created") < 0 || tag.getLong("Expires") < 0)
            throw new IllegalArgumentException("Invalid site progress or time");
        for (String key : java.util.List.of("Contributions", "RewardedPlayers"))
            if (tag.contains(key) && !FieldResearchSavedData.compoundList(tag, key))
                throw new IllegalArgumentException("Invalid site " + key);
        UUID id = tag.getUUID("Id");
        ResourceLocation school = new ResourceLocation(tag.getString("School"));
        ResourceLocation dimension = new ResourceLocation(tag.getString("Dimension"));
        Map<UUID, Integer> contributions = new HashMap<>();
        ListTag list = tag.getList("Contributions", Tag.TAG_COMPOUND);
        if (list.size() > MAX_CONTRIBUTORS) throw new IllegalArgumentException("Too many participants");
        for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                if (!entry.hasUUID("Player") || !entry.contains("Amount", Tag.TAG_INT) || entry.getInt("Amount") <= 0)
                    throw new IllegalArgumentException("Invalid participant");
                int amount = entry.getInt("Amount");
                contributions.merge(entry.getUUID("Player"), amount, ResearchSite::saturatingAdd);
        }
        java.util.Set<UUID> rewarded = new java.util.HashSet<>();
        ListTag rewardList = tag.getList("RewardedPlayers", Tag.TAG_COMPOUND);
        if (rewardList.size() > MAX_CONTRIBUTORS) throw new IllegalArgumentException("Too many reward receipts");
        for (int i = 0; i < rewardList.size(); i++) {
            if (!rewardList.getCompound(i).hasUUID("Player")) throw new IllegalArgumentException("Invalid reward receipt");
            rewarded.add(rewardList.getCompound(i).getUUID("Player"));
        }
        ResearchObjectiveType objective = ResearchObjectiveType.valueOf(tag.getString("Objective"));
        ResourceLocation definition = ResourceLocation.tryParse(tag.getString("Definition"));
        if (!tag.contains("Definition")) definition = FieldResearchDefinitions.INSTANCE.defaultId(objective);
        else if (!tag.contains("Definition", Tag.TAG_STRING) || definition == null)
            throw new IllegalArgumentException("Invalid site definition");
        ResearchSite site = new ResearchSite(id, definition, objective,
                school, dimension, BlockPos.of(tag.getLong("Position")), tag.getInt("Stage"),
                ResearchSiteStatus.valueOf(tag.getString("Status")), tag.getLong("Created"),
                tag.getLong("Expires"), tag.getInt("Required"), tag.getInt("Progress"), contributions, rewarded);
        if (tag.contains("SurveyCells")) {
            if (objective != ResearchObjectiveType.SURVEY || !FieldResearchSavedData.compoundList(tag, "SurveyCells"))
                throw new IllegalArgumentException("Invalid survey cells");
            ListTag cells = tag.getList("SurveyCells", Tag.TAG_COMPOUND);
            if (cells.size() > MAX_CONTRIBUTORS) throw new IllegalArgumentException("Too many survey participants");
            for (int i = 0; i < cells.size(); i++) {
                CompoundTag entry = cells.getCompound(i);
                if (!entry.hasUUID("Player") || !entry.contains("Cells", Tag.TAG_LONG_ARRAY))
                    throw new IllegalArgumentException("Invalid survey participant");
                UUID player = entry.getUUID("Player");
                long[] known = entry.getLongArray("Cells");
                if (site.surveyCells.containsKey(player) || !contributions.containsKey(player)
                        || known.length > contributions.get(player) || known.length > MAX_SURVEY_CELLS - site.surveyCellCount)
                    throw new IllegalArgumentException("Invalid survey cell bounds");
                java.util.Set<Long> unique = new java.util.HashSet<>();
                for (long cell : known) if (!validSurveyCell(cell) || !unique.add(cell))
                    throw new IllegalArgumentException("Invalid or duplicate survey cell");
                site.surveyCells.put(player, unique);
                site.surveyCellCount += known.length;
                if (site.surveyCellCount > site.currentProgress) throw new IllegalArgumentException("Survey exceeds progress");
            }
        }
        return site;
    }

    private static int saturatingAdd(int left, int right) {
        return left > Integer.MAX_VALUE - right ? Integer.MAX_VALUE : left + right;
    }
}
