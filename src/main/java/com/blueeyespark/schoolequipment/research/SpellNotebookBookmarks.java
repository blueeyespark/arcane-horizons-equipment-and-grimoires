package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** World/player-owned snapshots of previously observed patterns. Never cast or reward authority. */
public final class SpellNotebookBookmarks extends SavedData {
    public static final int VERSION = 2, MAX_PINS = 8, MAX_PLAYERS = 2048, MAX_NOTE = 160;
    public static final String STORAGE_NAME = "arcane_horizons_spell_bookmarks";
    private record Key(List<ResourceLocation> spells, ResourceLocation dimension) {
        private Key { spells = List.copyOf(spells); Objects.requireNonNull(dimension); }
    }
    private final Map<UUID, LinkedHashMap<Key, SpellCombinationNotebook.Pattern>> players = new HashMap<>();
    private final Map<UUID, Map<Key, String>> notes = new HashMap<>();
    private CompoundTag preserved;

    public static SpellNotebookBookmarks get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(SpellNotebookBookmarks::load,
                SpellNotebookBookmarks::new, STORAGE_NAME);
    }
    public boolean readOnly() { return preserved != null; }
    /** Canonical single-line personal prose only; not a claim of verified spell interaction. */
    public static String cleanNote(String text) {
        Objects.requireNonNull(text);
        StringBuilder clean = new StringBuilder();
        for (int i=0;i<text.length() && clean.length()<MAX_NOTE;i++) {
            char c=text.charAt(i);
            if(c=='\u00a7'){if(i+1<text.length())i++;clean.append(' ');continue;}
            clean.append(Character.isISOControl(c) || Character.isSurrogate(c)
                    || Character.getType(c)==Character.FORMAT || Character.getType(c)==Character.LINE_SEPARATOR
                    || Character.getType(c)==Character.PARAGRAPH_SEPARATOR ? ' ' : c);
        }
        return clean.toString().strip();
    }
    private static boolean validNote(String text) {
        return text != null && text.length()<=MAX_NOTE && text.equals(cleanNote(text));
    }
    public String note(UUID player, SpellCombinationNotebook.Pattern pattern) {
        Objects.requireNonNull(player);Objects.requireNonNull(pattern);
        if(readOnly())return "";
        return notes.getOrDefault(player,Map.of()).getOrDefault(key(pattern),"");
    }
    /** Compare both immutable saved evidence and prior prose before applying an edit. No implicit pin. */
    public boolean annotate(UUID player, SpellCombinationNotebook.Pattern pattern, String expectedNote, String newNote) {
        Objects.requireNonNull(player);Objects.requireNonNull(pattern);
        if(readOnly() || !validNote(expectedNote) || !validNote(newNote))return false;
        var pins=players.get(player);Key key=key(pattern);
        if(pins==null || !pattern.equals(pins.get(key)) || !note(player,pattern).equals(expectedNote))return false;
        if(expectedNote.equals(newNote))return true;
        if(newNote.isEmpty()) {
            var ownerNotes=notes.get(player);
            if(ownerNotes!=null){ownerNotes.remove(key);if(ownerNotes.isEmpty())notes.remove(player);}
        } else notes.computeIfAbsent(player,ignored->new HashMap<>()).put(key,newNote);
        setDirty();return true;
    }
    public List<SpellCombinationNotebook.Pattern> rows(UUID player) {
        Objects.requireNonNull(player);
        var pins = players.get(player);
        return readOnly() || pins == null ? List.of() : List.copyOf(pins.values());
    }
    /** Remaining pins for this player; a full owner roster still permits an existing owner's free slots. */
    public int capacity(UUID player) {
        Objects.requireNonNull(player);
        if (readOnly()) return 0;
        var pins = players.get(player);
        return pins == null ? (players.size() >= MAX_PLAYERS ? 0 : MAX_PINS) : MAX_PINS - pins.size();
    }
    public boolean pin(UUID player, SpellCombinationNotebook.Pattern pattern) {
        Objects.requireNonNull(player); Objects.requireNonNull(pattern);
        if (readOnly() || capacity(player) == 0) return false;
        try { pattern.spells().forEach(spell -> id(spell.toString())); id(pattern.dimension().toString()); }
        catch (IllegalArgumentException invalid) { return false; }
        var key = key(pattern);
        var pins = players.get(player);
        if (pins != null && pins.containsKey(key)) return false;
        players.computeIfAbsent(player, ignored -> new LinkedHashMap<>()).put(key, pattern);
        setDirty(); return true;
    }
    /** Only stable sequence/dimension identity matters; newer observations do not rewrite a saved snapshot. */
    public boolean remove(UUID player, SpellCombinationNotebook.Pattern pattern) {
        Objects.requireNonNull(player); Objects.requireNonNull(pattern);
        if (readOnly()) return false;
        var pins = players.get(player);
        if (pins == null || pins.remove(key(pattern)) == null) return false;
        var ownerNotes=notes.get(player);
        if(ownerNotes!=null){ownerNotes.remove(key(pattern));if(ownerNotes.isEmpty())notes.remove(player);}
        if (pins.isEmpty()) players.remove(player);
        setDirty(); return true;
    }
    private static Key key(SpellCombinationNotebook.Pattern pattern) { return new Key(pattern.spells(), pattern.dimension()); }

    @Override public CompoundTag save(CompoundTag root) {
        if (readOnly()) return preserved.copy();
        root.putInt("Version", VERSION);
        ListTag owners = new ListTag();
        players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(owner -> {
            CompoundTag entry = new CompoundTag(); entry.putUUID("Player", owner.getKey());
            ListTag pins = new ListTag(); owner.getValue().values().forEach(pattern -> {
                CompoundTag saved=savePattern(pattern);saved.putString("Note",note(owner.getKey(),pattern));pins.add(saved);
            });
            entry.put("Pins", pins); owners.add(entry);
        });
        root.put("Players", owners); return root;
    }
    private static CompoundTag savePattern(SpellCombinationNotebook.Pattern pattern) {
        CompoundTag tag = new CompoundTag(); ListTag spells = new ListTag();
        pattern.spells().forEach(id -> spells.add(StringTag.valueOf(id.toString())));
        tag.put("Spells", spells); tag.putIntArray("Gaps", pattern.gaps());
        tag.putInt("Observations", pattern.observations()); tag.putLong("LatestTick", pattern.latestTick());
        tag.putString("Dimension", pattern.dimension().toString()); return tag;
    }
    public static SpellNotebookBookmarks load(CompoundTag root) {
        var data = new SpellNotebookBookmarks();
        try {
            if (!root.getAllKeys().equals(Set.of("Version", "Players"))
                    || !root.contains("Version", Tag.TAG_INT) || root.getInt("Version") < 1 || root.getInt("Version") > VERSION
                    || !list(root, "Players", Tag.TAG_COMPOUND)) throw new IllegalArgumentException("Bookmark schema");
            ListTag owners = root.getList("Players", Tag.TAG_COMPOUND);
            if (owners.size() > MAX_PLAYERS) throw new IllegalArgumentException("Bookmark owners");
            for (Tag rawOwner : owners) {
                CompoundTag owner = (CompoundTag)rawOwner;
                if (!owner.getAllKeys().equals(Set.of("Player", "Pins")) || !owner.hasUUID("Player")
                        || !list(owner, "Pins", Tag.TAG_COMPOUND)) throw new IllegalArgumentException("Bookmark owner");
                UUID player = owner.getUUID("Player");
                if (data.players.containsKey(player)) throw new IllegalArgumentException("Duplicate bookmark owner");
                ListTag rows = owner.getList("Pins", Tag.TAG_COMPOUND);
                if (rows.size() > MAX_PINS) throw new IllegalArgumentException("Bookmark capacity");
                LinkedHashMap<Key, SpellCombinationNotebook.Pattern> pins = new LinkedHashMap<>();
                for (Tag rawPin : rows) {
                    CompoundTag row=(CompoundTag)rawPin;
                    var pattern = loadPattern(row, root.getInt("Version"));
                    if (pins.putIfAbsent(key(pattern), pattern) != null) throw new IllegalArgumentException("Duplicate bookmark");
                    if(root.getInt("Version")>=2){
                        if(!row.contains("Note",Tag.TAG_STRING) || !validNote(row.getString("Note")))throw new IllegalArgumentException("Bookmark annotation");
                        if(!row.getString("Note").isEmpty())data.notes.computeIfAbsent(player,ignored->new HashMap<>()).put(key(pattern),row.getString("Note"));
                    }
                }
                data.players.put(player, pins);
            }
        } catch (RuntimeException invalid) {
            data.players.clear();data.notes.clear(); data.preserved = root.copy();
        }
        return data;
    }
    private static boolean list(CompoundTag tag, String key, int type) {
        return tag.get(key) instanceof ListTag list && (list.isEmpty() || list.getElementType() == type);
    }
    private static ResourceLocation id(String value) {
        if (value.length() > 192) throw new IllegalArgumentException("Bookmark identifier bound");
        ResourceLocation id = ResourceLocation.tryParse(value);
        // Require explicit canonical namespace:path, not implicit minecraft or empty path normalization.
        if (id == null || id.getPath().isEmpty() || !id.toString().equals(value)) throw new IllegalArgumentException("Bookmark identifier");
        return id;
    }
    private static SpellCombinationNotebook.Pattern loadPattern(CompoundTag tag, int version) {
        if (!tag.getAllKeys().equals(version>=2 ? Set.of("Spells", "Gaps", "Observations", "LatestTick", "Dimension", "Note")
                    : Set.of("Spells", "Gaps", "Observations", "LatestTick", "Dimension"))
                || !list(tag, "Spells", Tag.TAG_STRING) || !tag.contains("Gaps", Tag.TAG_INT_ARRAY)
                || !tag.contains("Observations", Tag.TAG_INT) || !tag.contains("LatestTick", Tag.TAG_LONG)
                || !tag.contains("Dimension", Tag.TAG_STRING)) throw new IllegalArgumentException("Bookmark pattern schema");
        ListTag spellTags = tag.getList("Spells", Tag.TAG_STRING);
        if (spellTags.size() < 2 || spellTags.size() > SpellCombinationNotebook.MAX_SPELLS)
            throw new IllegalArgumentException("Bookmark spell count");
        List<ResourceLocation> spells = new ArrayList<>(); for (int i=0;i<spellTags.size();i++) spells.add(id(spellTags.getString(i)));
        int[] gaps = tag.getIntArray("Gaps");
        if (gaps.length != spells.size()-1) throw new IllegalArgumentException("Bookmark gaps");
        return new SpellCombinationNotebook.Pattern(spells, Arrays.stream(gaps).boxed().toList(),
                tag.getInt("Observations"), tag.getLong("LatestTick"), id(tag.getString("Dimension")));
    }
}
