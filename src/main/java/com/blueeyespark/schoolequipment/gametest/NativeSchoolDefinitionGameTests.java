package com.blueeyespark.schoolequipment.gametest;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeSchoolDefinitionGameTests {
 @GameTest(template="empty") public static void everyNativeInvestmentIsReadWithoutMutation(GameTestHelper h) { NativeUpgradeStateChecks.everyNativeInvestmentIsReadWithoutMutation(h); }
 @GameTest(template="empty") public static void malformedInvestmentNeverBecomesFresh(GameTestHelper h) { NativeUpgradeStateChecks.malformedInvestmentNeverBecomesFresh(h); }
 @GameTest(template="empty") public static void historicalDataSurvivesModernInspectionAndDowngradeIsExplicit(GameTestHelper h) { NativeUpgradeStateChecks.historicalDataSurvivesModernInspectionAndDowngradeIsExplicit(h); }
 @GameTest(template="empty") public static void liveRegistryIsAuthoritativeInsteadOfGlobalCache(GameTestHelper h) { NativeUpgradeStateChecks.liveRegistryIsAuthoritativeInsteadOfGlobalCache(h); }
 @GameTest(template="empty") public static void bookKeepsSlotsAndProperties(GameTestHelper h) { NativeEquipmentChecks.bookKeepsSlotsAndProperties(h); }
 @GameTest(template="empty") public static void bonusesStayInNativeSpellbookSlot(GameTestHelper h) { NativeEquipmentChecks.bonusesStayInNativeSpellbookSlot(h); }
 @GameTest(template="empty") public static void armorKeepsNativeMaterialAndContainer(GameTestHelper h) { NativeEquipmentChecks.armorKeepsNativeMaterialAndContainer(h); }
    @GameTest(template="empty") public static void addonOverridesStayAuthoritative(GameTestHelper h) { NativeSpellLearningChecks.addonOverridesStayAuthoritative(h); }
    @GameTest(template="empty") public static void unavailableAddonRecordsSurviveRefresh(GameTestHelper h) { GrimoirePersistenceChecks.unavailableAddonRecordsSurviveRefresh(h); }
 @GameTest(template="empty") public static void brokenRequirementsCannotGrantAccess(GameTestHelper h) { NativeSpellLearningChecks.brokenRequirementsCannotGrantAccess(h); }
 @GameTest(template="empty") public static void registeredSchoolsRemainExact(GameTestHelper h) {
        NativeSchoolDefinitionChecks.registeredSchoolsRemainExact(h);
    }
    @GameTest(template="empty") public static void aliasesAndUnavailableFieldsStayExplicit(GameTestHelper h) {
        NativeSchoolDefinitionChecks.nativeNamesAliasesAndUnavailableFieldsStayExplicit(h);
    }
}
