package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.resources.ResourceLocation;

/** Turns persistent research records into server-authoritative field activities. */
public final class FieldResearchEvents {
   private FieldResearchEvents() {}

   public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
      // Survey uniqueness is world-owned; logout must not reset visited cells.
   }

   public static void playerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
         || player.tickCount % 20 != 0 || !(player.level() instanceof ServerLevel level)
         || player.isSpectator() || !player.isAlive() || GrimoireLocator.findMaster(player).isEmpty()) return;
      rewardPending(level, player);
      nearestApplicable(level, player.blockPosition(), ResearchObjectiveType.SURVEY)
         .ifPresent(site -> {
            boolean wasActive = site.active();
            int accepted = FieldResearchService.contributeSurvey(level, site.id(), player.getUUID(), player.blockPosition());
            contributionFeedback(level, site, player, accepted, wasActive);
         });
   }

   public static void livingDeath(LivingDeathEvent event) {
      if (event.isCanceled() || !(event.getEntity() instanceof Monster) || !(event.getSource().getEntity() instanceof ServerPlayer player)
         || !(player.level() instanceof ServerLevel level) || !eligibleActor(player)
         || foreignEncounterActor(event.getEntity().getTags())) return;
      nearestApplicable(level, event.getEntity().blockPosition(), ResearchObjectiveType.DEFEND)
         .ifPresent(site -> contribute(level, site, player, 1));
   }

   public static void crafted(PlayerEvent.ItemCraftedEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) return;
      itemAction(player, event.getCrafting(), ResearchObjectiveType.CRAFT,
         Math.max(1, Math.min(64, event.getCrafting().getCount())));
   }

   public static void pickedUp(EntityItemPickupEvent event) {
      if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) return;
      ItemStack stack = event.getItem().getItem();
      itemAction(player, stack, ResearchObjectiveType.COLLECT, Math.max(1, Math.min(64, stack.getCount())));
   }

   /** Called by the provider-neutral spell observation path after registry validation. */
   public static void spellAction(ServerPlayer player, ResourceLocation spell, boolean newlyDiscovered) {
      if (player == null || !(player.level() instanceof ServerLevel level) || spell == null
         || !eligibleActor(player)) return;
      contributeSpell(level, player, spell, ResearchObjectiveType.CAST);
      if (newlyDiscovered) contributeSpell(level, player, spell, ResearchObjectiveType.DISCOVER);
   }

   private static void contributeSpell(ServerLevel level, ServerPlayer player, ResourceLocation spell,
                                       ResearchObjectiveType objective) {
      nearestApplicable(level, player.blockPosition(), objective, definition -> definition.matchesSpell(spell))
         .ifPresent(site -> contribute(level, site, player, 1));
   }

   private static void itemAction(ServerPlayer player, ItemStack stack, ResearchObjectiveType objective, int amount) {
      if (!(player.level() instanceof ServerLevel level) || stack.isEmpty() || !eligibleActor(player)) return;
      nearestApplicable(level, player.blockPosition(), objective, definition -> FieldResearchMatching.matchesItem(definition, stack))
         .ifPresent(site -> contribute(level, site, player, amount));
   }

   private static boolean eligibleActor(ServerPlayer player) {
      return player.isAlive() && !player.isSpectator() && GrimoireLocator.findMaster(player).isPresent();
   }

   private static boolean foreignEncounterActor(java.util.Set<String> tags) {
      return tags.stream().map(tag -> tag.toLowerCase(java.util.Locale.ROOT)).anyMatch(tag ->
         tag.contains("spell_atlas_nemesis") || tag.contains("spell_atlas_rift")
            || tag.contains("artificers_almanac") || tag.contains("arcane_seal"));
   }

   private static java.util.Optional<ResearchSite> nearestApplicable(ServerLevel level,
                                                                      net.minecraft.core.BlockPos position,
                                                                      ResearchObjectiveType objective) {
      return nearestApplicable(level, position, objective, definition -> true);
   }

   private static java.util.Optional<ResearchSite> nearestApplicable(ServerLevel level,
         net.minecraft.core.BlockPos position, ResearchObjectiveType objective,
         java.util.function.Predicate<FieldResearchDefinition> compatible) {
      return FieldResearchMatching.nearest(FieldResearchService.active(level), position, objective,
         site -> FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(), site.objective()), compatible);
   }

   public static void serverTick(TickEvent.ServerTickEvent event) {
      if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % 20 == 0) {
         FieldResearchService.tickExpiry(event.getServer().overworld());
      }
   }

   private static void contribute(ServerLevel level, ResearchSite site, ServerPlayer player, int amount) {
      boolean wasActive = site.active();
      int accepted = FieldResearchService.contribute(level, site.id(), player.getUUID(), amount);
      contributionFeedback(level, site, player, accepted, wasActive);
   }

   private static void contributionFeedback(ServerLevel level, ResearchSite site, ServerPlayer player,
                                             int accepted, boolean wasActive) {
      if (accepted <= 0) return;
      ResearchLedger.record(player,
         ledgerDomain(site.objective()),
         "field_research_contribution", site.definitionId(), accepted,
         "Site " + site.id() + "; objective " + site.objective().name().toLowerCase());
      if (wasActive && site.status() == ResearchSiteStatus.COMPLETED) reward(level, site);
      else player.displayClientMessage(Component.literal("Field research: " + site.currentProgress() + "/" + site.requiredProgress())
         .withStyle(ChatFormatting.AQUA), true);
   }

   private static ResearchLedger.Domain ledgerDomain(ResearchObjectiveType objective) {
      return switch (objective) {
         case SURVEY -> ResearchLedger.Domain.EXPLORATION;
         case CAST -> ResearchLedger.Domain.CASTING;
         case DISCOVER -> ResearchLedger.Domain.DISCOVERY;
         case CRAFT -> ResearchLedger.Domain.CRAFTING;
         case COLLECT -> ResearchLedger.Domain.ACQUISITION;
         default -> ResearchLedger.Domain.WORLD_OBSERVATION;
      };
   }

   private static void reward(ServerLevel level, ResearchSite site) {
      for (Map.Entry<java.util.UUID, Integer> entry : site.contributions().entrySet()) {
         ServerPlayer participant = level.getServer().getPlayerList().getPlayer(entry.getKey());
         if (participant != null) rewardParticipant(level, site, participant);
      }
   }

   /** Delivers persisted completion rewards when an offline contributor returns with their book. */
   private static void rewardPending(ServerLevel level, ServerPlayer participant) {
      FieldResearchSavedData.get(level).sites().stream()
         .filter(site -> site.status() == ResearchSiteStatus.COMPLETED)
         .filter(site -> site.contributions().containsKey(participant.getUUID()))
         .filter(site -> !site.rewardedPlayers().contains(participant.getUUID()))
         .limit(16).forEach(site -> rewardParticipant(level, site, participant));
   }

   private static void rewardParticipant(ServerLevel level, ResearchSite site, ServerPlayer participant) {
         ItemStack grimoire = GrimoireLocator.findMaster(participant).orElse(ItemStack.EMPTY);
         if (grimoire.isEmpty()) return;
         long total = Math.max(1L, site.contributions().values().stream().mapToLong(Integer::longValue).sum());
         long contribution = Math.max(0L, site.contributions().getOrDefault(participant.getUUID(), 0));
         int pool = FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(), site.objective()).insightReward();
         int reward = pool <= 0 ? 0 : (int)Math.max(1L, Math.min(Integer.MAX_VALUE,
            ((long)pool * contribution) / total));
         // A full or unsupported balance must leave the persisted reward claim pending.
         // Stage the complete payment before marking this contributor as rewarded.
         var before = grimoire.save(new net.minecraft.nbt.CompoundTag());
         var staged = grimoire.copy();
         if (reward > 0) {
            if (!GrimoireData.tryAddInsightExact(staged, reward,
               "Field research: " + site.objective().name().toLowerCase(java.util.Locale.ROOT))) return;
            GrimoireData.touch(staged);
         }
         if (!before.equals(grimoire.save(new net.minecraft.nbt.CompoundTag()))
            || !FieldResearchService.claimReward(level, site.id(), participant.getUUID())) return;
         if (reward > 0) {
            grimoire.setTag(staged.getTag().copy());
            participant.getInventory().setChanged();
         }
         ResearchLedger.record(participant, ResearchLedger.Domain.WORLD_OBSERVATION,
            "field_research_completed", site.definitionId(), reward,
            "Completed site " + site.id() + " with " + contribution + " contribution(s)");
         if (reward == 0) {
            participant.sendSystemMessage(Component.literal("Field research complete.").withStyle(ChatFormatting.LIGHT_PURPLE));
            return;
         }
         GrimoireSync.send(participant, grimoire, false);
         participant.sendSystemMessage(Component.literal("Field research complete: +" + reward + " Insight")
            .withStyle(ChatFormatting.LIGHT_PURPLE));
   }

}
