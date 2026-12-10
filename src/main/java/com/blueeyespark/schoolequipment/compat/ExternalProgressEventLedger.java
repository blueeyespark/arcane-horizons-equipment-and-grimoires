package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A small, read-only journal of public compatibility events.
 *
 * <p>The handler deliberately accepts Forge's base Event and identifies the
 * optional addon's public event by class name. Consequently neither addon is a
 * link-time dependency and an API change can only make an event unrecognised;
 * it cannot stop Arcane Horizons from loading. No foreign event is cancelled
 * or changed and no foreign player/save data is mutated.</p>
 */
@Mod.EventBusSubscriber(modid = "school_equipment_complements", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ExternalProgressEventLedger {
   private static final int MAX_PER_PLAYER = 48;
   private static final Map<UUID, Deque<Entry>> ENTRIES = new ConcurrentHashMap<>();

   private ExternalProgressEventLedger() {}

   public record Entry(long observedAt, String provider, String kind, String subject,
                       int amount, int total) {
      public Entry {
         provider = clean(provider);
         kind = clean(kind);
         subject = clean(subject);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
   public static void observe(Event event) {
      if (event == null) return;
      String name = event.getClass().getName();
      if (name.startsWith("dev.kubas.spellatlas.api.")) observeAtlas(event, name);
      else if (name.equals("dev.kubas.artificersalmanac.api.ArtificerProgressEvent"))
         observeAlmanac(event);
   }

   public static List<Entry> recent(ServerPlayer player) {
      return player == null ? List.of() : recent(player.getUUID());
   }

   public static List<Entry> recent(UUID playerId) {
      if (playerId == null) return List.of();
      Deque<Entry> entries = ENTRIES.get(playerId);
      if (entries == null) return List.of();
      synchronized (entries) { return List.copyOf(new ArrayList<>(entries)); }
   }

   public static void forget(UUID playerId) {
      if (playerId != null) ENTRIES.remove(playerId);
   }

   @SubscribeEvent
   public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
      forget(event.getEntity().getUUID());
   }

   private static void observeAtlas(Event event, String className) {
      ServerPlayer player = player(event, "getPlayer");
      if (player == null) player = player(event, "getChallenger");
      if (player == null) return;
      String simple = className.substring(className.lastIndexOf('.') + 1);
      switch (simple) {
         case "SpellDiscoveredEvent" -> add(player, "spell_atlas", "discovery",
            spellId(invoke(event, "getSpell")), 1, integer(event, "getDiscoveredCount"));
         case "MasteryRankEvent" -> add(player, "spell_atlas", "mastery",
            string(event, "getSpellId"), integer(event, "getNewRank"), integer(event, "getCasts"));
         case "ReactionDiscoveredEvent" -> add(player, "spell_atlas", "reaction",
            string(event, "getReactionId"), 1, 1);
         case "AffinityChangedEvent" -> add(player, "spell_atlas", "affinity",
            string(invoke(event, "getAfter")), 0, 0);
         case "PointsEarnedEvent" -> add(player, "spell_atlas", "points",
            string(event, "getReason"), integer(event, "getPoints"), 0);
         case "NemesisEvent" -> add(player, "spell_atlas", "nemesis",
            string(invoke(event, "getName")), integer(event, "getRank"), integer(event, "getNemesisId"));
         case "DuelEvent" -> add(player, "spell_atlas", "duel",
            string(invoke(event, "getKind")), 0, 0);
         case "TitleChangedEvent" -> add(player, "spell_atlas", "title",
            firstNonBlank(string(event, "getTitle"), string(event, "getAfter")), 0, 0);
         default -> { }
      }
   }

   private static void observeAlmanac(Event event) {
      ServerPlayer player = player(event, "getPlayer");
      if (player != null) add(player, "artificers_almanac", "progress",
         string(event, "getCounter"), integer(event, "getAmount"), integer(event, "getTotal"));
   }

   private static void add(ServerPlayer player, String provider, String kind,
                           String subject, int amount, int total) {
      Deque<Entry> entries = ENTRIES.computeIfAbsent(player.getUUID(), ignored -> new ArrayDeque<>());
      synchronized (entries) {
         entries.addFirst(new Entry(Instant.now().toEpochMilli(), provider, kind, subject, amount, total));
         while (entries.size() > MAX_PER_PLAYER) entries.removeLast();
      }
      com.blueeyespark.schoolequipment.research.ResearchLedger.record(player,
         com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.EXTERNAL,
         kind, provider, subject, amount, "Observed public provider progress event; foreign state was not modified");
   }

   private static ServerPlayer player(Object target, String getter) {
      Object value = invoke(target, getter);
      return value instanceof ServerPlayer player ? player : null;
   }

   private static int integer(Object target, String getter) {
      Object value = invoke(target, getter);
      return value instanceof Number number ? number.intValue() : 0;
   }

   private static String string(Object target, String getter) { return string(invoke(target, getter)); }
   private static String string(Object value) { return value == null ? "" : clean(value.toString()); }

   private static String spellId(Object spell) {
      Object id = invoke(spell, "getSpellId");
      return id == null ? string(spell) : string(id);
   }

   private static Object invoke(Object target, String getter) {
      if (target == null) return null;
      try {
         Method method = target.getClass().getMethod(getter);
         return method.invoke(target);
      } catch (ReflectiveOperationException | LinkageError ignored) { return null; }
   }

   private static String firstNonBlank(String first, String second) {
      return first == null || first.isBlank() ? second : first;
   }

   private static String clean(String value) {
      if (value == null) return "";
      String compact = value.replace('\n', ' ').replace('\r', ' ').trim();
      return compact.length() <= 160 ? compact : compact.substring(0, 157) + "...";
   }
}
