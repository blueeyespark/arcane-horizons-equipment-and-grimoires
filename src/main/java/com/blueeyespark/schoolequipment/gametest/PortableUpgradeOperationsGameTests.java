package com.blueeyespark.schoolequipment.gametest;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class PortableUpgradeOperationsGameTests {
 @GameTest(template="empty") public static void allNativeWriters(GameTestHelper h){PortableUpgradeOperationsChecks.everyRegisteredOrbUsesNativeWriter(h);}
 @GameTest(template="empty") public static void realAnvil(GameTestHelper h){PortableUpgradeOperationsChecks.realAnvilRetainsInvestment(h);}
 @GameTest(template="empty") public static void atomicWrites(GameTestHelper h){PortableUpgradeOperationsChecks.commissionAndInvalidWritesAreAtomic(h);}
 @GameTest(template="empty") public static void effectiveAttributes(GameTestHelper h){PortableUpgradeOperationsChecks.nativeAttributesUseEffectiveCapsWithoutRewritingInvestment(h);}
}
