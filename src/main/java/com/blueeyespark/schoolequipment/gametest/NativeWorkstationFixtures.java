package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.SharedEnchantingWorkstation;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

/** Test-only definitions under the reviewed IDs; never registered in a production game. */
@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD)
public final class NativeWorkstationFixtures {
    public static PoiType wizard,mage;
    private NativeWorkstationFixtures(){}
    @SubscribeEvent public static void register(RegisterEvent event){
        if(net.minecraftforge.fml.loading.FMLEnvironment.production||System.getProperty("forge.enabledGameTestNamespaces")==null)return;
        // Real-provider trials must use their actual definitions, never replace them with fixtures.
        if(ModList.get().isLoaded("mundomagis")||ModList.get().isLoaded("more_magic"))return;
        event.register(ForgeRegistries.Keys.POI_TYPES,h->{
            wizard=SharedEnchantingWorkstation.reviewedDefinition(new PoiType(Set.copyOf(Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates()),1,1),SharedEnchantingWorkstation.WIZARD_POI.toString());
            mage=SharedEnchantingWorkstation.reviewedDefinition(new PoiType(wizard.matchingStates(),1,1),SharedEnchantingWorkstation.MAGE_POI.toString());
            h.register(SharedEnchantingWorkstation.WIZARD_POI,wizard);
            h.register(SharedEnchantingWorkstation.MAGE_POI,mage);
        });
        event.register(ForgeRegistries.Keys.VILLAGER_PROFESSIONS,h->{
            h.register(SharedEnchantingWorkstation.WIZARD,new VillagerProfession("wizard",p->SharedEnchantingWorkstation.matches(p.value(),wizard),p->SharedEnchantingWorkstation.matches(p.value(),wizard),ImmutableSet.of(),ImmutableSet.of(),SoundEvents.ENCHANTMENT_TABLE_USE));
            h.register(SharedEnchantingWorkstation.MAGE,new VillagerProfession("more_magic.mage",p->SharedEnchantingWorkstation.matches(p.value(),mage),p->SharedEnchantingWorkstation.matches(p.value(),mage),ImmutableSet.of(),ImmutableSet.of(),SoundEvents.ENCHANTMENT_TABLE_USE));
        });
    }
}
