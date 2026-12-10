package com.blueeyespark.schoolequipment.bridge.iron;
import java.util.Map;
import io.redspace.ironsspellbooks.item.armor.UpgradeType;
/** Historical Iron exposes its data constructor to subclasses, not reflection. */
public final class NativeUpgradeFactory extends io.redspace.ironsspellbooks.capabilities.magic.UpgradeData {
    private NativeUpgradeFactory(Map<UpgradeType,Integer> counts,String slot){super(counts,slot);}
    @SuppressWarnings({"unchecked","rawtypes"})
    public static Object create(Map<Object,Integer> counts,String slot){return new NativeUpgradeFactory((Map)counts,slot);}
}
