package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.util.LazyOptional;

/** Shared assertions compiled against both real Iron API families. */
public final class NativeSchoolDefinitionChecks {
    private NativeSchoolDefinitionChecks() {}
    public static void registeredSchoolsRemainExact(GameTestHelper h) {
        var registry=SchoolRegistry.REGISTRY.get();
        var before=java.util.Set.copyOf(registry.getKeys());
        var snapshot=NativeSchoolDefinitions.snapshot(h.getLevel().registryAccess());
        h.assertTrue(snapshot.rejected().isEmpty()&&snapshot.definitions().size()==before.size()&&before.size()>=9,
                "School metadata census omitted a native/addon registration");
        for(var definition:snapshot.definitions()) {
            var school=registry.getValue(definition.registeredId());
            h.assertTrue(school!=null&&school.getId().equals(definition.nativeId()),"School registry key/native alias changed");
            for(var attribute:java.util.List.of(definition.power(),definition.resistance())) if(attribute.isPresent())
                h.assertTrue(net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.containsKey(attribute.get()),
                        "Unregistered attribute was reported as present");
        }
        boolean immutable=false;try{snapshot.definitions().clear();}catch(UnsupportedOperationException expected){immutable=true;}
        h.assertTrue(immutable&&before.equals(registry.getKeys()),"School inspection exposed mutable evidence or changed registrations");
        h.succeed();
    }

    public static void nativeNamesAliasesAndUnavailableFieldsStayExplicit(GameTestHelper h) {
        var nativeId=new ResourceLocation("school_fixture","unrelated_to_attribute_names");
        var registeredId=new ResourceLocation("school_fixture","registry_alias");
        var focus=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                new ResourceLocation("minecraft","planks"));
        var damage=net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                new ResourceLocation("minecraft","magic"));
        SchoolType school=new SchoolType(nativeId,focus,net.minecraft.network.chat.Component.literal("Fixture"),
                LazyOptional.of(()->Attributes.ARMOR),LazyOptional.of(()->Attributes.MAX_HEALTH),LazyOptional.empty(),damage);
        var exact=NativeSchoolDefinitions.inspect(registeredId,school,h.getLevel().registryAccess());
        h.assertTrue(exact.registeredId().equals(registeredId)&&exact.nativeId().equals(nativeId)
                &&exact.power().orElseThrow().equals(new ResourceLocation("minecraft","generic.armor"))
                &&exact.resistance().orElseThrow().equals(new ResourceLocation("minecraft","generic.max_health"))
                &&exact.focus().orElseThrow().equals(focus.location())&&exact.damageType().orElseThrow().equals(damage.location())
                &&exact.unresolved().isEmpty(),"Native metadata was guessed from school names or aliases were collapsed");
        try {
            SchoolType.class.getDeclaredField("requiresLearning");
            h.assertTrue(exact.requiresLearning().equals(java.util.Optional.of(false))
                &&exact.allowLooting().equals(java.util.Optional.of(true)),"Exposed native flags changed");
        } catch(NoSuchFieldException historical) {
            h.assertTrue(exact.requiresLearning().isEmpty()&&exact.allowLooting().isEmpty(),"Historical unknown flags became invented permissions");
        }
        SchoolType broken=new SchoolType(nativeId,focus,net.minecraft.network.chat.Component.literal("Broken fixture"),
                LazyOptional.of(()->{throw new IllegalStateException("Unavailable fixture attribute");}),
                LazyOptional.of(()->Attributes.MAX_HEALTH),LazyOptional.empty(),damage);
        var partial=NativeSchoolDefinitions.inspect(registeredId,broken,h.getLevel().registryAccess());
        h.assertTrue(partial.power().isEmpty()&&partial.resistance().equals(exact.resistance())
                &&!partial.unresolved().isEmpty()&&partial.nativeId().equals(nativeId),"Unreadable attribute hid valid school metadata");
        boolean immutable=false;try{partial.unresolved().clear();}catch(UnsupportedOperationException expected){immutable=true;}
        h.assertTrue(immutable,"Unresolved metadata was mutable");
        h.succeed();
    }
}
