package com.blueeyespark.schoolequipment.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Run the same real native upgrade contracts on every supported Iron API target.
 * No optional addon dependencies or substitute upgrade implementation are used. */
@GameTestHolder("school_equipment_portability") @PrefixGameTestTemplate(false)
public final class NativeUpgradePortabilityGameTests {
    @GameTest(template="empty") public static void portableWriter(GameTestHelper h){PortableUpgradeOperationsChecks.everyRegisteredOrbUsesNativeWriter(h);}
    @GameTest(template="empty") public static void portableAnvil(GameTestHelper h){PortableUpgradeOperationsChecks.realAnvilRetainsInvestment(h);}
    @GameTest(template="empty") public static void portableCommission(GameTestHelper h){PortableUpgradeOperationsChecks.commissionAndInvalidWritesAreAtomic(h);}
    @GameTest(template="empty") public static void portableAttributes(GameTestHelper h){PortableUpgradeOperationsChecks.nativeAttributesUseEffectiveCapsWithoutRewritingInvestment(h);}
    @GameTest(template="empty") public static void addonContractVersions(GameTestHelper h) {
        AddonNativeApiDiagnosticGameTests.exactVersionsAndNativeConstructors(h);
    }
    @GameTest(template="empty") public static void addonContractDiagnostics(GameTestHelper h) {
        AddonNativeApiDiagnosticGameTests.missingApisStayDiagnostics(h);
    }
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
 @GameTest(template="empty") public static void nativeSchoolDefinitions(GameTestHelper h) {
        NativeSchoolDefinitionChecks.registeredSchoolsRemainExact(h);
    }
    @GameTest(template="empty") public static void nativeSchoolAliasesAndUnknowns(GameTestHelper h) {
        NativeSchoolDefinitionChecks.nativeNamesAliasesAndUnavailableFieldsStayExplicit(h);
    }
    @GameTest(template="empty") public static void nativeModifierDefinitions(GameTestHelper h) {
        NativeOrbDefinitionGameTests.everyNativeModifierIsPreserved(h);
    }
    @GameTest(template="empty") public static void invalidModifierIsolation(GameTestHelper h) {
        NativeOrbDefinitionGameTests.invalidModifierCannotHideValidDefinitions(h);
    }
    @GameTest(template="empty") public static void optionalNativeRewards(GameTestHelper h) {
        OptionalNativeLootGameTests.optionalRewardsKeepNativeFunctionsAndMissingItemsSafe(h);
    }
    @GameTest(template="empty") public static void cryptLootLoads(GameTestHelper h) {
        OptionalNativeLootGameTests.cryptLootLoadsOnInstalledIronVersion(h);
    }
    @GameTest(template="empty") public static void nativeReagentExamples(GameTestHelper h) {
        NativeOrbCatalogGameTests.nativeReagentExamplesResolveExactlyWithoutTemplateChanges(h);
    }
    @GameTest(template="empty") public static void installedNativeCounts(GameTestHelper h) {
        NativeOrbCatalogGameTests.installedEvidencePreservesEveryNativeDefinitionAndCount(h);
    }
    @GameTest(template="empty") public static void invalidNativeEvidence(GameTestHelper h) {
        NativeOrbCatalogGameTests.invalidInstalledEvidenceCannotBecomeEmptyInvestment(h);
    }
    @GameTest(template="empty") public static void staleCacheCannotRaiseLimits(GameTestHelper h) {
        NativeOrbCatalogGameTests.removedCacheOnlyOrbsCannotRaiseLiveUpgradeLimits(h);
    }
    @GameTest(template="empty") public static void missingRegistryResetsBenchmark(GameTestHelper h) {
        NativeOrbCatalogGameTests.missingRegistryClearsPriorWorldOrbBenchmark(h);
    }
    @GameTest(template="empty") public static void nativeOrbDiscovery(GameTestHelper h) {
        NativeOrbCatalogGameTests.discoveryMatchesEveryNativeDatapackOrb(h);
    }
    @GameTest(template="empty") public static void immutableOrbDiscovery(GameTestHelper h) {
        NativeOrbCatalogGameTests.discoveryCannotMutateNativeRegistryOrUseStaleFallback(h);
    }
    @GameTest(template="empty") public static void removedOrbAnvilPreview(GameTestHelper h) {
        NativeOrbApplicationGameTests.explicitRemovedOrbCannotBecomeAnotherLiveOrCachedOrb(h);
    }
    @GameTest(template="empty") public static void interruptedCommission(GameTestHelper h) {
        NativeOrbApplicationGameTests.failedCommissionUpgradeLeavesNoPartialInvestment(h);
    }
    @GameTest(template="empty") public static void staleCommissionCommit(GameTestHelper h) {
        NativeOrbApplicationGameTests.stagedCommissionCannotOverwriteArrivingItemData(h);
    }
    @GameTest(template="empty") public static void nativeCommissionCommit(GameTestHelper h) {
        NativeOrbApplicationGameTests.successfulCommissionPersistsNativeCountsAndUnrelatedData(h);
    }
    @GameTest(template="empty") public static void unresolvedCommissionInvestment(GameTestHelper h) {
        NativeOrbApplicationGameTests.unresolvedExistingUpgradeCannotBeReplacedByFreshCommission(h);
    }
    @GameTest(template="empty") public static void malformedAnvilInvestment(GameTestHelper h) {
        NativeOrbInvestmentGameTests.malformedInvestmentCannotReachNativeOrbPreview(h);
    }
    @GameTest(template="empty") public static void removedAnvilInvestment(GameTestHelper h) {
        NativeOrbInvestmentGameTests.removedAddonInvestmentCannotBePartiallyRewritten(h);
    }
    @GameTest(template="empty") public static void replacementAnvilPreview(GameTestHelper h) {
        NativeOrbInvestmentGameTests.rejectedPreviewDoesNotPoisonReplacementEquipment(h);
    }
    @GameTest(template="empty") public static void coldNativeCache(GameTestHelper h) {
        NativeOrbInvestmentGameTests.coldNativeCachePreservesValidExistingInvestment(h);
    }
}
