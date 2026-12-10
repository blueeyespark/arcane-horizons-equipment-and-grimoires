package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class CartographyGameTests {
   private static final UUID OWNER=new UUID(1,1),OTHER=new UUID(2,2);
   private static final ResourceLocation OVERWORLD=new ResourceLocation("minecraft","overworld"),NETHER=new ResourceLocation("minecraft","the_nether");
   private static ItemStack book(){return new ItemStack(ModItems.MASTER_GRIMOIRE.get());}
   private static ResearchSite site(int id,UUID owner,ResourceLocation dimension,int x,ResearchSiteStatus status){
      return new ResearchSite(new UUID(0,id),FieldResearchDefinitions.SURVEY,ResearchObjectiveType.SURVEY,new ResourceLocation("irons_spellbooks","fire"),dimension,new BlockPos(x,64,0),0,status,1,1000,100,1,owner==null?Map.of():Map.of(owner,1),Set.of());
   }
   private static ResearchCartography.Snapshot snapshot(ItemStack b,UUID owner,Collection<ResearchSite> sites){return ResearchCartography.snapshot(b,owner,OVERWORLD,BlockPos.ZERO,sites,"");}
   private static ResearchCartography.Result pin(ItemStack b,int revision,ResearchSite site,Collection<ResearchSite> sites){return ResearchCartography.change(b,revision,ResearchCartography.Action.PIN,site.id(),OWNER,sites);}
   private static CompoundTag data(ItemStack b){return GrimoireData.root(b).getCompound(ResearchCartography.KEY);}
   @GameTest(template="empty") public static void cartographyFreshReadIsNonMutating(GameTestHelper h){
      var b=book();var before=b.save(new CompoundTag());var s=snapshot(b,OWNER,List.of());h.assertTrue(s.sites().isEmpty()&&s.pins().isEmpty()&&s.revision()==0&&before.equals(b.save(new CompoundTag())),"Fresh read changed book");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyOnlyPersonalContributionsExposeCoordinates(GameTestHelper h){
      var own=site(1,OWNER,OVERWORLD,10,ResearchSiteStatus.ACTIVE);var other=site(2,OTHER,OVERWORLD,20,ResearchSiteStatus.ACTIVE);var unobserved=site(3,null,OVERWORLD,30,ResearchSiteStatus.ACTIVE);
      var s=snapshot(book(),OWNER,List.of(other,unobserved,own));h.assertTrue(s.sites().size()==1&&s.sites().get(0).id().equals(own.id()),"Unobserved or another player's coordinates leaked");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyCompletedAndExpiredObservationsRemain(GameTestHelper h){
      var sites=List.of(site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.COMPLETED),site(2,OWNER,NETHER,1,ResearchSiteStatus.EXPIRED));h.assertTrue(snapshot(book(),OWNER,sites).sites().size()==2,"Historical observations disappeared");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyCopiedBookmarksDoNotGrantDiscovery(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,10,ResearchSiteStatus.ACTIVE);pin(b,0,site,List.of(site));var copied=ItemStack.of(b.save(new CompoundTag()));
      var s=snapshot(copied,OTHER,List.of(site));h.assertTrue(s.sites().isEmpty()&&s.pins().equals(List.of(site.id())),"Copied book exposed old owner's coordinates");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyPersistsOnlyUuidBookmarks(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,10,ResearchSiteStatus.ACTIVE);h.assertTrue(pin(b,0,site,List.of(site)).changed(),"Pin rejected");var saved=ItemStack.of(b.save(new CompoundTag()));
      h.assertTrue(snapshot(saved,OWNER,List.of(site)).pins().equals(List.of(site.id()))&&data(saved).getAllKeys().equals(Set.of("Version","Revision","Pins"))&&data(saved).getList("Pins",Tag.TAG_INT_ARRAY).size()==1,"Bookmarks stored coordinates or lost refs");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyStalePinAndUnobservedPinRejected(GameTestHelper h){
      var b=book();var a=site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.ACTIVE);var other=site(2,OTHER,OVERWORLD,2,ResearchSiteStatus.ACTIVE);var sites=List.of(a,other);pin(b,0,a,sites);var before=b.save(new CompoundTag());
      h.assertTrue(!ResearchCartography.change(b,0,ResearchCartography.Action.UNPIN,a.id(),OWNER,sites).success()&&!pin(b,1,other,sites).success()&&before.equals(b.save(new CompoundTag())),"Stale or unauthorized edit changed refs");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyUnavailableBookmarksCanBeRemoved(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,10,ResearchSiteStatus.ACTIVE);pin(b,0,site,List.of(site));var result=ResearchCartography.change(b,1,ResearchCartography.Action.UNPIN,site.id(),OTHER,List.of());
      h.assertTrue(result.changed()&&snapshot(b,OTHER,List.of()).pins().isEmpty(),"Unavailable bookmark stranded");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyBoundedPinsNeverDropEntries(GameTestHelper h){
      var b=book();List<ResearchSite> sites=new ArrayList<>();for(int i=1;i<=17;i++)sites.add(site(i,OWNER,OVERWORLD,i,ResearchSiteStatus.ACTIVE));
      for(int i=0;i<16;i++)h.assertTrue(pin(b,i,sites.get(i),sites).changed(),"Valid pin rejected");var before=b.save(new CompoundTag());
      h.assertTrue(!pin(b,16,sites.get(16),sites).success()&&before.equals(b.save(new CompoundTag()))&&snapshot(b,OWNER,sites).pins().size()==16,"Pin limit destroyed bookmarks");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyBoundedSitesPrioritizePinsWithoutCrossDimensionDistance(GameTestHelper h){
      var b=book();List<ResearchSite> sites=new ArrayList<>();for(int i=1;i<=70;i++)sites.add(site(i,OWNER,OVERWORLD,i,ResearchSiteStatus.ACTIVE));var pinned=site(100,OWNER,NETHER,30000000,ResearchSiteStatus.COMPLETED);sites.add(pinned);pin(b,0,pinned,sites);
      var s=snapshot(b,OWNER,sites);h.assertTrue(s.sites().size()==64&&s.sites().get(0).id().equals(pinned.id())&&s.sites().get(1).id().equals(sites.get(0).id()),"Bounds or dimension-aware deterministic priority failed");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyFutureAndUnknownSchemaPreserved(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,10,ResearchSiteStatus.ACTIVE);pin(b,0,site,List.of(site));data(b).putInt("Version",2);var before=b.save(new CompoundTag());
      h.assertTrue(!pin(b,1,site,List.of(site)).success()&&!snapshot(b,OWNER,List.of()).notice().isEmpty()&&before.equals(b.save(new CompoundTag())),"Future schema overwritten");
      data(b).putInt("Version",1);data(b).putString("Extension","preserve");before=b.save(new CompoundTag());h.assertTrue(!pin(b,1,site,List.of(site)).success()&&before.equals(b.save(new CompoundTag())),"Unknown fields discarded");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyMalformedUuidAndDuplicatesPreserved(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.ACTIVE);pin(b,0,site,List.of(site));var list=data(b).getList("Pins",Tag.TAG_INT_ARRAY);list.add(NbtUtils.createUUID(site.id()));var before=b.save(new CompoundTag());
      h.assertTrue(!pin(b,1,site,List.of(site)).success()&&before.equals(b.save(new CompoundTag())),"Duplicate pins normalized");list.remove(1);list.add(new IntArrayTag(new int[]{1}));before=b.save(new CompoundTag());h.assertTrue(!pin(b,1,site,List.of(site)).success()&&before.equals(b.save(new CompoundTag())),"Malformed UUID rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyRevisionOverflowAndFutureBookPreserved(GameTestHelper h){
      var b=book();var site=site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.ACTIVE);pin(b,0,site,List.of(site));data(b).putInt("Revision",Integer.MAX_VALUE);var before=b.save(new CompoundTag());h.assertTrue(!pin(b,Integer.MAX_VALUE,site,List.of(site)).success()&&before.equals(b.save(new CompoundTag())),"Revision wrapped");
      GrimoireData.root(b).putInt("Format",GrimoireData.FORMAT+1);before=b.save(new CompoundTag());snapshot(b,OWNER,List.of(site));h.assertTrue(!pin(b,0,site,List.of(site)).success()&&before.equals(b.save(new CompoundTag())),"Future parent changed");h.succeed();
   }
   @GameTest(template="empty") public static void cartographyWireCorrelationRoundTrip(GameTestHelper h){
      var site=site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.ACTIVE);var request=new ManageCartographyPacket(UUID.randomUUID(),UUID.randomUUID(),0,ResearchCartography.Action.PIN,site.id());var b=new FriendlyByteBuf(Unpooled.buffer());
      try{ManageCartographyPacket.encode(request,b);h.assertTrue(request.equals(ManageCartographyPacket.decode(b)),"Request wire lost identity");}finally{b.release();}
      var p=new CartographySnapshotPacket(request.bookId(),request.requestId(),snapshot(book(),OWNER,List.of(site)));b=new FriendlyByteBuf(Unpooled.buffer());try{CartographySnapshotPacket.encode(p,b);h.assertTrue(p.equals(CartographySnapshotPacket.decode(b))&&p.matches(request.bookId(),request.requestId(),0)&&!p.matches(request.bookId(),UUID.randomUUID(),0)&&!p.matches(request.bookId(),request.requestId(),1),"Snapshot correlation failed");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void cartographyRejectsOversizedWireBeforeReadingSites(GameTestHelper h){
      var b=new FriendlyByteBuf(Unpooled.buffer());boolean rejected=false;try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(0);b.writeResourceLocation(OVERWORLD);b.writeBlockPos(BlockPos.ZERO);b.writeUtf("");b.writeVarInt(65);try{CartographySnapshotPacket.decode(b);}catch(IllegalArgumentException expected){rejected=true;}}finally{b.release();}h.assertTrue(rejected,"Oversized wire sites accepted");h.succeed();
   }
   @GameTest(template="empty") public static void cartographySnapshotsAreImmutableAndDoNotProgressSites(GameTestHelper h){
      var site=site(1,OWNER,OVERWORLD,1,ResearchSiteStatus.ACTIVE);var before=site.save();var b=book();var s=snapshot(b,OWNER,List.of(site));pin(b,0,site,List.of(site));boolean immutable=false;try{s.sites().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(immutable&&before.equals(site.save()),"Cartography mutated authoritative objective progress");h.succeed();
   }
}
