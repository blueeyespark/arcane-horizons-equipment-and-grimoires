package com.blueeyespark.schoolequipment.gametest;

import com.cappleapple.temponottime.data.PlayerCooldownData;
import com.cappleapple.temponottime.data.PlayerCooldownDataProvider;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Executes the original, runtime-transformed Tempo handler on the observed removed-player case. */
@GameTestHolder("school_equipment_tempo")
@PrefixGameTestTemplate(false)
public final class TempoNativeLifecycleGameTests {
    private static final class NativeManagerLoader extends ClassLoader {
        NativeManagerLoader() { super(TempoNativeLifecycleGameTests.class.getClassLoader()); }
        Class<?> define(byte[] bytes) { return defineClass(null, bytes, 0, bytes.length); }
    }
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void removed_player_skips_native_invalidated_capability(GameTestHelper helper) throws Exception {
        // ForgeGradle remaps the provider in userdev, so its class hash must NOT pass the production gate.
        // Execute the original production class transformed by the same validated coremod script instead.
        // Only this manager is child-loaded; native Forge capabilities/data remain in the real server.
        var bytes = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(System.getProperty("arcanehorizons.fixture.tempoClass")));
        var nativeManager = new NativeManagerLoader().define(bytes);
        var manager = nativeManager.getField("INSTANCE").get(null);
        var getData = nativeManager.getMethod("data", net.minecraft.world.entity.player.Player.class);
        var player = FakePlayerFactory.get(helper.getLevel(), new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("9f81b042-d2bb-4bad-9020-1900f0715fc3"), "AHTempoLifecycle"));
        var nativeData = (PlayerCooldownData)getData.invoke(manager, player);
        var saved = nativeData.save().copy();
        helper.assertTrue(player.getCapability(PlayerCooldownDataProvider.CAPABILITY).isPresent(), "Native capability was not attached to a live player");
        player.remove(Entity.RemovalReason.KILLED);
        player.invalidateCaps();
        helper.assertTrue(player.isRemoved() && !player.getCapability(PlayerCooldownDataProvider.CAPABILITY).isPresent(), "Observed removed/invalidated condition not reproduced");
        boolean nativeLookupFails = false;
        try { getData.invoke(manager, player); }
        catch (java.lang.reflect.InvocationTargetException expected) {
            nativeLookupFails = expected.getCause() instanceof IllegalStateException
                && expected.getCause().getMessage().contains("Tempo cooldown capability is missing");
        }
        helper.assertTrue(nativeLookupFails, "Native missing-capability failure was suppressed outside the reviewed tick boundary");
        nativeManager.getMethod("onPlayerTick", TickEvent.PlayerTickEvent.class)
            .invoke(manager, new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
        helper.assertTrue(player.isRemoved() && !player.getCapability(PlayerCooldownDataProvider.CAPABILITY).isPresent(), "Guard revived player capabilities");
        helper.assertTrue(saved.equals(nativeData.save()), "Guard reset native cooldown state");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void removed_mana_read_leaves_native_getter_uncanceled(GameTestHelper helper) throws Exception {
        var player = FakePlayerFactory.get(helper.getLevel(), new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("a3544b14-f68b-4a0a-a2ce-87ee555fe410"), "AHTempoMana"));
        var folder = java.nio.file.Path.of(System.getProperty("arcanehorizons.fixture.tempoMana"));
        var guarded = new NativeManagerLoader().define(java.nio.file.Files.readAllBytes(folder.resolve("TempoManaGuarded.class")));
        var original = new NativeManagerLoader().define(java.nio.file.Files.readAllBytes(folder.resolve("TempoManaOriginal.class")));
        Object g = guarded.getConstructor().newInstance(), o = original.getConstructor().newInstance();
        var field = guarded.getDeclaredField("serverPlayer");field.setAccessible(true);field.set(g,player);
        var oldField = original.getDeclaredField("serverPlayer");oldField.setAccessible(true);oldField.set(o,player);
        var callback = org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable.class;
        var method = guarded.getDeclaredMethod("temponottime$reportAvailableCastingReserve",callback);method.setAccessible(true);
        var oldMethod = original.getDeclaredMethod("temponottime$reportAvailableCastingReserve",callback);oldMethod.setAccessible(true);
        var nativeLive = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float>("getMana",true,123f);
        var guardedLive = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float>("getMana",true,123f);
        oldMethod.invoke(o,nativeLive);method.invoke(g,guardedLive);
        helper.assertTrue(nativeLive.isCancelled()==guardedLive.isCancelled() && nativeLive.getReturnValue().equals(guardedLive.getReturnValue()),"Live native mana behavior changed");
        player.remove(Entity.RemovalReason.KILLED);player.invalidateCaps();
        var removed = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float>("getMana",true,123f);
        method.invoke(g,removed);
        helper.assertTrue(!removed.isCancelled() && removed.getReturnValue()==123f,"Removed-player read did not preserve the underlying native getter");
        helper.assertTrue(player.isRemoved() && !player.getCapability(PlayerCooldownDataProvider.CAPABILITY).isPresent(),"Mana fallback revived capabilities");
        var reporting = guarded.getDeclaredField("TEMPONOTTIME$REPORTING_MANA");reporting.setAccessible(true);
        helper.assertTrue(Boolean.FALSE.equals(((ThreadLocal<?>)reporting.get(null)).get()),"Read left native reentrancy flag set");
        helper.succeed();
    }
}
