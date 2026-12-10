package com.blueeyespark.schoolequipment.research;
import com.blueeyespark.schoolequipment.storage.BookServices;
import java.util.*;
import net.minecraft.world.item.*;
/** Exhaustive player-facing Index catalogue. Archive/Progress casting remains outside this catalogue. */
public enum IndexFeature {
   OVERVIEW("Overview","",0),
   SOURCE_LIBRARY("Source Library","",25 ,c(Items.PAPER,2),c(Items.AMETHYST_SHARD,1)),
   CASTING_LOADOUT("Casting Loadout","",25 ,c(Items.PAPER,2),c(Items.AMETHYST_SHARD,1)),
   STATISTICS("Statistics","",25 ,c(Items.PAPER,2),c(Items.AMETHYST_SHARD,1)),
   INSIGHT_SHOP("Insight Shop","",100 ,c(Items.EMERALD,1),c(Items.AMETHYST_SHARD,4)),
   SPELL_ARCHIVE("Spell Archive","",25 ,c(Items.PAPER,2),c(Items.AMETHYST_SHARD,1)),
   ADVANCEMENT("Advancement","",25 ,c(Items.PAPER,2),c(Items.AMETHYST_SHARD,1)),
   RELIC_LEDGER("Relic Ledger","",75 ,c(Items.AMETHYST_SHARD,4)),
   FIELD_NOTES("Field Notes","",75 ,c(Items.PAPER,4),c(Items.AMETHYST_SHARD,2)),
   BESTIARY("Observed Bestiary","FIELD_NOTES",100 ,c(Items.SPYGLASS,1),c(Items.AMETHYST_SHARD,2)),
   CASE_FILES("Arcane Case Files","FIELD_NOTES",125 ,c(Items.BOOK,1),c(Items.AMETHYST_SHARD,4)),
   LEADS("Rumors & Leads","FIELD_NOTES",75 ,c(Items.PAPER,4),c(Items.AMETHYST_SHARD,2)),
   PLACES("My Places","FIELD_NOTES",75 ,c(Items.MAP,1),c(Items.AMETHYST_SHARD,2)),
   EXPEDITIONS("Expeditions","FIELD_NOTES",200 ,c(Items.COMPASS,1),c(Items.AMETHYST_SHARD,8)),
   CONTRACTS("Research Contracts","FIELD_NOTES",100 ,c(Items.BOOK,1),c(Items.AMETHYST_SHARD,4)),
   TRIALS("Practical Trials","CONTRACTS",150 ,c(Items.TARGET,1),c(Items.AMETHYST_SHARD,4)),
   TRAINING("Training Chamber","TRIALS",200 ,c(Items.TARGET,1),c(Items.IRON_INGOT,4),c(Items.AMETHYST_SHARD,4)),
   COOPERATIVE("Cooperative Research","CONTRACTS",200 ,c(Items.BOOK,2),c(Items.AMETHYST_SHARD,8)),
   MENTORSHIP("Mentorship","COOPERATIVE",250 ,c(Items.EXPERIENCE_BOTTLE,1),c(Items.AMETHYST_SHARD,8)),
   STORAGE("Arcane Storage","",0),
   NOTEBOOK("Spell Notebook","",75 ,c(Items.BOOK,1),c(Items.AMETHYST_SHARD,2)),
   SHARED_LIBRARY("Shared Library","NOTEBOOK",150 ,c(Items.BOOKSHELF,1),c(Items.AMETHYST_SHARD,4)),
   APPRAISAL("Relic Appraisal","RELIC_LEDGER",100 ,c(Items.AMETHYST_SHARD,8),c(Items.PAPER,2)),
   RESTORATION("Artifact Restoration","APPRAISAL",250 ,c(Items.ANVIL,1),c(Items.AMETHYST_SHARD,8)),
   SHOWCASE("Showcase","TROPHIES",75 ,c(Items.ITEM_FRAME,1),c(Items.AMETHYST_SHARD,2)),
   TROPHIES("Trophies & Titles","CONTRACTS",50 ,c(Items.PAPER,4),c(Items.AMETHYST_SHARD,2)),
   BUILD_PLANNING("Build Planning","",100 ,c(Items.PAPER,8),c(Items.AMETHYST_SHARD,4)),
   VILLAGER_MARKET("Villager Market","INSIGHT_SHOP",100 ,c(Items.EMERALD,4),c(Items.AMETHYST_SHARD,4)),
   RELIC_ORDERS("Relic Orders","INSIGHT_SHOP",0),
   WISHLIST("Wishlist & Restocks","INSIGHT_SHOP",50 ,c(Items.PAPER,4),c(Items.AMETHYST_SHARD,2)),
   SPECIAL_ORDERS("Special Orders","RELIC_ORDERS",150 ,c(Items.EMERALD,2),c(Items.AMETHYST_SHARD,4)),
   TRADE_JOURNAL("Trade & Price Journal","INSIGHT_SHOP",0),
   BARTER("Barter Planner","VILLAGER_MARKET",0),
   REPUTATION("Market Reputation","INSIGHT_SHOP",0),
   RECLAIM("Reclaim & Slot Undo","INSIGHT_SHOP",0),
   ORB_PLANNER("Upgrade Route Planner","EQUIPMENT_COMPARE",100 ,c(Items.AMETHYST_SHARD,8)),
   EQUIPMENT_COMPARE("Equipment Comparison","BUILD_PLANNING",75 ,c(Items.IRON_INGOT,4),c(Items.AMETHYST_SHARD,2)),
   ACQUISITION("Acquisition Planner","BUILD_PLANNING",0),
   FURNACE("Furnace Workspace","STORAGE",250,c(Items.FURNACE,1),c(Items.IRON_INGOT,4),c(Items.AMETHYST_SHARD,4)),
   UNCRAFTING("Uncrafting Workspace","STORAGE",400,c(Items.CRAFTING_TABLE,1),c(Items.DIAMOND,1),c(Items.AMETHYST_SHARD,8)),
   GRINDSTONE("Enchantment Recovery","STORAGE",500,c(Items.GRINDSTONE,1),c(Items.BOOK,4),c(Items.AMETHYST_SHARD,8)),
   STONECUTTER("Stonecutter Workspace","STORAGE",200,c(Items.STONECUTTER,1),c(Items.IRON_INGOT,4),c(Items.AMETHYST_SHARD,4)),
   ENCHANTING("Enchanting Workspace","STORAGE",650,c(Items.ENCHANTING_TABLE,1),c(Items.AMETHYST_SHARD,4)),
   CARTOGRAPHY("Cartography Workspace","STORAGE",150,c(Items.CARTOGRAPHY_TABLE,1),c(Items.AMETHYST_SHARD,4)),
   LOOM("Loom Workspace","STORAGE",150,c(Items.LOOM,1),c(Items.AMETHYST_SHARD,4)),
   BLAST_FURNACE("Blast Furnace Workspace","STORAGE",300,c(Items.BLAST_FURNACE,1),c(Items.AMETHYST_SHARD,4)),
   SMOKER("Smoker Workspace","STORAGE",250,c(Items.SMOKER,1),c(Items.AMETHYST_SHARD,4)),
   BREWING("Brewing Workspace","STORAGE",500,c(Items.BREWING_STAND,1),c(Items.AMETHYST_SHARD,4)),
   CAMPFIRE("Campfire Workspace","STORAGE",150,c(Items.CAMPFIRE,1),c(Items.AMETHYST_SHARD,4)),
   COMPOSTER("Composter Workspace","STORAGE",100,c(Items.COMPOSTER,1),c(Items.AMETHYST_SHARD,4));
   private static final IndexFeature[] ALL=values();
   private final String title,parent;private final int insight;private final List<BookServices.Cost> costs;
   IndexFeature(String title,String parent,int insight,BookServices.Cost...costs){this.title=title;this.parent=parent;this.insight=insight;this.costs=List.of(costs);}
   private static BookServices.Cost c(Item item,int count){return new BookServices.Cost(item,count);}
   public String title(){return title;}public IndexFeature parent(){return parent.isEmpty()?null:valueOf(parent);}public int insight(){return insight;}public List<BookServices.Cost> costs(){return costs;}public boolean automatic(){return insight==0;}public long bit(){return 1L<<ordinal();}
   public static IndexFeature sidebar(int index){return index>=0&&index<27?ALL[index]:null;}
   public static long validBits(){return (1L<<ALL.length)-1;}
   public static long effective(long paid){long value=paid;for(int pass=0;pass<ALL.length;pass++){long before=value;for(var f:ALL)if(f.automatic()&&(f.parent()==null||(value&f.parent().bit())!=0))value|=f.bit();if(value==before)break;}return value;}
   public static IndexFeature packet(Class<?> type){return switch(type.getSimpleName()){
      case "UnlockGrimoireSpellPacket"->INSIGHT_SHOP;
      case "ArchiveRequestPacket"->STORAGE;
      case "ArchiveUpgradeRequestPacket"->STORAGE;
      case "RequestBookStoragePacket"->STORAGE;
      case "RequestFieldResearchSnapshotPacket"->FIELD_NOTES;
      case "RequestResearchLedgerSnapshotPacket"->FIELD_NOTES;
      case "RequestArcaneAdversarySnapshotPacket"->FIELD_NOTES;
      case "RequestCompatibilitySnapshotPacket"->RELIC_LEDGER;
      case "PurchaseGrimoireRelicPacket"->RELIC_ORDERS;
      case "PurchaseGrimoireCommissionPacket"->RELIC_ORDERS;
      case "ReclaimSlotUpgradePacket"->RECLAIM;
      case "SellGrimoireRelicPacket"->RECLAIM;
      case "PurchaseVillagerMarketPacket"->VILLAGER_MARKET;
      case "RequestSlotUpgradeSnapshotPacket"->RECLAIM;
      case "RequestVillagerMarketSnapshotPacket"->VILLAGER_MARKET;
      case "RequestShopCatalogPacket"->INSIGHT_SHOP;
      case "ManageBuildPlanPacket"->BUILD_PLANNING;
      case "RequestEquipmentPlanningPacket"->EQUIPMENT_COMPARE;
      case "ManageResearchContractsPacket"->CONTRACTS;
      case "RequestTradeJournalPacket"->TRADE_JOURNAL;
      case "ManageWishlistPacket"->WISHLIST;
      case "ManageCartographyPacket"->PLACES;
      case "RequestHeldAppraisalPacket"->APPRAISAL;
      case "RequestSpellNotebookPacket"->NOTEBOOK;
      case "RequestSpellPlanGuidePacket"->ACQUISITION;
      case "RequestResearchTrophiesPacket"->TROPHIES;
      case "RequestOwnedAppraisalCatalogPacket"->APPRAISAL;
      case "RequestOwnedAppraisalPacket"->APPRAISAL;
      case "RequestPersonalPlacesPacket"->PLACES;
      case "RequestSharedLibraryPacket"->SHARED_LIBRARY;
      case "RequestMarketReputationPacket"->REPUTATION;
      case "RequestResearchLeadsPacket"->LEADS;
      case "RequestBestiaryPacket"->BESTIARY;
      case "RequestArtifactRestorationPacket"->RESTORATION;
      case "RequestSpecialOrderPacket"->SPECIAL_ORDERS;
      case "RequestArcaneCaseFilesPacket"->CASE_FILES;
      case "RequestPracticalTrialsPacket"->TRIALS;
      case "RequestTrainingChamberPacket"->TRAINING;
      case "RequestCooperativeContractsPacket"->COOPERATIVE;
      case "RequestMentorshipPacket"->MENTORSHIP;
      case "RequestDiscoveryLibraryPacket"->SOURCE_LIBRARY;
      case "RequestExpeditionJourneyPacket"->EXPEDITIONS;
      case "RequestPlanGearPacket"->BUILD_PLANNING;
      case "RequestSupportLessonsPacket"->TRIALS;
      case "RequestNotebookInteractionsPacket"->NOTEBOOK;
      case "RequestBuildOverviewPacket"->BUILD_PLANNING;
      case "RequestPlanMaterialsPacket"->BUILD_PLANNING;
      default->null;
   };}
   public static IndexFeature screen(String name){return switch(name){
      case "CompactGrimoireIndexScreen"->OVERVIEW;
      case "CompactLoadoutScreen"->CASTING_LOADOUT;
      case "CompactSourceLibraryScreen"->SOURCE_LIBRARY;
      case "CompactStatisticsScreen"->STATISTICS;
      case "CompactShopScreen"->INSIGHT_SHOP;
      case "CompactSpellArchiveScreen"->SPELL_ARCHIVE;
      case "CompactAdvancementScreen"->ADVANCEMENT;
      case "CompactRelicLedgerScreen"->RELIC_LEDGER;
      case "CompactFieldNotesScreen"->FIELD_NOTES;
      case "ArcaneCaseFilesScreen"->CASE_FILES;
      case "ArtifactRestorationScreen"->RESTORATION;
      case "BarterPlanningScreen"->BARTER;
      case "BookStorageScreen"->STORAGE;
      case "BuildOverviewScreen"->BUILD_PLANNING;
      case "BuildPlanningScreen"->BUILD_PLANNING;
      case "BuildTargetPickerScreen"->BUILD_PLANNING;
      case "CartographyScreen"->PLACES;
      case "CooperativeContractsScreen"->COOPERATIVE;
      case "DiscoveryLibraryScreen"->SOURCE_LIBRARY;
      case "EquipmentPlanningScreen"->EQUIPMENT_COMPARE;
      case "ExpeditionJourneyScreen"->EXPEDITIONS;
      case "GrimoireShowcaseScreen"->SHOWCASE;
      case "MarketReputationScreen"->REPUTATION;
      case "MentorshipScreen"->MENTORSHIP;
      case "NotebookInteractionsScreen"->NOTEBOOK;
      case "ObservedBestiaryScreen"->BESTIARY;
      case "OrbGoalPickerScreen"->ORB_PLANNER;
      case "OwnedAppraisalScreen"->APPRAISAL;
      case "PersonalPlacesScreen"->PLACES;
      case "PlanGearScreen"->BUILD_PLANNING;
      case "PlanMaterialsScreen"->BUILD_PLANNING;
      case "PracticalTrialsScreen"->TRIALS;
      case "ResearchContractsScreen"->CONTRACTS;
      case "ResearchLeadsScreen"->LEADS;
      case "ResearchTrophiesScreen"->TROPHIES;
      case "SavedPlanBrowserScreen"->BUILD_PLANNING;
      case "SharedLibraryEntryScreen"->SHARED_LIBRARY;
      case "SharedLibraryScreen"->SHARED_LIBRARY;
      case "SpecialOrdersScreen"->SPECIAL_ORDERS;
      case "SpellNotebookScreen"->NOTEBOOK;
      case "SpellPlanGuideScreen"->ACQUISITION;
      case "SupportLessonsScreen"->TRIALS;
      case "TradeJournalScreen"->TRADE_JOURNAL;
      case "TrainingChamberScreen"->TRAINING;
      case "WishlistScreen"->WISHLIST;
      default->null;
   };}
}
