package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.gametest.*;
import java.util.*;

/** Core-only suite: no optional addon classes or native version floors are required. */
@GameTestHolder("school_equipment_portability") @PrefixGameTestTemplate(false)
public final class ForgePortabilityGameTests {
    @GameTest(template="empty") public static void nativeBerezkaResourceFactories(GameTestHelper h) { NativeBerezkaWorldgenChecks.nativeResourceLocationSemantics(h); }
    @GameTest(template="empty") public static void nativeBerezkaPoolAvailability(GameTestHelper h) { NativeBerezkaWorldgenChecks.actualNativePools(h); }
    @GameTest(template="empty") public static void nativeBerezkaResourceBoundary(GameTestHelper h) { NativeBerezkaWorldgenChecks.reviewedBoundary(h); }
    @GameTest(template="empty") public static void nativeWorkstationCallbacksPreserveBothOrders(GameTestHelper h) { NativeWorkstationChecks.originalForgeCallbackBothOrders(h); }
    @GameTest(template="empty") public static void nativeWorkstationJobsAndTickets(GameTestHelper h) { NativeWorkstationChecks.jobsTicketsRestockingAndRemoval(h); }
    @GameTest(template="empty") public static void nativeInkPropertiesAndLazyFluidRemainExact(GameTestHelper h) { NativeAddonApiChecks.nativeInkPropertiesAndLazyFluidRemainExact(h); }
    @GameTest(template="empty") public static void nativeParticlesAndLiveSummonOwners(GameTestHelper h) { NativeAddonApiChecks.nativeParticlesAndLiveSummonOwners(h); }
    private static void sync(GameTestHelper h) {
        MinecraftForge.EVENT_BUS.post(new OnDatapackSyncEvent(h.getLevel().getServer().getPlayerList(), null));
    }
    @GameTest(template="empty", timeoutTicks=400)
    public static void everyEnabledNativeLevelImportsAndMaterializesExactly(GameTestHelper h) {
        sync(h); int checked=0;
        for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
            if (!GrimoireCatalog.valid(spell, GrimoireCatalog.schoolId(spell))) continue;
            var id=spell.getSpellResource();var school=GrimoireCatalog.schoolId(spell);
            for (int level=spell.getMinLevel();level<=spell.getMaxLevel();level++) {
                var source=new ItemStack(Items.PAPER);var container=ISpellContainer.create(1,false,false).mutableCopy();
                container.addSpellAtIndex(spell,level,0,false);ISpellContainer.set(source,container.toImmutable());
                var before=source.save(new CompoundTag());var preview=GrimoireBindingTransaction.preview(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),source);
                if (com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry.requiresPayload(id)) {
                    h.assertTrue(!preview.success() && before.equals(source.save(new CompoundTag())),
                        "Bare proxy granted a default recipe or mutated source: " + id);
                    continue; // Payload-bearing recipes have separate native provider checks.
                }
                h.assertTrue(preview.success(),"Native import failed: "+id+" level "+level);
                var book=preview.result();GrimoireData.learnSpell(book,school,id,level);
                h.assertTrue(GrimoireData.addToActiveLoadout(book,school,id,10)&&GrimoireCastingAdapter.activateSchool(book,school),"Native loadout activation failed: "+id);
                var active=ISpellContainer.get(book).getActiveSpells();int expected=level;
                h.assertTrue(active.stream().anyMatch(s->s.getSpell().getSpellResource().equals(id)&&s.getLevel()==expected),"Native level changed: "+id);
                h.assertTrue(before.equals(source.save(new CompoundTag())),"Import preview consumed or rewrote source");checked++;
            }
        }
        h.assertTrue(checked>100,"Core spell registry was absent or unexpectedly empty");h.succeed();
    }
    @GameTest(template="empty") public static void missingProviderArchiveAndMasteryRemainRecoverable(GameTestHelper h) {
        sync(h);var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var school=new ResourceLocation("temporarily_missing","school");var spell=new ResourceLocation("temporarily_missing","spell");
        GrimoireData.learnSpell(book,school,spell,7);for(int i=0;i<10;i++)GrimoireData.recordCast(book,school,spell);
        var saved=ItemStack.of(book.save(new CompoundTag()));
        h.assertTrue(GrimoireCastingAdapter.activateSchool(saved,school),"Retained missing-provider school disappeared");
        GrimoireCastingAdapter.materialize(saved);
        h.assertTrue(GrimoireData.spellLevel(saved,school,spell)==7&&GrimoireData.castCount(saved,school,spell)==10,"Missing-provider archive or mastery was erased");
        h.assertTrue(ISpellContainer.get(saved).getActiveSpellCount()==0,"Missing provider became castable");h.succeed();
    }
    @GameTest(template="empty") public static void nativeSyncUpdatesCachedSchoolCounts(GameTestHelper h) {
        sync(h);var expected=new HashMap<ResourceLocation,Integer>();
        for(var spell:SpellRegistry.REGISTRY.get().getValues())if(spell!=null&&spell.isEnabled()&&spell.getSchoolType()!=null)expected.merge(spell.getSchoolType().getId(),1,Integer::sum);
        h.assertTrue(!expected.isEmpty()&&expected.equals(IronSpellBridge.INSTANCE.spellsBySchool()),"Cached census differs after native configuration sync");h.succeed();
    }
    @GameTest(template="empty") public static void optionalSetAdapterIsDormantWithoutAtlas(GameTestHelper h) {
        h.assertTrue(AtlasSetPreview.capture().state()==AtlasSetPreview.State.ABSENT,"Absent Atlas adapter invented definitions");h.succeed();
    }
    @GameTest(template="empty") public static void nativeUpgradeOrbRegistryIsAvailable(GameTestHelper h) {
        sync(h);h.assertTrue(!IronSpellBridge.INSTANCE.orbTypes().isEmpty(),"Native orb registry was not discovered");h.succeed();
    }
    @GameTest(template="empty") public static void nativeAttributePreviewHonorsActiveRangeWithoutChangingPlayer(GameTestHelper h) {
        var player=h.makeMockPlayer();var item=new ItemStack(Items.STICK);double cap=Attributes.ARMOR.sanitizeValue(Double.MAX_VALUE);
        item.addAttributeModifier(Attributes.ARMOR,new AttributeModifier(UUID.randomUUID(),"Portability fixture",cap+100,AttributeModifier.Operation.ADDITION),EquipmentSlot.HEAD);
        var before=item.save(new CompoundTag());var lines=PlayerAttributeProjection.inspect(player,item,ItemStack.EMPTY,EquipmentSlot.HEAD);
        String prefix=String.format(Locale.ROOT,"minecraft:generic.armor | current 0.0000 | projected %.4f | delta %.4f",cap,cap);
        h.assertTrue(lines.stream().anyMatch(line->line.startsWith(prefix))&&player.getAttributeValue(Attributes.ARMOR)==0&&before.equals(item.save(new CompoundTag())),"Native attribute preview changed state or ignored range");h.succeed();
    }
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
   @GameTest(template="empty") public static void workshop230EnchantmentSearchKeepsVariants(GameTestHelper h){Workshop230Checks.enchantmentSearchKeepsVariants(h);}
   @GameTest(template="empty") public static void workshop230EmbeddedSmithingStoresNativeOutput(GameTestHelper h){Workshop230Checks.embeddedSmithingStoresNativeOutput(h);}
   @GameTest(template="empty") public static void workshop230EmbeddedAnvilChargesOnce(GameTestHelper h){Workshop230Checks.embeddedAnvilChargesOnce(h);}
   @GameTest(template="empty") public static void workshop230FullArchiveKeepsCombinerInputs(GameTestHelper h){Workshop230Checks.fullArchiveKeepsCombinerInputs(h);}
   @GameTest(template="empty") public static void workshop230CombinerLocksAndNormalPickup(GameTestHelper h){Workshop230Checks.combinerLocksAndNormalPickup(h);}
   @GameTest(template="empty") public static void workshop231AllEightRemainInStorageAndRevoke(GameTestHelper h){Workshop231Checks.allEightRemainInStorageAndRevoke(h);}
   @GameTest(template="empty") public static void workshop231EmbeddedEnchantingKeepsNativeCosts(GameTestHelper h){Workshop231Checks.embeddedEnchantingKeepsNativeCosts(h);}
   @GameTest(template="empty") public static void workshop231EmbeddedMapScaleAndBannerAreReal(GameTestHelper h){Workshop231Checks.embeddedMapScaleAndBannerAreReal(h);}
   @GameTest(template="empty") public static void workshop231CookingCardsShareSavedJobsAndStoreOnce(GameTestHelper h){Workshop231Checks.cookingCardsShareSavedJobsAndStoreOnce(h);}
   @GameTest(template="empty") public static void workshop231BrewingBottlesStoreAsOneBatch(GameTestHelper h){Workshop231Checks.brewingBottlesStoreAsOneBatch(h);}
   @GameTest(template="empty") public static void workshop231FullStoragePreservesOutputsAndSavedInputs(GameTestHelper h){Workshop231Checks.fullStoragePreservesOutputsAndSavedInputs(h);}
    @GameTest(template="empty") public static void compactStorageCardsBounds232(GameTestHelper h){Workshop232Checks.compactCardsStayWithinBounds(h);}
    @GameTest(template="empty") public static void compactStorageCardsPlacement232(GameTestHelper h){Workshop232Checks.compactCardsStackOrUseModal(h);}
    @GameTest(template="empty") public static void storageCombinedTagFilters232(GameTestHelper h){Workshop232Checks.combinedFiltersPreserveCustody(h);}
    @GameTest(template="empty") public static void browserRecipeCombinedStores233(GameTestHelper h){Workshop233Checks.recipeTransferUsesBothStores(h);}
    @GameTest(template="empty") public static void browserRecipeRejectsPartialAndLocked233(GameTestHelper h){Workshop233Checks.recipeTransferKeepsFailedInputs(h);}
    @GameTest(template="empty") public static void browserRecipeMaximumAndStale233(GameTestHelper h){Workshop233Checks.recipeTransferMaxAndStale(h);}
    @GameTest(template="empty") public static void browserRecipeOverlappingIngredients233(GameTestHelper h){Workshop233Checks.recipePlannerResolvesOverlaps(h);}
    @GameTest(template="empty") public static void recipeQueueWaitsForView234(GameTestHelper h){Workshop234Checks.queuedTransferSurvivesBusyView(h);}
    @GameTest(template="empty") public static void recipeSmithingAutoOpens234(GameTestHelper h){Workshop234Checks.smithingRecipeAutoOpensAndKeepsEnchantments(h);}
    @GameTest(template="empty") public static void recipeCookingAutoRoutes234(GameTestHelper h){Workshop234Checks.cookingRecipesOpenTheirMatchingTabs(h);}
    @GameTest(template="empty") public static void recipeStonecuttingUnlock234(GameTestHelper h){Workshop234Checks.stonecuttingTransferRespectsUnlock(h);}
    @GameTest(template="empty") public static void reverseTransferConservation235(GameTestHelper h){Workshop235Checks.reverseTransferConsumesOnlyAfterRecovery(h);}
    @GameTest(template="empty") public static void reverseTransferMaximum235(GameTestHelper h){Workshop235Checks.reverseMaximumPreservesPartialBatch(h);}
    @GameTest(template="empty") public static void reverseTransferLocks235(GameTestHelper h){Workshop235Checks.reverseLockedAndOccupiedKeepStock(h);}
    @GameTest(template="empty") public static void reverseTransferData235(GameTestHelper h){Workshop235Checks.reverseTaggedAndAmbiguousAreNotManufactured(h);}
    @GameTest(template="empty") public static void reverseTransferAtomic235(GameTestHelper h){Workshop235Checks.reverseStaleAndMissingRemainAtomic(h);}
    @GameTest(template="empty") public static void reverseTransferQueue235(GameTestHelper h){Workshop235Checks.reverseIntentSurvivesSynchronization(h);}
    @GameTest(template="empty") public static void archiveLargeMigration236(GameTestHelper h){Workshop236Checks.moreThan2048VariantsSurviveMigration(h);}
    @GameTest(template="empty") public static void archiveRepeatVariety236(GameTestHelper h){Workshop236Checks.repeatPurchasesGrowVarietyBetweenTiers(h);}
    @GameTest(template="empty") public static void archiveLargePaging236(GameTestHelper h){Workshop236Checks.largeArchivePagingFitsWireBounds(h);}
    @GameTest(template="empty") public static void uncraftCommonTags236(GameTestHelper h){Workshop236Checks.commonTagRecipesHaveVisibleMaterials(h);}
    @GameTest(template="empty") public static void uncraftPristineTools236(GameTestHelper h){Workshop236Checks.pristineToolsAreNotMistakenForCustomData(h);}
    @GameTest(template="empty") public static void uncraftBatch236(GameTestHelper h){Workshop236Checks.batchRecoveryLeavesPartialOutputBatch(h);}
    @GameTest(template="empty") public static void uncraftBatchFull236(GameTestHelper h){Workshop236Checks.fullStorageBatchDoesNotPartiallyConsume(h);}
    @GameTest(template="empty") public static void unsupportedCreditsKeepData237(GameTestHelper h){Insight237Checks.unsupportedCreditsKeepData(h);}
    @GameTest(template="empty") public static void largeBalancesRoundTripAndSpend237(GameTestHelper h){Insight237Checks.largeBalancesRoundTripAndSpend(h);}
    @GameTest(template="empty") public static void everyFeatureExplainsReadiness237(GameTestHelper h){Insight237Checks.everyFeatureExplainsReadiness(h);}
    @GameTest(template="empty") public static void paymentsNeverSilentlySwitch237(GameTestHelper h){Insight237Checks.paymentsNeverSilentlySwitch(h);}
    @GameTest(template="empty") public static void screenshotUnlocksChargeOnce237(GameTestHelper h){Insight237Checks.screenshotUnlocksChargeOnce(h);}
    @GameTest(template="empty") public static void allBaseWorkspacesPayLargeBalances237(GameTestHelper h){Insight237Checks.allBaseWorkspacesPayLargeBalances(h);}
    @GameTest(template="empty") public static void fieldRewardWaitsForBalanceHeadroom237(GameTestHelper h){Insight237Checks.fieldRewardWaitsForBalanceHeadroom(h);}
    @GameTest(template="empty") public static void everyWorkspaceIsVisibleWithoutCycling238(GameTestHelper h){Workspace238Checks.everyWorkspaceIsVisibleWithoutCycling(h);}
    @GameTest(template="empty") public static void smallWindowsRetainAllWorkspaceRows238(GameTestHelper h){Workspace238Checks.smallWindowsRetainAllWorkspaceRows(h);}
    @GameTest(template="empty") public static void chooserWhitespaceCannotSelectAnInventoryItem238(GameTestHelper h){Workspace238Checks.chooserWhitespaceCannotSelectAnInventoryItem(h);}
   @GameTest(template="empty") public static void storage239ImportMergesExactVariants(GameTestHelper h){Storage239Checks.importMergesExactVariants(h);}
   @GameTest(template="empty") public static void storage239ReceiptSurvivesWithdrawalAndRestart(GameTestHelper h){Storage239Checks.receiptSurvivesWithdrawalAndRestart(h);}
   @GameTest(template="empty") public static void storage239EmptySourceDoesNotGrantSpace(GameTestHelper h){Storage239Checks.emptySourceDoesNotGrantSpace(h);}
   @GameTest(template="empty") public static void storage239RetiredSourceCannotBeUsed(GameTestHelper h){Storage239Checks.retiredSourceCannotBeUsed(h);}
   @GameTest(template="empty") public static void storage239FailuresKeepBothStores(GameTestHelper h){Storage239Checks.failuresKeepBothStores(h);}
   @GameTest(template="empty") public static void storage239OwnersAndPriorSchemasStayIsolated(GameTestHelper h){Storage239Checks.ownersAndPriorSchemasStayIsolated(h);}
   @GameTest(template="empty") public static void storage239AllPublicServicesEnterTerminal(GameTestHelper h){Storage239Checks.allPublicServicesEnterTerminal(h);}
   @GameTest(template="empty") public static void storage239ChooserHasOnlyUsefulWorkspaces(GameTestHelper h){Storage239Checks.chooserHasOnlyUsefulWorkspaces(h);}
   @GameTest(template="empty") public static void navigation240NetworkDirection(GameTestHelper h){Navigation240Checks.directionSurvivesNetworkAndRejectsInvalid(h);}
   @GameTest(template="empty") public static void navigation240PreviousSchool(GameTestHelper h){Navigation240Checks.previousReturnsToHolyWithoutFullCycle(h);}
 @GameTest(template="empty") public static void recipeBrowser501(GameTestHelper h){GrimoireRecipe501Checks.browserAlternativesActuallyCraft(h);}
 @GameTest(template="empty") public static void recipeInvalidInputs501(GameTestHelper h){GrimoireRecipe501Checks.ritualRejectsInvalidInputs(h);}
 @GameTest(template="empty") public static void recipeInscriptions501(GameTestHelper h){GrimoireRecipe501Checks.consumedVolumesPreserveInscriptions(h);}
 @GameTest(template="empty") public static void marchBlankCraft(GameTestHelper h){MarchProgressionChecks.blankCraftDoesNotGrantCatalogOrIndex(h);}
 @GameTest(template="empty") public static void marchEmptyAbsorption(GameTestHelper h){MarchProgressionChecks.emptySourceCannotBeAbsorbedForFreeSpells(h);}
 @GameTest(template="empty") public static void marchActualScroll(GameTestHelper h){MarchProgressionChecks.scrollLearnsOnlyActualInscription(h);}
 @GameTest(template="empty") public static void addonStrongestInscription(GameTestHelper h){AddonAbsorptionChecks.strongestTierSurvivesEitherOrder(h);}
 @GameTest(template="empty") public static void addonNativeInscriptionAuthority(GameTestHelper h){AddonAbsorptionChecks.nativeContainerOverridesAuxiliaryMetadata(h);}
 @GameTest(template="empty") public static void addonRemovedInscription(GameTestHelper h){AddonAbsorptionChecks.removedProviderIdNeverResolvesAsSentinel(h);}
}
