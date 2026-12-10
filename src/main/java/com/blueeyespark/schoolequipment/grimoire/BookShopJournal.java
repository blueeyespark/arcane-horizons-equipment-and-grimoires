package com.blueeyespark.schoolequipment.grimoire;

import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Bounded book-owned observations only. Never receipts, balances, refund eligibility or transaction authority. */
public final class BookShopJournal {
    public static final String ROOT = "BookShopJournal";
    public static final int VERSION = 1, MAX_ENTRIES = 24, MAX_ITEMS = 16, MAX_ID = 192,
            MAX_COUNT = 1_000_000, MAX_DELTA = 1_000_000, MAX_NOTICE = 256;
    public enum Action { CATALOG, COMMISSION, RETURN, SALVAGE }
    public record Line(ResourceLocation item, int count, UUID variant) {
        public Line {
            validId(item);Objects.requireNonNull(variant);
            if(count<1 || count>MAX_COUNT || item.equals(new ResourceLocation("minecraft:air")))throw new IllegalArgumentException("Invalid journal item");
        }
    }
    public record Entry(long time, UUID observation, Action action, ResourceLocation subject, int insightDelta, List<Line> items) {
        public Entry {
            Objects.requireNonNull(observation);Objects.requireNonNull(action);validId(subject);items=List.copyOf(items);
            if(time<0 || insightDelta==0 || insightDelta < -MAX_DELTA || insightDelta>MAX_DELTA
                    || (action==Action.CATALOG || action==Action.COMMISSION)!=(insightDelta<0)
                    || items.isEmpty() || items.size()>MAX_ITEMS)throw new IllegalArgumentException("Invalid shop journal observation");
        }
    }
    public record View(List<Entry> entries, String notice) {
        public View { entries=List.copyOf(entries);Objects.requireNonNull(notice);
            if(entries.size()>MAX_ENTRIES || notice.length()>MAX_NOTICE)throw new IllegalArgumentException("Journal view bound"); }
    }
    private record State(CompoundTag parent, List<Entry> entries, boolean usable, boolean present) {}
    private static final String PAUSED="Shop journal recording paused: unsupported or malformed data is preserved unchanged. No observations decoded or overwritten.";
    private BookShopJournal() {}
    private static void validId(ResourceLocation id) {
        Objects.requireNonNull(id);
        if(id.getPath().isEmpty() || id.toString().length()>MAX_ID)throw new IllegalArgumentException("Journal ID bound");
    }
    private static ResourceLocation id(String text) {
        ResourceLocation id=ResourceLocation.tryParse(text);validId(id);
        if(!id.toString().equals(text))throw new IllegalArgumentException("Noncanonical journal ID");return id;
    }
    /** Must receive receipt-marked result copies BEFORE inventory delivery changes their counts. */
    public static Entry capture(Action action, ResourceLocation subject, int delta, List<ItemStack> items, long time, UUID observation) {
        try {
            if(items==null || items.isEmpty() || items.size()>MAX_ITEMS)return null;
            List<Line> lines=new ArrayList<>();
            for(ItemStack original:items) {
                if(original==null || original.isEmpty())return null;
                ItemStack copy=original.copy();int count=copy.getCount();
                ResourceLocation item=BuiltInRegistries.ITEM.getKey(copy.getItem());copy.setCount(1);
                UUID variant=UUID.nameUUIDFromBytes(RelicBuybackService.fingerprint(copy).getBytes(StandardCharsets.UTF_8));
                lines.add(new Line(item,count,variant));
            }
            return new Entry(time,observation,action,subject,delta,lines);
        }catch(RuntimeException | LinkageError unsupportedProvider){return null;}
    }
    private static State state(ItemStack book) {
        if(book==null || !GrimoireLocator.isMaster(book))return new State(new CompoundTag(),List.of(),false,false);
        CompoundTag item=book.getTag();
        if(item==null || !item.contains(GrimoireData.ROOT))return new State(new CompoundTag(),List.of(),true,false);
        if(!item.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND))return new State(new CompoundTag(),List.of(),false,false);
        CompoundTag parent=item.getCompound(GrimoireData.ROOT);
        if(parent.contains("Format") && (!parent.contains("Format",Tag.TAG_INT) || parent.getInt("Format")<0
                || parent.getInt("Format")>GrimoireData.FORMAT))return new State(parent,List.of(),false,false);
        if(!parent.contains(ROOT))return new State(parent,List.of(),true,false);
        if(!parent.contains(ROOT,Tag.TAG_COMPOUND))return new State(parent,List.of(),false,true);
        CompoundTag root=parent.getCompound(ROOT);
        if(!root.getAllKeys().equals(Set.of("Version","Entries")) || !root.contains("Version",Tag.TAG_INT)
                || root.getInt("Version")!=VERSION || !(root.get("Entries") instanceof ListTag rows)
                || rows.size()>MAX_ENTRIES || !rows.isEmpty() && rows.getElementType()!=Tag.TAG_COMPOUND)
            return new State(parent,List.of(),false,true);
        List<Entry> entries=new ArrayList<>();Set<UUID> observations=new HashSet<>();
        for(Tag raw:rows) {
            Entry entry=decode((CompoundTag)raw);
            if(!observations.add(entry.observation()))return new State(parent,List.of(),false,true);
            entries.add(entry);
        }
        return new State(parent,List.copyOf(entries),true,true);
    }
    public static View read(ItemStack book) {
        try {
            State state=state(book);
            if(!state.usable)return new View(List.of(),PAUSED);
            List<Entry> newest=new ArrayList<>(state.entries);Collections.reverse(newest);
            return new View(newest,state.present?"Latest "+newest.size()+" / at most 24 shop observations, newest first. Not receipts or a complete financial audit."
                    :"No retained relic shop observations yet. Earlier purchases and returns cannot be reconstructed.");
        }catch(RuntimeException | LinkageError unsupportedData){return new View(List.of(),PAUSED);}
    }
    public static boolean append(ItemStack book, Entry entry) {
        if(entry==null)return false;
        try {
            State state=state(book);if(!state.usable || state.entries.stream().anyMatch(old->old.observation().equals(entry.observation())))return false;
            List<Entry> entries=new ArrayList<>(state.entries);entries.add(entry);
            while(entries.size()>MAX_ENTRIES)entries.remove(0);
            ListTag list=new ListTag();entries.forEach(saved->list.add(encode(saved)));
            CompoundTag root=new CompoundTag();root.putInt("Version",VERSION);root.put("Entries",list);
            CompoundTag parent=state.parent.copy();parent.put(ROOT,root);
            book.getOrCreateTag().put(GrimoireData.ROOT,parent);return true;
        }catch(RuntimeException | LinkageError unsupportedData){return false;}
    }
    private static CompoundTag encode(Entry entry) {
        CompoundTag tag=new CompoundTag();tag.putLong("Time",entry.time());tag.putUUID("Observation",entry.observation());
        tag.putString("Action",entry.action().name());tag.putString("Subject",entry.subject().toString());tag.putInt("InsightDelta",entry.insightDelta());
        ListTag items=new ListTag();for(Line line:entry.items()) {
            CompoundTag row=new CompoundTag();row.putString("Item",line.item().toString());row.putInt("Count",line.count());row.putUUID("Variant",line.variant());items.add(row);
        }
        tag.put("Items",items);return tag;
    }
    private static Entry decode(CompoundTag tag) {
        if(!tag.getAllKeys().equals(Set.of("Time","Observation","Action","Subject","InsightDelta","Items"))
                || !tag.contains("Time",Tag.TAG_LONG) || !tag.hasUUID("Observation") || !tag.contains("Action",Tag.TAG_STRING)
                || !tag.contains("Subject",Tag.TAG_STRING) || !tag.contains("InsightDelta",Tag.TAG_INT)
                || !(tag.get("Items") instanceof ListTag items) || items.isEmpty() || items.size()>MAX_ITEMS
                || items.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Shop journal entry shape");
        List<Line> lines=new ArrayList<>();
        for(Tag raw:items) {
            CompoundTag row=(CompoundTag)raw;
            if(!row.getAllKeys().equals(Set.of("Item","Count","Variant")) || !row.contains("Item",Tag.TAG_STRING)
                    || !row.contains("Count",Tag.TAG_INT) || !row.hasUUID("Variant"))throw new IllegalArgumentException("Shop journal line shape");
            lines.add(new Line(id(row.getString("Item")),row.getInt("Count"),row.getUUID("Variant")));
        }
        return new Entry(tag.getLong("Time"),tag.getUUID("Observation"),Action.valueOf(tag.getString("Action")),
                id(tag.getString("Subject")),tag.getInt("InsightDelta"),lines);
    }
}
