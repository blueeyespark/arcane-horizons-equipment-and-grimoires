package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.registries.RegistryObject;

/** Preserve Familiars' real sound registry values across its move into FamiliarsLib. */
public final class BardFamiliarsRegistryBridge {
    private static volatile Field soundResource;
    private static volatile Field soundPower;

    private BardFamiliarsRegistryBridge() {}

    public static ResourceLocation soundResource() {
        Field field = soundResource;
        if (field == null) {
            field = VersionedRegistryField.resolve(BardFamiliarsRegistryBridge.class.getClassLoader(),
                "SOUND_RESOURCE", ResourceLocation.class,
                "net.alshanex.alshanex_familiars.registry.AFSchoolRegistry",
                "net.alshanex.familiarslib.registry.FSchoolRegistry");
            soundResource = field;
        }
        return (ResourceLocation) read(field);
    }

    @SuppressWarnings("unchecked")
    public static RegistryObject<Attribute> soundPower() {
        Field field = soundPower;
        if (field == null) {
            field = VersionedRegistryField.resolve(BardFamiliarsRegistryBridge.class.getClassLoader(),
                "SOUND_SPELL_POWER", RegistryObject.class,
                "net.alshanex.alshanex_familiars.registry.AttributeRegistry",
                "net.alshanex.familiarslib.registry.AttributeRegistry");
            soundPower = field;
        }
        return (RegistryObject<Attribute>) read(field);
    }

    private static Object read(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read native Familiars registry " + field, failure);
        }
    }
}
