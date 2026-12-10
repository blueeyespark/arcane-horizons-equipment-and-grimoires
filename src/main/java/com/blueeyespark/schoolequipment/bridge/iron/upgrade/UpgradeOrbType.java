package com.blueeyespark.schoolequipment.bridge.iron.upgrade;

import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** AH-owned view of a real native orb. This does not replace an Iron class or register content. */
public final class UpgradeOrbType {
    private final Object key, value;
    private final RegistryAccess access;
    private static Class<?> api() throws ClassNotFoundException {
        return Class.forName("io.redspace.ironsspellbooks.item.armor."+
            (NativeOrbCatalog.usesDatapackRegistry()?"UpgradeOrbType":"UpgradeType"));
    }
    private UpgradeOrbType(Object key, RegistryAccess access) {
        this.key=key;this.access=access;
        this.value=key instanceof Holder<?> holder ? holder.value() : key;
        try { if(!api().isInstance(value))throw new IllegalArgumentException("Native orb type required"); }
        catch(ReflectiveOperationException e){throw new IllegalStateException("Native orb API unavailable",e);}
    }
    public static UpgradeOrbType of(Object raw) {
        if(raw instanceof UpgradeOrbType own)return own;
        if(raw instanceof Holder<?> h && h.value() instanceof UpgradeOrbType own)return own;
        return new UpgradeOrbType(raw,null);
    }
    public static UpgradeOrbType of(Object raw,RegistryAccess access) {return new UpgradeOrbType(raw,access);}
    public Object nativeKey(){return key;}
    public Object nativeValue(){return value;}
    public RegistryAccess access(){return access;}
    private Object call(String modern,String old) {
        try { Method method=api().getMethod(NativeOrbCatalog.usesDatapackRegistry()?modern:old);return method.invoke(value); }
        catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot inspect native orb",e);}
    }
    public Holder<Attribute> attribute() {
        Object raw=call("attribute","getAttribute");
        if(raw instanceof Holder<?> h)raw=h.value();
        if(!(raw instanceof Attribute a))throw new IllegalArgumentException("Native orb attribute unavailable");
        return Holder.direct(a);
    }
    public double amount(){Object raw=call("amount","getAmountPerUpgrade");
        if(!(raw instanceof Number n)||!Double.isFinite(n.doubleValue()))throw new IllegalArgumentException("Invalid native orb amount");
        return n.doubleValue();}
    public AttributeModifier.Operation operation(){return (AttributeModifier.Operation)call("operation","getOperation");}
    public Optional<ItemStack> containerItem(){
        Object raw=call("containerItem","getContainerItem");
        if(!(raw instanceof Optional<?> optional))throw new IllegalArgumentException("Invalid native reagent");
        return optional.map(v->v instanceof ItemStack s?s.copy():v instanceof Item i?i.getDefaultInstance().copy():ItemStack.EMPTY)
            .filter(s->!s.isEmpty());
    }
    public Optional<ResourceLocation> id(){
        if(key instanceof Holder<?> h)return h.unwrapKey().map(k->k.location());
        if(NativeOrbCatalog.usesDatapackRegistry())return Optional.empty();
        return Optional.of((ResourceLocation)call("","getId"));
    }
}
