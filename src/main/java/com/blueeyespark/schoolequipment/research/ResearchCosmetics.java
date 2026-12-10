package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** World/player-owned presentation only. Every active choice needs retained earned evidence. */
public final class ResearchCosmetics extends SavedData {
   public static final int VERSION=3,MAX_PLAYERS=4096;
   public enum Action{REQUEST,SELECT,CLEAR,SELECT_COVER,CLEAR_COVER,SELECT_BOOKMARK,CLEAR_BOOKMARK,SELECT_DISPLAY_1,CLEAR_DISPLAY_1,SELECT_DISPLAY_2,CLEAR_DISPLAY_2,SELECT_DISPLAY_3,CLEAR_DISPLAY_3}
   public record Display(int slot,ResearchTrophies.Badge badge){public Display{Objects.requireNonNull(badge);if(slot<0||slot>=3)throw new IllegalArgumentException("Showcase slot");}}
   private static final List<String> KEYS=List.of("Badge","Cover","Bookmark","Display1","Display2","Display3");
   private final List<Map<UUID,ResearchTrophies.Badge>> preferences=new ArrayList<>();private CompoundTag preserved;
   public ResearchCosmetics(){for(int i=0;i<KEYS.size();i++)preferences.add(new HashMap<>());}
   public static ResearchCosmetics get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(ResearchCosmetics::load,ResearchCosmetics::new,"arcane_horizons_cosmetics");}
   public boolean readOnly(){return preserved!=null;}
   public static boolean selection(Action action){return switch(action){case SELECT,SELECT_COVER,SELECT_BOOKMARK,SELECT_DISPLAY_1,SELECT_DISPLAY_2,SELECT_DISPLAY_3->true;default->false;};}
   public static boolean clear(Action action){return action!=Action.REQUEST&&!selection(action);}
   private static int index(Action action){return switch(action){case SELECT,CLEAR->0;case SELECT_COVER,CLEAR_COVER->1;case SELECT_BOOKMARK,CLEAR_BOOKMARK->2;case SELECT_DISPLAY_1,CLEAR_DISPLAY_1->3;case SELECT_DISPLAY_2,CLEAR_DISPLAY_2->4;case SELECT_DISPLAY_3,CLEAR_DISPLAY_3->5;case REQUEST->-1;};}
   private static boolean earned(ResearchTrophies.Badge badge,List<ResearchTrophies.Trophy> proof){return badge!=null&&proof!=null&&proof.size()==ResearchTrophies.MAX_TROPHIES&&proof.get(badge.ordinal()).badge()==badge&&proof.get(badge.ordinal()).earned();}
   private ResearchTrophies.Badge selected(UUID player,List<ResearchTrophies.Trophy> proof,int field){var badge=readOnly()?null:preferences.get(field).get(player);return earned(badge,proof)?badge:null;}
   public ResearchTrophies.Badge selected(UUID player,List<ResearchTrophies.Trophy> proof){return selected(player,proof,0);}
   public ResearchTrophies.Badge selectedCover(UUID player,List<ResearchTrophies.Trophy> proof){return selected(player,proof,1);}
   public ResearchTrophies.Badge selectedBookmark(UUID player,List<ResearchTrophies.Trophy> proof){return selected(player,proof,2);}
   public List<Display> display(UUID player,List<ResearchTrophies.Trophy> proof){var out=new ArrayList<Display>();for(int i=0;i<3;i++){var badge=selected(player,proof,i+3);if(badge!=null)out.add(new Display(i,badge));}return List.copyOf(out);}
   private Set<UUID> owners(){var owners=new HashSet<UUID>();preferences.forEach(map->owners.addAll(map.keySet()));return owners;}
   public boolean change(UUID player,Action action,ResearchTrophies.Badge badge,List<ResearchTrophies.Trophy> proof){
      Objects.requireNonNull(action);if(player==null||player.equals(new UUID(0,0))||readOnly()||selection(action)!=(badge!=null))return false;if(action==Action.REQUEST)return true;int field=index(action);var target=preferences.get(field);
      if(clear(action)){if(target.remove(player)!=null)setDirty();return true;}
      if(!earned(badge,proof)||preferences.stream().noneMatch(map->map.containsKey(player))&&owners().size()>=MAX_PLAYERS)return false;
      if(field>=3)for(int other=3;other<6;other++)if(other!=field&&preferences.get(other).get(player)==badge)return false;
      if(target.put(player,badge)!=badge)setDirty();return true;
   }
   @Override public CompoundTag save(CompoundTag root){if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var rows=new ListTag();new TreeSet<>(owners()).forEach(player->{var row=new CompoundTag();row.putUUID("Player",player);for(int i=0;i<KEYS.size();i++){var badge=preferences.get(i).get(player);if(badge!=null)row.putString(KEYS.get(i),badge.name());}rows.add(row);});root.put("Players",rows);return root;}
   public static ResearchCosmetics load(CompoundTag root){var data=new ResearchCosmetics();try{
      if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")<1||root.getInt("Version")>VERSION||!(root.get("Players") instanceof ListTag rows)||rows.size()>MAX_PLAYERS||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Cosmetic schema");
      int version=root.getInt("Version"),fields=version==1?1:version==2?2:KEYS.size();var allowed=new HashSet<>(KEYS.subList(0,fields));allowed.add("Player");var seen=new HashSet<UUID>();
      for(var raw:rows){var row=(CompoundTag)raw;if(!row.hasUUID("Player")||row.getAllKeys().size()<2||!allowed.containsAll(row.getAllKeys()))throw new IllegalArgumentException("Cosmetic fields");UUID player=row.getUUID("Player");if(player.equals(new UUID(0,0))||!seen.add(player))throw new IllegalArgumentException("Cosmetic owner");var displayed=new HashSet<ResearchTrophies.Badge>();
         for(int i=0;i<fields;i++)if(row.contains(KEYS.get(i))){if(!row.contains(KEYS.get(i),Tag.TAG_STRING))throw new IllegalArgumentException("Cosmetic badge type");var badge=ResearchTrophies.Badge.valueOf(row.getString(KEYS.get(i)));if(i>=3&&!displayed.add(badge))throw new IllegalArgumentException("Duplicate showcase badge");data.preferences.get(i).put(player,badge);}
      }
   }catch(RuntimeException invalid){data.preferences.forEach(Map::clear);data.preserved=root.copy();}return data;}
}
