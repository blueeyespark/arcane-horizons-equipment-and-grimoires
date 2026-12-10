package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Optional fresh objectives, explicit retained-proof citations and one-time world/player claims. */
public final class ResearchContracts extends SavedData {
   public static final int MAX_PLAYERS=4096, MAX_CONTRACTS=32, MAX_ROWS=64;
   public enum Objective { PRACTICE, DISCOVERIES, FIELDWORK, CRAFTED_ITEMS, WORN_EQUIPMENT, CAST_VARIETY, FIELD_EXPEDITION, PRACTICAL_TRIAL }
   public record Definition(String id,String title,String description,int target,Objective objective,String subject,int revision,int insightReward) {
      public Definition(String id,String title,String description,int target,Objective objective,String subject,int revision) {
         this(id,title,description,target,objective,subject,revision,0);
      }
      public Definition(String id,String title,String description,int target) {
         this(id,title,description,target,Objective.valueOf(id.toUpperCase(Locale.ROOT)),"",1);
      }
      public Definition {
         if(id==null || id.length()>128 || ResourceLocation.tryParse(id)==null || title==null || title.isBlank() || title.length()>64
            || description==null || description.length()>256 || target<1 || target>64 || objective==null || subject==null
            || subject.length()>192 || !subject.isEmpty() && ResourceLocation.tryParse(subject)==null || revision<1 || insightReward<0 || insightReward>1000)
            throw new IllegalArgumentException("Invalid contract definition bounds");
         if((objective==Objective.DISCOVERIES || objective==Objective.WORN_EQUIPMENT || objective==Objective.CAST_VARIETY) && !subject.isEmpty() && target>1)
            throw new IllegalArgumentException("One exact subject cannot satisfy multiple distinct observations");
         if(objective==Objective.PRACTICAL_TRIAL){if(target!=1)throw new IllegalArgumentException("Trial citation target must be one completed trial");PracticalTrialCitation.kind(subject);}
         if(objective==Objective.FIELD_EXPEDITION && (target!=FieldExpeditionProgress.STEPS.size() || !subject.isEmpty()))
            throw new IllegalArgumentException("Field expedition requires three fixed ordered stages and no subject filter");
      }
      public boolean sameRules(Definition other) {
         return other!=null && id.equals(other.id) && target==other.target && objective==other.objective && subject.equals(other.subject) && revision==other.revision && insightReward==other.insightReward;
      }
      public String ruleToken(){return objective.name()+"|"+target+"|"+subject+"|"+revision+"|"+insightReward;}
   }
   public static final List<Definition> DEFINITIONS=List.of(
      new Definition("practice","Grimoire Practice","Perform 10 verified Iron casts through the Master Grimoire after accepting.",10),
      new Definition("discoveries","New Spell Research","Discover 3 different Iron spells after accepting. Existing discoveries do not count.",3),
      new Definition("fieldwork","Field Researcher","Complete one Field Research site as a recorded participant after accepting.",1));
   public record Evidence(long acceptedAt,long tick,String subject,int gain) {
      public static final Evidence NONE=new Evidence(0,Long.MIN_VALUE,"",0);
      public Evidence {if(subject==null || subject.length()>192 || gain<0 || gain>64)throw new IllegalArgumentException("Evidence bounds");}
   }
   public record Row(Definition definition,boolean active,int progress,boolean available,Evidence evidence,boolean claimed) {
      public Row(Definition definition,boolean active,int progress,boolean available,Evidence evidence){this(definition,active,progress,available,evidence,false);}
      public Row(Definition definition,boolean active,int progress,boolean available){this(definition,active,progress,available,Evidence.NONE);}
      public Row(String id,boolean active,int progress){this(ResearchContracts.definition(id),active,progress,true);}
      public String id(){return definition.id();}
   }
   private static final class Progress { Definition definition; int count,lastGain; long acceptedAt; long lastTick=Long.MIN_VALUE; String lastSubject=""; Set<String> discoveries=new HashSet<>(), tickSubjects=new HashSet<>(), equipment=new HashSet<>(); Set<UUID> sites=new HashSet<>(); FieldExpeditionProgress expedition; PracticalTrialCitation trial; }
   private final Map<UUID,Map<String,Progress>> players=new LinkedHashMap<>();
   // Payment receipts outlive malformed/removed progress records. Never reconstruct from count.
   private final Map<UUID,Set<String>> paidContracts=new HashMap<>();
   private CompoundTag future;
   /** Other observers must not treat partially decoded unsupported records as verified completion. */
   public boolean readOnly(){return future!=null;}
   public static ResearchContracts get(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(ResearchContracts::load,ResearchContracts::new,"arcane_horizons_contracts");
   }
   public static Definition definition(String id) { return ResearchContractDefinitions.INSTANCE.all().get(id); }
   public List<Row> rows(UUID player) {
      return rows(player,ResearchContractDefinitions.INSTANCE.all());
   }
   public List<Row> rows(UUID player,Map<String,Definition> catalog) {
      if(readOnly())return List.of();
      var owned=players.getOrDefault(player,Map.of());
      List<Row> rows=new ArrayList<>();
      var paid=paidContracts.getOrDefault(player,Set.of());
      owned.forEach((id,p)->rows.add(new Row(p.definition,true,p.count,p.definition.sameRules(catalog.get(id)),new Evidence(p.acceptedAt,p.lastTick,p.lastSubject,p.lastGain),paid.contains(id))));
      catalog.values().stream().filter(d->!owned.containsKey(d.id())).sorted(Comparator.comparing(Definition::id)).limit(MAX_ROWS-rows.size())
         .forEach(d->rows.add(new Row(d,false,0,true,Evidence.NONE,paid.contains(d.id()))));
      return List.copyOf(rows);
   }
   public String accept(UUID player,String id,long tick) {
      return accept(player,id,tick,ResearchContractDefinitions.INSTANCE.all());
   }
   public String accept(UUID player,String id,long tick,Map<String,Definition> catalog) {
      if (future!=null) return "Contract storage is read-only (newer or invalid data); no changes made.";
      if (paidContracts.getOrDefault(player,Set.of()).contains(id))return "Reward already claimed; its payment receipt was retained.";
      var definition=catalog.get(id); if (definition==null) return "Unknown contract.";
      var owned=players.get(player);
      if (owned!=null && owned.containsKey(id)) return "Already accepted; progress was retained.";
      Set<String> known=new HashSet<>(paidContracts.getOrDefault(player,Set.of()));if(owned!=null)known.addAll(owned.keySet());
      if (known.size()>=MAX_CONTRACTS) return "Accepted contract limit reached; existing records and payment receipts were retained.";
      if (owned==null && players.size()>=MAX_PLAYERS) return "Contract storage limit reached; existing records were retained.";
      var progress=new Progress(); progress.acceptedAt=tick; progress.definition=definition;progress.expedition=new FieldExpeditionProgress(tick);
      players.computeIfAbsent(player,key->new LinkedHashMap<>()).put(id,progress); setDirty();
      return "Contract accepted. Only new server-observed evidence counts. No items or Insight were changed.";
   }
   public List<Definition> observe(UUID player,ResearchLedger.Domain domain,String action,String subject,int amount,long tick) {
      return observe(player,domain,action,subject,amount,tick,ResearchContractDefinitions.INSTANCE.all());
   }
   public List<Definition> observe(UUID player,ResearchLedger.Domain domain,String action,String subject,int amount,long tick,Map<String,Definition> catalog) {
      return observe(player,domain,action,subject,amount,tick,catalog,null);
   }
   public List<Definition> observe(UUID player,ResearchLedger.Domain domain,String action,String subject,int amount,long tick,Map<String,Definition> catalog,UUID occurrence) {
      if (future!=null || domain==null || action==null || subject==null || subject.length()>192 || ResourceLocation.tryParse(subject)==null) return List.of();
      var owned=players.get(player); if (owned==null) return List.of();
      List<Definition> completed=new ArrayList<>();
      for (var p:owned.values()) {
         var d=p.definition;
         if (!d.sameRules(catalog.get(d.id())) || p.count>=d.target() || tick<p.acceptedAt || !d.subject().isEmpty() && !d.subject().equals(subject)) continue;
         boolean cast=(domain==ResearchLedger.Domain.CASTING && action.equals("spell_cast") || domain==ResearchLedger.Domain.DISCOVERY && action.equals("spell_discovered")) && amount==1;
         boolean discovery=domain==ResearchLedger.Domain.DISCOVERY && action.equals("spell_discovered") && amount>=0;
         boolean field=domain==ResearchLedger.Domain.WORLD_OBSERVATION && action.equals("field_research_completed") && amount>=0 && occurrence!=null;
         boolean expedition=domain==ResearchLedger.Domain.WORLD_OBSERVATION && action.equals("field_expedition_checkpoint") && amount==0 && occurrence!=null;
         boolean craft=domain==ResearchLedger.Domain.CRAFTING && action.equals("item_crafted") && amount>0 && amount<=4096;
         boolean worn=domain==ResearchLedger.Domain.WORLD_OBSERVATION && action.equals("worn_equipment_observed") && amount==1;
         boolean repertoire=cast || domain==ResearchLedger.Domain.CASTING && action.equals("native_spell_cast") && amount==1;
         if (!(switch(d.objective()){case PRACTICE->cast;case DISCOVERIES->discovery;case FIELDWORK->field;case FIELD_EXPEDITION->expedition;case CRAFTED_ITEMS->craft;case WORN_EQUIPMENT->worn;case CAST_VARIETY->repertoire;case PRACTICAL_TRIAL->false;})) continue;
         if (tick<p.lastTick) continue;
         if(d.objective()==Objective.PRACTICE){
            if(tick>p.lastTick)p.tickSubjects.clear();
            if(!p.tickSubjects.add(subject))continue;
         }
         // Both distinct-spell objectives retain exact namespaced IDs, never a rolling ledger replay.
         if ((d.objective()==Objective.DISCOVERIES || d.objective()==Objective.CAST_VARIETY) && !p.discoveries.add(subject)) continue;
         if (d.objective()==Objective.FIELDWORK && !p.sites.add(occurrence)) continue;
         if (d.objective()==Objective.FIELD_EXPEDITION && !p.expedition.append(occurrence,subject,tick)) continue;
         if (d.objective()==Objective.WORN_EQUIPMENT && !p.equipment.add(subject)) continue;
         int before=p.count; p.count=Math.min(d.target(),p.count+(d.objective()==Objective.CRAFTED_ITEMS?amount:1));
         p.lastGain=p.count-before; p.lastTick=tick; p.lastSubject=subject; setDirty();
         if(p.count==d.target())completed.add(d);
      }
      return List.copyOf(completed);
   }
   /** Cite only actor-owned complete saved trials. Retained evidence may predate this citation contract. */
   public List<Definition> reviewTrials(UUID player,PracticalTrials finisher,PracticalTrials marksman,long now,Map<String,Definition> catalog){
      if(readOnly()||player==null||player.equals(new UUID(0,0))||now<0)return List.of();
      var owned=players.get(player);if(owned==null)return List.of();var completed=new ArrayList<Definition>();
      for(var p:owned.values()){
         var d=p.definition;if(d.objective()!=Objective.PRACTICAL_TRIAL||p.count!=0||!d.sameRules(catalog.get(d.id()))||now<p.acceptedAt||now<p.lastTick)continue;
         var source=PracticalTrialCitation.kind(d.subject())==PracticalTrials.Kind.FINISHER?finisher:marksman;
         if(source==null||source.readOnly())continue;var view=source.view(player);if(view.phase()!=PracticalTrials.Phase.COMPLETE)continue;
         var citation=new PracticalTrialCitation(view);if(now<citation.lastTick())continue;
         p.trial=citation;p.count=1;p.lastGain=1;p.lastTick=now;p.lastSubject=d.subject();completed.add(d);setDirty();
      }
      return List.copyOf(completed);
   }
   public boolean needsWornObservation(UUID player,String subject,long tick,Map<String,Definition> catalog){
      if(future!=null)return false;
      var owned=players.get(player);if(owned==null)return false;
      for(var p:owned.values()){
         var d=p.definition;
         if(d.objective()==Objective.WORN_EQUIPMENT && p.count<d.target() && tick>=p.acceptedAt && tick>=p.lastTick
            && d.sameRules(catalog.get(d.id())) && (subject==null || (d.subject().isEmpty() || d.subject().equals(subject)) && !p.equipment.contains(subject)))return true;
      }
      return false;
   }
   public record Claim(int paid,String message) {}
   /** Server-thread only. Stage book changes before committing; no client-supplied reward amount.
    * Normal saves retain the claim across copies/reloads. World data and player inventory are
    * separate Minecraft save files: this is not an atomic transaction across a process crash. */
   public Claim claim(UUID player,String id,String rules,net.minecraft.world.item.ItemStack book,Map<String,Definition> catalog){
      if(future!=null)return new Claim(0,"Contract storage is read-only (newer or invalid data); no changes made.");
      if(paidContracts.getOrDefault(player,Set.of()).contains(id))return new Claim(0,"Reward already claimed by this player in this world.");
      var p=players.getOrDefault(player,Map.of()).get(id);
      if(p==null || !p.definition.ruleToken().equals(rules) || !p.definition.sameRules(catalog.get(id)))
         return new Claim(0,"Contract rules changed or unavailable. Refresh before claiming.");
      int reward=p.definition.insightReward();
      if(p.count<p.definition.target() || reward==0)return new Claim(0,"This contract has no claimable reward.");
      if(!com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.isMaster(book) || book.getCount()!=1)
         return new Claim(0,"Use one owned Master Grimoire to receive the reward.");
      var staged=book.copy();
      if(!com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration.migrate(staged.getOrCreateTag()).usable())
         return new Claim(0,"Unsupported Grimoire data; reward retained.");
      var root=com.blueeyespark.schoolequipment.grimoire.GrimoireData.root(staged);
      if(root.getInt("InsightEconomyVersion")>2)return new Claim(0,"Unsupported Insight economy; reward retained.");
      int before=com.blueeyespark.schoolequipment.grimoire.GrimoireData.insight(staged);
      if((long)before+reward>Integer.MAX_VALUE)return new Claim(0,"Not enough Insight balance capacity. Reward retained.");
      com.blueeyespark.schoolequipment.grimoire.GrimoireData.persistBookId(staged,com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(book));
      int after=com.blueeyespark.schoolequipment.grimoire.GrimoireData.addInsight(staged,reward,"Contract: "+p.definition.title());
      if(after-before!=reward)return new Claim(0,"Reward could not be delivered; claim retained.");
      com.blueeyespark.schoolequipment.grimoire.GrimoireData.touch(staged);
      paidContracts.computeIfAbsent(player,key->new HashSet<>()).add(id);
      setDirty();book.setTag(staged.getTag());
      return new Claim(reward,"Claimed "+reward+" Insight. This contract cannot pay out again.");
   }
   public static void notifyCompleted(net.minecraft.server.level.ServerPlayer player,List<Definition> completed){
      if(player==null)return;
      for(var d:completed)player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Research contract complete: "+d.title()+" (completion recorded)")
         .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
   }
   /** Called at the actual site transition, not at deferred reward collection. Includes offline contributors. */
   static void fieldCompleted(ServerLevel level,ResearchSite site){
      if(site.status()!=ResearchSiteStatus.COMPLETED)return;
      ExpeditionJourneys.fieldCompleted(level,site);
      var data=get(level);long tick=level.getGameTime();var catalog=ResearchContractDefinitions.INSTANCE.all();
      for(var participant:site.contributions().keySet()){
         var completed=new ArrayList<>(data.observe(participant,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed",site.definitionId().toString(),0,tick,catalog,site.id()));
         if(FieldExpeditionProgress.supports(site))completed.addAll(data.observe(participant,ResearchLedger.Domain.WORLD_OBSERVATION,"field_expedition_checkpoint",site.definitionId().toString(),0,tick,catalog,site.id()));
         notifyCompleted(level.getServer().getPlayerList().getPlayer(participant),completed);
      }
   }
   @Override public CompoundTag save(CompoundTag root) {
      if (future!=null) return future.copy();
      root.putInt("Version",8); ListTag owners=new ListTag();
      players.forEach((id,owned)->{ CompoundTag owner=new CompoundTag(); owner.putUUID("Player",id); ListTag entries=new ListTag();
         owned.forEach((key,p)->{CompoundTag entry=new CompoundTag(); entry.putString("Id",key); entry.putInt("Count",p.count);
            entry.put("Definition",saveDefinition(p.definition));entry.putBoolean("Claimed",paidContracts.getOrDefault(id,Set.of()).contains(key));
            entry.putLong("AcceptedAt",p.acceptedAt); entry.putLong("Tick",p.lastTick); entry.putString("Subject",p.lastSubject); ListTag subjects=new ListTag();
            if(p.trial!=null)entry.put("TrialProof",p.trial.save());
            entry.putInt("LastGain",p.lastGain);ListTag sites=new ListTag();p.sites.stream().sorted().forEach(site->{var tag=new CompoundTag();tag.putUUID("Id",site);sites.add(tag);});entry.put("Sites",sites);
            if(p.definition.objective()==Objective.FIELD_EXPEDITION)entry.put("Expedition",p.expedition.save());
            ListTag tickSubjects=new ListTag();p.tickSubjects.stream().sorted().forEach(subject->tickSubjects.add(StringTag.valueOf(subject)));entry.put("TickSubjects",tickSubjects);
            ListTag equipment=new ListTag();p.equipment.stream().sorted().forEach(subject->equipment.add(StringTag.valueOf(subject)));entry.put("Equipment",equipment);
            p.discoveries.stream().sorted().forEach(s->subjects.add(StringTag.valueOf(s))); entry.put("Discoveries",subjects); entries.add(entry);});
         ListTag receipts=new ListTag();paidContracts.getOrDefault(id,Set.of()).stream().sorted().forEach(key->receipts.add(StringTag.valueOf(key)));
         owner.put("PaidContracts",receipts);owner.put("Contracts",entries); owners.add(owner);}); root.put("Players",owners); return root;
   }
   public static ResearchContracts load(CompoundTag root) {
      var data=new ResearchContracts(); if(root.getInt("Version")>8){data.future=root.copy();return data;}
      if(root.contains("Players") && !compoundList(root,"Players")){data.future=root.copy();return data;}
      var owners=root.getList("Players",Tag.TAG_COMPOUND);
      if(owners.size()>MAX_PLAYERS){data.future=root.copy();return data;}
      Set<UUID> seenOwners=new HashSet<>();
      for(int i=0;i<Math.min(owners.size(),MAX_PLAYERS);i++){
         var owner=owners.getCompound(i);
         if(!owner.hasUUID("Player") || !seenOwners.add(owner.getUUID("Player"))){data.future=root.copy();return data;}
         Map<String,Progress> entries=new LinkedHashMap<>(); var saved=owner.getList("Contracts",Tag.TAG_COMPOUND);
         if(owner.contains("Contracts") && !compoundList(owner,"Contracts")){data.future=root.copy();return data;}
         Set<String> paid=new HashSet<>();var receipts=owner.getList("PaidContracts",Tag.TAG_STRING);
         if(saved.size()>MAX_CONTRACTS || receipts.size()>MAX_CONTRACTS){data.future=root.copy();return data;}
         if(root.getInt("Version")>=5){
            if(owner.contains("PaidContracts") && !owner.contains("PaidContracts",Tag.TAG_LIST)){data.future=root.copy();return data;}
            if(owner.get("PaidContracts") instanceof ListTag raw && !raw.isEmpty() && raw.getElementType()!=Tag.TAG_STRING){data.future=root.copy();return data;}
            for(int k=0;k<receipts.size();k++){
               String id=receipts.getString(k);
               if(!validId(id)){data.future=root.copy();return data;}
               paid.add(id);
            }
         }
         for(int j=0;j<Math.min(saved.size(),MAX_CONTRACTS);j++){
            var entry=saved.getCompound(j); Definition d;
            // Import legacy receipts before parsing a possibly damaged definition/count.
            if(root.getInt("Version")>=4 && entry.getBoolean("Claimed")){
               String id=entry.getString("Id");
               if(!validId(id)){data.future=root.copy();return data;}
               paid.add(id);
            }
            try { d=root.getInt("Version")>=2?loadDefinition(entry.getCompound("Definition")):
               DEFINITIONS.stream().filter(v->v.id().equals(entry.getString("Id"))).findFirst().orElse(null); }
            catch(RuntimeException malformed){continue;}
            // Pre-reward formats never promised a payout, even if unknown fields were present.
            if(d!=null && root.getInt("Version")<4)d=new Definition(d.id(),d.title(),d.description(),d.target(),d.objective(),d.subject(),d.revision());
            if(d==null || !d.id().equals(entry.getString("Id")) || entries.containsKey(d.id()))continue;
            var p=new Progress(); p.definition=d; p.count=Math.max(0,Math.min(d.target(),entry.getInt("Count"))); p.lastTick=entry.contains("Tick",Tag.TAG_LONG)?entry.getLong("Tick"):Long.MIN_VALUE;
            p.acceptedAt=entry.getLong("AcceptedAt");
            p.expedition=FieldExpeditionProgress.load(entry.get("Expedition"),p.acceptedAt);
            p.lastGain=Math.max(0,Math.min(p.count,entry.getInt("LastGain")));
            p.lastSubject=entry.getString("Subject"); if(!validSubject(p.lastSubject,d))p.lastSubject="";
            var tickSubjects=entry.getList("TickSubjects",Tag.TAG_STRING);
            for(int k=0;k<Math.min(tickSubjects.size(),d.target());k++){String s=tickSubjects.getString(k);if(validSubject(s,d))p.tickSubjects.add(s);}
            if(p.tickSubjects.isEmpty() && !p.lastSubject.isEmpty())p.tickSubjects.add(p.lastSubject);
            var subjects=entry.getList("Discoveries",Tag.TAG_STRING);
            for(int k=0;k<Math.min(subjects.size(),d.target());k++){String s=subjects.getString(k); if(validSubject(s,d))p.discoveries.add(s);}
            var sites=entry.getList("Sites",Tag.TAG_COMPOUND);for(int k=0;k<Math.min(sites.size(),d.target());k++)if(sites.getCompound(k).hasUUID("Id"))p.sites.add(sites.getCompound(k).getUUID("Id"));
            var equipment=entry.getList("Equipment",Tag.TAG_STRING);
            for(int k=0;k<Math.min(equipment.size(),d.target());k++){String s=equipment.getString(k);if(validSubject(s,d))p.equipment.add(s);}
            if(d.objective()==Objective.DISCOVERIES || d.objective()==Objective.CAST_VARIETY)p.count=p.discoveries.size();
            if(d.objective()==Objective.WORN_EQUIPMENT)p.count=p.equipment.size();
            if(d.objective()==Objective.FIELD_EXPEDITION){
               p.count=p.expedition.count();p.lastGain=p.count==0?0:1;
               p.lastTick=p.count==0?Long.MIN_VALUE:p.expedition.checkpoints().get(p.count-1).tick();
               p.lastSubject=p.count==0?"":p.expedition.checkpoints().get(p.count-1).definition();
            }
            if(d.objective()==Objective.PRACTICAL_TRIAL){
               try{
                  if(root.getInt("Version")<8||!entry.contains("Count",Tag.TAG_INT)||!entry.contains("AcceptedAt",Tag.TAG_LONG)||p.acceptedAt<0
                     ||!entry.contains("Tick",Tag.TAG_LONG)||!entry.contains("Subject",Tag.TAG_STRING)||!entry.contains("LastGain",Tag.TAG_INT))throw new IllegalArgumentException("Trial citation in unsupported format");
                  if(entry.contains("TrialProof")){
                     if(!entry.contains("TrialProof",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Citation type");
                     p.trial=PracticalTrialCitation.load(entry.getCompound("TrialProof"));
                     if(entry.getInt("Count")!=1||entry.getInt("LastGain")!=1||!p.lastSubject.equals(d.subject())||p.lastTick<p.acceptedAt||p.lastTick<p.trial.lastTick())throw new IllegalArgumentException("Citation metadata mismatch");
                     p.count=1;
                  }else if(entry.getInt("Count")!=0||entry.getInt("LastGain")!=0||!p.lastSubject.isEmpty()||p.lastTick!=Long.MIN_VALUE)throw new IllegalArgumentException("Unproven trial count");
               }catch(RuntimeException invalid){data.future=root.copy();return data;}
            }else if(entry.contains("TrialProof")){data.future=root.copy();return data;}
            p.lastGain=Math.min(p.lastGain,p.count);
            if(p.lastSubject.isEmpty() || p.lastTick<p.acceptedAt)p.lastGain=0;
            entries.put(d.id(),p);
         }
         Set<String> known=new HashSet<>(paid);known.addAll(entries.keySet());
         if(known.size()>MAX_CONTRACTS){data.future=root.copy();return data;}
         if(!entries.isEmpty() || !paid.isEmpty()){
            data.players.put(owner.getUUID("Player"),entries);
            if(!paid.isEmpty())data.paidContracts.put(owner.getUUID("Player"),paid);
         }
      } return data;
   }
   public static CompoundTag saveDefinition(Definition d){
      var tag=new CompoundTag();tag.putString("Id",d.id());tag.putString("Title",d.title());tag.putString("Description",d.description());
      tag.putInt("Target",d.target());tag.putString("Objective",d.objective().name());tag.putString("Filter",d.subject());tag.putInt("Revision",d.revision());tag.putInt("InsightReward",d.insightReward());return tag;
   }
   private static boolean validId(String id){return !id.isEmpty() && id.length()<=128 && ResourceLocation.tryParse(id)!=null;}
   private static boolean compoundList(CompoundTag tag,String key){return tag.get(key) instanceof ListTag list && (list.isEmpty() || list.getElementType()==Tag.TAG_COMPOUND);}
   private static boolean validSubject(String subject,Definition d){return !subject.isEmpty() && subject.length()<=192
      && ResourceLocation.tryParse(subject)!=null && (d.subject().isEmpty() || d.subject().equals(subject));}
   public static Definition loadDefinition(CompoundTag tag){
      return new Definition(tag.getString("Id"),tag.getString("Title"),tag.getString("Description"),tag.getInt("Target"),
         Objective.valueOf(tag.getString("Objective")),tag.getString("Filter"),tag.getInt("Revision"),tag.getInt("InsightReward"));
   }
}
