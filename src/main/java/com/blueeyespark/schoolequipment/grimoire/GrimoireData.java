package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;

public final class GrimoireData {
   public static final String ROOT = "SEC_MasterGrimoire";
   public static final int FORMAT = 3;
   public static final int DEFAULT_ACTIVE_LOADOUT_LIMIT = 10;

   private GrimoireData() {
   }

   /** Stable identity used to address one exact physical Grimoire. Legacy books derive it from their current NBT. */
   public static UUID bookId(ItemStack stack) {
      CompoundTag existing = rootOrNull(stack);
      if (existing != null && existing.hasUUID("BookId")) return existing.getUUID("BookId");
      CompoundTag stable = stack.save(new CompoundTag());
      stable.remove("Count");
      return UUID.nameUUIDFromBytes(stable.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
   }

   public static boolean hasPersistentBookId(ItemStack stack) {
      CompoundTag existing = rootOrNull(stack);
      return existing != null && existing.hasUUID("BookId");
   }

   public static void persistBookId(ItemStack stack, UUID id) {
      CompoundTag value = root(stack);
      if (!value.hasUUID("BookId")) value.putUUID("BookId", id);
   }

   public static int revision(ItemStack stack) {
      CompoundTag value = rootOrNull(stack);
      return value == null ? 0 : Math.max(0, value.getInt("Revision"));
   }

   public static int touch(ItemStack stack) {
      CompoundTag value = root(stack);
      int next = value.getInt("Revision") == Integer.MAX_VALUE ? 1 : Math.max(0, value.getInt("Revision")) + 1;
      value.putInt("Revision", next);
      return next;
   }

   public static CompoundTag root(ItemStack stack) {
      CompoundTag tag = stack.getOrCreateTag();
      LegacyGrimoireMigration.Result migration = LegacyGrimoireMigration.migrate(tag);
      if (!migration.usable()) {
         return new CompoundTag();
      } else {
         if (!tag.contains("SEC_MasterGrimoire", 10)) {
            CompoundTag root = new CompoundTag();
            root.putInt("Format", 3);
            root.put("Pages", new CompoundTag());
            tag.put("SEC_MasterGrimoire", root);
         }

         CompoundTag r = tag.getCompound("SEC_MasterGrimoire");
         if (!r.contains("Pages", 10)) {
            r.put("Pages", new CompoundTag());
         }

         r.putInt("Format", Math.max(r.getInt("Format"), 3));
         if (r.getInt("InsightEconomyVersion") < 2) {
            int oldBalance = Math.max(0, r.getInt("Insight"));
            r.putInt("Insight", 0);
            r.putInt("InsightCastProgress", 0);
            r.remove("LastInsightCastTick");
            ListTag history = new ListTag();
            if (oldBalance > 0) {
               CompoundTag entry = new CompoundTag();
               entry.putInt("Amount", -oldBalance);
               entry.putString("Reason", "Insight economy migration");
               history.add(entry);
            }
            r.put("InsightHistory", history);
            r.putInt("InsightEconomyVersion", 2);
         }
         return r;
      }
   }

   public static CompoundTag page(ItemStack stack, ResourceLocation school) {
      CompoundTag pages = root(stack).getCompound("Pages");
      String key = school.toString();
      if (!pages.contains(key, 10)) {
         CompoundTag p = new CompoundTag();
         p.putString("School", key);
         p.put("Sources", new ListTag());
         p.put("LearnedSpells", new CompoundTag());
         pages.put(key, p);
      }

      return pages.getCompound(key);
   }

   private static CompoundTag rootOrNull(ItemStack stack) {
      if (stack == null || !stack.hasTag()) {
         return null;
      }
      CompoundTag tag = stack.getTag();
      return tag != null && tag.contains(ROOT, Tag.TAG_COMPOUND) ? tag.getCompound(ROOT) : null;
   }

   private static CompoundTag pageOrNull(ItemStack stack, ResourceLocation school) {
      if (school == null) return null;
      CompoundTag root = rootOrNull(stack);
      if (root == null || !root.contains("Pages", Tag.TAG_COMPOUND)) {
         return null;
      }
      CompoundTag pages = root.getCompound("Pages");
      String key = school.toString();
      return pages.contains(key, Tag.TAG_COMPOUND) ? pages.getCompound(key) : null;
   }

   public static Set<ResourceLocation> schools(ItemStack master) {
      Set<ResourceLocation> out = new TreeSet<>(java.util.Comparator.comparing(ResourceLocation::toString));

      CompoundTag root = rootOrNull(master);
      if (root == null || !root.contains("Pages", Tag.TAG_COMPOUND)) {
         return out;
      }

      for(String key : root.getCompound("Pages").getAllKeys()) {
         ResourceLocation id = ResourceLocation.tryParse(key);
         if (id != null && SchoolAttunement.accessible(master,id)) {
            out.add(id);
         }
      }

      return out;
   }

   /** Removes an obsolete school page without creating a replacement page. */
   public static boolean removePage(ItemStack master, ResourceLocation school) {
      if (master == null || school == null) return false;
      CompoundTag value = rootOrNull(master);
      if (value == null || !value.contains("Pages", Tag.TAG_COMPOUND)) return false;
      CompoundTag pages = value.getCompound("Pages");
      String key = school.toString();
      if (!pages.contains(key, Tag.TAG_COMPOUND)) return false;
      pages.remove(key);
      if (school.equals(activeSchool(master))) value.remove("ActiveSchool");
      return true;
   }

   /** Native non-Iron payloads belonged to the experimental provider layer. */
   public static void clearExternalPayloads(ItemStack master) {
      CompoundTag value = rootOrNull(master);
      if (value != null) value.remove("ExternalSpellPayloads");
   }

   public static boolean mergeBook(ItemStack master, ResourceLocation school, ItemStack incoming) {
      if (incoming != null && !incoming.isEmpty()) {
         CompoundTag p = page(master, school);
         ListTag sources = p.getList("Sources", 10);
         compactLegacySources(sources);
         CompoundTag copy = incoming.save(new CompoundTag());
         String fingerprint = fingerprint(copy);
         String legacyFingerprint = legacyFingerprint(copy);

         for(Tag t : sources) {
            if (t instanceof CompoundTag) {
               CompoundTag c = (CompoundTag)t;
               String stored = c.getString("Fingerprint");
               if (fingerprint.equals(stored) || legacyFingerprint.equals(stored)) {
                  return false;
               }
            }
         }

         CompoundTag entry = new CompoundTag();
         entry.putString("Fingerprint", fingerprint);
         entry.putString("SourceItem", copy.getString("id"));
         ListTag indexedSpells = new ListTag();
         IronSpellContainerAdapter.read(incoming).stream()
            .map(snapshot -> snapshot.spellId().toString()).distinct().sorted()
            .forEach(id -> indexedSpells.add(StringTag.valueOf(id)));
         MagicProviderRegistry.read(incoming).ifPresent(spell -> {
            if (indexedSpells.stream().noneMatch(tag -> spell.id().toString().equals(tag.getAsString())))
               indexedSpells.add(StringTag.valueOf(spell.id().toString()));
         });
         entry.put("Spells", indexedSpells);
         sources.add(entry);
         p.put("Sources", sources);
         return true;
      }
      return false;
   }

   /** Stores the exact native source needed to reconstruct a payload-bearing
    * external spell. These are bounded by the spells the player actually
    * absorbs and are separate from compact source-provenance records. */
   public static void storeExternalPayload(ItemStack master, ResourceLocation spell, ItemStack source) {
      if (master == null || spell == null || source == null || source.isEmpty()) return;
      CompoundTag payloads = root(master).getCompound("ExternalSpellPayloads");
      payloads.put(spell.toString(), source.copyWithCount(1).save(new CompoundTag()));
      root(master).put("ExternalSpellPayloads", payloads);
   }

   public static ItemStack externalPayload(ItemStack master, ResourceLocation spell) {
      CompoundTag value = rootOrNull(master);
      if (value == null || spell == null) return ItemStack.EMPTY;
      CompoundTag payloads = value.getCompound("ExternalSpellPayloads");
      return payloads.contains(spell.toString(), Tag.TAG_COMPOUND)
         ? ItemStack.of(payloads.getCompound(spell.toString())) : ItemStack.EMPTY;
   }

   private static void compactLegacySources(ListTag sources) {
      for (Tag tag : sources) {
         if (tag instanceof CompoundTag entry && entry.contains("Stack", Tag.TAG_COMPOUND)) {
            CompoundTag saved = entry.getCompound("Stack");
            if (!entry.contains("SourceItem", Tag.TAG_STRING)) entry.putString("SourceItem", saved.getString("id"));
            entry.remove("Stack");
         }
      }
   }

   private static String fingerprint(CompoundTag stackTag) {
      CompoundTag stable = stackTag.copy();
      stable.remove("Count");
      try {
         byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(stable.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
         return "sha256:" + java.util.HexFormat.of().formatHex(digest) + ":" + stable.getString("id");
      } catch (java.security.NoSuchAlgorithmException impossible) {
         throw new IllegalStateException("SHA-256 is unavailable", impossible);
      }
   }

   private static String legacyFingerprint(CompoundTag stackTag) {
      CompoundTag stable = stackTag.copy();
      stable.remove("Count");
      return Integer.toHexString(stable.toString().hashCode()) + ":" + stable.getString("id");
   }

   public static List<ItemStack> storedBooks(ItemStack master, ResourceLocation school) {
      List<ItemStack> out = new ArrayList();

      CompoundTag page = pageOrNull(master, school);
      if (page == null) {
         return out;
      }
      for(Tag t : page.getList("Sources", Tag.TAG_COMPOUND)) {
         if (t instanceof CompoundTag c) {
            if (c.contains("Stack", 10)) {
               out.add(ItemStack.of(c.getCompound("Stack")));
            }
         }
      }

      return out;
   }

   /** Repairs old imports that consumed a source but left a 0/0 page. Every
    * spell proven by that source, or by its school page, regains a castable
    * minimum tier. This is intentionally a new one-shot migration for 4.55. */
   public static boolean repairLegacyImports(ItemStack master) {
      CompoundTag data = root(master);
      boolean changed = false;
      if (!data.getBoolean("ImportRepair61")) {
         changed |= removeInvalidProviderSentinels(master);
         data.putBoolean("ImportRepair61", true);
      }
      if (data.getBoolean("ImportRepair55")) return changed;
      for (ResourceLocation school : schools(master)) {
         CompoundTag p = pageOrNull(master, school);
         if (p == null || p.getList("Sources", Tag.TAG_COMPOUND).isEmpty()) continue;
         ListTag discovered = p.getList("DiscoveredSpells", Tag.TAG_STRING);
         for (Tag raw : discovered.copy()) {
            ResourceLocation id = ResourceLocation.tryParse(raw.getAsString());
            if (id == null || spellLevel(master, school, id) > 0 || sourceItemsForSpell(master, school, id).isEmpty()) continue;
            AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
            if (GrimoireCatalog.valid(spell, school)) {
               learnNaturalSpell(master, school, id, Math.max(1, spell.getMinLevel()));
               changed = true;
            }
         }
         if (learnedSpells(master, school).isEmpty() && discovered.isEmpty()) {
            for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
               ResourceLocation id = spell == null ? null : spell.getSpellResource();
               if (id != null && GrimoireCatalog.valid(spell, school)) {
                  discoverSpell(master, school, id);
                  learnNaturalSpell(master, school, id, Math.max(1, spell.getMinLevel()));
                  changed = true;
               }
            }
         }
      }
      data.putBoolean("ImportRepair55", true);
      return changed;
   }

   /** Repairs books polluted by provider NONE/EMPTY sentinel entries. */
   private static boolean removeInvalidProviderSentinels(ItemStack master) {
      CompoundTag value = root(master);
      CompoundTag pages = value.getCompound("Pages");
      boolean changed = false;
      List<String> removePages = new ArrayList<>();
      for (String pageKey : new ArrayList<>(pages.getAllKeys())) {
         CompoundTag p = pages.getCompound(pageKey);
         for (String compoundKey : List.of("LearnedSpells", "NaturalLevels", "Casts", "Purchases", "PurchaseLedgers")) {
            CompoundTag entries = p.getCompound(compoundKey);
            for (String key : new ArrayList<>(entries.getAllKeys())) {
               if (invalidSentinel(ResourceLocation.tryParse(key))) { entries.remove(key); changed = true; }
            }
            p.put(compoundKey, entries);
         }
         for (String listKey : List.of("DiscoveredSpells", "Favourites", "ActiveLoadout", "ActiveLoadoutSlots")) {
            ListTag old = p.getList(listKey, Tag.TAG_STRING), clean = new ListTag();
            for (Tag raw : old) {
               if (!invalidSentinel(ResourceLocation.tryParse(raw.getAsString()))) clean.add(raw.copy());
               else changed = true;
            }
            p.put(listKey, clean);
         }
         ListTag sources = p.getList("Sources", Tag.TAG_COMPOUND), cleanSources = new ListTag();
         for (Tag raw : sources) if (raw instanceof CompoundTag source) {
            ListTag indexed = source.getList("Spells", Tag.TAG_STRING), cleanIndexed = new ListTag();
            for (Tag spell : indexed) {
               if (!invalidSentinel(ResourceLocation.tryParse(spell.getAsString()))) cleanIndexed.add(spell.copy());
               else changed = true;
            }
            if (indexed.isEmpty() || !cleanIndexed.isEmpty()) {
               CompoundTag copy = source.copy(); copy.put("Spells", cleanIndexed); cleanSources.add(copy);
            } else changed = true;
         }
         p.put("Sources", cleanSources);
         boolean attunedCore = value.getInt("ConvergenceRitualVersion") >= 1
            && p.getBoolean("ConvergenceAttuned")
            && (com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.CORE_SCHOOLS
               .contains(ResourceLocation.tryParse(pageKey)) || value.getList("RuneAttunedSchools",Tag.TAG_STRING).stream().anyMatch(t->t.getAsString().equals(pageKey)));
         if (p.getCompound("LearnedSpells").isEmpty() && p.getList("DiscoveredSpells", Tag.TAG_STRING).isEmpty()
               && cleanSources.isEmpty() && !attunedCore) removePages.add(pageKey);
      }
      for (String page : removePages) { pages.remove(page); changed = true; }
      CompoundTag payloads = value.getCompound("ExternalSpellPayloads");
      for (String key : new ArrayList<>(payloads.getAllKeys())) {
         if (invalidSentinel(ResourceLocation.tryParse(key))) { payloads.remove(key); changed = true; }
      }
      if (changed && value.contains("ActiveSchool", Tag.TAG_STRING)
            && !pages.contains(value.getString("ActiveSchool"), Tag.TAG_COMPOUND)) value.remove("ActiveSchool");
      return changed;
   }

   private static boolean invalidSentinel(ResourceLocation id) {
      return id == null || "none".equalsIgnoreCase(id.getPath()) || "empty".equalsIgnoreCase(id.getPath());
   }

   /** Exact item ids proven to have carried this spell when they were absorbed. */
   public static List<ResourceLocation> sourceItemsForSpell(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag value = pageOrNull(master, school);
      if (value == null || spell == null) return List.of();
      Set<ResourceLocation> result = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
      for (Tag raw : value.getList("Sources", Tag.TAG_COMPOUND)) {
         if (!(raw instanceof CompoundTag entry) || !entry.contains("SourceItem", Tag.TAG_STRING)) continue;
         boolean matches = false;
         for (Tag indexed : entry.getList("Spells", Tag.TAG_STRING)) {
            if (spell.toString().equals(indexed.getAsString())) { matches = true; break; }
         }
         if (matches) {
            ResourceLocation item = ResourceLocation.tryParse(entry.getString("SourceItem"));
            if (item != null) result.add(item);
         }
      }
      return List.copyOf(result);
   }

   /** Returns true once, allowing completion celebrations to survive reloads. */
   public static boolean markSchoolCompletionCelebrated(ItemStack master, ResourceLocation school) {
      CompoundTag value = page(master, school);
      if (value.getBoolean("CompletionCelebrated")) return false;
      value.putBoolean("CompletionCelebrated", true);
      return true;
   }

   public static int learnSpell(ItemStack master, ResourceLocation school, ResourceLocation spell, int level) {
      CompoundTag learned = page(master, school).getCompound("LearnedSpells");
      int old = learned.getInt(spell.toString());
      int next = Math.max(old, Math.max(1, level));
      learned.putInt(spell.toString(), next);
      return next;
   }

   public static int learnNaturalSpell(ItemStack master, ResourceLocation school, ResourceLocation spell, int level) {
      CompoundTag p = page(master, school);
      CompoundTag natural = p.getCompound("NaturalLevels");
      natural.putInt(spell.toString(), Math.max(natural.getInt(spell.toString()), Math.max(1, level)));
      p.put("NaturalLevels", natural);
      return learnSpell(master, school, spell, level);
   }

   /** Reveals a catalog inscription without granting a castable spell level. */
   public static boolean discoverSpell(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag p = page(master, school);
      ListTag discovered = p.getList("DiscoveredSpells", Tag.TAG_STRING);
      String id = spell.toString();
      for (Tag tag : discovered) if (id.equals(tag.getAsString())) return false;
      discovered.add(StringTag.valueOf(id));
      p.put("DiscoveredSpells", discovered);
      return true;
   }

   public static boolean isDiscovered(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      if (spellLevel(master, school, spell) > 0) return true;
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return false;
      String id = spell.toString();
      for (Tag tag : p.getList("DiscoveredSpells", Tag.TAG_STRING))
         if (id.equals(tag.getAsString())) return true;
      return false;
   }

   /** All inscription ids persisted on a page. The client catalog uses this
    * authoritative list as well as the live registry, so a spell that was
    * genuinely absorbed cannot disappear merely because an addon registered
    * its client metadata late or reports an inconsistent school instance. */
   public static Set<ResourceLocation> discoveredSpells(ItemStack master, ResourceLocation school) {
      LinkedHashSet<ResourceLocation> result = new LinkedHashSet<>();
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return result;
      for (Tag tag : p.getList("DiscoveredSpells", Tag.TAG_STRING)) {
         ResourceLocation id = ResourceLocation.tryParse(tag.getAsString());
         if (id != null) result.add(id);
      }
      return result;
   }

   /** Remove malformed/duplicate references; unavailable providers are dormant knowledge. */
   public static int pruneDiscoveries(ItemStack master, ResourceLocation school) {
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return 0;
      ListTag old = p.getList("DiscoveredSpells", Tag.TAG_STRING);
      LinkedHashSet<ResourceLocation> valid = new LinkedHashSet<>();
      for (Tag tag : old) {
         ResourceLocation id = ResourceLocation.tryParse(tag.getAsString());
         if (!invalidSentinel(id)) valid.add(id);
      }
      int removed = Math.max(0, old.size() - valid.size());
      if (removed > 0) {
         ListTag replacement = new ListTag();
         valid.stream().sorted(Comparator.comparing(ResourceLocation::toString))
            .forEach(id -> replacement.add(StringTag.valueOf(id.toString())));
         p.put("DiscoveredSpells", replacement);
      }
      return removed;
   }

   public static int naturalLevel(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag p = pageOrNull(master, school);
      return p == null ? 0 : Math.max(0, p.getCompound("NaturalLevels").getInt(spell.toString()));
   }

   public static void recordPurchase(ItemStack master, ResourceLocation school, ResourceLocation spell, int from, int to, int cost) {
      CompoundTag p = page(master, school);
      CompoundTag ledgers = p.getCompound("PurchaseLedgers");
      ListTag entries = ledgers.getList(spell.toString(), Tag.TAG_COMPOUND);
      if (from > 0 && entries.isEmpty() && naturalLevel(master, school, spell) <= 0) {
         CompoundTag natural = p.getCompound("NaturalLevels");
         natural.putInt(spell.toString(), from);
         p.put("NaturalLevels", natural);
      }
      CompoundTag entry = new CompoundTag();
      entry.putInt("From", Math.max(0, from)); entry.putInt("To", Math.max(1, to)); entry.putInt("Cost", Math.max(0, cost));
      entries.add(entry); ledgers.put(spell.toString(), entries); p.put("PurchaseLedgers", ledgers);
   }

   public static int refundableSpent(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return 0;
      long total = 0;
      for (Tag tag : p.getCompound("PurchaseLedgers").getList(spell.toString(), Tag.TAG_COMPOUND))
         if (tag instanceof CompoundTag entry) total += Math.max(0, entry.getInt("Cost"));
      return (int)Math.min(Integer.MAX_VALUE, total);
   }

   public static int refundPurchases(ItemStack master, ResourceLocation school, ResourceLocation spell, int percent) {
      if (!BookFinancialState.supported(master)) return -1;
      int spent = refundableSpent(master, school, spell);
      if (spent <= 0) return 0;
      int refund = (int)Math.min(Integer.MAX_VALUE, (long)spent * Math.max(0, Math.min(100, percent)) / 100L);
      if ((long)insight(master) + refund > Integer.MAX_VALUE) return -1;
      ItemStack staged = master.copy();
      CompoundTag p = page(staged, school);
      CompoundTag ledgers = p.getCompound("PurchaseLedgers"); ledgers.remove(spell.toString()); p.put("PurchaseLedgers", ledgers);
      CompoundTag learned = p.getCompound("LearnedSpells");
      int natural = naturalLevel(master, school, spell);
      if (natural > 0) learned.putInt(spell.toString(), natural); else learned.remove(spell.toString());
      p.put("LearnedSpells", learned);
      addInsight(staged, refund, "Respec " + spell.getPath());
      master.setTag(staged.getTag().copy());
      return refund;
   }

   public static int spellLevel(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      if(!SchoolAttunement.accessible(master,school))return 0;
      CompoundTag page = pageOrNull(master, school);
      return page == null ? 0 : page.getCompound("LearnedSpells").getInt(spell.toString());
   }

   public static int insight(ItemStack master) {
      CompoundTag value = rootOrNull(master);
      return value == null ? 0 : Math.max(0, value.getInt("ArcaneInsight"));
   }

   public static void setInsight(ItemStack master, int amount) {
      if (!BookFinancialState.supported(master)) return;
      root(master).putInt("ArcaneInsight", Math.max(0, amount));
   }

   public static void setSpellLevel(ItemStack master, ResourceLocation school, ResourceLocation spell, int level) {
      CompoundTag learned = page(master, school).getCompound("LearnedSpells");
      if (level <= 0) learned.remove(spell.toString()); else learned.putInt(spell.toString(), level);
      page(master, school).put("LearnedSpells", learned);
   }

   public static void clearPurchaseLedger(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag p = page(master, school), ledgers = p.getCompound("PurchaseLedgers");
      ledgers.remove(spell.toString()); p.put("PurchaseLedgers", ledgers);
   }

   public static int addInsight(ItemStack master, int amount) {
      int current = insight(master);
      if (amount <= 0 || !BookFinancialState.supported(master)) return current;
      int next = (int)Math.min(Integer.MAX_VALUE, (long)current + amount);
      root(master).putInt("ArcaneInsight", next);
      return next;
   }

   public static int addInsight(ItemStack master, int amount, String reason) {
      int before = insight(master), next = addInsight(master, amount);
      if (next > before) recordInsight(master, next - before, reason);
      return next;
   }

   /** Exact transactional credit: callers keep their source item/reward if the full value cannot fit. */
   public static boolean tryAddInsightExact(ItemStack master, int amount, String reason) {
      if (amount <= 0 || !BookFinancialState.supported(master)
         || (long)insight(master) + amount > Integer.MAX_VALUE) return false;
      try {
         CompoundTag before = master.save(new CompoundTag());
         ItemStack staged = master.copy();
         if (!before.equals(staged.save(new CompoundTag()))) return false;
         int expected = insight(master) + amount;
         if (addInsight(staged, amount, reason) != expected || insight(staged) != expected
            || !before.equals(master.save(new CompoundTag()))) return false;
         master.setTag(staged.getTag().copy());
         return true;
      } catch (RuntimeException | LinkageError unavailableProvider) { return false; }
   }

   public static boolean spendInsight(ItemStack master, int amount) {
      // root() deliberately returns a detached compound for unsupported saved data.
      // Never report a successful debit unless the addressed book can retain it.
      if (amount < 0 || !BookFinancialState.supported(master) || insight(master) < amount) return false;
      root(master).putInt("ArcaneInsight", insight(master) - amount);
      return true;
   }

   public static boolean spendInsight(ItemStack master, int amount, String reason) {
      if (!spendInsight(master, amount)) return false;
      if (amount > 0) recordInsight(master, -amount, reason);
      return true;
   }


   private static void recordInsight(ItemStack master, int amount, String reason) {
      ListTag history = root(master).getList("InsightHistory", Tag.TAG_COMPOUND);
      CompoundTag entry = new CompoundTag();
      entry.putInt("Amount", amount); entry.putString("Reason", reason == null ? "Arcane transaction" : reason);
      history.add(entry); while (history.size() > 12) history.remove(0);
      root(master).put("InsightHistory", history);
   }

   public static List<InsightEntry> insightHistory(ItemStack master) {
      CompoundTag value = rootOrNull(master); if (value == null) return List.of();
      List<InsightEntry> result = new ArrayList<>();
      var history=value.getList("InsightHistory",Tag.TAG_COMPOUND);
      for(int i=Math.max(0,history.size()-12);i<history.size();i++){
         var entry=history.getCompound(i);
         if(entry.contains("Amount",Tag.TAG_INT) && entry.contains("Reason",Tag.TAG_STRING))result.add(new InsightEntry(entry.getInt("Amount"),entry.getString("Reason")));
      }
      return result;
   }

   public record InsightEntry(int amount, String reason) {}

   public static Map<ResourceLocation, Integer> learnedSpells(ItemStack master, ResourceLocation school) {
      Map<ResourceLocation, Integer> out = new LinkedHashMap();
      if(!SchoolAttunement.accessible(master,school))return out;
      CompoundTag page = pageOrNull(master, school);
      if (page == null) {
         return out;
      }
      CompoundTag learned = page.getCompound("LearnedSpells");

      for(String key : learned.getAllKeys()) {
         ResourceLocation id = ResourceLocation.tryParse(key);
         if (id != null) {
            out.put(id, learned.getInt(key));
         }
      }

      return out;
   }

   public static Set<ResourceLocation> favouriteSpells(ItemStack master, ResourceLocation school) {
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return Set.of();
      LinkedHashSet<ResourceLocation> result = new LinkedHashSet<>();
      for (Tag tag : p.getList("Favourites", Tag.TAG_STRING)) {
         ResourceLocation id = ResourceLocation.tryParse(tag.getAsString());
         if (id != null && spellLevel(master, school, id) > 0) result.add(id);
      }
      return result;
   }

   public static boolean setFavourite(ItemStack master, ResourceLocation school, ResourceLocation spell, boolean favourite) {
      if (spellLevel(master, school, spell) <= 0) return false;
      LinkedHashSet<ResourceLocation> values = new LinkedHashSet<>(favouriteSpells(master, school));
      boolean changed = favourite ? values.add(spell) : values.remove(spell);
      if (!changed) return false;
      ListTag list = new ListTag();
      values.stream().sorted(Comparator.comparing(ResourceLocation::toString))
         .forEach(id -> list.add(StringTag.valueOf(id.toString())));
      page(master, school).put("Favourites", list);
      return true;
   }

   /** Removes stale favourite IDs after a spell is removed, disabled, or repaired. */
   public static int pruneFavourites(ItemStack master, ResourceLocation school) {
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return 0;
      ListTag old = p.getList("Favourites", Tag.TAG_STRING);
      LinkedHashSet<ResourceLocation> valid = new LinkedHashSet<>(favouriteSpells(master, school));
      int removed = Math.max(0, old.size() - valid.size());
      if (removed > 0) {
         ListTag replacement = new ListTag();
         valid.stream().sorted(Comparator.comparing(ResourceLocation::toString))
            .forEach(id -> replacement.add(StringTag.valueOf(id.toString())));
         p.put("Favourites", replacement);
      }
      return removed;
   }

   public static List<String> pageIds(ItemStack master) {
      return schools(master).stream().map(ResourceLocation::toString).sorted().toList();
   }

   /** Deterministic page navigation shared by keys, UI arrows, and tests. */
   public static ResourceLocation schoolAtOffset(ItemStack master, ResourceLocation current, int direction) {
      List<ResourceLocation> pages = new ArrayList<>(schools(master));
      if (pages.isEmpty()) return null;
      int index = current == null ? (direction < 0 ? 0 : -1) : pages.indexOf(current);
      if (index < 0) index = direction < 0 ? 0 : -1;
      return pages.get(Math.floorMod(index + (direction < 0 ? -1 : 1), pages.size()));
   }

   public static int rememberSpell(ItemStack master, ResourceLocation school, ResourceLocation spell, int level) {
      return learnSpell(master, school, spell, level);
   }

   public static List<ResourceLocation> activeLoadout(ItemStack master, ResourceLocation school) {
      return activeLoadoutSlots(master, school).stream().filter(java.util.Objects::nonNull).toList();
   }

   public static ResourceLocation selectedNativeSpell(ItemStack master, ResourceLocation school) {
      List<ResourceLocation> nativeSpells = activeLoadout(master, school).stream()
         .filter(MagicProviderRegistry::canCastNatively).toList();
      if (nativeSpells.isEmpty()) return null;
      CompoundTag p = pageOrNull(master, school);
      ResourceLocation selected = p == null ? null : ResourceLocation.tryParse(p.getString("SelectedNativeSpell"));
      return nativeSpells.contains(selected) ? selected : nativeSpells.get(0);
   }

   public static ResourceLocation cycleNativeSpell(ItemStack master, ResourceLocation school, int direction) {
      List<ResourceLocation> nativeSpells = activeLoadout(master, school).stream()
         .filter(MagicProviderRegistry::canCastNatively).toList();
      if (nativeSpells.isEmpty()) return null;
      ResourceLocation current = selectedNativeSpell(master, school);
      int index = Math.max(0, nativeSpells.indexOf(current));
      ResourceLocation next = nativeSpells.get(Math.floorMod(index + (direction < 0 ? -1 : 1), nativeSpells.size()));
      page(master, school).putString("SelectedNativeSpell", next.toString());
      return next;
   }

   /** Ten casting positions. Learned spells are kept packed so Iron and action-bar slot indices agree. */
   public static List<ResourceLocation> activeLoadoutSlots(ItemStack master, ResourceLocation school) {
      CompoundTag p = pageOrNull(master, school);
      List<ResourceLocation> out = new ArrayList<>(java.util.Collections.nCopies(DEFAULT_ACTIVE_LOADOUT_LIMIT, null));
      if (p == null) return out;
      ListTag list = p.contains("ActiveLoadoutSlots", Tag.TAG_LIST)
         ? p.getList("ActiveLoadoutSlots", Tag.TAG_STRING) : p.getList("ActiveLoadout", Tag.TAG_STRING);
      int slot = 0;
      boolean dormant = false;
      for(Tag t : list) {
         if (slot >= DEFAULT_ACTIVE_LOADOUT_LIMIT) break;
         ResourceLocation id = ResourceLocation.tryParse(t.getAsString());
         if (id != null && spellLevel(master, school, id) > 0
            && validForPage(id, school) && !out.contains(id)) out.set(slot, id);
         else if (!invalidSentinel(id) && spellLevel(master, school, id) > 0
               && !validForPage(id, school)) dormant = true;
         slot++;
      }
      // Dormant references retain their saved order without leaving holes in
      // Iron's live casting container. They reappear when their provider returns.
      if (dormant) {
         List<ResourceLocation> live = out.stream().filter(java.util.Objects::nonNull).toList();
         out = new ArrayList<>(live);
         while (out.size() < DEFAULT_ACTIVE_LOADOUT_LIMIT) out.add(null);
      }
      return out;
   }

   private static boolean writeActiveSlots(ItemStack master, ResourceLocation school, List<ResourceLocation> slots) {
      return writeActiveSlots(master, school, slots, false);
   }

   private static boolean writeActiveSlots(ItemStack master, ResourceLocation school, List<ResourceLocation> slots, boolean retainDormant) {
      ListTag positioned = new ListTag();
      ListTag compact = new ListTag();
      LinkedHashSet<ResourceLocation> seen = new LinkedHashSet<>();
      for (ResourceLocation id : slots) {
         if (compact.size() >= DEFAULT_ACTIVE_LOADOUT_LIMIT) break;
         boolean valid = !invalidSentinel(id) && seen.add(id) && spellLevel(master, school, id) > 0
            && (retainDormant || validForPage(id, school));
         if (valid) compact.add(StringTag.valueOf(id.toString()));
      }
      for (Tag value : compact) positioned.add(StringTag.valueOf(value.getAsString()));
      while (positioned.size() < DEFAULT_ACTIVE_LOADOUT_LIMIT) positioned.add(StringTag.valueOf(""));
      CompoundTag p = page(master, school);
      p.put("ActiveLoadoutSlots", positioned);
      p.put("ActiveLoadout", compact);
      return true;
   }

   /** Repair references without deleting owned entries from temporarily unavailable providers. */
   public static int sanitizeActiveLoadout(ItemStack master, ResourceLocation school) {
      CompoundTag p = pageOrNull(master, school);
      if (p == null) return 0;
      ListTag raw = p.contains("ActiveLoadoutSlots", Tag.TAG_LIST)
         ? p.getList("ActiveLoadoutSlots", Tag.TAG_STRING) : p.getList("ActiveLoadout", Tag.TAG_STRING);
      List<ResourceLocation> clean = new ArrayList<>();
      LinkedHashSet<ResourceLocation> seen = new LinkedHashSet<>();
      int removed = 0;
      for (int slot = 0; slot < raw.size(); slot++) {
         String value = raw.getString(slot);
         if (value.isEmpty()) continue;
         ResourceLocation id = ResourceLocation.tryParse(value);
         boolean valid = slot < DEFAULT_ACTIVE_LOADOUT_LIMIT && !invalidSentinel(id) && seen.add(id)
            && spellLevel(master, school, id) > 0;
         if (valid) clean.add(id); else removed++;
      }
      boolean hasGap = false;
      boolean sawEmpty = false;
      for (Tag value : raw) {
         if (value.getAsString().isEmpty()) sawEmpty = true;
         else if (sawEmpty) { hasGap = true; break; }
      }
      if (removed > 0 || hasGap || !p.contains("ActiveLoadoutSlots", Tag.TAG_LIST)) writeActiveSlots(master, school, clean, true);
      return removed;
   }

   public static boolean setActiveLoadout(ItemStack master, ResourceLocation school, Collection<ResourceLocation> spells, int maxSlots) {
      if (maxSlots < 1) {
         return false;
      } else {
         LinkedHashSet<ResourceLocation> unique = new LinkedHashSet();

         for(ResourceLocation spell : spells) {
            if (spell != null && spellLevel(master, school, spell) > 0
               && validForPage(spell, school)) {
               unique.add(spell);
            }

            if (unique.size() >= maxSlots) {
               break;
            }
         }

         List<ResourceLocation> slots = new ArrayList<>(java.util.Collections.nCopies(DEFAULT_ACTIVE_LOADOUT_LIMIT, null));
         int i = 0;
         for (ResourceLocation id : unique) slots.set(i++, id);
         return writeActiveSlots(master, school, slots);
      }
   }

   public static boolean validForPage(ResourceLocation spell, ResourceLocation school) {
      if (spell == null || school == null) return false;
      if (MagicProviderRegistry.owns(spell)) return MagicProviderRegistry.validForPage(spell, school);
      return GrimoireCatalog.valid(GrimoireCatalog.exactIronSpell(spell), school);
   }

   public static boolean addToActiveLoadout(ItemStack master, ResourceLocation school, ResourceLocation spell, int maxSlots) {
      if (spellLevel(master, school, spell) <= 0) {
         return false;
      } else {
         List<ResourceLocation> current = new ArrayList<>(activeLoadoutSlots(master, school));
         if (current.contains(spell)) {
            return true;
         } else if (activeLoadout(master, school).size() >= maxSlots) {
            return false;
         } else {
            int empty = current.indexOf(null);
            if (empty < 0) return false;
            current.set(empty, spell);
            return writeActiveSlots(master, school, current);
         }
      }
   }

   public static boolean removeFromActiveLoadout(ItemStack master, ResourceLocation school, ResourceLocation spell, int maxSlots) {
      List<ResourceLocation> current = new ArrayList<>(activeLoadoutSlots(master, school));
      int slot = current.indexOf(spell);
      if (slot < 0) return false;
      current.remove(slot);
      return writeActiveSlots(master, school, current);
   }

   public static boolean reorderActiveLoadout(ItemStack master, ResourceLocation school, int from, int to) {
      List<ResourceLocation> current = new ArrayList<>(activeLoadoutSlots(master, school));
      if (from < 0 || to < 0 || from >= DEFAULT_ACTIVE_LOADOUT_LIMIT || to >= DEFAULT_ACTIVE_LOADOUT_LIMIT
         || current.get(from) == null) return false;
      if (from == to) return false;
      ResourceLocation moved = current.remove(from);
      int occupied = (int) current.stream().filter(java.util.Objects::nonNull).count();
      current.add(Math.min(to, occupied), moved);
      return writeActiveSlots(master, school, current);
   }

   public static void markUnresolved(ItemStack master, ResourceLocation school, boolean unresolved) {
      page(master, school).putBoolean("Unresolved", unresolved);
   }

   public static boolean isUnresolved(ItemStack master, ResourceLocation school) {
      CompoundTag page = pageOrNull(master, school);
      return page != null && page.getBoolean("Unresolved");
   }

   public static int upgradeSpell(ItemStack master, ResourceLocation school, ResourceLocation spell, int targetLevel) {
      return learnSpell(master, school, spell, targetLevel);
   }

   public static int recordCast(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      if (spellLevel(master, school, spell) <= 0) {
         return 0;
      }
      CompoundTag page = page(master, school);
      CompoundTag casts = page.getCompound("Casts");
      int next = casts.getInt(spell.toString()) >= Integer.MAX_VALUE ? Integer.MAX_VALUE
         : Math.max(0, casts.getInt(spell.toString())) + 1;
      casts.putInt(spell.toString(), next);
      page.put("Casts", casts);
      return next;
   }

   public static int castCount(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      CompoundTag page = pageOrNull(master, school);
      return page == null ? 0 : Math.max(0, page.getCompound("Casts").getInt(spell.toString()));
   }

   public static int schoolCasts(ItemStack master, ResourceLocation school) {
      CompoundTag page = pageOrNull(master, school);
      if (page == null) {
         return 0;
      }
      CompoundTag casts = page.getCompound("Casts");
      long total = 0;
      for (String key : casts.getAllKeys()) {
         total += Math.max(0, casts.getInt(key));
         if (total >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
      }
      return (int)total;
   }

   public static int totalCasts(ItemStack master) {
      long total = 0;
      for (ResourceLocation school : schools(master)) {
         total += schoolCasts(master, school);
         if (total >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
      }
      return (int)total;
   }

   /** Advances the anti-spam casting study meter and returns earned Insight. */
   public static int recordInsightCast(ItemStack master, long gameTime) {
      return recordInsightCast(master, gameTime, 1);
   }

   public static int recordInsightCast(ItemStack master, long gameTime, int studyPoints) {
      CompoundTag value = root(master);
      long last = value.getLong("LastInsightCastTick");
      int minimum = ArcaneHorizonsConfig.INSIGHT_CAST_MIN_TICKS.get();
      long elapsed = gameTime - last;
      if (last > 0 && elapsed >= 0 && elapsed < minimum) return 0;
      value.putLong("LastInsightCastTick", gameTime);
      long advanced = (long)Math.max(0, value.getInt("InsightCastProgress")) + Math.max(0, studyPoints);
      int progress = (int)Math.min(Integer.MAX_VALUE, advanced);
      int required = Math.max(1, ArcaneHorizonsConfig.CASTS_PER_INSIGHT.get());
      int earned = progress / required;
      value.putInt("InsightCastProgress", progress % required);
      if (earned > 0) addInsight(master, earned, "Spellcasting study");
      return earned;
   }

   public static int insightCastProgress(ItemStack master) {
      CompoundTag value = rootOrNull(master);
      return value == null ? 0 : Math.max(0, value.getInt("InsightCastProgress"));
   }

   public static int masteryRank(int casts) {
      int rank = 0;
      for (int threshold : ArcaneHorizonsConfig.masteryThresholds()) {
         if (casts < threshold) break;
         rank++;
      }
      return Math.min(rank, ArcaneHorizonsConfig.masteryThresholds().length);
   }

   public static int nextMasteryThreshold(int casts) {
      for (int threshold : ArcaneHorizonsConfig.masteryThresholds()) {
         if (threshold > casts) return threshold;
      }
      return -1;
   }

   public static int masteryThreshold(int rank) {
      int[] thresholds = ArcaneHorizonsConfig.masteryThresholds();
      return rank <= 0 || thresholds.length == 0 ? 0 : thresholds[Math.min(rank - 1, thresholds.length - 1)];
   }

   public static void setActiveSchool(ItemStack master, ResourceLocation school) {
      page(master, school);
      root(master).putString("ActiveSchool", school.toString());
   }

   public static ResourceLocation activeSchool(ItemStack master) {
      CompoundTag root = rootOrNull(master);
      return root == null ? null : ResourceLocation.tryParse(root.getString("ActiveSchool"));
   }
}
