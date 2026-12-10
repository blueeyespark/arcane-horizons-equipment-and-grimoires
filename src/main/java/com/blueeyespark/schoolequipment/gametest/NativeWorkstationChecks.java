package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.SharedEnchantingWorkstation;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.*;

public final class NativeWorkstationChecks {
    private NativeWorkstationChecks(){}
    public static void originalForgeCallbackBothOrders(GameTestHelper h){
        try{
            Class<?> type=Class.forName("net.minecraftforge.registries.GameData$PointOfInterestTypeCallbacks");
            var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);Object callback=ctor.newInstance();
            var onAdd=type.getDeclaredMethod("onAdd",IForgeRegistryInternal.class,RegistryManager.class,int.class,ResourceKey.class,PoiType.class,PoiType.class);onAdd.setAccessible(true);
            for(boolean reverse:new boolean[]{false,true}){
                var states=Set.copyOf(Blocks.ENCHANTING_TABLE.getStateDefinition().getPossibleStates());
                h.assertTrue(new PoiType(states,1,1).equals(new PoiType(states,1,1)),"Unreviewed native record equality changed");
                var a=new PoiType(states,1,1);var b=new PoiType(states,1,1);
                var keys=new IdentityHashMap<PoiType,ResourceLocation>();
                keys.put(a,reverse?SharedEnchantingWorkstation.MAGE_POI:SharedEnchantingWorkstation.WIZARD_POI);
                keys.put(b,reverse?SharedEnchantingWorkstation.WIZARD_POI:SharedEnchantingWorkstation.MAGE_POI);
                var map=new HashMap<net.minecraft.world.level.block.state.BlockState,PoiType>();
                var owner=(IForgeRegistryInternal<PoiType>)Proxy.newProxyInstance(NativeWorkstationChecks.class.getClassLoader(),new Class<?>[]{IForgeRegistryInternal.class},(proxy,method,args)->switch(method.getName()){
                    case "getSlaveMap"->map;case "getKey"->keys.get(args[0]);default->throw new AssertionError("Unexpected native registry call "+method.getName());
                });
                onAdd.invoke(callback,owner,RegistryManager.ACTIVE,0,ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,keys.get(a)),a,null);
                onAdd.invoke(callback,owner,RegistryManager.ACTIVE,1,ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,keys.get(b)),b,null);
                h.assertTrue(map.size()==states.size()&&map.values().stream().allMatch(p->p==a),"Native canonical owner changed with duplicate provider");
                var changed=new PoiType(states,1,1);keys.put(changed,keys.get(b));
                onAdd.invoke(callback,owner,RegistryManager.ACTIVE,2,ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,keys.get(b)),changed,b);
                h.assertTrue(map.values().stream().allMatch(p->p==a),"Alias replacement erased canonical mapping");
                var unrelated=new PoiType(states,1,1);keys.put(unrelated,new ResourceLocation("unrelated_fixture","poi"));
                boolean rejected=false;
                try{onAdd.invoke(callback,owner,RegistryManager.ACTIVE,3,ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,keys.get(unrelated)),unrelated,null);}
                catch(InvocationTargetException expected){rejected=expected.getCause() instanceof IllegalStateException;}
                h.assertTrue(rejected,"Unrelated duplicate bypassed original Forge failure");
                h.assertTrue(!SharedEnchantingWorkstation.reviewedShape(new PoiType(states,2,1)),"Ticket mismatch became equivalent");
            }
            h.succeed();
        }catch(ReflectiveOperationException e){throw new AssertionError("Original native callback test failed",e);}
    }
    private static final class NativeWork extends WorkAtPoi {
        void execute(ServerLevel level,Villager villager){super.start(level,villager,level.getGameTime());}
    }
    public static void jobsTicketsRestockingAndRemoval(GameTestHelper h){
        var level=h.getLevel();var manager=level.getPoiManager();
        var canonical=PoiTypes.forState(Blocks.ENCHANTING_TABLE.defaultBlockState()).orElseThrow();
        var wizard=ForgeRegistries.POI_TYPES.getValue(SharedEnchantingWorkstation.WIZARD_POI);
        var mage=ForgeRegistries.POI_TYPES.getValue(SharedEnchantingWorkstation.MAGE_POI);
        boolean pair=wizard!=null&&mage!=null;h.assertTrue(wizard!=null||mage!=null,"No native provider POI registered");
        if(pair){
            h.assertTrue(wizard!=mage&&!wizard.equals(mage)&&!mage.equals(wizard)&&wizard.equals(wizard),"Reviewed definitions collapsed into one Forge value");
            var unreviewed=new PoiType(wizard.matchingStates(),1,1);
            h.assertTrue(!wizard.equals(unreviewed)&&!unreviewed.equals(wizard),"Reviewed identity equality is asymmetric");
            h.assertTrue(SharedEnchantingWorkstation.matches(wizard,mage),"Reviewed identities do not alias");
        }else h.assertTrue(canonical.value().equals(new PoiType(canonical.value().matchingStates(),1,1)),"Standalone provider record equality changed");
        var lectern=PoiTypes.forState(Blocks.LECTERN.defaultBlockState()).orElseThrow();
        h.assertTrue(!SharedEnchantingWorkstation.matches(canonical.value(),lectern.value()),"Vanilla workstation was widened");
        var ops=net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE,level.registryAccess());
        for(ResourceLocation alias:List.of(SharedEnchantingWorkstation.WIZARD_POI,SharedEnchantingWorkstation.MAGE_POI)){
            if(!ForgeRegistries.POI_TYPES.containsKey(alias))continue;
            var stored=new net.minecraft.nbt.CompoundTag();stored.putIntArray("pos",new int[]{0,0,0});stored.putString("type",alias.toString());stored.putInt("free_tickets",0);
            var record=PoiRecord.codec(()->{}).parse(ops,stored).getOrThrow(false,message->{throw new AssertionError(message);});
            h.assertTrue(record.getPoiType().value()==canonical.value()&&record.getFreeTickets()==0&&!record.hasSpace()&&record.isOccupied(),"Saved alias lost its occupied ticket during normalization");
        }
        Set<ResourceLocation> seen=new HashSet<>();
        for(int i=0;i<2;i++){
            BlockPos relative=new BlockPos(1+2*i,2,1),site=h.absolutePos(relative);
            h.setBlock(relative,Blocks.ENCHANTING_TABLE);manager.add(site,canonical);
            h.assertTrue(manager.take(p->p==canonical,(p,pos)->pos.equals(site),site,0).isPresent(),"Native ticket unavailable");
            h.assertTrue(manager.take(p->p==canonical,(p,pos)->pos.equals(site),site,0).isEmpty(),"Duplicate provider doubled native tickets");
            var villager=EntityType.VILLAGER.create(level);h.assertTrue(villager!=null,"Villager unavailable");
            UUID random=UUID.randomUUID();villager.setUUID(new UUID(random.getMostSignificantBits(),(random.getLeastSignificantBits()&~1L)|i));
            villager.setNoAi(true);villager.setPos(site.getX()+0.5,site.getY(),site.getZ()+0.5);level.addFreshEntity(villager);
            villager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE,GlobalPos.of(level.dimension(),site));
            villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
            h.assertTrue(AssignProfessionFromJobSite.create().tryStart(level,villager,level.getGameTime()),"Native job assignment did not run");
            var profession=villager.getVillagerData().getProfession();var key=ForgeRegistries.VILLAGER_PROFESSIONS.getKey(profession);seen.add(key);
            var expected=pair?(i==0?SharedEnchantingWorkstation.WIZARD:SharedEnchantingWorkstation.MAGE):(wizard!=null?SharedEnchantingWorkstation.WIZARD:SharedEnchantingWorkstation.MAGE);
            h.assertTrue(key.equals(expected),"Native findFirst starved one profession");
            h.assertTrue(profession.heldJobSite().test(canonical)&&profession.acquirableJobSite().test(canonical),"Assigned native job cannot retain its site");
            var offers=new MerchantOffers();var offer=new MerchantOffer(new ItemStack(Items.EMERALD),new ItemStack(Items.BOOK),1,1,0.05F);offers.add(offer);villager.setOffers(offers);offer.setToOutOfStock();
            new NativeWork().execute(level,villager);
            h.assertTrue(offer.getUses()==0&&!offer.isOutOfStock()&&villager.getBrain().hasMemoryValue(MemoryModuleType.LAST_WORKED_AT_POI),"Native work/restock path failed");
            villager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE,GlobalPos.of(level.dimension(),site));
            AssignProfessionFromJobSite.create().tryStart(level,villager,level.getGameTime());
            h.assertTrue(villager.getVillagerData().getProfession()==profession,"Existing profession changed");
            h.setBlock(relative,Blocks.AIR);manager.remove(site);
            ValidateNearbyPoi.create(profession.heldJobSite(),MemoryModuleType.JOB_SITE).tryStart(level,villager,level.getGameTime());
            h.assertTrue(!villager.getBrain().hasMemoryValue(MemoryModuleType.JOB_SITE),"Removed workstation kept its memory");
            villager.discard();
        }
        h.assertTrue(seen.size()==(pair?2:1),"Expected native professions must be reachable");h.succeed();
    }
}
