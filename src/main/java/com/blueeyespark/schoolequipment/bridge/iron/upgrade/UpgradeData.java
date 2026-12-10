package com.blueeyespark.schoolequipment.bridge.iron.upgrade;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Detached AH investment model. Writes use the real native writer on a disposable copy. */
public final class UpgradeData implements NativeUpgradeView {
    public static final UpgradeData NONE=new UpgradeData(Map.of(),"");
    private final Map<Holder<UpgradeOrbType>,Integer> upgrades;
    private final String slot;
    public UpgradeData(Map<Holder<UpgradeOrbType>,Integer> upgrades,String slot){this.upgrades=Map.copyOf(upgrades);this.slot=Objects.requireNonNull(slot);}
    private static Class<?> api() throws ClassNotFoundException{return Class.forName("io.redspace.ironsspellbooks."+
        (NativeOrbCatalog.usesDatapackRegistry()?"api.item.":"capabilities.magic.")+"UpgradeData");}
    public static boolean hasUpgradeData(ItemStack stack){var tag=stack.getTag();return tag!=null&&(tag.contains("ISBUpgrades")||tag.contains("irons_spellbooks:upgrade_data"));}
    public static UpgradeData read(ItemStack stack,RegistryAccess access){return wrap(NativeUpgradeState.read(stack,access).nativeData(),access);}
    public static UpgradeData wrap(Object data){return wrap(data,null);}
    public static UpgradeData wrap(Object data,RegistryAccess access){
        if(data instanceof UpgradeData own)return own;
        try{
            if(!api().isInstance(data))throw new IllegalArgumentException("Native upgrade data required");
            Object raw=api().getMethod(NativeOrbCatalog.usesDatapackRegistry()?"upgrades":"getUpgrades").invoke(data);
            if(!(raw instanceof Map<?,?> map)||map.size()>NativeUpgradeEntries.MAX_DEFINITIONS)throw new IllegalArgumentException("Invalid native upgrade map");
            Map<ResourceLocation,UpgradeOrbType> definitions=new TreeMap<>();
            Map<UpgradeOrbType,Integer> counts=new LinkedHashMap<>();
            for(var entry:map.entrySet()){
                if(!(entry.getValue() instanceof Integer count)||count<0)throw new IllegalArgumentException("Invalid native upgrade count");
                var type=UpgradeOrbType.of(entry.getKey(),access);type.id().ifPresent(id->{if(definitions.putIfAbsent(id,type)!=null)throw new IllegalArgumentException("Duplicate native orb ID");});
                counts.put(type,count);
            }
            var view=UpgradeOrbTypeRegistry.view(definitions);Map<Holder<UpgradeOrbType>,Integer> owned=new LinkedHashMap<>();
            counts.forEach((type,count)->owned.put(type.id().map(id->(Holder<UpgradeOrbType>)view.getHolder(net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,id)).orElseThrow()).orElseGet(()->Holder.direct(type)),count));
            return new UpgradeData(owned,(String)api().getMethod("getUpgradedSlot").invoke(data));
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Native upgrade data unavailable",e);}
    }
    public Map<Holder<UpgradeOrbType>,Integer> upgrades(){return upgrades;}
    public String getUpgradedSlot(){return slot;}
    public int getTotalUpgrades(){long total=0;for(int value:upgrades.values())total+=value;return (int)Math.min(Integer.MAX_VALUE,total);}
    @Override public Object nativeUpgradeData(){
        Map<Object,Integer> nativeCounts=new LinkedHashMap<>();
        upgrades.forEach((holder,count)->nativeCounts.put(holder.value().nativeKey(),count));
        return NativeUpgradeFactory.create(nativeCounts,slot);
    }
    public UpgradeData addUpgrade(ItemStack original,Holder<UpgradeOrbType> holder,String equipmentSlot){
        var type=holder.value();var access=type.access();var id=type.id().orElseThrow(()->new IllegalArgumentException("Unregistered native orb"));
        CompoundTag before=original.save(new CompoundTag());ItemStack staged=original.copy();
        var state=NativeUpgradeState.read(staged,access);
        Map<ResourceLocation,Integer> expected=new TreeMap<>(state.counts());
        Map<ResourceLocation,Integer> own=new TreeMap<>();upgrades.forEach((h,n)->own.put(h.value().id().orElseThrow(),n));
        own.values().removeIf(n->n==0);
        if(!own.equals(state.counts()))throw new IllegalStateException("Native investment changed before application");
        if(!NativeOrbCatalog.ids(access).contains(id))throw new IllegalArgumentException("Live native orb unavailable");
        expected.put(id,Math.addExact(expected.getOrDefault(id,0),1));
        try{
            Class<?> typeApi=NativeOrbCatalog.usesDatapackRegistry()?Holder.class:Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType");
            api().getMethod("addUpgrade",ItemStack.class,typeApi,String.class).invoke(state.nativeData(),staged,type.nativeKey(),equipmentSlot);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Native orb application failed",e);}
        var after=NativeUpgradeState.read(staged,access);
        if(!after.counts().equals(expected)||!after.slot().equals(equipmentSlot))throw new IllegalStateException("Native writer did not preserve exact investment");
        if(!before.equals(original.save(new CompoundTag())))throw new IllegalStateException("Upgrade target changed during application");
        original.setTag(staged.getTag()==null?null:staged.getTag().copy());
        return wrap(after.nativeData(),access);
    }
}
