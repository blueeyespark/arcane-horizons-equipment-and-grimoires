package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.ManageLoadoutProfilePacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class LoadoutProfiles123GameTests {
   private static ItemStack book(GameTestHelper h,int count){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());
      var id=ResourceLocation.tryParse("irons_spellbooks:firebolt");var spell=GrimoireCatalog.exactIronSpell(id);h.assertTrue(spell!=null,"Native fixture unavailable");var school=GrimoireCatalog.schoolId(spell);
      GrimoireData.learnSpell(book,school,id,1);GrimoireData.setActiveSchool(book,school);GrimoireData.setActiveLoadout(book,school,List.of(id),10);GrimoireData.setInsight(book,1234);
      for(int i=0;i<count;i++)h.assertTrue(GrimoireLoadoutProfiles.save(book,"Build "+(i+1))==GrimoireLoadoutProfiles.Result.SUCCESS,"Valid profile fixture failed");return book;
   }
   private static ListTag rows(ItemStack b){return b.getTag().getCompound(GrimoireData.ROOT).getList("LoadoutProfiles",Tag.TAG_COMPOUND);}
   private static void preserved(GameTestHelper h,ItemStack b){
      var before=b.save(new CompoundTag());UUID id=UUID.randomUUID();
      h.assertTrue(!GrimoireLoadoutProfiles.supported(b)&&GrimoireLoadoutProfiles.list(b).isEmpty(),"Unsupported data partially exposed");
      h.assertTrue(GrimoireLoadoutProfiles.save(b,"New")==GrimoireLoadoutProfiles.Result.UNSUPPORTED_DATA&&GrimoireLoadoutProfiles.delete(b,id)==GrimoireLoadoutProfiles.Result.UNSUPPORTED_DATA&&GrimoireLoadoutProfiles.rename(b,id,"Rename")==GrimoireLoadoutProfiles.Result.UNSUPPORTED_DATA&&GrimoireLoadoutProfiles.apply(b,id)==GrimoireLoadoutProfiles.Result.UNSUPPORTED_DATA&&before.equals(b.save(new CompoundTag())),"Unsupported profiles were rewritten");
   }
   @GameTest(template="empty") public static void freshProfileInspectionDoesNotCreateBookData(GameTestHelper h){
      var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var before=b.save(new CompoundTag());h.assertTrue(GrimoireLoadoutProfiles.supported(b)&&GrimoireLoadoutProfiles.list(b).isEmpty()&&before.equals(b.save(new CompoundTag())),"Profile inspection mutated a fresh book");h.succeed();
   }
   @GameTest(template="empty") public static void partiallyFilledCastingCircleSavesWithoutEmptySlotFailure(GameTestHelper h){
      var b=book(h,1);var saved=GrimoireLoadoutProfiles.list(b).get(0);h.assertTrue(saved.slots().size()==1&&saved.slots().get(0).toString().equals("irons_spellbooks:firebolt")&&GrimoireLoadoutProfiles.supported(ItemStack.of(b.save(new CompoundTag()))),"Partial casting circle could not be retained as actual equipped spells");h.succeed();
   }
   @GameTest(template="empty") public static void allTwelveProfilesRemainReachableAcrossPages(GameTestHelper h){
      var b=book(h,12);var profiles=GrimoireLoadoutProfiles.list(ItemStack.of(b.save(new CompoundTag())));var seen=new HashSet<UUID>();
      for(int page=0;page<12;page+=4)for(int i=LoadoutProfileLayout.start(page,profiles.size());i<LoadoutProfileLayout.end(page,profiles.size());i++)h.assertTrue(seen.add(profiles.get(i).id()),"Repeated profile while paging");
      h.assertTrue(seen.size()==12&&LoadoutProfileLayout.start(999,8)==4&&LoadoutProfileLayout.start(8,7)==4&&LoadoutProfileLayout.end(8,9)==9&&LoadoutProfileLayout.start(-4,0)==0,"Final page or deletion clamp lost profiles");h.succeed();
   }
   @GameTest(template="empty") public static void deletingSavedProfilePreservesActiveLoadoutAndOtherRecords(GameTestHelper h){
      var b=book(h,8);var original=GrimoireLoadoutProfiles.list(b);var root=b.getTag().getCompound(GrimoireData.ROOT);root.putString("Sentinel","keep");var other=root.copy();other.remove("LoadoutProfiles");
      h.assertTrue(GrimoireLoadoutProfiles.delete(b,original.get(5).id())==GrimoireLoadoutProfiles.Result.SUCCESS,"Delete failed");var after=root.copy();after.remove("LoadoutProfiles");
      h.assertTrue(other.equals(after)&&GrimoireLoadoutProfiles.list(b).size()==7&&GrimoireLoadoutProfiles.list(b).stream().noneMatch(p->p.id().equals(original.get(5).id()))&&GrimoireLoadoutProfiles.list(b).contains(original.get(7)),"Delete changed casting, resources or another profile");h.succeed();
   }
   @GameTest(template="empty") public static void unknownProfileFieldsAndFutureBooksArePreserved(GameTestHelper h){
      var b=book(h,2);rows(b).getCompound(1).putString("FutureField","keep");preserved(h,b);
      b=book(h,2);b.getTag().getCompound(GrimoireData.ROOT).putInt("Format",GrimoireData.FORMAT+1);preserved(h,b);h.succeed();
   }
   @GameTest(template="empty") public static void malformedProfileTypesDuplicatesAndCapacityArePreserved(GameTestHelper h){
      for(int variant=0;variant<6;variant++){var b=book(h,2);var second=rows(b).getCompound(1);
         switch(variant){case 0->second.putString("Slots","opaque");case 1->second.putString("School","invalid reference");case 2->second.putUUID("Id",rows(b).getCompound(0).getUUID("Id"));case 3->second.putString("Name","BUILD 1");case 4->b.getTag().putString(GrimoireData.ROOT,"opaque");default->{for(int i=0;i<12;i++)rows(b).add(second.copy());}}
         preserved(h,b);
      }h.succeed();
   }
   @GameTest(template="empty") public static void removedProviderReferencesSurviveProfileRename(GameTestHelper h){
      var b=book(h,1);var row=rows(b).getCompound(0);row.putString("School","missing_provider:school");var slots=new ListTag();slots.add(StringTag.valueOf("missing_provider:spell"));row.put("Slots",slots);var id=row.getUUID("Id");
      h.assertTrue(GrimoireLoadoutProfiles.supported(b)&&GrimoireLoadoutProfiles.rename(b,id,"Retained")==GrimoireLoadoutProfiles.Result.SUCCESS&&GrimoireLoadoutProfiles.find(b,id).orElseThrow().slots().get(0).toString().equals("missing_provider:spell"),"Removed provider references lost");h.succeed();
   }
   @GameTest(template="empty") public static void profileSaveUpdatesStableNameAndHonorsCapacity(GameTestHelper h){
      var b=book(h,12);var id=GrimoireLoadoutProfiles.list(b).get(0).id();h.assertTrue(GrimoireLoadoutProfiles.save(b,"BUILD 1")==GrimoireLoadoutProfiles.Result.SUCCESS&&GrimoireLoadoutProfiles.list(b).size()==12&&GrimoireLoadoutProfiles.list(b).get(0).id().equals(id)&&GrimoireLoadoutProfiles.save(b,"Thirteenth")==GrimoireLoadoutProfiles.Result.PROFILE_LIMIT,"Profile save duplicated a name or exceeded capacity");h.succeed();
   }
   @GameTest(template="empty") public static void profileWireRetainsRevisionAndRejectsInvalidAuthority(GameTestHelper h){
      var p=new ManageLoadoutProfilePacket(UUID.randomUUID(),ManageLoadoutProfilePacket.Action.DELETE,UUID.randomUUID(),17);var wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ManageLoadoutProfilePacket.encode(p,wire);h.assertTrue(ManageLoadoutProfilePacket.decode(wire).equals(p)&&wire.readableBytes()==0,"Profile revision missing from wire");}finally{wire.release();}
      for(int variant=0;variant<3;variant++){boolean rejected=false;try{new ManageLoadoutProfilePacket(variant==0?new UUID(0,0):UUID.randomUUID(),ManageLoadoutProfilePacket.Action.DELETE,variant==1?null:UUID.randomUUID(),variant==2?-1:0);}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Malformed profile authority accepted");}h.succeed();
   }
}
