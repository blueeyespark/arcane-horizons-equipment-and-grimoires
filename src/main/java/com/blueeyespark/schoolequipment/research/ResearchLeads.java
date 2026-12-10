package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private discovered author guidance. A clue never grants research or verifies a world location. */
public final class ResearchLeads extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=2048,MAX_LEADS=32,MAX_PINS=8;
   public static final String STORAGE_NAME="arcane_horizons_research_leads";
   private static final UUID ZERO=new UUID(0,0);
   public enum Destination { CONTRACTS,FIELD_NOTES,BUILD_PLANNING }
   public enum Action { MARK_READ,PIN,UNPIN }
   public record Definition(ResourceLocation id,String title,String clue,String requiresContract,int revision,Destination destination){
      public Definition {
         Objects.requireNonNull(id);Objects.requireNonNull(destination);
         if(id.getPath().isEmpty()||id.toString().length()>192||!plain(title,64)||!plain(clue,256)
               ||!contractReference(requiresContract)||revision<1)
            throw new IllegalArgumentException("Invalid research lead definition");
      }
   }
   public record Lead(Definition definition,long discoveredAt,boolean read,boolean pinned){
      public Lead {Objects.requireNonNull(definition);if(discoveredAt<0)throw new IllegalArgumentException("Invalid lead discovery time");}
   }
   public record Row(Lead lead,boolean available){public Row{Objects.requireNonNull(lead);}}
   public record Result(boolean success,boolean changed,String message){}
   private static final class Owner {int revision;final Map<ResourceLocation,Lead> leads=new LinkedHashMap<>();}
   private final Map<UUID,Owner> players=new HashMap<>();
   private CompoundTag preserved;
   public ResearchLeads(){}
   public static ResearchLeads get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(ResearchLeads::load,ResearchLeads::new,STORAGE_NAME);}
   public boolean readOnly(){return preserved!=null;}
   public static String clean(String text,int max){
      Objects.requireNonNull(text);if(max<0)throw new IllegalArgumentException("Negative lead text bound");
      StringBuilder out=new StringBuilder();
      for(int i=0;i<text.length()&&out.length()<max;i++){
         char c=text.charAt(i);if(c=='\u00a7'){if(i+1<text.length())i++;out.append(' ');continue;}
         int type=Character.getType(c);out.append(Character.isISOControl(c)||Character.isSurrogate(c)||type==Character.FORMAT
               ||type==Character.LINE_SEPARATOR||type==Character.PARAGRAPH_SEPARATOR?' ':c);
      }return out.toString().strip();
   }
   private static boolean plain(String text,int max){return text!=null&&!text.isEmpty()&&text.length()<=max&&text.equals(clean(text,max));}
   private static boolean contractReference(String value){
      if(value==null||value.isEmpty()||value.length()>128)return false;
      ResourceLocation id=ResourceLocation.tryParse(value);
      return id!=null&&!id.getPath().isEmpty()&&(!value.contains(":")||id.toString().equals(value));
   }
   private static boolean ownerId(UUID player){return player!=null&&!player.equals(ZERO);}
   private static void catalog(Map<ResourceLocation,Definition> definitions){
      Objects.requireNonNull(definitions);if(definitions.size()>MAX_LEADS)throw new IllegalArgumentException("Research lead catalog bound");
      definitions.forEach((id,d)->{if(id==null||d==null||!id.equals(d.id()))throw new IllegalArgumentException("Research lead catalog identity");});
   }
   public int revision(UUID player){Owner owner=players.get(player);return readOnly()||owner==null?0:owner.revision;}
   public List<Row> rows(UUID player,Map<ResourceLocation,Definition> definitions){
      catalog(definitions);Owner owner=players.get(player);
      return readOnly()||owner==null?List.of():owner.leads.values().stream()
         .sorted(Comparator.comparingLong(Lead::discoveredAt).thenComparing(lead->lead.definition().id()))
         .map(lead->new Row(lead,lead.definition().equals(definitions.get(lead.definition().id())))).toList();
   }
   private static Result reject(String message){return new Result(false,false,message);}
   /** Caller supplies only the actor's authoritative contract rows, never client evidence. */
   public Result discover(UUID player,List<ResearchContracts.Row> ownRows,Map<ResourceLocation,Definition> definitions,long now){
      if(readOnly())return reject("Research leads are preserved read-only; no discoveries changed.");
      try{catalog(definitions);}catch(RuntimeException invalid){return reject("Research lead rules are unavailable.");}
      if(!ownerId(player)||ownRows==null||ownRows.size()>ResearchContracts.MAX_ROWS||now<0)return reject("Research lead evidence is unavailable.");
      Set<String> completed=new HashSet<>();
      for(var row:ownRows){if(row==null)return reject("Research lead evidence is unavailable.");
         if(row.active()&&row.available()&&row.definition()!=null&&row.progress()==row.definition().target())completed.add(row.id());
      }
      Owner existing=players.get(player);
      List<Definition> fresh=definitions.values().stream().filter(d->completed.contains(d.requiresContract())&&(existing==null||!existing.leads.containsKey(d.id())))
         .sorted(Comparator.comparing(Definition::id)).toList();
      if(fresh.isEmpty())return new Result(true,false,"Complete accepted research contracts to uncover new author-guided leads.");
      Owner owner=existing;
      if(owner==null&&players.size()>=MAX_PLAYERS)return reject("This world's research-lead owner capacity is full; existing discoveries were retained.");
      if((owner==null?0:owner.leads.size())+fresh.size()>MAX_LEADS||(long)(owner==null?0:owner.revision)+fresh.size()>Integer.MAX_VALUE)
         return reject("Your lead capacity is full; existing discoveries were retained.");
      if(owner==null){owner=new Owner();players.put(player,owner);}
      for(var d:fresh){owner.leads.put(d.id(),new Lead(d,now,false,false));owner.revision++;}
      setDirty();return new Result(true,true,"Uncovered "+fresh.size()+" research lead(s). These are author guidance, not verified locations or rewards.");
   }
   public Result change(UUID player,int expectedRevision,Action action,ResourceLocation leadId){
      if(readOnly())return reject("Research leads are preserved read-only; no records changed.");
      Owner owner=players.get(player);
      if(!ownerId(player)||owner==null||expectedRevision<0||owner.revision!=expectedRevision||action==null||leadId==null)
         return reject("Your leads changed. Refresh before editing them.");
      Lead lead=owner.leads.get(leadId);if(lead==null)return reject("Choose one of your discovered leads.");
      boolean read=action==Action.MARK_READ||lead.read(),pinned=action==Action.PIN||action!=Action.UNPIN&&lead.pinned();
      if(read==lead.read()&&pinned==lead.pinned())return new Result(true,false,"That lead is already organized as requested.");
      if(pinned&&!lead.pinned()&&owner.leads.values().stream().filter(Lead::pinned).count()>=MAX_PINS)return reject("You can pin at most eight leads.");
      if(owner.revision==Integer.MAX_VALUE)return reject("Your lead revision cannot accept another edit.");
      owner.leads.put(leadId,new Lead(lead.definition(),lead.discoveredAt(),read,pinned));owner.revision++;setDirty();
      return new Result(true,true,action==Action.MARK_READ?"Lead marked read.":pinned?"Lead pinned.":"Lead unpinned.");
   }
   private static CompoundTag leadTag(Lead lead){
      Definition d=lead.definition();CompoundTag row=new CompoundTag();row.putString("Id",d.id().toString());row.putString("Title",d.title());row.putString("Clue",d.clue());row.putString("RequiresContract",d.requiresContract());
      row.putInt("DefinitionRevision",d.revision());row.putString("Destination",d.destination().name());row.putLong("DiscoveredAt",lead.discoveredAt());row.putBoolean("Read",lead.read());row.putBoolean("Pinned",lead.pinned());return row;
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();
      players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{CompoundTag owner=new CompoundTag();owner.putUUID("Player",pair.getKey());owner.putInt("Revision",pair.getValue().revision);ListTag leads=new ListTag();
         pair.getValue().leads.values().stream().sorted(Comparator.comparing(lead->lead.definition().id())).forEach(lead->leads.add(leadTag(lead)));owner.put("Leads",leads);owners.add(owner);
      });root.put("Players",owners);return root;
   }
   private static boolean list(CompoundTag root,String key,int type){return root.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
   private static boolean bool(CompoundTag row,String key){return row.contains(key,Tag.TAG_BYTE)&&(row.getByte(key)==0||row.getByte(key)==1);}
   public static ResearchLeads load(CompoundTag root){
      ResearchLeads data=new ResearchLeads();
      try{
         if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION||!list(root,"Players",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Research leads root schema");
         ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Research lead owners bound");
         for(Tag raw:owners){CompoundTag owner=(CompoundTag)raw;
            if(!owner.getAllKeys().equals(Set.of("Player","Revision","Leads"))||!owner.hasUUID("Player")||!owner.contains("Revision",Tag.TAG_INT)||!list(owner,"Leads",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Research leads owner schema");
            UUID player=owner.getUUID("Player");Owner state=new Owner();state.revision=owner.getInt("Revision");ListTag leads=owner.getList("Leads",Tag.TAG_COMPOUND);
            if(!ownerId(player)||data.players.containsKey(player)||leads.size()>MAX_LEADS||state.revision<leads.size())throw new IllegalArgumentException("Research leads owner bounds");
            for(Tag rawLead:leads){CompoundTag row=(CompoundTag)rawLead;
               if(!row.getAllKeys().equals(Set.of("Id","Title","Clue","RequiresContract","DefinitionRevision","Destination","DiscoveredAt","Read","Pinned"))
                     ||!row.contains("Id",Tag.TAG_STRING)||!row.contains("Title",Tag.TAG_STRING)||!row.contains("Clue",Tag.TAG_STRING)||!row.contains("RequiresContract",Tag.TAG_STRING)
                     ||!row.contains("DefinitionRevision",Tag.TAG_INT)||!row.contains("Destination",Tag.TAG_STRING)||!row.contains("DiscoveredAt",Tag.TAG_LONG)||!bool(row,"Read")||!bool(row,"Pinned"))throw new IllegalArgumentException("Research lead row schema");
               String encoded=row.getString("Id");ResourceLocation id=ResourceLocation.tryParse(encoded);if(id==null||!id.toString().equals(encoded))throw new IllegalArgumentException("Research lead identity");
               Lead lead=new Lead(new Definition(id,row.getString("Title"),row.getString("Clue"),row.getString("RequiresContract"),row.getInt("DefinitionRevision"),Destination.valueOf(row.getString("Destination"))),row.getLong("DiscoveredAt"),row.getBoolean("Read"),row.getBoolean("Pinned"));
               if(state.leads.putIfAbsent(id,lead)!=null)throw new IllegalArgumentException("Duplicate research lead");
            }
            if(state.leads.values().stream().filter(Lead::pinned).count()>MAX_PINS)throw new IllegalArgumentException("Research lead pins bound");data.players.put(player,state);
         }
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
   }
}
