package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record BestiarySnapshotPacket(UUID bookId,UUID requestId,int revision,List<ObservedBestiary.Entry> entries,boolean readOnly,String notice,List<BestiaryCombatEvidence.Evidence> combat,boolean combatAvailable) {
   public BestiarySnapshotPacket(UUID bookId,UUID requestId,int revision,List<ObservedBestiary.Entry> entries,boolean readOnly,String notice){this(bookId,requestId,revision,entries,readOnly,notice,List.of(),false);}
   public static final int MAX_DEFENSE_READINGS=1024;
   public static final int MAX_WIRE_BYTES=320*1024;
   public BestiarySnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);entries=List.copyOf(entries);notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
      combat=List.copyOf(combat);var proofs=new HashSet<String>();for(var proof:combat)if(!BestiaryCombatEvidence.matchesStudy(entries,proof)||!proofs.add(proof.specimen()+"|"+proof.school()))throw new IllegalArgumentException("Unowned or duplicate combat evidence");
      if(combat.size()>BestiaryCombatEvidence.MAX_RECORDS||!combatAvailable&&!combat.isEmpty()||readOnly&&combatAvailable)throw new IllegalArgumentException("Combat snapshot bounds/state");
      int samples=entries.stream().mapToInt(e->e.specimens().size()).sum();
      if(entries.stream().flatMap(e->e.specimens().stream()).mapToInt(s->s.defenses().readings().size()).sum()>MAX_DEFENSE_READINGS)throw new IllegalArgumentException("Bestiary defense wire budget");
      if(bookId.equals(new UUID(0,0))||requestId.equals(new UUID(0,0))||revision<samples||entries.size()>ObservedBestiary.MAX_TYPES
            ||readOnly&&!entries.isEmpty()||entries.stream().map(ObservedBestiary.Entry::entityType).distinct().count()!=entries.size())throw new IllegalArgumentException("Invalid bestiary snapshot");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   /** Transport clipping never removes specimens or changes stored observations; omitted readings remain explicit. */
   public static List<ObservedBestiary.Entry> boundedEntries(List<ObservedBestiary.Entry> entries){
      var out=new ArrayList<ObservedBestiary.Entry>();int available=MAX_DEFENSE_READINGS;
      for(var entry:entries){var samples=new ArrayList<ObservedBestiary.Specimen>();for(var sample:entry.specimens()){var defenses=sample.defenses().trim(available);available-=defenses.readings().size();samples.add(new ObservedBestiary.Specimen(sample.entityId(),sample.observedAt(),sample.fireImmune(),sample.mobKind(),sample.maxHealth(),sample.armor(),defenses));}out.add(new ObservedBestiary.Entry(entry.entityType(),samples));}return List.copyOf(out);
   }
   public static void encode(BestiarySnapshotPacket p,FriendlyByteBuf b){
      int start=b.writerIndex();
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.entries.size());
      for(var entry:p.entries){b.writeUtf(entry.entityType().toString(),192);b.writeVarInt(entry.specimens().size());for(var sample:entry.specimens()){
         b.writeUUID(sample.entityId());b.writeVarLong(sample.observedAt());b.writeBoolean(sample.fireImmune());b.writeEnum(sample.mobKind());b.writeFloat(sample.maxHealth());b.writeVarInt(sample.armor());
         var defenses=sample.defenses();b.writeBoolean(defenses.captured());b.writeVarInt(defenses.omitted());b.writeVarInt(defenses.readings().size());for(var reading:defenses.readings()){b.writeUtf(reading.school().toString(),192);b.writeFloat(reading.multiplier());}
      }}
      b.writeBoolean(p.combatAvailable);b.writeVarInt(p.combat.size());for(var proof:p.combat){b.writeUUID(proof.specimen());b.writeUtf(proof.creature().toString(),192);b.writeUtf(proof.school().toString(),192);b.writeUtf(proof.spell().toString(),192);b.writeVarLong(proof.tick());b.writeFloat(proof.multiplier());b.writeFloat(proof.eventDamage());b.writeFloat(proof.healthLost());}
      if(b.writerIndex()-start>MAX_WIRE_BYTES)throw new IllegalArgumentException("Bestiary wire byte bound");
   }
   private static int count(FriendlyByteBuf b,int max){int n=b.readVarInt();if(n<0||n>max)throw new IllegalArgumentException("Bestiary wire bound");return n;}
   public static BestiarySnapshotPacket decode(FriendlyByteBuf b){
      if(b.readableBytes()>MAX_WIRE_BYTES)throw new IllegalArgumentException("Bestiary wire byte bound");
      UUID book=b.readUUID(),request=b.readUUID();int revision=count(b,Integer.MAX_VALUE);boolean readOnly=b.readBoolean();String notice=b.readUtf(192);
      int size=count(b,ObservedBestiary.MAX_TYPES);List<ObservedBestiary.Entry> entries=new ArrayList<>();int budget=MAX_DEFENSE_READINGS;
      for(int i=0;i<size;i++){
         String raw=b.readUtf(192);var id=ResourceLocation.tryParse(raw);if(id==null||id.getPath().isEmpty()||!raw.equals(id.toString()))throw new IllegalArgumentException("Noncanonical bestiary type");
         int samples=count(b,ObservedBestiary.MAX_SAMPLES);List<ObservedBestiary.Specimen> specimens=new ArrayList<>();
         for(int j=0;j<samples;j++){
            UUID entity=b.readUUID();long tick=b.readVarLong();boolean fire=b.readBoolean();var kind=b.readEnum(ObservedBestiary.MobKind.class);float health=b.readFloat();int armor=b.readVarInt();
            int captured=b.readUnsignedByte();if(captured>1)throw new IllegalArgumentException("Native defense flag");int omitted=count(b,NativeDefenseReadings.MAX_OMITTED),readingCount=count(b,NativeDefenseReadings.MAX_ROWS);if(readingCount>budget)throw new IllegalArgumentException("Bestiary defense wire budget");budget-=readingCount;
            var readings=new ArrayList<NativeDefenseReadings.Reading>();for(int k=0;k<readingCount;k++){String school=b.readUtf(192);var key=ResourceLocation.tryParse(school);if(key==null||!key.toString().equals(school))throw new IllegalArgumentException("Native defense school");readings.add(new NativeDefenseReadings.Reading(key,b.readFloat()));}
            specimens.add(new ObservedBestiary.Specimen(entity,tick,fire,kind,health,armor,new NativeDefenseReadings.Snapshot(captured==1,readings,omitted)));
         }
         entries.add(new ObservedBestiary.Entry(id,specimens));
      }
      int available=b.readUnsignedByte();if(available>1)throw new IllegalArgumentException("Combat availability flag");int proofCount=count(b,BestiaryCombatEvidence.MAX_RECORDS);var proofs=new ArrayList<BestiaryCombatEvidence.Evidence>();
      for(int i=0;i<proofCount;i++){UUID specimen=b.readUUID();var creature=reference(b);var school=reference(b);var spell=reference(b);proofs.add(new BestiaryCombatEvidence.Evidence(specimen,creature,school,spell,b.readVarLong(),b.readFloat(),b.readFloat(),b.readFloat()));}
      return new BestiarySnapshotPacket(book,request,revision,entries,readOnly,notice,proofs,available==1);
   }
   private static ResourceLocation reference(FriendlyByteBuf b){String raw=b.readUtf(192);var id=ResourceLocation.tryParse(raw);if(id==null||id.getPath().isEmpty()||!id.toString().equals(raw))throw new IllegalArgumentException("Combat reference");return id;}
   public static void handle(BestiarySnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ObservedBestiaryScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
