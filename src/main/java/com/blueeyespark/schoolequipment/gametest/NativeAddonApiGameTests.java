package com.blueeyespark.schoolequipment.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeAddonApiGameTests {
    @GameTest(template="empty") public static void nativeBerezkaResourceFactories(GameTestHelper h) { NativeBerezkaWorldgenChecks.nativeResourceLocationSemantics(h); }
    @GameTest(template="empty") public static void nativeBerezkaPoolAvailability(GameTestHelper h) { NativeBerezkaWorldgenChecks.actualNativePools(h); }
    @GameTest(template="empty") public static void nativeBerezkaResourceBoundary(GameTestHelper h) { NativeBerezkaWorldgenChecks.reviewedBoundary(h); }
    @GameTest(template="empty") public static void nativeWorkstationCallbacksPreserveBothOrders(GameTestHelper h) { NativeWorkstationChecks.originalForgeCallbackBothOrders(h); }
    @GameTest(template="empty") public static void nativeWorkstationJobsAndTickets(GameTestHelper h) { NativeWorkstationChecks.jobsTicketsRestockingAndRemoval(h); }
    @GameTest(template="empty") public static void nativeInkPropertiesAndLazyFluidRemainExact(GameTestHelper h) {
        NativeAddonApiChecks.nativeInkPropertiesAndLazyFluidRemainExact(h);
    }
    @GameTest(template="empty") public static void nativeParticlesAndLiveSummonOwners(GameTestHelper h) {
        NativeAddonApiChecks.nativeParticlesAndLiveSummonOwners(h);
    }
}
