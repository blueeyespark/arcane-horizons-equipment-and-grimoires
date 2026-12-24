package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;

/** Keep Monster Spellbooks' entries and wave data in Forge's shared raid enum. */
public final class MonsterRaidCompatibility {
    private MonsterRaidCompatibility() { }
    private record Entry(String name, EntityType<? extends Raider> entity, int[] waves, Field destination) { }
    @SuppressWarnings("unchecked")
    public static synchronized void register() {
        try {
            ClassLoader loader = MonsterRaidCompatibility.class.getClassLoader();
            Class<?> data = Class.forName("net.redreaper.monsterspellbooks.utils.ModCustomRaidMember", true, loader);
            Class<?> entities = Class.forName("net.redreaper.monsterspellbooks.init.ModEntities", true, loader);
            var entries = new ArrayList<Entry>();
            int present = 0;
            for (String key : new String[]{"ENCHANTER", "ICEOLOGER", "FIREOLOGER"}) {
                Field destination = data.getField(key);
                if (!Modifier.isStatic(destination.getModifiers()) || Modifier.isFinal(destination.getModifiers())
                        || destination.getType() != Raid.RaiderType.class) throw new IllegalStateException("Unsupported raid destination " + key);
                if (destination.get(null) != null) present++;
                Object entity = ((Supplier<?>) entities.getField("ILLAGER_" + key).get(null)).get();
                Object waves = data.getField(key + "_COUNT_IN_WAVES").get(null);
                Object name = data.getField(key + "_INTERNAL_NAME").get(null);
                if (!(entity instanceof EntityType<?>) || !(waves instanceof int[] counts) || counts.length == 0
                        || !(name instanceof String text) || text.isBlank()) throw new IllegalStateException("Unsupported raid data " + key);
                entries.add(new Entry(text, (EntityType<? extends Raider>) entity, counts, destination));
            }
            if (present == entries.size()) return;
            if (present != 0) throw new IllegalStateException("Partially registered Monster Spellbooks raid entries");
            for (Entry entry : entries) {
                Raid.RaiderType type = Raid.RaiderType.create(entry.name(), entry.entity(), entry.waves());
                entry.destination().set(null, type);
                System.out.println("AH_MONSTER_RAID_REGISTRATION " + entry.name() + " ordinal=" + type.ordinal());
            }
        } catch (ReflectiveOperationException | ClassCastException exception) {
            throw new IllegalStateException("Unsupported Monster Spellbooks raid registration layout", exception);
        }
    }
}
