package com.blueeyespark.schoolequipment.bridge.iron.upgrade;

import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog;
import com.mojang.serialization.Lifecycle;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.resources.*;

/** Disposable AH registry view. Native registry contents and reload ownership remain untouched. */
public final class UpgradeOrbTypeRegistry {
    public static final ResourceKey<Registry<UpgradeOrbType>> UPGRADE_ORB_REGISTRY_KEY=
        ResourceKey.createRegistryKey(new ResourceLocation("school_equipment_complements","native_orb_view"));
    private UpgradeOrbTypeRegistry(){}
    public static Optional<Registry<UpgradeOrbType>> registry(RegistryAccess access){
        Map<ResourceLocation,UpgradeOrbType> types=new TreeMap<>();
        if(NativeOrbCatalog.usesDatapackRegistry()){
            var nativeRegistry=NativeOrbCatalog.modernRegistry(access).orElse(null);
            if(nativeRegistry==null)return Optional.empty();
            nativeRegistry.holders().forEach(h->types.put(h.key().location(),UpgradeOrbType.of(h,access)));
        }else try{
            Class<?> api=Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType");
            Object raw=api.getField("UPGRADE_REGISTRY").get(null);
            if(!(raw instanceof Map<?,?> values))throw new IllegalArgumentException("Invalid native orb registry");
            for(var entry:values.entrySet())types.put((ResourceLocation)entry.getKey(),UpgradeOrbType.of(entry.getValue(),access));
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Native orb registry unavailable",e);}
        return Optional.of(view(types));
    }
    public static Registry<UpgradeOrbType> registryOrThrow(RegistryAccess access){return registry(access).orElseThrow(()->new IllegalArgumentException("Live native orb registry unavailable"));}
    public static Registry<UpgradeOrbType> view(Map<ResourceLocation,UpgradeOrbType> types){
        var registry=new MappedRegistry<UpgradeOrbType>(UPGRADE_ORB_REGISTRY_KEY,Lifecycle.stable(),false);
        types.forEach((id,type)->registry.register(ResourceKey.create(UPGRADE_ORB_REGISTRY_KEY,id),type,Lifecycle.stable()));
        return registry.freeze();
    }
}
