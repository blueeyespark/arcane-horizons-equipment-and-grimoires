package com.blueeyespark.schoolequipment.bridge.iron;
import java.util.Map;
/** Construct real modern native data at the version-specific boundary. */
public final class NativeUpgradeFactory {
    private NativeUpgradeFactory(){}
    @SuppressWarnings({"unchecked","rawtypes"})
    public static Object create(Map<Object,Integer> counts,String slot){
        return new io.redspace.ironsspellbooks.api.item.UpgradeData((Map)counts,slot);
    }
}
