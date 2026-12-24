package com.blueeyespark.schoolequipment.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ArcaneHorizonsNetwork {
   // Native FTB quest fragmentation requires matching shared-mod builds on both ends.
   private static final String VERSION = "103";
   private static boolean registered;
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("school_equipment_complements", "main"), () -> VERSION, VERSION::equals, VERSION::equals);

   private ArcaneHorizonsNetwork() {
   }

   public static synchronized void register() {
      if (!registered) {
         registered = true;
         CHANNEL.registerMessage(101,MedievalPolicySnapshotPacket.class,MedievalPolicySnapshotPacket::encode,MedievalPolicySnapshotPacket::decode,MedievalPolicySnapshotPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(99,ArchiveUpgradeRequestPacket.class,ArchiveUpgradeRequestPacket::encode,ArchiveUpgradeRequestPacket::decode,IndexPacketGate.wrap(ArchiveUpgradeRequestPacket.class,ArchiveUpgradeRequestPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(100,ArchiveUpgradeSnapshotPacket.class,ArchiveUpgradeSnapshotPacket::encode,ArchiveUpgradeSnapshotPacket::decode,ArchiveUpgradeSnapshotPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(97,IndexFeatureRequestPacket.class,IndexFeatureRequestPacket::encode,IndexFeatureRequestPacket::decode,IndexFeatureRequestPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(98,IndexFeatureSnapshotPacket.class,IndexFeatureSnapshotPacket::encode,IndexFeatureSnapshotPacket::decode,IndexFeatureSnapshotPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(95,ArchiveRequestPacket.class,ArchiveRequestPacket::encode,ArchiveRequestPacket::decode,IndexPacketGate.wrap(ArchiveRequestPacket.class, ArchiveRequestPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(96,ArchiveSnapshotPacket.class,ArchiveSnapshotPacket::encode,ArchiveSnapshotPacket::decode,IndexPacketGate.wrap(ArchiveSnapshotPacket.class, ArchiveSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(94,OpenBookStoragePacket.class,OpenBookStoragePacket::encode,OpenBookStoragePacket::decode,IndexPacketGate.wrap(OpenBookStoragePacket.class, OpenBookStoragePacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(92,RequestBookStoragePacket.class,RequestBookStoragePacket::encode,RequestBookStoragePacket::decode,IndexPacketGate.wrap(RequestBookStoragePacket.class, RequestBookStoragePacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(93,BookStorageSnapshotPacket.class,BookStorageSnapshotPacket::encode,BookStorageSnapshotPacket::decode,IndexPacketGate.wrap(BookStorageSnapshotPacket.class, BookStorageSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(0, CycleGrimoirePagePacket.class, CycleGrimoirePagePacket::encode, CycleGrimoirePagePacket::decode, IndexPacketGate.wrap(CycleGrimoirePagePacket.class, CycleGrimoirePagePacket::handle));
         CHANNEL.registerMessage(1, BindGrimoireBookPacket.class, (packet, buffer) -> {
         }, (buffer) -> new BindGrimoireBookPacket(), IndexPacketGate.wrap(BindGrimoireBookPacket.class, BindGrimoireBookPacket::handle));
         CHANNEL.registerMessage(2, SetGrimoireSchoolPacket.class, SetGrimoireSchoolPacket::encode, SetGrimoireSchoolPacket::decode, IndexPacketGate.wrap(SetGrimoireSchoolPacket.class, SetGrimoireSchoolPacket::handle));
         CHANNEL.registerMessage(3, ToggleGrimoireSpellPacket.class, ToggleGrimoireSpellPacket::encode, ToggleGrimoireSpellPacket::decode, IndexPacketGate.wrap(ToggleGrimoireSpellPacket.class, ToggleGrimoireSpellPacket::handle));
         CHANNEL.registerMessage(4, ReorderGrimoireSpellPacket.class, ReorderGrimoireSpellPacket::encode, ReorderGrimoireSpellPacket::decode, IndexPacketGate.wrap(ReorderGrimoireSpellPacket.class, ReorderGrimoireSpellPacket::handle));
         CHANNEL.registerMessage(5, UnlockGrimoireSpellPacket.class, UnlockGrimoireSpellPacket::encode, UnlockGrimoireSpellPacket::decode,
            IndexPacketGate.wrap(UnlockGrimoireSpellPacket.class, UnlockGrimoireSpellPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(6, UpgradeGrimoireSpellPacket.class, UpgradeGrimoireSpellPacket::encode, UpgradeGrimoireSpellPacket::decode, IndexPacketGate.wrap(UpgradeGrimoireSpellPacket.class, UpgradeGrimoireSpellPacket::handle));
         CHANNEL.registerMessage(7, RequestGrimoireSnapshotPacket.class, RequestGrimoireSnapshotPacket::encode, RequestGrimoireSnapshotPacket::decode, IndexPacketGate.wrap(RequestGrimoireSnapshotPacket.class, RequestGrimoireSnapshotPacket::handle));
         CHANNEL.registerMessage(8, GrimoireSnapshotPacket.class, GrimoireSnapshotPacket::encode, GrimoireSnapshotPacket::decode, IndexPacketGate.wrap(GrimoireSnapshotPacket.class, GrimoireSnapshotPacket::handle));
         CHANNEL.registerMessage(9, RefundGrimoireSpellPacket.class, RefundGrimoireSpellPacket::encode, RefundGrimoireSpellPacket::decode, IndexPacketGate.wrap(RefundGrimoireSpellPacket.class, RefundGrimoireSpellPacket::handle));
         CHANNEL.registerMessage(10, FavouriteGrimoireSpellPacket.class, FavouriteGrimoireSpellPacket::encode, FavouriteGrimoireSpellPacket::decode, IndexPacketGate.wrap(FavouriteGrimoireSpellPacket.class, FavouriteGrimoireSpellPacket::handle));
         CHANNEL.registerMessage(11, CycleNativeSpellPacket.class, CycleNativeSpellPacket::encode, CycleNativeSpellPacket::decode, IndexPacketGate.wrap(CycleNativeSpellPacket.class, CycleNativeSpellPacket::handle));
         CHANNEL.registerMessage(12, RequestFieldResearchSnapshotPacket.class, RequestFieldResearchSnapshotPacket::encode, RequestFieldResearchSnapshotPacket::decode, IndexPacketGate.wrap(RequestFieldResearchSnapshotPacket.class, RequestFieldResearchSnapshotPacket::handle));
         CHANNEL.registerMessage(13, FieldResearchSnapshotPacket.class, FieldResearchSnapshotPacket::encode, FieldResearchSnapshotPacket::decode, IndexPacketGate.wrap(FieldResearchSnapshotPacket.class, FieldResearchSnapshotPacket::handle));
         CHANNEL.registerMessage(14, ManageLoadoutProfilePacket.class, ManageLoadoutProfilePacket::encode, ManageLoadoutProfilePacket::decode, IndexPacketGate.wrap(ManageLoadoutProfilePacket.class, ManageLoadoutProfilePacket::handle));
         CHANNEL.registerMessage(15, RequestResearchLedgerSnapshotPacket.class, RequestResearchLedgerSnapshotPacket::encode, RequestResearchLedgerSnapshotPacket::decode, IndexPacketGate.wrap(RequestResearchLedgerSnapshotPacket.class, RequestResearchLedgerSnapshotPacket::handle));
         CHANNEL.registerMessage(16, ResearchLedgerSnapshotPacket.class, ResearchLedgerSnapshotPacket::encode, ResearchLedgerSnapshotPacket::decode, IndexPacketGate.wrap(ResearchLedgerSnapshotPacket.class, ResearchLedgerSnapshotPacket::handle));
         CHANNEL.registerMessage(17, RequestArcaneAdversarySnapshotPacket.class, RequestArcaneAdversarySnapshotPacket::encode, RequestArcaneAdversarySnapshotPacket::decode, IndexPacketGate.wrap(RequestArcaneAdversarySnapshotPacket.class, RequestArcaneAdversarySnapshotPacket::handle));
         CHANNEL.registerMessage(18, ArcaneAdversarySnapshotPacket.class, ArcaneAdversarySnapshotPacket::encode, ArcaneAdversarySnapshotPacket::decode, IndexPacketGate.wrap(ArcaneAdversarySnapshotPacket.class, ArcaneAdversarySnapshotPacket::handle));
         CHANNEL.registerMessage(19, RequestCompatibilitySnapshotPacket.class, RequestCompatibilitySnapshotPacket::encode, RequestCompatibilitySnapshotPacket::decode, IndexPacketGate.wrap(RequestCompatibilitySnapshotPacket.class, RequestCompatibilitySnapshotPacket::handle));
         CHANNEL.registerMessage(20, CompatibilitySnapshotPacket.class, CompatibilitySnapshotPacket::encode, CompatibilitySnapshotPacket::decode, IndexPacketGate.wrap(CompatibilitySnapshotPacket.class, CompatibilitySnapshotPacket::handle));
         CHANNEL.registerMessage(21, PurchaseGrimoireRelicPacket.class, PurchaseGrimoireRelicPacket::encode, PurchaseGrimoireRelicPacket::decode,
            IndexPacketGate.wrap(PurchaseGrimoireRelicPacket.class, PurchaseGrimoireRelicPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(22, PurchaseGrimoireCommissionPacket.class, PurchaseGrimoireCommissionPacket::encode, PurchaseGrimoireCommissionPacket::decode,
            IndexPacketGate.wrap(PurchaseGrimoireCommissionPacket.class, PurchaseGrimoireCommissionPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(23, ReclaimSlotUpgradePacket.class, ReclaimSlotUpgradePacket::encode, ReclaimSlotUpgradePacket::decode,
            IndexPacketGate.wrap(ReclaimSlotUpgradePacket.class, ReclaimSlotUpgradePacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(24, SellGrimoireRelicPacket.class, SellGrimoireRelicPacket::encode, SellGrimoireRelicPacket::decode,
            IndexPacketGate.wrap(SellGrimoireRelicPacket.class, SellGrimoireRelicPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(25, PurchaseVillagerMarketPacket.class, PurchaseVillagerMarketPacket::encode, PurchaseVillagerMarketPacket::decode,
            IndexPacketGate.wrap(PurchaseVillagerMarketPacket.class, PurchaseVillagerMarketPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(26, RequestSlotUpgradeSnapshotPacket.class, RequestSlotUpgradeSnapshotPacket::encode, RequestSlotUpgradeSnapshotPacket::decode,
            IndexPacketGate.wrap(RequestSlotUpgradeSnapshotPacket.class, RequestSlotUpgradeSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(27, SlotUpgradeSnapshotPacket.class, SlotUpgradeSnapshotPacket::encode, SlotUpgradeSnapshotPacket::decode,
            IndexPacketGate.wrap(SlotUpgradeSnapshotPacket.class, SlotUpgradeSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(28, RequestVillagerMarketSnapshotPacket.class, RequestVillagerMarketSnapshotPacket::encode, RequestVillagerMarketSnapshotPacket::decode,
            IndexPacketGate.wrap(RequestVillagerMarketSnapshotPacket.class, RequestVillagerMarketSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(29, VillagerMarketSnapshotPacket.class, VillagerMarketSnapshotPacket::encode, VillagerMarketSnapshotPacket::decode,
            IndexPacketGate.wrap(VillagerMarketSnapshotPacket.class, VillagerMarketSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(30, RequestShopCatalogPacket.class, RequestShopCatalogPacket::encode, RequestShopCatalogPacket::decode,
            IndexPacketGate.wrap(RequestShopCatalogPacket.class, RequestShopCatalogPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(31, ShopCatalogSnapshotPacket.class, ShopCatalogSnapshotPacket::encode, ShopCatalogSnapshotPacket::decode,
            IndexPacketGate.wrap(ShopCatalogSnapshotPacket.class, ShopCatalogSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(32, ManageBuildPlanPacket.class, ManageBuildPlanPacket::encode, ManageBuildPlanPacket::decode,
            IndexPacketGate.wrap(ManageBuildPlanPacket.class, ManageBuildPlanPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(33, BuildPlanSnapshotPacket.class, BuildPlanSnapshotPacket::encode, BuildPlanSnapshotPacket::decode,
            IndexPacketGate.wrap(BuildPlanSnapshotPacket.class, BuildPlanSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(34, RequestEquipmentPlanningPacket.class, RequestEquipmentPlanningPacket::encode, RequestEquipmentPlanningPacket::decode,
            IndexPacketGate.wrap(RequestEquipmentPlanningPacket.class, RequestEquipmentPlanningPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(35, EquipmentPlanningSnapshotPacket.class, EquipmentPlanningSnapshotPacket::encode, EquipmentPlanningSnapshotPacket::decode,
            IndexPacketGate.wrap(EquipmentPlanningSnapshotPacket.class, EquipmentPlanningSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(36, ManageResearchContractsPacket.class, ManageResearchContractsPacket::encode, ManageResearchContractsPacket::decode,
            IndexPacketGate.wrap(ManageResearchContractsPacket.class, ManageResearchContractsPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(37, ResearchContractsSnapshotPacket.class, ResearchContractsSnapshotPacket::encode, ResearchContractsSnapshotPacket::decode,
            IndexPacketGate.wrap(ResearchContractsSnapshotPacket.class, ResearchContractsSnapshotPacket::handle), java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(38,RequestTradeJournalPacket.class,RequestTradeJournalPacket::encode,RequestTradeJournalPacket::decode,
            IndexPacketGate.wrap(RequestTradeJournalPacket.class, RequestTradeJournalPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(39,TradeJournalSnapshotPacket.class,TradeJournalSnapshotPacket::encode,TradeJournalSnapshotPacket::decode,
            IndexPacketGate.wrap(TradeJournalSnapshotPacket.class, TradeJournalSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(40,ManageWishlistPacket.class,ManageWishlistPacket::encode,ManageWishlistPacket::decode,
            IndexPacketGate.wrap(ManageWishlistPacket.class, ManageWishlistPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(41,WishlistSnapshotPacket.class,WishlistSnapshotPacket::encode,WishlistSnapshotPacket::decode,
            IndexPacketGate.wrap(WishlistSnapshotPacket.class, WishlistSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(42,ManageCartographyPacket.class,ManageCartographyPacket::encode,ManageCartographyPacket::decode,
            IndexPacketGate.wrap(ManageCartographyPacket.class, ManageCartographyPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(43,CartographySnapshotPacket.class,CartographySnapshotPacket::encode,CartographySnapshotPacket::decode,
            IndexPacketGate.wrap(CartographySnapshotPacket.class, CartographySnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(44,RequestHeldAppraisalPacket.class,RequestHeldAppraisalPacket::encode,RequestHeldAppraisalPacket::decode,
            IndexPacketGate.wrap(RequestHeldAppraisalPacket.class, RequestHeldAppraisalPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(45,RequestSpellNotebookPacket.class,RequestSpellNotebookPacket::encode,RequestSpellNotebookPacket::decode,
            IndexPacketGate.wrap(RequestSpellNotebookPacket.class, RequestSpellNotebookPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(46,SpellNotebookSnapshotPacket.class,SpellNotebookSnapshotPacket::encode,SpellNotebookSnapshotPacket::decode,
            IndexPacketGate.wrap(SpellNotebookSnapshotPacket.class, SpellNotebookSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(47,RequestSpellPlanGuidePacket.class,RequestSpellPlanGuidePacket::encode,RequestSpellPlanGuidePacket::decode,
            IndexPacketGate.wrap(RequestSpellPlanGuidePacket.class, RequestSpellPlanGuidePacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(48,SpellPlanGuideSnapshotPacket.class,SpellPlanGuideSnapshotPacket::encode,SpellPlanGuideSnapshotPacket::decode,
            IndexPacketGate.wrap(SpellPlanGuideSnapshotPacket.class, SpellPlanGuideSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(49,RequestResearchTrophiesPacket.class,RequestResearchTrophiesPacket::encode,RequestResearchTrophiesPacket::decode,
            IndexPacketGate.wrap(RequestResearchTrophiesPacket.class, RequestResearchTrophiesPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(50,ResearchTrophiesSnapshotPacket.class,ResearchTrophiesSnapshotPacket::encode,ResearchTrophiesSnapshotPacket::decode,
            IndexPacketGate.wrap(ResearchTrophiesSnapshotPacket.class, ResearchTrophiesSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(51,RequestOwnedAppraisalCatalogPacket.class,RequestOwnedAppraisalCatalogPacket::encode,RequestOwnedAppraisalCatalogPacket::decode,
            IndexPacketGate.wrap(RequestOwnedAppraisalCatalogPacket.class, RequestOwnedAppraisalCatalogPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(52,OwnedAppraisalSnapshotPacket.class,OwnedAppraisalSnapshotPacket::encode,OwnedAppraisalSnapshotPacket::decode,
            IndexPacketGate.wrap(OwnedAppraisalSnapshotPacket.class, OwnedAppraisalSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(53,RequestOwnedAppraisalPacket.class,RequestOwnedAppraisalPacket::encode,RequestOwnedAppraisalPacket::decode,
            IndexPacketGate.wrap(RequestOwnedAppraisalPacket.class, RequestOwnedAppraisalPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(54,RequestPersonalPlacesPacket.class,RequestPersonalPlacesPacket::encode,RequestPersonalPlacesPacket::decode,
            IndexPacketGate.wrap(RequestPersonalPlacesPacket.class, RequestPersonalPlacesPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(55,PersonalPlacesSnapshotPacket.class,PersonalPlacesSnapshotPacket::encode,PersonalPlacesSnapshotPacket::decode,
            IndexPacketGate.wrap(PersonalPlacesSnapshotPacket.class, PersonalPlacesSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(56,RequestSharedLibraryPacket.class,RequestSharedLibraryPacket::encode,RequestSharedLibraryPacket::decode,
            IndexPacketGate.wrap(RequestSharedLibraryPacket.class, RequestSharedLibraryPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(57,SharedLibrarySnapshotPacket.class,SharedLibrarySnapshotPacket::encode,SharedLibrarySnapshotPacket::decode,
            IndexPacketGate.wrap(SharedLibrarySnapshotPacket.class, SharedLibrarySnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(58,RequestMarketReputationPacket.class,RequestMarketReputationPacket::encode,RequestMarketReputationPacket::decode,
            IndexPacketGate.wrap(RequestMarketReputationPacket.class, RequestMarketReputationPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(59,MarketReputationSnapshotPacket.class,MarketReputationSnapshotPacket::encode,MarketReputationSnapshotPacket::decode,
            IndexPacketGate.wrap(MarketReputationSnapshotPacket.class, MarketReputationSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(60,RequestResearchLeadsPacket.class,RequestResearchLeadsPacket::encode,RequestResearchLeadsPacket::decode,
            IndexPacketGate.wrap(RequestResearchLeadsPacket.class, RequestResearchLeadsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(61,ResearchLeadsSnapshotPacket.class,ResearchLeadsSnapshotPacket::encode,ResearchLeadsSnapshotPacket::decode,
            IndexPacketGate.wrap(ResearchLeadsSnapshotPacket.class, ResearchLeadsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(62,RequestBestiaryPacket.class,RequestBestiaryPacket::encode,RequestBestiaryPacket::decode,
            IndexPacketGate.wrap(RequestBestiaryPacket.class, RequestBestiaryPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(63,BestiarySnapshotPacket.class,BestiarySnapshotPacket::encode,BestiarySnapshotPacket::decode,
            IndexPacketGate.wrap(BestiarySnapshotPacket.class, BestiarySnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(64,RequestArtifactRestorationPacket.class,RequestArtifactRestorationPacket::encode,RequestArtifactRestorationPacket::decode,
            IndexPacketGate.wrap(RequestArtifactRestorationPacket.class, RequestArtifactRestorationPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(65,ArtifactRestorationSnapshotPacket.class,ArtifactRestorationSnapshotPacket::encode,ArtifactRestorationSnapshotPacket::decode,
            IndexPacketGate.wrap(ArtifactRestorationSnapshotPacket.class, ArtifactRestorationSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(66,RequestSpecialOrderPacket.class,RequestSpecialOrderPacket::encode,RequestSpecialOrderPacket::decode,
            IndexPacketGate.wrap(RequestSpecialOrderPacket.class, RequestSpecialOrderPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(67,SpecialOrderSnapshotPacket.class,SpecialOrderSnapshotPacket::encode,SpecialOrderSnapshotPacket::decode,
            IndexPacketGate.wrap(SpecialOrderSnapshotPacket.class, SpecialOrderSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(68,RequestArcaneCaseFilesPacket.class,RequestArcaneCaseFilesPacket::encode,RequestArcaneCaseFilesPacket::decode,
            IndexPacketGate.wrap(RequestArcaneCaseFilesPacket.class, RequestArcaneCaseFilesPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(69,ArcaneCaseFilesSnapshotPacket.class,ArcaneCaseFilesSnapshotPacket::encode,ArcaneCaseFilesSnapshotPacket::decode,
            IndexPacketGate.wrap(ArcaneCaseFilesSnapshotPacket.class, ArcaneCaseFilesSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(70,RequestPracticalTrialsPacket.class,RequestPracticalTrialsPacket::encode,RequestPracticalTrialsPacket::decode,
            IndexPacketGate.wrap(RequestPracticalTrialsPacket.class, RequestPracticalTrialsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(71,PracticalTrialsSnapshotPacket.class,PracticalTrialsSnapshotPacket::encode,PracticalTrialsSnapshotPacket::decode,
            IndexPacketGate.wrap(PracticalTrialsSnapshotPacket.class, PracticalTrialsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(72,RequestTrainingChamberPacket.class,RequestTrainingChamberPacket::encode,RequestTrainingChamberPacket::decode,
            IndexPacketGate.wrap(RequestTrainingChamberPacket.class, RequestTrainingChamberPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(73,TrainingChamberSnapshotPacket.class,TrainingChamberSnapshotPacket::encode,TrainingChamberSnapshotPacket::decode,
            IndexPacketGate.wrap(TrainingChamberSnapshotPacket.class, TrainingChamberSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(74,RequestCooperativeContractsPacket.class,RequestCooperativeContractsPacket::encode,RequestCooperativeContractsPacket::decode,
            IndexPacketGate.wrap(RequestCooperativeContractsPacket.class, RequestCooperativeContractsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(75,CooperativeContractsSnapshotPacket.class,CooperativeContractsSnapshotPacket::encode,CooperativeContractsSnapshotPacket::decode,
            IndexPacketGate.wrap(CooperativeContractsSnapshotPacket.class, CooperativeContractsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(76,RequestMentorshipPacket.class,RequestMentorshipPacket::encode,RequestMentorshipPacket::decode,
            IndexPacketGate.wrap(RequestMentorshipPacket.class, RequestMentorshipPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(77,MentorshipSnapshotPacket.class,MentorshipSnapshotPacket::encode,MentorshipSnapshotPacket::decode,
            IndexPacketGate.wrap(MentorshipSnapshotPacket.class, MentorshipSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(90,RequestDiscoveryLibraryPacket.class,RequestDiscoveryLibraryPacket::encode,RequestDiscoveryLibraryPacket::decode,IndexPacketGate.wrap(RequestDiscoveryLibraryPacket.class, RequestDiscoveryLibraryPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(91,DiscoveryLibrarySnapshotPacket.class,DiscoveryLibrarySnapshotPacket::encode,DiscoveryLibrarySnapshotPacket::decode,IndexPacketGate.wrap(DiscoveryLibrarySnapshotPacket.class, DiscoveryLibrarySnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(88,RequestExpeditionJourneyPacket.class,RequestExpeditionJourneyPacket::encode,RequestExpeditionJourneyPacket::decode,IndexPacketGate.wrap(RequestExpeditionJourneyPacket.class, RequestExpeditionJourneyPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(89,ExpeditionJourneySnapshotPacket.class,ExpeditionJourneySnapshotPacket::encode,ExpeditionJourneySnapshotPacket::decode,IndexPacketGate.wrap(ExpeditionJourneySnapshotPacket.class, ExpeditionJourneySnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(86,RequestPlanGearPacket.class,RequestPlanGearPacket::encode,RequestPlanGearPacket::decode,IndexPacketGate.wrap(RequestPlanGearPacket.class, RequestPlanGearPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(87,PlanGearSnapshotPacket.class,PlanGearSnapshotPacket::encode,PlanGearSnapshotPacket::decode,IndexPacketGate.wrap(PlanGearSnapshotPacket.class, PlanGearSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(84,RequestSupportLessonsPacket.class,RequestSupportLessonsPacket::encode,RequestSupportLessonsPacket::decode,IndexPacketGate.wrap(RequestSupportLessonsPacket.class, RequestSupportLessonsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(85,SupportLessonsSnapshotPacket.class,SupportLessonsSnapshotPacket::encode,SupportLessonsSnapshotPacket::decode,IndexPacketGate.wrap(SupportLessonsSnapshotPacket.class, SupportLessonsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(82,RequestNotebookInteractionsPacket.class,RequestNotebookInteractionsPacket::encode,RequestNotebookInteractionsPacket::decode,IndexPacketGate.wrap(RequestNotebookInteractionsPacket.class, RequestNotebookInteractionsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(83,NotebookInteractionsSnapshotPacket.class,NotebookInteractionsSnapshotPacket::encode,NotebookInteractionsSnapshotPacket::decode,IndexPacketGate.wrap(NotebookInteractionsSnapshotPacket.class, NotebookInteractionsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(80,RequestBuildOverviewPacket.class,RequestBuildOverviewPacket::encode,RequestBuildOverviewPacket::decode,
            IndexPacketGate.wrap(RequestBuildOverviewPacket.class, RequestBuildOverviewPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(81,BuildOverviewSnapshotPacket.class,BuildOverviewSnapshotPacket::encode,BuildOverviewSnapshotPacket::decode,
            IndexPacketGate.wrap(BuildOverviewSnapshotPacket.class, BuildOverviewSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(78,RequestPlanMaterialsPacket.class,RequestPlanMaterialsPacket::encode,RequestPlanMaterialsPacket::decode,
            IndexPacketGate.wrap(RequestPlanMaterialsPacket.class, RequestPlanMaterialsPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(79,PlanMaterialsSnapshotPacket.class,PlanMaterialsSnapshotPacket::encode,PlanMaterialsSnapshotPacket::decode,
            IndexPacketGate.wrap(PlanMaterialsSnapshotPacket.class, PlanMaterialsSnapshotPacket::handle),java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
      }
   }
}
