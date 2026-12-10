package com.blueeyespark.schoolequipment.research;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Mutation/query boundary for field research. Call mutations on the logical server thread. */
public final class FieldResearchService {
    private FieldResearchService() {}

    public static ResearchSite create(ServerLevel level, ResearchObjectiveType objective,
                                      ResourceLocation school, BlockPos position,
                                      int requiredProgress, long lifetimeTicks) {
        return create(level, FieldResearchDefinitions.INSTANCE.defaultId(objective), objective, school, position,
                requiredProgress, lifetimeTicks);
    }

    public static ResearchSite create(ServerLevel level, ResourceLocation definitionId,
                                      ResearchObjectiveType objective, ResourceLocation school,
                                      BlockPos position, int requiredProgress, long lifetimeTicks) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (!data.canCreate()) throw new IllegalStateException("Field research storage is read-only or full; no site created.");
        long now = level.getGameTime();
        long expiry = lifetimeTicks <= 0 ? 0 : saturatingAdd(now, lifetimeTicks);
        ResearchSite site = new ResearchSite(UUID.randomUUID(), definitionId, objective, school,
                level.dimension().location(), position, 0, ResearchSiteStatus.ACTIVE,
                now, expiry, requiredProgress, 0, java.util.Map.of(), java.util.Set.of());
        data.add(site);
        return site;
    }

    public static ResearchSite create(ServerLevel level, FieldResearchDefinition definition,
                                      ResourceLocation school, BlockPos position) {
        return create(level, definition.id(), definition.objective(), school, position,
                definition.requiredProgress(), definition.lifetimeTicks());
    }

    public static List<ResearchSite> active(ServerLevel level) {
        ResourceLocation dimension = level.dimension().location();
        return FieldResearchSavedData.get(level).sites().stream()
                .filter(ResearchSite::active).filter(site -> site.dimension().equals(dimension))
                .filter(site -> !pastDeadline(site,level.getGameTime()))
                .toList();
    }

    public static Optional<ResearchSite> nearestActive(ServerLevel level, BlockPos origin, double radius) {
        double limit = radius < 0 ? Double.MAX_VALUE : radius * radius;
        return active(level).stream().filter(site -> site.position().distSqr(origin) <= limit)
                .min(Comparator.comparingDouble(site -> site.position().distSqr(origin)));
    }

    public static int contribute(ServerLevel level, UUID siteId, UUID playerId, int amount) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly()) return 0;
        ResearchSite site = data.site(siteId).orElse(null);
        if (site == null) return 0;
        if (site.active() && pastDeadline(site,level.getGameTime())) {
            site.transition(ResearchSiteStatus.EXPIRED);data.changed();return 0;
        }
        int accepted = site.contribute(playerId, amount);
        if (accepted > 0) {
            data.changed();
            if(site.status()==ResearchSiteStatus.COMPLETED) ResearchContracts.fieldCompleted(level,site);
        }
        return accepted;
    }

    /** Normal survey evidence boundary. Generic contribute remains for explicit admin/test progress. */
    public static int contributeSurvey(ServerLevel level, UUID siteId, UUID playerId, BlockPos position) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly() || siteId == null || playerId == null || position == null) return 0;
        ResearchSite site = data.site(siteId).orElse(null);
        if (site == null || !site.active()) return 0;
        if (pastDeadline(site, level.getGameTime())) {
            site.transition(ResearchSiteStatus.EXPIRED); data.changed(); return 0;
        }
        if (site.objective() != ResearchObjectiveType.SURVEY || !site.dimension().equals(level.dimension().location())) return 0;
        FieldResearchDefinition definition = FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(), site.objective());
        if (definition.objective() != ResearchObjectiveType.SURVEY
                || site.position().distSqr(position) > definition.radius() * definition.radius()) return 0;
        final long cell;
        try { cell = ResearchSite.surveyCell(position); }
        catch (IllegalArgumentException invalidPosition) { return 0; }
        int accepted = site.contributeSurvey(playerId, cell);
        if (accepted > 0) {
            data.changed();
            if (site.status() == ResearchSiteStatus.COMPLETED) ResearchContracts.fieldCompleted(level, site);
        }
        return accepted;
    }

    public static boolean complete(ServerLevel level, UUID siteId) {
        return transition(level, siteId, ResearchSiteStatus.COMPLETED);
    }

    public static boolean cancel(ServerLevel level, UUID siteId) {
        return transition(level, siteId, ResearchSiteStatus.CANCELLED);
    }

    public static boolean setStage(ServerLevel level, UUID siteId, int stage) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly()) return false;
        ResearchSite site = data.site(siteId).orElse(null);
        if (site != null && site.active() && pastDeadline(site,level.getGameTime())) {
            site.transition(ResearchSiteStatus.EXPIRED);data.changed();return false;
        }
        if (site != null && site.setStage(stage)) { data.changed(); return true; }
        return false;
    }

    /** Atomically marks one contributor's completion reward as claimed. */
    public static boolean claimReward(ServerLevel level, UUID siteId, UUID playerId) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly()) return false;
        ResearchSite site = data.site(siteId).orElse(null);
        if (site != null && site.claimReward(playerId)) { data.changed(); return true; }
        return false;
    }

    public static int tickExpiry(ServerLevel level) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly()) return 0;
        long now = level.getGameTime();
        int expired = 0;
        for (ResearchSite site : data.sites()) {
            if (site.active() && site.expiryGameTime() > 0 && now >= site.expiryGameTime()
                    && site.transition(ResearchSiteStatus.EXPIRED)) expired++;
        }
        if (expired > 0) data.changed();
        return expired;
    }

    private static boolean transition(ServerLevel level, UUID id, ResearchSiteStatus status) {
        FieldResearchSavedData data = FieldResearchSavedData.get(level);
        if (data.readOnly()) return false;
        ResearchSite site = data.site(id).orElse(null);
        if (site != null && site.active() && pastDeadline(site,level.getGameTime())) {
            site.transition(ResearchSiteStatus.EXPIRED);data.changed();return false;
        }
        if (site != null && site.transition(status)) {
            data.changed();
            if(status==ResearchSiteStatus.COMPLETED) ResearchContracts.fieldCompleted(level,site);
            return true;
        }
        return false;
    }

    private static long saturatingAdd(long left, long right) {
        if (right > 0 && left > Long.MAX_VALUE - right) return Long.MAX_VALUE;
        return left + right;
    }

    private static boolean pastDeadline(ResearchSite site,long now) {
        return site.expiryGameTime()>0 && now>=site.expiryGameTime();
    }
}
