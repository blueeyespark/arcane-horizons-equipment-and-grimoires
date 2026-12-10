package com.blueeyespark.schoolequipment.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Native particle-type collections without loading a client particle superclass on servers. */
public final class FantaziaParticleLists {
    private static final String PREFIX="net.arkadiyhimself.fantazia.particless.";
    private static final Set<String> KEYS=Set.of("BloodParticle.BLOOD","SoulParticle.DOOMED_SOULS","BarrierParticle.PIECES","BarrierParticle.PIECES_FURY");
    private static final Map<String,Object> SERVER_LISTS=new HashMap<>();
    private FantaziaParticleLists() {}

    public static synchronized Object get(String key) {
        if(!KEYS.contains(key))throw new IllegalArgumentException("Unreviewed Fantazia particle list: "+key);
        try {
            if(FMLEnvironment.dist==Dist.CLIENT) {
                int split=key.indexOf('.');
                return Class.forName(PREFIX+key.substring(0,split)).getField(key.substring(split+1)).get(null);
            }
            Object list=SERVER_LISTS.get(key);
            if(list==null) {
                list=Class.forName("net.arkadiyhimself.fantazia.util.library.RandomList").getMethod("emptyRandomList").invoke(null);
                SERVER_LISTS.put(key,list);
            }
            return list;
        } catch(ReflectiveOperationException failure) {
            throw new IllegalStateException("Native Fantazia particle list unavailable: "+key,failure);
        }
    }
}
