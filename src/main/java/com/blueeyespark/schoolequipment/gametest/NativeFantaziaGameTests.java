package com.blueeyespark.schoolequipment.gametest;

import java.lang.reflect.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import com.blueeyespark.schoolequipment.compat.FantaziaParticleLists;
import com.blueeyespark.schoolequipment.compat.FantaziaClientAnimations;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;

/** Requires original providers in the explicitly selected isolated test namespace. */
@GameTestHolder("school_equipment_fantazia") @PrefixGameTestTemplate(false)
public final class NativeFantaziaGameTests {
    private static Class<?> chrono() throws ClassNotFoundException {return Class.forName("net.norevy.irons_chronomancy.time.TemporalModifierManager");}
    private static void borrowed(GameTestHelper h,LivingEntity entity)throws ReflectiveOperationException {
        boolean accepted=(boolean)chrono().getMethod("applyBorrowed",ServerLevel.class,LivingEntity.class,double.class,int.class,double.class,int.class).invoke(null,h.getLevel(),entity,2.0,200,0.5,200);
        h.assertTrue(accepted,"Native borrowed-time source was not accepted");
        h.assertTrue((double)chrono().getMethod("borrowedRegenerationFactor",LivingEntity.class).invoke(null,entity)==2.0,"Native temporal factor was not active");
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void check(GameTestHelper h,boolean boost,boolean cancel,boolean block,boolean instant,boolean halve){
        h.assertTrue(ModList.get().isLoaded("fantazia")&&ModList.get().isLoaded("irons_chronomancy"),"Original Fantazia and Chronomancy providers required");
        var entity=h.spawn(EntityType.COW,new BlockPos(1,2,1));entity.setNoAi(true);entity.setHealth(2.0F);
        int[] calls={0};float[] amount={-1};String[] source={null};Consumer<Event> listener=event->{
            if(!(event instanceof LivingEvent living)||living.getEntity()!=entity)return;
            try{
                calls[0]++;amount[0]=(float)event.getClass().getMethod("getAmount").invoke(event);
                Object nativeSource=event.getClass().getMethod("getSource").invoke(event);source[0]=(String)nativeSource.getClass().getMethod("id").invoke(nativeSource);
                if(halve)event.getClass().getMethod("setAmount",float.class).invoke(event,amount[0]*0.5F);
                if(cancel){h.assertTrue(event.isCancelable(),"Native heal event lost cancellation");event.setCanceled(true);}
            }catch(ReflectiveOperationException failure){throw new AssertionError("Original healing event changed",failure);}
        };
        try{
            var eventType=Class.forName("net.arkadiyhimself.fantazia.api.fantazicevents.VanillaEventsExtension$AdvancedHealEvent");
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,(Class)eventType,(Consumer)listener);
            if(boost)borrowed(h,entity);
            if(block){var doomed=ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("fantazia","doomed"));h.assertTrue(doomed!=null,"Native doomed effect missing");entity.addEffect(new MobEffectInstance(doomed,100,0));}
            (instant?MobEffects.HEAL:MobEffects.REGENERATION).applyEffectTick(entity,0);
            float expected=instant?4.0F:boost?2.0F:1.0F;
            h.assertTrue(calls[0]==1,"Expected exactly one original Fantazia transaction, observed "+calls[0]);
            h.assertTrue(amount[0]==expected,"Temporal amount/order mismatch: "+amount[0]+" != "+expected);
            h.assertTrue(source[0]!=null&&!source[0].isBlank(),"Original healing source lost");
            float health=2.0F+(cancel||block?0.0F:halve?expected*0.5F:expected);
            h.assertTrue(Math.abs(entity.getHealth()-health)<0.0001F,"Original healing/cancellation policy bypassed: "+entity.getHealth()+" != "+health);
            h.succeed();
        }catch(ReflectiveOperationException failure){throw new AssertionError("Original provider test failed",failure);}
        finally{
            MinecraftForge.EVENT_BUS.unregister(listener);
            try{chrono().getMethod("removeEntity",ServerLevel.class,Entity.class).invoke(null,h.getLevel(),entity);}catch(ReflectiveOperationException failure){throw new AssertionError("Native temporal cleanup failed",failure);}
            entity.discard();
        }
    }
    @GameTest(template="empty") public static void originalRegenerationTransaction(GameTestHelper h){check(h,false,false,false,false,false);}
    @GameTest(template="empty") public static void temporalAmountThenOriginalEventModification(GameTestHelper h){check(h,true,false,false,false,true);}
    @GameTest(template="empty") public static void nativeHealingCancellation(GameTestHelper h){check(h,true,true,false,false,false);}
    @GameTest(template="empty") public static void nativeDoomedPreventsHealing(GameTestHelper h){check(h,true,false,true,false,false);}
    @GameTest(template="empty") public static void nonRegenerationKeepsOriginalAmount(GameTestHelper h){check(h,true,false,false,true,false);}
    @GameTest(template="empty") public static void originalParticleRegistryIdentities(GameTestHelper h){
        String[][] groups={{"BloodParticle.BLOOD","blood", "5"},{"SoulParticle.DOOMED_SOULS","doomed_soul","3"},{"BarrierParticle.PIECES","barrier_piece","5"},{"BarrierParticle.PIECES_FURY","barrier_piece","5"}};
        for(var group:groups){
            Object nativeList=FantaziaParticleLists.get(group[0]);
            h.assertTrue(nativeList==FantaziaParticleLists.get(group[0]),"Native list identity changed between registry and consumer");
            h.assertTrue(nativeList.getClass().getName().equals("net.arkadiyhimself.fantazia.util.library.RandomList"),"Native list implementation replaced");
            var values=(java.util.List<?>)nativeList;h.assertTrue(values.size()==Integer.parseInt(group[2]),"Native particle list count changed: "+group[0]);
            for(Object value:values){var type=(net.minecraft.core.particles.ParticleType<?>)value;var key=ForgeRegistries.PARTICLE_TYPES.getKey(type);h.assertTrue(key!=null&&key.getNamespace().equals("fantazia")&&key.getPath().startsWith(group[1]),"Native particle registry identity lost");}
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void serverHatchetWindupAndRelease(GameTestHelper h){
        var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("fantazia","wooden_hatchet"));
        h.assertTrue(item!=null&&item.getClass().getName().endsWith(".HatchetItem"),"Original registered hatchet missing");
        var actor=h.makeMockPlayer();actor.getAbilities().instabuild=false;actor.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
        var stack=actor.getMainHandItem();
        item.onUseTick(h.getLevel(),actor,stack,72000);item.onUseTick(h.getLevel(),actor,stack,71986);
        item.releaseUsing(stack,h.getLevel(),actor,72000);
        h.assertTrue(stack.getCount()==1&&stack.getDamageValue()==0,"Zero-charge native release consumed or damaged the hatchet");
        h.succeed();
    }
    @GameTest(template="empty") public static void clientBoundaryAndUnknownParticleList(GameTestHelper h){
        h.assertTrue(!FantaziaClientAnimations.isLocalPlayer(h.makeMockPlayer()),"Server player became a local client player");
        boolean rejected=false;try{FantaziaParticleLists.get("Unreviewed.LIST");}catch(IllegalArgumentException expected){rejected=true;}
        h.assertTrue(rejected,"Unknown particle contract silently accepted");h.succeed();
    }
}
