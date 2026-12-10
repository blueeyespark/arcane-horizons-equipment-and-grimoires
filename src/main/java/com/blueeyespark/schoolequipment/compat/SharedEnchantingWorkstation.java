package com.blueeyespark.schoolequipment.compat;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistryInternal;

/** Compatibility for two reviewed providers of the same native workstation, never arbitrary POIs. */
public final class SharedEnchantingWorkstation {
    public static final ResourceLocation WIZARD_POI=new ResourceLocation("mundomagis","wizard_poi");
    public static final ResourceLocation MAGE_POI=new ResourceLocation("more_magic","mage");
    public static final ResourceLocation WIZARD=new ResourceLocation("mundomagis","wizard");
    public static final ResourceLocation MAGE=new ResourceLocation("more_magic","mage");
    private static final ResourceLocation STATE_MAP=new ResourceLocation("minecraft","blockstatetopointofinteresttype");
    private SharedEnchantingWorkstation(){}

    private static boolean reviewedKey(ResourceLocation key){return WIZARD_POI.equals(key)||MAGE_POI.equals(key);}
    public static boolean reviewedShape(PoiType type){
        return type!=null&&type.maxTickets()==1&&type.validRange()==1
            &&type.matchingStates().equals(Set.copyOf(Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates()));
    }
    public static PoiType reviewedDefinition(PoiType type,String key){
        boolean mundo=net.minecraftforge.fml.ModList.get().isLoaded("mundomagis"),more=net.minecraftforge.fml.ModList.get().isLoaded("more_magic");
        boolean fixture=!mundo&&!more&&!net.minecraftforge.fml.loading.FMLEnvironment.production&&System.getProperty("forge.enabledGameTestNamespaces")!=null;
        if((mundo&&more||fixture)&&(WIZARD_POI.toString().equals(key)||MAGE_POI.toString().equals(key))&&reviewedShape(type))
            ReviewedWorkstationIdentity.mark(type);
        return type;
    }
    /** Preserve saved free-ticket counts while resolving either reviewed alias to the current owner. */
    public static Holder<PoiType> normalizeStoredHolder(Holder<PoiType> stored){
        if(!reviewedShape(stored.value())||!stored.unwrapKey().map(k->reviewedKey(k.location())).orElse(false))return stored;
        var current=net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(Blocks.ENCHANTING_TABLE.defaultBlockState());
        return current.filter(h->reviewedShape(h.value())&&h.unwrapKey().map(k->reviewedKey(k.location())).orElse(false)).orElse(stored);
    }

    /** Called before Forge's duplicate callback mutates its map. Preserve the first, single-ticket owner. */
    public static boolean retainCanonical(IForgeRegistryInternal<PoiType> owner,ResourceKey<PoiType> key,PoiType incoming,PoiType replaced){
        if(!reviewedKey(key.location())||!reviewedShape(incoming))return false;
        Map<BlockState,PoiType> map=owner.getSlaveMap(STATE_MAP,Map.class);
        if(map==null)return false;
        PoiType canonical=null;
        for(BlockState state:incoming.matchingStates()){
            PoiType existing=map.get(state);
            if(existing==null||existing==incoming||existing==replaced)return false;
            if(canonical==null)canonical=existing;
            else if(canonical!=existing)return false;
        }
        ResourceLocation other=owner.getKey(canonical);
        return reviewedKey(other)&&!key.location().equals(other)&&reviewedShape(canonical)
            &&(replaced==null||reviewedShape(replaced));
    }

    /** More Magic must still register its own definition and initialize its own holder. */
    public static boolean shouldSkipMoreRegistration(Optional<Holder<PoiType>> existing,String name,Block block){
        if(existing.isEmpty())return false;
        Holder<PoiType> holder=existing.get();
        return !("mage".equals(name)&&block==Blocks.ENCHANTING_TABLE&&reviewedShape(holder.value())
            &&holder.unwrapKey().map(k->WIZARD_POI.equals(k.location())).orElse(false));
    }

    /** Preserve original identity semantics except for the exact reviewed equivalent pair. */
    public static boolean matches(Object actual,Object expected){
        if(actual==expected)return true;
        if(!(actual instanceof PoiType aType)||!(expected instanceof PoiType bType)
            ||!reviewedShape(aType)||!reviewedShape(bType))return false;
        ResourceLocation a=ForgeRegistries.POI_TYPES.getKey(aType),b=ForgeRegistries.POI_TYPES.getKey(bType);
        return reviewedKey(a)&&reviewedKey(b)&&!a.equals(b);
    }

    /** Native findFirst otherwise starves the second profession. Only choose for new, reviewed jobs. */
    public static VillagerProfession chooseNewProfession(VillagerProfession selected,Villager villager){
        if(villager.getVillagerData().getProfession()!=VillagerProfession.NONE)return selected;
        ResourceLocation key=ForgeRegistries.VILLAGER_PROFESSIONS.getKey(selected);
        if(!WIZARD.equals(key)&&!MAGE.equals(key))return selected;
        if(!(villager.level() instanceof ServerLevel level))return selected;
        Optional<GlobalPos> site=villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if(site.isEmpty()||site.get().dimension()!=level.dimension())return selected;
        Optional<Holder<PoiType>> actual=level.getPoiManager().getType(site.get().pos());
        if(actual.isEmpty()||!reviewedShape(actual.get().value()))return selected;
        ResourceLocation poi=actual.get().unwrapKey().map(k->k.location()).orElse(null);
        if(!reviewedKey(poi))return selected;
        VillagerProfession wizard=ForgeRegistries.VILLAGER_PROFESSIONS.getValue(WIZARD);
        VillagerProfession mage=ForgeRegistries.VILLAGER_PROFESSIONS.getValue(MAGE);
        if(wizard==null||mage==null||!WIZARD.equals(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(wizard))
            ||!MAGE.equals(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(mage))
            ||!wizard.heldJobSite().test(actual.get())||!mage.heldJobSite().test(actual.get())
            ||!wizard.acquirableJobSite().test(actual.get())||!mage.acquirableJobSite().test(actual.get()))return selected;
        return (villager.getUUID().getLeastSignificantBits()&1L)==0?wizard:mage;
    }
}
