package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side named snapshots of a Grimoire class and its casting circle.
 *
 * <p>Profiles deliberately store references rather than copied spell data. Applying one must still
 * pass the live Grimoire ownership and provider checks, so removed addons, refunded spells, and
 * datapack changes degrade safely instead of restoring invalid content.</p>
 */
public final class GrimoireLoadoutProfiles {
   public static final int MAX_PROFILES = 12;
   public static final int MAX_NAME_LENGTH = 32;
   private static final String KEY = "LoadoutProfiles";

   private GrimoireLoadoutProfiles() {}

   public record Profile(UUID id, String name, ResourceLocation school,
                         List<ResourceLocation> slots, ResourceLocation selectedNativeSpell) {
      public Profile {
         slots = List.copyOf(slots);
      }
   }

   public enum Result {
      SUCCESS,
      INVALID_NAME,
      NO_ACTIVE_CLASS,
      PROFILE_LIMIT,
      UNSUPPORTED_DATA,
      NOT_FOUND,
      CLASS_UNAVAILABLE
   }

   /** Read-only, sanitized view suitable for commands, screens, and snapshot packets. */
   public static List<Profile> list(ItemStack master) {
      if(!supported(master)||master.getTag()==null)return List.of();
      CompoundTag root = master.getTag().getCompound(GrimoireData.ROOT);
      ListTag stored = root.getList(KEY, Tag.TAG_COMPOUND);
      List<Profile> result = new ArrayList<>(Math.min(stored.size(), MAX_PROFILES));
      for (int i = 0; i < stored.size() && result.size() < MAX_PROFILES; i++) {
         Profile profile = decode(stored.getCompound(i));
         if (profile != null && result.stream().noneMatch(old -> old.id().equals(profile.id()))) result.add(profile);
      }
      return List.copyOf(result);
   }

   /** Refuse partial rewrites of unknown, malformed or future profile saves. Never creates NBT. */
   public static boolean supported(ItemStack master){
      try{
         if(master==null||!GrimoireLocator.isMaster(master))return false;
         var item=master.getTag();if(item==null||!item.contains(GrimoireData.ROOT))return true;
         if(!item.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND))return false;var root=item.getCompound(GrimoireData.ROOT);
         if(root.contains("Format")&&(!root.contains("Format",Tag.TAG_INT)||root.getInt("Format")<0||root.getInt("Format")>GrimoireData.FORMAT))return false;
         if(root.contains("Revision")&&(!root.contains("Revision",Tag.TAG_INT)||root.getInt("Revision")<0||root.getInt("Revision")==Integer.MAX_VALUE))return false;
         if(!root.contains(KEY))return true;if(!(root.get(KEY) instanceof ListTag stored)||stored.size()>MAX_PROFILES||!stored.isEmpty()&&stored.getElementType()!=Tag.TAG_COMPOUND)return false;
         var ids=new java.util.HashSet<UUID>();var names=new java.util.HashSet<String>();
         for(var entry:stored){var row=(CompoundTag)entry;
            if(!row.getAllKeys().containsAll(java.util.Set.of("Id","Name","School","Slots"))||row.getAllKeys().stream().anyMatch(k->!java.util.Set.of("Id","Name","School","Slots","SelectedNativeSpell").contains(k)))return false;
            if(!row.hasUUID("Id")||row.getUUID("Id").equals(new UUID(0,0))||!ids.add(row.getUUID("Id"))||!row.contains("Name",Tag.TAG_STRING))return false;
            String name=row.getString("Name");if(name.isEmpty()||!name.equals(cleanName(name))||!names.add(normalizedName(name))||!reference(row,"School"))return false;
            if(!(row.get("Slots") instanceof ListTag slots)||slots.size()>GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT||!slots.isEmpty()&&slots.getElementType()!=Tag.TAG_STRING)return false;
            var spells=new java.util.HashSet<String>();for(var slot:slots){String id=slot.getAsString();ResourceLocation parsed=ResourceLocation.tryParse(id);if(parsed==null||id.length()>256||!id.equals(parsed.toString())||!spells.add(id))return false;}
            if(row.contains("SelectedNativeSpell")&&!reference(row,"SelectedNativeSpell"))return false;
         }return true;
      }catch(RuntimeException|LinkageError unsupported){return false;}
   }
   private static boolean reference(CompoundTag row,String key){if(!row.contains(key,Tag.TAG_STRING))return false;String value=row.getString(key);var id=ResourceLocation.tryParse(value);return id!=null&&value.length()<=256&&value.equals(id.toString());}

   public static Optional<Profile> find(ItemStack master, UUID profileId) {
      return profileId == null ? Optional.empty()
         : list(master).stream().filter(profile -> profile.id().equals(profileId)).findFirst();
   }

   public static Optional<Profile> find(ItemStack master, String name) {
      String key = normalizedName(name);
      return key.isEmpty() ? Optional.empty()
         : list(master).stream().filter(profile -> normalizedName(profile.name()).equals(key)).findFirst();
   }

   /** Saves the current class and circle. A matching name is updated without changing its id. */
   public static Result save(ItemStack master, String requestedName) {
      if(!supported(master))return Result.UNSUPPORTED_DATA;
      String name = cleanName(requestedName);
      if (name.isEmpty()) return Result.INVALID_NAME;
      ResourceLocation school = GrimoireData.activeSchool(master);
      if (school == null || !GrimoireData.schools(master).contains(school)) return Result.NO_ACTIVE_CLASS;

      List<Profile> profiles = new ArrayList<>(list(master));
      int existing = indexOfName(profiles, name);
      if (existing < 0 && profiles.size() >= MAX_PROFILES) return Result.PROFILE_LIMIT;
      UUID id = existing >= 0 ? profiles.get(existing).id() : UUID.randomUUID();
      Profile next = new Profile(id, name, school, GrimoireData.activeLoadout(master, school),
         GrimoireData.selectedNativeSpell(master, school));
      if (existing >= 0) profiles.set(existing, next); else profiles.add(next);
      write(master, profiles);
      return Result.SUCCESS;
   }

   /** Applies only spells that are still learned and valid for the saved class. */
   public static Result apply(ItemStack master, UUID profileId) {
      if(!supported(master))return Result.UNSUPPORTED_DATA;
      Optional<Profile> found = find(master, profileId);
      if (found.isEmpty()) return Result.NOT_FOUND;
      Profile profile = found.get();
      if (!GrimoireData.schools(master).contains(profile.school())) return Result.CLASS_UNAVAILABLE;

      GrimoireData.setActiveLoadout(master, profile.school(), profile.slots(), GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT);
      ResourceLocation nativeSpell = profile.selectedNativeSpell();
      if (nativeSpell != null && GrimoireData.activeLoadout(master, profile.school()).contains(nativeSpell))
         GrimoireData.page(master, profile.school()).putString("SelectedNativeSpell", nativeSpell.toString());
      else GrimoireData.page(master, profile.school()).remove("SelectedNativeSpell");
      GrimoireCastingAdapter.activateSchool(master, profile.school());
      GrimoireData.touch(master);
      return Result.SUCCESS;
   }

   public static Result delete(ItemStack master, UUID profileId) {
      if(!supported(master))return Result.UNSUPPORTED_DATA;
      List<Profile> profiles = new ArrayList<>(list(master));
      if (!profiles.removeIf(profile -> profile.id().equals(profileId))) return Result.NOT_FOUND;
      write(master, profiles);
      return Result.SUCCESS;
   }

   public static Result rename(ItemStack master, UUID profileId, String requestedName) {
      if(!supported(master))return Result.UNSUPPORTED_DATA;
      String name = cleanName(requestedName);
      if (name.isEmpty()) return Result.INVALID_NAME;
      List<Profile> profiles = new ArrayList<>(list(master));
      int target = indexOfId(profiles, profileId);
      if (target < 0) return Result.NOT_FOUND;
      int collision = indexOfName(profiles, name);
      if (collision >= 0 && collision != target) return Result.INVALID_NAME;
      Profile old = profiles.get(target);
      profiles.set(target, new Profile(old.id(), name, old.school(), old.slots(), old.selectedNativeSpell()));
      write(master, profiles);
      return Result.SUCCESS;
   }

   /** Convenience wrappers for packet/command handlers: mutate, revise, and sync authoritatively. */
   public static Result save(ServerPlayer player, ItemStack master, String name) {
      Result result = save(master, name);
      return finish(player, master, result, true);
   }

   public static Result apply(ServerPlayer player, ItemStack master, UUID profileId) {
      Result result = apply(master, profileId);
      return finish(player, master, result, false);
   }

   public static Result delete(ServerPlayer player, ItemStack master, UUID profileId) {
      Result result = delete(master, profileId);
      return finish(player, master, result, true);
   }

   public static Result rename(ServerPlayer player, ItemStack master, UUID profileId, String name) {
      Result result = rename(master, profileId, name);
      return finish(player, master, result, true);
   }

   private static Result finish(ServerPlayer player, ItemStack master, Result result, boolean touch) {
      if (result == Result.SUCCESS) {
         if (touch) GrimoireData.touch(master); // apply() touches after the casting container is rebuilt
         GrimoireSync.send(player, master, false);
      }
      return result;
   }

   private static Profile decode(CompoundTag tag) {
      if (!tag.hasUUID("Id") || !tag.contains("Name", Tag.TAG_STRING)) return null;
      ResourceLocation school = ResourceLocation.tryParse(tag.getString("School"));
      String name = cleanName(tag.getString("Name"));
      if (school == null || name.isEmpty()) return null;
      List<ResourceLocation> slots = new ArrayList<>();
      ListTag storedSlots = tag.getList("Slots", Tag.TAG_STRING);
      for (int i = 0; i < storedSlots.size() && slots.size() < GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT; i++) {
         ResourceLocation spell = ResourceLocation.tryParse(storedSlots.getString(i));
         if (spell != null && !slots.contains(spell)) slots.add(spell);
      }
      ResourceLocation selected = ResourceLocation.tryParse(tag.getString("SelectedNativeSpell"));
      return new Profile(tag.getUUID("Id"), name, school, slots, selected);
   }

   private static void write(ItemStack master, List<Profile> profiles) {
      ListTag stored = new ListTag();
      for (Profile profile : profiles) {
         if (stored.size() >= MAX_PROFILES) break;
         CompoundTag tag = new CompoundTag();
         tag.putUUID("Id", profile.id());
         tag.putString("Name", cleanName(profile.name()));
         tag.putString("School", profile.school().toString());
         ListTag slots = new ListTag();
         for (ResourceLocation spell : profile.slots()) {
            if (slots.size() >= GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT) break;
            if (spell != null) slots.add(StringTag.valueOf(spell.toString()));
         }
         tag.put("Slots", slots);
         if (profile.selectedNativeSpell() != null)
            tag.putString("SelectedNativeSpell", profile.selectedNativeSpell().toString());
         stored.add(tag);
      }
      GrimoireData.root(master).put(KEY, stored);
   }

   private static int indexOfId(List<Profile> profiles, UUID id) {
      for (int i = 0; i < profiles.size(); i++) if (profiles.get(i).id().equals(id)) return i;
      return -1;
   }

   private static int indexOfName(List<Profile> profiles, String name) {
      String normalized = normalizedName(name);
      for (int i = 0; i < profiles.size(); i++)
         if (normalizedName(profiles.get(i).name()).equals(normalized)) return i;
      return -1;
   }

   private static String cleanName(String value) {
      if (value == null) return "";
      StringBuilder clean = new StringBuilder();
      value.strip().codePoints().filter(c -> !Character.isISOControl(c)).limit(MAX_NAME_LENGTH)
         .forEach(clean::appendCodePoint);
      return clean.toString().strip();
   }

   private static String normalizedName(String value) {
      return cleanName(value).toLowerCase(Locale.ROOT);
   }
}
