package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.BestiarySnapshotPacket;
import io.redspace.ironsspellbooks.api.registry.*;
import io.redspace.ironsspellbooks.damage.DamageSources;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.gametest.*;
import io.netty.buffer.Unpooled;
@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class NativeDefense140GameTests {
   private static ResourceLocation id(String raw){return ResourceLocation.tryParse(raw);}
   private static Zombie target(GameTestHelper h,double resistance){return new Zombie(EntityType.ZOMBIE,h.getLevel()){@Override public double getAttributeValue(Attribute attribute){return attribute==AttributeRegistry.SPELL_RESIST.get()?resistance:super.getAttributeValue(attribute);}};}
   private static NativeDefenseReadings.Snapshot reading(){return new NativeDefenseReadings.Snapshot(true,List.of(new NativeDefenseReadings.Reading(id("irons_spellbooks:fire"),.75F)),0);}
   private static ObservedBestiary.Specimen sample(NativeDefenseReadings.Snapshot defenses){return new ObservedBestiary.Specimen(UUID.randomUUID(),10,false,ObservedBestiary.MobKind.UNDEAD,20,2,defenses);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Unsafe native defense input accepted");}
   @GameTest(template="empty") public static void capturedCoefficientsMatchNativeEngineWithoutDamagingSpecimen(GameTestHelper h){
      var target=target(h,1.5);float health=target.getHealth();var result=NativeDefenseReadings.capture(target);h.assertTrue(result.captured()&&!result.readings().isEmpty(),"Native engine readings missing: "+result);
      for(var row:result.readings()){var school=SchoolRegistry.REGISTRY.get().getValue(row.school());h.assertTrue(school!=null&&row.multiplier()==DamageSources.getResist(target,school)&&row.multiplier()<1,"Captured value diverged from native engine or inferred from damage");}
      h.assertTrue(target.getHealth()==health,"Reading damaged native specimen");h.succeed();
   }
   @GameTest(template="empty") public static void nativeVulnerabilityReadingsRemainExplicitEngineObservations(GameTestHelper h){
      var result=NativeDefenseReadings.capture(target(h,.5));h.assertTrue(!result.readings().isEmpty()&&result.readings().stream().allMatch(row->row.multiplier()>1)&&NativeDefenseReadings.text(result).contains("native vulnerability")&&NativeDefenseReadings.text(result).contains("not measured health-loss ratios"),"Native coefficient lost or mislabeled as measured combat evidence");h.succeed();
   }
   @GameTest(template="empty") public static void invalidAndUnstableProviderValuesAreOmittedRatherThanGuessed(GameTestHelper h){
      var invalid=NativeDefenseReadings.capture(target(h,Double.NaN));h.assertTrue(invalid.captured()&&invalid.readings().isEmpty()&&invalid.omitted()>0,"Nonfinite native readings were certified");
      var counter=new java.util.concurrent.atomic.AtomicInteger();var unstable=new Zombie(EntityType.ZOMBIE,h.getLevel()){@Override public double getAttributeValue(Attribute attribute){return attribute==AttributeRegistry.SPELL_RESIST.get()?1+counter.incrementAndGet()*.001:super.getAttributeValue(attribute);}};var result=NativeDefenseReadings.capture(unstable);h.assertTrue(result.captured()&&result.readings().isEmpty()&&result.omitted()>0,"Changing provider returned stable-looking fake evidence");h.succeed();
   }
   @GameTest(template="empty") public static void readingsFreezeAcrossRestudyAndRoundTripWithPrivateOwnership(GameTestHelper h){
      UUID owner=UUID.randomUUID();var data=new ObservedBestiary();var first=sample(reading());data.study(owner,id("minecraft:zombie"),first);var changed=new ObservedBestiary.Specimen(first.entityId(),20,true,ObservedBestiary.MobKind.OTHER,50,8,NativeDefenseReadings.UNKNOWN);var saved=data.save(new CompoundTag());
      h.assertTrue(!data.study(owner,id("minecraft:zombie"),changed).changed()&&saved.equals(data.save(new CompoundTag())),"Restudy overwrote historical native readings");var loaded=ObservedBestiary.load(saved);h.assertTrue(!loaded.readOnly()&&loaded.rows(owner).get(0).specimens().get(0).equals(first)&&loaded.rows(UUID.randomUUID()).isEmpty(),"Native readings changed on reload or leaked owners");h.succeed();
   }
   @GameTest(template="empty") public static void legacySpecimensMigrateWithUnknownRatherThanFabricatedReadings(GameTestHelper h){
      UUID owner=UUID.randomUUID();var data=new ObservedBestiary();data.study(owner,id("minecraft:zombie"),sample(NativeDefenseReadings.UNKNOWN));var legacy=data.save(new CompoundTag());legacy.putInt("Version",1);var specimen=legacy.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Types",Tag.TAG_COMPOUND).getCompound(0).getList("Samples",Tag.TAG_COMPOUND).getCompound(0);specimen.remove("Defenses");var loaded=ObservedBestiary.load(legacy);
      h.assertTrue(!loaded.readOnly()&&loaded.rows(owner).equals(data.rows(owner))&&!loaded.rows(owner).get(0).specimens().get(0).defenses().captured()&&loaded.save(new CompoundTag()).getInt("Version")==2,"Legacy specimen gained invented native evidence or lost traits");h.succeed();
   }
   @GameTest(template="empty") public static void malformedDefenseFieldsPreserveWholeBestiaryReadOnly(GameTestHelper h){
      UUID owner=UUID.randomUUID();var data=new ObservedBestiary();data.study(owner,id("minecraft:zombie"),sample(reading()));var saved=data.save(new CompoundTag());
      for(int mode=0;mode<4;mode++){var root=saved.copy();var defense=root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Types",Tag.TAG_COMPOUND).getCompound(0).getList("Samples",Tag.TAG_COMPOUND).getCompound(0).getCompound("Defenses");var rows=defense.getList("Readings",Tag.TAG_COMPOUND);if(mode==0)rows.getCompound(0).putFloat("Multiplier",Float.NaN);if(mode==1)rows.add(rows.getCompound(0).copy());if(mode==2)defense.putByte("Captured",(byte)2);if(mode==3)rows.getCompound(0).putDouble("Multiplier",.75);var loaded=ObservedBestiary.load(root);h.assertTrue(loaded.readOnly()&&loaded.rows(owner).isEmpty()&&root.equals(loaded.save(new CompoundTag())),"Malformed native readings were exposed or overwritten");}h.succeed();
   }
   @GameTest(template="empty") public static void nativeSnapshotValidationRejectsDuplicatesAndUnsafeValues(GameTestHelper h){
      for(float value:new float[]{Float.NaN,Float.POSITIVE_INFINITY,-1})rejects(h,()->new NativeDefenseReadings.Reading(id("test:school"),value));
      rejects(h,()->new NativeDefenseReadings.Snapshot(false,reading().readings(),0));rejects(h,()->new NativeDefenseReadings.Snapshot(true,List.of(reading().readings().get(0),reading().readings().get(0)),0));rejects(h,()->new NativeDefenseReadings.Snapshot(true,List.of(),-1));
      h.assertTrue(new NativeDefenseReadings.Reading(id("test:school"),0).multiplier()==0,"Zero native coefficient was lost");h.succeed();
   }
   @GameTest(template="empty") public static void defenseSnapshotWireRoundTripsWithCorrelation(GameTestHelper h){
      var entry=new ObservedBestiary.Entry(id("minecraft:zombie"),List.of(sample(reading())));var packet=new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1,List.of(entry),false,"Native readings");var b=new FriendlyByteBuf(Unpooled.buffer());try{BestiarySnapshotPacket.encode(packet,b);var decoded=BestiarySnapshotPacket.decode(b);h.assertTrue(packet.equals(decoded)&&decoded.matches(packet.bookId(),packet.requestId())&&!decoded.matches(packet.bookId(),UUID.randomUUID())&&b.readableBytes()==0,"Native readings/correlation changed on wire");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void fullBestiaryWireBudgetKeepsSpecimensAndReportsOmissions(GameTestHelper h){
      var rows=new ArrayList<NativeDefenseReadings.Reading>();for(int i=0;i<32;i++)rows.add(new NativeDefenseReadings.Reading(id("test:"+"s".repeat(184)+String.format(Locale.ROOT,"%03d",i)),.75F));var defenses=new NativeDefenseReadings.Snapshot(true,rows,0);var entries=new ArrayList<ObservedBestiary.Entry>();for(int i=0;i<64;i++){var specimens=new ArrayList<ObservedBestiary.Specimen>();for(int j=0;j<8;j++)specimens.add(sample(defenses));entries.add(new ObservedBestiary.Entry(id("test:"+"t".repeat(184)+String.format(Locale.ROOT,"%03d",i)),specimens));}
      rejects(h,()->new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),512,entries,false,""));var bounded=BestiarySnapshotPacket.boundedEntries(entries);h.assertTrue(bounded.size()==64&&bounded.stream().mapToInt(e->e.specimens().size()).sum()==512&&bounded.stream().flatMap(e->e.specimens().stream()).mapToInt(s->s.defenses().readings().size()).sum()==1024&&bounded.get(63).specimens().get(7).defenses().omitted()==32&&entries.get(63).specimens().get(7).defenses().readings().size()==32,"Transport clipping lost specimens, mutated saved readings or hid omissions");
      var packet=new BestiarySnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),512,bounded,false,"");var b=new FriendlyByteBuf(Unpooled.buffer());try{BestiarySnapshotPacket.encode(packet,b);h.assertTrue(b.readableBytes()<256*1024&&packet.equals(BestiarySnapshotPacket.decode(b)),"Maximum canonical ID defense payload exceeded 256KiB or lost its clipped values");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void unknownReadingsNeverDisplayAResistanceOrVulnerabilityClaim(GameTestHelper h){
      String text=NativeDefenseReadings.text(NativeDefenseReadings.UNKNOWN);h.assertTrue(text.contains("not captured")&&!text.contains("native resistance")&&!text.contains("native vulnerability")&&NativeDefenseReadings.UNKNOWN.equals(NativeDefenseReadings.load(NativeDefenseReadings.save(NativeDefenseReadings.UNKNOWN))),"Unknown native state gained a classified defense");h.succeed();
   }
}
