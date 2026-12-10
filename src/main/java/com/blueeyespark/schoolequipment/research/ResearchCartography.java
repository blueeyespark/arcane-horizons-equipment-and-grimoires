package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Personal observations only. Book bookmarks are references, never discovery authority. */
public final class ResearchCartography {
   public static final int MAX_SITES=64, MAX_PINS=16, VERSION=1;
   public static final String KEY="ResearchCartography";
   public enum Action { REQUEST, PIN, UNPIN }
   public record Site(UUID id,String title,ResourceLocation dimension,BlockPos position,ResearchSiteStatus status,int contribution) {
      public Site {
         Objects.requireNonNull(id); Objects.requireNonNull(dimension); Objects.requireNonNull(position); Objects.requireNonNull(status);
         if(title==null||title.length()>96||contribution<=0)throw new IllegalArgumentException("Invalid observed site");
         position=position.immutable();
      }
   }
   public record Snapshot(int revision,ResourceLocation dimension,BlockPos playerPosition,List<Site> sites,List<UUID> pins,String notice) {
      public Snapshot {
         Objects.requireNonNull(dimension); Objects.requireNonNull(playerPosition);
         if(revision<0||sites.size()>MAX_SITES||pins.size()>MAX_PINS||notice==null||notice.length()>256
               ||sites.stream().map(Site::id).distinct().count()!=sites.size()||new HashSet<>(pins).size()!=pins.size())
            throw new IllegalArgumentException("Invalid cartography snapshot");
         sites=List.copyOf(sites);pins=List.copyOf(pins);playerPosition=playerPosition.immutable();
      }
   }
   public record Result(boolean success,boolean changed,String message) {}
   private record State(int revision,List<UUID> pins,String error) {}
   private ResearchCartography() {}
   private static State bad(){return new State(0,List.of(),"Unsupported or malformed cartography data is preserved read-only.");}
   private static State read(ItemStack book){
      if(book==null||book.isEmpty())return bad();
      var tag=book.getTag();
      if(tag==null||!tag.contains(GrimoireData.ROOT))return new State(0,List.of(),"");
      if(!tag.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND))return bad();
      var root=tag.getCompound(GrimoireData.ROOT);
      if(root.contains("Format")&&(!root.contains("Format",Tag.TAG_INT)||root.getInt("Format")<0||root.getInt("Format")>GrimoireData.FORMAT))return bad();
      if(!com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration.migrate(tag.copy()).usable())return bad();
      if(!root.contains(KEY))return new State(0,List.of(),"");
      if(!root.contains(KEY,Tag.TAG_COMPOUND))return bad();
      var data=root.getCompound(KEY);
      if(!data.getAllKeys().equals(Set.of("Version","Revision","Pins"))||!data.contains("Version",Tag.TAG_INT)||data.getInt("Version")!=VERSION
            ||!data.contains("Revision",Tag.TAG_INT)||data.getInt("Revision")<0||!data.contains("Pins",Tag.TAG_LIST))return bad();
      var list=(ListTag)data.get("Pins");
      if(list.size()>MAX_PINS||!list.isEmpty()&&list.getElementType()!=Tag.TAG_INT_ARRAY)return bad();
      List<UUID> pins=new ArrayList<>();
      try {for(var entry:list){if(((IntArrayTag)entry).getAsIntArray().length!=4)return bad();var id=NbtUtils.loadUUID(entry);if(pins.contains(id))return bad();pins.add(id);}}
      catch(RuntimeException invalid){return bad();}
      return new State(data.getInt("Revision"),List.copyOf(pins),"");
   }
   public static Snapshot snapshot(ServerPlayer player,ItemStack book,String notice){
      var data=FieldResearchSavedData.get(player.serverLevel());
      return snapshot(book,player.getUUID(),player.level().dimension().location(),player.blockPosition(),data.sites(),
         data.readOnly()?"Field storage is unsupported or malformed and preserved read-only; no site observations decoded.":notice);
   }
   public static Snapshot snapshot(ItemStack book,UUID player,ResourceLocation dimension,BlockPos position,Collection<ResearchSite> sites,String notice){
      var state=read(book);
      // A copied book never grants its new holder the previous owner's observed coordinates.
      var personal=sites.stream().filter(s->s.contributions().getOrDefault(player,0)>0).toList();
      var visible=personal.stream().sorted(
         Comparator.<ResearchSite>comparingInt(s->state.pins().contains(s.id())?0:1)
            .thenComparingInt(s->s.dimension().equals(dimension)?0:1)
            .thenComparingInt(s->s.active()?0:1)
            .thenComparingDouble(s->s.dimension().equals(dimension)?s.position().distSqr(position):0)
            .thenComparing(s->s.id().toString())).limit(MAX_SITES)
         .map(s->new Site(s.id(),title(s),s.dimension(),s.position(),s.status(),s.contributions().get(player))).toList();
      String message=state.error().isEmpty()?notice:state.error();
      if(personal.size()>MAX_SITES)message+=" Additional personal sites omitted by the 64-site view limit; valid pins take priority.";
      if(message.length()>256)message=message.substring(0,253)+"...";
      return new Snapshot(state.revision(),dimension,position,visible,state.pins(),message);
   }
   private static String title(ResearchSite site){
      String text=FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(),site.objective()).title();
      text=text.replaceAll("[\\p{Cntrl}\\p{Cf}§]", "");
      return text.substring(0,Math.min(96,text.length()));
   }
   public static Result change(ServerPlayer player,ItemStack book,int revision,Action action,UUID site){
      return change(book,revision,action,site,player.getUUID(),FieldResearchSavedData.get(player.serverLevel()).sites());
   }
   public static Result change(ItemStack book,int revision,Action action,UUID site,UUID player,Collection<ResearchSite> sites){
      if(book==null||!GrimoireLocator.isMaster(book))return new Result(false,false,"An owned Master Grimoire is required.");
      var state=read(book);
      if(!state.error().isEmpty())return new Result(false,false,state.error());
      if(action==Action.REQUEST)return new Result(true,false,"Only sites you personally contributed to are shown. No terrain is loaded.");
      if(revision!=state.revision())return new Result(false,false,"Bookmarks changed. Review the refreshed page and try again.");
      if(state.revision()==Integer.MAX_VALUE)return new Result(false,false,"Bookmark revision limit reached; data preserved read-only.");
      if(site==null)return new Result(false,false,"Choose a research site.");
      var pins=new ArrayList<>(state.pins());
      if(action==Action.PIN){
         if(sites.stream().noneMatch(s->s.id().equals(site)&&s.contributions().getOrDefault(player,0)>0))return new Result(false,false,"No personal contribution records exist for that site.");
         if(pins.contains(site))return new Result(true,false,"Site already bookmarked.");
         if(pins.size()>=MAX_PINS)return new Result(false,false,"This book can retain at most 16 site bookmarks.");
         pins.add(site);
      }else if(action==Action.UNPIN){
         if(!pins.remove(site))return new Result(true,false,"Bookmark already removed.");
      }else return new Result(false,false,"Unsupported cartography action.");
      var data=new CompoundTag();var entries=new ListTag();for(var id:pins)entries.add(NbtUtils.createUUID(id));
      data.putInt("Version",VERSION);data.putInt("Revision",state.revision()+1);data.put("Pins",entries);
      GrimoireData.root(book).put(KEY,data);GrimoireData.touch(book);
      return new Result(true,true,action==Action.PIN?"Site bookmarked. This does not reserve or reward the site.":"Site bookmark removed.");
   }
}
