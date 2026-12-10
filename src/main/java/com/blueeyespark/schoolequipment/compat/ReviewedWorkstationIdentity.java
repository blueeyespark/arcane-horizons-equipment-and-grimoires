package com.blueeyespark.schoolequipment.compat;

import java.util.IdentityHashMap;

/** Bootstrap-safe: no Minecraft, Forge, mod lifecycle or registry references. */
public final class ReviewedWorkstationIdentity {
    private static final IdentityHashMap<Object,Boolean> DEFINITIONS=new IdentityHashMap<>();
    private ReviewedWorkstationIdentity(){}
    static synchronized void mark(Object definition){DEFINITIONS.put(definition,Boolean.TRUE);}
    /** -1 preserves the native structural comparison; reviewed definitions retain identity. */
    public static synchronized int comparison(Object first,Object second){
        return DEFINITIONS.containsKey(first)||DEFINITIONS.containsKey(second)?(first==second?1:0):-1;
    }
}
