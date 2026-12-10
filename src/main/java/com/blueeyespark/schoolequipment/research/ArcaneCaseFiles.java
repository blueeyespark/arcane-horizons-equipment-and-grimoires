package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Private dossiers assemble verified research already owned by the actor; no grants or inferred facts. */
public final class ArcaneCaseFiles extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=2048,MAX_CASES=16,MAX_ROWS=32;
   public static final String STORAGE_NAME="arcane_horizons_case_files";
   public static final UUID NONE=new UUID(0,0);
   public enum Kind{CONTRACT,CREATURE_TYPES,SPECIMENS}
   public enum Action{ACCEPT,REVIEW,CLOSE}
   public record Step(Kind kind,String subject,int target,String instruction){
      public Step{
         Objects.requireNonNull(kind);Objects.requireNonNull(subject);
         if(!plain(instruction,192)||target<1||target>64||(kind==Kind.CONTRACT?(!reference(subject)||target!=1):!subject.isEmpty()))throw new IllegalArgumentException("Invalid case evidence step");
      }
   }
   public record Definition(ResourceLocation id,String title,String question,int revision,List<Step> steps){
      public Definition{
         if(!ArcaneCaseFiles.id(id)||!plain(title,64)||!plain(question,256)||revision<1)throw new IllegalArgumentException("Invalid case definition");
         steps=List.copyOf(steps);if(steps.isEmpty()||steps.size()>4)throw new IllegalArgumentException("Case step bound");
      }
   }
   public record Proof(long tick,String summary){public Proof{if(tick<0||!plain(summary,192))throw new IllegalArgumentException("Invalid case proof");}}
   public record File(Definition definition,long acceptedAt,List<Proof> proofs,long closedAt){
      public File{
         Objects.requireNonNull(definition);proofs=List.copyOf(proofs);
         if(acceptedAt<0||proofs.size()>definition.steps.size()||closedAt< -1||closedAt>=0&&(proofs.size()!=definition.steps.size()||closedAt<acceptedAt))throw new IllegalArgumentException("Invalid case state");
         long previous=acceptedAt;for(var proof:proofs){if(proof.tick<previous)throw new IllegalArgumentException("Case evidence chronology");previous=proof.tick;}
         if(closedAt>=0&&closedAt<previous)throw new IllegalArgumentException("Case close chronology");
      }
   }
   public record Row(Definition definition,File file,boolean available){public Row{Objects.requireNonNull(definition);if(file!=null&&!file.definition.equals(definition))throw new IllegalArgumentException("Case row identity");}}
   public record Result(boolean success,boolean changed,String message){}
   private static final class Owner{int revision;final Map<ResourceLocation,File> files=new TreeMap<>();}
   private final Map<UUID,Owner> players=new HashMap<>();private CompoundTag preserved;
   public ArcaneCaseFiles(){}
   public static ArcaneCaseFiles get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(ArcaneCaseFiles::load,ArcaneCaseFiles::new,STORAGE_NAME);}
   public boolean readOnly(){return preserved!=null;}
   private static boolean owner(UUID player){return player!=null&&!player.equals(NONE);}
   private static boolean id(ResourceLocation id){return id!=null&&!id.getPath().isEmpty()&&id.toString().length()<=192;}
   private static boolean plain(String value,int max){return value!=null&&!value.isEmpty()&&value.length()<=max&&value.equals(ResearchLeads.clean(value,max));}
   private static boolean reference(String value){var parsed=ResourceLocation.tryParse(value);return !value.isEmpty()&&value.length()<=128&&parsed!=null&&!parsed.getPath().isEmpty()&&(!value.contains(":")||parsed.toString().equals(value));}
   public static Map<ResourceLocation,Definition> definitions(){return CaseFileDefinitions.INSTANCE.all();}
   /** Reserved built-ins stay stable while authored cases reload independently. */
   public static Map<ResourceLocation,Definition> builtins(){
      var field=new ResourceLocation("school_equipment_complements","field_safety_dossier");
      var research=new ResourceLocation("school_equipment_complements","spell_research_dossier");
      var practical=new ResourceLocation("school_equipment_complements","practical_field_dossier");
      return Map.of(field,new Definition(field,"Field Safety Dossier","What equipment preparation, creature observations and completed fieldwork can you demonstrate?",1,List.of(
         new Step(Kind.CONTRACT,"school_equipment_complements:equipment_study",1,"Complete the accepted Equipment Field Study contract."),
         new Step(Kind.CREATURE_TYPES,"",2,"Study two different creature types in your personal Bestiary."),
         new Step(Kind.CONTRACT,"fieldwork",1,"Complete the accepted Field Researcher contract as a recorded site participant."))),
         research,new Definition(research,"Spell Research Dossier","Can your spell practice and new discoveries be backed by recorded research and specimen notes?",1,List.of(
         new Step(Kind.CONTRACT,"practice",1,"Complete the accepted Grimoire Practice contract."),
         new Step(Kind.CONTRACT,"discoveries",1,"Complete the accepted New Spell Research contract."),
         new Step(Kind.SPECIMENS,"",3,"Study three distinct specimens in your personal Bestiary."))),
         practical,new Definition(practical,"Practical Field Dossier","Can your practical spell outcomes be supported by completed trials and personal creature studies?",1,List.of(
         new Step(Kind.CONTRACT,"school_equipment_complements:finisher_citation",1,"Cite completed Spell Finisher proof on the Research Contracts board."),
         new Step(Kind.CONTRACT,"school_equipment_complements:marksman_citation",1,"Cite completed Spell Marksman proof on the Research Contracts board."),
         new Step(Kind.CREATURE_TYPES,"",2,"Study two creature types in your personal Bestiary; trial hits do not create specimen studies."))));
   }
   private static void catalog(Map<ResourceLocation,Definition> catalog){if(catalog==null||catalog.size()>MAX_CASES)throw new IllegalArgumentException("Case catalog bound");catalog.forEach((id,d)->{if(d==null||!d.id.equals(id))throw new IllegalArgumentException("Case catalog identity");});}
   public int revision(UUID player){var state=players.get(player);return readOnly()||state==null?0:state.revision;}
   public List<Row> rows(UUID player,Map<ResourceLocation,Definition> catalog){
      catalog(catalog);if(readOnly())return List.of();var state=players.get(player);Map<ResourceLocation,Row> rows=new TreeMap<>();
      catalog.forEach((id,d)->rows.put(id,new Row(d,null,true)));
      if(state!=null)state.files.forEach((id,file)->rows.put(id,new Row(file.definition,file,file.definition.equals(catalog.get(id)))));
      return List.copyOf(rows.values());
   }
   private static Result reject(String message){return new Result(false,false,message);}
   /** Evidence is read from the actor's own saved systems here, never accepted from a request. */
   public static String evidence(UUID player,Step step,ResearchContracts contracts,Map<String,ResearchContracts.Definition> contractCatalog,ObservedBestiary bestiary){
      if(step.kind==Kind.CONTRACT){
         if(contracts.readOnly())return null;
         return contracts.rows(player,contractCatalog).stream().filter(row->row.id().equals(step.subject)&&row.active()&&row.available()&&row.progress()==row.definition().target())
            .findFirst().map(row->ResearchLeads.clean("Completed accepted contract "+row.id()+"; definition revision "+row.definition().revision()+"; "+row.progress()+" / "+row.definition().target(),192)).orElse(null);
      }
      if(bestiary.readOnly())return null;var rows=bestiary.rows(player);int count=step.kind==Kind.CREATURE_TYPES?rows.size():(int)rows.stream().flatMap(row->row.specimens().stream()).map(ObservedBestiary.Specimen::entityId).distinct().count();
      return count<step.target?null:ResearchLeads.clean("Personal Bestiary: "+count+(step.kind==Kind.CREATURE_TYPES?" distinct recorded creature types":" distinct recorded specimens")+"; source revision "+bestiary.revision(player),192);
   }
   public Result change(UUID player,int expectedRevision,Action action,ResourceLocation id,Map<ResourceLocation,Definition> catalog,ResearchContracts contracts,Map<String,ResearchContracts.Definition> contractCatalog,ObservedBestiary bestiary,long now){
      if(readOnly())return reject("Case files are preserved read-only. No investigation changed.");
      try{catalog(catalog);}catch(RuntimeException invalid){return reject("Case definitions are unavailable.");}
      Owner state=players.get(player);int revision=state==null?0:state.revision;
      if(!owner(player)||action==null||!id(id)||now<0||expectedRevision!=revision||revision==Integer.MAX_VALUE)return reject("Case files changed. REFRESH before editing.");
      File file=state==null?null:state.files.get(id);Definition definition=catalog.get(id);
      if(definition==null||file!=null&&!file.definition.equals(definition))return reject("This investigation is archived because its definition changed or was removed.");
      if(action==Action.ACCEPT){
         if(file!=null)return new Result(true,false,"That investigation is already accepted; its evidence is retained.");
         if(state==null&&players.size()>=MAX_PLAYERS||state!=null&&state.files.size()>=MAX_CASES)return reject("Case capacity is full; existing investigations were retained.");
         if(state==null){state=new Owner();players.put(player,state);}state.files.put(id,new File(definition,now,List.of(),-1));
      }else{
         if(file==null)return reject("ACCEPT this case before recording evidence.");
         if(file.closedAt>=0)return new Result(true,false,"This dossier is already closed. Its original evidence remains readable.");
         if(now<file.acceptedAt||!file.proofs.isEmpty()&&now<file.proofs.get(file.proofs.size()-1).tick)return reject("Investigation time moved backward. No evidence changed.");
         if(action==Action.REVIEW){
            if(file.proofs.size()==definition.steps.size())return new Result(true,false,"All required evidence is recorded. CLOSE the dossier when ready.");
            String proof=evidence(player,definition.steps.get(file.proofs.size()),contracts,contractCatalog,bestiary);
            if(proof==null)return reject("The next step has no current verified evidence. Complete its requirements, then REVIEW.");
            var proofs=new ArrayList<>(file.proofs);proofs.add(new Proof(now,proof));state.files.put(id,new File(definition,file.acceptedAt,proofs,-1));
         }else{
            if(file.proofs.size()!=definition.steps.size())return reject("Record every ordered evidence step before closing this dossier.");
            state.files.put(id,new File(definition,file.acceptedAt,file.proofs,now));
         }
      }
      state.revision++;setDirty();return new Result(true,true,action==Action.ACCEPT?"Investigation accepted. REVIEW records one verified evidence step at a time.":action==Action.REVIEW?"Verified evidence recorded in this personal case file.":"Dossier closed with its retained evidence. No progression or reward was granted.");
   }
   public static CompoundTag definitionTag(Definition d){
      CompoundTag tag=new CompoundTag();tag.putString("Id",d.id.toString());tag.putString("Title",d.title);tag.putString("Question",d.question);tag.putInt("Revision",d.revision);ListTag steps=new ListTag();
      for(var step:d.steps){CompoundTag row=new CompoundTag();row.putString("Kind",step.kind.name());row.putString("Subject",step.subject);row.putInt("Target",step.target);row.putString("Instruction",step.instruction);steps.add(row);}tag.put("Steps",steps);return tag;
   }
   public static CompoundTag fileTag(File file){CompoundTag tag=new CompoundTag();tag.put("Definition",definitionTag(file.definition));tag.putLong("AcceptedAt",file.acceptedAt);tag.putLong("ClosedAt",file.closedAt);ListTag proofs=new ListTag();for(var proof:file.proofs){CompoundTag row=new CompoundTag();row.putLong("Tick",proof.tick);row.putString("Summary",proof.summary);proofs.add(row);}tag.put("Proofs",proofs);return tag;}
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);ListTag owners=new ListTag();players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{CompoundTag row=new CompoundTag();row.putUUID("Player",pair.getKey());row.putInt("Revision",pair.getValue().revision);ListTag files=new ListTag();pair.getValue().files.values().forEach(file->files.add(fileTag(file)));row.put("Files",files);owners.add(row);});root.put("Players",owners);return root;
   }
   private static boolean list(CompoundTag tag,String key,int type){return tag.get(key) instanceof ListTag rows&&(rows.isEmpty()||rows.getElementType()==type);}
   private static void shape(CompoundTag tag,Set<String> fields){if(!tag.getAllKeys().equals(fields))throw new IllegalArgumentException("Unsupported case fields");}
   public static Definition readDefinition(CompoundTag tag){
      shape(tag,Set.of("Id","Title","Question","Revision","Steps"));if(!tag.contains("Id",Tag.TAG_STRING)||!tag.contains("Title",Tag.TAG_STRING)||!tag.contains("Question",Tag.TAG_STRING)||!tag.contains("Revision",Tag.TAG_INT)||!list(tag,"Steps",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Case definition schema");
      String raw=tag.getString("Id");var id=ResourceLocation.tryParse(raw);if(id==null||!raw.equals(id.toString()))throw new IllegalArgumentException("Case identity");
      ListTag rows=tag.getList("Steps",Tag.TAG_COMPOUND);if(rows.size()>4)throw new IllegalArgumentException("Case steps bound");List<Step> steps=new ArrayList<>();
      for(Tag value:rows){var row=(CompoundTag)value;shape(row,Set.of("Kind","Subject","Target","Instruction"));if(!row.contains("Kind",Tag.TAG_STRING)||!row.contains("Subject",Tag.TAG_STRING)||!row.contains("Target",Tag.TAG_INT)||!row.contains("Instruction",Tag.TAG_STRING))throw new IllegalArgumentException("Case step schema");steps.add(new Step(Kind.valueOf(row.getString("Kind")),row.getString("Subject"),row.getInt("Target"),row.getString("Instruction")));}
      return new Definition(id,tag.getString("Title"),tag.getString("Question"),tag.getInt("Revision"),steps);
   }
   public static File readFile(CompoundTag tag){
      shape(tag,Set.of("Definition","AcceptedAt","ClosedAt","Proofs"));if(!tag.contains("Definition",Tag.TAG_COMPOUND)||!tag.contains("AcceptedAt",Tag.TAG_LONG)||!tag.contains("ClosedAt",Tag.TAG_LONG)||!list(tag,"Proofs",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Case file schema");
      ListTag rows=tag.getList("Proofs",Tag.TAG_COMPOUND);if(rows.size()>4)throw new IllegalArgumentException("Case proofs bound");List<Proof> proofs=new ArrayList<>();for(Tag value:rows){var row=(CompoundTag)value;shape(row,Set.of("Tick","Summary"));if(!row.contains("Tick",Tag.TAG_LONG)||!row.contains("Summary",Tag.TAG_STRING))throw new IllegalArgumentException("Case proof schema");proofs.add(new Proof(row.getLong("Tick"),row.getString("Summary")));}
      return new File(readDefinition(tag.getCompound("Definition")),tag.getLong("AcceptedAt"),proofs,tag.getLong("ClosedAt"));
   }
   public static ArcaneCaseFiles load(CompoundTag root){
      ArcaneCaseFiles data=new ArcaneCaseFiles();try{
         shape(root,Set.of("Version","Players"));if(!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION||!list(root,"Players",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Case root schema");
         ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Case owner bound");
         for(Tag raw:owners){var row=(CompoundTag)raw;shape(row,Set.of("Player","Revision","Files"));if(!row.hasUUID("Player")||!row.contains("Revision",Tag.TAG_INT)||!list(row,"Files",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Case owner schema");
            UUID player=row.getUUID("Player");Owner state=new Owner();state.revision=row.getInt("Revision");ListTag files=row.getList("Files",Tag.TAG_COMPOUND);if(!owner(player)||data.players.containsKey(player)||files.size()>MAX_CASES||state.revision<files.size())throw new IllegalArgumentException("Case owner bounds");
            int minimum=0;for(Tag value:files){File file=readFile((CompoundTag)value);if(state.files.putIfAbsent(file.definition.id,file)!=null)throw new IllegalArgumentException("Duplicate case");minimum+=1+file.proofs.size()+(file.closedAt>=0?1:0);}if(state.revision<minimum)throw new IllegalArgumentException("Case revision predates changes");data.players.put(player,state);
         }
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}return data;
   }
}
