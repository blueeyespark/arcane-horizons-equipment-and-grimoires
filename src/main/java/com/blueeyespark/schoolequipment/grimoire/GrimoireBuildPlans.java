package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Reference-only plans. Never equips, unlocks, spends, rewards or stores provider item NBT. */
public final class GrimoireBuildPlans {
   public static final int MAX_PLANS = 8, MAX_TARGETS = 24, MAX_NAME = 32;
   private static final String KEY = "BuildPlanning";
   public static final UUID NONE = new UUID(0, 0);
   public enum Kind { ITEM, SPELL, UPGRADE }
   public enum Action { REQUEST, CREATE, RENAME, CAPTURE, PIN, DELETE, ADD_ITEM, ADD_SPELL, REMOVE, ADD_UPGRADE }
   public record Target(Kind kind, ResourceLocation id, ResourceLocation school, int amount) {
      public ResourceLocation orb() { return kind == Kind.UPGRADE ? school : null; }
   }
   public record Plan(UUID id, String name, List<Target> targets) {
      public Plan { targets = List.copyOf(targets); }
   }
   public record Result(boolean success, String message) {}
   private GrimoireBuildPlans() {}

   private record State(int revision,UUID pinned,List<Plan> plans){}
   private static final State EMPTY=new State(0,NONE,List.of());
   private static void shape(CompoundTag tag,Set<String> required,Set<String> optional){
      if(!tag.getAllKeys().containsAll(required)||tag.getAllKeys().stream().anyMatch(k->!required.contains(k)&&!optional.contains(k)))throw new IllegalArgumentException("Unsupported planning fields");
   }
   private static boolean listTag(CompoundTag tag,String key){return tag.get(key) instanceof ListTag rows&&(rows.isEmpty()||rows.getElementType()==Tag.TAG_COMPOUND);}
   private static ResourceLocation reference(CompoundTag tag,String key){
      if(!tag.contains(key,Tag.TAG_STRING))throw new IllegalArgumentException("Planning reference type");
      String raw=tag.getString(key);ResourceLocation id=ResourceLocation.tryParse(raw);
      if(id==null||raw.length()>256||!raw.equals(id.toString()))throw new IllegalArgumentException("Planning reference");return id;
   }
   /** Existing unversioned shape only. Unknown fields are preservation boundaries, not partial rows. */
   private static State state(ItemStack book){
      if(book==null||!GrimoireLocator.isMaster(book))throw new IllegalArgumentException("Master Grimoire required");
      var item=book.getTag();if(item==null||!item.contains(GrimoireData.ROOT))return EMPTY;
      if(!item.contains(GrimoireData.ROOT,Tag.TAG_COMPOUND))throw new IllegalArgumentException("Unsupported book root");
      var root=item.getCompound(GrimoireData.ROOT);
      if(root.contains("Format")&&(!root.contains("Format",Tag.TAG_INT)||root.getInt("Format")<0||root.getInt("Format")>GrimoireData.FORMAT))throw new IllegalArgumentException("Unsupported book format");
      if(root.contains("Revision")&&(!root.contains("Revision",Tag.TAG_INT)||root.getInt("Revision")<0))throw new IllegalArgumentException("Unsupported book revision");
      if(!root.contains(KEY))return EMPTY;
      if(!root.contains(KEY,Tag.TAG_COMPOUND))throw new IllegalArgumentException("Unsupported planning root");
      var data=root.getCompound(KEY);shape(data,Set.of("Revision","Plans"),Set.of("Pinned"));
      if(!data.contains("Revision",Tag.TAG_INT)||data.getInt("Revision")<0||!listTag(data,"Plans")||data.contains("Pinned")&&!data.hasUUID("Pinned"))throw new IllegalArgumentException("Planning root types");
      int revision=data.getInt("Revision");UUID pinned=data.hasUUID("Pinned")?data.getUUID("Pinned"):NONE;
      List<Plan> plans = new ArrayList<>();
      ListTag stored=data.getList("Plans",Tag.TAG_COMPOUND);if(stored.size()>MAX_PLANS)throw new IllegalArgumentException("Plan bound");
      Set<UUID> ids = new HashSet<>();List<String> names=new ArrayList<>();
      for (int i = 0; i < stored.size(); i++) {
         CompoundTag tag = stored.getCompound(i);
         shape(tag,Set.of("Id","Name","Targets"),Set.of());
         String name = cleanName(tag.getString("Name"));
         if(!tag.hasUUID("Id")||tag.getUUID("Id").equals(NONE)||!ids.add(tag.getUUID("Id"))||!tag.contains("Name",Tag.TAG_STRING)||name.isEmpty()||!name.equals(tag.getString("Name"))||names.stream().anyMatch(name::equalsIgnoreCase)||!listTag(tag,"Targets"))throw new IllegalArgumentException("Planning identity/name/targets");
         names.add(name);
         List<Target> targets = new ArrayList<>();
         ListTag entries = tag.getList("Targets", Tag.TAG_COMPOUND);
         if(entries.size()>MAX_TARGETS)throw new IllegalArgumentException("Target bound");
         Set<String> seen = new HashSet<>();
         for (int j = 0; j < entries.size(); j++) {
            CompoundTag entry = entries.getCompound(j);
            if(!entry.contains("Kind",Tag.TAG_STRING)||!entry.contains("Amount",Tag.TAG_INT))throw new IllegalArgumentException("Target types");
            Kind kind=Kind.valueOf(entry.getString("Kind"));
            shape(entry,kind==Kind.ITEM?Set.of("Kind","Id","Amount"):kind==Kind.SPELL?Set.of("Kind","Id","School","Amount"):Set.of("Kind","Id","Orb","Amount"),Set.of());
            ResourceLocation id=reference(entry,"Id"),school=kind==Kind.ITEM?null:reference(entry,kind==Kind.SPELL?"School":"Orb");
            int amount = entry.getInt("Amount");
            if(amount<1||amount>64||kind==Kind.ITEM&&id.equals(new ResourceLocation("minecraft","air")))throw new IllegalArgumentException("Target amount/item");
            Target target = new Target(kind, id, kind == Kind.ITEM ? null : school, amount);
            if(!seen.add(key(target)))throw new IllegalArgumentException("Duplicate target");targets.add(target);
         }
         for(var target:targets)if(target.kind()==Kind.UPGRADE&&targets.stream().noneMatch(t->t.kind()==Kind.ITEM&&t.id().equals(target.id())))throw new IllegalArgumentException("Dangling orb goal");
         plans.add(new Plan(tag.getUUID("Id"), name, targets));
      }
      if(!pinned.equals(NONE)&&!ids.contains(pinned)||revision==0&&(!plans.isEmpty()||!pinned.equals(NONE)))throw new IllegalArgumentException("Planning revision/pin");
      return new State(revision,pinned,List.copyOf(plans));
   }
   public static boolean supported(ItemStack book){try{state(book);return true;}catch(RuntimeException|LinkageError unsupported){return false;}}
   public static int revision(ItemStack book){try{return state(book).revision;}catch(RuntimeException|LinkageError unsupported){return 0;}}
   public static UUID pinned(ItemStack book){try{return state(book).pinned;}catch(RuntimeException|LinkageError unsupported){return NONE;}}
   /** Removed providers remain visible; unsupported saves expose no partially decoded evidence. */
   public static List<Plan> list(ItemStack book){try{return state(book).plans;}catch(RuntimeException|LinkageError unsupported){return List.of();}}

   private static String cleanName(String value) {
      String name = value.strip();
      if (name.length() > MAX_NAME || name.codePoints().anyMatch(c -> Character.isISOControl(c) || c == 167 || c>=Character.MIN_SURROGATE&&c<=Character.MAX_SURROGATE)) return "";
      return name;
   }
   private static String key(Target t) { return t.kind() + ":" + t.school() + ":" + t.id(); }
   private static boolean putTarget(List<Target> targets, Target target) {
      for (int i = 0; i < targets.size(); i++) if (key(targets.get(i)).equals(key(target))) {
         targets.set(i, target); return true;
      }
      if (targets.size() >= MAX_TARGETS) return false;
      targets.add(target); return true;
   }
   private static Result no(String message) { return new Result(false, message); }

   /** Caller supplies the revision shown to the player; replays cannot edit a different row. */
   public static Result change(Player player, ItemStack book, int expectedRevision, Action action,
                               UUID planId, String text, int amount) {
      try{return applyChange(player,book,expectedRevision,action,planId,text,amount);}
      catch(RuntimeException|LinkageError unsafeProvider){return no("Planning could not be safely inspected or staged. Existing plans were retained.");}
   }
   private static Result applyChange(Player player,ItemStack book,int expectedRevision,Action action,UUID planId,String text,int amount){
      if (player.level().isClientSide || !GrimoireLocator.isMaster(book)) return no("A server-owned Master Grimoire is required.");
      if(!supported(book))return no("Planning data is unsupported and preserved read-only. No plans or progress were changed.");
      if(action==null||planId==null||text==null||expectedRevision<0)return no("Invalid planning request. No plans were changed.");
      if (expectedRevision != revision(book)) return no("Plan changed. Review the refreshed page; nothing was changed.");
      if (action == Action.REQUEST) return no("Refresh is read-only.");
      if(expectedRevision==Integer.MAX_VALUE||GrimoireData.revision(book)==Integer.MAX_VALUE)return no("Planning revision capacity reached. Existing plans were retained.");
      List<Plan> plans = new ArrayList<>(list(book));
      UUID pin = pinned(book);
      int index = -1;
      for (int i = 0; i < plans.size(); i++) if (plans.get(i).id().equals(planId)) index = i;
      if (action == Action.CREATE || action == Action.RENAME) {
         String name = cleanName(text);
         if (name.isEmpty()) return no("Use a unique plan name of 1-32 plain characters.");
         for (Plan plan : plans) if ((action == Action.CREATE || !plan.id().equals(planId)) && plan.name().equalsIgnoreCase(name)) return no("A plan already has that name.");
         if (action == Action.CREATE) {
            if (plans.size() >= MAX_PLANS) return no("This book already has eight plans.");
            plans.add(new Plan(UUID.randomUUID(), name, List.of()));
         } else {
            if (index < 0) return no("That plan no longer exists.");
            plans.set(index, new Plan(planId, name, plans.get(index).targets()));
         }
      } else {
         if (index < 0) return no("Select an existing plan first.");
         Plan old = plans.get(index);
         List<Target> targets = new ArrayList<>(old.targets());
         switch (action) {
            case PIN -> pin = pin.equals(planId) ? NONE : planId;
            case DELETE -> { plans.remove(index); if (pin.equals(planId)) pin = NONE; }
            case CAPTURE -> {
               targets.clear();
               Map<ResourceLocation,Integer> gear = new LinkedHashMap<>();
               for (ItemStack stack : equipped(player)) if (!stack.isEmpty() && !GrimoireLocator.isMaster(stack))
                  gear.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(), Integer::sum);
               for (var item : gear.entrySet()) {
                  if (targets.size() >= MAX_TARGETS - 10) break;
                  targets.add(new Target(Kind.ITEM, item.getKey(), null, Math.min(64, item.getValue())));
               }
               ResourceLocation school = GrimoireData.activeSchool(book);
               if (school != null) for (ResourceLocation spell : GrimoireData.activeLoadoutSlots(book, school)) {
                  if (spell == null || targets.size() >= MAX_TARGETS) continue;
                  Target target = new Target(Kind.SPELL, spell, school, Math.min(64, Math.max(1, GrimoireData.spellLevel(book, school, spell))));
                  if (targets.stream().noneMatch(t -> key(t).equals(key(target)))) targets.add(target);
               }
               if (targets.isEmpty()) return no("No equipped gear or active spells to capture. Add a target instead.");
               plans.set(index, new Plan(planId, old.name(), targets));
            }
            case ADD_ITEM, ADD_SPELL -> {
               if (amount < 1 || amount > 64) return no("Quantity or spell level must be 1-64.");
               ResourceLocation id = ResourceLocation.tryParse(text.strip());
               if (id == null) return no("Enter an exact item or spell ID, such as minecraft:diamond_helmet.");
               Target target;
               if (action == Action.ADD_ITEM) {
                  if (!BuiltInRegistries.ITEM.containsKey(id) || BuiltInRegistries.ITEM.get(id) == net.minecraft.world.item.Items.AIR)
                     return no("That item is not installed.");
                  target = new Target(Kind.ITEM, id, null, amount);
               } else {
                  var spell = GrimoireCatalog.exactIronSpell(id);
                  try {
                     ResourceLocation school = GrimoireCatalog.schoolId(spell);
                     if (!GrimoireCatalog.valid(spell, school) || amount > spell.getMaxLevel())
                        return no("Unknown, disabled, or out-of-range Iron spell. Capture supports native loadout references too.");
                     target = new Target(Kind.SPELL, id, school, amount);
                  } catch (RuntimeException | LinkageError unavailableProvider) { return no("That spell provider cannot currently supply safe planning data."); }
               }
               if (!putTarget(targets, target)) return no("A plan can contain at most 24 targets.");
               plans.set(index, new Plan(planId, old.name(), targets));
            }
            case ADD_UPGRADE -> {
               String[] parts = text.split("\\|", -1);
               if (parts.length != 2 || amount < 1 || amount > 64) return no("Choose one item, orb and desired total count of 1-64.");
               ResourceLocation item = ResourceLocation.tryParse(parts[0]), orb = ResourceLocation.tryParse(parts[1]);
               if (item == null || orb == null || targets.stream().noneMatch(t -> t.kind() == Kind.ITEM && t.id().equals(item)))
                  return no("An item target must exist before saving its orb goal.");
               try {
                  var registry = com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry.registry(player.level().registryAccess()).orElse(null);
                  var type = registry == null ? null : registry.getOptional(orb).orElse(null);
                  if (type == null || EquipmentPlanning.remaining(com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData.NONE, type) < amount)
                     return no("That orb definition is unavailable or the desired total exceeds its current fresh-item limit.");
               } catch (RuntimeException | LinkageError unsafeProvider) { return no("This provider cannot supply safe upgrade-goal data."); }
               Target goal = new Target(Kind.UPGRADE, item, orb, amount);
               if (!putTarget(targets, goal)) return no("A plan can contain at most 24 targets, including upgrade goals.");
               plans.set(index, new Plan(planId, old.name(), targets));
            }
            case REMOVE -> {
               if (amount < 0 || amount >= targets.size()) return no("That target no longer exists.");
               Target removed = targets.remove(amount);
               if (removed.kind() == Kind.ITEM) targets.removeIf(t -> t.kind() == Kind.UPGRADE && t.id().equals(removed.id()));
               plans.set(index, new Plan(planId, old.name(), targets));
            }
            default -> { return no("Unsupported plan action."); }
         }
      }
      if(plans.equals(list(book))&&pin.equals(pinned(book)))return new Result(true,"Plan already matches. No saved data was changed.");
      if(!write(book, plans, pin))return no("The proposed plan could not be safely stored. Existing plans were retained.");
      return new Result(true, "Plan saved. No equipment, spells or Insight were changed.");
   }

   private static boolean write(ItemStack book, List<Plan> plans, UUID pin) {
      CompoundTag next = new CompoundTag(); ListTag encoded = new ListTag();
      for (Plan plan : plans) {
         CompoundTag tag = new CompoundTag(); tag.putUUID("Id", plan.id()); tag.putString("Name", plan.name());
         ListTag targets = new ListTag();
         for (Target target : plan.targets()) {
            CompoundTag t = new CompoundTag(); t.putString("Kind", target.kind().name()); t.putString("Id", target.id().toString());
            if (target.school() != null) t.putString(target.kind() == Kind.UPGRADE ? "Orb" : "School", target.school().toString());
            t.putInt("Amount", target.amount()); targets.add(t);
         }
         tag.put("Targets", targets); encoded.add(tag);
      }
      next.put("Plans", encoded); if (!pin.equals(NONE)) next.putUUID("Pinned", pin);
      next.putInt("Revision", revision(book) + 1);
      try{
         ItemStack staged=book.copy();GrimoireData.root(staged).put(KEY,next);
         if(!supported(staged)||!PlanEquipmentChoices.prune(staged,plans))return false;
         GrimoireData.touch(staged);book.setTag(staged.getTag());return true;
      }catch(RuntimeException|LinkageError unsafeProvider){return false;}
   }

   public static List<ItemStack> equipped(Player player) {
      List<ItemStack> stacks = new ArrayList<>();
      player.getArmorSlots().forEach(stacks::add);
      stacks.add(player.getMainHandItem()); stacks.add(player.getOffhandItem());
      stacks.addAll(functionalCurios(player));
      return stacks;
   }
   /** Actual worn slots only: no hands, offhand, cosmetic Curios or nested containers. */
   public static List<ItemStack> worn(Player player) {
      List<ItemStack> stacks = new ArrayList<>();
      player.getArmorSlots().forEach(stacks::add);
      stacks.addAll(functionalCurios(player));
      return List.copyOf(stacks);
   }
   /** Main inventory includes hands, worn armor and offhand exactly once. Curios are separate. */
   public static List<ItemStack> ownedStacks(Player player) {
      List<ItemStack> stacks = new ArrayList<>();
      int size=player.getInventory().getContainerSize();if(size<0||size>41)throw new IllegalArgumentException("Owned inventory bound");
      for (int slot = 0; slot < size; slot++) stacks.add(player.getInventory().getItem(slot).copy());
      stacks.addAll(functionalCurios(player));
      return List.copyOf(stacks);
   }
   public static Map<ResourceLocation,Integer> owned(Player player) {
      Map<ResourceLocation,Integer> totals = new HashMap<>();
      ownedStacks(player).forEach(stack -> count(totals, stack));
      return totals;
   }
   private static List<ItemStack> functionalCurios(Player player) {
      List<ItemStack> stacks = new ArrayList<>();
      for(var slot:CurioPlanInspection.slots(player))stacks.add(slot.stack());
      return stacks;
   }
   private static void count(Map<ResourceLocation,Integer> totals, ItemStack stack) {
      if (!stack.isEmpty()) totals.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(),
         (a,b) -> (int)Math.min(Integer.MAX_VALUE, (long)a + b));
   }
}
