package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Short-lived, server-only addresses and exact snapshots. No item NBT or client inventory selection is trusted. */
public final class OwnedAppraisalCatalog {
    public static final int MAX_ROWS = 128, MAX_INVENTORY_SLOTS = 41, MAX_CURIO_SLOTS = 256,
            MAX_COUNT = 1_000_000, MAX_TEXT = 96, MAX_NOTICE = 192, TTL_TICKS = 200;
    public record Row(int index, ResourceLocation itemId, String name, String location, int count) {
        public Row {
            Objects.requireNonNull(itemId); Objects.requireNonNull(name); Objects.requireNonNull(location);
            if (index < 0 || index >= MAX_ROWS || itemId.getPath().isEmpty() || itemId.toString().length() > 192
                    || count < 1 || count > MAX_COUNT || name.isEmpty() || location.isEmpty()
                    || !name.equals(clean(name, MAX_TEXT)) || !location.equals(clean(location, MAX_TEXT)))
                throw new IllegalArgumentException("Invalid owned appraisal row");
        }
    }
    public record Snapshot(UUID token, List<Row> rows, String notice) {
        public Snapshot {
            Objects.requireNonNull(token); rows = List.copyOf(rows); Objects.requireNonNull(notice);
            if (rows.size() > MAX_ROWS || !notice.equals(clean(notice, MAX_NOTICE))) throw new IllegalArgumentException("Invalid owned appraisal snapshot");
            for (int i=0;i<rows.size();i++) if(rows.get(i).index()!=i) throw new IllegalArgumentException("Owned appraisal row order");
        }
    }
    private record Address(int inventory, String curio, int slot) {}
    private record Entry(Address address, ItemStack original) {}
    private record Ticket(UUID bookId, UUID token, long created, List<Entry> entries, List<Address> bookAddresses) {}
    private static final Map<Player, Ticket> TICKETS = new WeakHashMap<>();
    private OwnedAppraisalCatalog() {}

    public static String clean(String text, int maximum) {
        StringBuilder result = new StringBuilder();
        for(int i=0;i<text.length() && result.length()<maximum;i++) {
            char c=text.charAt(i);
            if(c=='\u00a7'){if(i+1<text.length())i++;continue;}
            if(Character.isISOControl(c) || Character.isSurrogate(c) || Character.getType(c)==Character.FORMAT)continue;
            result.append(c);
        }
        return result.toString().strip();
    }
    private static final class Scan {
        final List<Row> rows = new ArrayList<>(); final List<Entry> entries = new ArrayList<>();
        final List<Address> bookAddresses = new ArrayList<>();
        boolean ownsBook, omitted, failed, inventoryLimited, curiosLimited;
        final UUID bookId;
        Scan(UUID bookId) { this.bookId=bookId; }
        void add(ItemStack live, Address address, String location) {
            try {
                if(live==null || live.isEmpty()) return;
                ItemStack copy=live.copy();
                if(GrimoireLocator.isMaster(copy) && GrimoireData.bookId(copy).equals(bookId)) { ownsBook=true;bookAddresses.add(address); }
                if(rows.size()>=MAX_ROWS){omitted=true;return;}
                ResourceLocation id=BuiltInRegistries.ITEM.getKey(copy.getItem());
                int count=copy.getCount();
                if(id==null || id.getPath().isEmpty() || id.toString().length()>192 || count<1 || count>MAX_COUNT){failed=true;return;}
                String name;
                try { name=clean(copy.copy().getHoverName().getString(),MAX_TEXT); }
                catch(RuntimeException | LinkageError unsafeName){name=id.toString();failed=true;}
                name=clean(name,MAX_TEXT); if(name.isEmpty())name=clean(id.toString(),MAX_TEXT);
                Row row=new Row(rows.size(),id,name,clean(location,MAX_TEXT),count);
                rows.add(row);entries.add(new Entry(address,copy));
            } catch(RuntimeException | LinkageError unsafeStack) { failed=true; }
        }
    }
    public static Snapshot capture(Player player, UUID bookId, long now) {
        Objects.requireNonNull(player);Objects.requireNonNull(bookId);
        TICKETS.remove(player);UUID token=UUID.randomUUID();
        if(player.level().isClientSide || now<0)return new Snapshot(token,List.of(),"A current server-owned Master Grimoire is required.");
        Scan scan=new Scan(bookId);
        try {
            int size=player.getInventory().getContainerSize();scan.inventoryLimited=size>MAX_INVENTORY_SLOTS;
            for(int i=0;i<Math.min(MAX_INVENTORY_SLOTS,Math.max(0,size));i++) {
                try {scan.add(player.getInventory().getItem(i),new Address(i,null,-1),inventoryLocation(i));}
                catch(RuntimeException | LinkageError unsafeSlot){scan.failed=true;}
            }
        } catch(RuntimeException | LinkageError unsafeInventory){scan.failed=true;}
        try {
            var handler=CuriosApi.getCuriosInventory(player).resolve().orElse(null);
            if(handler!=null) {
                var curios=handler.getCurios();
                // Bound identifier sorting as well as physical slot reads. Oversized maps are not enumerated.
                if(curios.size()>MAX_CURIO_SLOTS) scan.curiosLimited=true;
                else {
                    List<String> keys=new ArrayList<>(curios.keySet());
                    if(keys.stream().anyMatch(Objects::isNull)){scan.failed=true;keys.removeIf(Objects::isNull);}
                    keys.sort(Comparator.naturalOrder());int seen=0;
                    for(String key:keys) {
                        if(seen>=MAX_CURIO_SLOTS){scan.curiosLimited=true;break;}
                        if(key.isEmpty() || key.length()>MAX_TEXT){scan.failed=true;continue;}
                        try {
                            var slots=curios.get(key).getStacks();int size=slots.getSlots();
                            if(size<0){scan.failed=true;continue;}
                            int remaining=MAX_CURIO_SLOTS-seen;if(size>remaining)scan.curiosLimited=true;
                            for(int i=0;i<Math.min(size,remaining);i++) {
                                seen++;
                                try {scan.add(slots.getStackInSlot(i),new Address(-1,key,i),"Curio "+key+" ["+(i+1)+"]");}
                                catch(RuntimeException | LinkageError unsafeSlot){scan.failed=true;}
                            }
                        } catch(RuntimeException | LinkageError unsafeCurio){scan.failed=true;}
                    }
                }
            }
        } catch(RuntimeException | LinkageError unsafeCurios){scan.failed=true;}
        if(!scan.ownsBook) return new Snapshot(token,List.of(),"That Master Grimoire is not owned within the bounded inventory and functional Curios scan. Nothing was changed.");
        TICKETS.put(player,new Ticket(bookId,token,now,List.copyOf(scan.entries),List.copyOf(scan.bookAddresses)));
        return new Snapshot(token,scan.rows,notice(scan.failed,scan.omitted,scan.inventoryLimited || scan.curiosLimited));
    }
    public static String notice(boolean failed,boolean omitted,boolean capped) {
        String text=failed?"Partial: provider entries unavailable. ":"";
        if(omitted)text+="Rows capped at 128. ";
        if(capped)text+="Scan cap: 41 inventory / 256 Curio slots. ";
        return clean(text+"Read-only inventory, armor, offhand, functional Curios; no cosmetics or nested storage.",MAX_NOTICE);
    }
    private static String inventoryLocation(int slot) {
        return slot<36?"Inventory slot "+(slot+1):slot<40?"Armor "+new String[]{"feet","legs","chest","head"}[slot-36]:"Offhand";
    }
    public static EquipmentPlanning.Report inspect(Player player, ItemStack book, UUID bookId, UUID token,
                                                    int index, int slotChoice, long now) {
        if(player==null || player.level().isClientSide || book==null || bookId==null || token==null)
            return EquipmentPlanning.unavailable("A current server-owned appraisal selection is required.");
        Ticket ticket=TICKETS.get(player);
        if(ticket==null || !ticket.token.equals(token) || !ticket.bookId.equals(bookId)
                || now<ticket.created || now-ticket.created>=TTL_TICKS || index<0 || index>=ticket.entries.size()
                || slotChoice < -1 || slotChoice>=EquipmentSlot.values().length)
            return EquipmentPlanning.unavailable("Owned item selection expired or changed. Refresh the owned-item list.");
        try {
            if(!GrimoireLocator.isMaster(book.copy()) || !GrimoireData.bookId(book.copy()).equals(bookId))
                return EquipmentPlanning.unavailable("The addressed Master Grimoire changed. Refresh the owned-item list.");
            boolean stillOwned=false;
            for(Address address:ticket.bookAddresses) {
                try {ItemStack owned=resolve(player,address);
                    if(GrimoireLocator.isMaster(owned) && GrimoireData.bookId(owned).equals(bookId) && ItemStack.matches(owned,book)) {stillOwned=true;break;}}
                catch(RuntimeException | LinkageError unsafeBookAddress) { /* Other captured owned book addresses can still resolve. */ }
            }
            if(!stillOwned)return EquipmentPlanning.unavailable("That Master Grimoire is no longer at its captured owned address. Refresh the owned-item list.");
            Entry entry=ticket.entries.get(index);ItemStack current=resolve(player,entry.address);
            if(current.isEmpty() || !ItemStack.matches(current,entry.original))
                return EquipmentPlanning.unavailable("That owned stack changed or moved. Refresh the owned-item list; no old snapshot was appraised.");
            String location=entry.address.inventory>=0?inventoryLocation(entry.address.inventory):"Curio "+entry.address.curio+" ["+(entry.address.slot+1)+"]";
            return EquipmentPlanning.inspectOwned(player,book,current.copy(),slotChoice,
                    "Current server "+clean(location,MAX_TEXT)+"; exact owned read-only copy. Refresh after moving gear.");
        } catch(RuntimeException | LinkageError unsafeProvider) {
            return EquipmentPlanning.unavailable("Owned item address or provider is unavailable. Refresh the owned-item list. Nothing was changed.");
        }
    }
    /** Server-only exact captured selection for reference plans. Never exposes provider NBT to the client. */
    public static Optional<ItemStack> selected(Player player,ItemStack book,UUID bookId,UUID token,int index,long now){
        try{
            var ticket=TICKETS.get(player);
            if(player==null||player.level().isClientSide||ticket==null||!ticket.bookId.equals(bookId)||!ticket.token.equals(token)||now<ticket.created||now-ticket.created>=TTL_TICKS||index<0||index>=ticket.entries.size()
                ||!GrimoireLocator.isMaster(book)||!GrimoireData.hasPersistentBookId(book)||!GrimoireData.bookId(book).equals(bookId))return Optional.empty();
            boolean owns=false;for(var address:ticket.bookAddresses){var live=resolve(player,address);if(GrimoireLocator.isMaster(live)&&GrimoireData.hasPersistentBookId(live)&&GrimoireData.bookId(live).equals(bookId)&&ItemStack.matches(live,book)){owns=true;break;}}
            if(!owns)return Optional.empty();var entry=ticket.entries.get(index);var current=resolve(player,entry.address);
            return current.isEmpty()||!ItemStack.matches(current,entry.original)?Optional.empty():Optional.of(current.copy());
        }catch(RuntimeException|LinkageError unavailable){return Optional.empty();}
    }
    private static ItemStack resolve(Player player, Address address) {
        if(address.inventory>=0) {
            int size=player.getInventory().getContainerSize();
            return address.inventory<size && address.inventory<MAX_INVENTORY_SLOTS?player.getInventory().getItem(address.inventory).copy():ItemStack.EMPTY;
        }
        var handler=CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if(handler==null)return ItemStack.EMPTY;
        var group=handler.getCurios().get(address.curio);if(group==null)return ItemStack.EMPTY;
        var slots=group.getStacks();
        return address.slot>=0 && address.slot<slots.getSlots() && address.slot<MAX_CURIO_SLOTS?slots.getStackInSlot(address.slot).copy():ItemStack.EMPTY;
    }
}
