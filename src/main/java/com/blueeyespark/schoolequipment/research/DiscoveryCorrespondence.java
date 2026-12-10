package com.blueeyespark.schoolequipment.research;

import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Explicit copies of owned discoveries. Received text is never imported as earned research. */
public final class DiscoveryCorrespondence extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=512,MAX_ENTRIES=16,MAX_SHARES=4,MAX_SOURCES=81,MAX_LINES=20,MAX_BODY=4096;
   public static final UUID NONE=new UUID(0,0);
   public enum Kind{BESTIARY,PLACE,EXPEDITION}
   public enum Status{PENDING,KEPT}
   public record Source(Kind kind,String key,String title,List<String> lines,long observed){
      public Source{Objects.requireNonNull(kind);checkKey(kind,key);lines=List.copyOf(lines);if(!plain(title,96)||title.isEmpty()||observed<0||lines.isEmpty()||lines.size()>MAX_LINES||lines.stream().anyMatch(s->!plain(s,256))||lines.stream().mapToInt(String::length).sum()>MAX_BODY)throw new IllegalArgumentException("Discovery source bounds");}
      public String stamp(){var out=new StringBuilder("1;");for(String value:List.of(kind.name(),key,title,Long.toString(observed)))token(out,value);for(String line:lines)token(out,line);try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(out.toString().getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}}
   }
   public record Reference(Kind kind,String key,String stamp){public Reference{Objects.requireNonNull(kind);checkKey(kind,key);if(stamp==null||!stamp.matches("[0-9a-f]{64}"))throw new IllegalArgumentException("Discovery reference");}}
   public record Catalog(UUID owner,List<Source> sources,String notice){public Catalog{if(!DiscoveryCorrespondence.owner(owner))throw new IllegalArgumentException("Discovery catalog owner");sources=List.copyOf(sources);if(sources.size()>MAX_SOURCES||sources.stream().map(s->s.kind+"|"+s.key).distinct().count()!=sources.size()||!plain(notice,192))throw new IllegalArgumentException("Discovery catalog");}}
   public record Entry(UUID id,UUID sender,UUID recipient,String senderName,Source source,String note,String privateNote,long created,Status status){
      public Entry{if(!owner(id)||!owner(sender)||!owner(recipient)||sender.equals(recipient)||!plain(senderName,48)||senderName.isEmpty()||source==null||!DiscoveryCorrespondence.note(note)||!DiscoveryCorrespondence.note(privateNote)||created<source.observed||status==null||status==Status.PENDING&&!privateNote.isEmpty())throw new IllegalArgumentException("Discovery entry");}
   }
   public record Result(boolean success,String message){}
   private static final class Owner{int revision,shared;long window;final Map<UUID,Entry> entries=new LinkedHashMap<>();}
   private final Map<UUID,Owner> players=new HashMap<>();private CompoundTag preserved;
   private static boolean owner(UUID id){return id!=null&&!id.equals(NONE);}
   public static String clean(String text,int max){return ResearchLeads.clean(text,max);}
   private static boolean plain(String text,int max){return text!=null&&text.length()<=max&&text.equals(clean(text,max));}
   private static boolean note(String text){return text!=null&&text.length()<=160&&text.equals(SpellNotebookBookmarks.cleanNote(text));}
   private static void token(StringBuilder out,String value){out.append(value.length()).append(':').append(value).append(';');}
   private static void checkKey(Kind kind,String key){
      if(key==null||key.length()>192)throw new IllegalArgumentException("Discovery key");
      if(kind==Kind.PLACE){var id=UUID.fromString(key);if(!owner(id)||!id.toString().equals(key))throw new IllegalArgumentException("Place reference");}
      else{var id=ResourceLocation.tryParse(key);if(id==null||!id.toString().equals(key)||kind==Kind.EXPEDITION&&!key.equals("school_equipment_complements:field_journey"))throw new IllegalArgumentException("Discovery reference ID");}
   }
   public static DiscoveryCorrespondence get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(DiscoveryCorrespondence::load,DiscoveryCorrespondence::new,"arcane_horizons_discovery_correspondence");}
   public boolean readOnly(){return preserved!=null;}
   public int revision(UUID player){var state=players.get(player);return readOnly()||state==null?0:state.revision;}
   public List<Entry> rows(UUID player){var state=players.get(player);return readOnly()||state==null?List.of():state.entries.values().stream().sorted(Comparator.comparingLong(Entry::created).thenComparing(Entry::id)).toList();}
   public int remaining(UUID player,long now){if(readOnly()||!owner(player)||now<0)return 0;var state=players.get(player);return state==null||now/24000>state.window?MAX_SHARES:MAX_SHARES-state.shared;}
   public static Catalog capture(ServerLevel level,UUID player){return catalog(player,ObservedBestiary.get(level),PersonalResearchPlaces.get(level),ExpeditionJourneys.get(level));}
   public static Catalog catalog(UUID player,ObservedBestiary bestiary,PersonalResearchPlaces places,ExpeditionJourneys journeys){
      if(!owner(player))throw new IllegalArgumentException("Discovery owner");var sources=new ArrayList<Source>();var notices=new ArrayList<String>();
      if(bestiary.readOnly())notices.add("Bestiary unavailable.");else for(var entry:bestiary.rows(player)){
         var sample=entry.specimens().stream().max(Comparator.comparingLong(ObservedBestiary.Specimen::observedAt).thenComparing(ObservedBestiary.Specimen::entityId)).orElseThrow();var lines=new ArrayList<String>();
         lines.add("Your latest recorded specimen of "+entry.entityType());lines.add("Specimen: "+sample.entityId());lines.add("Observed tick: "+sample.observedAt());lines.add("Native max health: "+sample.maxHealth()+" | armor: "+sample.armor());lines.add("Fire immune: "+sample.fireImmune()+" | creature kind: "+sample.mobKind());
         var defenses=sample.defenses();if(!defenses.captured())lines.add("Native school coefficients were not captured; integration needed.");else{
            for(var reading:defenses.readings().stream().limit(6).toList())lines.add(clean(reading.school()+" | native coefficient "+String.format(Locale.ROOT,"%.5gx",reading.multiplier()),256));
            int omitted=defenses.omitted()+Math.max(0,defenses.readings().size()-6);if(omitted>0)lines.add(omitted+" native readings omitted or unavailable in this shared summary.");
         }
         lines.add("Frozen traits of this specimen, not universal species weaknesses or measured final combat outcomes.");lines.add("Received copies do not grant a personal Bestiary study, spell access or mastery.");sources.add(new Source(Kind.BESTIARY,entry.entityType().toString(),clean("Study: "+entry.entityType(),96),lines,sample.observedAt()));
      }
      if(places.readOnly())notices.add("Places unavailable.");else for(var place:places.rows(player))sources.add(new Source(Kind.PLACE,place.id().toString(),clean("Place: "+place.label(),96),List.of("Personally saved location: "+place.label(),"Dimension: "+place.dimension(),"Exact position: "+place.position().toShortString(),"Captured tick: "+place.time(),"Sharing this copy reveals these coordinates to the selected recipient.","This is a historical location note, not terrain, teleport access or earned research."),place.time()));
      var journey=journeys.view(player);if(journey.phase()==ExpeditionJourneys.Phase.UNAVAILABLE)notices.add("Journey unavailable.");else if(journey.phase()==ExpeditionJourneys.Phase.COMPLETE){
         var lines=new ArrayList<String>();lines.add("Completed expedition report | filed tick "+journey.finishedAt());lines.add("Enrollment tick: "+journey.acceptedAt());var kit=journey.kit();lines.add("Verified armor: "+String.format(Locale.ROOT,"%.2f",kit.armor())+" | food: "+kit.food());lines.add(clean("Prepared spell: "+kit.spell(),256));lines.add("Kit checked tick: "+kit.tick());
         for(var proof:journey.proofs()){lines.add(clean(proof.definition()+" | school "+proof.school(),256));lines.add(clean(proof.dimension()+" | "+proof.position().toShortString(),256));lines.add("Site "+proof.site()+" | completed tick "+proof.tick());}
         lines.add("Historical sender-owned report. Keeping this copy does not complete your own journey or contracts.");sources.add(new Source(Kind.EXPEDITION,"school_equipment_complements:field_journey","Completed Expedition Report",lines,journey.finishedAt()));
      }
      return new Catalog(player,sources,clean(notices.isEmpty()?"Select one owned record to share. Copies grant no progression.":String.join(" ",notices),192));
   }
   public static Optional<Source> resolve(Catalog catalog,Reference reference){if(catalog==null||reference==null)return Optional.empty();return catalog.sources.stream().filter(s->s.kind==reference.kind&&s.key.equals(reference.key)&&s.stamp().equals(reference.stamp)).findFirst();}
   /** Caller resolves the reference from this sender's current authoritative source catalog. */
   public Result share(UUID sender,UUID recipient,String name,Source source,String note,long now){
      if(readOnly())return new Result(false,"Discovery library is preserved read-only.");Entry entry;try{entry=new Entry(UUID.randomUUID(),sender,recipient,name,source,note,"",now,Status.PENDING);}catch(RuntimeException invalid){return new Result(false,"Choose a valid owned source, recipient and plain note.");}
      var from=players.get(sender);var to=players.get(recipient);int needed=(from==null?1:0)+(to==null?1:0);
      if(players.size()+needed>MAX_PLAYERS||to!=null&&(to.entries.size()>=MAX_ENTRIES||to.revision==Integer.MAX_VALUE))return new Result(false,"Recipient inbox or world discovery capacity is full.");
      if(to!=null&&to.entries.values().stream().anyMatch(old->old.sender.equals(sender)&&old.source.kind==source.kind&&old.source.key.equals(source.key)&&old.source.stamp().equals(source.stamp())))return new Result(false,"That exact discovery is already in the recipient's inbox or kept library.");
      if(remaining(sender,now)==0)return new Result(false,"Your four daily discovery shares have been used. Notebook shares have a separate quota.");
      if(from==null){from=new Owner();players.put(sender,from);}if(to==null){to=new Owner();players.put(recipient,to);}long window=Math.max(from.window,now/24000);if(window>from.window)from.shared=0;from.window=window;from.shared++;to.entries.put(entry.id,entry);to.revision++;setDirty();return new Result(true,"Discovery sent privately for review. It grants no research or spell progression.");
   }
   public Result change(UUID player,int revision,UUID entryId,boolean keep){
      var state=players.get(player);if(readOnly()||!owner(player)||state==null||state.revision!=revision||state.revision==Integer.MAX_VALUE)return new Result(false,"Discovery library changed or is unavailable. REFRESH.");var entry=state.entries.get(entryId);
      if(entry==null||keep&&entry.status!=Status.PENDING)return new Result(false,"Choose a current received discovery.");
      if(keep)state.entries.put(entryId,new Entry(entry.id,entry.sender,entry.recipient,entry.senderName,entry.source,entry.note,entry.privateNote,entry.created,Status.KEPT));else state.entries.remove(entryId);state.revision++;setDirty();return new Result(true,keep?"Discovery kept as a historical copy. Your earned research is unchanged.":"Your received copy and private note were removed. The sender's original remains intact.");
   }
   public Result annotate(UUID player,int revision,UUID entryId,String expected,String replacement){
      var state=players.get(player);if(readOnly()||!owner(player)||state==null||state.revision!=revision||!note(expected)||!note(replacement))return new Result(false,"Library or private note changed. REFRESH.");var e=state.entries.get(entryId);
      if(e==null||e.status!=Status.KEPT||!e.privateNote.equals(expected))return new Result(false,"Keep the discovery and refresh its current private note before editing.");if(expected.equals(replacement))return new Result(true,"Private note already matches.");if(state.revision==Integer.MAX_VALUE)return new Result(false,"Library revision capacity reached.");
      state.entries.put(entryId,new Entry(e.id,e.sender,e.recipient,e.senderName,e.source,e.note,replacement,e.created,e.status));state.revision++;setDirty();return new Result(true,"Recipient-private note saved. The sender's original note is unchanged.");
   }
   public static CompoundTag encodeSource(Source source){var t=new CompoundTag();t.putString("Kind",source.kind.name());t.putString("Key",source.key);t.putString("Title",source.title);t.putLong("Observed",source.observed);var lines=new ListTag();source.lines.forEach(s->lines.add(StringTag.valueOf(s)));t.put("Lines",lines);return t;}
   public static Source decodeSource(CompoundTag t){if(!t.getAllKeys().equals(Set.of("Kind","Key","Title","Observed","Lines"))||!t.contains("Kind",Tag.TAG_STRING)||!t.contains("Key",Tag.TAG_STRING)||!t.contains("Title",Tag.TAG_STRING)||!t.contains("Observed",Tag.TAG_LONG)||!(t.get("Lines") instanceof ListTag lines)||lines.size()>MAX_LINES||!lines.isEmpty()&&lines.getElementType()!=Tag.TAG_STRING)throw new IllegalArgumentException("Discovery source schema");var text=new ArrayList<String>();for(var line:lines)text.add(line.getAsString());return new Source(Kind.valueOf(t.getString("Kind")),t.getString("Key"),t.getString("Title"),text,t.getLong("Observed"));}
   @Override public CompoundTag save(CompoundTag root){if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var owners=new ListTag();players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{var state=pair.getValue();var owner=new CompoundTag();owner.putUUID("Player",pair.getKey());owner.putInt("Revision",state.revision);owner.putLong("Window",state.window);owner.putInt("Shared",state.shared);var entries=new ListTag();for(var e:rows(pair.getKey())){var row=new CompoundTag();row.putUUID("Id",e.id);row.putUUID("Sender",e.sender);row.putUUID("Recipient",e.recipient);row.putString("Name",e.senderName);row.put("Source",encodeSource(e.source));row.putString("Note",e.note);row.putString("Private",e.privateNote);row.putLong("Created",e.created);row.putString("Status",e.status.name());entries.add(row);}owner.put("Entries",entries);owners.add(owner);});root.put("Players",owners);return root;}
   private static ListTag list(CompoundTag t,String key,int max){if(!(t.get(key) instanceof ListTag rows)||rows.size()>max||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Discovery list");return rows;}
   public static DiscoveryCorrespondence load(CompoundTag root){var data=new DiscoveryCorrespondence();try{
      if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION)throw new IllegalArgumentException("Discovery root");var ids=new HashSet<UUID>();
      for(var raw:list(root,"Players",MAX_PLAYERS)){var owner=(CompoundTag)raw;if(!owner.getAllKeys().equals(Set.of("Player","Revision","Window","Shared","Entries"))||!owner.hasUUID("Player")||!owner.contains("Revision",Tag.TAG_INT)||!owner.contains("Window",Tag.TAG_LONG)||!owner.contains("Shared",Tag.TAG_INT))throw new IllegalArgumentException("Discovery owner schema");var player=owner.getUUID("Player");var state=new Owner();state.revision=owner.getInt("Revision");state.window=owner.getLong("Window");state.shared=owner.getInt("Shared");if(!owner(player)||state.window<0||state.shared<0||state.shared>MAX_SHARES||state.revision<0||data.players.putIfAbsent(player,state)!=null)throw new IllegalArgumentException("Discovery owner bounds");
         for(var value:list(owner,"Entries",MAX_ENTRIES)){var row=(CompoundTag)value;if(!row.getAllKeys().equals(Set.of("Id","Sender","Recipient","Name","Source","Note","Private","Created","Status"))||!row.hasUUID("Id")||!row.hasUUID("Sender")||!row.hasUUID("Recipient")||!row.contains("Name",Tag.TAG_STRING)||!row.contains("Source",Tag.TAG_COMPOUND)||!row.contains("Note",Tag.TAG_STRING)||!row.contains("Private",Tag.TAG_STRING)||!row.contains("Created",Tag.TAG_LONG)||!row.contains("Status",Tag.TAG_STRING))throw new IllegalArgumentException("Discovery entry schema");var entry=new Entry(row.getUUID("Id"),row.getUUID("Sender"),row.getUUID("Recipient"),row.getString("Name"),decodeSource(row.getCompound("Source")),row.getString("Note"),row.getString("Private"),row.getLong("Created"),Status.valueOf(row.getString("Status")));if(!entry.recipient.equals(player)||!ids.add(entry.id)||state.entries.putIfAbsent(entry.id,entry)!=null)throw new IllegalArgumentException("Discovery entry owner");}
         if(state.revision<state.entries.size())throw new IllegalArgumentException("Discovery revision");
      }
   }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;}
}
