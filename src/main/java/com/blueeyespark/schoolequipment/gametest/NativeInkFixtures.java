package com.blueeyespark.schoolequipment.gametest;

import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.item.InkItem;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

/** Construct native items during registration; never unfreeze registries in a test. */
@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD)
public final class NativeInkFixtures {
    public static final AtomicInteger CALLS=new AtomicInteger();
    public static final Supplier<Fluid> FLUID=()->{CALLS.incrementAndGet();return Fluids.WATER;};
    public static InkItem extended,existing;
    public static boolean fluidApi,oldConstructorPresent;
    public static int callsAfterConstruction;
    public static Throwable failure;
    private NativeInkFixtures(){}
    @SubscribeEvent public static void register(RegisterEvent event){
        if(net.minecraftforge.fml.loading.FMLEnvironment.production||System.getProperty("forge.enabledGameTestNamespaces")==null)return;
        event.register(ForgeRegistries.Keys.ITEMS,helper->{
            try{
                var type=InkItem.class;
                try{type.getDeclaredField("fluid");fluidApi=true;}catch(NoSuchFieldException historical){fluidApi=false;}
                if(!fluidApi){
                    existing=(InkItem)type.getConstructor(SpellRarity.class).newInstance(SpellRarity.EPIC);
                    helper.register(new ResourceLocation("ah_native_fixture","ink_existing"),existing);
                    return;
                }
                extended=(InkItem)type.getConstructor(SpellRarity.class,Supplier.class,Item.Properties.class)
                    .newInstance(SpellRarity.EPIC,FLUID,new Item.Properties().stacksTo(7).fireResistant());
                helper.register(new ResourceLocation("ah_native_fixture","ink_extended"),extended);
                try{
                    var old=type.getConstructor(SpellRarity.class,Supplier.class);oldConstructorPresent=true;
                    existing=(InkItem)old.newInstance(SpellRarity.EPIC,FLUID);
                    helper.register(new ResourceLocation("ah_native_fixture","ink_existing"),existing);
                }catch(NoSuchMethodException modern){oldConstructorPresent=false;}
                callsAfterConstruction=CALLS.get();
            }catch(ReflectiveOperationException error){failure=error;}
        });
    }
}
