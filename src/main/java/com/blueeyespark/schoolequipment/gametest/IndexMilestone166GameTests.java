package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.IndexAccess;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class IndexMilestone166GameTests {
   @GameTest(template="empty") public static void bothMilestoneRequirementsMustBeMet(GameTestHelper h){
      var data=new IndexAccess();UUID owner=UUID.randomUUID();
      h.assertTrue(!data.earn(owner,new IndexAccess.Progress(9,4))&&!data.earn(owner,new IndexAccess.Progress(10,3))&&!data.unlocked(owner),"Partial milestone granted the Index");
      h.assertTrue(data.earn(owner,new IndexAccess.Progress(10,4))&&data.unlocked(owner),"Exact 10/4 milestone rejected");h.succeed();
   }
   @GameTest(template="empty") public static void indexGrantSurvivesRefundsAndReloadAndIsOwnerScoped(GameTestHelper h){
      var data=new IndexAccess();UUID owner=UUID.randomUUID();data.earn(owner,new IndexAccess.Progress(10,4));
      var saved=data.save(new CompoundTag());var loaded=IndexAccess.load(saved);h.assertTrue(loaded.unlocked(owner)&&!loaded.unlocked(UUID.randomUUID())&&loaded.earn(owner,new IndexAccess.Progress(0,0))&&loaded.save(new CompoundTag()).equals(saved),"Permanent owner grant was lost, shared or rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void unknownAndMalformedIndexDataArePreserved(GameTestHelper h){
      for(int mode=0;mode<4;mode++){var data=new IndexAccess();UUID id=UUID.randomUUID();data.earn(id,new IndexAccess.Progress(10,4));var saved=data.save(new CompoundTag());
         if(mode==0)saved.putInt("Version",99);if(mode==1)saved.getList("Unlocked",Tag.TAG_COMPOUND).add(saved.getList("Unlocked",Tag.TAG_COMPOUND).getCompound(0).copy());if(mode==2)saved.put("Unlocked",new ListTag(){{add(StringTag.valueOf("invalid"));}});if(mode==3)saved.putString("Extra","preserve");
         var loaded=IndexAccess.load(saved);h.assertTrue(loaded.readOnly()&&!loaded.unlocked(id)&&!loaded.earn(UUID.randomUUID(),new IndexAccess.Progress(10,4))&&loaded.save(new CompoundTag()).equals(saved),"Unsupported progression was overwritten or granted access");
      }h.succeed();
   }
   @GameTest(template="empty") public static void onlyDistinctLearnedSpellsAtIndividualRankFiveCount(GameTestHelper h){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var spells=SpellRegistry.REGISTRY.get().getValues().stream().filter(s->GrimoireCatalog.valid(s,GrimoireCatalog.schoolId(s))).limit(11).toList();h.assertTrue(spells.size()==11,"Need 11 supported fixture spells");
      for(int i=0;i<10;i++){var s=spells.get(i);var school=GrimoireCatalog.schoolId(s);GrimoireData.learnSpell(book,school,s.getSpellResource(),1);var page=GrimoireData.page(book,school);var current=page.getCompound("Casts");current.putInt(s.getSpellResource().toString(),GrimoireData.masteryThreshold(i<4?5:4));page.put("Casts",current);}
      var discovery=spells.get(10);GrimoireData.discoverSpell(book,GrimoireCatalog.schoolId(discovery),discovery.getSpellResource());
      var invalid=ResourceLocation.tryParse("missing:unresolved_spell");GrimoireData.learnSpell(book,GrimoireCatalog.schoolId(spells.get(0)),invalid,1);
      var before=book.save(new CompoundTag());var progress=IndexAccess.progress(book);
      h.assertTrue(progress.spells()==10&&progress.masters()==4&&progress.qualifies()&&before.equals(book.save(new CompoundTag())),"Discovery, unresolved spell or school rank inflated counts; inspection mutated book");h.succeed();
   }
   @GameTest(template="empty") public static void networkGrantRoundTripsWithoutChangingBookMetadata(GameTestHelper h){
      var tag=new CompoundTag();tag.putString("Proof","retained");var p=new GrimoireSnapshotPacket(UUID.randomUUID(),7,tag,true,true);var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{GrimoireSnapshotPacket.encode(p,b);var decoded=GrimoireSnapshotPacket.decode(b);h.assertTrue(decoded.indexUnlocked()&&decoded.tag().equals(tag)&&decoded.bookId().equals(p.bookId()),"Server milestone grant missing from snapshot");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void indexNetworkRoutesAreProtectedWhileBasicCastingRemainsAvailable(GameTestHelper h){
      for(var type:List.of(RequestBookStoragePacket.class,ArchiveRequestPacket.class,PurchaseVillagerMarketPacket.class,UnlockGrimoireSpellPacket.class,RequestArtifactRestorationPacket.class,RequestSharedLibraryPacket.class,ManageResearchContractsPacket.class))h.assertTrue(IndexPacketGate.protects(type),"Unprotected Index route: "+type.getSimpleName());
      for(var type:List.of(RequestGrimoireSnapshotPacket.class,BindGrimoireBookPacket.class,CycleNativeSpellPacket.class,ToggleGrimoireSpellPacket.class,UpgradeGrimoireSpellPacket.class))h.assertTrue(!IndexPacketGate.protects(type),"Basic progression blocked before Index: "+type.getSimpleName());h.succeed();
   }
}
