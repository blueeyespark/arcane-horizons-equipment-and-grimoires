package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

/** Per-book base-item references only. Never reserves, buys, unlocks or grants anything. */
public final class GrimoireWishlist {
   public static final int MAX_ITEMS = 16, MAX_ID = 192, VERSION = 1;
   public static final String KEY = "Wishlist";
   public enum Action { REQUEST, ADD, REMOVE }
   public record Snapshot(int revision, List<ResourceLocation> items, String notice) {
      public Snapshot {
         if(revision<0 || items.size()>MAX_ITEMS || notice==null || notice.length()>256)throw new IllegalArgumentException("Invalid wishlist snapshot bounds");
         items = List.copyOf(items);
      }
   }
   public record Result(boolean success, boolean changed, String message) {}
   private record State(int revision, List<ResourceLocation> items, String error) {}
   private GrimoireWishlist() {}

   private static State read(ItemStack book) {
      if (book == null || book.isEmpty()) return bad("A Master Grimoire is required.");
      var tag = book.getTag();
      if (tag == null || !tag.contains(GrimoireData.ROOT)) return new State(0,List.of(),"");
      if (!tag.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND)) return bad("Malformed book data is read-only.");
      var root = tag.getCompound(GrimoireData.ROOT);
      if (root.contains("Format") && (!root.contains("Format",Tag.TAG_INT) || root.getInt("Format") < 0 || root.getInt("Format") > GrimoireData.FORMAT))
         return bad("Newer or malformed book data is read-only.");
      // The normal book writer performs legacy migration. Validate on a copy first so an
      // invalid native page cannot produce a successful mutation into a detached compound.
      if (!com.blueeyespark.schoolequipment.compat.legacy.LegacyGrimoireMigration.migrate(tag.copy()).usable())
         return bad("Malformed book pages are read-only.");
      if (!root.contains(KEY)) return new State(0,List.of(),"");
      if (!root.contains(KEY,Tag.TAG_COMPOUND)) return bad("Malformed wishlist is read-only.");
      var data = root.getCompound(KEY);
      if (!data.getAllKeys().equals(Set.of("Version","Revision","Items")) || !data.contains("Version",Tag.TAG_INT)
            || data.getInt("Version") != VERSION || !data.contains("Revision",Tag.TAG_INT)
            || data.getInt("Revision") < 0 || !data.contains("Items",Tag.TAG_LIST)) return bad("Unsupported wishlist data is read-only.");
      var entries = (ListTag)data.get("Items");
      if (entries.size() > MAX_ITEMS || !entries.isEmpty() && entries.getElementType() != Tag.TAG_STRING)
         return bad("Malformed wishlist entries are read-only.");
      List<ResourceLocation> items = new ArrayList<>();
      for (int i=0;i<entries.size();i++) {
         String text = entries.getString(i);
         var id = ResourceLocation.tryParse(text);
         if (id == null || text.length() > MAX_ID || !id.toString().equals(text) || id.equals(BuiltInRegistries.ITEM.getKey(Items.AIR)) || items.contains(id))
            return bad("Malformed wishlist entries are read-only.");
         items.add(id);
      }
      return new State(data.getInt("Revision"),List.copyOf(items),"");
   }
   private static State bad(String message) { return new State(0,List.of(),message); }
   public static Snapshot snapshot(ItemStack book) {
      var state=read(book);
      return new Snapshot(state.revision(),state.items(),state.error());
   }
   public static Snapshot snapshot(ItemStack book,String notice) {
      var snapshot=snapshot(book);
      return new Snapshot(snapshot.revision(),snapshot.items(),snapshot.notice().isEmpty()?notice:snapshot.notice());
   }
   public static Result change(ItemStack book,int expectedRevision,Action action,ResourceLocation item) {
      if (book == null || !GrimoireLocator.isMaster(book)) return new Result(false,false,"An owned Master Grimoire is required.");
      var state=read(book);
      if (!state.error().isEmpty()) return new Result(false,false,state.error());
      if (action == Action.REQUEST) return new Result(true,false,"Wishlist refreshed. Base-item matches only; no purchases are automatic.");
      if (expectedRevision != state.revision()) return new Result(false,false,"Wishlist changed. Review the refreshed page and try again.");
      if (state.revision() == Integer.MAX_VALUE) return new Result(false,false,"Wishlist revision limit reached; data preserved read-only.");
      if (item == null || item.toString().length() > MAX_ID) return new Result(false,false,"Use a valid exact item ID.");
      var items=new ArrayList<>(state.items());
      if (action == Action.ADD) {
         if (!BuiltInRegistries.ITEM.containsKey(item) || BuiltInRegistries.ITEM.get(item) == Items.AIR)
            return new Result(false,false,"That item is not installed.");
         if (items.contains(item)) return new Result(true,false,"That item is already on this wishlist.");
         if (items.size() >= MAX_ITEMS) return new Result(false,false,"This book can track at most 16 wanted items.");
         items.add(item);
      } else if (action == Action.REMOVE) {
         if (!items.remove(item)) return new Result(true,false,"That item is no longer on this wishlist.");
      } else return new Result(false,false,"Unsupported wishlist action.");
      var next=new CompoundTag(); var encoded=new ListTag();
      for (var id:items) encoded.add(StringTag.valueOf(id.toString()));
      next.putInt("Version",VERSION); next.putInt("Revision",state.revision()+1); next.put("Items",encoded);
      GrimoireData.root(book).put(KEY,next); GrimoireData.touch(book);
      return new Result(true,true,action == Action.ADD?"Wanted item saved. Base-item matching does not promise enchantments or other variants.":"Wanted item removed.");
   }
}
