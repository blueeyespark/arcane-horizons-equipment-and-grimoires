package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private, opt-in notebook correspondence. These snapshots never grant progression or casts. */
public final class SharedResearchLibrary extends SavedData {
    public static final int VERSION=2, MAX_PLAYERS=2048, MAX_ENTRIES=16, MAX_SHARES=4, MAX_NAME=48;
    public static final String STORAGE_NAME="arcane_horizons_shared_library";
    private static final UUID ZERO=new UUID(0,0);
    public enum Status { PENDING, ACCEPTED }
    public record Entry(UUID id,UUID sender,UUID recipient,String senderName,SpellCombinationNotebook.Pattern pattern,String note,long created,Status status) {
        public Entry {
            Objects.requireNonNull(id);Objects.requireNonNull(sender);Objects.requireNonNull(recipient);Objects.requireNonNull(senderName);
            Objects.requireNonNull(pattern);Objects.requireNonNull(note);Objects.requireNonNull(status);
            if(id.equals(ZERO)||sender.equals(recipient)||senderName.isEmpty()||senderName.length()>MAX_NAME
                    ||!senderName.equals(cleanName(senderName))||note.length()>160||!note.equals(SpellNotebookBookmarks.cleanNote(note))||created<0)
                throw new IllegalArgumentException("Invalid shared notebook entry");
            // Reconstruct the immutable snapshot so future changes to the producer cannot weaken validation.
            pattern=new SpellCombinationNotebook.Pattern(pattern.spells(),pattern.gaps(),pattern.observations(),pattern.latestTick(),pattern.dimension());
            pattern.spells().forEach(value->SharedResearchLibrary.id(value.toString()));SharedResearchLibrary.id(pattern.dimension().toString());
        }
    }
    public record Result(boolean success,boolean changed,String message) {}
    private static final class Owner {
        int revision,shared;long window;
        final Map<UUID,Entry> entries=new LinkedHashMap<>();
        final Map<UUID,String> annotations=new HashMap<>();
    }
    private final Map<UUID,Owner> players=new HashMap<>();
    private CompoundTag preserved;
    public SharedResearchLibrary() {}
    public static SharedResearchLibrary get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(SharedResearchLibrary::load,SharedResearchLibrary::new,STORAGE_NAME);}
    public boolean readOnly(){return preserved!=null;}
    public List<Entry> rows(UUID recipient){
        Objects.requireNonNull(recipient);Owner owner=players.get(recipient);
        return readOnly()||owner==null?List.of():owner.entries.values().stream().sorted(Comparator.comparingLong(Entry::created).thenComparing(Entry::id)).toList();
    }
    public int revision(UUID owner){Objects.requireNonNull(owner);Owner state=players.get(owner);return readOnly()||state==null?0:state.revision;}
    /** Recipient-private commentary, separate from the sender's immutable historical note. */
    public String annotation(UUID owner,UUID entryId){
        if(readOnly()||owner==null||entryId==null)return "";
        Owner state=players.get(owner);return state==null?"":state.annotations.getOrDefault(entryId,"");
    }
    private static boolean plainNote(String note){return note!=null&&note.length()<=SpellNotebookBookmarks.MAX_NOTE&&note.equals(SpellNotebookBookmarks.cleanNote(note));}
    public Result annotate(UUID owner,int expectedRevision,UUID entryId,String expected,String replacement){
        if(readOnly())return reject("Shared library data is preserved read-only.");
        Owner state=players.get(owner);
        if(owner==null||entryId==null||entryId.equals(ZERO)||state==null||expectedRevision<0||state.revision!=expectedRevision)
            return reject("Your library changed. Refresh before editing your private note.");
        Entry entry=state.entries.get(entryId);
        if(entry==null||entry.status()!=Status.ACCEPTED)return reject("Keep this received observation before adding a private note.");
        if(!plainNote(expected)||!plainNote(replacement))return reject("Use a plain private note of at most 160 characters.");
        if(!annotation(owner,entryId).equals(expected))return reject("Your private note changed. Refresh before editing it.");
        if(expected.equals(replacement))return new Result(true,false,"Your private note is already saved.");
        if(state.revision==Integer.MAX_VALUE)return reject("Your library cannot accept another edit.");
        if(replacement.isEmpty())state.annotations.remove(entryId);else state.annotations.put(entryId,replacement);
        state.revision++;setDirty();return new Result(true,true,replacement.isEmpty()?"Your private library note was cleared.":"Your private library note was saved.");
    }
    public int sharesRemaining(UUID sender,long now){
        if(sender==null||now<0||readOnly())return 0;Owner owner=players.get(sender);
        return owner==null||now/24000>owner.window?MAX_SHARES:MAX_SHARES-owner.shared;
    }
    public static String cleanName(String name){return PersonalResearchPlaces.cleanLabel(name);}
    private static Result reject(String message){return new Result(false,false,message);}
    private static boolean same(Entry entry,UUID sender,SpellCombinationNotebook.Pattern pattern){return entry.sender().equals(sender)&&entry.pattern().spells().equals(pattern.spells())&&entry.pattern().dimension().equals(pattern.dimension());}
    /** Caller must verify this pattern and note against the sender's own authoritative saved notebook. */
    public Result share(UUID sender,UUID recipient,String name,SpellCombinationNotebook.Pattern pattern,String note,long now){
        if(readOnly())return reject("Shared library data is preserved read-only.");
        Entry entry;
        try{entry=new Entry(UUID.randomUUID(),sender,recipient,name,pattern,note,now,Status.PENDING);}catch(RuntimeException invalid){return reject("Choose a valid recipient and a plain saved notebook annotation.");}
        Owner from=players.get(sender),to=players.get(recipient);
        int needed=(from==null?1:0)+(to==null?1:0);
        if(players.size()+needed>MAX_PLAYERS)return reject("The world's shared-library owner capacity is full.");
        if(to!=null&&(to.entries.size()>=MAX_ENTRIES||to.revision==Integer.MAX_VALUE))return reject("The recipient's library cannot accept another entry.");
        if(to!=null&&to.entries.values().stream().anyMatch(old->same(old,sender,pattern)))return reject("That sequence is already in this recipient's library.");
        if(sharesRemaining(sender,now)==0)return reject("Your four daily notebook shares have been used.");
        // All preflight checks precede owner creation or quota advancement.
        if(from==null){from=new Owner();players.put(sender,from);}if(to==null){to=new Owner();players.put(recipient,to);}
        long window=Math.max(from.window,now/24000);if(window>from.window)from.shared=0;
        from.window=window;from.shared++;to.entries.put(entry.id(),entry);to.revision++;setDirty();
        return new Result(true,true,"Notebook snapshot sent privately for the recipient to review.");
    }
    public Result accept(UUID owner,int expectedRevision,UUID entryId){return change(owner,expectedRevision,entryId,true);}
    public Result remove(UUID owner,int expectedRevision,UUID entryId){return change(owner,expectedRevision,entryId,false);}
    private Result change(UUID owner,int expectedRevision,UUID entryId,boolean accept){
        if(readOnly())return reject("Shared library data is preserved read-only.");
        Owner state=players.get(owner);
        if(owner==null||entryId==null||state==null||expectedRevision<0||state.revision!=expectedRevision||state.revision==Integer.MAX_VALUE)
            return reject("Your library changed. Refresh before editing it.");
        Entry entry=state.entries.get(entryId);if(entry==null||accept&&entry.status()!=Status.PENDING)return reject("Choose a current library entry.");
        if(accept)state.entries.put(entryId,new Entry(entry.id(),entry.sender(),entry.recipient(),entry.senderName(),entry.pattern(),entry.note(),entry.created(),Status.ACCEPTED));
        else {state.entries.remove(entryId);state.annotations.remove(entryId);}
        state.revision++;setDirty();return new Result(true,true,accept?"Notebook snapshot kept in your library.":"Notebook snapshot removed from your library.");
    }
    private static CompoundTag patternTag(SpellCombinationNotebook.Pattern pattern){
        CompoundTag tag=new CompoundTag();ListTag spells=new ListTag();pattern.spells().forEach(spell->spells.add(StringTag.valueOf(spell.toString())));
        tag.put("Spells",spells);tag.putIntArray("Gaps",pattern.gaps());tag.putInt("Observations",pattern.observations());tag.putLong("LatestTick",pattern.latestTick());tag.putString("Dimension",pattern.dimension().toString());return tag;
    }
    @Override public CompoundTag save(CompoundTag root){
        if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();
        players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{
            Owner state=pair.getValue();CompoundTag owner=new CompoundTag();owner.putUUID("Player",pair.getKey());owner.putInt("Revision",state.revision);owner.putLong("Window",state.window);owner.putInt("Shared",state.shared);ListTag entries=new ListTag();
            for(Entry entry:rows(pair.getKey())){CompoundTag row=new CompoundTag();row.putUUID("Id",entry.id());row.putUUID("Sender",entry.sender());row.putUUID("Recipient",entry.recipient());row.putString("SenderName",entry.senderName());row.put("Pattern",patternTag(entry.pattern()));row.putString("Note",entry.note());row.putLong("Created",entry.created());row.putString("Status",entry.status().name());entries.add(row);}
            owner.put("Entries",entries);ListTag annotations=new ListTag();
            for(Entry entry:rows(pair.getKey())){String note=state.annotations.get(entry.id());if(note!=null){CompoundTag annotation=new CompoundTag();annotation.putUUID("Entry",entry.id());annotation.putString("Note",note);annotations.add(annotation);}}
            owner.put("Annotations",annotations);owners.add(owner);
        });root.put("Players",owners);return root;
    }
    private static boolean list(CompoundTag tag,String key,int type){return tag.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
    private static ResourceLocation id(String encoded){ResourceLocation value=ResourceLocation.tryParse(encoded);if(value==null||value.getPath().isEmpty()||encoded.length()>192||!value.toString().equals(encoded))throw new IllegalArgumentException("Shared pattern identifier");return value;}
    private static SpellCombinationNotebook.Pattern pattern(CompoundTag tag){
        if(!tag.getAllKeys().equals(Set.of("Spells","Gaps","Observations","LatestTick","Dimension"))||!list(tag,"Spells",Tag.TAG_STRING)||!tag.contains("Gaps",Tag.TAG_INT_ARRAY)||!tag.contains("Observations",Tag.TAG_INT)||!tag.contains("LatestTick",Tag.TAG_LONG)||!tag.contains("Dimension",Tag.TAG_STRING))throw new IllegalArgumentException("Shared pattern schema");
        ListTag spells=tag.getList("Spells",Tag.TAG_STRING);if(spells.size()<2||spells.size()>4)throw new IllegalArgumentException("Shared pattern size");
        List<ResourceLocation> ids=new ArrayList<>();for(int i=0;i<spells.size();i++)ids.add(id(spells.getString(i)));
        return new SpellCombinationNotebook.Pattern(ids,Arrays.stream(tag.getIntArray("Gaps")).boxed().toList(),tag.getInt("Observations"),tag.getLong("LatestTick"),id(tag.getString("Dimension")));
    }
    public static SharedResearchLibrary load(CompoundTag root){
        SharedResearchLibrary data=new SharedResearchLibrary();Set<UUID> entryIds=new HashSet<>();
        try{
            if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||(root.getInt("Version")!=1&&root.getInt("Version")!=VERSION)||!list(root,"Players",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Shared library schema");
            int version=root.getInt("Version");
            ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Shared owners capacity");
            for(Tag raw:owners){CompoundTag owner=(CompoundTag)raw;
                Set<String> ownerKeys=version==1?Set.of("Player","Revision","Window","Shared","Entries"):Set.of("Player","Revision","Window","Shared","Entries","Annotations");
                if(!owner.getAllKeys().equals(ownerKeys)||!owner.hasUUID("Player")||!owner.contains("Revision",Tag.TAG_INT)||!owner.contains("Window",Tag.TAG_LONG)||!owner.contains("Shared",Tag.TAG_INT)||!list(owner,"Entries",Tag.TAG_COMPOUND)||version==VERSION&&!list(owner,"Annotations",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Shared owner schema");
                UUID player=owner.getUUID("Player");Owner state=new Owner();state.revision=owner.getInt("Revision");state.window=owner.getLong("Window");state.shared=owner.getInt("Shared");ListTag entries=owner.getList("Entries",Tag.TAG_COMPOUND);
                if(data.players.containsKey(player)||state.revision<entries.size()||state.window<0||state.shared<0||state.shared>MAX_SHARES||entries.size()>MAX_ENTRIES)throw new IllegalArgumentException("Shared owner bounds");
                for(Tag rawEntry:entries){CompoundTag row=(CompoundTag)rawEntry;
                    if(!row.getAllKeys().equals(Set.of("Id","Sender","Recipient","SenderName","Pattern","Note","Created","Status"))||!row.hasUUID("Id")||!row.hasUUID("Sender")||!row.hasUUID("Recipient")||!row.contains("SenderName",Tag.TAG_STRING)||!row.contains("Pattern",Tag.TAG_COMPOUND)||!row.contains("Note",Tag.TAG_STRING)||!row.contains("Created",Tag.TAG_LONG)||!row.contains("Status",Tag.TAG_STRING))throw new IllegalArgumentException("Shared entry schema");
                    Entry entry=new Entry(row.getUUID("Id"),row.getUUID("Sender"),row.getUUID("Recipient"),row.getString("SenderName"),pattern(row.getCompound("Pattern")),row.getString("Note"),row.getLong("Created"),Status.valueOf(row.getString("Status")));
                    if(!entry.recipient().equals(player)||!entryIds.add(entry.id())||state.entries.values().stream().anyMatch(old->same(old,entry.sender(),entry.pattern())))throw new IllegalArgumentException("Shared entry ownership or duplicate");
                    state.entries.put(entry.id(),entry);
                }
                if(version==VERSION){
                    ListTag annotations=owner.getList("Annotations",Tag.TAG_COMPOUND);
                    if(annotations.size()>state.entries.size())throw new IllegalArgumentException("Shared annotation capacity");
                    for(Tag rawAnnotation:annotations){CompoundTag row=(CompoundTag)rawAnnotation;
                        if(!row.getAllKeys().equals(Set.of("Entry","Note"))||!row.hasUUID("Entry")||!row.contains("Note",Tag.TAG_STRING))throw new IllegalArgumentException("Shared annotation schema");
                        UUID entryId=row.getUUID("Entry");String note=row.getString("Note");Entry entry=state.entries.get(entryId);
                        if(entry==null||entry.status()!=Status.ACCEPTED||note.isEmpty()||!plainNote(note)||state.annotations.putIfAbsent(entryId,note)!=null)throw new IllegalArgumentException("Shared annotation ownership or text");
                    }
                }
                data.players.put(player,state);
            }
            if(version==1)data.setDirty();
        }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
    }
}
