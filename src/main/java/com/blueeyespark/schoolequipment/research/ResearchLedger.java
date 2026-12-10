package com.blueeyespark.schoolequipment.research;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The server-authoritative Research Ledger shared by every Arcane Horizons subsystem.
 * It records evidence, not progression authority: foreign providers remain untouched.
 */
public final class ResearchLedger extends SavedData {
   public static final String STORAGE_NAME = "arcane_horizons_research_ledger";
   private static final int MAX_PLAYERS = 512;
   private static final int MAX_PER_PLAYER = 128;
   private static final int MAX_TEXT = 192;
   private final Map<UUID, Deque<Entry>> entries = new LinkedHashMap<>();
   private CompoundTag preserved;

   public enum Domain { EXPLORATION, CASTING, CRAFTING, ACQUISITION, DISCOVERY, WORLD_OBSERVATION, EXTERNAL }

   public record Entry(long gameTime, Domain domain, String action, String provider,
                       String subject, int amount, String dimension, String evidence) {
      public Entry {
         java.util.Objects.requireNonNull(domain);
         action = clean(action); provider = clean(provider); subject = clean(subject);
         dimension = clean(dimension); evidence = clean(evidence);
      }
   }

   public static ResearchLedger get(ServerLevel level) {
      ServerLevel root = level.getServer().overworld();
      return root.getDataStorage().computeIfAbsent(ResearchLedger::load, ResearchLedger::new, STORAGE_NAME);
   }

   public static void record(ServerPlayer player, Domain domain, String action,
                             ResourceLocation subject, int amount, String evidence) {
      if (player == null) return;
      String provider = subject == null ? "minecraft" : subject.getNamespace();
      record(player, domain, action, provider, subject == null ? "" : subject.toString(), amount, evidence);
   }

   public static void record(ServerPlayer player, Domain domain, String action, String provider,
                             String subject, int amount, String evidence) {
      if (player == null || domain == null || !(player.level() instanceof ServerLevel level)) return;
      ResearchLedger ledger = get(level);
      ResourceLocation dimension = level.dimension().location();
      ledger.append(player.getUUID(), new Entry(level.getGameTime(), domain, action, provider, subject,
         amount, dimension.toString(), evidence));
      ResearchContracts.notifyCompleted(player,ResearchContracts.get(level).observe(player.getUUID(), domain, action, subject, amount, level.getGameTime()));
   }

   /** Server-owned evidence only. Unsupported storage remains byte-for-byte NBT-preserved and read-only. */
   public boolean append(UUID player, Entry entry) {
      java.util.Objects.requireNonNull(player); java.util.Objects.requireNonNull(entry);
      if (preserved != null) return false;
      if (!entries.containsKey(player) && entries.size() >= MAX_PLAYERS) entries.remove(entries.keySet().iterator().next());
      Deque<Entry> list = entries.computeIfAbsent(player, ignored -> new ArrayDeque<>());
      list.addFirst(entry); while (list.size() > MAX_PER_PLAYER) list.removeLast(); setDirty(); return true;
   }
   public boolean readOnly() { return preserved != null; }

   public List<Entry> recent(UUID player, int limit) {
      Deque<Entry> list = entries.get(player);
      if (list == null || limit <= 0) return List.of();
      return list.stream().limit(Math.min(limit, MAX_PER_PLAYER)).toList();
   }

   public List<Entry> recent(UUID player, Domain domain, int limit) {
      if (domain == null) return recent(player, limit);
      return recent(player, MAX_PER_PLAYER).stream().filter(e -> e.domain() == domain)
         .limit(Math.max(0, Math.min(limit, MAX_PER_PLAYER))).toList();
   }

   @Override public CompoundTag save(CompoundTag root) {
      if (preserved != null) return preserved.copy();
      root.putInt("DataVersion", 1);
      ListTag players = new ListTag();
      entries.forEach((id, ledger) -> {
         CompoundTag owner = new CompoundTag(); owner.putUUID("Player", id);
         ListTag events = new ListTag();
         ledger.forEach(entry -> {
            CompoundTag tag = new CompoundTag();
            tag.putLong("Time", entry.gameTime()); tag.putString("Domain", entry.domain().name());
            tag.putString("Action", entry.action()); tag.putString("Provider", entry.provider());
            tag.putString("Subject", entry.subject()); tag.putInt("Amount", entry.amount());
            tag.putString("Dimension", entry.dimension()); tag.putString("Evidence", entry.evidence());
            events.add(tag);
         });
         owner.put("Events", events); players.add(owner);
      });
      root.put("Players", players); return root;
   }

   public static ResearchLedger load(CompoundTag root) {
      ResearchLedger data = new ResearchLedger();
      if (root.contains("DataVersion") && (!root.contains("DataVersion", Tag.TAG_INT) || root.getInt("DataVersion") != 1)
            || root.contains("Players") && !root.contains("Players", Tag.TAG_LIST)
            || root.get("Players") instanceof ListTag list && !list.isEmpty() && list.getElementType() != Tag.TAG_COMPOUND) {
         data.preserved = root.copy(); return data;
      }
      ListTag players = root.getList("Players", Tag.TAG_COMPOUND);
      for (int i = 0; i < players.size() && data.entries.size() < MAX_PLAYERS; i++) {
         CompoundTag owner = players.getCompound(i);
         if (!owner.hasUUID("Player")) continue;
         Deque<Entry> ledger = new ArrayDeque<>();
         ListTag events = owner.getList("Events", Tag.TAG_COMPOUND);
         for (int j = 0; j < events.size() && ledger.size() < MAX_PER_PLAYER; j++) {
            CompoundTag tag = events.getCompound(j);
            try {
               ledger.addLast(new Entry(tag.getLong("Time"), Domain.valueOf(tag.getString("Domain")),
                  tag.getString("Action"), tag.getString("Provider"), tag.getString("Subject"),
                  tag.getInt("Amount"), tag.getString("Dimension"), tag.getString("Evidence")));
            } catch (IllegalArgumentException ignored) { }
         }
         if (!ledger.isEmpty()) data.entries.put(owner.getUUID("Player"), ledger);
      }
      return data;
   }

   private static String clean(String value) {
      if (value == null) return "";
      StringBuilder clean = new StringBuilder();
      for (int i = 0; i < value.length() && clean.length() <= MAX_TEXT; i++) {
         char c = value.charAt(i);
         if (c == '\u00a7') { if (i+1 < value.length()) i++; continue; }
         clean.append(Character.isISOControl(c) || Character.getType(c) == Character.FORMAT ? ' ' : c);
      }
      String text = clean.toString().trim();
      return text.length() <= MAX_TEXT ? text : text.substring(0, MAX_TEXT - 3) + "...";
   }
}
