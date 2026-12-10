package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private server-owned location observations. Never terrain, teleport, discovery or reward authority. */
public final class PersonalResearchPlaces extends SavedData {
    public static final int VERSION=1, MAX_PLAYERS=2048, MAX_PLACES=16, MAX_LABEL=48;
    public static final String STORAGE_NAME="arcane_horizons_personal_places";
    private static final UUID ZERO=new UUID(0L,0L);
    public enum Action { REQUEST, CAPTURE, REMOVE }
    public record Place(UUID id,String label,ResourceLocation dimension,BlockPos position,long time) {
        public Place {
            Objects.requireNonNull(id);Objects.requireNonNull(label);Objects.requireNonNull(dimension);Objects.requireNonNull(position);
            if(id.equals(ZERO) || label.isEmpty() || label.length()>MAX_LABEL || !label.equals(cleanLabel(label))
                    || !validDimension(dimension) || !validPosition(position) || time<0)
                throw new IllegalArgumentException("Invalid personal research place");
            position=position.immutable();
        }
    }
    public record Result(boolean success,boolean changed,String message) {}
    private static final class Owner {
        int revision;
        final LinkedHashMap<UUID,Place> places=new LinkedHashMap<>();
        Owner(int revision){this.revision=revision;}
    }
    private final Map<UUID,Owner> players=new HashMap<>();
    private CompoundTag preserved;
    public static PersonalResearchPlaces get(ServerLevel level){
        return level.getServer().overworld().getDataStorage().computeIfAbsent(PersonalResearchPlaces::load,PersonalResearchPlaces::new,STORAGE_NAME);
    }
    public boolean readOnly(){return preserved!=null;}
    public List<Place> rows(UUID player){
        Objects.requireNonNull(player);Owner owner=players.get(player);
        return readOnly() || owner==null ? List.of() : List.copyOf(owner.places.values());
    }
    public int revision(UUID player){
        Objects.requireNonNull(player);Owner owner=players.get(player);
        return readOnly() || owner==null ? 0 : owner.revision;
    }
    public static String cleanLabel(String text){
        Objects.requireNonNull(text);StringBuilder clean=new StringBuilder();
        for(int i=0;i<text.length() && clean.length()<MAX_LABEL;i++){
            char c=text.charAt(i);
            if(c=='\u00a7'){if(i+1<text.length())i++;clean.append(' ');continue;}
            int type=Character.getType(c);
            clean.append(Character.isISOControl(c) || Character.isSurrogate(c) || type==Character.FORMAT
                    || type==Character.LINE_SEPARATOR || type==Character.PARAGRAPH_SEPARATOR ? ' ' : c);
        }
        return clean.toString().strip();
    }
    private static boolean validDimension(ResourceLocation dimension){
        return dimension!=null && !dimension.getPath().isEmpty() && dimension.toString().length()<=192;
    }
    private static boolean validPosition(BlockPos position){
        return position!=null && position.getX()>=-33554432 && position.getX()<=33554431
                && position.getZ()>=-33554432 && position.getZ()<=33554431
                && position.getY()>=-2048 && position.getY()<=2047;
    }
    private static Result reject(String message){return new Result(false,false,message);}
    /** CAPTURE receives the sender's actual server position, never coordinates from a client request. */
    public Result change(UUID player,int expectedRevision,Action action,UUID placeId,String label,ResourceLocation dimension,BlockPos position,long now){
        if(player==null || action==null)return reject("A personal place owner and action are required.");
        if(readOnly())return reject("Personal places storage is unsupported or malformed and preserved read-only. No place was changed.");
        if(expectedRevision<0)return reject("Invalid place revision. Refresh your personal places.");
        if(action==Action.REQUEST)return new Result(true,false,"Only your saved places are shown. No terrain or hidden research is loaded.");
        Owner owner=players.get(player);int current=owner==null?0:owner.revision;
        if(expectedRevision!=current)return reject("Personal places changed. Refresh before making another change.");
        if(current==Integer.MAX_VALUE)return reject("Personal place revision limit reached; saved locations are preserved.");
        if(action==Action.CAPTURE){
            if(label==null || label.isEmpty() || label.length()>MAX_LABEL || !label.equals(cleanLabel(label))
                    || !validDimension(dimension) || !validPosition(position) || now<0)
                return reject("Use a plain nonempty name and a safely representable current server location.");
            if(owner==null && players.size()>=MAX_PLAYERS)return reject("The world's personal-place owner capacity is full. No saved places were replaced.");
            if(owner!=null && owner.places.size()>=MAX_PLACES)return reject("You can save at most 16 personal places. Remove one before capturing another.");
            if(owner!=null && owner.places.values().stream().anyMatch(p->p.dimension().equals(dimension) && p.position().equals(position)))
                return reject("This exact block and dimension are already saved in your personal places.");
            UUID id=UUID.randomUUID();
            while(id.equals(ZERO) || owner!=null && owner.places.containsKey(id))id=UUID.randomUUID();
            Place place=new Place(id,label,dimension,position,now);
            if(owner==null){owner=new Owner(0);players.put(player,owner);}
            owner.places.put(id,place);owner.revision++;setDirty();
            return new Result(true,true,"Current server location saved privately. This grants no research, rewards or teleport access.");
        }
        if(action==Action.REMOVE){
            if(label==null || !label.isEmpty() || placeId==null)return reject("Choose one saved personal place to remove.");
            if(owner==null || !owner.places.containsKey(placeId))return reject("That personal place is not in your saved list. Refresh to review it.");
            owner.places.remove(placeId);owner.revision++;setDirty();
            // Keep the empty owner and revision: old capture requests must never become fresh again.
            return new Result(true,true,"Personal place removed. Your research and other players' places are unchanged.");
        }
        return reject("Unsupported personal places action.");
    }
    @Override public CompoundTag save(CompoundTag root){
        if(readOnly())return preserved.copy();
        root.putInt("Version",VERSION);ListTag owners=new ListTag();
        players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry->{
            CompoundTag owner=new CompoundTag();owner.putUUID("Player",entry.getKey());owner.putInt("Revision",entry.getValue().revision);ListTag places=new ListTag();
            for(Place place:entry.getValue().places.values()){
                CompoundTag row=new CompoundTag();row.putUUID("Id",place.id());row.putString("Label",place.label());row.putString("Dimension",place.dimension().toString());
                row.putLong("Position",place.position().asLong());row.putLong("Time",place.time());places.add(row);
            }
            owner.put("Places",places);owners.add(owner);
        });
        root.put("Players",owners);return root;
    }
    private static boolean compoundList(CompoundTag root,String key){
        return root.get(key) instanceof ListTag list && (list.isEmpty() || list.getElementType()==Tag.TAG_COMPOUND);
    }
    public static PersonalResearchPlaces load(CompoundTag root){
        PersonalResearchPlaces data=new PersonalResearchPlaces();
        try{
            if(!root.getAllKeys().equals(Set.of("Version","Players")) || !root.contains("Version",Tag.TAG_INT)
                    || root.getInt("Version")!=VERSION || !compoundList(root,"Players"))throw new IllegalArgumentException("Personal places schema");
            ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);
            if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Personal places owner capacity");
            for(Tag raw:owners){
                CompoundTag row=(CompoundTag)raw;
                if(!row.getAllKeys().equals(Set.of("Player","Revision","Places")) || !row.hasUUID("Player")
                        || !row.contains("Revision",Tag.TAG_INT) || row.getInt("Revision")<0 || !compoundList(row,"Places"))
                    throw new IllegalArgumentException("Personal places owner");
                UUID player=row.getUUID("Player");if(data.players.containsKey(player))throw new IllegalArgumentException("Duplicate personal places owner");
                ListTag places=row.getList("Places",Tag.TAG_COMPOUND);
                if(places.size()>MAX_PLACES || row.getInt("Revision")<places.size())throw new IllegalArgumentException("Personal places capacity or revision");
                Owner owner=new Owner(row.getInt("Revision"));
                for(Tag rawPlace:places){
                    CompoundTag p=(CompoundTag)rawPlace;
                    if(!p.getAllKeys().equals(Set.of("Id","Label","Dimension","Position","Time")) || !p.hasUUID("Id")
                            || !p.contains("Label",Tag.TAG_STRING) || !p.contains("Dimension",Tag.TAG_STRING)
                            || !p.contains("Position",Tag.TAG_LONG) || !p.contains("Time",Tag.TAG_LONG))throw new IllegalArgumentException("Personal place shape");
                    String encoded=p.getString("Dimension");ResourceLocation dimension=ResourceLocation.tryParse(encoded);
                    if(!validDimension(dimension) || !dimension.toString().equals(encoded))throw new IllegalArgumentException("Personal place dimension");
                    Place place=new Place(p.getUUID("Id"),p.getString("Label"),dimension,BlockPos.of(p.getLong("Position")),p.getLong("Time"));
                    if(owner.places.containsKey(place.id()) || owner.places.values().stream().anyMatch(old->old.dimension().equals(place.dimension()) && old.position().equals(place.position())))
                        throw new IllegalArgumentException("Duplicate personal place");
                    owner.places.put(place.id(),place);
                }
                data.players.put(player,owner);
            }
        }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}
        return data;
    }
}
