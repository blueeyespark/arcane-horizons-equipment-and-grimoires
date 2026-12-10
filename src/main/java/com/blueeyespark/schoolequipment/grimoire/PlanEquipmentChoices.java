package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Versioned reference-only sidecar. Item data stays in owned inventory, never in a saved plan. */
public final class PlanEquipmentChoices {
   public static final String KEY="PlanEquipmentChoices";
   public static final int VERSION=2,MAX_CHOICES=192,MAX_BYTES=65536,MAX_DEPTH=16,MAX_NODES=4096;
   public record Choice(UUID plan,ResourceLocation item,String fingerprint,int slot,CurioPlanInspection.Address curio){
      public Choice(UUID plan,ResourceLocation item,String fingerprint,int slot){this(plan,item,fingerprint,slot,null);}
      public Choice{Objects.requireNonNull(plan);Objects.requireNonNull(item);Objects.requireNonNull(fingerprint);
         if(plan.equals(GrimoireBuildPlans.NONE)||item.toString().length()>192||item.toString().equals("minecraft:air")||!fingerprint.matches("[0-9a-f]{64}")||slot< -1||slot>=EquipmentSlot.values().length||curio!=null&&slot!= -1)throw new IllegalArgumentException("Invalid planned equipment choice");}
   }
   private record State(int revision,List<Choice> choices){}
   private PlanEquipmentChoices(){}
   private static State state(ItemStack book){
      if(!GrimoireBuildPlans.supported(book))throw new IllegalArgumentException("Unsupported plan data");
      var tag=book.getTag();if(tag==null||!tag.getCompound(GrimoireData.ROOT).contains(KEY))return new State(0,List.of());
      var root=tag.getCompound(GrimoireData.ROOT);if(!root.contains(KEY,Tag.TAG_COMPOUND))throw new IllegalArgumentException("Choice root type");
      var data=root.getCompound(KEY);
      if(!data.getAllKeys().equals(Set.of("Version","Revision","Choices"))||!data.contains("Version",Tag.TAG_INT)||(data.getInt("Version")<1||data.getInt("Version")>VERSION)||!data.contains("Revision",Tag.TAG_INT)||data.getInt("Revision")<0
         ||!(data.get("Choices") instanceof ListTag rows)||rows.size()>MAX_CHOICES||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Choice schema");
      var choices=new ArrayList<Choice>();Set<String> keys=new HashSet<>();
      for(var raw:rows){var row=(CompoundTag)raw;String id=row.getString("Item");var item=ResourceLocation.tryParse(id);
         boolean hasCurio=row.contains("Curio")||row.contains("CurioIndex");
         if(hasCurio&&(data.getInt("Version")<2||!row.contains("Curio",Tag.TAG_STRING)||!row.contains("CurioIndex",Tag.TAG_INT)))throw new IllegalArgumentException("Curio choice schema");
         if(!row.getAllKeys().equals(hasCurio?Set.of("Plan","Item","Fingerprint","Slot","Curio","CurioIndex"):Set.of("Plan","Item","Fingerprint","Slot"))||!row.hasUUID("Plan")||!row.contains("Item",Tag.TAG_STRING)||item==null||!item.toString().equals(id)||!row.contains("Fingerprint",Tag.TAG_STRING)||!row.contains("Slot",Tag.TAG_INT))throw new IllegalArgumentException("Choice row schema");
         var choice=new Choice(row.getUUID("Plan"),item,row.getString("Fingerprint"),row.getInt("Slot"),hasCurio?new CurioPlanInspection.Address(row.getString("Curio"),row.getInt("CurioIndex")):null);if(!keys.add(choice.plan+"|"+choice.item))throw new IllegalArgumentException("Duplicate choice");choices.add(choice);
      }
      if(data.getInt("Revision")==0&&!choices.isEmpty())throw new IllegalArgumentException("Choice revision");
      return new State(data.getInt("Revision"),List.copyOf(choices));
   }
   public static boolean supported(ItemStack book){try{state(book);return true;}catch(RuntimeException|LinkageError unknown){return false;}}
   public static int revision(ItemStack book){try{return state(book).revision;}catch(RuntimeException|LinkageError unknown){return 0;}}
   public static List<Choice> list(ItemStack book,UUID plan){return state(book).choices.stream().filter(c->c.plan.equals(plan)).toList();}
   private static CompoundTag encode(int revision,List<Choice> choices){var data=new CompoundTag();data.putInt("Version",VERSION);data.putInt("Revision",revision);var rows=new ListTag();for(var choice:choices){var row=new CompoundTag();row.putUUID("Plan",choice.plan);row.putString("Item",choice.item.toString());row.putString("Fingerprint",choice.fingerprint);row.putInt("Slot",choice.slot);if(choice.curio!=null){row.putString("Curio",choice.curio.identifier());row.putInt("CurioIndex",choice.curio.index());}rows.add(row);}data.put("Choices",rows);return data;}
   /** Called on the already staged plan edit. Unknown formats are preserved; never prune an unknown sidecar. */
   static boolean prune(ItemStack staged,List<GrimoireBuildPlans.Plan> plans){
      if(!supported(staged))return false;var old=state(staged);var kept=old.choices.stream().filter(c->plans.stream().anyMatch(p->p.id().equals(c.plan)&&p.targets().stream().anyMatch(t->t.kind()==GrimoireBuildPlans.Kind.ITEM&&t.id().equals(c.item)))).toList();
      if(kept.size()==old.choices.size())return true;if(old.revision==Integer.MAX_VALUE)return false;GrimoireData.root(staged).put(KEY,encode(old.revision+1,kept));return supported(staged);
   }
   public static boolean slotAllowed(Player player,ItemStack stack,int slot){
      if(slot== -1)return true;if(slot<0||slot>=EquipmentSlot.values().length||stack==null||stack.isEmpty()||GrimoireLocator.isMaster(stack))return false;
      var role=EquipmentSlot.values()[slot];if(role.getType()==EquipmentSlot.Type.HAND)return true;
      boolean first=stack.copy().canEquip(role,player),second=stack.copy().canEquip(role,player);return first&&second;
   }
   public static GrimoireBuildPlans.Result save(Player player,ItemStack book,UUID plan,int planRevision,int expectedRevision,ResourceLocation item,ItemStack selected,int slot){return save(player,book,plan,planRevision,expectedRevision,item,selected,slot,null);}
   public static GrimoireBuildPlans.Result save(Player player,ItemStack book,UUID plan,int planRevision,int expectedRevision,ResourceLocation item,ItemStack selected,int slot,CurioPlanInspection.Address curio){
      try{
         if(player.level().isClientSide||!player.isAlive()||player.isSpectator()||!supported(book)||GrimoireBuildPlans.revision(book)!=planRevision||revision(book)!=expectedRevision)return new GrimoireBuildPlans.Result(false,"Plan or saved gear changed. REFRESH before choosing.");
         var definition=GrimoireBuildPlans.list(book).stream().filter(p->p.id().equals(plan)).findFirst().orElse(null);
         if(definition==null||definition.targets().stream().noneMatch(t->t.kind()==GrimoireBuildPlans.Kind.ITEM&&t.id().equals(item)))return new GrimoireBuildPlans.Result(false,"That item goal no longer exists.");
         var old=state(book);if(old.revision==Integer.MAX_VALUE||GrimoireData.revision(book)==Integer.MAX_VALUE)return new GrimoireBuildPlans.Result(false,"Saved gear revision capacity reached.");
         var next=new ArrayList<>(old.choices);next.removeIf(c->c.plan.equals(plan)&&c.item.equals(item));
         if(selected!=null){if(selected.isEmpty()||GrimoireLocator.isMaster(selected)||!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(selected.getItem()).equals(item)||!(curio==null?slotAllowed(player,selected,slot):slot== -1&&CurioPlanInspection.allowed(player,selected,curio)))return new GrimoireBuildPlans.Result(false,"That item or native slot cannot be safely previewed.");
            // The caller must resolve an owned server catalog selection, never a client stack.
            if(next.size()>=MAX_CHOICES)return new GrimoireBuildPlans.Result(false,"Saved equipment choice capacity reached.");var choice=new Choice(plan,item,fingerprint(selected),slot,curio);if(old.choices.contains(choice))return new GrimoireBuildPlans.Result(true,"Saved gear already matches. No data changed.");next.add(choice);}
         if(next.equals(old.choices))return new GrimoireBuildPlans.Result(true,"Saved gear already matches. No data changed.");
         var staged=book.copy();GrimoireData.root(staged).put(KEY,encode(old.revision+1,next));if(!supported(staged))return new GrimoireBuildPlans.Result(false,"Saved gear data could not be validated.");GrimoireData.touch(staged);book.setTag(staged.getTag());
         return new GrimoireBuildPlans.Result(true,selected==null?"Saved choice cleared. Automatic unique-variant preview is available again.":"Exact owned variant and planned role saved. Nothing was equipped or consumed.");
      }catch(RuntimeException|LinkageError unsafe){return new GrimoireBuildPlans.Result(false,"Saved gear could not be safely inspected. Existing data was retained.");}
   }
   /** Canonical bounded NBT digest, independent of count and compound insertion order. No NBT is retained. */
   public static String fingerprint(ItemStack stack){
      if(stack==null||stack.isEmpty())throw new IllegalArgumentException("Empty planned item");
      // Reject deep ordinary item data before the native serializer copies it.
      if(stack.hasTag())new Canonical().add(stack.getTag(),0);
      var serialized=stack.save(new CompoundTag());serialized.putByte("Count",(byte)1);var canonical=new Canonical();canonical.add(serialized,0);
      try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.text.toString().getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
   }
   private static final class Canonical{
      final StringBuilder text=new StringBuilder();int nodes,bytes;
      void token(String s){if(s.length()>MAX_BYTES||s.codePoints().anyMatch(c->c>=Character.MIN_SURROGATE&&c<=Character.MAX_SURROGATE))throw new IllegalArgumentException("Variant text or byte budget");String prefix=s.length()+":";int added=prefix.length()+s.getBytes(StandardCharsets.UTF_8).length+1;if(bytes+added>MAX_BYTES)throw new IllegalArgumentException("Variant byte budget");bytes+=added;text.append(prefix).append(s).append(';');}
      void add(Tag tag,int depth){if(tag==null||depth>MAX_DEPTH||++nodes>MAX_NODES)throw new IllegalArgumentException("Variant structure bound");token(Byte.toString(tag.getId()));
         if(tag instanceof CompoundTag compound){var keys=new ArrayList<>(compound.getAllKeys());if(keys.size()>MAX_NODES)throw new IllegalArgumentException("Compound bound");Collections.sort(keys);token(Integer.toString(keys.size()));for(String key:keys){token(key);add(compound.get(key),depth+1);}}
         else if(tag instanceof ListTag list){if(list.size()>MAX_NODES)throw new IllegalArgumentException("List bound");token(Integer.toString(list.size()));for(Tag child:list)add(child,depth+1);}
         else{if(tag instanceof ByteArrayTag bytes&&bytes.getAsByteArray().length>MAX_BYTES||tag instanceof IntArrayTag ints&&ints.getAsIntArray().length>MAX_BYTES/4||tag instanceof LongArrayTag longs&&longs.getAsLongArray().length>MAX_BYTES/8)throw new IllegalArgumentException("Array bound");token(tag.toString());}
      }
   }
}
