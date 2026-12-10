package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** An ordered field journey with a real preparation gate and explicit final debrief. */
public final class ExpeditionJourneys extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=4096;
   public static final UUID NONE=new UUID(0,0);
   public enum Phase{NOT_STARTED,INVESTIGATE,PREPARE,PRACTICE,RESOLVE,DEBRIEF,COMPLETE,UNAVAILABLE}
   public record Proof(UUID site,ResourceLocation definition,ResourceLocation school,ResourceLocation dimension,BlockPos position,long created,long tick){
      public Proof{if(!owner(site)||!id(definition)||!id(school)||!id(dimension)||position==null||!BlockPos.of(position.asLong()).equals(position)||created<0||tick<created)throw new IllegalArgumentException("Expedition proof");position=position.immutable();}
   }
   public record Kit(long tick,double armor,int food,ResourceLocation school,ResourceLocation spell){
      public Kit{if(tick<0||!Double.isFinite(armor)||armor<1||armor>1E6||food<4||food>64||!id(school)||!id(spell))throw new IllegalArgumentException("Expedition preparation");}
   }
   public record View(int revision,Phase phase,long acceptedAt,List<Proof> proofs,Kit kit,long finishedAt){
      public View{
         Objects.requireNonNull(phase);proofs=List.copyOf(proofs);
         if(revision<0||acceptedAt<0||finishedAt<0||proofs.size()>3||proofs.stream().map(Proof::site).distinct().count()!=proofs.size())throw new IllegalArgumentException("Journey view bounds");
         if(phase==Phase.NOT_STARTED||phase==Phase.UNAVAILABLE){if(revision!=0||acceptedAt!=0||!proofs.isEmpty()||kit!=null||finishedAt!=0)throw new IllegalArgumentException("Unconfirmed journey");}
         else{
            if(revision!=phase.ordinal()||phaseFor(proofs.size(),kit,finishedAt)!=phase)throw new IllegalArgumentException("Journey stage mismatch");
            for(int i=0;i<proofs.size();i++){var p=proofs.get(i);long after=i==0?acceptedAt:i==1?kit.tick:proofs.get(i-1).tick;
               if(!p.definition.toString().equals(FieldExpeditionProgress.STEPS.get(i))||p.created<after||p.tick<after||i>0&&(!p.school.equals(proofs.get(0).school)||!p.dimension.equals(proofs.get(0).dimension)))throw new IllegalArgumentException("Journey chronology or route");}
            if(kit!=null&&(proofs.isEmpty()||kit.tick<proofs.get(0).tick||!kit.school.equals(proofs.get(0).school)))throw new IllegalArgumentException("Journey preparation order");
            if(finishedAt!=0&&(proofs.size()!=3||finishedAt<proofs.get(2).tick))throw new IllegalArgumentException("Journey report order");
         }
      }
   }
   private static Phase phaseFor(int proofs,Kit kit,long finished){if(proofs==0)return kit==null&&finished==0?Phase.INVESTIGATE:Phase.UNAVAILABLE;if(proofs==1)return finished==0?(kit==null?Phase.PREPARE:Phase.PRACTICE):Phase.UNAVAILABLE;if(kit==null)return Phase.UNAVAILABLE;return proofs==2&&finished==0?Phase.RESOLVE:proofs==3?(finished==0?Phase.DEBRIEF:Phase.COMPLETE):Phase.UNAVAILABLE;}
   private final Map<UUID,View> players=new HashMap<>();private CompoundTag preserved;
   private static boolean owner(UUID id){return id!=null&&!id.equals(NONE);}
   private static boolean id(ResourceLocation id){return id!=null&&id.toString().length()<=192;}
   public boolean readOnly(){return preserved!=null;}
   public static ExpeditionJourneys get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(ExpeditionJourneys::load,ExpeditionJourneys::new,"arcane_horizons_expedition_journeys");}
   public View view(UUID owner){return readOnly()?new View(0,Phase.UNAVAILABLE,0,List.of(),null,0):players.getOrDefault(owner,new View(0,Phase.NOT_STARTED,0,List.of(),null,0));}
   public String begin(UUID owner,int revision,long now){
      if(readOnly()||!owner(owner)||revision!=0||view(owner).phase!=Phase.NOT_STARTED||now<0||players.size()>=MAX_PLAYERS)return "Journey unavailable, changed or already enrolled. REFRESH; existing evidence was retained.";
      players.put(owner,new View(1,Phase.INVESTIGATE,now,List.of(),null,0));setDirty();return "Journey enrolled. Complete a newly created Survey site as a participant, then review your kit here.";
   }
   /** Trusted field completion boundary only; packets never submit sites, counts or alleged evidence. */
   public boolean record(UUID owner,ResearchSite site,long now){
      if(readOnly()||!owner(owner)||site==null||!id(site.school())||!id(site.dimension())||site.position()==null||!BlockPos.of(site.position().asLong()).equals(site.position())||site.status()!=ResearchSiteStatus.COMPLETED||site.contributions().getOrDefault(owner,0)<=0||!FieldExpeditionProgress.supports(site)||now<site.createdGameTime())return false;
      var old=players.get(owner);if(old==null||!(old.phase==Phase.INVESTIGATE||old.phase==Phase.PRACTICE||old.phase==Phase.RESOLVE))return false;
      int stage=old.proofs.size();long after=stage==0?old.acceptedAt:stage==1?old.kit.tick:old.proofs.get(stage-1).tick;
      if(stage==0&&!supportedSchool(site.school()))return false;
      if(!site.definitionId().toString().equals(FieldExpeditionProgress.STEPS.get(stage))||site.createdGameTime()<after||now<after||old.proofs.stream().anyMatch(p->p.site.equals(site.id()))||stage>0&&(!site.school().equals(old.proofs.get(0).school)||!site.dimension().equals(old.proofs.get(0).dimension)))return false;
      var proofs=new ArrayList<>(old.proofs);proofs.add(new Proof(site.id(),site.definitionId(),site.school(),site.dimension(),site.position(),site.createdGameTime(),now));
      players.put(owner,new View(old.revision+1,phaseFor(proofs.size(),old.kit,0),old.acceptedAt,proofs,old.kit,0));setDirty();return true;
   }
   private static boolean supportedSchool(ResourceLocation school){
      try{var spells=io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getValues();if(spells.size()>4096)return false;for(var spell:spells)if(GrimoireCatalog.valid(spell,school))return true;return false;}
      catch(RuntimeException|LinkageError unsupported){return false;}
   }
   /** Exact current carried-book loadout, native armor attribute and main-inventory food; consumes nothing. */
   public static Optional<Kit> inspectKit(Player player,ItemStack book,ResourceLocation school,long now){
      try{
         if(player.level().isClientSide||!player.isAlive()||player.isSpectator()||!GrimoireLocator.isMaster(book)||book.getCount()!=1||!GrimoireBuildPlans.supported(book)||!school.equals(GrimoireData.activeSchool(book)))return Optional.empty();
         double armor=player.getAttributeValue(Attributes.ARMOR);if(!Double.isFinite(armor)||armor<1||armor>1E6)return Optional.empty();int size=player.getInventory().items.size();if(size!=36)return Optional.empty();int food=0;
         for(var stack:player.getInventory().items)if(!stack.isEmpty()&&stack.isEdible()){var properties=stack.getFoodProperties(player);if(properties!=null&&properties.getNutrition()>0&&stack.getCount()>0&&stack.getCount()<=stack.getMaxStackSize())food=Math.min(64,food+stack.getCount());}
         if(food<4)return Optional.empty();var spell=GrimoireData.activeLoadout(book,school).stream().filter(s->GrimoireData.spellLevel(book,school,s)>0&&GrimoireCatalog.valid(GrimoireCatalog.exactIronSpell(s),school)).findFirst();
         return spell.isEmpty()?Optional.empty():Optional.of(new Kit(now,armor,food,school,spell.get()));
      }catch(RuntimeException|LinkageError unsupported){return Optional.empty();}
   }
   public String prepare(Player player,ItemStack book,int revision,long now){
      var old=view(player.getUUID());if(readOnly()||old.phase!=Phase.PREPARE||old.revision!=revision||now<old.proofs.get(0).tick)return "Journey changed or is not awaiting preparation. REFRESH.";
      if(!player.level().dimension().location().equals(old.proofs.get(0).dimension))return "Return to the investigated site's dimension before confirming preparation.";
      var kit=inspectKit(player,book,old.proofs.get(0).school,now);if(kit.isEmpty())return "Kit not ready: use the investigated school, equip one learned native spell in this book, have at least 1 native armor and carry 4 nourishing food items in main inventory. Nothing was consumed.";
      players.put(player.getUUID(),new View(old.revision+1,Phase.PRACTICE,old.acceptedAt,old.proofs,kit.get(),0));setDirty();return "Kit verified without spending items. Next complete a newly created Casting site in the same school and dimension.";
   }
   public String debrief(UUID owner,int revision,long now){
      var old=view(owner);if(readOnly()||old.phase!=Phase.DEBRIEF||old.revision!=revision||now<=0||now<old.proofs.get(2).tick)return "Journey changed or its final field evidence is incomplete. REFRESH.";
      players.put(owner,new View(old.revision+1,Phase.COMPLETE,old.acceptedAt,old.proofs,old.kit,now));setDirty();return "Expedition report filed. Investigation, preparation, practice and resolution evidence retained. No automatic currency or native progression was granted.";
   }
   static void fieldCompleted(ServerLevel level,ResearchSite site){
      if(FieldResearchSavedData.get(level).readOnly()||FieldResearchSavedData.get(level).site(site.id()).orElse(null)!=site)return;
      var data=get(level);for(var participant:site.contributions().keySet())if(data.record(participant,site,level.getGameTime())){
         var player=level.getServer().getPlayerList().getPlayer(participant);if(player!=null)player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Expedition updated: "+data.view(participant).phase+". Open Chapters > Practice > Expedition Journey."));
      }
   }
   private static CompoundTag proofTag(Proof p){var t=new CompoundTag();t.putUUID("Site",p.site);t.putString("Definition",p.definition.toString());t.putString("School",p.school.toString());t.putString("Dimension",p.dimension.toString());t.putLong("Position",p.position.asLong());t.putLong("Created",p.created);t.putLong("Tick",p.tick);return t;}
   public static CompoundTag encodeView(View v){var t=new CompoundTag();t.putInt("Revision",v.revision);t.putString("Phase",v.phase.name());t.putLong("Accepted",v.acceptedAt);t.putLong("Finished",v.finishedAt);var proofs=new ListTag();v.proofs.forEach(p->proofs.add(proofTag(p)));t.put("Proofs",proofs);
      if(v.kit!=null){var k=new CompoundTag();k.putLong("Tick",v.kit.tick);k.putDouble("Armor",v.kit.armor);k.putInt("Food",v.kit.food);k.putString("School",v.kit.school.toString());k.putString("Spell",v.kit.spell.toString());t.put("Kit",k);}return t;}
   private static ResourceLocation readId(CompoundTag t,String key){if(!t.contains(key,Tag.TAG_STRING))throw new IllegalArgumentException("Journey ID type");var id=ResourceLocation.tryParse(t.getString(key));if(!id(id)||!id.toString().equals(t.getString(key)))throw new IllegalArgumentException("Journey ID");return id;}
   public static View decodeView(CompoundTag t){
      var keys=new HashSet<>(Set.of("Revision","Phase","Accepted","Finished","Proofs"));if(t.contains("Kit"))keys.add("Kit");
      if(!t.getAllKeys().equals(keys)||!t.contains("Revision",Tag.TAG_INT)||!t.contains("Phase",Tag.TAG_STRING)||!t.contains("Accepted",Tag.TAG_LONG)||!t.contains("Finished",Tag.TAG_LONG)||!(t.get("Proofs") instanceof ListTag rows)||rows.size()>3||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Journey schema");
      var proofs=new ArrayList<Proof>();for(var raw:rows){var p=(CompoundTag)raw;if(!p.getAllKeys().equals(Set.of("Site","Definition","School","Dimension","Position","Created","Tick"))||!p.hasUUID("Site")||!p.contains("Position",Tag.TAG_LONG)||!p.contains("Created",Tag.TAG_LONG)||!p.contains("Tick",Tag.TAG_LONG))throw new IllegalArgumentException("Journey proof schema");proofs.add(new Proof(p.getUUID("Site"),readId(p,"Definition"),readId(p,"School"),readId(p,"Dimension"),BlockPos.of(p.getLong("Position")),p.getLong("Created"),p.getLong("Tick")));}
      Kit kit=null;if(t.contains("Kit")){if(!t.contains("Kit",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Journey kit type");var k=t.getCompound("Kit");if(!k.getAllKeys().equals(Set.of("Tick","Armor","Food","School","Spell"))||!k.contains("Tick",Tag.TAG_LONG)||!k.contains("Armor",Tag.TAG_DOUBLE)||!k.contains("Food",Tag.TAG_INT))throw new IllegalArgumentException("Journey kit schema");kit=new Kit(k.getLong("Tick"),k.getDouble("Armor"),k.getInt("Food"),readId(k,"School"),readId(k,"Spell"));}
      return new View(t.getInt("Revision"),Phase.valueOf(t.getString("Phase")),t.getLong("Accepted"),proofs,kit,t.getLong("Finished"));
   }
   @Override public CompoundTag save(CompoundTag root){if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var rows=new ListTag();players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e->{var row=encodeView(e.getValue());row.putUUID("Player",e.getKey());rows.add(row);});root.put("Players",rows);return root;}
   public static ExpeditionJourneys load(CompoundTag root){var data=new ExpeditionJourneys();try{
      if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION||!(root.get("Players") instanceof ListTag rows)||rows.size()>MAX_PLAYERS||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Journey root");
      for(var raw:rows){var row=((CompoundTag)raw).copy();if(!row.hasUUID("Player"))throw new IllegalArgumentException("Journey owner");var owner=row.getUUID("Player");row.remove("Player");var view=decodeView(row);if(!owner(owner)||view.phase==Phase.NOT_STARTED||view.phase==Phase.UNAVAILABLE||data.players.putIfAbsent(owner,view)!=null)throw new IllegalArgumentException("Journey owner data");}
   }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;}
}
