package com.blueeyespark.schoolequipment.storage;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** World-owned personal vaults. Books carry no inventory payload or transferable entitlement. */
public final class BookVaults extends SavedData {
   public static final String NAME="arcane_horizons_book_vaults";
   public static final int VERSION=3,SLOTS=54,MAX_OWNERS=128,MAX_ITEM_BYTES=8192,MAX_REVISION=Integer.MAX_VALUE-1024;
   private static final UUID ZERO=new UUID(0,0);
   private final Map<UUID,Record> owners=new LinkedHashMap<>();private CompoundTag preserved;
   private final class Record {
      final UUID id;int revision;boolean crafting,smithing,anvil;boolean retired;final VaultInventory items;
      Record(UUID owner,UUID id,int revision,boolean crafting){this.id=id;this.revision=revision;this.crafting=crafting;this.items=new VaultInventory(owner,this);}
   }
   public record View(boolean readOnly,boolean vault,boolean crafting,boolean smithing,boolean anvil,int revision,int occupied,int capacity){}
   public static BookVaults get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(BookVaults::load,BookVaults::new,NAME);}
   public boolean readOnly(){return preserved!=null;}
   public View view(UUID owner){var row=owners.get(owner);return new View(readOnly()||row!=null&&row.revision>=MAX_REVISION,row!=null,row!=null&&row.crafting,row!=null&&row.smithing,row!=null&&row.anvil,row==null?0:row.revision,row==null?0:occupied(row.items),SLOTS);}
   private static int occupied(SimpleContainer items){int count=0;for(int i=0;i<items.getContainerSize();i++)if(!items.getItem(i).isEmpty())count++;return count;}
   public boolean canCreate(UUID owner){return owner!=null&&!owner.equals(ZERO)&&!readOnly()&&!owners.containsKey(owner)&&owners.size()<MAX_OWNERS;}
   public boolean writable(UUID owner){var row=owners.get(owner);return !readOnly()&&row!=null&&row.revision<MAX_REVISION;}
   public boolean create(UUID owner){if(!canCreate(owner))return false;owners.put(owner,new Record(owner,UUID.randomUUID(),1,false));setDirty();return true;}
   public boolean unlockCrafting(UUID owner,int expectedRevision){var row=owners.get(owner);if(!writable(owner)||row.revision!=expectedRevision||row.crafting)return false;row.crafting=true;row.revision++;setDirty();return true;}
   public boolean unlockSmithing(UUID owner,int expectedRevision){var row=owners.get(owner);if(!writable(owner)||row.revision!=expectedRevision||!row.crafting||row.smithing)return false;row.smithing=true;row.revision++;setDirty();return true;}
   public boolean unlockAnvil(UUID owner,int expectedRevision){var row=owners.get(owner);if(!writable(owner)||row.revision!=expectedRevision||!row.crafting||row.anvil)return false;row.anvil=true;row.revision++;setDirty();return true;}
   /** Explicit owner action. Reorders exact stacks; never merges metadata or changes quantities. */
   public boolean sort(UUID owner,int expectedRevision){
      if(!writable(owner)||owners.get(owner).retired||view(owner).revision()!=expectedRevision)return false;
      var items=owners.get(owner).items;var ordered=new ArrayList<ItemStack>();
      for(int slot=0;slot<SLOTS;slot++){var stack=items.getItem(slot);if(!stack.isEmpty()){if(!storable(stack))return false;ordered.add(stack.copy());}}
      ordered.sort(Comparator.comparing((ItemStack stack)->BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()).thenComparing(stack->stack.getHoverName().getString()));
      for(int slot=0;slot<SLOTS;slot++)items.setItem(slot,slot<ordered.size()?ordered.get(slot):ItemStack.EMPTY);
      return true;
   }
   public Optional<VaultInventory> inventory(UUID owner){var row=owners.get(owner);return writable(owner)&&!row.retired?Optional.of(row.items):Optional.empty();}
   /** Recovery-only source. Copies cannot mutate the old inventory; it is sealed after import. */
   public record LegacySnapshot(UUID id,int revision,List<ItemStack> items){
      public LegacySnapshot{items=items.stream().map(ItemStack::copy).toList();}
      @Override public List<ItemStack> items(){return items.stream().map(ItemStack::copy).toList();}
   }
   public Optional<LegacySnapshot> legacySnapshot(UUID owner){
      var record=owners.get(owner);if(!writable(owner))return Optional.empty();
      var stacks=new ArrayList<ItemStack>();for(int i=0;i<SLOTS;i++){var stack=record.items.getItem(i);if(!stack.isEmpty()){if(!storable(stack))return Optional.empty();stacks.add(stack.copy());}}
      return Optional.of(new LegacySnapshot(record.id,record.revision,stacks));
   }
   public boolean sealLegacy(UUID owner,UUID id,int revision){var record=owners.get(owner);if(!writable(owner)||!record.id.equals(id)||record.revision!=revision)return false;record.retired=true;return true;}
   public final class VaultInventory extends SimpleContainer {
      private final UUID owner;private final Record record;
      private VaultInventory(UUID owner,Record record){super(SLOTS);this.owner=owner;this.record=record;}
      public UUID owner(){return owner;}
      @Override public void setItem(int slot,ItemStack stack){if(!record.retired)super.setItem(slot,stack);}
      @Override public ItemStack removeItem(int slot,int count){return record.retired?ItemStack.EMPTY:super.removeItem(slot,count);}
      @Override public ItemStack removeItemNoUpdate(int slot){return record.retired?ItemStack.EMPTY:super.removeItemNoUpdate(slot);}
      @Override public void clearContent(){if(!record.retired)super.clearContent();}
      public boolean active(){return writable(owner)&&!record.retired;}
      public boolean accepts(ItemStack stack){return active()&&storable(stack);}
      @Override public boolean canPlaceItem(int index,ItemStack stack){return index>=0&&index<SLOTS&&accepts(stack);}
      @Override public void setChanged(){super.setChanged();if(record.revision<Integer.MAX_VALUE)record.revision++;BookVaults.this.setDirty();}
   }
   /** Bounded structural inspection before copying/serializing untrusted item metadata. */
   static boolean bounded(Tag root){
      record Node(Tag tag,int depth){}var pending=new ArrayDeque<Node>();pending.push(new Node(root,0));int nodes=0;long bytes=0;
      while(!pending.isEmpty()){
         var node=pending.pop();if(++nodes>2048||node.depth()>16)return false;Tag tag=node.tag();
         if(tag instanceof CompoundTag compound){for(String key:compound.getAllKeys()){bytes+=key.length()*2+8;if(bytes>MAX_ITEM_BYTES)return false;pending.push(new Node(compound.get(key),node.depth()+1));}}
         else if(tag instanceof ListTag list){if(list.size()>2048)return false;for(Tag entry:list)pending.push(new Node(entry,node.depth()+1));}
         else if(tag instanceof ByteArrayTag values)bytes+=values.getAsByteArray().length;
         else if(tag instanceof IntArrayTag values)bytes+=values.getAsIntArray().length*4;
         else if(tag instanceof LongArrayTag values)bytes+=values.getAsLongArray().length*8;
         else if(tag instanceof StringTag value)bytes+=value.getAsString().length()*2+8;
         else bytes+=16;
         if(bytes>MAX_ITEM_BYTES)return false;
      }return true;
   }
   public static boolean storable(ItemStack stack){
      if(stack==null||stack.isEmpty()||GrimoireLocator.isMaster(stack)||!stack.getItem().canFitInsideContainerItems()||stack.getCount()<1||stack.getCount()>Math.min(64,stack.getMaxStackSize()))return false;
      try{var itemId=BuiltInRegistries.ITEM.getKey(stack.getItem());if(itemId==null||itemId.toString().equals("minecraft:air")||BuiltInRegistries.ITEM.get(itemId)!=stack.getItem())return false;if(stack.hasTag()&&!bounded(stack.getTag()))return false;stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER_ITEM);var saved=stack.save(new CompoundTag());if(!bounded(saved))return false;return saved.equals(stack.save(new CompoundTag()));}catch(RuntimeException|LinkageError unsafe){return false;}
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();root.putInt("Version",VERSION);var rows=new ListTag();
      for(var entry:owners.entrySet()){
         var row=new CompoundTag();var record=entry.getValue();row.putUUID("Owner",entry.getKey());row.putUUID("Vault",record.id);row.putInt("Revision",record.revision);row.putBoolean("Crafting",record.crafting);row.putBoolean("Smithing",record.smithing);row.putBoolean("Anvil",record.anvil);var items=new ListTag();
         for(int slot=0;slot<SLOTS;slot++){var stack=record.items.getItem(slot);if(stack.isEmpty())continue;if(!storable(stack))throw new IllegalStateException("Vault item cannot be safely serialized; prior saved data must be retained");var item=new CompoundTag();item.putInt("Slot",slot);item.put("Stack",stack.save(new CompoundTag()));items.add(item);}row.put("Items",items);rows.add(row);
      }root.put("Owners",rows);return root;
   }
   public static BookVaults load(CompoundTag root){
      var data=new BookVaults();try{
         if(!root.getAllKeys().equals(Set.of("Version","Owners"))||!root.contains("Version",Tag.TAG_INT)||(root.getInt("Version")<1||root.getInt("Version")>VERSION)||!(root.get("Owners") instanceof ListTag rows)||rows.size()>MAX_OWNERS||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Vault schema");
         var vaultIds=new HashSet<UUID>();
         for(Tag raw:rows){var row=(CompoundTag)raw;if(!row.getAllKeys().equals((root.getInt("Version")==1?Set.of("Owner","Vault","Revision","Crafting","Items"):root.getInt("Version")==2?Set.of("Owner","Vault","Revision","Crafting","Smithing","Items"):Set.of("Owner","Vault","Revision","Crafting","Smithing","Anvil","Items")))||!row.hasUUID("Owner")||!row.hasUUID("Vault")||row.getUUID("Owner").equals(ZERO)||row.getUUID("Vault").equals(ZERO)||data.owners.containsKey(row.getUUID("Owner"))||!vaultIds.add(row.getUUID("Vault"))||!row.contains("Revision",Tag.TAG_INT)||row.getInt("Revision")<1||!row.contains("Crafting",Tag.TAG_BYTE)||(row.getByte("Crafting")!=0&&row.getByte("Crafting")!=1)||!(row.get("Items") instanceof ListTag items)||items.size()>SLOTS||!items.isEmpty()&&items.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Vault owner");
            if(root.getInt("Version")>=2&&(!row.contains("Smithing",Tag.TAG_BYTE)||(row.getByte("Smithing")!=0&&row.getByte("Smithing")!=1)||row.getBoolean("Smithing")&&!row.getBoolean("Crafting")))throw new IllegalArgumentException("Smithing schema/prerequisite");
            if(root.getInt("Version")>=3&&(!row.contains("Anvil",Tag.TAG_BYTE)||(row.getByte("Anvil")!=0&&row.getByte("Anvil")!=1)||row.getBoolean("Anvil")&&!row.getBoolean("Crafting")))throw new IllegalArgumentException("Anvil schema/prerequisite");
            UUID owner=row.getUUID("Owner");var record=data.new Record(owner,row.getUUID("Vault"),row.getInt("Revision"),row.getBoolean("Crafting"));record.smithing=root.getInt("Version")>=2&&row.getBoolean("Smithing");record.anvil=root.getInt("Version")>=3&&row.getBoolean("Anvil");var seen=new HashSet<Integer>();
            for(Tag encoded:items){var item=(CompoundTag)encoded;int slot=item.getInt("Slot");if(!item.getAllKeys().equals(Set.of("Slot","Stack"))||!item.contains("Slot",Tag.TAG_INT)||slot<0||slot>=SLOTS||!seen.add(slot)||!item.contains("Stack",Tag.TAG_COMPOUND)||!bounded(item.getCompound("Stack")))throw new IllegalArgumentException("Vault slot");
               var saved=item.getCompound("Stack");var id=ResourceLocation.tryParse(saved.getString("id"));if(id==null||!BuiltInRegistries.ITEM.containsKey(id))throw new IllegalArgumentException("Missing provider item");var stack=ItemStack.of(saved.copy());if(!storable(stack)||!saved.equals(stack.save(new CompoundTag())))throw new IllegalArgumentException("Item round-trip changed; preserve source");record.items.setItem(slot,stack);
            }record.revision=row.getInt("Revision");data.owners.put(owner,record);
         }data.setDirty(root.getInt("Version")<VERSION);
      }catch(RuntimeException|LinkageError unsafe){data.owners.clear();data.preserved=root.copy();data.setDirty(false);}return data;
   }
}
