package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.ObservedBestiary;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ObservedBestiaryGameTests {
   private static final UUID A=new UUID(97,1),B=new UUID(97,2),SAMPLE=new UUID(97,3),ZERO=new UUID(0,0);
   private static final ResourceLocation TYPE=id("minecraft:zombie");
   private static ResourceLocation id(String value){return ResourceLocation.tryParse(value);}
   private static ObservedBestiary.Specimen sample(UUID entity){return new ObservedBestiary.Specimen(entity,100,false,ObservedBestiary.MobKind.UNDEAD,20F,2);}
   private static ObservedBestiary recorded(){var data=new ObservedBestiary();data.study(A,TYPE,sample(SAMPLE));return data;}
   private static CompoundTag owner(UUID player,int revision){var row=new CompoundTag();row.putUUID("Player",player);row.putInt("Revision",revision);row.put("Types",new ListTag());return row;}
   private static CompoundTag root(CompoundTag...owners){var root=new CompoundTag();root.putInt("Version",1);var rows=new ListTag();for(var owner:owners)rows.add(owner);root.put("Players",rows);return root;}
   private static CompoundTag owner(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag type(CompoundTag root){return owner(root).getList("Types",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag specimen(CompoundTag root){return type(root).getList("Samples",Tag.TAG_COMPOUND).getCompound(0);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid bestiary record accepted");}
   private static void preserved(GameTestHelper h,CompoundTag root){
      var expected=root.copy();var data=ObservedBestiary.load(root);
      h.assertTrue(data.readOnly()&&data.rows(A).isEmpty()&&data.revision(A)==0&&!data.study(A,TYPE,sample(SAMPLE)).changed()
         &&!data.remove(A,0,TYPE).changed()&&data.save(new CompoundTag()).equals(expected),"Unsupported bestiary exposed partial records or changed its preserved save");
   }
   @GameTest(template="empty") public static void readingFreshBestiaryNeverCreatesOwners(GameTestHelper h){
      var data=new ObservedBestiary();var before=data.save(new CompoundTag());
      h.assertTrue(data.rows(A).isEmpty()&&data.revision(A)==0&&!data.isDirty()&&data.save(new CompoundTag()).equals(before),"Read initialized mutable bestiary ownership");h.succeed();
   }
   @GameTest(template="empty") public static void repeatedSpecimenKeepsOriginalTraitsWithoutDirtying(GameTestHelper h){
      var data=recorded();data.setDirty(false);var before=data.save(new CompoundTag());
      var changed=new ObservedBestiary.Specimen(SAMPLE,200,true,ObservedBestiary.MobKind.OTHER,50F,8);var result=data.study(A,TYPE,changed);
      h.assertTrue(result.success()&&!result.changed()&&!data.isDirty()&&data.revision(A)==1&&data.rows(A).get(0).specimens().get(0).equals(sample(SAMPLE))&&before.equals(data.save(new CompoundTag())),"Repeat study rewrote a frozen observation or revision");h.succeed();
   }
   @GameTest(template="empty") public static void entryListsAndPublishedRowsAreImmutableSnapshots(GameTestHelper h){
      var mutable=new ArrayList<>(List.of(sample(SAMPLE)));var entry=new ObservedBestiary.Entry(TYPE,mutable);mutable.clear();
      h.assertTrue(entry.specimens().size()==1,"Entry aliases its producer list");rejects(h,()->entry.specimens().clear());
      var data=recorded();var rows=data.rows(A);data.study(A,TYPE,sample(new UUID(97,4)));
      h.assertTrue(rows.get(0).specimens().size()==1&&data.rows(A).get(0).specimens().size()==2,"Published rows mutated after another study");rejects(h,()->rows.clear());h.succeed();
   }
   @GameTest(template="empty") public static void distinctSpecimensRetainVariantTraitsRatherThanSpeciesAssumptions(GameTestHelper h){
      var data=recorded();var other=new ObservedBestiary.Specimen(new UUID(97,4),150,true,ObservedBestiary.MobKind.OTHER,30.5F,6);data.study(A,TYPE,other);
      var rows=data.rows(A).get(0).specimens();h.assertTrue(rows.size()==2&&!rows.get(0).fireImmune()&&rows.get(1).fireImmune()&&rows.get(1).mobKind()==ObservedBestiary.MobKind.OTHER&&rows.get(1).maxHealth()==30.5F&&data.revision(A)==2,"Different native specimen traits were merged or inferred across a species");h.succeed();
   }
   @GameTest(template="empty") public static void studyOwnershipAndSpecimenDedupArePlayerScoped(GameTestHelper h){
      var data=recorded();h.assertTrue(data.rows(B).isEmpty()&&data.revision(B)==0&&data.study(B,TYPE,sample(SAMPLE)).changed()&&data.rows(A).size()==1&&data.rows(B).size()==1,"Another player's study leaked or globally consumed specimen identity");h.succeed();
   }
   @GameTest(template="empty") public static void sameSpecimenIdentityCanRecordAnObservedMorphType(GameTestHelper h){
      var data=recorded();var morph=id("test:morphed");h.assertTrue(data.study(A,morph,sample(SAMPLE)).changed()&&data.rows(A).size()==2&&data.revision(A)==2,"An observed type change was suppressed as a global specimen duplicate");h.succeed();
   }
   @GameTest(template="empty") public static void specimenLimitRetainsFirstEightWithoutEviction(GameTestHelper h){
      var data=new ObservedBestiary();for(int i=0;i<8;i++)h.assertTrue(data.study(A,TYPE,sample(new UUID(98,i+1))).changed(),"Valid specimen rejected");data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(!data.study(A,TYPE,sample(new UUID(98,9))).changed()&&data.rows(A).get(0).specimens().size()==8&&data.revision(A)==8&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Ninth specimen evicted history or changed revision");h.succeed();
   }
   @GameTest(template="empty") public static void typeLimitRejectsNewTypeWithoutReplacingHistory(GameTestHelper h){
      var data=new ObservedBestiary();for(int i=0;i<64;i++)data.study(A,id("test:type_"+i),sample(new UUID(99,i+1)));data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(!data.study(A,id("test:extra"),sample(new UUID(99,65))).changed()&&data.rows(A).size()==64&&data.revision(A)==64&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Type cap replaced retained observations");h.succeed();
   }
   @GameTest(template="empty") public static void fullOwnerRosterRejectsOnlyNewOwnership(GameTestHelper h){
      var root=root();var owners=root.getList("Players",Tag.TAG_COMPOUND);for(int i=0;i<2048;i++)owners.add(owner(new UUID(100,i+1),0));var data=ObservedBestiary.load(root);var before=data.save(new CompoundTag());
      h.assertTrue(!data.readOnly()&&!data.study(A,TYPE,sample(SAMPLE)).changed()&&before.equals(data.save(new CompoundTag()))&&data.study(new UUID(100,1),TYPE,sample(SAMPLE)).changed(),"Full roster evicted owners, allocated a new owner or blocked an existing owner");h.succeed();
   }
   @GameTest(template="empty") public static void maximumRevisionRejectsNewStudiesButKeepsDuplicatesNoOp(GameTestHelper h){
      var root=recorded().save(new CompoundTag());owner(root).putInt("Revision",Integer.MAX_VALUE);var data=ObservedBestiary.load(root);data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(data.study(A,TYPE,sample(SAMPLE)).success()&&!data.study(A,TYPE,sample(new UUID(97,4))).changed()&&!data.remove(A,Integer.MAX_VALUE,TYPE).changed()&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Maximum revision wrapped or duplicate study mutated history");h.succeed();
   }
   @GameTest(template="empty") public static void bestiaryReloadRetainsExactObservationsAndStableTypeOrder(GameTestHelper h){
      var data=recorded();data.study(A,id("minecraft:blaze"),new ObservedBestiary.Specimen(new UUID(97,5),90,true,ObservedBestiary.MobKind.UNDEFINED,20F,0));
      var saved=data.save(new CompoundTag());var reloaded=ObservedBestiary.load(saved);
      h.assertTrue(!reloaded.readOnly()&&reloaded.rows(A).equals(data.rows(A))&&reloaded.revision(A)==2&&reloaded.save(new CompoundTag()).equals(saved)
         &&reloaded.rows(A).get(0).entityType().equals(id("minecraft:blaze")),"Reload changed frozen traits, revisions or deterministic ordering");h.succeed();
   }
   @GameTest(template="empty") public static void invalidStudyArgumentsDoNotAllocateOwners(GameTestHelper h){
      var data=new ObservedBestiary();var before=data.save(new CompoundTag());
      h.assertTrue(!data.study(null,TYPE,sample(SAMPLE)).changed()&&!data.study(ZERO,TYPE,sample(SAMPLE)).changed()&&!data.study(A,null,sample(SAMPLE)).changed()&&!data.study(A,id("minecraft:"),sample(SAMPLE)).changed()&&!data.study(A,TYPE,null).changed()&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Invalid study allocated or dirtied an owner");h.succeed();
   }
   @GameTest(template="empty") public static void specimenBoundsRejectUnsafeNumbersAndIdentity(GameTestHelper h){
      for(float health:new float[]{Float.NaN,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY,0F,-1F})rejects(h,()->new ObservedBestiary.Specimen(SAMPLE,0,false,ObservedBestiary.MobKind.UNDEFINED,health,0));
      rejects(h,()->new ObservedBestiary.Specimen(ZERO,0,false,ObservedBestiary.MobKind.UNDEFINED,20,0));rejects(h,()->new ObservedBestiary.Specimen(SAMPLE,-1,false,ObservedBestiary.MobKind.UNDEFINED,20,0));rejects(h,()->new ObservedBestiary.Specimen(SAMPLE,0,false,ObservedBestiary.MobKind.UNDEFINED,20,-1));
      h.assertTrue(new ObservedBestiary.Specimen(SAMPLE,Long.MAX_VALUE,false,ObservedBestiary.MobKind.OTHER,Float.MAX_VALUE,Integer.MAX_VALUE).maxHealth()==Float.MAX_VALUE,"Finite native extremes were unnecessarily rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void entryBoundsRejectDuplicateEmptyAndOversizedSamples(GameTestHelper h){
      rejects(h,()->new ObservedBestiary.Entry(TYPE,List.of()));rejects(h,()->new ObservedBestiary.Entry(TYPE,List.of(sample(SAMPLE),sample(SAMPLE))));rejects(h,()->new ObservedBestiary.Entry(TYPE,Collections.nCopies(9,sample(SAMPLE))));rejects(h,()->new ObservedBestiary.Entry(id("test:"+"x".repeat(193)),List.of(sample(SAMPLE))));h.succeed();
   }
   @GameTest(template="empty") public static void futureVersionsAndUnknownRootFieldsPreserveWholeData(GameTestHelper h){
      var root=recorded().save(new CompoundTag());root.putInt("Version",ObservedBestiary.VERSION+1);preserved(h,root);root=recorded().save(new CompoundTag());root.putString("Unknown","preserve");preserved(h,root);root=recorded().save(new CompoundTag());root.putString("Players","wrong");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void invalidOwnerTypesIdentitiesAndDuplicateOwnersPreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());owner(root).putLong("Revision",1);preserved(h,root);root=recorded().save(new CompoundTag());owner(root).putUUID("Player",ZERO);preserved(h,root);
      root=recorded().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).add(owner(root).copy());preserved(h,root);
      root=recorded().save(new CompoundTag());owner(root).putInt("Extra",1);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void typeSchemaAndCanonicalIdentityFailuresPreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());type(root).putString("Id","zombie");preserved(h,root);root=recorded().save(new CompoundTag());type(root).putString("Id","minecraft:");preserved(h,root);
      root=recorded().save(new CompoundTag());owner(root).getList("Types",Tag.TAG_COMPOUND).add(type(root).copy());preserved(h,root);
      root=recorded().save(new CompoundTag());type(root).put("Samples",new ListTag());preserved(h,root);root=recorded().save(new CompoundTag());type(root).putString("Samples","wrong");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void specimenStrictTypesBooleanAndEnumsPreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());specimen(root).putDouble("MaxHealth",20);preserved(h,root);root=recorded().save(new CompoundTag());specimen(root).putFloat("MaxHealth",Float.NaN);preserved(h,root);
      root=recorded().save(new CompoundTag());specimen(root).putByte("FireImmune",(byte)2);preserved(h,root);root=recorded().save(new CompoundTag());specimen(root).putString("MobKind","unverified");preserved(h,root);
      root=recorded().save(new CompoundTag());specimen(root).putInt("Armor",-1);preserved(h,root);root=recorded().save(new CompoundTag());specimen(root).putUUID("Entity",ZERO);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void duplicateSamplesAndInsufficientAggregateRevisionPreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());type(root).getList("Samples",Tag.TAG_COMPOUND).add(specimen(root).copy());owner(root).putInt("Revision",2);preserved(h,root);
      var data=recorded();data.study(A,id("test:other"),sample(new UUID(97,4)));root=data.save(new CompoundTag());owner(root).putInt("Revision",1);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void oversizedOwnersTypesAndSamplesArePreserved(GameTestHelper h){
      var root=root();var owners=root.getList("Players",Tag.TAG_COMPOUND);for(int i=0;i<2049;i++)owners.add(owner(new UUID(101,i+1),0));preserved(h,root);
      root=recorded().save(new CompoundTag());var types=owner(root).getList("Types",Tag.TAG_COMPOUND);while(types.size()<65)types.add(type(root).copy());preserved(h,root);
      root=recorded().save(new CompoundTag());var samples=type(root).getList("Samples",Tag.TAG_COMPOUND);while(samples.size()<9)samples.add(specimen(root).copy());preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void failedLaterOwnerCannotExposePartialDecodedBestiary(GameTestHelper h){
      var root=recorded().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).add(new CompoundTag());preserved(h,root);
      var expected=root.copy();var data=ObservedBestiary.load(root);root.putString("CallerChange","ignored");data.save(new CompoundTag()).putString("OutputChange","ignored");
      h.assertTrue(data.save(new CompoundTag()).equals(expected)&&data.rows(A).isEmpty(),"Read-only preserved save aliases caller/output or exposed partial records");h.succeed();
   }
   @GameTest(template="empty") public static void removingEntryRequiresExactOwnerRevisionAndType(GameTestHelper h){
      var data=recorded();var before=data.save(new CompoundTag());data.setDirty(false);
      h.assertTrue(!data.remove(B,1,TYPE).changed()&&!data.remove(A,0,TYPE).changed()&&!data.remove(A,1,id("test:missing")).changed()&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Stale, missing or wrong-owner removal changed history");
      h.assertTrue(data.remove(A,1,TYPE).changed()&&data.rows(A).isEmpty()&&data.revision(A)==2,"Exact owned removal failed");h.succeed();
   }
   @GameTest(template="empty") public static void removedLastEntryRetainsRevisionAcrossReloadAndRejectsReplay(GameTestHelper h){
      var data=recorded();data.remove(A,1,TYPE);var restored=ObservedBestiary.load(data.save(new CompoundTag()));
      h.assertTrue(!restored.readOnly()&&restored.rows(A).isEmpty()&&restored.revision(A)==2&&!restored.remove(A,1,TYPE).changed()&&restored.study(A,TYPE,sample(SAMPLE)).changed()&&restored.revision(A)==3,"Empty owner was lost or stale removal reopened after reload");h.succeed();
   }
   @GameTest(template="empty") public static void removingOneTypeFreesCapacityWithoutErasingOtherTypes(GameTestHelper h){
      var data=new ObservedBestiary();for(int i=0;i<64;i++)data.study(A,id("test:type_"+i),sample(new UUID(102,i+1)));
      h.assertTrue(data.remove(A,64,id("test:type_0")).changed()&&data.study(A,id("test:new_type"),sample(new UUID(102,65))).changed()&&data.rows(A).size()==64&&data.revision(A)==66
         &&data.rows(A).stream().anyMatch(row->row.entityType().equals(id("test:type_1")))&&data.rows(A).stream().noneMatch(row->row.entityType().equals(id("test:type_0"))),"Removal failed to free capacity or erased unrelated specimens");h.succeed();
   }
}
