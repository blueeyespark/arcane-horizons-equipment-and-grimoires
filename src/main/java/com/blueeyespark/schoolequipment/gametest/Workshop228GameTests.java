package com.blueeyespark.schoolequipment.gametest;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class Workshop228GameTests {
   @GameTest(template="empty") public static void workshop228EveryStationOpensAndRevokes(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.everyStationOpensAndRevokes(h);}
   @GameTest(template="empty") public static void workshop228RegistryEnchantmentsSurviveRecovery(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.registryEnchantmentsSurviveRecovery(h);}
   @GameTest(template="empty") public static void workshop228EnchantingChargesNativeFuelAndXp(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.enchantingChargesNativeFuelAndXp(h);}
   @GameTest(template="empty") public static void workshop228CookingTypesRemainDistinct(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.cookingTypesRemainDistinct(h);}
   @GameTest(template="empty") public static void workshop228ProcessingSaveReloadIsExact(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.processingSaveReloadIsExact(h);}
   @GameTest(template="empty") public static void workshop228BrewingUsesNativeRecipesAndFuel(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.brewingUsesNativeRecipesAndFuel(h);}
   @GameTest(template="empty") public static void workshop228CampfireAndComposterProduceRealOutputs(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.campfireAndComposterProduceRealOutputs(h);}
   @GameTest(template="empty") public static void workshop228UnsafeProcessDataRemainsReadOnly(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.unsafeProcessDataRemainsReadOnly(h);}
   @GameTest(template="empty") public static void workshop228NativeMapAndBannerInputsRecover(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.nativeMapAndBannerInputsRecover(h);}
   @GameTest(template="empty") public static void workshop228NativeAutofillAndHotbarCannotInsertUnsafeData(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.nativeAutofillAndHotbarCannotInsertUnsafeData(h);}
   @GameTest(template="empty") public static void workshop228RecoveryNeverClampsStoredEnchantmentLevels(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.recoveryNeverClampsStoredEnchantmentLevels(h);}
   @GameTest(template="empty") public static void workshop228WorkstationXpUsesNativeMendingPickup(GameTestHelper h){com.blueeyespark.schoolequipment.gametest.Workshop228Checks.workstationXpUsesNativeMendingPickup(h);}
}
