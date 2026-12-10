package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class WishlistGameTests {
   private static ItemStack book(){return new ItemStack(ModItems.MASTER_GRIMOIRE.get());}
   private static ResourceLocation id(Item item){return BuiltInRegistries.ITEM.getKey(item);}
   private static GrimoireWishlist.Result add(ItemStack book,int revision,Item item){return GrimoireWishlist.change(book,revision,GrimoireWishlist.Action.ADD,id(item));}
   private static CompoundTag data(ItemStack b){return GrimoireData.root(b).getCompound(GrimoireWishlist.KEY);}
   @GameTest(template="empty") public static void wishlistFreshReadDoesNotCreateBookNbt(GameTestHelper h){
      var b=book();var before=b.save(new CompoundTag());var s=GrimoireWishlist.snapshot(b);
      h.assertTrue(s.revision()==0&&s.items().isEmpty()&&b.save(new CompoundTag()).equals(before),"Fresh wishlist read mutated book");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistPersistsExactItemReferencesOnly(GameTestHelper h){
      var b=book();h.assertTrue(add(b,0,Items.BOOKSHELF).changed(),"Valid wishlist add rejected");
      var copy=ItemStack.of(b.save(new CompoundTag()));var s=GrimoireWishlist.snapshot(copy);
      h.assertTrue(s.revision()==1&&s.items().equals(List.of(id(Items.BOOKSHELF)))&&data(copy).getAllKeys().equals(Set.of("Version","Revision","Items")),"Wishlist lost reference or stored unsupported item data");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistDuplicateAddAndAbsentRemoveAreIdempotent(GameTestHelper h){
      var b=book();add(b,0,Items.BOOKSHELF);var before=b.save(new CompoundTag());var duplicate=add(b,1,Items.BOOKSHELF);
      var absent=GrimoireWishlist.change(b,1,GrimoireWishlist.Action.REMOVE,id(Items.DIAMOND));
      h.assertTrue(duplicate.success()&&!duplicate.changed()&&absent.success()&&!absent.changed()&&b.save(new CompoundTag()).equals(before),"No-op wishlist mutation rewrote data");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistStaleRevisionCannotRemoveAnotherTarget(GameTestHelper h){
      var b=book();add(b,0,Items.BOOKSHELF);var result=GrimoireWishlist.change(b,0,GrimoireWishlist.Action.REMOVE,id(Items.BOOKSHELF));
      h.assertTrue(!result.success()&&GrimoireWishlist.snapshot(b).items().size()==1,"Stale removal edited wishlist");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistRemoveUsesExactIdAndKeepsOtherEntries(GameTestHelper h){
      var b=book();add(b,0,Items.BOOKSHELF);add(b,1,Items.BOOK);var result=GrimoireWishlist.change(b,2,GrimoireWishlist.Action.REMOVE,id(Items.BOOKSHELF));
      h.assertTrue(result.changed()&&GrimoireWishlist.snapshot(b).items().equals(List.of(id(Items.BOOK))),"Removal selected wrong base item");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistCapacityNeverSilentlyDropsEntries(GameTestHelper h){
      var b=book();var items=BuiltInRegistries.ITEM.stream().filter(i->i!=Items.AIR).limit(17).toList();
      for(int i=0;i<16;i++)h.assertTrue(add(b,i,items.get(i)).changed(),"Bounded valid add failed");
      var before=b.save(new CompoundTag());h.assertTrue(!add(b,16,items.get(16)).success()&&b.save(new CompoundTag()).equals(before)&&GrimoireWishlist.snapshot(b).items().size()==16,"Capacity overflow overwrote a target");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistRejectsAirMissingAndNonBookWithoutMutation(GameTestHelper h){
      var b=book();var before=b.save(new CompoundTag());
      h.assertTrue(!add(b,0,Items.AIR).success(),"Air item accepted");
      h.assertTrue(!GrimoireWishlist.change(b,0,GrimoireWishlist.Action.ADD,ResourceLocation.tryParse("fixture:missing")).success(),"Missing item accepted");
      h.assertTrue(!add(new ItemStack(Items.BOOK),0,Items.DIAMOND).success(),"Non-master book accepted");
      h.assertTrue(before.equals(b.save(new CompoundTag())),"Rejected wishlist edit mutated the existing book data");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistFutureVersionPreservedReadOnly(GameTestHelper h){
      var b=book();add(b,0,Items.BOOK);data(b).putInt("Version",99);var before=b.save(new CompoundTag());
      h.assertTrue(!add(b,0,Items.DIAMOND).success()&&!GrimoireWishlist.snapshot(b).notice().isEmpty()&&before.equals(b.save(new CompoundTag())),"Future wishlist overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistMalformedAndUnknownFieldsPreservedReadOnly(GameTestHelper h){
      var b=book();add(b,0,Items.BOOK);data(b).putString("ProviderExtension","preserve");var before=b.save(new CompoundTag());
      h.assertTrue(!add(b,1,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Unknown wishlist fields discarded");
      data(b).remove("ProviderExtension");data(b).putString("Items","wrong type");before=b.save(new CompoundTag());
      h.assertTrue(!add(b,1,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Wrong-type list overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistDuplicateStoredEntriesAndOverflowRevisionAreReadOnly(GameTestHelper h){
      var b=book();add(b,0,Items.BOOK);var entries=data(b).getList("Items",Tag.TAG_STRING);entries.add(StringTag.valueOf("minecraft:book"));var before=b.save(new CompoundTag());
      h.assertTrue(!add(b,1,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Stored duplicate silently normalized");
      entries.remove(1);data(b).putInt("Revision",Integer.MAX_VALUE);before=b.save(new CompoundTag());
      h.assertTrue(!add(b,Integer.MAX_VALUE,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Revision wrapped and enabled replay");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistReadsDoNotRewriteFutureParentBookFormat(GameTestHelper h){
      var b=book();GrimoireData.root(b).putInt("Format",GrimoireData.FORMAT+1);var before=b.save(new CompoundTag());
      GrimoireWishlist.snapshot(b);GrimoireWishlist.change(b,0,GrimoireWishlist.Action.REQUEST,id(Items.AIR));
      h.assertTrue(!add(b,0,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Future parent book changed");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistRejectsMalformedNativePagesWithoutFalseSuccess(GameTestHelper h){
      var b=book();GrimoireData.root(b).putString("Pages","invalid native data");var before=b.save(new CompoundTag());
      h.assertTrue(!add(b,0,Items.DIAMOND).success()&&before.equals(b.save(new CompoundTag())),"Wishlist reported success against an unwritable native book");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistPacketRoundTripPreservesRequestCorrelation(GameTestHelper h){
      var request=new ManageWishlistPacket(UUID.randomUUID(),UUID.randomUUID(),4,GrimoireWishlist.Action.ADD,id(Items.BOOK));
      var b=new FriendlyByteBuf(Unpooled.buffer());try{ManageWishlistPacket.encode(request,b);h.assertTrue(request.equals(ManageWishlistPacket.decode(b)),"Wishlist request correlation lost");}finally{b.release();}
      var packet=new WishlistSnapshotPacket(request.bookId(),request.requestId(),new GrimoireWishlist.Snapshot(4,List.of(id(Items.BOOK)),"Saved"));
      b=new FriendlyByteBuf(Unpooled.buffer());try{WishlistSnapshotPacket.encode(packet,b);h.assertTrue(packet.equals(WishlistSnapshotPacket.decode(b)),"Wishlist reply correlation lost");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void wishlistPacketRejectsOversizedSnapshotBeforeReadingRows(GameTestHelper h){
      var b=new FriendlyByteBuf(Unpooled.buffer());boolean rejected=false;
      try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(0);b.writeUtf("");b.writeVarInt(17);try{WishlistSnapshotPacket.decode(b);}catch(IllegalArgumentException expected){rejected=true;}}finally{b.release();}
      h.assertTrue(rejected,"Oversized wishlist packet accepted");h.succeed();
   }
   @GameTest(template="empty") public static void wishlistSnapshotIsImmutableAndDoesNotGrantItems(GameTestHelper h){
      var player=h.makeMockPlayer();var b=book();int before=player.getInventory().countItem(Items.DIAMOND);add(b,0,Items.DIAMOND);
      boolean immutable=false;try{GrimoireWishlist.snapshot(b).items().clear();}catch(UnsupportedOperationException expected){immutable=true;}
      h.assertTrue(immutable&&player.getInventory().countItem(Items.DIAMOND)==before,"Wishlist mutable or granted an item");h.succeed();
   }
}
