package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** The Index milestone is earned once per player/world, independently of book copies. */
public final class IndexAccess extends SavedData {
   public static final int REQUIRED_SPELLS=com.blueeyespark.schoolequipment.storage.BookUnlockRules.INDEX_SPELLS, REQUIRED_MASTERS=com.blueeyespark.schoolequipment.storage.BookUnlockRules.INDEX_MASTERS, REQUIRED_RANK=com.blueeyespark.schoolequipment.storage.BookUnlockRules.INDEX_RANK, MAX_PLAYERS=4096;
   public static final String NAME="arcane_horizons_index_access";
   private final Set<UUID> unlocked=new HashSet<>();
   private CompoundTag preserved;
   public record Progress(int spells,int masters){public boolean qualifies(){return spells>=REQUIRED_SPELLS&&masters>=REQUIRED_MASTERS;}}
   public static IndexAccess get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(IndexAccess::load,IndexAccess::new,NAME);}
   public static Progress progress(ItemStack master){
      if(!GrimoireLocator.isMaster(master))return new Progress(0,0);
      var known=new HashSet<ResourceLocation>();var mastered=new HashSet<ResourceLocation>();
      try{for(var school:GrimoireData.schools(master))for(var spell:GrimoireData.learnedSpells(master,school).entrySet()){
         if(spell.getValue()<=0||!GrimoireData.validForPage(spell.getKey(),school))continue;
         known.add(spell.getKey());if(GrimoireData.masteryRank(GrimoireData.castCount(master,school,spell.getKey()))>=REQUIRED_RANK)mastered.add(spell.getKey());
      }}catch(RuntimeException|LinkageError unavailable){return new Progress(0,0);}
      return new Progress(known.size(),mastered.size());
   }
   public boolean readOnly(){return preserved!=null;}
   public boolean unlocked(UUID owner){return owner!=null&&unlocked.contains(owner);}
   public boolean earn(UUID owner,Progress progress){
      if(owner==null||owner.equals(new UUID(0,0)))return false;
      if(unlocked(owner))return true;
      if(readOnly()||unlocked.size()>=MAX_PLAYERS||!progress.qualifies())return false;
      unlocked.add(owner);setDirty();return true;
   }
   public static boolean observe(ServerPlayer player,ItemStack master){var data=get(player.serverLevel());return data.unlocked(player.getUUID())||data.earn(player.getUUID(),progress(master));}
   public static boolean allowed(ServerPlayer player){
      var data=get(player.serverLevel());if(data.unlocked(player.getUUID()))return true;
      return GrimoireLocator.findMaster(player).map(book->observe(player,book)).orElse(false);
   }
   @Override public CompoundTag save(CompoundTag root){if(preserved!=null)return preserved.copy();root.putInt("Version",1);var rows=new ListTag();unlocked.stream().sorted().forEach(id->{var row=new CompoundTag();row.putUUID("Player",id);rows.add(row);});root.put("Unlocked",rows);return root;}
   public static IndexAccess load(CompoundTag root){
      var data=new IndexAccess();
      try{if(!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=1||!root.contains("Unlocked",Tag.TAG_LIST)||root.getAllKeys().size()!=2)throw new IllegalArgumentException();
         var list=root.getList("Unlocked",Tag.TAG_COMPOUND);if(list.size()>MAX_PLAYERS)throw new IllegalArgumentException();
         if(root.get("Unlocked") instanceof ListTag raw&&!raw.isEmpty()&&raw.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();
         for(int i=0;i<list.size();i++){var row=list.getCompound(i);if(row.getAllKeys().size()!=1||!row.hasUUID("Player"))throw new IllegalArgumentException();var id=row.getUUID("Player");if(id.equals(new UUID(0,0))||!data.unlocked.add(id))throw new IllegalArgumentException();}
      }catch(RuntimeException malformed){data.unlocked.clear();data.preserved=root.copy();}
      return data;
   }
}
