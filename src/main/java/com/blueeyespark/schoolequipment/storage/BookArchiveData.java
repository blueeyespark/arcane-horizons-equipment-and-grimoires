package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** Aggregate personal storage. Quantities are separate from legal native item samples. */
public final class BookArchiveData extends SavedData {
   public static final String NAME="arcane_horizons_book_archive";
   public static final int VERSION=5,MAX_OWNERS=128,TYPE_LIMIT=128,METADATA_LIMIT=524288;
   public static final long CAPACITY=4096,MAX_CAPACITY=1099511627776L;
   private static final UUID ZERO=new UUID(0,0);
   private static final class Entry {final UUID id;final ItemStack sample;long amount;Entry(UUID id,ItemStack sample,long amount){this.id=id;this.sample=sample.copyWithCount(1);this.amount=amount;}}
   private static final class Account {UUID legacyVault;long capacity=CAPACITY;int revision=1;ArchiveCapacityTier tier=ArchiveCapacityTier.K4;final Map<UUID,Entry> entries=new LinkedHashMap<>();}
   public record Item(UUID id,ItemStack sample,long amount){public Item{sample=sample.copy();} @Override public ItemStack sample(){return sample.copy();}}
   public record View(boolean readOnly,int revision,long stored,List<Item> items,ArchiveCapacityTier tier,long capacity){public View(boolean readOnly,int revision,long stored,List<Item> items,ArchiveCapacityTier tier){this(readOnly,revision,stored,items,tier,tier.capacity());}public View(boolean readOnly,int revision,long stored,List<Item> items){this(readOnly,revision,stored,items,ArchiveCapacityTier.K4,CAPACITY);}public View{items=List.copyOf(items);Objects.requireNonNull(tier);}}
   private final Map<UUID,Account> accounts=new LinkedHashMap<>();private CompoundTag preserved;
   public static BookArchiveData get(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(BookArchiveData::load,BookArchiveData::new,NAME);}
   public boolean ensure(UUID owner){if(preserved!=null||owner==null||owner.equals(ZERO))return false;if(accounts.containsKey(owner))return true;if(accounts.size()>=MAX_OWNERS)return false;accounts.put(owner,new Account());setDirty();return true;}
   public int revision(UUID owner){var a=accounts.get(owner);return a==null?0:a.revision;}
   public View view(UUID owner){var a=accounts.get(owner);try{var out=new ArrayList<Item>();long total=0;if(a!=null)for(var e:a.entries.values()){out.add(new Item(e.id,e.sample,e.amount));total+=e.amount;}return new View(preserved!=null||a!=null&&a.revision>=BookVaults.MAX_REVISION,a==null?0:a.revision,total,out,a==null?ArchiveCapacityTier.K4:a.tier,a==null?CAPACITY:a.capacity);}catch(RuntimeException|LinkageError unsafe){return new View(true,a==null?0:a.revision,0,List.of());}}
   private Account writable(UUID owner,int revision){var a=accounts.get(owner);return preserved==null&&a!=null&&a.revision==revision&&revision<BookVaults.MAX_REVISION?a:null;}
   private static CompoundTag identity(ItemStack stack){return stack.copyWithCount(1).save(new CompoundTag());}
   private static int bytes(CompoundTag tag){try{var out=new java.io.ByteArrayOutputStream();NbtIo.write(tag,new java.io.DataOutputStream(out));return out.size();}catch(java.io.IOException failure){throw new IllegalArgumentException("Archive metadata unavailable",failure);}}
   public enum DepositReason {
      READY(""), READ_ONLY("Storage is read-only. No items moved."), STALE("Storage changed. Refresh before depositing."),
      UNSUPPORTED("This item's data cannot be stored safely. No items moved."),
      ITEM_LIMIT("Item capacity is full. Add storage capacity or withdraw items."),
      VARIANT_LIMIT("Exact item variety is full. Expand storage or remove a complete variant."),
      METADATA_LIMIT("Item metadata budget is full. Remove a complete data-heavy variant.");
      private final String notice;DepositReason(String notice){this.notice=notice;}public String notice(){return notice;}
   }
   public record DepositPreview(int accepted,DepositReason reason){}
   private record DepositPlan(int accepted,DepositReason reason,Entry existing,CompoundTag key){}
   private DepositPlan blocked(DepositReason reason){return new DepositPlan(0,reason,null,null);}
   /** Server-side dry run. Does not create an account, spend a source stack, change entries or advance revision. */
   public DepositPreview previewDeposit(UUID owner,int revision,ItemStack source){var plan=prepareDeposit(owner,revision,source);return new DepositPreview(plan.accepted(),plan.reason());}
   private DepositPlan prepareDeposit(UUID owner,int revision,ItemStack source){
      if(preserved!=null)return blocked(DepositReason.READ_ONLY);
      var account=accounts.get(owner);if(account!=null&&account.revision>=BookVaults.MAX_REVISION)return blocked(DepositReason.READ_ONLY);
      var a=writable(owner,revision);if(a==null)return blocked(DepositReason.STALE);
      try{
         if(!BookVaults.storable(source))return blocked(DepositReason.UNSUPPORTED);
         var key=identity(source);int size=bytes(key);if(size>BookVaults.MAX_ITEM_BYTES)return blocked(DepositReason.UNSUPPORTED);
         Entry found=null;long stored=0;int metadata=0;
         for(var e:a.entries.values()){stored+=e.amount;var current=identity(e.sample);metadata+=bytes(current);if(current.equals(key))found=e;}
         int accepted=(int)Math.min((long)source.getCount(),a.capacity-stored);
         if(accepted<=0)return blocked(DepositReason.ITEM_LIMIT);
         if(found==null&&a.entries.size()>=ArchiveCapacityTier.variants(a.capacity))return blocked(DepositReason.VARIANT_LIMIT);
         if(found==null&&metadata+size>ArchiveCapacityTier.metadata(a.capacity))return blocked(DepositReason.METADATA_LIMIT);
         return new DepositPlan(accepted,accepted<source.getCount()?DepositReason.ITEM_LIMIT:DepositReason.READY,found,key);
      }catch(RuntimeException|LinkageError unsupported){return blocked(DepositReason.UNSUPPORTED);}
   }
   /** Returns an exact native remainder; stale requests and unsupported data leave the source intact. */
   public ItemStack deposit(UUID owner,int revision,ItemStack source){
      var a=writable(owner,revision);if(a==null)return source;
      try{
         var plan=prepareDeposit(owner,revision,source);int accepted=plan.accepted();if(accepted<=0)return source;
         var remainder=source.copy();remainder.shrink(accepted);Entry created=null;
         if(plan.existing()==null){created=new Entry(UUID.randomUUID(),source,accepted);if(!identity(created.sample).equals(plan.key()))return source;}
         if(writable(owner,revision)!=a)return source;
         if(created!=null)a.entries.put(created.id,created);else plan.existing().amount=Math.addExact(plan.existing().amount,accepted);
         a.revision++;setDirty();return remainder;
      }catch(RuntimeException|LinkageError unsupported){return source;}
   }
   /** All-or-nothing workstation deposit. The trusted grant consumes its prepared source only after all outputs fit. */
   public boolean depositBatchExact(UUID owner,int revision,List<ItemStack> stacks,java.util.function.BooleanSupplier grant){
      var a=writable(owner,revision);if(a==null||stacks==null||stacks.size()>128)return false;
      try{
         long stored=0;int metadata=0;var pending=new LinkedHashMap<UUID,Entry>();
         for(var e:a.entries.values()){stored+=e.amount;metadata+=bytes(identity(e.sample));var copied=new Entry(e.id,e.sample,e.amount);if(!identity(copied.sample).equals(identity(e.sample)))return false;pending.put(e.id,copied);}
         for(var stack:stacks){if(!BookVaults.storable(stack))return false;var key=identity(stack);int size=bytes(key);Entry found=null;for(var e:pending.values())if(identity(e.sample).equals(key)){found=e;break;}
            stored=Math.addExact(stored,stack.getCount());if(stored>a.capacity)return false;
            if(found==null){metadata+=size;if(pending.size()>=ArchiveCapacityTier.variants(a.capacity)||metadata>ArchiveCapacityTier.metadata(a.capacity))return false;var created=new Entry(UUID.randomUUID(),stack,stack.getCount());if(!identity(created.sample).equals(key))return false;pending.put(created.id,created);}else found.amount=Math.addExact(found.amount,stack.getCount());
         }
         if(writable(owner,revision)!=a||!grant.getAsBoolean())return false;
         a.entries.clear();a.entries.putAll(pending);a.revision++;setDirty();return true;
      }catch(RuntimeException|LinkageError bad){return false;}
   }
   /** Import and receipt commit together in this SavedData. The old payload remains a sealed recovery copy. */
   public boolean consolidate(UUID owner,BookVaults vaults){
      var source=vaults.legacySnapshot(owner);if(source.isEmpty()||!ensure(owner))return false;
      var snapshot=source.get();var original=writable(owner,revision(owner));if(original==null)return false;
      if(original.legacyVault!=null)return original.legacyVault.equals(snapshot.id())&&vaults.sealLegacy(owner,snapshot.id(),snapshot.revision());
      try{
         var staged=new BookArchiveData();var candidate=new Account();candidate.capacity=original.capacity;candidate.tier=original.tier;candidate.revision=original.revision;
         for(var e:original.entries.values()){var copied=new Entry(e.id,e.sample,e.amount);if(!identity(copied.sample).equals(identity(e.sample)))return false;candidate.entries.put(e.id,copied);}
         var items=snapshot.items();
         // Retain the former owned chest space once, rather than charging to recover existing items.
         if(!items.isEmpty()){candidate.capacity=Math.min(MAX_CAPACITY,Math.addExact(candidate.capacity,CAPACITY));for(var tier:ArchiveCapacityTier.values())if(tier.capacity()<=candidate.capacity&&tier.ordinal()>candidate.tier.ordinal())candidate.tier=tier;}
         staged.accounts.put(owner,candidate);
         if(!staged.depositBatchExact(owner,original.revision,items,()->true))return false;
         if(writable(owner,original.revision)!=original||!vaults.sealLegacy(owner,snapshot.id(),snapshot.revision()))return false;
         candidate.legacyVault=snapshot.id();accounts.put(owner,candidate);setDirty();return true;
      }catch(RuntimeException|LinkageError unsafe){return false;}
   }
   /** Always returns a legal native stack. Entry identity never comes from a client item sample. */
   public ItemStack withdraw(UUID owner,int revision,UUID entryId,int requested){
      return withdraw(owner,revision,entryId,requested,false);
   }
   /** Exact commit for a preplanned delivery. A short or unsupported extraction never debits stock. */
   public ItemStack withdrawExact(UUID owner,int revision,UUID entryId,int requested){return withdraw(owner,revision,entryId,requested,true);}
   public record Withdrawal(UUID entry,int amount){}
   /** Trusted server-only batch: validate and copy every output before debiting any entry. */
   public List<ItemStack> withdrawBatchExact(UUID owner,int revision,List<Withdrawal> requests){
      return withdrawBatchExact(owner,revision,requests,()->true);
   }
   /** Trusted unlock transaction: run our entitlement grant only after every debit is prepared. */
   public boolean consumeBatchExact(UUID owner,int revision,List<Withdrawal> requests,java.util.function.BooleanSupplier grant){
      return !withdrawBatchExact(owner,revision,requests,grant).isEmpty();
   }
   private List<ItemStack> withdrawBatchExact(UUID owner,int revision,List<Withdrawal> requests,java.util.function.BooleanSupplier grant){
      var a=writable(owner,revision);if(a==null||requests==null||requests.isEmpty()||requests.size()>9)return List.of();
      try{
         var totals=new LinkedHashMap<UUID,Integer>();var outputs=new ArrayList<ItemStack>();
         for(var request:requests){
            if(request==null||request.amount()<1||request.amount()>64)return List.of();
            var entry=a.entries.get(request.entry());if(entry==null||!BookVaults.storable(entry.sample)||request.amount()>entry.sample.getMaxStackSize())return List.of();
            totals.merge(entry.id,request.amount(),Math::addExact);
            if(totals.get(entry.id)>entry.amount)return List.of();
            var output=entry.sample.copyWithCount(request.amount());
            if(!BookVaults.storable(output)||!identity(output).equals(identity(entry.sample)))return List.of();
            outputs.add(output);
         }
         if(writable(owner,revision)!=a)return List.of();
         if(!grant.getAsBoolean())return List.of();
         for(var total:totals.entrySet()){var entry=a.entries.get(total.getKey());entry.amount-=total.getValue();if(entry.amount==0)a.entries.remove(entry.id);}
         a.revision++;setDirty();return List.copyOf(outputs);
      }catch(RuntimeException|LinkageError unsafe){return List.of();}
   }
   private ItemStack withdraw(UUID owner,int revision,UUID entryId,int requested,boolean exact){
      var a=writable(owner,revision);if(a==null||requested<1||requested>64)return ItemStack.EMPTY;var e=a.entries.get(entryId);if(e==null||!BookVaults.storable(e.sample))return ItemStack.EMPTY;try{
      int amount=(int)Math.min(e.amount,Math.min(requested,Math.min(64,e.sample.getMaxStackSize())));if(exact&&amount!=requested)return ItemStack.EMPTY;var result=e.sample.copyWithCount(amount);if(!BookVaults.storable(result)||!identity(result).equals(identity(e.sample))||writable(owner,revision)!=a)return ItemStack.EMPTY;
      e.amount-=amount;if(e.amount==0)a.entries.remove(entryId);a.revision++;setDirty();return result;}catch(RuntimeException|LinkageError unsafe){return ItemStack.EMPTY;}
   }
   /** Trusted server transaction step; no entry, identity or amount is rewritten by an upgrade. */
   public boolean upgrade(UUID owner,int revision,ArchiveCapacityTier target){var a=writable(owner,revision);if(a==null||target==null||target.ordinal()<=a.tier.ordinal())return false;a.tier=target;a.capacity=Math.max(a.capacity,target.capacity());a.revision++;setDirty();return true;}
   /** Additive repeatable purchase, revision-bound to prevent replay. */
   public boolean addCapacity(UUID owner,int revision,ArchiveCapacityTier pack){var a=writable(owner,revision);if(a==null||pack==null||a.capacity>MAX_CAPACITY-pack.capacity())return false;a.capacity+=pack.capacity();for(var tier:ArchiveCapacityTier.values())if(tier.capacity()<=a.capacity&&tier.ordinal()>a.tier.ordinal())a.tier=tier;a.revision++;setDirty();return true;}
   @Override public CompoundTag save(CompoundTag root){
      if(preserved!=null)return preserved.copy();root.putInt("Version",VERSION);var rows=new ListTag();
      for(var account:accounts.entrySet()){var row=new CompoundTag();row.putUUID("Owner",account.getKey());row.putInt("Revision",account.getValue().revision);row.putString("Tier",account.getValue().tier.id());row.putLong("Capacity",account.getValue().capacity);if(account.getValue().legacyVault!=null)row.putUUID("LegacyVault",account.getValue().legacyVault);var entries=new ListTag();for(var e:account.getValue().entries.values()){if(!BookVaults.storable(e.sample))throw new IllegalStateException("Archive provider data changed; retain previous save");var item=new CompoundTag();item.putUUID("Id",e.id);item.put("Sample",identity(e.sample));item.putLong("Amount",e.amount);entries.add(item);}row.put("Entries",entries);rows.add(row);}root.put("Owners",rows);return root;
   }
   public static BookArchiveData load(CompoundTag root){
      var data=new BookArchiveData();try{
         if(!root.getAllKeys().equals(Set.of("Version","Owners"))||!root.contains("Version",Tag.TAG_INT)||(root.getInt("Version")!=VERSION&&root.getInt("Version")!=4&&root.getInt("Version")!=3&&root.getInt("Version")!=2&&root.getInt("Version")!=1)||!(root.get("Owners") instanceof ListTag rows)||rows.size()>MAX_OWNERS||!rows.isEmpty()&&rows.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Archive schema");
         boolean legacy=root.getInt("Version")==1, additive=root.getInt("Version")>=3;
         for(var raw:rows){var row=(CompoundTag)raw;var keys=new HashSet<>(row.getAllKeys());boolean receipt=keys.remove("LegacyVault");if(receipt&&(root.getInt("Version")<5||!row.hasUUID("LegacyVault")||row.getUUID("LegacyVault").equals(ZERO)))throw new IllegalArgumentException("Migration receipt");if(!keys.equals(legacy?Set.of("Owner","Revision","Entries"):additive?Set.of("Owner","Revision","Entries","Tier","Capacity"):Set.of("Owner","Revision","Entries","Tier"))||!row.hasUUID("Owner")||row.getUUID("Owner").equals(ZERO)||data.accounts.containsKey(row.getUUID("Owner"))||!row.contains("Revision",Tag.TAG_INT)||row.getInt("Revision")<1||!(row.get("Entries") instanceof ListTag entries)||entries.size()>ArchiveCapacityTier.MAX_VARIANTS||!entries.isEmpty()&&entries.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Archive account");
            var account=new Account();if(receipt)account.legacyVault=row.getUUID("LegacyVault");if(!legacy){if(!row.contains("Tier",Tag.TAG_STRING))throw new IllegalArgumentException("Tier type");account.tier=ArchiveCapacityTier.fromId(row.getString("Tier"));}account.capacity=account.tier.capacity();if(additive){if(!row.contains("Capacity",Tag.TAG_LONG))throw new IllegalArgumentException("Capacity type");account.capacity=row.getLong("Capacity");if(account.capacity<account.tier.capacity()||account.capacity>MAX_CAPACITY||account.capacity%CAPACITY!=0)throw new IllegalArgumentException("Capacity bounds");}if(entries.size()>ArchiveCapacityTier.variants(account.capacity))throw new IllegalArgumentException("Tier variants");long stored=0;int metadata=0;var identities=new HashSet<CompoundTag>();
            for(var encoded:entries){var item=(CompoundTag)encoded;if(!item.getAllKeys().equals(Set.of("Id","Sample","Amount"))||!item.hasUUID("Id")||item.getUUID("Id").equals(ZERO)||account.entries.containsKey(item.getUUID("Id"))||!item.contains("Amount",Tag.TAG_LONG)||item.getLong("Amount")<1||item.getLong("Amount")>account.capacity||!item.contains("Sample",Tag.TAG_COMPOUND))throw new IllegalArgumentException("Archive entry");
               var sample=item.getCompound("Sample");if(!BookVaults.bounded(sample))throw new IllegalArgumentException("Archive sample bounds");int size=bytes(sample);if(size>BookVaults.MAX_ITEM_BYTES)throw new IllegalArgumentException("Archive sample byte budget");metadata+=size;if(metadata>ArchiveCapacityTier.metadata(account.capacity))throw new IllegalArgumentException("Archive metadata budget");var stack=ItemStack.of(sample.copy());if(stack.getCount()!=1||!BookVaults.storable(stack)||!identity(stack).equals(sample)||!identities.add(sample))throw new IllegalArgumentException("Archive provider round trip");
               stored=Math.addExact(stored,item.getLong("Amount"));if(stored>account.capacity)throw new IllegalArgumentException("Archive quantity budget");var entry=new Entry(item.getUUID("Id"),stack,item.getLong("Amount"));account.entries.put(entry.id,entry);
            }account.revision=row.getInt("Revision");data.accounts.put(row.getUUID("Owner"),account);
         }
         if(root.getInt("Version")!=VERSION)data.setDirty();
      }catch(RuntimeException|LinkageError invalid){data.accounts.clear();data.preserved=root.copy();}return data;
   }
}
