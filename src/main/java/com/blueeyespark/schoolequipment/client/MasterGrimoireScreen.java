package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.LoadoutProfileLayout;
import com.blueeyespark.schoolequipment.grimoire.LedgerServiceLayout;
import com.blueeyespark.schoolequipment.grimoire.InsightEconomy;
import com.blueeyespark.schoolequipment.grimoire.GrimoireUpgradeMaterials;
import com.blueeyespark.schoolequipment.grimoire.SpellAcquisitionProfile;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.SpellProvenanceLedger;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLoadoutProfiles;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop;
import com.blueeyespark.schoolequipment.grimoire.GrimoireShopCatalog;
import com.blueeyespark.schoolequipment.grimoire.GrimoireShopTransactions;
import com.blueeyespark.schoolequipment.network.RequestShopCatalogPacket;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.compat.ArtificersAlmanacResearchBridge;
import com.blueeyespark.schoolequipment.compat.SpellAtlasCompatibility;
import com.blueeyespark.schoolequipment.compat.SpellCodexClientBridge;
import com.blueeyespark.schoolequipment.compat.SpellCodexCompatibility;
import com.blueeyespark.schoolequipment.compat.CompatibilityConflictEngine;
import com.blueeyespark.schoolequipment.compat.MagicCompatibilityCatalog;
import com.blueeyespark.schoolequipment.compat.CompatibilityIntegrationProfiles;
import com.blueeyespark.schoolequipment.compat.ExternalResearchCompatibility;
import com.blueeyespark.schoolequipment.network.ArcaneHorizonsNetwork;
import com.blueeyespark.schoolequipment.network.SetGrimoireSchoolPacket;
import com.blueeyespark.schoolequipment.network.ToggleGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.ReorderGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.UpgradeGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.UnlockGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.RefundGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.FavouriteGrimoireSpellPacket;
import com.blueeyespark.schoolequipment.network.RequestFieldResearchSnapshotPacket;
import com.blueeyespark.schoolequipment.network.RequestResearchLedgerSnapshotPacket;
import com.blueeyespark.schoolequipment.network.RequestArcaneAdversarySnapshotPacket;
import com.blueeyespark.schoolequipment.network.RequestCompatibilitySnapshotPacket;
import com.blueeyespark.schoolequipment.network.CompatibilitySnapshotPacket;
import com.blueeyespark.schoolequipment.network.PurchaseGrimoireRelicPacket;
import com.blueeyespark.schoolequipment.network.PurchaseGrimoireCommissionPacket;
import com.blueeyespark.schoolequipment.network.ReclaimSlotUpgradePacket;
import com.blueeyespark.schoolequipment.network.RequestSlotUpgradeSnapshotPacket;
import com.blueeyespark.schoolequipment.network.SellGrimoireRelicPacket;
import com.blueeyespark.schoolequipment.network.PurchaseVillagerMarketPacket;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCommissionShop;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import com.blueeyespark.schoolequipment.item.SlotUpgradeReclamation;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import com.blueeyespark.schoolequipment.network.ManageLoadoutProfilePacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.BookSchoolHints;
import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.grimoire.SourcePresentation;
import com.blueeyespark.schoolequipment.grimoire.SourceLibraryCatalog;
import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.item.ISpellbook;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/** Original two-page interface implementing the Master Grimoire fusion design. */
public final class MasterGrimoireScreen extends Screen {
   private static final int BOOK_W = 392, BOOK_H = 286, ROW_H = 25, ARCHIVE_ROW_W = 174;
   private static final int SHOP_SEARCH_W = 384, SHOP_SEARCH_H = 21;
   private static final int LEDGER_TABS_Y = 53, LEDGER_LIST_Y = 119;
   private static final int LEDGER_ROW_HEIGHT = 42, LEDGER_ROW_STRIDE = 46, LEDGER_VISIBLE_ROWS = 5;
   private static final int LEDGER_LIST_HEIGHT = LEDGER_ROW_STRIDE * (LEDGER_VISIBLE_ROWS - 1) + LEDGER_ROW_HEIGHT;
   private static final ResourceLocation ATLAS_ORNAMENTS = new ResourceLocation("school_equipment_complements", "textures/gui/master_grimoire_ornaments.png");
   // Inventory synchronization may replace the ItemStack instance while this screen is
   // open.  Keep this reference rebindable or the UI continues reading an abandoned copy.
   private ItemStack master;
   private final UUID bookId;
   private final List<ResourceLocation> schools = new ArrayList<>();
   private final Set<ResourceLocation> equipped = new LinkedHashSet<>();
   private List<ResourceLocation> circleSlots = new ArrayList<>(Collections.nCopies(10, null));
   private ResourceLocation school, selected, selectedSource, selectedAlmanacItem;
   private List<Map.Entry<ResourceLocation, Integer>> spells = List.of();
   private EditBox search;
   private EditBox exchangeSearch;
   private Button previousPageButton;
   private Button nextPageButton;
   private boolean masteryView;
   private boolean guideView;
   private Screen indexBookReturn;
   private boolean openCompactIndexOnTick;
   private int selectedCircleSlot = -1;
   private int profileStart,profilePaintRevision=-1,profileDeleteRevision=-1,profileCountBeforeSave=-1;
   private UUID profileDeleteId;
   private List<GrimoireLoadoutProfiles.Profile> paintedProfiles=List.of();
   private int previewLevel = 1;
   private int archiveFilter;
   private int rarityFilter = -1;
   private int namespaceFilter;
   private int shopSort;
   private int exchangeSort;
   private UUID checkoutToken = GrimoireShopTransactions.NO_TOKEN;
   private boolean shopCatalogReceived;
   private List<GrimoireRelicShop.Offer> shopRelicSnapshot = List.of();
   private List<GrimoireCommissionShop.Offer> shopCommissionSnapshot = List.of();
   private final Map<ResourceLocation,GrimoireShopCatalog.Inscription> shopInscriptionQuotes = new HashMap<>();
   private final GrimoireShopCatalog.Assembler shopCatalogAssembler = new GrimoireShopCatalog.Assembler();
   private boolean relicShop;
   private boolean villagerShop;
   private int villagerProfession;
   /** Server snapshots only: rendering and scroll/search never invoke trade factories. */
   private final Map<ResourceLocation, List<VillagerInsightMarket.Entry>> villagerOfferCache = new HashMap<>();
   private final com.blueeyespark.schoolequipment.grimoire.BarterOfferSelection.Page paintedMarket = new com.blueeyespark.schoolequipment.grimoire.BarterOfferSelection.Page();
   private final com.blueeyespark.schoolequipment.grimoire.WishAvailabilityTracker wishAvailability = new com.blueeyespark.schoolequipment.grimoire.WishAvailabilityTracker();
   private com.blueeyespark.schoolequipment.grimoire.GrimoireWishlist.Snapshot wishlist;
   private UUID wishlistRequestId;
   private UUID trophyTitleRequest;
   private int trophyTitleTicks;
   private String earnedTitle="";
   public void applyResearchTrophies(com.blueeyespark.schoolequipment.network.ResearchTrophiesSnapshotPacket packet){
      if(!packet.matches(bookId,trophyTitleRequest))return;
      trophyTitleRequest=null;trophyTitleTicks=0;
      earnedTitle=packet.selectedBadge()==null?"":packet.selectedBadge().title();
      BookCoverTheme.confirmed(packet.selectedCover());BookAdornmentTheme.confirmed(packet.selectedBookmark(),packet.display());
   }
   private void requestTrophyTitle(){
      if(!ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.TROPHIES))return;
      trophyTitleRequest=UUID.randomUUID();trophyTitleTicks=60;
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new com.blueeyespark.schoolequipment.network.RequestResearchTrophiesPacket(bookId,trophyTitleRequest));
   }
   @Override public void removed(){trophyTitleRequest=null;trophyTitleTicks=0;earnedTitle="";profileDeleteId=null;profileCountBeforeSave=-1;paintedProfiles=List.of();super.removed();}
   private boolean relicCommissions;
   private boolean relicReturns;
   private boolean relicReturnSlots;
   private List<SlotUpgradeReclamation.Entry> slotUpgradeSnapshot = List.of();
   private boolean slotSnapshotReceived;
   private int slotSnapshotTicks;
   private int relicKindFilter;
   private int relicProviderFilter;
   private int almanacPage;
   private int guidePage;
   private int atlasSection;
   private boolean fieldLedgerView;
   private boolean fieldAdversaryView;
   private int fieldSnapshotTicks;
   private int ledgerDomain = -1;
   private final int[] atlasScroll = new int[9];
   private boolean draggingAtlasScrollbar;
   private int indexNavigationOffset, indexNavigationGrab;
   private boolean draggingIndexNavigation;
   private int atlasScrollbarGrabOffset;
   private int scroll, left, top;
   private int lastRevision;
   private int pendingTicks;
   private String pendingAction = "";

   public MasterGrimoireScreen(ItemStack master) {
      super(Component.translatable("screen.school_equipment_complements.master_grimoire"));
      this.master = master;
      this.bookId = GrimoireData.bookId(master);
      this.lastRevision = GrimoireData.revision(master);
      schools.addAll(GrimoireData.schools(master));
      school = GrimoireData.activeSchool(master);
      if (!schools.contains(school)) school = schools.isEmpty() ? null : schools.get(0);
   }

   public boolean matches(UUID id) { return bookId.equals(id); }

   public void applyShopCatalog(GrimoireShopCatalog.Snapshot snapshot) {
      compactShopEpoch++;checkoutToken=snapshot.token(); shopRelicSnapshot=snapshot.relics(); shopCommissionSnapshot=snapshot.commissions();
      shopInscriptionQuotes.clear(); for(var quote:snapshot.inscriptions())shopInscriptionQuotes.put(quote.spell(),quote);
      shopCatalogReceived=true;
   }

   public void applyShopCatalogChunk(UUID id,int part,int parts,GrimoireShopCatalog.Snapshot snapshot) {
      shopCatalogAssembler.accept(id,part,parts,snapshot).ifPresent(this::applyShopCatalog);
   }

   private void requestShopCatalog() { if(!ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.INSIGHT_SHOP))return; ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestShopCatalogPacket(bookId)); }
   /** Child services can replace the live inventory book and rotate its checkout token. */
   public void resumeAfterShopService(){
      checkoutToken=GrimoireShopTransactions.NO_TOKEN;shopCatalogReceived=false;
      shopRelicSnapshot=List.of();shopCommissionSnapshot=List.of();shopInscriptionQuotes.clear();
      if(minecraft.player!=null)GrimoireLocator.findMaster(minecraft.player,bookId).ifPresent(book->applySnapshot(book,GrimoireData.revision(book)));
      // init() requests fresh catalogs after this screen becomes visible again.
   }
   public void openPlannedItemShop(ResourceLocation item) {openPlannedItemShop(item,indexBookReturn==null?new CompactGrimoireIndexScreen(this,bookId):indexBookReturn);}
   public void openPlannedItemShop(ResourceLocation item,Screen back) {
      if(!ClientIndexAccess.unlocked()){minecraft.setScreen(new IndexMilestoneScreen(back,bookId,false));return;}
      var feature=com.blueeyespark.schoolequipment.research.IndexFeature.RELIC_ORDERS;if(!ClientFeatureAccess.owned(feature)){minecraft.setScreen(new IndexFeatureUnlockScreen(back,bookId,feature,()->openPlannedItemShop(item,back)));return;}
      guideView=false;masteryView=false;minecraft.setScreen(new CompactShopScreen(this,back,bookId,1,item.toString()));
   }
   private int shopUnlockCost(AbstractSpell spell) {
      var quote=spell==null?null:shopInscriptionQuotes.get(spell.getSpellResource());
      return quote==null?0:quote.price();
   }

   /** Only school-specific workspaces expose the header's element selector. */
   private boolean showsAtlasElementSelector() {
      return atlasSection == 1 || atlasSection == 2 || atlasSection == 5 || atlasSection == 6;
   }

   public void applySlotSnapshot(List<SlotUpgradeReclamation.Entry> entries) {
      compactShopEpoch++;slotUpgradeSnapshot = List.copyOf(entries);
      slotSnapshotReceived = true;
   }

   private float bookScale() { return Math.min(1f, Math.min((width - 24) / (float)(BOOK_W + 16), (height - 24) / (float)(BOOK_H + 42))); }
   private int bookLeft() { return Math.round(width / bookScale() / 2f - BOOK_W / 2f); }
   private int bookTop() { return Math.round(height / bookScale() / 2f - (BOOK_H - 24) / 2f); }

   public void applySnapshot(ItemStack liveMaster, int revision) {
      this.master = liveMaster;
      if (revision >= lastRevision) {
         if(profileCountBeforeSave>=0){int count=GrimoireLoadoutProfiles.list(liveMaster).size();if(count>profileCountBeforeSave)profileStart=LoadoutProfileLayout.start(count-1,count);profileCountBeforeSave=-1;}
         profileDeleteId=null;paintedProfiles=List.of();
         lastRevision = revision;
         pendingTicks = 0;
         pendingAction = "";
      }
      schools.clear();
      schools.addAll(GrimoireData.schools(master));
      ResourceLocation active = GrimoireData.activeSchool(master);
      school = schools.contains(active) ? active : schools.isEmpty() ? null : schools.get(0);
      refresh();
   }

   @Override protected void init() {
      paintedMarket.clear();
      if(trophyTitleRequest==null){
         requestTrophyTitle();
      }
      String archiveQuery = search == null ? "" : search.getValue();
      String exchangeQuery = exchangeSearch == null ? "" : exchangeSearch.getValue();
      left = bookLeft(); top = bookTop();
      search = new GrimoireEditBox(font, left + 22, top + 46, 161, 12, Component.literal("Search spells"));
      search.setHint(Component.literal("Search spells...").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
      search.setBordered(false);
      search.setTextColor(0xFF3B2118);
      search.setResponder(value -> refresh());
      search.setValue(archiveQuery);
      addRenderableWidget(search);
      exchangeSearch = new GrimoireEditBox(font, 0, 0, SHOP_SEARCH_W - 30, 12, Component.literal("Search Insight shop"),false);
      exchangeSearch.setHint(Component.literal("Search name, mod, or id...").withStyle(ChatFormatting.DARK_GRAY));
      exchangeSearch.setMaxLength(64);
      exchangeSearch.setBordered(false);
      exchangeSearch.setTextColor(0xFF3B2118);
      exchangeSearch.setResponder(value -> { atlasScroll[4] = 0; paintedMarket.clear(); });
      exchangeSearch.setValue(exchangeQuery);
      exchangeSearch.visible = false;
      addRenderableWidget(exchangeSearch);
      previousPageButton = addRenderableWidget(Button.builder(Component.literal("<"), button -> changeSchool(-1))
         .bounds(left + 10, top + 12, 20, 20).build(BookPageButton::new));
      nextPageButton = addRenderableWidget(Button.builder(Component.literal(">"), button -> changeSchool(1))
         .bounds(left + 164, top + 12, 20, 20).build(BookPageButton::new));
      if(ClientIndexAccess.unlocked()){
      if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestFieldResearchSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestFieldResearchSnapshotPacket(bookId));
      if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestResearchLedgerSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchLedgerSnapshotPacket(bookId, ledgerDomain));
      if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestArcaneAdversarySnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestArcaneAdversarySnapshotPacket(bookId));
      if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestCompatibilitySnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestCompatibilitySnapshotPacket(bookId));
      if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestSlotUpgradeSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSlotUpgradeSnapshotPacket(bookId));
      requestShopCatalog();
      if(wishlist==null)requestWishlist();
      }
      refresh();
   }

   @Override public void tick() {
      super.tick();
      if(openCompactIndexOnTick){openCompactIndexOnTick=false;if(ClientIndexAccess.unlocked())openIndexBook();return;}
      if (guideView && atlasSection == 8 && !fieldLedgerView && !fieldAdversaryView) {
         if (++fieldSnapshotTicks >= 40) {
            fieldSnapshotTicks = 0;
            if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestFieldResearchSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestFieldResearchSnapshotPacket(bookId));
         }
      } else fieldSnapshotTicks = 0;
      if(trophyTitleTicks>0 && --trophyTitleTicks==0){trophyTitleRequest=null;earnedTitle="";requestTrophyTitle();}
      if (guideView && atlasSection == 4 && villagerShop && ++marketSnapshotTicks >= 40) {
         marketSnapshotTicks = 0; requestMarketSnapshot();
      }
      if (search != null) search.tick();
      if (exchangeSearch != null) exchangeSearch.tick();
      if (guideView && atlasSection == 4 && relicShop && relicReturns && relicReturnSlots && ++slotSnapshotTicks >= 40) {
         slotSnapshotTicks = 0;
         if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestSlotUpgradeSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSlotUpgradeSnapshotPacket(bookId));
      }
      if (pendingTicks > 0 && --pendingTicks == 0) {pendingAction = "Server did not confirm - try again";profileCountBeforeSave=-1;profileDeleteId=null;}
      // Vanilla inventory synchronization can arrive after our custom snapshot and replace
      // the stack again. Follow the permanent book id for the full lifetime of the screen.
      if (minecraft != null && minecraft.player != null) {
         GrimoireLocator.findMaster(minecraft.player, bookId).ifPresent(live -> {
            if (live != master) {
               master = live;
               refresh();
            }
         });
      }
   }

   private void refresh() {
      List<ResourceLocation> currentPages = new ArrayList<>(GrimoireData.schools(master));
      if (!schools.equals(currentPages)) { schools.clear(); schools.addAll(currentPages); }
      if (!schools.contains(school)) school = schools.isEmpty() ? null : schools.get(0);
      if (school == null) { spells = List.of(); return; }
      String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
      spells = new ArrayList<>();
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school))
         spells.add(new AbstractMap.SimpleImmutableEntry<>(entry.id(), entry.level()));
      spells.removeIf(e -> !query.isEmpty() && (!GrimoireData.isDiscovered(master, school, e.getKey()) || !name(e.getKey()).toLowerCase(Locale.ROOT).contains(query)));
      if (archiveFilter == 1) spells.removeIf(e -> e.getValue() <= 0);
      if (archiveFilter == 2) spells.removeIf(e -> e.getValue() > 0 || !GrimoireData.isDiscovered(master, school, e.getKey()));
      if (archiveFilter == 3) spells.removeIf(e -> e.getValue() > 0 || GrimoireData.isDiscovered(master, school, e.getKey()));
      if (rarityFilter >= 0) spells.removeIf(e -> {
         AbstractSpell value = GrimoireCatalog.exactIronSpell(e.getKey());
         int level = e.getValue() > 0 ? e.getValue() : value == null ? 1 : Math.max(1, value.getMinLevel());
         return value == null || value.getRarity(level).getValue() != rarityFilter;
      });
      List<String> namespaces = namespaces();
      namespaceFilter = Math.min(namespaceFilter, Math.max(0, namespaces.size() - 1));
      if (namespaceFilter > 0) spells.removeIf(e -> !e.getKey().getNamespace().equals(namespaces.get(namespaceFilter)));
      Set<ResourceLocation> favourites = GrimoireData.favouriteSpells(master, school);
      spells.sort(Comparator.<Map.Entry<ResourceLocation, Integer>, Boolean>comparing(e -> !favourites.contains(e.getKey()))
         .thenComparing(e -> e.getValue() <= 0)
         .thenComparing(e -> e.getValue() <= 0 && !GrimoireData.isDiscovered(master, school, e.getKey()))
         .thenComparing(e -> GrimoireData.isDiscovered(master, school, e.getKey()) ? name(e.getKey()) : e.getKey().toString(), String.CASE_INSENSITIVE_ORDER));
      circleSlots = new ArrayList<>(GrimoireData.activeLoadoutSlots(master, school));
      equipped.clear(); circleSlots.stream().filter(Objects::nonNull).forEach(equipped::add);
      if (selectedCircleSlot >= circleSlots.size() || (selectedCircleSlot >= 0 && circleSlots.get(selectedCircleSlot) == null)) selectedCircleSlot = -1;
      scroll = Math.max(0, Math.min(scroll, Math.max(0, spells.size() - 5)));
      if (selected == null || spells.stream().noneMatch(e -> e.getKey().equals(selected))) selected = spells.isEmpty() ? null : spells.get(0).getKey();
      if (selected != null) previewLevel = Math.max(1, GrimoireData.spellLevel(master, school, selected));
   }

   private String name(ResourceLocation id) {
      AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
      if (spell == null) {
         return MagicProviderRegistry.displayName(id, GrimoireData.externalPayload(master, id));
      }
      try { return spell.getDisplayName(minecraft.player).getString(); }
      catch (RuntimeException ignored) { return id.getPath().replace('_', ' '); }
   }

   private Component schoolName() {
      if (school == null) return Component.literal("Empty Grimoire");
      SchoolType type = SchoolRegistry.getSchool(school);
      return type == null ? Component.literal(humanize(school.getPath())) : type.getDisplayName();
   }

   private String humanize(String value) {
      if (value == null || value.isBlank()) return "Unknown";
      StringBuilder result = new StringBuilder();
      for (String word : value.replace('-', '_').split("_")) if (!word.isBlank()) {
         if (!result.isEmpty()) result.append(' ');
         result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase(Locale.ROOT));
      }
      return result.toString();
   }

   private void changeSchool(int direction) {
      if (isPending()) return;
      ResourceLocation target = GrimoireData.schoolAtOffset(master, school, direction);
      selectSchool(target, "Changing active class...");
   }

   /** Keeps every class-navigation route consistent. Class-specific filters,
    * selections and scroll offsets must never leak into the newly active page. */
   private void selectSchool(ResourceLocation target, String action) {
      if (target == null || Objects.equals(target, school) || isPending()) return;
      school = target;
      selected = null; selectedSource = null; selectedAlmanacItem = null; scroll = 0;
      namespaceFilter = 0;
      selectedCircleSlot = -1;
      Arrays.fill(atlasScroll, 0);
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new SetGrimoireSchoolPacket(bookId, school));
      beginPending(action);
      refresh();
   }

   private void toggle(ResourceLocation spell) {
      if (isPending()) return;
      boolean add = !equipped.contains(spell);
      if (add && equipped.size() >= GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT) return;
      if (add) {
         equipped.add(spell);
         int empty = circleSlots.indexOf(null);
         if (empty >= 0) circleSlots.set(empty, spell);
      } else {
         equipped.remove(spell);
         circleSlots.remove(spell);
         while (circleSlots.size() < GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT) circleSlots.add(null);
      }
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ToggleGrimoireSpellPacket(bookId, school, spell, add));
      beginPending(add ? "Adding spell..." : "Removing spell...");
   }

   /** The Arcane Index shop is the sole Insight checkout. Archive views retain their
    * research context and route here with the requested inscription visible. */
   private void openInsightShop(ResourceLocation target) {
      if(!requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature.INSIGHT_SHOP,()->openInsightShop(target)))return;
      selected=target;guideView=false;masteryView=false;minecraft.setScreen(new CompactShopScreen(this,this,bookId,0,target==null?"":target.toString()));
   }

   private boolean isPending() { return pendingTicks > 0; }
   private void beginPending(String action) {
      lastRevision = GrimoireData.revision(master);
      pendingAction = action;
      pendingTicks = 100;
   }

   @Override public void render(GuiGraphics g, int mouseX, int mouseY, float tick) {
      renderBackground(g);
      if (guideView && !ClientIndexAccess.unlocked()) guideView=false;
      if(guideView){
         var feature=atlasSection==4&&villagerShop?com.blueeyespark.schoolequipment.research.IndexFeature.VILLAGER_MARKET:atlasSection==4&&relicShop?com.blueeyespark.schoolequipment.research.IndexFeature.RELIC_ORDERS:com.blueeyespark.schoolequipment.research.IndexFeature.sidebar(atlasSection);
         if(!ClientFeatureAccess.owned(feature)){int destination=atlasSection;boolean relic=relicShop,villager=villagerShop;atlasSection=0;requireFeature(feature,()->{atlasSection=destination;relicShop=relic;villagerShop=villager;minecraft.setScreen(this);});return;}
      }
      if (guideView) {
         search.visible = false; previousPageButton.visible = false; nextPageButton.visible = false;
         float scale = atlasScale();
         boolean showExchangeSearch = atlasSection == 4;
         exchangeSearch.visible = showExchangeSearch;
         if (getFocused() == search || (!showExchangeSearch && getFocused() == exchangeSearch)) setFocused(null);
         if (showExchangeSearch) layoutExchangeSearch();
         g.pose().pushPose(); g.pose().scale(scale, scale, 1f);
         renderAtlasWorkspace(g, Math.round(mouseX / scale), Math.round(mouseY / scale));
         if (showExchangeSearch) renderExchangeSearch(g, Math.round(mouseX / scale), Math.round(mouseY / scale), tick);
         g.pose().popPose();
         // All atlas controls, including the text field, share this scaled pose.
         // Rendering the registered widget again through Screen would leave its
         // font unscaled and its pointer bounds out of sync with the atlas.
         return;
      }
      exchangeSearch.visible = false;
      if (getFocused() == exchangeSearch) setFocused(null);
      float bookScale = bookScale();
      int bookMouseX = Math.round(mouseX / bookScale), bookMouseY = Math.round(mouseY / bookScale);
      g.pose().pushPose();
      g.pose().scale(bookScale, bookScale, 1f);
      mouseX = bookMouseX; mouseY = bookMouseY;
      search.visible = true; previousPageButton.visible = true; nextPageButton.visible = true;
      renderBookFrame(g);
      // Three distinct workspaces: the book archive, compact progression, and
      // the full operational Arcane Index. Never route multiple tabs to the Index.
      tab(g, left + 207, top + 13, 54, "ARCHIVE", !masteryView && !guideView, mouseX, mouseY);
      tab(g, left + 264, top + 13, 58, "PROGRESS", masteryView, mouseX, mouseY);
      tab(g, left + 325, top + 13, 57, ClientIndexAccess.unlocked()?"INDEX":"INDEX *", guideView, mouseX, mouseY);
      bookCentered(g, font.plainSubstrByWidth(schoolName().getString(), 126), left + 96, top + 18, 0xFF4B294E);
      int pageNumber = school == null ? 0 : Math.max(0, schools.indexOf(school)) + 1;
      g.drawString(font, "Page " + pageNumber + "/" + schools.size(), left + 17, top + 32, 0xFF71533A, false);
      String insight = "Insight " + com.blueeyespark.schoolequipment.grimoire.InsightAmounts.compact(GrimoireData.insight(master));
      g.drawString(font, insight, left + 185 - font.width(insight), top + 32, 0xFF6B245F, false);
      previousPageButton.active = schools.size() > 1;
      nextPageButton.active = schools.size() > 1;
      // The input is rendered by Screen inside the same book pose as its panel.
      g.fill(left + 17, top + 41, left + 188, top + 59, search.isFocused() ? 0xFF743568 : 0xFFB99155);
      g.fill(left + 18, top + 42, left + 187, top + 58, 0xFFF5E9CD);
      CompletionStats completion = completion();
      // Compact Codex-style completion rail above the archive rows.
      g.drawString(font, completion.spellsKnown() + "/" + completion.spellsTotal(), left + 17, top + 63, 0xFF71533A, false);
      miniFilter(g, left + 50, 46, filterName(), mouseX, mouseY);
      miniFilter(g, left + 97, 46, rarityName(), mouseX, mouseY);
      miniFilter(g, left + 144, 46, namespaceName(), mouseX, mouseY);
      g.fill(left + 16, top + 72, left + 16 + ARCHIVE_ROW_W, top + 74, 0xFFD1C4CF);
      g.fill(left + 16, top + 72, left + 16 + Math.round(ARCHIVE_ROW_W * completion.percent() / 100f), top + 74, 0xFF743568);
      for (int row = 0; row < 5; row++) {
         int index = scroll + row; if (index >= spells.size()) break;
         var entry = spells.get(index); int y = top + 76 + row * ROW_H;
         boolean locked = entry.getValue() <= 0;
         boolean discovered = GrimoireData.isDiscovered(master, school, entry.getKey());
         boolean chosen = entry.getKey().equals(selected), hover = inside(mouseX, mouseY, left + 16, y, ARCHIVE_ROW_W, 22);
         g.fill(left + 16, y, left + 16 + ARCHIVE_ROW_W, y + 22, chosen ? 0xFF682B72 : locked ? (hover ? 0xFFE0D3BD : 0xFFD8CFBD) : hover ? 0xFFE6D5AA : 0xFFE0CAA0);
         g.fill(left + 17, y + 1, left + 38, y + 21, chosen ? 0xFF4E285B : 0xFFD2B579);
         AbstractSpell s = GrimoireCatalog.exactIronSpell(entry.getKey());
         if (s != null && discovered) renderSpellIcon(g, s, left + 19, y + 3, 16);
         else if (discovered && renderProviderIcon(g, entry.getKey(), left + 19, y + 3, 16)) { }
         else { g.fill(left + 19, y + 3, left + 35, y + 19, 0xFF5B5145); GrimoirePageStyle.centered(g,font, "?", left + 27, y + 7, 0xFFCDBE9D); }
         boolean favourite = !locked && GrimoireData.favouriteSpells(master, school).contains(entry.getKey());
         if (chosen) g.fill(left + 16, y, left + 19, y + 22, 0xFFFFD45F);
         String rowName = locked && !discovered ? "Unknown inscription" : name(entry.getKey());
         g.drawString(font, font.plainSubstrByWidth(rowName, 119), left + 39, y + 4, chosen ? 0xFFFFEAB4 : locked ? 0xFF665E52 : favourite ? 0xFF6B245F : 0xFF3B2118, false);
         if (favourite) g.drawString(font, "+", left + 163, y + 4, chosen ? 0xFFFFD86A : 0xFF6B245F, false);
         int loadoutSlot = circleSlots.indexOf(entry.getKey());
         String rowState = locked ? (discovered ? "Revealed - buy to cast" : "Hidden - absorb or buy") : "Tier " + entry.getValue();
         g.drawString(font, font.plainSubstrByWidth(rowState, 112), left + 39, y + 13, chosen ? 0xFFE2C9E7 : locked ? 0xFF786F62 : 0xFF71533A, false);
         if (loadoutSlot >= 0) {
            String slot = "S" + (loadoutSlot + 1);
            g.fill(left + 169, y + 11, left + 188, y + 21, chosen ? 0xFF4E285B : 0xFF713268);
            bookCentered(g, slot, left + 178, y + 12, 0xFFFFD45F);
         }
      }
      if (spells.isEmpty()) {
         GrimoirePageStyle.centered(g,font, "No inscriptions match", left + 103, top + 104, 0xFF71533A);
         GrimoirePageStyle.centered(g,font, "the current filters", left + 103, top + 118, 0xFF8A7B68);
         GrimoirePageStyle.centered(g,font, "Try ALL / R:ALL / SRC:ALL", left + 103, top + 142, 0xFF743568);
      }
      renderBookScrollbar(g);
      if (guideView) guide(g);
      else if (masteryView) mastery(g, mouseX, mouseY);
      else {
         detail(g, mouseX, mouseY);
         if (selected != null && GrimoireData.isDiscovered(master, school, selected))
            renderSourceChips(g, selected, left + 16, top + 216, mouseX, mouseY);
      }
      if (!pendingAction.isEmpty()) {
         // Keep feedback out of the right page's refund and loadout controls.
         g.fill(left + 16, top + 262, left + 190, top + 278, isPending() ? 0xFF4E285B : 0xFF7A302B);
         bookCentered(g, font.plainSubstrByWidth(pendingAction, 162), left + 103, top + 266, 0xFFFFE9B4);
      }
      super.render(g, mouseX, mouseY, tick);
      renderContextTooltip(g, mouseX, mouseY);
      if (inside(mouseX, mouseY, left + 185 - font.width(insight), top + 31, font.width(insight), 10))
         g.renderTooltip(font, Component.literal(com.blueeyespark.schoolequipment.grimoire.InsightAmounts.exact(GrimoireData.insight(master)) + " Insight"), mouseX, mouseY);
      g.pose().popPose();
   }

   private void renderBookFrame(GuiGraphics g) {
      String workspace=earnedTitle.isEmpty()?(masteryView?"SCHOOL PROGRESS":"ARCANE CODEX"):font.plainSubstrByWidth(earnedTitle,116);
      GrimoirePageStyle.codexFrame(g,font,left,top,workspace);
   }

   /** Themed Button retains vanilla activation, focus, sound and narration. */
   private final class BookPageButton extends Button {
      private BookPageButton(Button.Builder builder) { super(builder); }
      @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float tick) {
         boolean hover = isHoveredOrFocused();
         g.fill(getX(), getY(), getX() + width, getY() + height, active && hover ? 0xFFFFD86A : 0xFFB88B3E);
         g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, !active ? 0xFFB9A8BA : hover ? 0xFF9B4B91 : 0xFF6B245F);
         bookCentered(g, getMessage().getString(), getX() + width / 2, getY() + (height - font.lineHeight) / 2, active ? 0xFFFFE9B4 : 0xFF60436F);
      }
   }

   private void bookCentered(GuiGraphics g, String text, int centerX, int y, int color) {
      g.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
   }

   private void bookInset(GuiGraphics g, int x, int y, int w, int h) {
      g.fill(x, y, x + w, y + h, 0xFFCFB781);
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFF5E9CD);
   }

   private void renderBookScrollbar(GuiGraphics g) {
      if (spells.size() <= 5) return;
      int x = left + 188, y = top + 76, h = 122;
      g.fill(x, y, x + 2, y + h, 0xFF9A8468);
      int thumbH = Math.max(18, Math.round(h * 5f / spells.size()));
      int max = Math.max(1, spells.size() - 5);
      int thumbY = y + Math.round((h - thumbH) * scroll / (float)max);
      g.fill(x - 1, thumbY, x + 3, thumbY + thumbH, 0xFF743568);
      String range = (scroll + 1) + "-" + Math.min(spells.size(), scroll + 5) + "/" + spells.size();
      g.drawString(font, range, left + 190 - font.width(range), top + 202, 0xFF71533A, false);
   }

   private com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout indexWorkspace(){return com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout.of(atlasSection);}
   private static String bookLabel(String label){var result=new StringBuilder();boolean word=true;for(char c:label.toLowerCase(Locale.ROOT).toCharArray()){result.append(word?Character.toUpperCase(c):c);word=Character.isWhitespace(c);}return result.toString();}
   private void bookHeadingRule(GuiGraphics g,int x,int y,int width,String title){
      bookCentered(g,title,x+width/2,y,0xFF4B294E);
      int center=x+width/2;g.fill(x+14,y+15,center-5,y+16,0xFFC5AE7B);g.fill(center+6,y+15,x+width-14,y+16,0xFFC5AE7B);
      g.fill(center-2,y+13,center+3,y+18,0xFFB79558);g.fill(center,y+15,center+1,y+16,0xFFF5E9CC);
   }
   private float atlasScale() { return Math.min(1f, Math.min((width - 16) / 700f, (height - 16) / 400f)); }
   private int atlasLeft() { return Math.max(8, Math.round(width / atlasScale() / 2f - 350)); }
   private int atlasTop() { return Math.max(8, Math.round(height / atlasScale() / 2f - 200)); }

   /** Open-book Index: a contents leaf faces the working page. Existing controls retain their bounds. */
   private void renderAtlasWorkspace(GuiGraphics g, int mouseX, int mouseY) {
      int x = atlasLeft(), y = atlasTop(), w = 700, h = 400;
      var workspace=indexWorkspace();
      int sidebarX = x + 10, sidebarY = y + 45, sidebarW = workspace.sidebarWidth();
      int contentX = x + workspace.contentX(), contentW = workspace.contentWidth();
      g.fill(x - 5, y - 5, x + w + 5, y + h + 5, 0xEE090712);
      g.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF3A2250);
      g.fill(x - 2, y - 2, x + w + 2, y + h + 2, BookCoverTheme.palette().border());
      g.fill(x, y, x + w, y + h, 0xFF111426);
      g.fill(x + 3, y + 3, x + w - 3, y + 37, BookCoverTheme.palette().header());
      g.fill(x + 3, y + 37, x + w - 3, y + 39, BookCoverTheme.palette().border());
      renderAtlasOrnaments(g, x, y, w, h);
      g.drawString(font, "MASTER GRIMOIRE", x + 14, y + 12, 0xFFFFD86A, false);
      g.drawString(font, earnedTitle.isEmpty()?"ARCANE HORIZONS INDEX":font.plainSubstrByWidth(earnedTitle,180), x + 14, y + 24, 0xFF9F8ABF, false);
      String balance = "INSIGHT  " + String.format(Locale.ROOT,"%,d",GrimoireData.insight(master));
      g.drawString(font, balance, x + w - 14 - font.width(balance), y + 17, 0xFFE5A6F0, false);
      GrimoirePageStyle.leaf(g,sidebarX,sidebarY,sidebarW,h-55,false);
      GrimoirePageStyle.binding(g,sidebarX+sidebarW,sidebarY,contentX-sidebarX-sidebarW,h-55);
      if(workspace.overview())bookHeadingRule(g,sidebarX+6,sidebarY+8,sidebarW-12,"Contents");
      else{g.fill(sidebarX+6,sidebarY+5,sidebarX+sidebarW-6,sidebarY+21,0xFFD2B579);g.drawString(font,"CONTENTS",sidebarX+10,sidebarY+10,0xFF4B294E,false);}
      String[] tabs = {"OVERVIEW", "SOURCE LIBRARY", "CASTING LOADOUT", "STATISTICS", "INSIGHT SHOP", "SPELL ARCHIVE", "ADVANCEMENT", "RELIC LEDGER", "FIELD NOTES"};
      Item[] tabIcons={Items.WRITABLE_BOOK,Items.BOOKSHELF,Items.BLAZE_ROD,Items.CLOCK,Items.EMERALD,Items.ENCHANTED_BOOK,Items.EXPERIENCE_BOTTLE,Items.AMETHYST_SHARD,Items.COMPASS,
         Items.SPYGLASS,Items.WRITABLE_BOOK,Items.COMPASS,Items.FILLED_MAP,Items.COMPASS,Items.PAPER,Items.IRON_SWORD,Items.TARGET,Items.CHAIN,Items.EXPERIENCE_BOTTLE,Items.ENDER_CHEST,Items.BOOK,Items.BOOKSHELF,Items.AMETHYST_SHARD,Items.ANVIL,Items.ITEM_FRAME,Items.GOLDEN_HELMET,Items.MAP};
      indexNavigationOffset=GrimoireIndexNavigation.clamp(indexNavigationOffset);
      for(int row=0;row<GrimoireIndexNavigation.VISIBLE;row++){
         int i=indexNavigationOffset+row,by=sidebarY+25+row*GrimoireIndexNavigation.STEP;
         boolean active=atlasSection==i,owned=ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.sidebar(i));
         int rowWidth=workspace.navigation().width();boolean hover=inside(mouseX,mouseY,sidebarX+6,by,rowWidth,23);
         if(workspace.overview()){
            if(active||hover)g.fill(sidebarX+6,by,sidebarX+6+rowWidth,by+23,active?0x22743568:0x33D2B579);
            g.fill(sidebarX+30,by+22,sidebarX+6+rowWidth,by+23,0x55C5AE7B);
            if(active)g.fill(sidebarX+6,by+3,sidebarX+8,by+20,0xFFB79558);
         }else GrimoirePageStyle.row(g,sidebarX+6,by,rowWidth,23,active,hover,0xFF9C7B51);
         g.renderItem(new ItemStack(tabIcons[i]),sidebarX+11,by+4);
         String label=workspace.overview()?bookLabel(GrimoireIndexNavigation.LABELS[i]):(owned?"":"* ")+GrimoireIndexNavigation.LABELS[i];
         var labelLines=font.split(Component.literal(label),sidebarW-(workspace.overview()?90:48));
         for(int line=0;line<Math.min(2,labelLines.size());line++)g.drawString(font,labelLines.get(line),sidebarX+30,by+(labelLines.size()>1?3+line*10:7),workspace.overview()?owned?0xFF3B2118:0xFF8B7858:active?0xFFFFEAB4:0xFF3B2118,false);
         if(workspace.overview()){String state=owned?hover?">":"":"Locked";g.drawString(font,state,sidebarX+sidebarW-20-font.width(state),by+7,owned?0xFF743568:0xFF8B7858,false);}
      }
      var navTrack=workspace.navigationTrack();int navY=y+navTrack.y(),thumbY=navY+GrimoireIndexNavigation.thumbTop(indexNavigationOffset);
      g.fill(x+navTrack.x()+3,navY,x+navTrack.x()+6,navY+GrimoireIndexNavigation.HEIGHT,0xFFD0BE96);
      g.fill(x+navTrack.x()+2,thumbY,x+navTrack.x()+7,thumbY+GrimoireIndexNavigation.thumbHeight(),draggingIndexNavigation?0xFFFFC857:0xFF743568);
      BookAdornmentTheme.miniShowcase(g,sidebarX+12,y+310);
      CompletionStats total = totalCompletion();
      g.drawString(font, "CODEX RECORD", sidebarX + 12, y + 324, 0xFF743568, false);
      g.drawString(font, total.spellsKnown() + "/" + total.spellsTotal() + "  " + total.percent() + "% POWER", sidebarX + 12, y + 337, 0xFF71533A, false);
      g.fill(sidebarX+12,y+351,sidebarX+sidebarW-12,y+354,0xFFD0BE96);
      g.fill(sidebarX+12,y+351,sidebarX+12+(sidebarW-24)*Math.max(0,Math.min(100,total.percent()))/100,y+354,0xFFBA9250);
      boolean codexHover = inside(mouseX, mouseY, sidebarX + 8, y + h - 40, sidebarW - 16, 26);
      GrimoirePageStyle.control(g,sidebarX+8,y+h-40,sidebarW-16,26,false,codexHover,true);
      GrimoirePageStyle.centered(g,font,indexBookReturn==null?"RETURN TO CODEX":"RETURN TO INDEX",sidebarX+sidebarW/2,y+h-31,0xFFFFE4A0);
      GrimoirePageStyle.leaf(g,contentX,sidebarY,contentW,h-55,true);
      BookAdornmentTheme.ribbon(g,x+w-8,y+44);
      if(workspace.overview())bookHeadingRule(g,contentX+6,sidebarY+8,contentW-12,"Your Grimoire");
      else{g.fill(contentX+3,sidebarY+3,x+w-13,sidebarY+34,0xFFD2B579);g.drawString(font,tabs[atlasSection],contentX+14,sidebarY+14,0xFF4B294E,false);}
      if (showsAtlasElementSelector()) {
         int previousClassX = contentX + contentW - 158, nextClassX = contentX + contentW - 30, classY = sidebarY + 8;
         boolean previousClassHover = inside(mouseX, mouseY, previousClassX, classY, 20, 21);
         boolean nextClassHover = inside(mouseX, mouseY, nextClassX, classY, 20, 21);
         GrimoirePageStyle.control(g,previousClassX,classY,20,21,false,previousClassHover,true);
         GrimoirePageStyle.control(g,nextClassX,classY,20,21,false,nextClassHover,true);
         GrimoirePageStyle.centered(g,font, "<", previousClassX + 10, classY + 7, 0xFFFFE9B4);
         GrimoirePageStyle.centered(g,font, ">", nextClassX + 10, classY + 7, 0xFFFFE9B4);
         GrimoirePageStyle.centered(g,font, font.plainSubstrByWidth(schoolName().getString(), 102), previousClassX + 74, classY + 7, 0xFF4B294E);
      }
      if (atlasSection == 0) renderAtlasOverview(g, contentX, y, contentW, mouseX, mouseY);
      else if (atlasSection == 1) renderAtlasSources(g, contentX, y, contentW, mouseX, mouseY);
      else if (atlasSection == 2) renderAtlasLoadout(g, contentX, y, contentW, mouseX, mouseY);
      else if (atlasSection == 3) renderAtlasStatistics(g, contentX, y, contentW);
      else if (atlasSection == 4) renderAtlasShop(g, contentX, y, contentW, mouseX, mouseY);
      else if (atlasSection == 5) renderAtlasArchive(g, contentX, y, contentW, mouseX, mouseY);
      else if (atlasSection == 6) renderAtlasAdvancement(g, contentX, y, contentW);
      else if (atlasSection == 7) renderArcaneAlmanac(g, contentX, y, contentW, mouseX, mouseY);
      else renderFieldNotes(g, contentX, y, contentW, mouseX, mouseY);
      if (!pendingAction.isEmpty()) {
         int statusX=contentX+14,statusY=workspace.overview()?y+145:y+h-31,statusW=contentW-28,statusH=workspace.overview()?11:17;
         g.fill(statusX,statusY,statusX+statusW,statusY+statusH,isPending()?0xEE4E285B:0xEE7A302B);
         GrimoirePageStyle.centered(g,font,GrimoirePageStyle.ellipsis(font,pendingAction,statusW-12),statusX+statusW/2,statusY+(workspace.overview()?1:5),0xFFFFE9B4);
      }
   }

   private void renderFieldNotes(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      int sitesColor = !fieldLedgerView && !fieldAdversaryView ? 0xFF743568 : 0xFFB99155;
      int ledgerColor = fieldLedgerView ? 0xFF743568 : 0xFFB99155;
      int adversaryColor = fieldAdversaryView ? 0xFF743568 : 0xFFB99155;
      int tabsX = x + w - 346;
      g.fill(tabsX, y + 52, tabsX + 100, y + 69, sitesColor);
      g.fill(tabsX + 106, y + 52, tabsX + 206, y + 69, ledgerColor);
      g.fill(tabsX + 212, y + 52, tabsX + 332, y + 69, adversaryColor);
      GrimoirePageStyle.centered(g,font, "SITES", tabsX + 50, y + 57, 0xFFFFE9B4);
      GrimoirePageStyle.centered(g,font, "LEDGER", tabsX + 156, y + 57, 0xFFFFE9B4);
      GrimoirePageStyle.centered(g,font, "ADVERSARIES", tabsX + 272, y + 57, 0xFFFFE9B4);
      if (fieldAdversaryView) { renderArcaneAdversaries(g, x, y, w, mouseX, mouseY); return; }
      if (fieldLedgerView) { renderResearchLedger(g, x, y, w); return; }
      var snapshot = ClientFieldResearchSync.snapshot(bookId);
      var sites = snapshot.sites();
      long active = sites.stream().filter(site -> site.status().name().equals("ACTIVE")).count();
      long complete = sites.stream().filter(site -> site.status().name().equals("COMPLETED")).count();
      long providers = sites.stream().map(site -> site.school().getNamespace()).distinct().count();
      var layout = com.blueeyespark.schoolequipment.research.FieldRowLayout.of(w);
      int fieldCardW=layout.cardWidth();
      atlasCard(g, x + 14, y + 80, fieldCardW, 58, "ACTIVE SITES", Long.toString(active), "World-owned research");
      atlasCard(g, x + 26 + fieldCardW, y + 80, fieldCardW, 58, "COMPLETED", Long.toString(complete), "Recorded field evidence");
      atlasCard(g, x + 38 + fieldCardW*2, y + 80, fieldCardW, 58, "PROVIDERS", Long.toString(providers), sites.size() + " server records");
      g.drawString(font, font.plainSubstrByWidth("FIELD RESEARCH LEDGER",Math.max(1,w-126)), x + 16, y + 157, 0xFF4B294E, false);
      g.fill(x+w-100,y+148,x+w-18,y+166,0xFF6B245F);GrimoirePageStyle.centered(g,font,"MY MAP",x+w-59,y+153,0xFFFFE9B4);
      if (sites.isEmpty()) {
         g.drawWordWrap(font, Component.literal(snapshot.readOnly()?"Field Research storage has an unsupported or malformed format and is preserved read-only. Restore a matching backup or inspect the server data; no sites or rewards were changed.":"No Field Research sites are currently known. Operators can begin a survey or defense objective with /arcane_horizons field start."), x + 18, y + 181, w - 36, 0xFF71533A);
         return;
      }
      atlasScroll[8] = Math.min(atlasScroll[8], Math.max(0, sites.size() - 5));
      int end = Math.min(sites.size(), atlasScroll[8] + 5);
      String hoverDetails = null;
      for (int i = atlasScroll[8]; i < end; i++) {
         var site = sites.get(i); int rowY = y + 177 + (i - atlasScroll[8]) * 39;
         boolean isActive = site.status().name().equals("ACTIVE");
         g.fill(x + 14, rowY, x + w - 18, rowY + 35, isActive ? 0xFFD7BE84 : 0xFFC2B89F);
         g.fill(x + 14, rowY, x + 18, rowY + 35, isActive ? 0xFF743568 : 0xFF6F6A61);
         String title = site.title() + "  |  " + humanize(site.school().getPath());
         g.drawString(font, ledgerText(title, layout.leftWidth()), x + layout.leftX(), rowY + 4, 0xFF3B2118, false);
         g.drawString(font, ledgerText(site.description(), layout.leftWidth()), x + layout.leftX(), rowY + 14, 0xFF71533A, false);
         String provider = "Provider " + site.school().getNamespace() + "  |  definition " + site.definitionId();
         String where = site.dimension().getPath() + " " + site.position().toShortString() + "  |  radius " + Math.round(site.radius());
         g.drawString(font, ledgerText(provider, layout.leftWidth()), x + layout.leftX(), rowY + 24, 0xFF6B245F, false);
         String progress = site.progress() + "/" + site.required() + "  |  yours " + site.playerContribution();
         String progressLabel=ledgerText(progress,layout.rightWidth());
         g.drawString(font, progressLabel, x + w - 28 - font.width(progressLabel), rowY + 4, 0xFF743568, false);
         long remaining = site.expiryGameTime() <= 0 ? -1 : Math.max(0, site.expiryGameTime() - snapshot.serverGameTime());
         String state = isActive ? (remaining < 0 ? "ACTIVE" : (remaining / 1200L) + " min") : site.status().name();
         String reward = "+" + site.insightReward() + " Insight  |  " + state;
         String rewardLabel=ledgerText(reward,layout.rightWidth());
         g.drawString(font, rewardLabel, x + w - 28 - font.width(rewardLabel), rowY + 14, isActive ? 0xFF47733A : 0xFF71533A, false);
         g.drawString(font, ledgerText(where, layout.rightWidth()), x + layout.rightX(), rowY + 24, 0xFF315477, false);
         if (inside(mouseX,mouseY,x+14,rowY,w-32,35)) hoverDetails=title+"\n"+site.description()+"\n"+provider+"\n"+progress+"\n"+reward+"\n"+site.dimension()+" "+site.position().toShortString()+" | radius "+site.radius()+"\nSite "+site.id();
      }
      renderAtlasScrollbar(g, x + w - 13, y + 177, 191, sites.size(), 5, atlasScroll[8]);
      if (hoverDetails != null) g.renderTooltip(font,font.split(Component.literal(hoverDetails),Math.min(330,w-36)),mouseX,mouseY);
   }

   private void renderArcaneAdversaries(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      var snapshot = ClientArcaneAdversarySync.snapshot(bookId);
      var entries = snapshot.entries();
      long active = entries.stream().filter(entry -> entry.status().equals("ACTIVE")).count();
      long defeated = entries.stream().filter(entry -> entry.status().equals("DEFEATED")).count();
      long providers = entries.stream().map(entry -> entry.provider().toString()).distinct().count();
      var layout=com.blueeyespark.schoolequipment.research.FieldRowLayout.of(w);
      int cardWidth=layout.cardWidth();
      atlasCard(g, x + 14, y + 80, cardWidth, 58, "ACTIVE", Long.toString(active), "Known field threats");
      atlasCard(g, x + 26 + cardWidth, y + 80, cardWidth, 58, "DEFEATED", Long.toString(defeated), "Concluded observations");
      atlasCard(g, x + 38 + cardWidth*2, y + 80, cardWidth, 58, "PROVIDERS", Long.toString(providers), entries.size() + " discovered records");
      g.drawString(font, "ARCANE ADVERSARY DOSSIERS", x + 16, y + 157, 0xFF4B294E, false);
      if (entries.isEmpty()) {
         g.drawWordWrap(font, Component.literal("No Arcane Adversaries have been personally observed. Hidden identities, locations, clues, and weaknesses remain server-side until you participate in an encounter."), x + 18, y + 181, w - 36, 0xFF71533A);
         return;
      }
      int start = Math.min(atlasScroll[8], Math.max(0, entries.size() - 4));
      atlasScroll[8]=start;
      int end = Math.min(entries.size(), start + 4);
      String hoverDetails=null;
      for (int i = start; i < end; i++) {
         var entry = entries.get(i); int rowY = y + 177 + (i - start) * 49;
         boolean live = entry.status().equals("ACTIVE");
         g.fill(x + 14, rowY, x + w - 18, rowY + 45, live ? 0xFFD7BE84 : 0xFFC2B89F);
         g.fill(x + 14, rowY, x + 18, rowY + 45, live ? 0xFF8A352E : 0xFF47733A);
         String title = entry.name() + "  |  " + humanize(entry.status());
         g.drawString(font, ledgerText(title, layout.leftWidth()), x + layout.leftX(), rowY + 4, 0xFF3B2118, false);
         String origin = "Provider " + entry.provider() + "  |  " + humanize(entry.school().getPath());
         g.drawString(font, ledgerText(origin, layout.leftWidth()), x + layout.leftX(), rowY + 15, 0xFF6B245F, false);
         String observed = "Traits: " + (entry.traits().isEmpty() ? "none verified" : String.join(", ", entry.traits()));
         g.drawString(font, ledgerText(observed, layout.leftWidth()), x + layout.leftX(), rowY + 26, 0xFF71533A, false);
         String clue = "Clue: " + (entry.clues().isEmpty() ? "research incomplete" : entry.clues().get(0));
         g.drawString(font, ledgerText(clue, layout.leftWidth()), x + layout.leftX(), rowY + 36, 0xFF315477, false);
         String weakness = "Weakness: " + (entry.weaknesses().isEmpty() ? "not established" : entry.weaknesses().get(0));
         g.drawString(font, ledgerText(weakness, layout.rightWidth()), x + layout.rightX(), rowY + 4, 0xFF47733A, false);
         String where = entry.dimension().getPath() + " " + entry.position().toShortString();
         if (entry.distance() >= 0) where += "  |  " + Math.round(entry.distance()) + "m";
         else where += "  |  another dimension";
         g.drawString(font, ledgerText(where, layout.rightWidth()), x + layout.rightX(), rowY + 15, 0xFF315477, false);
         g.drawString(font, ledgerText(entry.explanation(), layout.rightWidth()), x + layout.rightX(), rowY + 26, 0xFF71533A, false);
         if(inside(mouseX,mouseY,x+14,rowY,w-32,45)) hoverDetails=title+"\n"+origin+"\n"+observed+"\nClues: "+(entry.clues().isEmpty()?"research incomplete":String.join("; ",entry.clues()))+"\nWeaknesses: "+(entry.weaknesses().isEmpty()?"not established":String.join("; ",entry.weaknesses()))+"\n"+entry.dimension()+" "+entry.position().toShortString()+"\n"+where+"\n"+entry.explanation();
      }
      renderAtlasScrollbar(g, x + w - 13, y + 177, 191, entries.size(), 4, start);
      if(hoverDetails!=null)g.renderTooltip(font,font.split(Component.literal(hoverDetails),Math.min(330,w-36)),mouseX,mouseY);
   }

   private void renderResearchLedger(GuiGraphics g, int x, int y, int w) {
      var snapshot = ClientResearchLedgerSync.snapshot(bookId);
      String filter = ledgerDomain < 0 ? "ALL DOMAINS" : humanize(ResearchLedger.Domain.values()[ledgerDomain].name());
      g.fill(x + 14, y + 106, x + 150, y + 126, 0xFF6B245F);
      GrimoirePageStyle.centered(g,font, "<  " + filter + "  >", x + 82, y + 112, 0xFFFFE9B4);
      g.drawString(font, "SERVER RESEARCH EVIDENCE", x + 164, y + 112, 0xFF4B294E, false);
      var entries = snapshot.entries();
      if (entries.isEmpty()) {
         g.drawWordWrap(font, Component.literal("No evidence has been recorded for this domain. Cast, craft, explore, discover, or complete Field Research to extend the ledger."), x + 18, y + 150, w - 36, 0xFF71533A);
         return;
      }
      int start = Math.min(atlasScroll[8], Math.max(0, entries.size() - 1));
      int end = Math.min(entries.size(), start + 6);
      for (int i=start;i<end;i++) {
         var entry=entries.get(i); int rowY=y+139+(i-start)*38;
         g.fill(x+14,rowY,x+w-18,rowY+34,0xFFD7BE84);
         g.fill(x+14,rowY,x+18,rowY+34,ledgerDomainColor(entry.domain()));
         String title=humanize(entry.domain().name())+" | "+humanize(entry.action());
         g.drawString(font,font.plainSubstrByWidth(title,250),x+24,rowY+4,0xFF3B2118,false);
         String subject=entry.subject(); int separator=subject.indexOf(':');
         if(separator>=0&&separator+1<subject.length()) subject=subject.substring(separator+1);
         String source=humanize(entry.provider())+" | "+humanize(subject);
         g.drawString(font,font.plainSubstrByWidth(source,330),x+24,rowY+15,0xFF6B245F,false);
         g.drawString(font,font.plainSubstrByWidth(entry.evidence(),330),x+24,rowY+25,0xFF71533A,false);
         long age=Math.max(0,snapshot.serverGameTime()-entry.gameTime());
         String meta=(age/1200L)+"m ago | "+entry.dimension();
         g.drawString(font,font.plainSubstrByWidth(meta,150),x+w-28-font.width(font.plainSubstrByWidth(meta,150)),rowY+5,0xFF315477,false);
         if(entry.amount()!=0) g.drawString(font,(entry.amount()>0?"+":"")+entry.amount(),x+w-42,rowY+19,entry.amount()>0?0xFF47733A:0xFF8A352E,false);
      }
      renderAtlasScrollbar(g,x+w-13,y+139,229,entries.size(),6,start);
   }

   private static int ledgerDomainColor(ResearchLedger.Domain domain) {
      return switch(domain) {
         case EXPLORATION -> 0xFF315477; case CASTING -> 0xFF743568; case CRAFTING -> 0xFF8B5B27;
         case DISCOVERY -> 0xFF47733A; case WORLD_OBSERVATION -> 0xFF2E756D; case EXTERNAL -> 0xFF6F6A61;
         default -> 0xFF8B5B27;
      };
   }

   private void renderAtlasOrnaments(GuiGraphics g, int x, int y, int w, int h) {
      g.pose().pushPose();
      g.pose().translate(x + w / 2f - 132, y + 8, 0);
      g.pose().scale(0.24f, 0.12f, 1f);
      g.blit(ATLAS_ORNAMENTS, 0, 0, 82, 1080, 1100, 170, 1280, 1280);
      g.pose().popPose();
      g.fill(x + 148, y + 45, x + 150, y + h - 10, 0xFFB88B3E);
      for (int py = y + 50; py < y + h - 16; py += 12) g.fill(x + 149, py, x + 151, py + 5, 0xFF5D3A70);
   }

   private void renderAtlasArchive(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      List<Map.Entry<ResourceLocation, Integer>> archive = atlasArchiveEntries();
      g.drawString(font, schoolName().getString() + " inscriptions", x + 16, y + 84, 0xFF4B294E, false);
      if (archive.isEmpty()) {
         GrimoirePageStyle.centered(g,font, "No inscriptions indexed for this class", x + 131, y + 139, 0xFF71533A);
         GrimoirePageStyle.centered(g,font, "Absorb a compatible source to begin", x + 131, y + 156, 0xFF8A7B68);
      }
      int end = Math.min(archive.size(), atlasScroll[5] + 9);
      for (int i = atlasScroll[5]; i < end; i++) {
         var entry = archive.get(i); int rowY = y + 102 + (i - atlasScroll[5]) * 29;
         boolean active = Objects.equals(selected, entry.getKey());
         boolean discovered = GrimoireData.isDiscovered(master, school, entry.getKey());
         GrimoirePageStyle.row(g,x+14,rowY,234,25,active,inside(mouseX,mouseY,x+14,rowY,234,25),0xFF977096);
         AbstractSpell iron = GrimoireCatalog.exactIronSpell(entry.getKey());
         if (discovered && iron != null) renderSpellIcon(g, iron, x + 18, rowY + 4, 17);
         else if (discovered && renderProviderIcon(g, entry.getKey(), x + 18, rowY + 4, 17)) { }
         else { g.fill(x + 18, rowY + 4, x + 35, rowY + 21, 0xFF5B5145); GrimoirePageStyle.centered(g,font, "?", x + 26, rowY + 8, 0xFFCDBE9D); }
         String label = discovered ? name(entry.getKey()) : "Unknown inscription";
         g.drawString(font, font.plainSubstrByWidth(label, 162), x + 41, rowY + 5, active ? 0xFFFFE9B4 : 0xFF3B2118, false);
         String state = entry.getValue() > 0 ? "Stored tier " + entry.getValue() : discovered ? "Revealed - not inscribed" : "Undiscovered";
         g.drawString(font, state, x + 41, rowY + 15, active ? 0xFFDDBDE4 : 0xFF71533A, false);
      }
      g.fill(x + 262, y + 82, x + 264, y + 362, 0xFFB88B3E);
      if (selected == null) GrimoirePageStyle.centered(g,font, "Select an inscription", x + 397, y + 160, 0xFF71533A);
      else {
         boolean discovered = GrimoireData.isDiscovered(master, school, selected);
         AbstractSpell iron = GrimoireCatalog.exactIronSpell(selected);
         if (discovered && iron != null) renderSpellIcon(g, iron, x + 282, y + 94, 32);
         else if (discovered && renderProviderIcon(g, selected, x + 282, y + 94, 32)) { }
         else { g.fill(x + 282, y + 94, x + 314, y + 126, 0xFF48375C); GrimoirePageStyle.centered(g,font, "?", x + 298, y + 105, 0xFFFFFFFF); }
         g.drawString(font, font.plainSubstrByWidth(discovered ? name(selected) : "Unknown inscription", 190), x + 322, y + 98, 0xFF4B294E, false);
         int level = GrimoireData.spellLevel(master, school, selected), casts = GrimoireData.castCount(master, school, selected);
         String tierLine = level > 0 ? "Stored tier " + level + "  |  Rank " + GrimoireData.masteryRank(casts)
            : discovered ? "Revealed  |  Ready to inscribe" : "Identity concealed  |  Not discovered";
         g.drawString(font, font.plainSubstrByWidth(tierLine, 190), x + 322, y + 113, 0xFF743568, false);
         g.drawString(font, com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"verified cast","verified casts"), x + 282, y + 143, 0xFF315477, false);
         List<SpellProvenanceLedger.Observation> provenance = SpellProvenanceLedger.forSpell(master, school, selected);
         g.drawString(font, provenance.size() + " provenance record" + (provenance.size() == 1 ? "" : "s"), x + 282, y + 158, 0xFF47733A, false);
         var codex = SpellCodexClientBridge.snapshot(school, selected);
         String authority = codex.installed() ? "SPELL CODEX: " + codexAccessLabel(codex) : "MASTER GRIMOIRE: authoritative record";
         int authorityColor = codex.installed() && (!codex.apiHealthy() || codex.spellBlacklisted() || codex.schoolBlacklisted() || codex.schoolLocked()) ? 0xFF8A352E : 0xFF743568;
         g.drawString(font, font.plainSubstrByWidth(authority, 230), x + 282, y + 173, authorityColor, false);
         if (codex.installed() && codex.apiHealthy()) {
            String economy = codex.configuredNextTierCost().isPresent()
               ? "Next Codex tier: " + codex.configuredNextTierCost().getAsInt() + " XP"
               : "Codex XP invested: " + codex.investedXp();
            g.drawString(font, font.plainSubstrByWidth(economy, 230), x + 282, y + 185, 0xFF315477, false);
         }
         SpellProvenanceLedger.Observation origin = provenance.isEmpty() ? null : provenance.get(0);
         if (origin != null) {
            String source = origin.sourceItemId() == null ? "no item source" : origin.sourceItemId().toString();
            String trace = "Origin: " + origin.providerNamespace() + " | " + humanize(origin.acquisitionKind().name())
               + " | " + origin.confidence().name().toLowerCase(Locale.ROOT);
            g.drawString(font, font.plainSubstrByWidth(trace, 230), x + 282, y + 197, 0xFF6B245F, false);
            g.drawString(font, font.plainSubstrByWidth("Source: " + source, 230), x + 282, y + 209, 0xFF71533A, false);
         }
         g.drawWordWrap(font, Component.literal(!discovered
            ? "Discover this inscription from a compatible source before its identity and origin are recorded."
            : MagicProviderRegistry.owns(selected)
            ? "Native inscription. Original research and casting rules remain authoritative; the Grimoire stores its tier and supplies the wand channel."
            : "Iron inscription. Levels, mastery, Insight pricing and the casting loadout are managed by this Codex."), x + 282, origin == null ? y + 199 : y + 222, 230, 0xFF71533A);
         boolean learned = level > 0;
         String action = learned ? (equipped.contains(selected) ? "REMOVE FROM CASTING LOADOUT" : "ADD TO CASTING LOADOUT") : "VIEW IN INSIGHT SHOP";
         boolean hover = inside(mouseX, mouseY, x + 282, y + 246, 230, 24);
         g.fill(x + 282, y + 246, x + 512, y + 270, hover ? 0xFF8D477F : learned ? 0xFF6B245F : 0xFF765031);
         GrimoirePageStyle.centered(g,font, action, x + 397, y + 254, 0xFFFFE9B4);
      }
      renderAtlasScrollbar(g, x + 251, y + 102, 257, archive.size(), 9, atlasScroll[5]);
   }

   private String codexAccessLabel(SpellCodexClientBridge.Snapshot state) {
      if (!state.apiHealthy()) return "installed, API unavailable";
      if (state.schoolBlacklisted()) return "class excluded by server config";
      if (state.spellBlacklisted()) return "inscription excluded by server config";
      if (state.schoolLocked()) return "class locked";
      if (!state.discovered()) return "not discovered";
      return "unlocked tier " + state.unlockedTier();
   }

   private List<Map.Entry<ResourceLocation, Integer>> atlasArchiveEntries() {
      if (school == null) return List.of();
      List<Map.Entry<ResourceLocation, Integer>> result = new ArrayList<>();
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school))
         result.add(new AbstractMap.SimpleImmutableEntry<>(entry.id(), entry.level()));
      result.sort(Comparator.<Map.Entry<ResourceLocation, Integer>, Boolean>comparing(e -> e.getValue() <= 0)
         .thenComparing(e -> e.getValue() <= 0 && !GrimoireData.isDiscovered(master, school, e.getKey()))
         .thenComparing(e -> GrimoireData.isDiscovered(master, school, e.getKey()) ? name(e.getKey()) : e.getKey().toString(), String.CASE_INSENSITIVE_ORDER));
      return result;
   }

   private void renderAtlasAdvancement(GuiGraphics g, int x, int y, int w) {
      int casts = school == null ? 0 : GrimoireData.schoolCasts(master, school);
      int rank = GrimoireData.masteryRank(casts), next = GrimoireData.nextMasteryThreshold(casts);
      CompletionStats local = completion(), overall = totalCompletion();
      atlasCard(g, x + 14, y + 80, 158, 58, "ACTIVE CLASS", schoolName().getString(), "Rank " + rank + "  |  " + com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"cast","casts"));
      atlasCard(g, x + 184, y + 80, 158, 58, "ARCHIVE", local.spellsKnown() + "/" + local.spellsTotal() + " spells", local.percent() + "% spell-level power");
      atlasCard(g, x + 354, y + 80, 158, 58, "GRIMOIRE", overall.spellsKnown() + "/" + overall.spellsTotal() + " spells", overall.percent() + "% spell-level power");
      g.drawString(font, "NEXT MASTERY MILESTONE", x + 16, y + 158, 0xFF4B294E, false);
      int previous = GrimoireData.masteryThreshold(rank);
      float progress = next < 0 ? 1f : (casts - previous) / (float)Math.max(1, next - previous);
      g.fill(x + 16, y + 177, x + w - 18, y + 188, 0xFF6F573F);
      g.fill(x + 16, y + 177, x + 16 + Math.round((w - 34) * Math.max(0, Math.min(1, progress))), y + 188, 0xFF9B4B91);
      g.drawString(font, next < 0 ? "Maximum school mastery reached" : com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(next-casts,"verified cast","verified casts")+" remaining", x + 16, y + 197, 0xFF71533A, false);
      g.drawString(font, "CLASS PATH", x + 16, y + 226, 0xFF4B294E, false);
      int[] milestones = ArcaneHorizonsConfig.masteryThresholds();
      int gap = 10, cardW = Math.max(54, (w - 32 - gap * Math.max(0, milestones.length - 1)) / Math.max(1, milestones.length));
      for (int i = 0; i < milestones.length; i++) {
         int bx = x + 16 + i * (cardW + gap); boolean earned = casts >= milestones[i];
         g.fill(bx, y + 246, bx + cardW, y + 292, earned ? 0xFF713268 : 0xFFD7BE84);
         GrimoirePageStyle.centered(g,font, "RANK " + (i + 1), bx + cardW / 2, y + 255, earned ? 0xFFFFD45F : 0xFF743568);
         GrimoirePageStyle.centered(g,font, milestones[i] + " casts", bx + cardW / 2, y + 271, earned ? 0xFFFFE9B4 : 0xFF71533A);
      }
      g.drawString(font, font.plainSubstrByWidth(nextResearchObjective(local, casts), w - 34), x + 16, y + 307, 0xFF47733A, false);
      if (school != null && school.getNamespace().equals("ebwizardry"))
         g.drawWordWrap(font, Component.literal("Wizardry path: native research remains authoritative. Stored tiers and verified casts advance here without replacing Wizardry's spell-switch controls."), x + 16, y + 323, w - 34, 0xFF315477);
      else if (school != null) {
         var atlas = SpellAtlasCompatibility.school(school.toString());
         if (atlas.available()) g.drawString(font, "External Atlas evidence: " + Math.round(atlas.affinity()) + " affinity" + (atlas.chosen() ? "  |  chosen class" : ""), x + 16, y + 323, 0xFF315477, false);
      }
   }

   private record IntegrationCard(String modId, String title, String feature, String namespace) {}

   /** Live, optional-only compatibility census. Nothing on this page creates a
    * hard dependency: a card exists only when Forge reports the addon loaded. */
   private List<IntegrationCard> installedIntegrations() {
      List<IntegrationCard> known = List.of(
         new IntegrationCard("specs_irons_spellbooks", "Spell Codex", "Unlock and tier synchronization", "specs_irons_spellbooks"),
         new IntegrationCard("spell_actionbar", "Spell Actionbar", "Safe external casting gate", "spell_actionbar"),
         new IntegrationCard("spell_atlas", "Spell's Atlas", "Startup safety and shared research coexistence", "spell_atlas"),
         new IntegrationCard("artificers_almanac", "Artificer's Almanac", "Equipment research coexistence", "artificers_almanac"),
         new IntegrationCard("wind_spellbooks", "Wind Spellbooks", "Dynamic school, spells, books and equipment", "wind_spellbooks"),
         new IntegrationCard("traveloptics", "Travel Optics", "Aqua/Eldritch schools and source discovery", "traveloptics"),
         new IntegrationCard("cataclysm", "L_Ender's Cataclysm", "Travel Optics encounters and loot safety", "cataclysm"),
         new IntegrationCard("alexs_caves_spellbooks", "Alex's Caves Spellbooks", "Dynamic spells and source containers", "alexs_caves_spellbooks"),
         new IntegrationCard("ioticspellbooks", "Iotic Spellbooks", "Dynamic spells and Hexcasting bridge sources", "ioticspellbooks"),
         new IntegrationCard("ironsbotany", "Iron's Botany", "Dynamic spell and equipment discovery", "ironsbotany"),
         new IntegrationCard("iss_magicfromtheeast", "Magic From The East", "Dynamic schools, spells and spellbooks", "iss_magicfromtheeast"),
         new IntegrationCard("sarps_spells", "Sarp's Spells", "Dynamic spell archive entries", "sarps_spells"),
         new IntegrationCard("ars_nouveau", "Ars Nouveau", "Reflective recipe import and proxy casting", "ars_nouveau"),
         new IntegrationCard("ars_artifice", "Ars Artifice", "Ars equipment and crafting provenance", "ars_artifice"),
         new IntegrationCard("ars_extensions", "Ars Extensions", "Extended glyph and progression observation", "ars_extensions"),
         new IntegrationCard("ars_wa", "Ars Wares", "Ars equipment provenance and recipe visibility", "ars_wa"),
         new IntegrationCard("ars_conflux", "Ars Conflux", "Ars/Hex bridge ownership and conflict inspection", "ars_conflux"),
         new IntegrationCard("occultism", "Occultism", "Ritual, familiar and source provenance observation", "occultism"),
         new IntegrationCard("botania", "Botania", "Mana, relic and botanical crafting provenance", "botania"),
         new IntegrationCard("mna", "Mana and Artifice", "Independent mana authority and equipment provenance", "mna"),
         new IntegrationCard("hexcasting", "Hex Casting", "Pattern-source provenance and casting-system coexistence", "hexcasting"),
         new IntegrationCard("goety", "Goety", "Ritual, focus, servant and equipment provenance", "goety"),
         new IntegrationCard("wizards", "Wizards", "Spell Engine schools, equipment and source indexing", "wizards"),
         new IntegrationCard("wizards_reborn", "Wizards Reborn", "Independent arcane research and equipment provenance", "wizards_reborn"),
         new IntegrationCard("elemental_wizards_rpg", "Elemental Wizards RPG", "Spell Engine class and equipment observation", "elemental_wizards_rpg"),
         new IntegrationCard("lne_wizards", "LNE Wizards", "Spell Engine content and equipment indexing", "lne_wizards"),
         new IntegrationCard("spell_engine", "Spell Engine", "External spell registry and casting authority diagnostics", "spell_engine"),
         new IntegrationCard("arcane_mastery", "Arcane Mastery", "Wizardry mastery and progression provenance", "arcane_mastery"),
         new IntegrationCard("ars_additions", "Ars Additions", "Ars glyph, source and equipment discovery", "ars_additions"),
         new IntegrationCard("ars_botania", "Ars Botania", "Mana-system bridge ownership and recipe provenance", "ars_botania"),
         new IntegrationCard("ars_controle", "Ars Controle", "Ars automation and crafting provenance", "ars_controle"),
         new IntegrationCard("ars_creo", "Ars Creo", "Create/Ars bridge ownership and recipes", "ars_creo"),
         new IntegrationCard("ars_elemental", "Ars Elemental", "Elemental glyph and equipment provenance", "ars_elemental"),
         new IntegrationCard("ars_ocultas", "Ars Ocultas", "Ars/Occultism bridge ownership and rituals", "ars_ocultas"),
         new IntegrationCard("arscurios", "Ars Curios", "Curios equipment catalog and provenance", "arscurios"),
         new IntegrationCard("bloodmagic", "Blood Magic", "Blood economy, ritual and equipment authority", "bloodmagic"),
         new IntegrationCard("bloodmagicgreaterorbs", "Greater Blood Orbs", "Blood Magic orb progression provenance", "bloodmagicgreaterorbs"),
         new IntegrationCard("bloodsmeltery", "Blood Smeltery", "Tinkers/Blood Magic recipe bridge inspection", "bloodsmeltery"),
         new IntegrationCard("cataclysm_magic_compat", "Cataclysm Magic Fix", "Travel Optics/Cataclysm compatibility ownership", "cataclysm_magic_compat"),
         new IntegrationCard("covenant_of_the_seven", "Covenant of the Seven", "Cross-mod relic, spell and pact provenance", "covenant_of_the_seven"),
         new IntegrationCard("create_wizardry", "Create Wizardry", "Create/Iron spell equipment and recipe bridge", "create_wizardry"),
         new IntegrationCard("demonology", "Demonology", "Independent ritual and entity research observation", "demonology"),
         new IntegrationCard("ebwmagicprotection", "Wizardry Magic Protection", "Wizardry defense scaling and conflicts", "ebwmagicprotection"),
         new IntegrationCard("endersourcejars", "Ender Source Jars", "Ars source storage and crafting provenance", "endersourcejars"),
         new IntegrationCard("even_more_magic", "Even More Magic", "Independent magic equipment and source catalog", "even_more_magic"),
         new IntegrationCard("golemmagicka", "Golem Magicka", "Iron spellcasting golem ownership and encounters", "golemmagicka"),
         new IntegrationCard("grounded_ebwiz", "Grounded Wizardry", "Wizardry progression and casting rules", "grounded_ebwiz"),
         new IntegrationCard("knightsnmages", "Knights and Mages", "Ars class equipment and progression observation", "knightsnmages"),
         new IntegrationCard("magictreasures", "Magic Treasures", "World loot provenance and discovery sources", "magictreasures"),
         new IntegrationCard("naturesaura", "Nature's Aura", "Aura economy, ritual and item provenance", "naturesaura"),
         new IntegrationCard("osmiumsmagic", "Osmium's Magic", "Independent equipment and experimentation provenance", "osmiumsmagic"),
         new IntegrationCard("primalmagick", "Primal Magick", "Research, ritual and progression coexistence", "primalmagick"),
         new IntegrationCard("tomeofblood", "Tome of Blood", "Ars/Blood Magic spellbook bridge ownership", "tomeofblood"),
         new IntegrationCard("wizandfire", "Wizardry and Fire", "Ice and Fire magic-source provenance", "wizandfire"),
         new IntegrationCard("zhongguodaojiao", "Chinese Taoism", "Independent ritual and equipment observation", "zhongguodaojiao"),
         new IntegrationCard("acolyte", "Acolyte", "Iron spell, equipment and progression discovery", "acolyte"),
         new IntegrationCard("antimagic", "Anti-Magic", "Suppression rules and casting conflict inspection", "antimagic"),
         new IntegrationCard("arcaneascension", "Arcane Ascension", "Iron spell progression and source provenance", "arcaneascension"),
         new IntegrationCard("arcaneessenceblock", "Arcane Essence Plus", "Arcane material and crafting provenance", "arcaneessenceblock"),
         new IntegrationCard("authentic_wizardry", "Authentic Wizardry", "Wizardry content and progression observation", "authentic_wizardry"),
         new IntegrationCard("blood_works", "Blood Works", "Blood-themed crafting and item provenance", "blood_works"),
         new IntegrationCard("myspellsaddon", "CC Core Spells", "Dynamic Iron spell and source discovery", "myspellsaddon"),
         new IntegrationCard("dynamic_difficulty_k", "Dynamic Magic Difficulty", "Difficulty scaling and spell-balance inspection", "dynamic_difficulty_k"),
         new IntegrationCard("easy_villagers_iron_spells_compat", "Easy Villagers/Iron", "Villager trade ownership and compatibility", "easy_villagers_iron_spells_compat"),
         new IntegrationCard("ec_isasb_plugin", "Expanded Combat/Iron", "Combat attribute and equipment bridge", "ec_isasb_plugin"),
         new IntegrationCard("elemental_reactions", "Elemental Reactions", "Cross-school reaction ownership and conflicts", "elemental_reactions"),
         new IntegrationCard("epicspellsnwizards_epicfight_ironsspells_compat", "Epic Fight Spell Bridge", "Animation and combat casting ownership", "epicspellsnwizards_epicfight_ironsspells_compat"),
         new IntegrationCard("goetyironlink", "Goety Iron Link", "Goety/Iron spell ownership and progression bridge", "goetyironlink"),
         new IntegrationCard("grandsigil", "Grand Sigil", "Sigil equipment and spell provenance", "grandsigil"),
         new IntegrationCard("voicespells", "Incantation", "Voice-casting gate and spell ownership", "voicespells"),
         new IntegrationCard("irons_anvil_on_demand", "Iron's Anvil On Demand", "Anvil recipe and service provenance", "irons_anvil_on_demand"),
         new IntegrationCard("irons_spellbooks_epicfight_armor_compat", "Iron/Epic Fight Armor", "Armor animation and attribute bridge", "irons_spellbooks_epicfight_armor_compat"),
         new IntegrationCard("irons_epicfight_summon_fix", "Summon Arsenal Fix", "Summoned equipment ownership and safety", "irons_epicfight_summon_fix"),
         new IntegrationCard("irons_spellbooks_emc", "Iron's Spellbooks EMC", "ProjectE value and crafting authority", "irons_spellbooks_emc"),
         new IntegrationCard("irons_spellbooks_light_pollution", "Spell Light Pollution", "Dynamic-light ownership and client compatibility", "irons_spellbooks_light_pollution"),
         new IntegrationCard("irons_spellbooks_pufferfish_compat", "Iron/Pufferfish Skills", "Skill gate and progression conflict inspection", "irons_spellbooks_pufferfish_compat"),
         new IntegrationCard("irons_spellbooks_tweaks", "Iron's Spellbooks Tweaks", "Rule overrides and balance ownership", "irons_spellbooks_tweaks"),
         new IntegrationCard("irons_spells_balancing", "Iron's Spells Balancing", "External balance authority and scaling differences", "irons_spells_balancing"),
         new IntegrationCard("irons_spells_dynamic_skilltree", "Dynamic Spell Skill Tree", "Skill-tree gates and progression ownership", "irons_spells_dynamic_skilltree"),
         new IntegrationCard("voicecmd", "Voicebound Spells", "Voice command casting gate and provenance", "voicecmd"),
         new IntegrationCard("iss_ponder", "Iron's Spell Ponder", "Create Ponder documentation coexistence", "iss_ponder"),
         new IntegrationCard("bigeater_magic", "Magic Food", "Consumable spell bonuses and equipment provenance", "bigeater_magic"),
         new IntegrationCard("one_mana_bar", "One Mana Bar", "Shared mana display and authority diagnostics", "one_mana_bar"),
         new IntegrationCard("pufferfish_unofficial_additions", "Pufferfish Skill Additions", "Skill progression and Iron spell gates", "pufferfish_unofficial_additions"),
         new IntegrationCard("spellbooks_attributes_reforged", "Spellbook Attributes Reforged", "Attribute scaling and equipment conflicts", "spellbooks_attributes_reforged"),
         new IntegrationCard("spellbooks_craft", "Spellbooks Craft", "Foreign recipe ownership and visibility", "spellbooks_craft"),
         new IntegrationCard("spellranks", "Spell Ranks", "External rank gates, costs and orb-state inspection", "spellranks"),
         new IntegrationCard("spell_reaction", "Spell Reaction", "Cross-spell reaction ownership and overlap", "spell_reaction"),
         new IntegrationCard("spiritual_revival", "Spiritual Revival", "Spirit spells, equipment and encounter provenance", "spiritual_revival"),
         new IntegrationCard("summon_guard", "Summon Guard", "Summoned actor ownership and Field Notes safety", "summon_guard"),
         new IntegrationCard("vampirism", "Vampirism", "Blood progression, equipment and ritual authority", "vampirism"),
         new IntegrationCard("voicecastaddon", "Voice Cast", "Voice casting ownership and input conflicts", "voicecastaddon"),
         new IntegrationCard("warspire_punchy_irons_compat", "Warspire Casting Fix", "Combat casting compatibility ownership", "warspire_punchy_irons_compat"),
         new IntegrationCard("wizard_samurai", "Wizard Samurai", "Samurai magic equipment and spell provenance", "wizard_samurai"),
         new IntegrationCard("wizard_tower", "Wizard Tower", "World structure provenance and Field Notes sites", "wizard_tower"),
         new IntegrationCard("wre", "WRE", "Iron spell equipment and Curios provenance", "wre"),
         new IntegrationCard("ebwizardry", "Electroblob's Wizardry", "Native wand casting and spell switching", "ebwizardry"),
         new IntegrationCard("gtbcs_geomancy_plus", "Geomancy Plus", "Dynamic earth-school content", "gtbcs_geomancy_plus"),
         new IntegrationCard("somakespells", "Soma's Spells", "Dynamic spell and source discovery", "somakespells"),
         new IntegrationCard("irons_spells_js", "Iron's Spells JS", "Datapack/scripted registry discovery", "irons_spells_js"),
         new IntegrationCard("allthewizardgear", "All The Wizard Gear", "Equipment catalog and relic provenance", "allthewizardgear"),
         new IntegrationCard("ars_n_spells", "Ars 'n Spells", "Cross-magic schools, mana authority and equipment", "ars_n_spells"),
         new IntegrationCard("ars_nouveau_spellbooks", "Ars Nouveau Spellbooks", "Legacy cross-provider spellbook bridge", "ars_nouveau_spellbooks"),
         new IntegrationCard("ashen_grimoire", "Ashen Grimoire", "Occult spell and book provenance", "ashen_grimoire"),
         new IntegrationCard("beyond_legendary", "Beyond Legendary", "Dynamic spells, relics and source records", "beyond_legendary"),
         new IntegrationCard("cataclysm_spellbooks", "Cataclysm Spellbooks", "Boss spellbooks, equipment and loot provenance", "cataclysm_spellbooks"),
         new IntegrationCard("cursespells", "Curse Spells", "Curse school, tomes and encounter sources", "cursespells"),
         new IntegrationCard("darkdoppelganger", "Dark Doppelganger", "Provider encounters, spells and equipment", "darkdoppelganger"),
         new IntegrationCard("darkermagic", "Darker Magic", "Deeper Dark spell and source discovery", "darkermagic"),
         new IntegrationCard("dnmmod", "Darkness and Magic", "Dynamic spell, book and equipment discovery", "dnmmod"),
         new IntegrationCard("goetyiron", "Goety Iron", "Goety/Iron spell and equipment bridge", "goetyiron"),
         new IntegrationCard("ironbound_ars", "Ironbound Ars", "Ars and Iron provider bridge diagnostics", "ironbound_ars"),
         new IntegrationCard("irons_spells_enchantments", "Iron's Spell Enchantments", "Equipment enchantment provenance and conflicts", "irons_spells_enchantments"),
         new IntegrationCard("irons_nouveau", "Iron's Nouveau", "Cross-system spell and glyph bridge", "irons_nouveau"),
         new IntegrationCard("magicnpcs", "Magic NPCs", "External caster ownership and Field Notes actors", "magicnpcs"),
         new IntegrationCard("nomorespellbooks", "No More Spellbooks", "Learned-casting ownership and book conflicts", "nomorespellbooks"),
         new IntegrationCard("pmmo_spellbooks_compat", "Project MMO Spellbooks", "Level gates and progression conflict inspection", "pmmo_spellbooks_compat"),
         new IntegrationCard("possession_addon", "Possession Addon", "Possession spells and provider provenance", "possession_addon"),
         new IntegrationCard("spells_gone_wrong", "Spells Gone Wrong", "Risk mechanics and casting consequence inspection", "spells_gone_wrong"),
         new IntegrationCard("stones_irons_bridge", "Stones/Iron Bridge", "Cross-system ownership and progression gates", "stones_irons_bridge"),
         new IntegrationCard("tempest_almanac", "Tempest Almanac", "Weather research and shared progression coexistence", "tempest_almanac"),
         new IntegrationCard("wizardcompanion", "Wizard Companion", "Companion caster ownership and observations", "wizardcompanion"),
         new IntegrationCard("wizardshelp", "Wizard's Help", "Summon ownership and provider-aware encounters", "wizardshelp"),
         new IntegrationCard("roughlyenoughitems", "Roughly Enough Items", "Live recipe ingredient visibility", "roughlyenoughitems")
      );
      Map<String, IntegrationCard> installed = new TreeMap<>();
      known.stream().filter(card -> ModList.get().isLoaded(card.modId()))
         .forEach(card -> installed.put(card.modId(), card));

      // Future Iron's addons do not need a code update to appear here. Any loaded
      // namespace that actually contributes a registered spell, spellbook, weapon,
      // armor piece, or Curios relic receives an honest generic Observatory card.
      Set<String> discovered = new TreeSet<>();
      for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
         ResourceLocation id = spell.getSpellResource();
         if (id != null) discovered.add(id.getNamespace());
      }
      GrimoireRelicShop.offers().stream().filter(offer -> offer.kind() != GrimoireRelicShop.Kind.SERVICE)
         .forEach(offer -> discovered.add(offer.itemId().getNamespace()));
      for (String namespace : discovered) {
         if (namespace.equals("minecraft") || namespace.equals("irons_spellbooks")
               || namespace.equals("school_equipment_complements") || installed.containsKey(namespace)
               || !ModList.get().isLoaded(namespace)) continue;
         installed.put(namespace, new IntegrationCard(namespace, humanize(namespace),
            "Auto-detected registered magic content; provenance and foreign progression preserved", namespace));
      }
      return List.copyOf(installed.values());
   }

   private String integrationVersion(String modId) {
      return ModList.get().getModContainerById(modId)
         .map(container -> container.getModInfo().getVersion().toString()).orElse("unknown");
   }

   private void renderArcaneAlmanac(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      almanacMiniTab(g,x+LedgerServiceLayout.x(w,0),y+LedgerServiceLayout.Y,LedgerServiceLayout.width(0),"APPRAISE",false,mouseX,mouseY);
      if(LedgerServiceLayout.shown(w,1))almanacMiniTab(g,x+LedgerServiceLayout.x(w,1),y+LedgerServiceLayout.Y,LedgerServiceLayout.width(1),"RESTORE",false,mouseX,mouseY);
      int tabsX = x + w - 334;
      almanacMiniTab(g, tabsX, y + LEDGER_TABS_Y, 72, "CATALOG", almanacPage == 0, mouseX, mouseY);
      almanacMiniTab(g, tabsX + 76, y + LEDGER_TABS_Y, 72, "ORBS", almanacPage == 1, mouseX, mouseY);
      almanacMiniTab(g, tabsX + 152, y + LEDGER_TABS_Y, 78, "ADDONS", almanacPage == 2, mouseX, mouseY);
      almanacMiniTab(g, tabsX + 234, y + LEDGER_TABS_Y, 94, "CONFLICTS", almanacPage == 3, mouseX, mouseY);
      if (almanacPage == 0) renderAlmanacCatalog(g, x, y, w, mouseX, mouseY);
      else if (almanacPage == 1) renderRelicOrbCatalog(g, x, y, w, mouseX, mouseY);
      else if (almanacPage == 2) renderAtlasIntegrations(g, x, y, w, mouseX, mouseY);
      else renderCompatibilityConflicts(g, x, y, w, mouseX, mouseY);
   }

   private void renderRelicOrbCatalog(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      List<ResourceLocation> orbs = IronSpellBridge.INSTANCE.orbTypes().stream().sorted(Comparator.comparing(ResourceLocation::toString)).toList();
      if (selectedAlmanacItem == null || !orbs.contains(selectedAlmanacItem)) selectedAlmanacItem = orbs.isEmpty() ? null : orbs.get(0);
      g.drawString(font, "AUTOMATIC ORB RESEARCH", x + 14, y + 112, 0xFF4B294E, false);
      g.drawString(font, orbs.size() + " live definitions from " + orbs.stream().map(ResourceLocation::getNamespace).distinct().count() + " providers", x + 14, y + 126, 0xFF47733A, false);
      int end=Math.min(orbs.size(),atlasScroll[7]+7);
      for(int i=atlasScroll[7];i<end;i++){
         ResourceLocation id=orbs.get(i);int rowY=y+147+(i-atlasScroll[7])*27;boolean active=id.equals(selectedAlmanacItem),hover=inside(mouseX,mouseY,x+14,rowY,250,23);
         g.fill(x+14,rowY,x+264,rowY+23,active?0xFF713268:hover?0xFFE4CE97:0xFFD7BE84);
         g.drawString(font,font.plainSubstrByWidth(id.getPath().replace('_',' '),180),x+22,rowY+4,active?0xFFFFE9B4:0xFF3B2118,false);
         g.drawString(font,font.plainSubstrByWidth(id.getNamespace(),72),x+184,rowY+14,active?0xFFE9C8DE:0xFF743568,false);
      }
      renderAtlasScrollbar(g,x+268,y+147,189,orbs.size(),7,atlasScroll[7]);
      int detailX=x+290,detailW=w-308;g.fill(detailX,y+147,x+w-14,y+364,0x44B99561);
      if(selectedAlmanacItem!=null){
         g.drawString(font,font.plainSubstrByWidth(selectedAlmanacItem.getPath().replace('_',' '),detailW-20),detailX+10,y+160,0xFF4B294E,false);
         g.drawString(font,"Provider: "+selectedAlmanacItem.getNamespace(),detailX+10,y+176,0xFF743568,false);
         net.minecraft.core.Registry<com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType> registry=this.minecraft.level==null?null:UpgradeOrbTypeRegistry.registry(this.minecraft.level.registryAccess()).orElse(null);
         net.minecraft.core.Holder.Reference<com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType> holder=registry==null?null:registry.getHolder(net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,selectedAlmanacItem)).orElse(null);
         if(holder==null){
            g.drawWordWrap(font,Component.literal("The provider advertised this orb, but its live definition is unavailable. Arcane Horizons isolates it rather than guessing its effect."),detailX+10,y+201,detailW-20,0xFF8A352E);
         }else{
            var type=holder.value();ResourceLocation attribute=OrbUpgrades.id(type);int cap=OrbUpgrades.cap(type);double step=Math.abs(OrbUpgrades.step(type));
            g.drawString(font,"Attribute",detailX+10,y+202,0xFF71533A,false);
            g.drawWordWrap(font,Component.literal(attribute==null?"Unregistered attribute":attribute.toString()),detailX+10,y+216,detailW-20,attribute==null?0xFF8A352E:0xFF315477);
            g.drawString(font,"Contribution: "+formatNumber(step)+" per orb",detailX+10,y+246,0xFF3B2118,false);
            g.drawString(font,cap<0?"Effective cap: provider controlled":"Effective cap: "+cap+" orb"+(cap==1?"":"s"),detailX+10,y+264,0xFF47733A,false);
            int categoryCap=cap<0?-1:(int)Math.round(OrbUpgrades.maximumBonus(type)*100.0D);
            if(categoryCap>=0)g.drawString(font,"Maximum bonus: "+categoryCap+"%",detailX+10,y+282,0xFF47733A,false);
            g.drawWordWrap(font,Component.literal("Generated from the installed datapack registry. Native ownership and crafting remain with "+selectedAlmanacItem.getNamespace()+"."),detailX+10,y+309,detailW-20,0xFF71533A);
         }
      }
      if(orbs.isEmpty())g.drawString(font,"No live upgrade-orb definitions were discovered",x+18,y+155,0xFF71533A,false);
   }

   private static String formatNumber(double value){return Math.abs(value-Math.rint(value))<0.00001D?Long.toString(Math.round(value)):String.format(Locale.ROOT,"%.2f",value);}

   private void renderCompatibilityConflicts(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      var report = ClientCompatibilitySync.snapshot(bookId);
      var conflicts = report.conflicts();
      g.drawString(font,ledgerText("COMPATIBILITY OBSERVATORY",LedgerServiceLayout.headingWidth(w)),x+14,y+84,0xFF4B294E,false);
      String summary = report.received()
         ? conflicts.size() + " interactions | " + report.warnings() + " warnings | " + report.providers().size() + " magic providers"
         : "Requesting the server's effective compatibility policy...";
      g.drawString(font, ledgerText(summary, w - 154), x + 14, y + 98, report.warnings() > 0 ? 0xFF8A352E : 0xFF47733A, false);
      atlasScroll[7] = Math.min(atlasScroll[7], Math.max(0, conflicts.size() - LEDGER_VISIBLE_ROWS));
      int end = Math.min(conflicts.size(), atlasScroll[7] + LEDGER_VISIBLE_ROWS);
      renderLedgerRange(g, x, y, w, end, conflicts.size());
      for (int i = atlasScroll[7]; i < end; i++) {
         var conflict = conflicts.get(i); int rowY = y + LEDGER_LIST_Y + (i - atlasScroll[7]) * LEDGER_ROW_STRIDE;
         boolean hover = inside(mouseX, mouseY, x + 14, rowY, w - 32, LEDGER_ROW_HEIGHT);
         int accent = conflict.severity() == CompatibilityConflictEngine.Severity.WARNING ? 0xFF9B3F37
            : conflict.status() == CompatibilityConflictEngine.Status.GUARDED ? 0xFFB17731 : 0xFF47733A;
         GrimoirePageStyle.row(g,x+14,rowY,w-32,LEDGER_ROW_HEIGHT,false,hover,0xFF977096);
         g.fill(x + 14, rowY, x + 18, rowY + LEDGER_ROW_HEIGHT, accent);
         String domain = conflict.domain().label().toUpperCase(Locale.ROOT) + " | " + conflict.status().name().replace('_', ' ');
         int authorityWidth = (w - 66) / 2;
         int authorityX = x + w - 27 - authorityWidth;
         g.drawString(font, ledgerText(domain, authorityX - x - 37), x + 25, rowY + 5, accent, false);
         renderLedgerDescription(g, conflict.subject(), x + 25, rowY + 19, w - 66, 0xFF3B2118);
         String owners = conflict.owners().stream().filter(CompatibilitySnapshotPacket.Owner::authoritative)
            .map(CompatibilitySnapshotPacket.Owner::displayName).findFirst().orElse("Arcane Horizons");
         g.drawString(font, ledgerText("Authority: " + owners, authorityWidth), authorityX, rowY + 5, 0xFF743568, false);
         if (hover) g.renderComponentTooltip(font, explainCompatibility(conflict).stream()
            .<Component>map(Component::literal).toList(), mouseX, mouseY);
      }
      renderAtlasScrollbar(g, x + w - 13, y + LEDGER_LIST_Y, LEDGER_LIST_HEIGHT, conflicts.size(), LEDGER_VISIBLE_ROWS, atlasScroll[7]);
      if (conflicts.isEmpty()) g.drawWordWrap(font, Component.literal(report.received()
         ? "No compatibility interactions were reported by the server." : "Waiting for the server's compatibility report..."), x + 25, y + 135, w - 66, 0xFF71533A);
      g.drawWordWrap(font, Component.literal("Guarded interactions preserve the original mod's authority. Use /arcane_horizons compatibility explain <id> for the exact decision and player impact."), x + 16, y + 358, w - 34, 0xFF71533A);
   }

   private static List<String> explainCompatibility(CompatibilitySnapshotPacket.Conflict conflict) {
      String owners = conflict.owners().stream().map(owner -> owner.displayName()
         + (owner.authoritative() ? " [authority]" : " [observer]")).collect(java.util.stream.Collectors.joining(", "));
      List<String> lines = new ArrayList<>();
      lines.add(conflict.subject());
      lines.add("Domain: " + conflict.domain().label() + " | " + conflict.status().name().toLowerCase(Locale.ROOT)
         + " | " + conflict.severity().name().toLowerCase(Locale.ROOT));
      lines.add("Owners: " + owners);
      for (String evidence : conflict.evidence()) lines.add("Evidence: " + evidence);
      lines.add("Decision: " + conflict.decision());
      lines.add("Player impact: " + conflict.playerImpact());
      return List.copyOf(lines);
   }

   private void almanacMiniTab(GuiGraphics g, int x, int y, int w, String label, boolean active, int mouseX, int mouseY) {
      GrimoirePageStyle.control(g,x,y,w,20,active,inside(mouseX,mouseY,x,y,w,20),true);
      g.drawString(font,label,x+(w-font.width(label))/2,y+6,0xFFFFE9B4,false);
   }

   private String ledgerText(String text, int availableWidth) {
      if (font.width(text) <= availableWidth) return text;
      String suffix = "...";
      if (availableWidth < font.width(suffix)) return font.plainSubstrByWidth(suffix, Math.max(0, availableWidth));
      return font.plainSubstrByWidth(text, availableWidth - font.width(suffix)) + suffix;
   }

   /** Two full-width, word-wrapped lines; the hover tooltip retains the original. */
   private void renderLedgerDescription(GuiGraphics g, String text, int x, int y, int availableWidth, int color) {
      var lines = font.split(Component.literal(text), Math.max(1, availableWidth - font.width("...")));
      for (int line = 0; line < Math.min(2, lines.size()); line++) {
         g.drawString(font, lines.get(line), x, y + line * 10, color, false);
         if (line == 1 && lines.size() > 2) g.drawString(font, "...", x + font.width(lines.get(line)), y + 10, color, false);
      }
   }

   private void renderLedgerRange(GuiGraphics g, int x, int y, int w, int end, int total) {
      String range = total == 0 ? "0 entries" : (atlasScroll[7] + 1) + "-" + end + " / " + total;
      g.drawString(font, range, x + w - 18 - font.width(range), y + 98, 0xFF743568, false);
   }

   private void renderAlmanacCatalog(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      List<ResourceLocation> books = IronSpellBridge.INSTANCE.candidateBooks().stream()
         .sorted(Comparator.comparing(ResourceLocation::toString)).toList();
      List<ResourceLocation> orbs = IronSpellBridge.INSTANCE.orbTypes().stream()
         .sorted(Comparator.comparing(ResourceLocation::toString)).toList();
      int addonSpells = IronSpellBridge.INSTANCE.spellsByNamespace().entrySet().stream()
         .filter(entry -> !entry.getKey().equals("irons_spellbooks")).mapToInt(Map.Entry::getValue).sum();
      g.drawString(font,ledgerText("ARTIFICER'S RELIC LEDGER",LedgerServiceLayout.headingWidth(w)),x+14,y+84,0xFF4B294E,false);
      atlasCard(g, x + 14, y + 111, 158, 58, "SOURCE VOLUMES", books.size() + " compatible books", "Absorbable provenance");
      atlasCard(g, x + 184, y + 111, 158, 58, "UPGRADE CATALOG", orbs.size() + " orb types", "Adaptive limits active");
      atlasCard(g, x + 354, y + 111, 158, 58, "ADDON COVERAGE", addonSpells + " addon spells", installedIntegrations().size() + " active modules");
      g.drawString(font, "COMPATIBLE SOURCE COLLECTION", x + 16, y + 187, 0xFF4B294E, false);
      // The ledger follows the player's live armor slots. Item tooltips remain
      // concise; hovering these icons exposes the bounded audit history.
      List<ItemStack> wornRelics = new ArrayList<>();
      if (minecraft != null && minecraft.player != null)
         minecraft.player.getArmorSlots().forEach(stack -> wornRelics.add(stack.copy()));
      for (int i = 0; i < wornRelics.size(); i++) {
         ItemStack relic = wornRelics.get(i); int iconX = x + 188 + i * 28;
         List<RelicProvenance.Entry> history = RelicProvenance.read(relic);
         g.fill(iconX - 2, y + 178, iconX + 20, y + 200, history.isEmpty() ? 0x55897E6E : 0xFFD7BE84);
         if (!relic.isEmpty()) g.renderItem(relic, iconX, y + 181);
         if (!history.isEmpty()) {
            String count = Integer.toString(history.size());
            g.drawString(font, count, iconX + 18 - font.width(count), y + 190, 0xFF6B245F, false);
         }
         if (!relic.isEmpty() && inside(mouseX, mouseY, iconX - 2, y + 178, 22, 22))
            g.renderComponentTooltip(font, relicProvenanceTooltip(relic, history), mouseX, mouseY);
      }
      if (selectedAlmanacItem == null || !books.contains(selectedAlmanacItem)) selectedAlmanacItem = books.isEmpty() ? null : books.get(0);
      int listW = 250;
      int end = Math.min(books.size(), atlasScroll[7] + 7);
      for (int i = atlasScroll[7]; i < end; i++) {
         ResourceLocation id = books.get(i); int rowY = y + 205 + (i - atlasScroll[7]) * 23;
         boolean active = id.equals(selectedAlmanacItem), hover = inside(mouseX, mouseY, x + 14, rowY, listW, 20);
         GrimoirePageStyle.row(g,x+14,rowY,listW,20,active,hover,0xFF977096);
         ItemStack stack = sourceStack(id);
         if (!stack.isEmpty()) g.renderItem(stack, x + 18, rowY + 2);
         String title = stack.isEmpty() ? id.getPath().replace('_', ' ') : stack.getHoverName().getString();
         g.drawString(font, font.plainSubstrByWidth(title, 190), x + 40, rowY + 6, active ? 0xFFFFE9B4 : 0xFF3B2118, false);
         if (hover && !stack.isEmpty()) g.renderTooltip(font, stack, mouseX, mouseY);
      }
      renderAtlasScrollbar(g, x + 268, y + 205, 159, books.size(), 7, atlasScroll[7]);
      int detailX = x + 290, detailW = w - 308;
      g.fill(detailX, y + 205, x + w - 14, y + 364, 0x44B99561);
      if (selectedAlmanacItem != null) {
         ItemStack stack = sourceStack(selectedAlmanacItem);
         if (!stack.isEmpty()) g.renderItem(stack, detailX + 10, y + 216);
         String title = stack.isEmpty() ? selectedAlmanacItem.getPath().replace('_', ' ') : stack.getHoverName().getString();
         g.drawString(font, font.plainSubstrByWidth(title, detailW - 36), detailX + 34, y + 218, 0xFF4B294E, false);
         g.drawString(font, selectedAlmanacItem.getNamespace().replace('_', ' '), detailX + 10, y + 241, 0xFF743568, false);
         List<ResourceLocation> taught = recordedSpellsForSource(selectedAlmanacItem);
         List<ResourceLocation> compatible = compatibleSpellsForSource(selectedAlmanacItem);
         String countLine = taught.size() + " recorded / " + compatible.size() + " compatible inscriptions";
         g.drawString(font, font.plainSubstrByWidth(countLine, detailW - 20), detailX + 10, y + 260, 0xFF315477, false);
         g.drawWordWrap(font, Component.literal(taught.isEmpty()
            ? "Compatibility is known, but this physical source has not been absorbed. Its compatible count is informational; provenance remains unclaimed."
            : "Recorded provenance is counted across every class archive, not only the selected class."), detailX + 10, y + 279, detailW - 20, 0xFF71533A);
         boolean canOpen = !taught.isEmpty();
         boolean hover = canOpen && inside(mouseX, mouseY, detailX + 10, y + 329, detailW - 20, 23);
         g.fill(detailX + 10, y + 329, x + w - 24, y + 352, canOpen ? (hover ? 0xFF8D477F : 0xFF6B245F) : 0xFF897E6E);
         GrimoirePageStyle.centered(g,font, canOpen ? "OPEN PROVENANCE" : "NOT YET ABSORBED", detailX + detailW / 2, y + 337, canOpen ? 0xFFFFE9B4 : 0xFFD6CCB9);
      }
      if (books.isEmpty()) g.drawString(font, "No compatible source volumes were discovered", x + 18, y + 213, 0xFF71533A, false);
   }

   private List<Component> relicProvenanceTooltip(ItemStack relic, List<RelicProvenance.Entry> history) {
      List<Component> lines = new ArrayList<>();
      lines.add(relic.getHoverName());
      if (history.isEmpty()) {
         lines.add(Component.literal("No Arcane Horizons orb provenance recorded").withStyle(ChatFormatting.GRAY));
         return List.copyOf(lines);
      }
      lines.add(Component.literal(history.size() + " verified upgrade record" + (history.size() == 1 ? "" : "s")).withStyle(ChatFormatting.GOLD));
      history.stream().skip(Math.max(0, history.size() - 8)).forEach(entry -> {
         lines.add(Component.literal(entry.orb() + " x" + entry.appliedCount()).withStyle(ChatFormatting.AQUA));
         lines.add(Component.literal("  " + entry.attribute() + " | " + entry.provider()).withStyle(ChatFormatting.DARK_GRAY));
      });
      if (history.size() > 8)
         lines.add(Component.literal("+" + (history.size() - 8) + " earlier records preserved").withStyle(ChatFormatting.GRAY));
      return List.copyOf(lines);
   }

   private void renderAtlasIntegrations(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      List<IntegrationCard> integrations = installedIntegrations();
      Map<String, Integer> spellCounts = IronSpellBridge.INSTANCE.spellsByNamespace();
      g.drawString(font,ledgerText("COMPATIBILITY OBSERVATORY",LedgerServiceLayout.headingWidth(w)),x+14,y+84,0xFF4B294E,false);
      g.drawString(font, ledgerText(integrations.size() + " active modules | absent addons remain dormant", w - 154), x + 14, y + 98, 0xFF47733A, false);
      atlasScroll[7] = Math.min(atlasScroll[7], Math.max(0, integrations.size() - LEDGER_VISIBLE_ROWS));
      int end = Math.min(integrations.size(), atlasScroll[7] + LEDGER_VISIBLE_ROWS);
      renderLedgerRange(g, x, y, w, end, integrations.size());
      for (int i = atlasScroll[7]; i < end; i++) {
         IntegrationCard card = integrations.get(i); int rowY = y + LEDGER_LIST_Y + (i - atlasScroll[7]) * LEDGER_ROW_STRIDE;
         boolean hover = inside(mouseX, mouseY, x + 14, rowY, w - 32, LEDGER_ROW_HEIGHT);
         GrimoirePageStyle.row(g,x+14,rowY,w-32,LEDGER_ROW_HEIGHT,false,hover,0xFF977096);
         g.fill(x + 14, rowY, x + 18, rowY + LEDGER_ROW_HEIGHT, 0xFF743568);
         int statusX = x + w - 145, versionX = statusX - 106;
         g.drawString(font, ledgerText(card.title(), versionX - x - 35), x + 25, rowY + 5, 0xFF3B2118, false);
         String version = "v" + integrationVersion(card.modId());
         g.drawString(font, ledgerText(version, 96), versionX, rowY + 5, 0xFF743568, false);
         String detail = integrationDetail(card);
         renderLedgerDescription(g, detail, x + 25, rowY + 19, w - 66, 0xFF71533A);
         int count = spellCounts.getOrDefault(card.namespace(), 0);
         boolean opens = card.modId().equals("spell_atlas") || card.modId().equals("artificers_almanac");
         var support = MagicCompatibilityCatalog.supportLevel(card.modId());
         String status = opens ? "OPEN  >" : count > 0 ? count + " spells indexed"
            : support == MagicCompatibilityCatalog.SupportLevel.FULL_ADAPTER ? "FULL ADAPTER"
            : support == MagicCompatibilityCatalog.SupportLevel.SYSTEM_ADAPTER ? "SYSTEM READY"
            : support == MagicCompatibilityCatalog.SupportLevel.VERIFIED_CONTENT ? "CONTENT READY" : "GUARDED";
         String visibleStatus = ledgerText(status, 118);
         g.drawString(font, visibleStatus, x + w - 27 - font.width(visibleStatus), rowY + 5, count > 0 ? 0xFF315477 : 0xFF47733A, false);
         if (hover) {
            var profile = CompatibilityIntegrationProfiles.get(card.modId());
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.literal(card.title() + " | " + version).withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.literal(card.modId() + " | " + support.name().toLowerCase(Locale.ROOT).replace('_', ' ')));
            tooltip.add(Component.literal(status).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal(detail).withStyle(ChatFormatting.GRAY));
            if (profile != null) {
               if (!profile.summary().equals(detail)) tooltip.add(Component.literal(profile.summary()).withStyle(ChatFormatting.GREEN));
               profile.covered().forEach(line -> tooltip.add(Component.literal("+ " + line).withStyle(ChatFormatting.GRAY)));
               profile.pending().forEach(line -> tooltip.add(Component.literal("- " + line).withStyle(ChatFormatting.GOLD)));
            }
            g.renderComponentTooltip(font, tooltip, mouseX, mouseY);
         }
      }
      renderAtlasScrollbar(g, x + w - 13, y + LEDGER_LIST_Y, LEDGER_LIST_HEIGHT, integrations.size(), LEDGER_VISIBLE_ROWS, atlasScroll[7]);
      int rejected = IronSpellBridge.INSTANCE.rejectedSpells().size() + IronSpellBridge.INSTANCE.rejectedItems().size();
      String health = rejected == 0 ? "Compatibility health: all scanned content accepted" : "Compatibility health: " + rejected + " malformed entries isolated";
      g.drawString(font, ledgerText(health, w - 32), x + 14, y + 365, rejected == 0 ? 0xFF47733A : 0xFF8A352E, false);
      if (integrations.isEmpty()) g.drawWordWrap(font, Component.literal("No optional integrations are installed. The Master Grimoire will reveal modules here automatically when compatible addons are added."), x + 18, y + 130, w - 36, 0xFF71533A);
   }

   private String integrationDetail(IntegrationCard card) {
      if (card.modId().equals("spell_atlas")) {
         var snapshot = SpellAtlasCompatibility.snapshot();
         if (snapshot.available()) {
            String daily = snapshot.spellOfTheDay().isBlank() ? "no daily spell" : snapshot.spellOfTheDay().replace('_', ' ');
            return snapshot.discoveredCount() + " discovered | " + snapshot.points() + " points | daily: " + daily;
         }
         return "Installed | " + snapshot.detail();
      }
      if (card.modId().equals("artificers_almanac")) {
         var snapshot = ArtificersAlmanacResearchBridge.snapshot();
         if (snapshot.available()) return snapshot.collected() + "/" + snapshot.collectionSize() + " collected | "
            + snapshot.materials() + " materials | " + snapshot.sourceResearch() + " source research";
         return snapshot.installed() ? "Installed | API " + snapshot.health().name().toLowerCase() : card.feature();
      }
      var profile = CompatibilityIntegrationProfiles.get(card.modId());
      if (profile != null) return profile.summary();
      return card.feature();
   }

   private void renderAtlasOverview(GuiGraphics g,int x,int y,int w,int mouseX,int mouseY){
      var workspace=indexWorkspace();int origin=x-workspace.contentX();CompletionStats all=totalCompletion();
      int casts=schools.stream().mapToInt(page->GrimoireData.schoolCasts(master,page)).sum();
      int practiced=schools.stream().mapToInt(this::distinctPracticedSpells).sum();
      var archiveCard=workspace.summaryCard(0);var practiceCard=workspace.summaryCard(1);
      atlasCard(g,origin+archiveCard.x(),y+archiveCard.y(),archiveCard.width(),archiveCard.height(),"ARCHIVE",all.spellsKnown()+" / "+all.spellsTotal()+" spells",all.percent()+"% spell-level power");
      atlasCard(g,origin+practiceCard.x(),y+practiceCard.y(),practiceCard.width(),practiceCard.height(),"PRACTICE",com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"cast","casts"),practiced+" spells practiced");
      g.drawString(font,"Schools of magic",x+14,y+158,0xFF64305F,false);
      int end=Math.min(schools.size(),atlasScroll[0]+5);String hoveredSchool=null;
      for(int i=atlasScroll[0];i<end;i++){
         var row=workspace.schoolRow(i-atlasScroll[0]);int rowY=y+row.y();ResourceLocation page=schools.get(i);CompletionStats stats=completionFor(page);
         int schoolCasts=GrimoireData.schoolCasts(master,page),rank=GrimoireData.masteryRank(schoolCasts);SchoolType type=SchoolRegistry.getSchool(page);
         String label=type==null?page.getPath().replace('_',' '):type.getDisplayName().getString();
         boolean active=Objects.equals(page,school),hover=row.contains(mouseX-origin,mouseY-y);
         if(hover)hoveredSchool=label+" | Rank "+rank+"\n"+stats.spellsKnown()+" / "+stats.spellsTotal()+" spells | "+stats.percent()+"% spell-level power\n"+com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(schoolCasts,"cast","casts")+"\nSelect to change the Codex and supplied wand loadout.";
         GrimoirePageStyle.row(g,origin+row.x(),rowY,row.width(),row.height(),active,hover,0xFFB29A6E);
         g.renderItem(new ItemStack(schoolMarker(page)),x+23,rowY+6);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,label,w-150),x+47,rowY+4,active?0xFFFFE9B4:0xFF3B2118,false);
         String detail=stats.spellsKnown()+"/"+stats.spellsTotal()+"  "+stats.percent()+"% | "+readinessLabel(distinctPracticedSpells(page));
         g.drawString(font,GrimoirePageStyle.ellipsis(font,detail,w-150),x+47,rowY+16,active?0xFFDDBDE4:0xFF71533A,false);
         String rankText="Rank "+rank,castText=GrimoirePageStyle.ellipsis(font,com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(schoolCasts,"cast","casts"),74);
         g.drawString(font,rankText,x+w-28-font.width(rankText),rowY+4,active?0xFFFFD45F:0xFF743568,false);
         g.drawString(font,castText,x+w-28-font.width(castText),rowY+16,active?0xFFDDBDE4:0xFF71533A,false);
      }
      renderAtlasScrollbar(g,origin+workspace.rightRailX(),y+com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout.SCHOOL_Y,com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout.SCHOOL_TRACK_HEIGHT,schools.size(),5,atlasScroll[0]);
      String range=schools.isEmpty()?"No schools":(atlasScroll[0]+1)+"-"+end+" / "+schools.size()+" schools";
      g.drawString(font,range,x+w-18-font.width(range),y+346,0xFF71533A,false);
      var planning=workspace.planningButton();GrimoirePageStyle.control(g,origin+planning.x(),y+planning.y(),planning.width(),planning.height(),false,planning.contains(mouseX-origin,mouseY-y),true);
      bookCentered(g,"Plan a build",origin+planning.x()+planning.width()/2,y+planning.y()+6,0xFFFFE9B4);
      if(archiveCard.contains(mouseX-origin,mouseY-y)){
         String info="Archive | "+all.spellsKnown()+" / "+all.spellsTotal()+" spells | "+all.percent()+"% spell-level power. Select a school to change the Codex and supplied wand loadout.";
         g.renderTooltip(font,font.split(Component.literal(info),260),mouseX,mouseY);
      }else if(practiceCard.contains(mouseX-origin,mouseY-y)){
         var external=SpellAtlasCompatibility.snapshot();String info=com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"total cast","total casts")+" | "+practiced+" different spells practiced"+(external.available()?"\nAtlas: "+external.discoveredCount()+" external discoveries | "+external.points()+" points":"");
         g.renderTooltip(font,font.split(Component.literal(info),260),mouseX,mouseY);
      }else if(planning.contains(mouseX-origin,mouseY-y)){
         var pinned=com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.list(master).stream().filter(plan->plan.id().equals(com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.pinned(master))).findFirst();
         String info=pinned.map(plan->"Pinned plan: "+plan.name()).orElse("Plan spells, equipment and upgrades together.");g.renderTooltip(font,font.split(Component.literal(info),260),mouseX,mouseY);
      }else if(hoveredSchool!=null)g.renderTooltip(font,font.split(Component.literal(hoveredSchool),260),mouseX,mouseY);
   }

   /** Spell Atlas 1.88 ties challenge readiness to breadth of actual practice.  Keep
    * our version local to the Grimoire: it is an informative research milestone and
    * never overrides another mod's encounter or progression rules. */
   private int distinctPracticedSpells(ResourceLocation page) {
      int practiced = 0;
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page))
         if (GrimoireData.castCount(master, page, entry.id()) > 0) practiced++;
      return practiced;
   }

   private String readinessLabel(int practiced) {
      if (practiced <= 0) return "DORMANT";
      if (practiced <= 2) return "KINDLED";
      if (practiced <= 5) return "FOCUSED";
      if (practiced <= 10) return "ASCENDANT";
      return "ARCANE READY";
   }

   private void atlasCard(GuiGraphics g, int x, int y, int w, int h, String title, String a, String b) {
      g.fill(x+1,y+2,x+w+1,y+h+2,0x22281920);GrimoirePageStyle.panel(g,x,y,w,h);
      g.fill(x,y,x+w,y+2,0xFF80618C);
      Item icon=switch(title){case "ARCHIVE","GRIMOIRE"->Items.ENCHANTED_BOOK;case "PRACTICE","ACTIVE CLASS"->Items.BLAZE_ROD;case "PROVENANCE","SOURCE VOLUMES"->Items.BOOKSHELF;case "RECENT INSIGHT"->Items.EMERALD;case "UPGRADE CATALOG"->Items.AMETHYST_SHARD;case "ADDON COVERAGE","PROVIDERS"->Items.ENDER_EYE;case "COMPLETED","DEFEATED"->Items.GOLD_NUGGET;default->Items.COMPASS;};
      g.renderItem(new ItemStack(icon),x+8,y+7);
      g.drawString(font,GrimoirePageStyle.ellipsis(font,title,w-40),x+30,y+10,0xFF743568,false);
      g.drawString(font,GrimoirePageStyle.ellipsis(font,a,w-16),x+8,y+29,0xFF3B2118,false);
      g.drawString(font,GrimoirePageStyle.ellipsis(font,b,w-16),x+8,y+44,0xFF71533A,false);
   }
   private Item schoolMarker(ResourceLocation school){return switch(school.getPath()){
      case "blood"->Items.REDSTONE;case "fire"->Items.BLAZE_POWDER;case "ice"->Items.SNOWBALL;case "holy"->Items.GLOWSTONE_DUST;
      case "ender"->Items.ENDER_PEARL;case "eldritch"->Items.ENDER_EYE;case "lightning"->Items.LIGHTNING_ROD;case "nature"->Items.OAK_LEAVES;case "wind"->Items.FEATHER;default->Items.AMETHYST_SHARD;
   };}

   private void renderAtlasSchools(GuiGraphics g, int x, int y, int w) {
      g.drawString(font, "SCHOOL", x + 18, y + 82, 0xFF4B2518, false);
      g.drawString(font, "ARCHIVE", x + 265, y + 82, 0xFF4B2518, false);
      g.drawString(font, "MASTERY", x + 390, y + 82, 0xFF4B2518, false);
      g.drawString(font, "CASTS", x + 555, y + 82, 0xFF4B2518, false);
      for (int i = 0; i < Math.min(10, schools.size()); i++) {
         ResourceLocation page = schools.get(i); int rowY = y + 99 + i * 25;
         g.fill(x + 14, rowY, x + w - 14, rowY + 21, i % 2 == 0 ? 0x33A06A3A : 0x22906040);
         SchoolType type = SchoolRegistry.getSchool(page);
         String label = type == null ? page.getPath() : type.getDisplayName().getString();
         CompletionStats stats = completionFor(page);
         g.drawString(font, font.plainSubstrByWidth(label, 225), x + 18, rowY + 6, 0xFF3B2118, false);
         g.drawString(font, stats.spellsKnown() + "/" + stats.spellsTotal() + " (" + stats.percent() + "%)", x + 265, rowY + 6, 0xFF315477, false);
         int casts = GrimoireData.schoolCasts(master, page);
         g.drawString(font, "Rank " + GrimoireData.masteryRank(casts), x + 390, rowY + 6, 0xFF6B245F, false);
         g.drawString(font, Integer.toString(casts), x + 555, rowY + 6, 0xFF71533A, false);
      }
   }

   private List<ResourceLocation> atlasSources() {
      Set<ResourceLocation> sources = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
      if (school != null) for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school))
         sources.addAll(GrimoireData.sourceItemsForSpell(master, school, entry.id()));
      return new ArrayList<>(sources);
   }

   private List<ResourceLocation> spellsForSource(ResourceLocation source) {
      if (source == null || school == null) return List.of();
      List<ResourceLocation> result = new ArrayList<>();
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school))
         if (GrimoireData.sourceItemsForSpell(master, school, entry.id()).contains(source)) result.add(entry.id());
      result.sort(Comparator.comparing(this::name, String.CASE_INSENSITIVE_ORDER));
      return result;
   }

   /** Global provenance count used by the Relic Ledger. The Source Library is
    * intentionally class-local, while the Relic Ledger represents the entire
    * Master Grimoire. */
   private List<ResourceLocation> recordedSpellsForSource(ResourceLocation source) {
      if (source == null) return List.of();
      Set<ResourceLocation> result = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
      for (ResourceLocation page : GrimoireData.schools(master)) {
         for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page)) {
            if (GrimoireData.sourceItemsForSpell(master, page, entry.id()).contains(source)) result.add(entry.id());
         }
      }
      return List.copyOf(result);
   }

   /** Reports what an unabsorbed source can contribute without fabricating
    * provenance. Native inscriptions are exact; empty catalogue books use the
    * same guarded school/namespace fallback as the server import service. */
   private List<ResourceLocation> compatibleSpellsForSource(ResourceLocation source) {
      ItemStack stack = sourceStack(source);
      if (stack.isEmpty()) return List.of();
      Set<ResourceLocation> result = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
      IronSpellContainerAdapter.read(stack).forEach(snapshot -> result.add(snapshot.spellId()));
      if (!result.isEmpty()) return List.copyOf(result);

      Optional<ResourceLocation> hinted = BookSchoolHints.schoolFor(source)
         .or(() -> IronSpellBridge.INSTANCE.guessSchoolForBook(source));
      if (hinted.isPresent()) {
         for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues())
            if (spell != null && GrimoireCatalog.valid(spell, hinted.get())) result.add(spell.getSpellResource());
      } else if (stack.getItem() instanceof ISpellbook) {
         boolean universal = "irons_spellbooks".equals(source.getNamespace());
         for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
            ResourceLocation id = spell == null ? null : spell.getSpellResource();
            if (id != null && spell.isEnabled() && (universal || source.getNamespace().equals(id.getNamespace()))) result.add(id);
         }
      }
      return List.copyOf(result);
   }

   private void renderAtlasSources(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      List<ResourceLocation> sources = atlasSources();
      if (selectedSource == null || !sources.contains(selectedSource)) selectedSource = sources.isEmpty() ? null : sources.get(0);
      int listW = 242;
      g.drawString(font, "PROVEN SOURCE LIBRARY", x + 14, y + 84, 0xFF4B294E, false);
      g.drawString(font, "Select a source to inspect the inscriptions it taught", x + 14, y + 98, 0xFF71533A, false);
      int end = Math.min(sources.size(), atlasScroll[1] + 8);
      for (int i = atlasScroll[1]; i < end; i++) {
         ResourceLocation source = sources.get(i); int rowY = y + 119 + (i - atlasScroll[1]) * 30;
         boolean active = source.equals(selectedSource), hover = inside(mouseX, mouseY, x + 14, rowY, listW, 26);
         GrimoirePageStyle.row(g,x+14,rowY,listW,26,active,hover,0xFF977096);
         ItemStack stack = sourceStack(source);
         if (!stack.isEmpty()) g.renderItem(stack, x + 18, rowY + 5);
         else GrimoirePageStyle.centered(g,font, "?", x + 26, rowY + 9, active ? 0xFFFFE9B4 : 0xFF6B245F);
         String label = com.blueeyespark.schoolequipment.grimoire.SourcePresentation.name(source);
         g.drawString(font, font.plainSubstrByWidth(label, 143), x + 40, rowY + 5, active ? 0xFFFFE9B4 : 0xFF3B2118, false);
         g.drawString(font, source.getNamespace().replace('_', ' '), x + 40, rowY + 16, active ? 0xFFDDBDE4 : 0xFF71533A, false);
         int count = spellsForSource(source).size(); String countLabel = Integer.toString(count);
         g.drawString(font, countLabel, x + 248 - font.width(countLabel), rowY + 9, active ? 0xFFFFD45F : 0xFF743568, false);
         if (hover) g.renderTooltip(font,font.split(Component.literal(label+"\nSource type: "+source+"\nBase-item record; the original stack's spell/container NBT is not retained."),280),mouseX,mouseY);
      }
      renderAtlasScrollbar(g, x + 259, y + 119, 236, sources.size(), 8, atlasScroll[1]);
      int detailX = x + 280, detailW = w - 298;
      GrimoirePageStyle.panel(g,detailX,y+119,w-14-(detailX-x),236);
      if (selectedSource != null) {
         ItemStack stack = sourceStack(selectedSource);
         if (!stack.isEmpty()) g.renderItem(stack, detailX + 10, y + 130);
         String title = com.blueeyespark.schoolequipment.grimoire.SourcePresentation.name(selectedSource);
         g.drawString(font, font.plainSubstrByWidth(title, detailW - 36), detailX + 34, y + 132, 0xFF4B294E, false);
         List<ResourceLocation> taught = spellsForSource(selectedSource);
         g.drawString(font, taught.size() + " taught inscription" + (taught.size() == 1 ? "" : "s"), detailX + 10, y + 154, 0xFF47733A, false);
         g.drawString(font, "SELECT TO OPEN IN ARCHIVE", detailX + 10, y + 175, 0xFF743568, false);
         for (int i = 0; i < Math.min(8, taught.size()); i++) {
            ResourceLocation id = taught.get(i); int rowY = y + 190 + i * 20;
            boolean hover = inside(mouseX, mouseY, detailX + 8, rowY, detailW - 8, 18);
            g.fill(detailX + 8, rowY, x + w - 20, rowY + 18, hover ? 0xFF8D477F : 0x66D8B979);
            AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
            if (spell != null) renderSpellIcon(g, spell, detailX + 10, rowY + 1, 16); else renderProviderIcon(g, id, detailX + 10, rowY + 1, 16);
            g.drawString(font, font.plainSubstrByWidth(name(id), detailW - 42), detailX + 31, rowY + 5, hover ? 0xFFFFE9B4 : 0xFF3B2118, false);
         }
      } else g.drawWordWrap(font, Component.literal("No source provenance has been recorded for this class yet. Absorb a spellbook, scroll, or supported native source through the Codex."), detailX + 12, y + 132, detailW - 24, 0xFF71533A);
   }

   private List<ResourceLocation> atlasLearned() {
      if (school == null) return List.of();
      return GrimoireCatalog.entries(master, school).stream().filter(GrimoireCatalog.Entry::learned).map(GrimoireCatalog.Entry::id).toList();
   }

   private void renderAtlasLoadout(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      g.drawString(font, font.plainSubstrByWidth("Codex-equipped spells supplied to the active wand", w - 270), x + 18, y + 86, 0xFF71533A, false);
      almanacMiniTab(g, x + w - 234, y + 80, 100, "NOTEBOOK", false, mouseX, mouseY);
      g.fill(x + w - 126, y + 80, x + w - 18, y + 98, 0xFF6B245F);
      GrimoirePageStyle.centered(g,font, "BUILD PLANNING", x + w - 72, y + 85, 0xFFFFE9B4);
      List<GrimoireLoadoutProfiles.Profile> profiles = GrimoireLoadoutProfiles.list(master);
      String profileLine = GrimoireLoadoutProfiles.supported(master)?profiles.size()+"/"+GrimoireLoadoutProfiles.MAX_PROFILES+" SAVED PROFILES":"PROFILES UNAVAILABLE";
      g.drawString(font, profileLine, x + w - 18 - font.width(profileLine), y + 101, 0xFF743568, false);
      List<ResourceLocation> slots = GrimoireData.activeLoadoutSlots(master, school);
      for (int i = 0; i < 10; i++) {
         int sx = x + 18 + i * 27, sy = y + 119;
         g.fill(sx - 1, sy - 1, sx + 23, sy + 23, 0xFF6A4028); g.fill(sx, sy, sx + 22, sy + 22, 0xFF342052);
         ResourceLocation id = i < slots.size() ? slots.get(i) : null;
         if (id != null) {
            AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
            if (spell != null) renderSpellIcon(g, spell, sx + 2, sy + 2, 18); else renderProviderIcon(g, id, sx + 2, sy + 2, 18);
            if (inside(mouseX, mouseY, sx, sy, 22, 22)) g.renderTooltip(font, Component.literal("Remove " + name(id)), mouseX, mouseY);
         }
      }
      boolean profileData=GrimoireLoadoutProfiles.supported(master);
      profileStart=LoadoutProfileLayout.start(profileStart,profiles.size());
      profilePaintRevision=GrimoireData.revision(master);
      paintedProfiles=profileData?List.copyOf(profiles.subList(profileStart,LoadoutProfileLayout.end(profileStart,profiles.size()))):List.of();
      if(profileDeleteRevision!=profilePaintRevision||profiles.stream().noneMatch(p->p.id().equals(profileDeleteId)))profileDeleteId=null;
      var deleting=profiles.stream().filter(p->p.id().equals(profileDeleteId)).findFirst().orElse(null);
      String profileHeading=deleting==null?"SAVED CASTING PROFILES":"Delete "+deleting.name()+"?";
      g.drawString(font,font.plainSubstrByWidth(profileHeading,w-224),x+18,y+151,0xFF4B2518,false);
      int saveX=x+w-104;
      if(deleting!=null)almanacMiniTab(g,x+w-196,y+147,86,"CANCEL",false,mouseX,mouseY);
      g.fill(saveX,y+147,saveX+86,y+165,!profileData?0xFF9C8D73:inside(mouseX,mouseY,saveX,y+147,86,18)?0xFF9B4B91:deleting==null?0xFF713268:0xFF8A353F);
      GrimoirePageStyle.centered(g,font,deleting==null?"+ SAVE CURRENT":"CONFIRM DELETE",saveX+43,y+152,0xFFFFE9B4);
      int chipW=LoadoutProfileLayout.chipWidth(w);
      ResourceLocation equippedNative=GrimoireData.selectedNativeSpell(master,school);
      for(int i=0;i<paintedProfiles.size();i++){
         var profile=paintedProfiles.get(i);int px=x+18+i*(chipW+3),py=y+169;
         boolean hover=inside(mouseX,mouseY,px,py,chipW-20,22),activeClass=LoadoutProfileLayout.matchesCurrent(profile,school,slots,equippedNative);
         g.fill(px,py,px+chipW,py+22,hover?0xFF9B4B91:activeClass?0xFF713268:0xFF8A765B);
         g.drawString(font,font.plainSubstrByWidth(profile.name(),chipW-26),px+4,py+4,0xFFFFE9B4,false);
         g.drawString(font,profile.slots().size()+" spells",px+4,py+13,0xFFE5D3A2,false);
         boolean deleteHover=inside(mouseX,mouseY,px+chipW-19,py,19,22);
         g.fill(px+chipW-19,py,px+chipW,py+22,deleteHover?0xFFA54C59:0xFF613244);
         GrimoirePageStyle.centered(g,font,"X",px+chipW-9,py+7,0xFFFFE9B4);
         if(activeClass)g.fill(px,py+20,px+chipW-20,py+22,0xFFFFD86A);
         if(hover||deleteHover)g.renderTooltip(font,Component.literal(deleteHover?"Delete saved profile: "+profile.name()+" (confirmation required)":(activeClass?"Matches your equipped casting circle. ":"Apply this casting profile. ")+profile.name()+" | "+profile.school().getPath()+". Spells must still be inscribed."),mouseX,mouseY);
      }
      if(profiles.isEmpty())g.drawString(font,profileData?"Save your current casting circle to start a profile.":"Profiles unavailable; original data retained.",x+18,y+176,0xFF71533A,false);
      for(int i=0;i<2;i++){
         int bx=x+18+i*36;boolean enabled=i==0?profileStart>0:profileStart+4<profiles.size();
         g.fill(bx,y+194,bx+32,y+208,enabled?0xFF713268:0xFFD3C5A3);
         GrimoirePageStyle.centered(g,font,i==0?"<":">",bx+16,y+197,enabled?0xFFFFE9B4:0xFF88765A);
      }
      String range=!profileData?"Unavailable":profiles.isEmpty()?"0 saved":(profileStart+1)+"-"+(profileStart+paintedProfiles.size())+" / "+profiles.size()+" | X deletes a saved copy";
      g.drawString(font,font.plainSubstrByWidth(range,w-126),x+98,y+198,0xFF743568,false);
      ResourceLocation nativeSpell = equippedNative;
      String nativeLine = nativeSpell == null ? "Native wand: no external spell selected" : "Native wand: " + name(nativeSpell);
      g.drawString(font, font.plainSubstrByWidth(nativeLine, w - 36), x + 18, y + 210, nativeSpell == null ? 0xFF71533A : 0xFF6B245F, false);
      g.drawString(font, "AVAILABLE INSCRIPTIONS", x + 18, y + 226, 0xFF4B2518, false);
      List<ResourceLocation> learned = atlasLearned();
      if (learned.isEmpty()) {
         GrimoirePageStyle.centered(g,font, "No inscribed spells are available", x + w / 2, y + 270, 0xFF71533A);
         GrimoirePageStyle.centered(g,font, "Learn one in the Insight Shop or absorb a source", x + w / 2, y + 287, 0xFF8A7B68);
      }
      int learnedEnd = Math.min(learned.size(), atlasScroll[2] + 6);
      for (int i = atlasScroll[2]; i < learnedEnd; i++) {
         ResourceLocation id = learned.get(i); int shown = i - atlasScroll[2], col = shown % 2, row = shown / 2;
         int rx = x + 18 + col * ((w - 46) / 2 + 10), ry = y + 242 + row * 32, rw = (w - 46) / 2;
         boolean equippedNow = slots.contains(id), hover = inside(mouseX, mouseY, rx, ry, rw, 26);
         GrimoirePageStyle.row(g,rx,ry,rw,26,equippedNow,hover,0xFF977096);
         AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
         if (spell != null) renderSpellIcon(g, spell, rx + 4, ry + 4, 18); else renderProviderIcon(g, id, rx + 4, ry + 4, 18);
         g.drawString(font, font.plainSubstrByWidth(name(id), rw - 34), rx + 28, ry + 9, equippedNow ? 0xFFFFE9B4 : 0xFF3B2118, false);
         if (hover) g.renderComponentTooltip(font, atlasSpellSummary(id), mouseX, mouseY);
      }
      String loadoutPage = learned.isEmpty() ? "0 available" : (atlasScroll[2] + 1) + "-" + learnedEnd + " / " + learned.size();
      g.drawString(font, loadoutPage, x + w - 18 - font.width(loadoutPage), y + 226, 0xFF743568, false);
      renderAtlasScrollbar(g, x + w - 13, y + 242, 96, learned.size(), 6, atlasScroll[2]);
   }

   private List<Component> atlasSpellSummary(ResourceLocation id) {
      List<Component> lines = new ArrayList<>();
      int level = Math.max(1, GrimoireData.spellLevel(master, school, id));
      int casts = GrimoireData.castCount(master, school, id);
      AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
      lines.add(Component.literal(name(id)).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
      if (spell != null) {
         int preview = Math.min(level, spell.getMaxLevel());
         lines.add(Component.literal("Level " + level + "/" + spell.getMaxLevel() + "  Ã‚Â·  " + spell.getRarity(preview)).withStyle(net.minecraft.ChatFormatting.GOLD));
         lines.add(Component.literal("Mana " + spell.getManaCost(preview) + "  Ã‚Â·  Cooldown " + spell.getSpellCooldown() / 20f + "s").withStyle(net.minecraft.ChatFormatting.AQUA));
      } else {
         lines.add(Component.literal("Native provider spell  Ã‚Â·  tier " + level).withStyle(net.minecraft.ChatFormatting.GOLD));
      }
      lines.add(Component.literal("Mastery " + GrimoireData.masteryRank(casts) + "  Ã‚Â·  " + com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"cast","casts")).withStyle(net.minecraft.ChatFormatting.GRAY));
      int sources = GrimoireData.sourceItemsForSpell(master, school, id).size();
      lines.add(Component.literal(sources + " proven source" + (sources == 1 ? "" : "s")).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
      lines.add(Component.literal("Click to " + (GrimoireData.activeLoadoutSlots(master, school).contains(id) ? "remove from" : "add to") + " this class").withStyle(net.minecraft.ChatFormatting.GREEN));
      return lines;
   }

   private CompletionStats completionFor(ResourceLocation page) {
      if (page == null) return new CompletionStats(0, 0, 0, 0, 0);
      int known = 0, revealed = 0, total = 0, levels = 0, maxLevels = 0;
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page)) {
         AbstractSpell spell = entry.spell();
         int maximum = spell == null ? Math.max(1, entry.level()) : Math.max(1, spell.getMaxLevel());
         total++; maxLevels += maximum;
         if (entry.discovered()) revealed++;
         if (entry.learned()) { known++; levels += Math.min(maximum, Math.max(0, entry.level())); }
      }
      return new CompletionStats(known, revealed, total, levels, maxLevels);
   }

   private void renderAtlasStatistics(GuiGraphics g, int x, int y, int w) {
      List<Map.Entry<ResourceLocation, Integer>> rows = new ArrayList<>();
      for (ResourceLocation page : schools) for (GrimoireCatalog.Entry e : GrimoireCatalog.entries(master, page))
         if (e.learned()) rows.add(Map.entry(e.id(), GrimoireData.castCount(master, page, e.id())));
      rows.sort(Map.Entry.<ResourceLocation, Integer>comparingByValue().reversed());
      int totalCasts = schools.stream().mapToInt(page -> GrimoireData.schoolCasts(master, page)).sum();
      int practiced = schools.stream().mapToInt(this::distinctPracticedSpells).sum();
      Set<ResourceLocation> sources = new HashSet<>();
      for (ResourceLocation page : schools) for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page))
         sources.addAll(GrimoireData.sourceItemsForSpell(master, page, entry.id()));
      List<GrimoireData.InsightEntry> ledger = GrimoireData.insightHistory(master);
      var totals=com.blueeyespark.schoolequipment.grimoire.InsightJournalTotals.of(ledger);
      int cardW = Math.max(100, (w - 52) / 3);
      atlasCard(g, x + 14, y + 80, cardW, 58, "PRACTICE", com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(totalCasts,"verified cast","verified casts"), com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(practiced,"different spell","different spells"));
      atlasCard(g, x + 26 + cardW, y + 80, cardW, 58, "PROVENANCE", sources.size() + " unique sources", totalCompletion().spellsRevealed() + " identities revealed");
      atlasCard(g, x + 38 + cardW * 2, y + 80, cardW, 58, "RECENT INSIGHT", totals.earned() + " earned / " + totals.spent() + " spent", GrimoireData.insight(master) + " now | last " + totals.retained());
      g.drawString(font, "MOST PRACTICED INSCRIPTIONS", x + 18, y + 149, 0xFF4B294E, false);
      int statsEnd = Math.min(rows.size(), atlasScroll[3] + 8);
      for (int i = atlasScroll[3]; i < statsEnd; i++) {
         int shown = i - atlasScroll[3]; var entry = rows.get(i); int rowY = y + 166 + shown * 24;
         GrimoirePageStyle.row(g,x+14,rowY,w-28,21,false,false,entry.getValue()>0?0xFF66834B:0xFFA58F68);
         g.drawString(font,Integer.toString(i+1),x+21,rowY+6,0xFF8B6A47,false);
         var icon=GrimoireCatalog.exactIronSpell(entry.getKey());
         if(icon!=null)renderSpellIcon(g,icon,x+43,rowY+3,15);else renderProviderIcon(g,entry.getKey(),x+43,rowY+3,15);
         g.drawString(font,GrimoirePageStyle.ellipsis(font,name(entry.getKey()),w-200),x+65,rowY+6,0xFF3B2118,false);
         String casts = com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(entry.getValue(),"cast","casts");
         g.drawString(font, casts, x + w - 24 - font.width(casts), rowY + 6, 0xFF6B245F, false);
      }
      if (!rows.isEmpty()) {
         String page = (atlasScroll[3] + 1) + "-" + statsEnd + " / " + rows.size();
         g.drawString(font, page, x + w - 18 - font.width(page), y + 149, 0xFF743568, false);
      }
      renderAtlasScrollbar(g, x + w - 13, y + 166, 188, rows.size(), 8, atlasScroll[3]);
      if (rows.isEmpty()) g.drawString(font, "Cast an archived spell to begin recording practice.", x + 18, y + 174, 0xFF71533A, false);
   }

   private int exchangeSearchX() { return atlasLeft() + 292; }
   private int exchangeSearchY() { return atlasTop() + 53; }

   private void layoutExchangeSearch() {
      exchangeSearch.setX(exchangeSearchX() + 6);
      exchangeSearch.setY(exchangeSearchY() + 6);
      exchangeSearch.setWidth(SHOP_SEARCH_W - 30);
   }

   private void renderExchangeSearch(GuiGraphics g, int mouseX, int mouseY, float tick) {
      int x = exchangeSearchX(), y = exchangeSearchY();
      g.fill(x, y, x + SHOP_SEARCH_W, y + SHOP_SEARCH_H, exchangeSearch.isFocused() ? 0xFF743568 : 0xFFB99155);
      g.fill(x + 1, y + 1, x + SHOP_SEARCH_W - 1, y + SHOP_SEARCH_H - 1, 0xFFF1DFB5);
      exchangeSearch.render(g, mouseX, mouseY, tick);
      if (!exchangeSearch.getValue().isEmpty()) {
         int clearX = x + SHOP_SEARCH_W - 19;
         boolean hover = inside(mouseX, mouseY, clearX, y + 3, 16, 15);
         g.fill(clearX, y + 3, clearX + 16, y + 18, hover ? 0xFF9B4B91 : 0xFF6B245F);
         GrimoirePageStyle.centered(g,font, "x", clearX + 8, y + 6, 0xFFFFE9B4);
      }
   }

   private String exchangeQuery() {
      return compactShopQuery!=null?compactShopQuery:exchangeSearch == null ? "" : exchangeSearch.getValue().trim().toLowerCase(Locale.ROOT);
   }

   private List<RelicBuybackService.Entry> buybackEntries() {
      String query = exchangeQuery();
      return RelicBuybackService.entries(minecraft.player).stream()
         .filter(entry -> query.isEmpty() || stackSearchText(entry.stack()).toLowerCase(Locale.ROOT).contains(query))
         .toList();
   }

   private List<SlotUpgradeReclamation.Entry> slotReclamationEntries() {
      String query = exchangeQuery();
      return slotUpgradeSnapshot.stream()
         .filter(entry -> query.isEmpty() || (humanize(entry.slot()) + " slots accessory slot upgrade Arcane Horizons school_equipment_complements")
            .toLowerCase(Locale.ROOT).contains(query))
         .toList();
   }

   private List<GrimoireCatalog.Entry> shopEntries() {
      if (school == null) return List.of();
      String query = exchangeQuery();
      List<GrimoireCatalog.Entry> result = new ArrayList<>(shopInscriptionQuotes.values().stream()
         .filter(quote -> quote.school().equals(school))
         .map(quote -> new GrimoireCatalog.Entry(quote.spell(),GrimoireData.spellLevel(master,school,quote.spell()),
            GrimoireData.isDiscovered(master,school,quote.spell()),GrimoireCatalog.exactIronSpell(quote.spell())))
         .filter(e -> !e.learned() && e.spell() != null)
         .filter(e -> query.isEmpty() || (name(e.id()) + " " + e.id() + " " + humanize(e.id().getNamespace()))
            .toLowerCase(Locale.ROOT).contains(query)).toList());
      Comparator<GrimoireCatalog.Entry> byName = Comparator.comparing(e -> name(e.id()), String.CASE_INSENSITIVE_ORDER);
      Comparator<GrimoireCatalog.Entry> byCost = Comparator.comparingInt(e -> shopUnlockCost(e.spell()));
      if (shopSort == 1) result.sort(byName);
      else if (shopSort == 2) result.sort(Comparator.comparingInt((GrimoireCatalog.Entry e) -> e.spell().getRarity(Math.max(1, e.spell().getMinLevel())).getValue()).thenComparing(byCost).thenComparing(byName));
      else result.sort(Comparator.comparing((GrimoireCatalog.Entry e) -> !shopAvailable(e)).thenComparing(byCost).thenComparing(byName));
      return result;
   }

   private boolean shopAvailable(GrimoireCatalog.Entry entry) {
      AbstractSpell spell = entry.spell();
      var quote=spell==null?null:shopInscriptionQuotes.get(entry.id());
      return shopCatalogReceived && quote!=null && quote.requirement().isEmpty() && GrimoireData.insight(master)>=quote.price();
   }

   private String shopSortLabel() {
      return switch (shopSort) { case 1 -> "SORT: NAME"; case 2 -> "SORT: RARITY"; default -> "SORT: READY"; };
   }

   private void renderAtlasShop(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      int modeX = x + w - 322;
      g.fill(modeX, y + 78, modeX + 98, y + 96, !relicShop ? 0xFF6B245F : 0xFFB99561);
      g.fill(modeX + 104, y + 78, modeX + 204, y + 96, relicShop && !villagerShop ? 0xFF6B245F : 0xFFB99561);
      g.fill(modeX + 210, y + 78, modeX + 316, y + 96, villagerShop ? 0xFF6B245F : 0xFFB99561);
      GrimoirePageStyle.centered(g,font, "INSCRIPTIONS", modeX + 49, y + 84, !relicShop ? 0xFFFFE9B4 : 0xFF4B2518);
      GrimoirePageStyle.centered(g,font, "RELIC ORDERS", modeX + 154, y + 84, relicShop && !villagerShop ? 0xFFFFE9B4 : 0xFF4B2518);
      GrimoirePageStyle.centered(g,font, "VILLAGER MARKET", modeX + 263, y + 84, villagerShop ? 0xFFFFE9B4 : 0xFF4B2518);
      GrimoirePageStyle.row(g,x+18,y+78,142,18,false,inside(mouseX,mouseY,x+18,y+78,142,18),0xFF977096);GrimoirePageStyle.centered(g,font,"STORAGE UPGRADES",x+89,y+84,0xFF4B2518);
      if (villagerShop) { renderVillagerMarket(g,x,y,w,mouseX,mouseY); return; }
      if (relicShop) { renderRelicShop(g, x, y, w, mouseX, mouseY); return; }

      g.drawString(font, "INSIGHT DENOMINATIONS", x + 18, y + 96, 0xFF743568, false);
      List<ItemStack> crystals = insightCrystals();
      for (int i = 0; i < crystals.size(); i++) {
         int cx = x + 18 + i * 42;
         g.renderItem(crystals.get(i), cx, y + 108);
         int value = ((com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem)crystals.get(i).getItem()).insightValue();
         GrimoirePageStyle.centered(g,font, Integer.toString(value), cx + 8, y + 127, 0xFF6B245F);
         if (inside(mouseX, mouseY, cx, y + 108, 16, 16)) g.renderTooltip(font, crystals.get(i), mouseX, mouseY);
      }
      List<GrimoireCatalog.Entry> shop = shopEntries();
      long affordable = shop.stream().filter(this::shopAvailable).count();
      String summary = affordable + " ready now  |  " + shop.size() + " missing  |  source absorption is free";
      g.drawString(font, font.plainSubstrByWidth(summary, w - 142), x + 18, y + 148, 0xFF71533A, false);
      int sortX = x + w - 118;
      g.fill(sortX, y + 141, sortX + 100, y + 159, 0xFF6B245F);
      GrimoirePageStyle.centered(g,font, shopSortLabel(), sortX + 50, y + 147, 0xFFFFE9B4);
      atlasScroll[4] = Math.min(atlasScroll[4], Math.max(0, shop.size() - 8));
      int shopEnd = Math.min(shop.size(), atlasScroll[4] + 8);
      for (int i = atlasScroll[4]; i < shopEnd; i++) {
         int shown = i - atlasScroll[4]; GrimoireCatalog.Entry entry = shop.get(i); int rowY = y + 165 + shown * 26;
         int cost = shopUnlockCost(entry.spell()); boolean allowed = shopAvailable(entry);
         boolean focused = Objects.equals(selected, entry.id());
         g.fill(x + 14, rowY, x + w - 14, rowY + 23, focused ? 0x55743268 : i % 2 == 0 ? 0x33A06A3A : 0x22906040);
         if (focused) g.fill(x + 14, rowY, x + 17, rowY + 23, 0xFF9B4B91);
         renderSpellIcon(g, entry.spell(), x + 19, rowY + 3, 17);
         g.drawString(font, font.plainSubstrByWidth(name(entry.id()), w - 176), x + 44, rowY + 7, 0xFF3B2118, false);
         int bx = x + w - 112; boolean hover = inside(mouseX, mouseY, bx, rowY + 2, 92, 19);
         g.fill(bx, rowY + 2, bx + 92, rowY + 21, allowed ? (hover ? 0xFF9B4B91 : 0xFF6B245F) : 0xFF766B61);
         GrimoirePageStyle.centered(g,font, ledgerText(cost + " Insight",84), bx + 46, rowY + 7, 0xFFF6E9C9);
         if (hover && !allowed) {
            String reason = !shopInscriptionQuotes.get(entry.id()).requirement().isEmpty()
               ? shopInscriptionQuotes.get(entry.id()).requirement()
               : "Need " + Math.max(0, cost - GrimoireData.insight(master)) + " more Insight";
            g.renderTooltip(font, Component.literal(reason), mouseX, mouseY);
         }
      }
      if (!shop.isEmpty()) {
         String page = (atlasScroll[4] + 1) + "-" + shopEnd + " / " + shop.size();
         g.drawString(font, page, x + w - 18 - font.width(page), y + 378, 0xFF743568, false);
      }
      renderAtlasScrollbar(g, x + w - 13, y + 165, 189, shop.size(), 8, atlasScroll[4]);
      if (shop.isEmpty()) g.drawString(font, exchangeQuery().isEmpty()
         ? shopCatalogReceived ? "No purchasable Iron inscriptions remain on this school page." : "Loading server shop quotes..."
         : "No inscriptions match this search on this school page.", x + 18, y + 170, 0xFF47733A, false);
   }

   private List<ResourceLocation> marketProfessions = List.of();
   private int marketSnapshotTicks;

   public void applyVillagerSnapshot(List<ResourceLocation> professions, ResourceLocation profession, List<VillagerInsightMarket.Entry> entries) {
      compactShopEpoch++;paintedMarket.clear();
      if (marketProfessions.isEmpty()) villagerProfession = Math.max(0, professions.indexOf(profession));
      marketProfessions = List.copyOf(professions);
      villagerOfferCache.put(profession, List.copyOf(entries));
      for(var id:wishAvailability.observe(profession,entries))if(minecraft.player!=null)
         minecraft.player.displayClientMessage(Component.literal("Wishlist: "+id+" is now observed in stock at "+profession+". Review the current offer; stock is not reserved.").withStyle(ChatFormatting.LIGHT_PURPLE),false);
   }
   public void applyWishlist(com.blueeyespark.schoolequipment.network.WishlistSnapshotPacket packet){
      if(!matches(packet.bookId()) || !Objects.equals(wishlistRequestId,packet.requestId()))return;
      wishlistRequestId=null;acceptWishlist(packet.snapshot());
   }
   public void acceptWishlist(com.blueeyespark.schoolequipment.grimoire.GrimoireWishlist.Snapshot next){
      if(wishlist!=null && next.revision()<wishlist.revision())return;
      wishlist=next;wishAvailability.setWanted(next.items());
      // Cached professions establish baselines only; adding a wish is not a fabricated restock.
      for(var entry:villagerOfferCache.entrySet())wishAvailability.observe(entry.getKey(),entry.getValue());
   }
   private void requestWishlist(){
      if(!ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.WISHLIST))return;
      wishlistRequestId=UUID.randomUUID();
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(new com.blueeyespark.schoolequipment.network.ManageWishlistPacket(bookId,wishlistRequestId,wishlist==null?0:wishlist.revision(),
         com.blueeyespark.schoolequipment.grimoire.GrimoireWishlist.Action.REQUEST,ResourceLocation.tryParse("minecraft:air")));
   }

   private ResourceLocation currentMarketProfession() {
      if (marketProfessions.isEmpty()) return new ResourceLocation("minecraft", "librarian");
      villagerProfession = Math.min(villagerProfession, marketProfessions.size() - 1);
      return marketProfessions.get(villagerProfession);
   }

   private void requestMarketSnapshot() {
      ArcaneHorizonsNetwork.CHANNEL.sendToServer(
         new com.blueeyespark.schoolequipment.network.RequestVillagerMarketSnapshotPacket(bookId, currentMarketProfession()));
   }

   private List<VillagerInsightMarket.Entry> villagerOffers() {
      String q = exchangeQuery();
      return villagerOfferCache.getOrDefault(currentMarketProfession(), List.of()).stream()
         .filter(e -> q.isEmpty() || stackSearchText(e.result()).contains(q) || tradeSearchText(e).contains(q))
         .sorted(Comparator.comparingInt(VillagerInsightMarket.Entry::level).thenComparingInt(VillagerInsightMarket.Entry::slot)).toList();
   }

   private String tradeSearchText(VillagerInsightMarket.Entry entry) {
      return (entry.profession()+" "+villagerLevelName(entry.level())+" level "+entry.level()+" "
         +stackSearchText(entry.costA())+" "+stackSearchText(entry.costB())+" insight").toLowerCase(Locale.ROOT);
   }

   private String stackSearchText(ItemStack stack) {
      if (stack.isEmpty()) return "";
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      String name;
      try { name=stack.copy().getHoverName().getString(); }
      catch(RuntimeException | LinkageError unsafeProvider){name=id.toString();}
      return com.blueeyespark.schoolequipment.grimoire.BarterOfferSelection.searchText(name,id,humanize(id.getNamespace()));
   }

   private static String villagerLevelName(int level) {
      return switch(level){case 1->"Novice";case 2->"Apprentice";case 3->"Journeyman";case 4->"Expert";default->"Master";};
   }

   private void renderVillagerMarket(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      ResourceLocation profession = currentMarketProfession();
      g.fill(x+18,y+106,x+42,y+125,0xFF6B245F); g.fill(x+250,y+106,x+274,y+125,0xFF6B245F);
      GrimoirePageStyle.centered(g,font,"<",x+30,y+112,0xFFFFE9B4); GrimoirePageStyle.centered(g,font,">",x+262,y+112,0xFFFFE9B4);
      GrimoirePageStyle.centered(g,font,font.plainSubstrByWidth(humanize(profession.getPath()),180),x+146,y+112,0xFF4B2518);
      String status = VillagerInsightMarket.WANDERING_TRADER.equals(profession) ? "Common / rare pools" : "Same-level rotating rows";
      g.drawString(font,font.plainSubstrByWidth(status,Math.max(1,w-308)),x+290,y+112,0xFF47733A,false);
      g.fill(x+18,y+128,x+96,y+144,0xFF6B245F);GrimoirePageStyle.centered(g,font,"JOURNAL",x+57,y+132,0xFFFFE9B4);
      g.fill(x+102,y+128,x+180,y+144,0xFF6B245F);GrimoirePageStyle.centered(g,font,"WISHLIST",x+141,y+132,0xFFFFE9B4);
      if(w>=360){g.fill(x+186,y+128,x+264,y+144,0xFF6B245F);GrimoirePageStyle.centered(g,font,"REPUTATION",x+225,y+132,0xFFFFE9B4);}
      List<VillagerInsightMarket.Entry> offers = villagerOffers();
      atlasScroll[4] = Math.min(atlasScroll[4],Math.max(0,offers.size()-5));
      int end = Math.min(offers.size(),atlasScroll[4]+5), bx = x+w-232;
      paintedMarket.paint(profession,exchangeQuery(),atlasScroll[4],offers.subList(atlasScroll[4],end));
      if (offers.isEmpty()) g.drawString(font, villagerOfferCache.containsKey(profession)
         ? exchangeQuery().isEmpty() ? "No safe offers yet; unavailable listings retry at restock." : "No trades match this search."
         : "Loading exact server offers...", x+20,y+164,0xFF71533A,false);
      for (int i=atlasScroll[4]; i<end; i++) {
         var offer=offers.get(i); int rowY=y+148+(i-atlasScroll[4])*40;
         boolean ready=offer.inStock() && pendingTicks==0;
         boolean nativeReady=ready && VillagerInsightMarket.takeInputs(minecraft.player,offer.costA(),offer.costB(),false);
         boolean insightReady=ready && offer.insightCost()>0 && GrimoireData.insight(master)>=offer.insightCost();
         GrimoirePageStyle.row(g,x+14,rowY,w-28,36,false,inside(mouseX,mouseY,x+14,rowY,w-28,36),0xFF977096);
         if(inside(mouseX,mouseY,x+48,rowY+3,Math.max(1,w-290),32))g.fill(x+45,rowY+2,bx-6,rowY+34,0xFFECDDAD);
         g.fill(x+14,rowY,x+18,rowY+36,ready?0xFF47733A:0xFF8A352E);
         g.renderItem(offer.result(),x+24,rowY+10);
         boolean wished=wishlist!=null && wishlist.items().contains(BuiltInRegistries.ITEM.getKey(offer.result().getItem()));
         g.drawString(font,font.plainSubstrByWidth((wished?"* ":"")+offer.result().getCount()+" "+offer.result().getHoverName().getString(),Math.max(1,w-290)),x+48,rowY+5,0xFF3B2118,false);
         String tier=VillagerInsightMarket.WANDERING_TRADER.equals(profession) ? (offer.level()==1?"Common":"Rare") : villagerLevelName(offer.level());
         g.drawString(font,font.plainSubstrByWidth(tier+" | stock "+Math.max(0,offer.maxUses()-offer.uses())+"/"+offer.maxUses(),Math.max(1,w-290)),x+48,rowY+15,0xFF71533A,false);
         String nativeInputs=offer.costA().getCount()+" "+offer.costA().getHoverName().getString()
            +(offer.costB().isEmpty()?"":" + "+offer.costB().getCount()+" "+offer.costB().getHoverName().getString());
         g.drawString(font,ledgerText("Inputs: "+nativeInputs,Math.max(1,w-290)),x+48,rowY+25,0xFF71533A,false);
         GrimoirePageStyle.control(g,bx,rowY+7,94,24,false,inside(mouseX,mouseY,bx,rowY+7,94,24),nativeReady);
         GrimoirePageStyle.control(g,bx+100,rowY+7,112,24,false,inside(mouseX,mouseY,bx+100,rowY+7,112,24),insightReady);
         GrimoirePageStyle.centered(g,font,offer.inStock()?"TRADE ITEMS":"SOLD OUT",bx+47,rowY+15,nativeReady?0xFFFFE9B4:0xFF77664D);
         GrimoirePageStyle.centered(g,font,offer.insightCost()>0?offer.insightCost()+" Insight":"ITEMS ONLY",bx+156,rowY+15,insightReady?0xFFFFE9B4:0xFF77664D);
         if (inside(mouseX,mouseY,x+20,rowY+5,24,29)) g.renderTooltip(font,offer.result(),mouseX,mouseY);
         else if (inside(mouseX,mouseY,bx,rowY+3,212,32) || Screen.hasShiftDown() && inside(mouseX,mouseY,x+48,rowY+3,Math.max(1,w-290),32)) {
            String inputs=offer.costA().getCount()+" "+offer.costA().getHoverName().getString()
               +(offer.costB().isEmpty()?"":" + "+offer.costB().getCount()+" "+offer.costB().getHoverName().getString());
            String availability = !offer.inStock()
               ? "Sold out. Restock in about "+((VillagerInsightMarket.ticksUntilRestock(minecraft.level.getGameTime())+19L)/20L)+" game seconds."
               : isPending() ? "Waiting for the server to confirm the previous action."
               : inside(mouseX,mouseY,bx,rowY+7,94,24) && !nativeReady ? "Missing original inputs; Insight will not be charged instead."
               : inside(mouseX,mouseY,bx+100,rowY+7,112,24) && offer.insightCost()==0 ? "Pack policy requires the original items for this trade."
               : inside(mouseX,mouseY,bx+100,rowY+7,112,24) && !insightReady ? "Need "+Math.max(0,offer.insightCost()-GrimoireData.insight(master))+" more Insight."
               : "Both payment options share this stock.";
            g.renderComponentTooltip(font,List.of(Component.literal("Original inputs: "+inputs),
               Component.literal("Insight is an alternative for the complete trade, not an extra charge.").withStyle(ChatFormatting.GRAY),
               Component.literal(availability).withStyle(ChatFormatting.DARK_GREEN)),mouseX,mouseY);
         }
      }
      renderAtlasScrollbar(g,x+w-13,y+148,196,offers.size(),5,atlasScroll[4]);
      String page=offers.isEmpty()?"0 offers":(atlasScroll[4]+1)+"-"+end+" / "+offers.size();
      g.drawString(font,page,x+w-18-font.width(page),y+130,0xFF743568,false);
      g.drawString(font,font.plainSubstrByWidth("Click trade details for BARTER PLANNER. Book-only stock; normal villagers unchanged.",w-36),x+18,y+358,0xFF47733A,false);
   }

   private void renderRelicShop(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      int subX = x + 18;
      g.fill(subX, y + 102, subX + 72, y + 119, !relicCommissions && !relicReturns ? 0xFF743568 : 0xFFB99155);
      g.fill(subX + 78, y + 102, subX + 178, y + 119, relicCommissions ? 0xFF743568 : 0xFFB99155);
      g.fill(subX + 184, y + 102, subX + 264, y + 119, relicReturns ? 0xFF743568 : 0xFFB99155);
      GrimoirePageStyle.centered(g,font, "CATALOG", subX + 36, y + 107, !relicCommissions && !relicReturns ? 0xFFFFE9B4 : 0xFF4B2518);
      GrimoirePageStyle.centered(g,font, "COMMISSIONS", subX + 128, y + 107, relicCommissions ? 0xFFFFE9B4 : 0xFF4B2518);
      GrimoirePageStyle.centered(g,font, "RECLAIM", subX + 224, y + 107, relicReturns ? 0xFFFFE9B4 : 0xFF4B2518);
      if (relicCommissions) { renderRelicCommissions(g, x, y, w, mouseX, mouseY); return; }
      if (relicReturns) { renderSlotReclamation(g, x, y, w, mouseX, mouseY); return; }
      int filterX = x + w - 226;
      g.fill(filterX, y + 124, filterX + 104, y + 141, 0xFFB99155);
      g.fill(filterX + 110, y + 124, filterX + 214, y + 141, 0xFFB99155);
      GrimoirePageStyle.centered(g,font, font.plainSubstrByWidth(relicKindLabel(), 96), filterX + 52, y + 129, 0xFF4B2518);
      GrimoirePageStyle.centered(g,font, relicProviderLabel(), filterX + 162, y + 129, 0xFF4B2518);
      renderExchangeSort(g,x,y);
      int balance = GrimoireData.insight(master);
      List<GrimoireRelicShop.Offer> offers = relicOffers();
      atlasScroll[4] = Math.min(atlasScroll[4], Math.max(0, offers.size() - 5));
      int end = Math.min(offers.size(), atlasScroll[4] + 5);
      for (int i = atlasScroll[4]; i < end; i++) {
         var offer = offers.get(i); ItemStack stack = offer.create(); int rowY = y + 148 + (i - atlasScroll[4]) * 42;
         boolean affordable = balance >= offer.insightCost();
         GrimoirePageStyle.row(g,x+14,rowY,w-28,37,false,inside(mouseX,mouseY,x+14,rowY,w-28,37),0xFF977096);
         g.fill(x + 14, rowY, x + 18, rowY + 37, affordable ? 0xFF47733A : 0xFF8A352E);
         g.renderItem(stack, x + 24, rowY + 10);
         g.drawString(font, font.plainSubstrByWidth(offer.name(), w - 205), x + 48, rowY + 7, 0xFF3B2118, false);
         String source = humanize(offer.itemId().getNamespace()) + "  |  " + humanize(offer.kind().name());
         g.drawString(font, font.plainSubstrByWidth(source, w - 205), x + 48, rowY + 21, 0xFF71533A, false);
         int bx = x + w - 126; boolean hover = inside(mouseX, mouseY, bx, rowY + 8, 104, 22);
         GrimoirePageStyle.control(g,bx,rowY+8,104,22,false,hover,affordable);
         GrimoirePageStyle.centered(g,font, offer.insightCost() + " Insight", bx + 52, rowY + 15, affordable?0xFFFFE9B4:0xFF77664D);
         if (inside(mouseX, mouseY, x + 20, rowY + 5, 24, 27)) g.renderTooltip(font, stack, mouseX, mouseY);
         else if (Screen.hasShiftDown() && inside(mouseX, mouseY, x + 48, rowY + 4, Math.max(1, w - 190), 31))
            g.renderComponentTooltip(font, List.of(Component.literal(humanize(offer.itemId().getNamespace()) + " | " + offer.name()).withStyle(ChatFormatting.DARK_PURPLE),
               Component.literal(offer.description()).withStyle(ChatFormatting.DARK_GRAY)), mouseX, mouseY);
         if (hover && !affordable) g.renderTooltip(font, Component.literal("Need " + (offer.insightCost() - balance) + " more Insight"), mouseX, mouseY);
      }
      renderAtlasScrollbar(g, x + w - 13, y + 148, 205, offers.size(), 5, atlasScroll[4]);
      String page = offers.isEmpty() ? "0 offers" : (atlasScroll[4] + 1) + "-" + end + " / " + offers.size();
      g.drawString(font, page, x + w - 18 - font.width(page), y + 112, 0xFF743568, false);
      if (offers.isEmpty()) GrimoirePageStyle.centered(g,font, shopCatalogReceived?"No relics match the search and filters.":"Loading server shop quotes...", x + w / 2, y + 215, 0xFF71533A);
      g.drawString(font, font.plainSubstrByWidth("Orders are recorded in the Research Ledger; native progression is unchanged.", w - 36), x + 18, y + 365, 0xFF47733A, false);
   }

   private void renderSlotReclamation(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      g.fill(x + 18, y + 125, x + 126, y + 143, relicReturnSlots ? 0xFFB99155 : 0xFF743568);
      g.fill(x + 132, y + 125, x + 240, y + 143, relicReturnSlots ? 0xFF743568 : 0xFFB99155);
      GrimoirePageStyle.centered(g,font, "ITEM BUYBACK", x + 72, y + 130, relicReturnSlots ? 0xFF4B2518 : 0xFFFFE9B4);
      GrimoirePageStyle.centered(g,font, "SLOT UNDO", x + 186, y + 130, relicReturnSlots ? 0xFFFFE9B4 : 0xFF4B2518);
      if (!relicReturnSlots) { renderItemBuyback(g, x, y, w, mouseX, mouseY); return; }
      g.drawString(font, font.plainSubstrByWidth("Shift-click Insight to sell, or return item.", w - 268), x + 250, y + 130, 0xFF47733A, false);
      List<SlotUpgradeReclamation.Entry> entries = slotReclamationEntries();
      atlasScroll[4] = Math.min(atlasScroll[4], Math.max(0, entries.size() - 5));
      int end = Math.min(entries.size(), atlasScroll[4] + 5);
      for (int i = atlasScroll[4]; i < end; i++) {
         var entry = entries.get(i); int rowY = y + 151 + (i - atlasScroll[4]) * 42;
         GrimoirePageStyle.row(g,x+14,rowY,w-28,37,false,inside(mouseX,mouseY,x+14,rowY,w-28,37),0xFF977096);
         g.fill(x + 14, rowY, x + 18, rowY + 37, entry.installed() == 0 ? 0xFF766B61 : entry.removable() ? 0xFF47733A : 0xFFB07832);
         g.renderItem(new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get()), x + 24, rowY + 10);
         g.drawString(font, font.plainSubstrByWidth(humanize(entry.slot()) + " slots", w - 282), x + 48, rowY + 7, 0xFF3B2118, false);
         String detail = entry.totalSlots() + " total | " + entry.installed() + " returnable upgrades";
         g.drawString(font, font.plainSubstrByWidth(detail, w - 282), x + 48, rowY + 21, 0xFF71533A, false);
         int returnX = x + w - 222, sellX = x + w - 130;
         boolean returnHover = inside(mouseX, mouseY, returnX, rowY + 8, 86, 22);
         boolean sellHover = inside(mouseX, mouseY, sellX, rowY + 8, 108, 22);
         if (entry.installed() > 0) {
            g.fill(returnX, rowY + 8, returnX + 86, rowY + 30, entry.removable() ? (returnHover ? 0xFF9C633C : 0xFF784527) : 0xFF766B61);
            GrimoirePageStyle.centered(g,font, "RETURN ITEM", returnX + 43, rowY + 15, 0xFFFFE9B4);
         }
         boolean canSell = entry.removable() && entry.buyback() > 0
            && (long)GrimoireData.insight(master) + entry.buyback() <= Integer.MAX_VALUE;
         g.fill(sellX, rowY + 8, sellX + 108, rowY + 30, canSell ? (sellHover && Screen.hasShiftDown() ? 0xFF8D477F : 0xFF6B245F) : 0xFF766B61);
         GrimoirePageStyle.centered(g,font, entry.installed() == 0 ? "PROTECTED" : entry.buyback() == 0 ? "NO REFUND" : "+" + entry.buyback() + " Insight", sellX + 54, rowY + 15, 0xFFFFE9B4);
         if (returnHover || sellHover) g.renderTooltip(font, Component.literal(entry.installed() == 0
            ? "Base, equipment, and other-mod slots cannot be sold."
            : !entry.removable() ? "Empty all ending equipment and cosmetic slots that would be removed."
            : returnHover ? "Remove one installed upgrade and return its physical item."
            : entry.buyback() == 0 ? "This item has no Insight refund. Use Return Item instead."
            : !canSell ? "Spend some Insight before receiving this full payout, or use Return Item."
            : "Hold Shift and click: remove one upgrade for +" + entry.buyback() + " Insight. No item is returned."), mouseX, mouseY);
      }
      renderAtlasScrollbar(g, x + w - 13, y + 151, 205, entries.size(), 5, atlasScroll[4]);
      if (entries.isEmpty()) {
         GrimoirePageStyle.centered(g,font, !slotSnapshotReceived ? "Loading your Curios slots from the server..."
            : exchangeQuery().isEmpty() ? "No Curios slots are available." : "No Curios slot types match this search.", x + w / 2, y + 210, 0xFF71533A);
      }
      String page = entries.isEmpty() ? "0 slot types" : (atlasScroll[4] + 1) + "-" + end + " / " + entries.size() + " slot types";
      g.drawString(font, page, x + w - 18 - font.width(page), y + 112, 0xFF743568, false);
      g.drawString(font, font.plainSubstrByWidth("Arcane Horizons / SEC upgrades can be returned or sold; base and gear slots stay.", w - 36), x + 18, y + 365, 0xFF47733A, false);
   }

   private void renderItemBuyback(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      g.drawString(font, font.plainSubstrByWidth("Shift-click to sell one item.", w - 268), x + 250, y + 130, 0xFF47733A, false);
      List<RelicBuybackService.Entry> entries = buybackEntries();
      atlasScroll[4] = Math.min(atlasScroll[4], Math.max(0, entries.size() - 5));
      int end = Math.min(entries.size(), atlasScroll[4] + 5);
      for (int i = atlasScroll[4]; i < end; i++) {
         var entry = entries.get(i); ItemStack stack = entry.stack(); int rowY = y + 151 + (i - atlasScroll[4]) * 42;
         GrimoirePageStyle.row(g,x+14,rowY,w-28,37,false,inside(mouseX,mouseY,x+14,rowY,w-28,37),0xFF977096);
         g.fill(x + 14, rowY, x + 18, rowY + 37, entry.ordered() ? 0xFF47733A : 0xFFB07832);
         g.renderItem(stack, x + 24, rowY + 10);
         g.drawString(font, ledgerText(stack.getCount() + " x " + stack.getHoverName().getString(), w - 235), x + 48, rowY + 7, 0xFF3B2118, false);
         ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
         g.drawString(font, entry.ordered() ? "Exchange return" : "Item salvage", x + 48, rowY + 21, 0xFF71533A, false);
         int bx = x + w - 146; boolean hover = inside(mouseX, mouseY, bx, rowY + 8, 124, 22);
         boolean canReceive = (long)GrimoireData.insight(master) + entry.value() <= Integer.MAX_VALUE;
         g.fill(bx, rowY + 8, bx + 124, rowY + 30, !canReceive ? 0xFF766B61 : hover && Screen.hasShiftDown() ? 0xFF8D477F : 0xFF6B245F);
         GrimoirePageStyle.centered(g,font, "+" + entry.value() + " Insight", bx + 62, rowY + 15, 0xFFFFE9B4);
         if (inside(mouseX, mouseY, x + 20, rowY + 5, 24, 27)) g.renderTooltip(font, stack, mouseX, mouseY);
         else if (hover) g.renderComponentTooltip(font, List.of(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_PURPLE),
            Component.literal(canReceive ? "Hold Shift and click to sell ONE item at this price."
               : "Spend some Insight first. The item is kept if its full payout will not fit.").withStyle(ChatFormatting.DARK_GRAY)), mouseX, mouseY);
      }
      renderAtlasScrollbar(g, x + w - 13, y + 151, 205, entries.size(), 5, atlasScroll[4]);
      if (entries.isEmpty()) GrimoirePageStyle.centered(g,font, exchangeQuery().isEmpty()
         ? "No eligible inventory or offhand items. Unequip armor before selling it." : "No eligible equipment matches this search.", x + w / 2, y + 215, 0xFF71533A);
      g.drawString(font, font.plainSubstrByWidth("Per-item refunds up to 50%. Equipped armor and Curios stay protected.", w - 36), x + 18, y + 365, 0xFF47733A, false);
   }

   private void renderRelicCommissions(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
      renderExchangeSort(g,x,y);
      int providerX=x+w-226;
      g.fill(providerX,y+124,providerX+104,y+141,0xFFB99155);
      GrimoirePageStyle.centered(g,font,ledgerText(relicProviderLabel(),92),providerX+52,y+129,0xFF4B2518);
      almanacMiniTab(g,providerX+110,y+124,104,shopCatalogReceived?"SPECIAL ORDER":"LOADING...",false,mouseX,mouseY);
      List<GrimoireCommissionShop.Offer> offers=commissionOffers();
      atlasScroll[4]=Math.min(atlasScroll[4],Math.max(0,offers.size()-5));
      int end=Math.min(offers.size(),atlasScroll[4]+5);
      for(int i=atlasScroll[4];i<end;i++) {
         var offer=offers.get(i);int rowY=y+151+(i-atlasScroll[4])*42;
         commissionCard(g,x+18,rowY,w-36,offer.title(),offer.description(),offer.cost(),mouseX,mouseY);
      }
      renderAtlasScrollbar(g,x+w-13,y+151,207,offers.size(),5,atlasScroll[4]);
      String page=offers.isEmpty()?"0 commissions":(atlasScroll[4]+1)+"-"+end+" / "+offers.size();
      g.drawString(font,page,x+w-18-font.width(page),y+112,0xFF743568,false);
      if(offers.isEmpty())GrimoirePageStyle.centered(g,font,shopCatalogReceived
         ? "No complete provider kits match the search and filters." : "Loading server commission quotes...",x+w/2,y+210,0xFF71533A);
      g.drawString(font,ledgerText("Shift-click confirms a random provider kit. Incomplete kits are never charged.",w-36),x+18,y+365,0xFF47733A,false);
   }

   private List<GrimoireCommissionShop.Offer> commissionOffers() {
      String query=exchangeQuery(), provider=selectedShopProvider();
      Comparator<GrimoireCommissionShop.Offer> name=Comparator.comparing(GrimoireCommissionShop.Offer::title,String.CASE_INSENSITIVE_ORDER);
      Comparator<GrimoireCommissionShop.Offer> order=switch(exchangeSort) {
         case 1 -> Comparator.comparingInt(GrimoireCommissionShop.Offer::cost).thenComparing(name);
         case 2 -> Comparator.comparingInt(GrimoireCommissionShop.Offer::cost).reversed().thenComparing(name);
         case 3 -> name;
         default -> Comparator.comparing((GrimoireCommissionShop.Offer o)->o.cost()>GrimoireData.insight(master))
            .thenComparingInt(GrimoireCommissionShop.Offer::cost).thenComparing(name);
      };
      return shopCommissionSnapshot.stream().filter(o->relicProviderFilter==0||o.provider().equals(provider))
         .filter(o->query.isEmpty() || (o.title()+" "+o.id()+" "+o.provider()+" "+o.description()).toLowerCase(Locale.ROOT).contains(query))
         .sorted(order).toList();
   }

   private String selectedShopProvider() {
      List<String> providers=relicProviders(shopRelicSnapshot);
      relicProviderFilter=Math.max(0,Math.min(relicProviderFilter,providers.size()-1)); return providers.get(relicProviderFilter);
   }

   private String exchangeSortLabel() {
      return switch(exchangeSort) {case 1->"SORT: PRICE LOW";case 2->"SORT: PRICE HIGH";case 3->"SORT: NAME";default->"SORT: READY";};
   }

   private void renderExchangeSort(GuiGraphics g,int x,int y) {
      g.fill(x+18,y+124,x+150,y+141,0xFF6B245F);
      GrimoirePageStyle.centered(g,font,exchangeSortLabel(),x+84,y+129,0xFFFFE9B4);
   }

   private void commissionCard(GuiGraphics g, int x, int y, int w, String title, String detail, int cost, int mouseX, int mouseY) {
      GrimoirePageStyle.row(g,x,y,w,39,false,inside(mouseX,mouseY,x,y,w,39),0xFF977096);
      g.drawString(font, font.plainSubstrByWidth(title, w - 150), x + 12, y + 6, 0xFF3B2118, false);
      g.drawString(font, font.plainSubstrByWidth(detail, w - 150), x + 12, y + 21, 0xFF71533A, false);
      int bx = x + w - 122; boolean affordable = GrimoireData.insight(master) >= cost;
      boolean hover = inside(mouseX, mouseY, bx, y + 7, 108, 25);
      GrimoirePageStyle.control(g,bx,y+7,108,25,false,hover,affordable);
      GrimoirePageStyle.centered(g,font, cost + " Insight", bx + 54, y + 15, affordable?0xFFFFE9B4:0xFF77664D);
      if (inside(mouseX,mouseY,x,y,w,39)) g.renderComponentTooltip(font,List.of(
         Component.literal(title).withStyle(ChatFormatting.DARK_PURPLE),Component.literal(detail),
         Component.literal("Random items from one installed provider. Full kit checked before payment.").withStyle(ChatFormatting.DARK_GRAY),
         Component.literal(affordable?"Hold Shift and click the price to confirm this commission.":"Need "+(cost-GrimoireData.insight(master))+" more Insight.")
            .withStyle(affordable?ChatFormatting.DARK_GREEN:ChatFormatting.RED)),mouseX,mouseY);
   }

   private List<GrimoireRelicShop.Offer> relicOffers() {
      String provider=selectedShopProvider(),query=exchangeQuery();
      Comparator<GrimoireRelicShop.Offer> name=Comparator.comparing(GrimoireRelicShop.Offer::name,String.CASE_INSENSITIVE_ORDER);
      Comparator<GrimoireRelicShop.Offer> order=switch(exchangeSort) {
         case 1 -> Comparator.comparingInt(GrimoireRelicShop.Offer::insightCost).thenComparing(name);
         case 2 -> Comparator.comparingInt(GrimoireRelicShop.Offer::insightCost).reversed().thenComparing(name);
         case 3 -> name;
         default -> Comparator.comparing((GrimoireRelicShop.Offer o)->o.insightCost()>GrimoireData.insight(master))
            .thenComparingInt(GrimoireRelicShop.Offer::insightCost).thenComparing(name);
      };
      return shopRelicSnapshot.stream()
         .filter(o->relicKindFilter==0||o.kind().ordinal()==relicKindFilter-1)
         .filter(o->relicProviderFilter==0||o.itemId().getNamespace().equals(provider))
         .filter(o->query.isEmpty()||(o.name()+" "+o.itemId()+" "+o.kind()+" "+o.description()).toLowerCase(Locale.ROOT).contains(query))
         .sorted(order).toList();
   }

   private List<String> relicProviders(List<GrimoireRelicShop.Offer> offers) {
      List<String> values = new ArrayList<>(); values.add("ALL");
      offers.stream().map(offer -> offer.itemId().getNamespace()).distinct().sorted().forEach(values::add);
      return values;
   }

   private String relicKindLabel() {
      if (relicKindFilter == 0) return "TYPE: ALL";
      return "TYPE: " + humanize(GrimoireRelicShop.Kind.values()[relicKindFilter - 1].name());
   }

   private String relicProviderLabel() {
      List<String> providers = relicProviders(shopRelicSnapshot);
      relicProviderFilter = Math.min(relicProviderFilter, providers.size() - 1);
      return relicProviderFilter == 0 ? "MOD: ALL" : font.plainSubstrByWidth(humanize(providers.get(relicProviderFilter)), 76);
   }

   private List<ItemStack> insightCrystals() {
      return ModItems.INSIGHT_CRYSTALS.stream().map(crystal -> new ItemStack(crystal.get())).toList();
   }

   private void renderAtlasScrollbar(GuiGraphics g, int x, int y, int h, int total, int visible, int offset) {
      if (total <= visible) return;
      g.fill(x, y, x + 3, y + h, 0xFFB59A68);
      int thumbH = Math.max(18, Math.round(h * visible / (float)total));
      int travel = h - thumbH;
      int max = Math.max(1, total - visible);
      int thumbY = y + Math.round(travel * offset / (float)max);
      g.fill(x - 1, thumbY, x + 4, thumbY + thumbH, 0xFF743568);
   }

   private record AtlasScrollbar(int x, int y, int height, int total, int visible) {
      int thumbHeight() { return Math.max(18, Math.round(height * visible / (float)total)); }
      int maxOffset() { return Math.max(0, total - visible); }
   }

   /** Geometry for the scrollbar that is actually visible on the current Index page. */
   private AtlasScrollbar activeAtlasScrollbar() {
      if (!guideView) return null;
      int x=atlasLeft(),y=atlasTop();var workspace=indexWorkspace();
      return switch (atlasSection) {
         case 0 -> new AtlasScrollbar(x + workspace.rightRailX(), y + com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout.SCHOOL_Y, com.blueeyespark.schoolequipment.research.IndexWorkspaceLayout.SCHOOL_TRACK_HEIGHT, schools.size(), 5);
         case 1 -> new AtlasScrollbar(x + workspace.contentRailX(259), y + 119, 236, atlasSources().size(), 8);
         case 2 -> new AtlasScrollbar(x + workspace.rightRailX(), y + 242, 96, atlasLearned().size(), 6);
         case 3 -> new AtlasScrollbar(x + workspace.rightRailX(), y + 166, 188, atlasSectionSize(), 8);
         case 4 -> relicShop
            ? villagerShop
               ? new AtlasScrollbar(x + workspace.rightRailX(), y + 148, 196, villagerOffers().size(), 5)
               : relicReturns
               ? new AtlasScrollbar(x + workspace.rightRailX(), y + 151, 205, relicReturnSlots
                  ? slotReclamationEntries().size() : buybackEntries().size(), 5)
               : new AtlasScrollbar(x + workspace.rightRailX(), y + (relicCommissions ? 151 : 148), relicCommissions ? 207 : 205,
                  relicCommissions ? commissionOffers().size() : relicOffers().size(), 5)
            : new AtlasScrollbar(x + workspace.rightRailX(), y + 165, 189, shopEntries().size(), 8);
         case 5 -> new AtlasScrollbar(x + workspace.contentRailX(251), y + 102, 257, atlasArchiveEntries().size(), 9);
         case 7 -> switch (almanacPage) {
            case 0 -> new AtlasScrollbar(x + workspace.contentRailX(268), y + 205, 159, IronSpellBridge.INSTANCE.candidateBooks().size(), 7);
            case 1 -> new AtlasScrollbar(x + workspace.contentRailX(268), y + 147, 189, IronSpellBridge.INSTANCE.orbTypes().size(), 7);
            case 2 -> new AtlasScrollbar(x + workspace.rightRailX(), y + LEDGER_LIST_Y, LEDGER_LIST_HEIGHT, installedIntegrations().size(), LEDGER_VISIBLE_ROWS);
            default -> new AtlasScrollbar(x + workspace.rightRailX(), y + LEDGER_LIST_Y, LEDGER_LIST_HEIGHT, ClientCompatibilitySync.snapshot(bookId).conflicts().size(), LEDGER_VISIBLE_ROWS);
         };
         case 8 -> fieldLedgerView
            ? new AtlasScrollbar(x + workspace.rightRailX(), y + 177, 191, ClientResearchLedgerSync.snapshot(bookId).entries().size(), 4)
            : fieldAdversaryView
               ? new AtlasScrollbar(x + workspace.rightRailX(), y + 139, 229, ClientArcaneAdversarySync.snapshot(bookId).entries().size(), 6)
               : new AtlasScrollbar(x + workspace.rightRailX(), y + 177, 191, ClientFieldResearchSync.snapshot(bookId).sites().size(), 5);
         default -> null;
      };
   }

   private void setAtlasScrollFromThumb(AtlasScrollbar bar, double pointerY, int grabOffset) {
      int thumbH = bar.thumbHeight();
      int travel = Math.max(1, bar.height() - thumbH);
      double thumbTop = Math.max(bar.y(), Math.min(bar.y() + travel, pointerY - grabOffset));
      atlasScroll[atlasSection] = Math.max(0, Math.min(bar.maxOffset(),
         (int)Math.round((thumbTop - bar.y()) * bar.maxOffset() / travel)));
   }

   private String filterName() {
      return switch (archiveFilter) { case 1 -> "OWNED"; case 2 -> "REVEAL"; case 3 -> "UNKNOWN"; default -> "ALL"; };
   }

   private String rarityName() {
      return rarityFilter < 0 ? "R:ALL" : "R:" + io.redspace.ironsspellbooks.api.spells.SpellRarity.values()[rarityFilter].name().charAt(0);
   }

   private List<String> namespaces() {
      if (school == null) return List.of("ALL");
      Set<String> values = new TreeSet<>();
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school)) values.add(entry.id().getNamespace());
      List<String> result = new ArrayList<>(); result.add("ALL"); result.addAll(values); return result;
   }

   private String namespaceName() {
      List<String> values = namespaces();
      if (namespaceFilter <= 0 || namespaceFilter >= values.size()) return "SRC:ALL";
      String value = values.get(namespaceFilter).replace("irons_spellbooks", "irons");
      return "SRC:" + value.substring(0, Math.min(3, value.length())).toUpperCase(Locale.ROOT);
   }

   private void miniFilter(GuiGraphics g, int x, int width, String text, int mouseX, int mouseY) {
      boolean active = !text.equals("ALL") && !text.equals("R:ALL") && !text.equals("SRC:ALL");
      boolean hover = inside(mouseX, mouseY, x, top + 60, width, 14);
      g.fill(x, top + 60, x + width - 1, top + 72, active ? 0xFF743568 : hover ? 0xFFD2B579 : 0xFFE4D2A7);
      bookCentered(g, font.plainSubstrByWidth(text, width - 4), x + (width - 1) / 2, top + 62, active ? 0xFFFFE9B4 : 0xFF4B294E);
   }

   private CompletionStats completion() {
      if (school == null) return new CompletionStats(0, 0, 0, 0, 0);
      int known = 0, revealed = 0, total = 0, levels = 0, maxLevels = 0;
      for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school)) {
         AbstractSpell spell = entry.spell();
         int maximum = spell == null ? Math.max(1, entry.level()) : Math.max(1, spell.getMaxLevel());
         total++; maxLevels += maximum;
         if (entry.discovered()) revealed++;
         if (entry.learned()) { known++; levels += Math.min(maximum, Math.max(0, entry.level())); }
      }
      return new CompletionStats(known, revealed, total, levels, maxLevels);
   }

   private CompletionStats totalCompletion() {
      int known = 0, revealed = 0, total = 0, levels = 0, maxLevels = 0;
      for (ResourceLocation page : schools) {
         for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page)) {
            AbstractSpell spell = entry.spell();
            int maximum = spell == null ? Math.max(1, entry.level()) : Math.max(1, spell.getMaxLevel());
            total++; maxLevels += maximum;
            if (entry.discovered()) revealed++;
            if (entry.learned()) { known++; levels += Math.min(maximum, Math.max(0, entry.level())); }
         }
      }
      return new CompletionStats(known, revealed, total, levels, maxLevels);
   }

   private record CompletionStats(int spellsKnown, int spellsRevealed, int spellsTotal, int levelsKnown, int levelsTotal) {
      int percent() { return levelsTotal <= 0 ? 0 : Math.min(100, Math.round(levelsKnown * 100f / levelsTotal)); }
   }

   private void renderContextTooltip(GuiGraphics g, int mouseX, int mouseY) {
      if (!masteryView && !guideView && selected != null) {
         AbstractSpell selectedSpell = GrimoireCatalog.exactIronSpell(selected);
         int stored = GrimoireData.spellLevel(master, school, selected);
         if (selectedSpell != null && stored > 0 && stored < selectedSpell.getMaxLevel() && inside(mouseX, mouseY, left + 211, top + 169, 158, 18)) {
            int spellRank = GrimoireData.masteryRank(GrimoireData.castCount(master, school, selected));
            g.renderComponentTooltip(font, SpellAcquisitionProfile.tooltip(master, school, selectedSpell, stored + 1, InsightEconomy.masteryUpgradeCost(selectedSpell, stored, spellRank), true), mouseX, mouseY);
            return;
         }
      }
      ResourceLocation id = null;
      if (!masteryView && !guideView && selected != null && inside(mouseX, mouseY, left + 211, top + 43, 32, 32)) id = selected;
      for (int row = 0; row < 5 && id == null; row++) {
         int index = scroll + row;
         if (index < spells.size() && inside(mouseX, mouseY, left + 16, top + 76 + row * ROW_H, ARCHIVE_ROW_W, 22)) id = spells.get(index).getKey();
      }
      if (id == null) return;
      AbstractSpell spell = GrimoireCatalog.exactIronSpell(id);
      if (spell == null) return;
      int stored = GrimoireData.spellLevel(master, school, id);
      int level = stored > 0 ? Math.max(1, Math.min(previewLevel, spell.getMaxLevel())) : Math.max(1, spell.getMinLevel());
      List<Component> lines = new ArrayList<>();
      if (stored <= 0) {
         boolean discovered = GrimoireData.isDiscovered(master, school, id);
         lines.add(Component.literal(discovered ? name(id) : "Unknown inscription").withStyle(net.minecraft.ChatFormatting.GRAY));
         lines.add(spell.getRarity(level).getDisplayName());
         lines.add(Component.literal(discovered ? "Known inscription - absorb its source to learn it" : "Find and absorb its source, or inscribe it with Insight").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
         g.renderComponentTooltip(font, lines, mouseX, mouseY);
         return;
      }
      lines.add(spell.getDisplayName(minecraft.player).copy().withStyle(spell.getRarity(level).getChatFormatting()));
      lines.add(Component.literal("Source: " + id.getNamespace().replace('_', ' ')).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
      lines.add(Component.literal(GrimoireData.favouriteSpells(master, school).contains(id) ? "Favourite - right-click to remove" : "Right-click to favourite").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
      lines.add(Component.literal("ID: " + id).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
      if (stored > 0) {
         try { lines.addAll(spell.getUniqueInfo(level, minecraft.player)); }
         catch (RuntimeException ignored) { lines.add(Component.literal("Additional statistics unavailable").withStyle(net.minecraft.ChatFormatting.DARK_GRAY)); }
      }
      g.renderComponentTooltip(font, lines, mouseX, mouseY);
   }

   private void detail(GuiGraphics g, int mouseX, int mouseY) {
      int x = left + 211;
      g.drawString(font, "INSCRIPTION RECORD", x, top + 34, 0xFF743568, false);
      if (selected == null) {
         g.fill(x, top + 48, x + 158, top + 126, 0x44B99561);
         GrimoirePageStyle.centered(g,font, "Select an archive entry", left + 290, top + 69, 0xFF71533A);
         GrimoirePageStyle.centered(g,font, keyAction(GrimoireKeybinds.BIND_BOOK, "Absorb a spellbook", 150), left + 290, top + 91, 0xFF6B245F);
         return;
      }
      AbstractSpell s = GrimoireCatalog.exactIronSpell(selected); int level = GrimoireData.spellLevel(master, school, selected);
      if (level <= 0) {
         boolean discovered = GrimoireData.isDiscovered(master, school, selected);
         boolean nativeResearchMet = s == null || !NativeSpellLearning.requiresLearning(s) || s.isLearned(minecraft.player);
         g.fill(x, top + 43, x + 158, top + 77, discovered ? 0x44D0A96E : 0x44342052);
         g.fill(x, top + 43, x + 3, top + 77, discovered ? 0xFFB88B3E : 0xFF743568);
         GrimoirePageStyle.centered(g,font, font.plainSubstrByWidth(discovered ? name(selected) : "Unknown Inscription", 146), left + 290, top + 55, 0xFF57483C);
         g.drawWordWrap(font, Component.literal(discovered ? "Source identified. Absorb it to learn its tier, or spend Insight." : "Find its source to reveal it, or spend Insight to inscribe it."), x, top + 82, 158, 0xFF71533A);
         if (s != null) GrimoirePageStyle.centered(g,font, s.getRarity(Math.max(1, s.getMinLevel())).getDisplayName(), left + 295, top + 122, 0xFF71533A);
         int cost = shopUnlockCost(s);
         String status = !nativeResearchMet ? "NATIVE RESEARCH REQUIRED" : discovered ? "SOURCE REVEALED" : "SOURCE UNKNOWN";
         GrimoirePageStyle.centered(g,font, status, left + 295, top + 137, !nativeResearchMet ? 0xFF8A352E : discovered ? 0xFF315477 : 0xFF71533A);
         boolean hover = inside(mouseX, mouseY, x, top + 151, 158, 24);
         g.fill(x, top + 151, x + 158, top + 175, hover ? 0xFF9B4B91 : 0xFF6B245F);
         GrimoirePageStyle.centered(g,font, "OPEN INSIGHT SHOP", x + 79, top + 159, 0xFFF6E9C9);
         GrimoirePageStyle.centered(g,font, discovered ? "Absorb source: free" : "Absorbed sources teach instantly", left + 295, top + 184, 0xFF47733A);
         if (s != null) GrimoirePageStyle.centered(g,font, InsightEconomy.difficultyLabel(s), left + 295, top + 197, 0xFF71533A);
         return;
      }
      bookInset(g, x - 2, top + 42, 162, 35);
      g.fill(x, top + 43, x + 3, top + 76, equipped.contains(selected) ? 0xFF9B4B91 : 0xFFB88B3E);
      if (s != null) renderSpellIcon(g, s, x, top + 43, 32);
      else if (MagicProviderRegistry.owns(selected) && !renderProviderIcon(g, selected, x, top + 43, 32)) {
         g.fill(x, top + 43, x + 32, top + 75, 0xFF342052);
         String mark = selected.getNamespace().isBlank() ? "M" : selected.getNamespace().substring(0, 1).toUpperCase(Locale.ROOT);
         GrimoirePageStyle.centered(g,font, mark, x + 16, top + 55, 0xFFD7A8FF);
      }
      g.drawString(font, font.plainSubstrByWidth(name(selected), 116), x + 39, top + 45, 0xFF3B2118, false);
      if (s != null) previewLevel = Math.max(1, Math.min(previewLevel, s.getMaxLevel()));
      String storedLine = s == null ? "Stored source tier " + level : "Inscribed " + level + " / " + s.getMaxLevel();
      g.drawString(font, font.plainSubstrByWidth(storedLine, 116), x + 39, top + 58, 0xFF71533A, false);
      String loadoutState = equipped.contains(selected) ? "EQUIPPED" : "ARCHIVED";
      g.drawString(font, loadoutState, x + 158 - font.width(loadoutState), top + 68, equipped.contains(selected) ? 0xFF6B245F : 0xFF71533A, false);
      if (s != null) {
         renderLevelPips(g, s, x, top + 78, mouseX, mouseY);
         bookInset(g, x - 2, top + 90, 162, 36);
         g.drawString(font, "Mana " + s.getManaCost(previewLevel), x, top + 92, 0xFF315477, false);
         g.drawString(font, "Cooldown " + s.getSpellCooldown() / 20f + "s", x, top + 103, 0xFF71533A, false);
         g.drawString(font, font.plainSubstrByWidth(s.getRarity(previewLevel).toString() + " - " + s.getCastType().toString().toLowerCase(Locale.ROOT), 156), x, top + 114, 0xFF71533A, false);
      }
      else if (MagicProviderRegistry.owns(selected)) {
         String provider = MagicProviderRegistry.provider(selected).map(p -> p.id().equals("ebwizardry") ? "Wizardry" : humanize(p.id())).orElse("External Magic");
         g.drawString(font, font.plainSubstrByWidth(provider + "  |  Native tier " + level, 158), x, top + 92, 0xFF6B245F, false);
         g.drawString(font, "Stored from its native source.", x, top + 105, 0xFF71533A, false);
         g.drawString(font, font.plainSubstrByWidth("Original casting rules still apply.", 158), x, top + 117, 0xFF71533A, false);
      }
      int casts = GrimoireData.castCount(master, school, selected), rank = GrimoireData.masteryRank(casts), next = GrimoireData.nextMasteryThreshold(casts);
      int masteryY = s == null ? top + 134 : top + 133;
      bookInset(g, x - 2, masteryY - 3, 162, 38);
      g.drawString(font, font.plainSubstrByWidth("Mastery " + rank + "  |  " + com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"cast","casts"), 156), x, masteryY, 0xFF6B245F, false);
      g.fill(x, masteryY + 14, x + 158, masteryY + 20, 0xFFD1C4CF);
      int previous = GrimoireData.masteryThreshold(rank);
      float progress = next < 0 ? 1f : (casts - previous) / (float)Math.max(1, next - previous);
      g.fill(x, masteryY + 14, x + Math.round(158 * Math.max(0, Math.min(1, progress))), masteryY + 20, 0xFF9B4B91);
      g.drawString(font, next < 0 ? "Mastered" : com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(next-casts,"cast","casts")+" to next rank", x, masteryY + 25, 0xFF71533A, false);
      if (s != null && level < s.getMaxLevel()) {
         int spellRank = GrimoireData.masteryRank(GrimoireData.castCount(master, school, selected));
         int cost = InsightEconomy.masteryUpgradeCost(s, level, spellRank);
         int required = InsightEconomy.requiredUpgradeMastery(s, level);
         int actual = GrimoireData.masteryRank(GrimoireData.schoolCasts(master, school));
         var targetRarity = s.getRarity(level + 1);
         int inkRequired = GrimoireUpgradeMaterials.required(targetRarity);
         int inkOwned = GrimoireUpgradeMaterials.count(minecraft.player, targetRarity);
         boolean permitted = (!NativeSpellLearning.requiresLearning(s) || s.isLearned(minecraft.player)) && actual >= required
            && GrimoireData.insight(master) >= cost && GrimoireUpgradeMaterials.has(minecraft.player, targetRarity);
         boolean upgradeHover = inside(mouseX, mouseY, x, top + 169, 158, 18);
         g.fill(x, top + 169, x + 158, top + 187, permitted ? (upgradeHover ? 0xFF9B4B91 : 0xFF6B245F) : 0xFFC7BAC6);
         String price = "Lv " + (level + 1) + ": " + cost + " Insight" + (inkRequired > 0 ? " + " + inkRequired + " Ink" : "");
         bookCentered(g, font.plainSubstrByWidth(price, 150), x + 79, top + 174, permitted ? 0xFFF6E9C9 : 0xFF4B294E);
         String shortage = !NativeSpellLearning.requiresLearning(s) || s.isLearned(minecraft.player)
            ? actual < required ? "School mastery: " + actual + "/" + required
            : GrimoireData.insight(master) < cost ? "Insight: " + GrimoireData.insight(master) + "/" + cost
            : inkOwned < inkRequired ? GrimoireUpgradeMaterials.label(targetRarity) + ": " + inkOwned + "/" + inkRequired
            : "Ready - ink " + inkOwned + "/" + inkRequired
            : "Complete native research first";
         bookCentered(g, font.plainSubstrByWidth(shortage, 158), x + 79, top + 190, permitted ? 0xFF47733A : 0xFF8A352E);
      } else if (MagicProviderRegistry.owns(selected)) {
         g.drawString(font, font.plainSubstrByWidth("Higher tier: absorb a stronger source", 158), x, top + 174, 0xFF47733A, false);
      } else g.drawString(font, "Maximum level", x, top + 174, 0xFF47733A, false);
      int spent = GrimoireData.refundableSpent(master, school, selected);
      boolean loadoutHover = inside(mouseX, mouseY, x, top + 211, 158, 20);
      boolean inLoadout = equipped.contains(selected);
      g.fill(x, top + 211, x + 158, top + 231, loadoutHover ? 0xFF9B4B91 : inLoadout ? 0xFF713268 : 0xFF6B245F);
      g.fill(x, top + 211, x + 3, top + 231, inLoadout ? 0xFFFFD45F : 0xFFB88B3E);
      bookCentered(g, inLoadout ? "REMOVE FROM LOADOUT" : "ADD TO LOADOUT", x + 79, top + 217, 0xFFFFE9B4);
      if (spent > 0) {
         int refund = spent * ArcaneHorizonsConfig.RESPEC_REFUND_PERCENT.get() / 100;
         boolean refundHover = inside(mouseX, mouseY, x, top + 237, 158, 14);
         g.fill(x, top + 237, x + 158, top + 251, refundHover ? 0xFFD2B579 : 0xFFE4D2A7);
         bookCentered(g, font.plainSubstrByWidth("Shift-click: +" + refund + " Insight", 150), x + 79, top + 240, 0xFF6B245F);
      } else if (s != null) {
         int repeat = InsightEconomy.repeatedInscriptionReward(s, level);
         String copyValue = level < s.getMaxLevel() ? "Repeat +" + repeat + "; higher copy upgrades" : "Repeat copy: +" + repeat + " Insight";
         g.drawString(font, font.plainSubstrByWidth(copyValue, 158), x, top + 239, 0xFF71533A, false);
      }
      g.drawString(font, "CASTING LOADOUT", x, top + 252, 0xFF743568, false);
      drawCastingCircle(g, x, top + 263, mouseX, mouseY);
   }

   /** Compact Codex-style level selector. Every level has one stable hit target,
    * avoiding the ambiguous edge arrows used by the earlier book layout. */
   private void renderLevelPips(GuiGraphics g, AbstractSpell spell, int x, int y, int mouseX, int mouseY) {
      int levels = Math.max(1, spell.getMaxLevel());
      int gap = levels > 10 ? 1 : 2;
      int pipW = Math.max(1, Math.min(18, (158 - gap * (levels - 1)) / levels));
      int totalW = pipW * levels + gap * (levels - 1);
      int start = x + (158 - totalW) / 2;
      for (int level = 1; level <= levels; level++) {
         int px = start + (level - 1) * (pipW + gap);
         boolean active = level == previewLevel;
         boolean learned = level <= GrimoireData.spellLevel(master, school, selected);
         boolean hover = inside(mouseX, mouseY, px, y, pipW, 11);
         int color = active ? 0xFF713268 : hover ? 0xFFE6D5AA : learned ? 0xFFD2B579 : 0xFFD1C4CF;
         g.fill(px, y, px + pipW, y + 11, color);
         if (active) g.fill(px, y + 9, px + pipW, y + 11, 0xFFFFD45F);
         if (pipW >= 9) bookCentered(g, Integer.toString(level), px + pipW / 2, y + 2, active ? 0xFFFFE9B4 : 0xFF4B294E);
      }
   }

   private int levelPipAt(double mouseX, double mouseY, AbstractSpell spell, int x, int y) {
      int levels = Math.max(1, spell.getMaxLevel());
      int gap = levels > 10 ? 1 : 2;
      int pipW = Math.max(1, Math.min(18, (158 - gap * (levels - 1)) / levels));
      int totalW = pipW * levels + gap * (levels - 1);
      int start = x + (158 - totalW) / 2;
      if (!inside(mouseX, mouseY, start, y, totalW, 11)) return -1;
      int stride = pipW + gap;
      int offset = (int)mouseX - start;
      if (offset % stride >= pipW) return -1;
      int level = offset / stride + 1;
      return level <= levels ? level : -1;
   }

   private void renderSourceChips(GuiGraphics g, ResourceLocation spell, int x, int y, int mouseX, int mouseY) {
      List<ResourceLocation> sources = new ArrayList<>(GrimoireData.sourceItemsForSpell(master, school, spell));
      sources.sort(Comparator.comparing(ResourceLocation::toString));
      bookInset(g, x - 1, y - 3, ARCHIVE_ROW_W + 1, 43);
      g.drawString(font, "PROVENANCE", x, y, 0xFF6B245F, false);
      if (sources.isEmpty()) {
         g.drawString(font, "No source absorbed yet", x + 4, y + 15, 0xFF8A7B68, false);
         return;
      }
      int shown = Math.min(6, sources.size());
      for (int i = 0; i < shown; i++) {
         ResourceLocation source = sources.get(i); int sx = x + i * 22, sy = y + 12;
         ItemStack stack = sourceStack(source);
         g.fill(sx - 1, sy - 1, sx + 19, sy + 19, inside(mouseX, mouseY, sx, sy, 18, 18) ? 0xFF9B4B91 : 0xFFB88B3E);
         g.fill(sx, sy, sx + 18, sy + 18, 0xFFE4D2A7);
         if (!stack.isEmpty()) g.renderItem(stack, sx + 1, sy + 1);
         else GrimoirePageStyle.centered(g,font, "?", sx + 9, sy + 5, 0xFF6B245F);
         if (inside(mouseX, mouseY, sx, sy, 18, 18)) {
            if (!stack.isEmpty()) g.renderTooltip(font, stack, mouseX, mouseY);
            else g.renderTooltip(font, Component.literal(source.toString()), mouseX, mouseY);
         }
      }
      if (sources.size() > shown) g.drawString(font, "+" + (sources.size() - shown), x + shown * 22 + 2, y + 18, 0xFF6B245F, false);
   }

   private ItemStack sourceStack(ResourceLocation source) {
      if (!BuiltInRegistries.ITEM.containsKey(source)) return ItemStack.EMPTY;
      var item = BuiltInRegistries.ITEM.get(source);
      return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
   }

   /** Addons occasionally register a valid spell while omitting its client icon.
    * Never expose Minecraft's magenta missing-texture checkerboard in the book. */
   private void renderSpellIcon(GuiGraphics g, AbstractSpell spell, int x, int y, int size) {
      ResourceLocation icon = spell.getSpellIconResource();
      if (icon != null && minecraft.getResourceManager().getResource(icon).isPresent()) {
         g.blit(icon, x, y, 0, 0, size, size, size, size);
         return;
      }
      g.fill(x, y, x + size, y + size, 0xFF48375C);
      g.fill(x + 2, y + 2, x + size - 2, y + size - 2, 0xFFB99ADD);
      GrimoirePageStyle.centered(g,font, "?", x + size / 2, y + Math.max(3, (size - font.lineHeight) / 2), 0xFFFFFFFF);
   }

   private boolean renderProviderIcon(GuiGraphics g, ResourceLocation spell, int x, int y, int size) {
      ResourceLocation icon = MagicProviderRegistry.icon(spell, GrimoireData.externalPayload(master, spell));
      if (icon == null || minecraft.getResourceManager().getResource(icon).isEmpty()) return false;
      g.blit(icon, x, y, 0, 0, size, size, size, size);
      return true;
   }

   private void mastery(GuiGraphics g, int mouseX, int mouseY) {
      int x = left + 211;
      if (school == null) {
         GrimoirePageStyle.centered(g,font, "No school archived", x + 79, top + 91, 0xFF3B2118);
         g.drawWordWrap(font, Component.literal("Absorb a readable spellbook or scroll to create the first school page."), x, top + 112, 158, 0xFF71533A);
         return;
      }
      int casts = GrimoireData.schoolCasts(master, school);
      int rank = GrimoireData.masteryRank(casts), next = GrimoireData.nextMasteryThreshold(casts);
      CompletionStats completion = completion();
      boolean nativePage = school.getNamespace().equals("ebwizardry");
      g.drawString(font, "SCHOOL ADVANCEMENT", x, top + 45, 0xFF3B2118, false);
      g.fill(x, top + 58, x + 158, top + 88, 0xFFE0C98E);
      g.fill(x, top + 58, x + 3, top + 88, nativePage ? 0xFF3A6D8C : 0xFF743568);
      g.drawString(font, font.plainSubstrByWidth(schoolName().getString(), 104), x + 9, top + 64, 0xFF4B294E, false);
      g.drawString(font, "Rank " + rank, x + 112, top + 64, 0xFF6B245F, false);
      g.drawString(font, com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"verified cast","verified casts"), x + 9, top + 76, 0xFF71533A, false);
      g.fill(x, top + 94, x + 158, top + 101, 0xFFD1C4CF);
      int previous = GrimoireData.masteryThreshold(rank);
      float progress = next < 0 ? 1f : (casts - previous) / (float)Math.max(1, next - previous);
      g.fill(x, top + 94, x + Math.round(158 * Math.max(0, Math.min(1, progress))), top + 101, 0xFF9B4B91);
      g.drawString(font, next < 0 ? "School mastered" : com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(next-casts,"cast","casts")+" to rank " + (rank + 1), x, top + 107, 0xFF71533A, false);
      g.fill(x, top + 121, x + 76, top + 151, 0xFFDCC58D);
      g.fill(x + 82, top + 121, x + 158, top + 151, 0xFFDCC58D);
      g.drawString(font, "ARCHIVE", x + 6, top + 126, 0xFF743568, false);
      g.drawString(font, completion.spellsKnown() + "/" + completion.spellsTotal() + "  " + completion.percent() + "%", x + 6, top + 138, 0xFF315477, false);
      g.drawString(font, nativePage ? "WIZARDRY" : "TIERS", x + 88, top + 126, 0xFF743568, false);
      String providerStatus = nativePage ? completion.levelsKnown() + " tiers stored" : completion.levelsKnown() + "/" + completion.levelsTotal();
      g.drawString(font, font.plainSubstrByWidth(providerStatus, 64), x + 88, top + 138, 0xFF6B245F, false);
      g.drawString(font, nativePage ? "Native spell practice" : "Most practiced inscriptions", x, top + 159, 0xFF3B2118, false);
      List<Map.Entry<ResourceLocation, Integer>> practiced = new ArrayList<>(GrimoireData.learnedSpells(master, school).entrySet());
      practiced.sort(Comparator.<Map.Entry<ResourceLocation, Integer>>comparingInt(e -> GrimoireData.castCount(master, school, e.getKey())).reversed());
      for (int i = 0; i < Math.min(3, practiced.size()); i++) {
         ResourceLocation id = practiced.get(i).getKey();
         int rowY = top + 172 + i * 18;
         g.fill(x, rowY, x + 158, rowY + 15, i == 0 ? 0xFFE0C98E : 0x55B99561);
         if (GrimoireCatalog.exactIronSpell(id) != null) renderSpellIcon(g, GrimoireCatalog.exactIronSpell(id), x + 2, rowY + 1, 13);
         else renderProviderIcon(g, id, x + 2, rowY + 1, 13);
         g.drawString(font, font.plainSubstrByWidth(name(id), 112), x + 19, rowY + 4, 0xFF58402D, false);
         String count = Integer.toString(GrimoireData.castCount(master, school, id));
         g.drawString(font, count, x + 153 - font.width(count), rowY + 4, 0xFF6B245F, false);
      }
      if (practiced.isEmpty()) g.drawString(font, "Cast a stored spell to begin.", x + 6, top + 178, 0xFF8A765B, false);
      ResourceLocation activeNative = GrimoireData.selectedNativeSpell(master, school);
      if (nativePage) {
         String active = activeNative == null ? "Wand channel: none selected" : "Wand channel: " + name(activeNative);
         g.drawString(font, font.plainSubstrByWidth(active, 158), x, top + 231, activeNative == null ? 0xFF8A765B : 0xFF315477, false);
      } else g.drawString(font, font.plainSubstrByWidth(nextResearchObjective(completion, casts), 158), x, top + 231, 0xFF47733A, false);
      drawCastingCircle(g, x, top + 250, mouseX, mouseY);
   }

   private String nextResearchObjective(CompletionStats stats, int casts) {
      if (stats.spellsKnown() <= 0) return "Next: inscribe or absorb a spell";
      if (distinctPracticedSpells(school) <= 0) return "Next: cast an archived spell";
      if (stats.spellsKnown() < stats.spellsTotal()) return "Next: reveal " + (stats.spellsTotal() - stats.spellsKnown()) + " inscriptions";
      if (stats.percent() < 100) return "Next: strengthen stored tiers";
      int next = GrimoireData.nextMasteryThreshold(casts);
      return next < 0 ? "Research path complete" : "Next: " + (next - casts) + " casts to mastery";
   }

   private void guide(GuiGraphics g) {
      int x = left + 211;
      GrimoirePageStyle.centered(g,font, "<  " + (guidePage + 1) + " / 6  >", x + 79, top + 45, 0xFF6B245F);
      if (guidePage == 0) {
         g.drawString(font, "Source Index", x, top + 62, 0xFF3B2118, false);
         Set<ResourceLocation> sourceItems = new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
         if (school != null) for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, school))
            sourceItems.addAll(GrimoireData.sourceItemsForSpell(master, school, entry.id()));
         CompletionStats local = completion(), all = totalCompletion();
         g.drawString(font, "School archive: " + local.spellsKnown() + "/" + local.spellsTotal(), x, top + 79, 0xFF315477, false);
         g.drawString(font, "Overall completion: " + all.percent() + "%", x, top + 91, 0xFF6B245F, false);
         g.drawString(font, "Proven sources: " + sourceItems.size(), x, top + 103, 0xFF47733A, false);
         g.drawString(font, "Source organization", x, top + 124, 0xFF3B2118, false);
         int row = 0;
         for (ResourceLocation source : sourceItems) {
            if (row >= 5) break;
            String label = source.getNamespace().replace('_', ' ') + ": " + source.getPath().replace('_', ' ');
            g.drawString(font, font.plainSubstrByWidth(label, 158), x, top + 140 + row++ * 14, 0xFF71533A, false);
         }
         if (sourceItems.isEmpty()) g.drawWordWrap(font, Component.literal("Absorb a spellbook, scroll, or native spell source to begin this atlas."), x, top + 140, 158, 0xFF71533A);
         ResourceLocation nativeSelected = GrimoireData.selectedNativeSpell(master, school);
         if (nativeSelected != null) g.drawString(font, font.plainSubstrByWidth("Active native: " + name(nativeSelected), 158), x, top + 224, 0xFF6B245F, false);
      } else if (guidePage == 1) {
         g.drawString(font, "Controls & Casting", x, top + 62, 0xFF3B2118, false);
         g.drawString(font, keyAction(GrimoireKeybinds.BIND_BOOK, "Absorb held book or scroll", 158), x, top + 80, 0xFF6B245F, false);
         g.drawWordWrap(font, Component.literal("Absorbing a real spell source learns its contained tier immediately. Insight is only for spells you do not physically find and for later upgrades."), x, top + 93, 158, 0xFF71533A);
         g.drawString(font, keyAction(GrimoireKeybinds.CYCLE_PAGE, "Change active school", 158), x, top + 133, 0xFF6B245F, false);
         g.drawString(font, keyAction(GrimoireKeybinds.OPEN_GRIMOIRE, "Open this grimoire", 158), x, top + 148, 0xFF6B245F, false);
         g.drawString(font, "Casting circle", x, top + 169, 0xFF3B2118, false);
         g.drawWordWrap(font, Component.literal("Select a spell, add it to the circle, then click a spell and its destination. Slots match Iron and SpellActionbar order."), x, top + 182, 158, 0xFF71533A);
         g.drawWordWrap(font, Component.literal("With native Wizardry spells in the circle, hold the Grimoire and scroll to select one; use the book to cast it."), x, top + 224, 158, 0xFF6B245F);
      } else if (guidePage == 2) {
         g.drawString(font, "Insight & Upgrading", x, top + 62, 0xFF3B2118, false);
         g.drawWordWrap(font, Component.literal("Sources teach their spells immediately, upgrade weaker copies, or convert repeated inscriptions into Insight."), x, top + 78, 158, 0xFF71533A);
         g.drawString(font, "Earn Insight", x, top + 117, 0xFF6B245F, false);
         int studyRequired = Math.max(1, ArcaneHorizonsConfig.CASTS_PER_INSIGHT.get());
         g.drawWordWrap(font, Component.literal("Cast spells from this Grimoire to study them, or consume an Arcane Insight Crystal. Rarer spells teach more."), x, top + 130, 158, 0xFF71533A);
         g.drawString(font, "Study " + GrimoireData.insightCastProgress(master) + "/" + studyRequired, x, top + 164, 0xFF6B245F, false);
         g.drawString(font, "Fair progression", x, top + 173, 0xFF6B245F, false);
         g.drawWordWrap(font, Component.literal("Price uses target level, rarity, and acquisition difficulty. Practice discounts Insight; rare tiers also consume matching ink."), x, top + 186, 158, 0xFF71533A);
         g.drawString(font, "Native research is never bypassed.", x, top + 233, 0xFF8A352E, false);
      } else if (guidePage == 3) {
         g.drawString(font, "Insight Ledger", x, top + 62, 0xFF3B2118, false);
         g.drawString(font, "Current balance: " + GrimoireData.insight(master), x, top + 77, 0xFF6B245F, false);
         List<GrimoireData.InsightEntry> history = GrimoireData.insightHistory(master);
         if (history.isEmpty()) g.drawString(font, "No recorded transactions yet.", x, top + 100, 0xFF71533A, false);
         for (int row = 0; row < Math.min(8, history.size()); row++) {
            GrimoireData.InsightEntry entry = history.get(history.size() - 1 - row);
            String amount = (entry.amount() > 0 ? "+" : "") + entry.amount();
            int y = top + 98 + row * 17;
            g.drawString(font, font.plainSubstrByWidth(entry.reason(), 125), x, y, 0xFF71533A, false);
            g.drawString(font, amount, x + 158 - font.width(amount), y, entry.amount() >= 0 ? 0xFF47733A : 0xFF8A352E, false);
         }
         g.drawWordWrap(font, Component.literal("Shift-click Refund on a spell to respec recorded purchases."), x, top + 232, 158, 0xFF71533A);
      } else if (guidePage == 4) {
         g.drawString(font, "Favorites & Comparison", x, top + 62, 0xFF3B2118, false);
         int favourites = school == null ? 0 : GrimoireData.favouriteSpells(master, school).size();
         g.drawString(font, "Favorites in this school: " + favourites, x, top + 78, 0xFF6B245F, false);
         g.drawWordWrap(font, Component.literal("Right-click an archive entry to favorite it. Favorites stay at the top of search results and never alter another mod's progression."), x, top + 94, 158, 0xFF71533A);
         g.drawString(font, "Compare before committing", x, top + 143, 0xFF6B245F, false);
         g.drawWordWrap(font, Component.literal("Select a spell or relic to inspect its source, stored tier, mastery, price, and requirements beside your current casting circle."), x, top + 157, 158, 0xFF71533A);
         g.drawString(font, "Undo mistakes", x, top + 202, 0xFF6B245F, false);
         g.drawWordWrap(font, Component.literal("Refund eligible spells or use Insight Shop > Relic Orders > Reclaim to sell marked purchases and recover owned slot upgrades."), x, top + 215, 158, 0xFF47733A);
      } else {
         g.drawString(font, "Activity & Compatibility", x, top + 62, 0xFF3B2118, false);
         var compatibility = ClientCompatibilitySync.snapshot(bookId);
         String health = !compatibility.received() ? "Waiting for server audit"
            : compatibility.conflicts().isEmpty() ? "HEALTHY" : compatibility.warnings() + " warnings";
         g.drawString(font, "Providers: " + compatibility.providers().size(), x, top + 79, 0xFF315477, false);
         g.drawString(font, "Status: " + health, x, top + 94, compatibility.conflicts().isEmpty() ? 0xFF47733A : 0xFF8A352E, false);
         g.drawWordWrap(font, Component.literal("Open Relic Ledger > Conflicts for ownership decisions and evidence. Optional integrations remain soft dependencies."), x, top + 110, 158, 0xFF71533A);
         var activity = ClientResearchLedgerSync.snapshot(bookId).entries();
         g.drawString(font, "Recent activity", x, top + 157, 0xFF6B245F, false);
         for (int row = 0; row < Math.min(4, activity.size()); row++) {
            var entry = activity.get(row);
            String line = humanize(entry.action()) + (entry.amount() == 0 ? "" : "  " + (entry.amount() > 0 ? "+" : "") + entry.amount());
            g.drawString(font, font.plainSubstrByWidth(line, 158), x, top + 174 + row * 14, entry.amount() < 0 ? 0xFF8A352E : 0xFF71533A, false);
         }
         if (activity.isEmpty()) g.drawString(font, "No server evidence yet.", x, top + 174, 0xFF71533A, false);
         g.drawWordWrap(font, Component.literal("Field Notes > Ledger contains the complete searchable transaction and research record."), x, top + 233, 158, 0xFF47733A);
      }
   }

   private void drawCastingCircle(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
      for (int i = 0; i < 10; i++) {
         int sx = x + i * 16;
         if (i == selectedCircleSlot) g.fill(sx - 2, y - 2, sx + 16, y + 16, 0xFFE8C86A);
         ResourceLocation slotSpell = i < circleSlots.size() ? circleSlots.get(i) : null;
         g.fill(sx, y, sx + 14, y + 14, slotSpell != null ? 0xFF6B245F : 0xFFB9A8BA);
         g.fill(sx + 1, y + 1, sx + 13, y + 13, slotSpell != null ? 0xFF4E285B : 0xFFE4DCE2);
         if (slotSpell != null) {
            AbstractSpell spell = GrimoireCatalog.exactIronSpell(slotSpell);
            if (spell != null) renderSpellIcon(g, spell, sx + 1, y + 1, 12);
            else renderProviderIcon(g, slotSpell, sx + 1, y + 1, 12);
            if (inside(mouseX, mouseY, sx, y, 14, 14)) g.renderTooltip(font, Component.literal((i + 1) + ": " + name(slotSpell) + " - click to move"), mouseX, mouseY);
         } else {
            bookCentered(g, Integer.toString(i + 1), sx + 7, y + 3, 0xFF8E7895);
            if (selectedCircleSlot >= 0 && inside(mouseX, mouseY, sx, y, 14, 14))
               g.renderTooltip(font, Component.literal("Move selected spell to slot " + (i + 1)), mouseX, mouseY);
         }
      }
   }

   private void tab(GuiGraphics g, int x, int y, int w, String text, boolean active, int mx, int my) {
      int color = active ? 0xFF682B72 : inside(mx, my, x, y, w, 18) ? 0xFFE6D5AA : 0xFFB99561;
      g.fill(x, y, x + w, y + 18, color);
      if (active) g.fill(x, y + 16, x + w, y + 18, 0xFFFFD86A);
      bookCentered(g, text, x + w / 2, y + 5, active ? 0xFFFFE9B4 : 0xFF4B294E);
   }

   private Component keyAction(net.minecraft.client.KeyMapping mapping, String action, int width) {
      String key = mapping.getTranslatedKeyMessage().getString();
      String suffix = "  " + action;
      int room = Math.max(0, width - font.width(key));
      return Component.literal(key + font.plainSubstrByWidth(suffix, room));
   }
   private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

   @Override public boolean mouseClicked(double mx, double my, int button) {
      // EditBox.mouseClicked sets the widget's internal focus, but these manual
      // atlas routes bypass the container's normal setFocused call. Both must
      // agree or charTyped/keyPressed will be sent to a different widget.
      if (guideView && atlasSection == 4 && exchangeSearch != null) {
         layoutExchangeSearch();
         double ax = mx / atlasScale(), ay = my / atlasScale();
         if (button == 0 && inside(ax, ay, exchangeSearchX(), exchangeSearchY(), SHOP_SEARCH_W, SHOP_SEARCH_H)) {
            setFocused(exchangeSearch);
            if (inside(ax, ay, exchangeSearchX() + SHOP_SEARCH_W - 19, exchangeSearchY() + 3, 16, 15)) exchangeSearch.setValue("");
            else exchangeSearch.mouseClicked(ax, ay, button);
            // Clicking the panel padding also focuses the input.
            exchangeSearch.setFocused(true);
            return true;
         }
      } else if (!guideView && search != null && button == 0
         && inside(mx / bookScale(), my / bookScale(), left + 17, top + 41, 171, 18)) {
         setFocused(search);
         search.mouseClicked(mx / bookScale(), my / bookScale(), button);
         search.setFocused(true);
         return true;
      }
      if (getFocused() == exchangeSearch || getFocused() == search) setFocused(null);
      if (exchangeSearch != null) exchangeSearch.setFocused(false);
      if (search != null) search.setFocused(false);
      if (isPending()) return true;
      if (!guideView) { float scale = bookScale(); mx /= scale; my /= scale; }
      if (guideView && button == 0) {
         float scale = atlasScale(); mx /= scale; my /= scale;
         AtlasScrollbar scrollbar = activeAtlasScrollbar();
         if (scrollbar != null && scrollbar.total() > scrollbar.visible()
            && inside(mx, my, scrollbar.x() - 4, scrollbar.y(), 11, scrollbar.height())) {
            int thumbH = scrollbar.thumbHeight();
            int travel = scrollbar.height() - thumbH;
            int thumbY = scrollbar.y() + Math.round(travel * atlasScroll[atlasSection] / (float)Math.max(1, scrollbar.maxOffset()));
            atlasScrollbarGrabOffset = inside(mx, my, scrollbar.x() - 4, thumbY, 11, thumbH)
               ? (int)Math.round(my - thumbY) : thumbH / 2;
            draggingAtlasScrollbar = true;
            setAtlasScrollFromThumb(scrollbar, my, atlasScrollbarGrabOffset);
            return true;
         }
         int x = atlasLeft(), y = atlasTop(), w = 700;
         var workspace=indexWorkspace();
         int sidebarX=x+10,contentX=x+workspace.contentX(),contentW=workspace.contentWidth();
         var navTrack=workspace.navigationTrack();
         if(navTrack.contains(mx-x,my-y)){
            int thumbY=y+70+GrimoireIndexNavigation.thumbTop(indexNavigationOffset);
            indexNavigationGrab=inside(mx,my,x+navTrack.x(),thumbY,navTrack.width(),GrimoireIndexNavigation.thumbHeight())?(int)Math.round(my-thumbY):GrimoireIndexNavigation.thumbHeight()/2;
            draggingIndexNavigation=true;
            indexNavigationOffset=GrimoireIndexNavigation.fromThumb(my-y-70-indexNavigationGrab);return true;
         }
         int classY = y + 53;
         if (showsAtlasElementSelector() && inside(mx, my, contentX + contentW - 158, classY, 20, 21)) { changeSchool(-1); return true; }
         if (showsAtlasElementSelector() && inside(mx, my, contentX + contentW - 30, classY, 20, 21)) { changeSchool(1); return true; }
         if(workspace.navigation().contains(mx-x,my-y)){
            int i=GrimoireIndexNavigation.entryAt(indexNavigationOffset,my-y-70);
            if(i<0)return true;
            var feature=com.blueeyespark.schoolequipment.research.IndexFeature.sidebar(i);
            if(com.blueeyespark.schoolequipment.research.CompactCoreSections.rebuilt(i)){openIndexBookDestination(i,indexBookReturn==null?new CompactGrimoireIndexScreen(this,bookId):indexBookReturn);return true;}
            if(i==19){openIndexDestination(i);return true;}
            if(!requireFeature(feature,()->{if(i>=9)openIndexDestination(i);else{atlasSection=i;minecraft.setScreen(this);}}))return true;
            if(i>=9){openIndexDestination(i);return true;}
               atlasSection = i;
               profileDeleteId=null;paintedProfiles=List.of();
               if (i == 4) requestShopCatalog();
               if (i == 7) ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestCompatibilitySnapshotPacket(bookId));
               if (i == 8) {
                  if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestFieldResearchSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestFieldResearchSnapshotPacket(bookId));
                  if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestResearchLedgerSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchLedgerSnapshotPacket(bookId, ledgerDomain));
                  if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestArcaneAdversarySnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestArcaneAdversarySnapshotPacket(bookId));
               }
            return true;
         }
         if (workspace.returnButton().contains(mx-x,my-y)) {
            if(indexBookReturn!=null){Screen target=indexBookReturn;indexBookReturn=null;guideView=false;minecraft.setScreen(target);}else{guideView=false;masteryView=false;refresh();}return true;
         }
         if (atlasSection == 8) {
            if(!fieldLedgerView && !fieldAdversaryView && inside(mx,my,contentX+contentW-100,y+148,82,18)){
               minecraft.setScreen(new CartographyScreen(this,bookId));return true;
            }
            int fieldTabsX = contentX + contentW - 346;
            if (inside(mx, my, fieldTabsX, y + 52, 100, 17)) {
               fieldLedgerView = false; fieldAdversaryView = false; atlasScroll[8] = 0;
               if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestFieldResearchSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestFieldResearchSnapshotPacket(bookId)); return true;
            }
            if (inside(mx, my, fieldTabsX + 106, y + 52, 100, 17)) {
               fieldLedgerView = true; fieldAdversaryView = false; atlasScroll[8] = 0;
               if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestResearchLedgerSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchLedgerSnapshotPacket(bookId, ledgerDomain)); return true;
            }
            if (inside(mx, my, fieldTabsX + 212, y + 52, 120, 17)) {
               fieldLedgerView = false; fieldAdversaryView = true; atlasScroll[8] = 0;
               if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestArcaneAdversarySnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestArcaneAdversarySnapshotPacket(bookId)); return true;
            }
            if (fieldLedgerView && inside(mx, my, contentX + 14, y + 106, 136, 20)) {
               int count = ResearchLedger.Domain.values().length;
               ledgerDomain = ledgerDomain >= count - 1 ? -1 : ledgerDomain + 1;
               atlasScroll[8] = 0;
               if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestResearchLedgerSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestResearchLedgerSnapshotPacket(bookId, ledgerDomain)); return true;
            }
         }
         if (atlasSection == 0) {
            if (workspace.planningButton().contains(mx-x,my-y)) {
               minecraft.setScreen(new BuildPlanningScreen(this, bookId)); return true;
            }
            int end = Math.min(schools.size(), atlasScroll[0] + 5);
            for (int i = atlasScroll[0]; i < end; i++) {
               int shown=i-atlasScroll[0];
               if(workspace.schoolRow(shown).contains(mx-x,my-y)){
                  ResourceLocation chosen = schools.get(i);
                  if (!Objects.equals(chosen, school)) {
                      selectSchool(chosen, "Changing active class...");
                  }
                  return true;
               }
            }
         }
         if (atlasSection == 1) {
            List<ResourceLocation> sources = atlasSources();
            int end = Math.min(sources.size(), atlasScroll[1] + 8);
            for (int i = atlasScroll[1]; i < end; i++) {
               int rowY = y + 119 + (i - atlasScroll[1]) * 30;
               if (inside(mx, my, contentX + 14, rowY, 242, 26)) {
                  selectedSource = sources.get(i);
                  return true;
               }
            }
            if (selectedSource != null) {
               List<ResourceLocation> taught = spellsForSource(selectedSource);
               int detailX = contentX + 280, detailW = contentW - 298;
               for (int i = 0; i < Math.min(8, taught.size()); i++) {
                  int rowY = y + 190 + i * 20;
                  if (inside(mx, my, detailX + 8, rowY, detailW - 8, 18)) {
                     selected = taught.get(i);
                     previewLevel = Math.max(1, GrimoireData.spellLevel(master, school, selected));
                     List<Map.Entry<ResourceLocation, Integer>> archive = atlasArchiveEntries();
                     int index = -1;
                     for (int j = 0; j < archive.size(); j++) if (archive.get(j).getKey().equals(selected)) { index = j; break; }
                     atlasScroll[5] = index < 0 ? 0 : Math.max(0, Math.min(index, Math.max(0, archive.size() - 9)));
                     atlasSection = 5;
                     return true;
                  }
               }
            }
         }
         if (atlasSection == 7) {
            if(LedgerServiceLayout.contains(mx,my,contentX,y,contentW,1)){
               minecraft.setScreen(new ArtifactRestorationScreen(this,bookId));return true;
            }
            if (LedgerServiceLayout.contains(mx,my,contentX,y,contentW,0)) {
               minecraft.setScreen(new OwnedAppraisalScreen(this, bookId)); return true;
            }
            int tabsX = contentX + contentW - 334;
            if (inside(mx, my, tabsX, y + LEDGER_TABS_Y, 72, 20)) { almanacPage = 0; atlasScroll[7] = 0; return true; }
            if (inside(mx, my, tabsX + 76, y + LEDGER_TABS_Y, 72, 20)) { almanacPage = 1; atlasScroll[7] = 0; return true; }
            if (inside(mx, my, tabsX + 152, y + LEDGER_TABS_Y, 78, 20)) { almanacPage = 2; atlasScroll[7] = 0; return true; }
            if (inside(mx, my, tabsX + 234, y + LEDGER_TABS_Y, 94, 20)) {
               almanacPage = 3; atlasScroll[7] = 0;
               if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestCompatibilitySnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestCompatibilitySnapshotPacket(bookId));
               return true;
            }
            if (almanacPage == 0) {
               List<ResourceLocation> books = IronSpellBridge.INSTANCE.candidateBooks().stream()
                  .sorted(Comparator.comparing(ResourceLocation::toString)).toList();
               int end = Math.min(books.size(), atlasScroll[7] + 7);
               for (int i = atlasScroll[7]; i < end; i++) {
                  int rowY = y + 205 + (i - atlasScroll[7]) * 23;
                  if (inside(mx, my, contentX + 14, rowY, 250, 20)) {
                     selectedAlmanacItem = books.get(i);
                     return true;
                  }
               }
               if (selectedAlmanacItem != null && !spellsForSource(selectedAlmanacItem).isEmpty()) {
                  int detailX = contentX + 290, detailW = contentW - 308;
                  if (inside(mx, my, detailX + 10, y + 329, detailW - 20, 23)) {
                     selectedSource = selectedAlmanacItem;
                     List<ResourceLocation> sources = atlasSources();
                     int index = sources.indexOf(selectedSource);
                     atlasScroll[1] = index < 0 ? 0 : Math.max(0, Math.min(index, Math.max(0, sources.size() - 8)));
                     openIndexBookDestination(1,indexBookReturn==null?new CompactGrimoireIndexScreen(this,bookId):indexBookReturn);
                     return true;
                  }
               }
            }
            if (almanacPage == 1) {
               List<ResourceLocation> orbs=IronSpellBridge.INSTANCE.orbTypes().stream().sorted(Comparator.comparing(ResourceLocation::toString)).toList();
               int end=Math.min(orbs.size(),atlasScroll[7]+7);
               for(int i=atlasScroll[7];i<end;i++){int rowY=y+147+(i-atlasScroll[7])*27;if(inside(mx,my,contentX+14,rowY,250,23)){selectedAlmanacItem=orbs.get(i);return true;}}
            }
            if (almanacPage == 2) {
               List<IntegrationCard> integrations=installedIntegrations();int end=Math.min(integrations.size(),atlasScroll[7]+LEDGER_VISIBLE_ROWS);
               for(int i=atlasScroll[7];i<end;i++){
                  int rowY=y+LEDGER_LIST_Y+(i-atlasScroll[7])*LEDGER_ROW_STRIDE;IntegrationCard card=integrations.get(i);
                  if(inside(mx,my,contentX+14,rowY,contentW-32,LEDGER_ROW_HEIGHT)
                        && (card.modId().equals("spell_atlas")||card.modId().equals("artificers_almanac"))){
                     boolean opened=ExternalResearchCompatibility.open(card.modId());
                     if(!opened&&this.minecraft.player!=null)this.minecraft.player.displayClientMessage(Component.literal(
                        "Could not open "+card.title()+". Its installed client API does not expose the expected navigation method.").withStyle(ChatFormatting.RED),false);
                     return true;
                  }
               }
            }
         }
         if (atlasSection == 2) {
            if (inside(mx, my, contentX + contentW - 234, y + 80, 100, 20)) {
               minecraft.setScreen(new SpellNotebookScreen(this, bookId)); return true;
            }
            if (inside(mx, my, contentX + contentW - 126, y + 80, 108, 18)) {
               minecraft.setScreen(new BuildPlanningScreen(this, bookId)); return true;
            }
            if(profilePaintRevision!=GrimoireData.revision(master))paintedProfiles=List.of();
            if(profileDeleteId!=null&&inside(mx,my,contentX+contentW-196,y+147,86,18)){profileDeleteId=null;return true;}
            if(inside(mx,my,contentX+contentW-104,y+147,86,18)){
               if(!GrimoireLoadoutProfiles.supported(master))return true;
               if(profileDeleteId!=null){
                  if(profileDeleteRevision!=GrimoireData.revision(master)) {profileDeleteId=null;return true;}
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageLoadoutProfilePacket(bookId,ManageLoadoutProfilePacket.Action.DELETE,profileDeleteId,profileDeleteRevision));profileDeleteId=null;
                  beginPending("Deleting saved casting profile...");
               }else{
                  profileCountBeforeSave=GrimoireLoadoutProfiles.list(master).size();
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageLoadoutProfilePacket(bookId,ManageLoadoutProfilePacket.Action.SAVE_CURRENT,null,GrimoireData.revision(master)));
                  beginPending("Saving casting profile...");
               }return true;
            }
            var profiles=GrimoireLoadoutProfiles.list(master);
            for(int i=0;i<2;i++)if(inside(mx,my,contentX+18+i*36,y+194,32,14)){
               profileStart=LoadoutProfileLayout.start(profileStart+(i==0?-4:4),profiles.size());profileDeleteId=null;paintedProfiles=List.of();return true;
            }
            int chipW=LoadoutProfileLayout.chipWidth(contentW);
            for(int i=0;i<paintedProfiles.size();i++){
               int px=contentX+18+i*(chipW+3);
               if(inside(mx,my,px+chipW-19,y+169,19,22)){
                  profileDeleteId=paintedProfiles.get(i).id();profileDeleteRevision=profilePaintRevision;return true;
               }
               if(inside(mx,my,px,y+169,chipW-20,22)){
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ManageLoadoutProfilePacket(bookId,ManageLoadoutProfilePacket.Action.APPLY,paintedProfiles.get(i).id(),profilePaintRevision));
                  profileDeleteId=null;beginPending("Applying casting profile...");return true;
               }
            }
            List<ResourceLocation> slots = GrimoireData.activeLoadoutSlots(master, school);
            for (int i = 0; i < Math.min(10, slots.size()); i++) {
               ResourceLocation id = slots.get(i); int sx = contentX + 18 + i * 27, sy = y + 119;
               if (id != null && inside(mx, my, sx, sy, 22, 22)) {
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ToggleGrimoireSpellPacket(bookId, school, id, false));
                  beginPending("Removing from loadout..."); return true;
               }
            }
            List<ResourceLocation> learned = atlasLearned();
            int learnedEnd = Math.min(learned.size(), atlasScroll[2] + 6);
            for (int i = atlasScroll[2]; i < learnedEnd; i++) {
               int shown = i - atlasScroll[2], col = shown % 2, row = shown / 2, rw = (contentW - 46) / 2;
               int rx = contentX + 18 + col * (rw + 10), ry = y + 242 + row * 32;
               if (inside(mx, my, rx, ry, rw, 26)) {
                  ResourceLocation id = learned.get(i); boolean add = !GrimoireData.activeLoadoutSlots(master, school).contains(id);
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ToggleGrimoireSpellPacket(bookId, school, id, add));
                  beginPending(add ? "Adding to loadout..." : "Removing from loadout..."); return true;
               }
            }
         }
         if (atlasSection == 4) {
            if(inside(mx,my,contentX+18,y+78,142,18)){minecraft.setScreen(BookStorageScreen.capacity(this,bookId));return true;}
            int modeX = contentX + contentW - 322;
            if (inside(mx, my, modeX, y + 78, 98, 18)) { relicShop = false; villagerShop=false; atlasScroll[4] = 0; requestShopCatalog(); return true; }
            if (inside(mx, my, modeX + 104, y + 78, 100, 18)) { if(!requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature.RELIC_ORDERS,()->{relicShop=true;villagerShop=false;minecraft.setScreen(this);}))return true; relicShop = true; villagerShop=false; atlasScroll[4] = 0; requestShopCatalog(); return true; }
            if (inside(mx, my, modeX + 210, y + 78, 106, 18)) { if(!requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature.VILLAGER_MARKET,()->{relicShop=true;villagerShop=true;minecraft.setScreen(this);}))return true; paintedMarket.clear(); relicShop=true; villagerShop=true; atlasScroll[4]=0; requestMarketSnapshot(); return true; }
            if (villagerShop) {
               if(inside(mx,my,contentX+102,y+128,78,16)){
                  if(pendingTicks==0)minecraft.setScreen(new WishlistScreen(this,bookId));return true;
               }
               if(inside(mx,my,contentX+18,y+128,78,16)){
                  if(pendingTicks==0)minecraft.setScreen(new TradeJournalScreen(this,bookId));return true;
               }
               if(contentW>=360&&inside(mx,my,contentX+186,y+128,78,16)){
                  if(pendingTicks==0)minecraft.setScreen(new MarketReputationScreen(this,bookId));return true;
               }
               if (!marketProfessions.isEmpty() && (inside(mx,my,contentX+18,y+106,24,19) || inside(mx,my,contentX+250,y+106,24,19))) {
                  int direction=inside(mx,my,contentX+18,y+106,24,19)?-1:1;
                  villagerProfession=(villagerProfession+direction+marketProfessions.size())%marketProfessions.size();
                  paintedMarket.clear();atlasScroll[4]=0; requestMarketSnapshot(); return true;
               }
               List<VillagerInsightMarket.Entry> offers=villagerOffers();
               int end=Math.min(offers.size(),atlasScroll[4]+5), bx=contentX+contentW-232;
               for (int i=atlasScroll[4]; i<end; i++) {
                  int rowY=y+148+(i-atlasScroll[4])*40;
                  var offer=paintedMarket.choose(currentMarketProfession(),exchangeQuery(),atlasScroll[4],i-atlasScroll[4]);
                  if(offer==null)continue;
                  if(inside(mx,my,contentX+48,rowY+3,Math.max(1,contentW-290),32)) {
                     if(pendingTicks==0)minecraft.setScreen(new BarterPlanningScreen(this,bookId,offer));
                     return true;
                  }
                  boolean nativeClick=inside(mx,my,bx,rowY+7,94,24), insightClick=inside(mx,my,bx+100,rowY+7,112,24);
                  if (nativeClick || insightClick) {
                     if (pendingTicks==0 && offer.inStock() && (nativeClick
                           ? VillagerInsightMarket.takeInputs(minecraft.player,offer.costA(),offer.costB(),false)
                           : offer.insightCost()>0 && GrimoireData.insight(master)>=offer.insightCost())) {
                        ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseVillagerMarketPacket(bookId,offer.profession(),
                           offer.level(),offer.slot(),offer.token(),nativeClick?VillagerInsightMarket.Payment.ITEMS:VillagerInsightMarket.Payment.INSIGHT,offer.insightCost()));
                        beginPending("Completing the selected trade...");
                     }
                     return true;
                  }
               }
               return true;
            }
            if (relicShop) {
               if (inside(mx, my, contentX + 18, y + 102, 72, 17)) { relicCommissions = false; relicReturns = false; atlasScroll[4] = 0; return true; }
               if (inside(mx, my, contentX + 96, y + 102, 100, 17)) { relicCommissions = true; relicReturns = false; atlasScroll[4] = 0; return true; }
               if (inside(mx, my, contentX + 202, y + 102, 80, 17)) { relicCommissions = false; relicReturns = true; relicReturnSlots = false; atlasScroll[4] = 0; return true; }
               if (relicCommissions) {
                  if(inside(mx,my,contentX+18,y+124,132,17)){exchangeSort=(exchangeSort+1)%4;atlasScroll[4]=0;return true;}
                  if(inside(mx,my,contentX+contentW-116,y+124,104,20)){
                     if(shopCatalogReceived)minecraft.setScreen(new SpecialOrdersScreen(this,bookId,relicProviders(shopRelicSnapshot)));return true;
                  }
                  if(inside(mx,my,contentX+contentW-226,y+124,104,17)){
                     relicProviderFilter=(relicProviderFilter+1)%Math.max(1,relicProviders(shopRelicSnapshot).size());atlasScroll[4]=0;return true;
                  }
                  int bx = contentX + contentW - 140;
                  List<GrimoireCommissionShop.Offer> offers=commissionOffers();
                  int end=Math.min(offers.size(),atlasScroll[4]+5);
                  for (int i=atlasScroll[4];i<end;i++) if (inside(mx,my,bx,y+158+(i-atlasScroll[4])*42,108,25)) {
                     var offer=offers.get(i);
                     if(!Screen.hasShiftDown() || GrimoireData.insight(master)<offer.cost())return true;
                     ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseGrimoireCommissionPacket(bookId,offer.id(),checkoutToken,offer.cost()));
                     beginPending("Assembling "+offer.title()+"..."); return true;
                  }
                  return true;
               }
               if (relicReturns) {
                  if (inside(mx, my, contentX + 18, y + 125, 108, 18)) { relicReturnSlots = false; atlasScroll[4] = 0; return true; }
                  if (inside(mx, my, contentX + 132, y + 125, 108, 18)) {
                     relicReturnSlots = true; atlasScroll[4] = 0; slotSnapshotTicks = 0;
                     if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.packet(RequestSlotUpgradeSnapshotPacket.class)))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSlotUpgradeSnapshotPacket(bookId)); return true;
                  }
                  int bx = contentX + contentW - 146;
                  if (relicReturnSlots) {
                     List<SlotUpgradeReclamation.Entry> entries = slotReclamationEntries();
                     int end = Math.min(entries.size(), atlasScroll[4] + 5);
                     for (int i = atlasScroll[4]; i < end; i++) {
                        int rowY = y + 151 + (i - atlasScroll[4]) * 42; var entry = entries.get(i);
                        boolean returnItem = inside(mx, my, contentX + contentW - 222, rowY + 8, 86, 22);
                        boolean sell = inside(mx, my, contentX + contentW - 130, rowY + 8, 108, 22);
                        if (returnItem || sell) {
                           if (entry.removable() && (returnItem || Screen.hasShiftDown() && entry.buyback() > 0
                                 && (long)GrimoireData.insight(master) + entry.buyback() <= Integer.MAX_VALUE)) {
                              ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ReclaimSlotUpgradePacket(bookId, entry.slot(), entry.upgradeId(), sell, sell ? entry.buyback() : 0));
                              beginPending((sell ? "Selling " : "Reclaiming ") + humanize(entry.slot()) + " slot upgrade...");
                           }
                           return true;
                        }
                     }
                  } else {
                     List<RelicBuybackService.Entry> entries = buybackEntries();
                     int end = Math.min(entries.size(), atlasScroll[4] + 5);
                     for (int i = atlasScroll[4]; i < end; i++) {
                        int rowY = y + 151 + (i - atlasScroll[4]) * 42; var entry = entries.get(i);
                        if (inside(mx, my, bx, rowY + 8, 124, 22)) {
                           if (Screen.hasShiftDown() && (long)GrimoireData.insight(master) + entry.value() <= Integer.MAX_VALUE) {
                              ResourceLocation id = BuiltInRegistries.ITEM.getKey(entry.stack().getItem());
                              ArcaneHorizonsNetwork.CHANNEL.sendToServer(new SellGrimoireRelicPacket(bookId, entry.inventorySlot(), id,
                                 RelicBuybackService.fingerprint(entry.stack()), entry.value()));
                              beginPending("Selling " + entry.stack().getHoverName().getString() + "...");
                           }
                           return true;
                        }
                     }
                  }
                  return true;
               }
               int filterX = contentX + contentW - 226;
               if(inside(mx,my,contentX+18,y+124,132,17)){exchangeSort=(exchangeSort+1)%4;atlasScroll[4]=0;return true;}
               if (inside(mx, my, filterX, y + 124, 104, 17)) {
                  relicKindFilter = (relicKindFilter + 1) % (GrimoireRelicShop.Kind.values().length + 1);
                  atlasScroll[4] = 0; return true;
               }
               if (inside(mx, my, filterX + 110, y + 124, 104, 17)) {
                  int count = relicProviders(shopRelicSnapshot).size();
                  relicProviderFilter = (relicProviderFilter + 1) % Math.max(1, count);
                  atlasScroll[4] = 0; return true;
               }
               List<GrimoireRelicShop.Offer> offers = relicOffers();
               int end = Math.min(offers.size(), atlasScroll[4] + 5);
               for (int i = atlasScroll[4]; i < end; i++) {
                  int rowY = y + 148 + (i - atlasScroll[4]) * 42, bx = contentX + contentW - 126;
                  var offer = offers.get(i);
                  if (inside(mx, my, bx, rowY + 8, 104, 22)) {
                     if (GrimoireData.insight(master) >= offer.insightCost()) {
                        ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseGrimoireRelicPacket(bookId, offer.itemId(), checkoutToken, offer.insightCost()));
                        beginPending("Ordering " + offer.name() + "...");
                     }
                     return true;
                  }
               }
               return true;
            }
            int sortX = contentX + contentW - 118;
            if (inside(mx, my, sortX, y + 141, 100, 18)) {
               shopSort = (shopSort + 1) % 3;
               atlasScroll[4] = 0;
               return true;
            }
            List<GrimoireCatalog.Entry> shop = shopEntries();
            int shopEnd = Math.min(shop.size(), atlasScroll[4] + 8);
            for (int i = atlasScroll[4]; i < shopEnd; i++) {
               int shown = i - atlasScroll[4], rowY = y + 165 + shown * 26, bx = contentX + contentW - 112;
               if (inside(mx, my, bx, rowY + 2, 92, 19)) {
                  GrimoireCatalog.Entry entry = shop.get(i); AbstractSpell spell = entry.spell();
                  int cost = shopUnlockCost(spell);
                  if (shopAvailable(entry)) {
                     ArcaneHorizonsNetwork.CHANNEL.sendToServer(new UnlockGrimoireSpellPacket(bookId, school, entry.id(), checkoutToken, cost));
                     beginPending("Purchasing inscription...");
                  }
                  return true;
               }
            }
         }
         if (atlasSection == 5) {
            List<Map.Entry<ResourceLocation, Integer>> archive = atlasArchiveEntries();
            int end = Math.min(archive.size(), atlasScroll[5] + 9);
            for (int i = atlasScroll[5]; i < end; i++) {
               int rowY = y + 102 + (i - atlasScroll[5]) * 29;
               if (inside(mx, my, contentX + 14, rowY, 234, 25)) {
                  selected = archive.get(i).getKey();
                  previewLevel = Math.max(1, GrimoireData.spellLevel(master, school, selected));
                  return true;
               }
            }
            if (selected != null && inside(mx, my, contentX + 282, y + 246, 230, 24)) {
               if (GrimoireData.spellLevel(master, school, selected) > 0) {
                  boolean add = !equipped.contains(selected);
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ToggleGrimoireSpellPacket(bookId, school, selected, add));
                  beginPending(add ? "Adding to loadout..." : "Removing from loadout...");
                } else openInsightShop(selected);
               return true;
            }
         }
         return true;
      }
      if (button == 1 && !masteryView && !guideView) {
         for (int row = 0; row < 5; row++) {
            int i = scroll + row;
            if (i < spells.size() && inside(mx, my, left + 16, top + 76 + row * ROW_H, ARCHIVE_ROW_W, 22)) {
               ResourceLocation id = spells.get(i).getKey();
               if (GrimoireData.spellLevel(master, school, id) > 0) {
                  boolean favourite = !GrimoireData.favouriteSpells(master, school).contains(id);
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new FavouriteGrimoireSpellPacket(bookId, school, id, favourite));
               }
               return true;
            }
         }
      }
      if (button == 0) {
         if (inside(mx, my, left + 207, top + 13, 54, 18)) { masteryView = false; guideView = false; refresh(); return true; }
         if (inside(mx, my, left + 264, top + 13, 58, 18)) { masteryView = true; guideView = false; refresh(); return true; }
         if (inside(mx, my, left + 325, top + 13, 57, 18)) { if(requireIndex())openIndexBook(); return true; }
         if (inside(mx, my, left + 50, top + 60, 46, 14)) { archiveFilter = (archiveFilter + 1) % 4; scroll = 0; selected = null; refresh(); return true; }
         if (inside(mx, my, left + 97, top + 60, 46, 14)) { rarityFilter = rarityFilter >= 4 ? -1 : rarityFilter + 1; scroll = 0; selected = null; refresh(); return true; }
         if (inside(mx, my, left + 144, top + 60, 46, 14)) { namespaceFilter = (namespaceFilter + 1) % Math.max(1, namespaces().size()); scroll = 0; selected = null; refresh(); return true; }
         for (int row = 0; row < 5; row++) { int i = scroll + row; if (i < spells.size() && inside(mx, my, left + 16, top + 76 + row * ROW_H, ARCHIVE_ROW_W, 22)) { selected = spells.get(i).getKey(); previewLevel = Math.max(1, GrimoireData.spellLevel(master, school, selected)); return true; } }
         if (guideView && inside(mx, my, left + 211, top + 40, 158, 20)) { guidePage = (guidePage + 1) % 6; return true; }
         if (!masteryView && !guideView && selected != null) {
            AbstractSpell upgrade = GrimoireCatalog.exactIronSpell(selected);
            int level = GrimoireData.spellLevel(master, school, selected);
            if (level > 0 && inside(mx, my, left + 211, top + 211, 158, 20)) {
               toggle(selected);
               return true;
            }
            if (upgrade != null && level <= 0 && inside(mx, my, left + 211, top + 151, 158, 24)) {
               openInsightShop(selected);
               return true;
            }
            if (level > 0 && GrimoireData.refundableSpent(master, school, selected) > 0 && inside(mx, my, left + 211, top + 237, 158, 14)) {
               if (hasShiftDown()) {
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RefundGrimoireSpellPacket(bookId, school, selected, level));
                  beginPending("Refunding spell...");
               }
               return true;
            }
            if (upgrade != null && level > 0 && level < upgrade.getMaxLevel() && inside(mx, my, left + 211, top + 169, 158, 18)) {
               int required = InsightEconomy.requiredUpgradeMastery(upgrade, level);
               int spellRank = GrimoireData.masteryRank(GrimoireData.castCount(master, school, selected));
               var targetRarity = upgrade.getRarity(level + 1);
               if (GrimoireData.insight(master) >= InsightEconomy.masteryUpgradeCost(upgrade, level, spellRank)
                  && GrimoireData.masteryRank(GrimoireData.schoolCasts(master, school)) >= required
                  && GrimoireUpgradeMaterials.has(minecraft.player, targetRarity)
                  && (!NativeSpellLearning.requiresLearning(upgrade) || upgrade.isLearned(minecraft.player))) {
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new UpgradeGrimoireSpellPacket(bookId, school, selected, level));
                  beginPending("Upgrading spell...");
               }
               return true;
            }
         }
         if (!masteryView && !guideView && selected != null) {
            AbstractSpell spell = GrimoireCatalog.exactIronSpell(selected);
            if (spell != null) {
               int chosenLevel = levelPipAt(mx, my, spell, left + 211, top + 78);
               if (chosenLevel > 0) { previewLevel = chosenLevel; return true; }
            }
         }
         int circleY = top + (masteryView ? 250 : 263);
         if (guideView) return super.mouseClicked(mx, my, button);
         if (inside(mx, my, left + 211, circleY, 160, 14)) {
            int slot = (int)((mx - (left + 211)) / 16);
            if (selectedCircleSlot < 0) {
               if (slot < circleSlots.size() && circleSlots.get(slot) != null) selectedCircleSlot = slot;
            } else {
               if (selectedCircleSlot != slot) {
                  ResourceLocation moved = circleSlots.remove(selectedCircleSlot);
                  int occupied = (int) circleSlots.stream().filter(Objects::nonNull).count();
                  circleSlots.add(Math.min(slot, occupied), moved);
                  ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ReorderGrimoireSpellPacket(bookId, school, selectedCircleSlot, slot));
                  beginPending("Reordering circle...");
               }
               selectedCircleSlot = -1;
            }
            return true;
         }
      }
      return super.mouseClicked(mx, my, button);
   }

   private void openIndexBook(){indexBookReturn=null;guideView=false;masteryView=false;minecraft.setScreen(new CompactGrimoireIndexScreen(this,bookId));}
   public void openBaseFromIndex(boolean progress){indexBookReturn=null;guideView=false;masteryView=progress;resumeAfterShopService();minecraft.setScreen(this);}
   public void openSchoolFromIndex(ResourceLocation target){openBaseFromIndex(false);selectSchool(target,"Changing active class...");}
   public ItemStack indexBookStack(){if(minecraft!=null&&minecraft.player!=null)GrimoireLocator.findMaster(minecraft.player,bookId).ifPresent(live->master=live);var current=GrimoireData.schools(master);if(!schools.equals(new java.util.ArrayList<>(current))){schools.clear();schools.addAll(current);}return master;}
   public Item indexSchoolMarker(ResourceLocation id){return schoolMarker(id);}
   public java.util.List<String> indexBookSummary(){indexBookStack();var total=totalCompletion();int casts=schools.stream().mapToInt(page->GrimoireData.schoolCasts(master,page)).sum();return java.util.List.of(total.spellsKnown()+" / "+total.spellsTotal()+" spells",com.blueeyespark.schoolequipment.research.BookVisualRules.quantity(casts,"total cast","total casts"),total.percent()+"% spell-level power");}
   public ResourceLocation indexActiveSchool(){indexBookStack();return school;}
   public String indexSpellName(ResourceLocation id){return name(id);}
   public void indexSpellIcon(GuiGraphics g,ResourceLocation id,int x,int y,int size){var spell=GrimoireCatalog.exactIronSpell(id);if(spell!=null)renderSpellIcon(g,spell,x,y,size);else renderProviderIcon(g,id,x,y,size);}
   public void openArchiveSpellFromIndex(ResourceLocation page,ResourceLocation id,Screen back){
      var live=indexBookStack();if(page==null||id==null||GrimoireCatalog.entries(live,page).stream().noneMatch(e->e.id().equals(id)))return;
      openBaseFromIndex(false);archiveFilter=0;rarityFilter=-1;namespaceFilter=0;if(search!=null)search.setValue("");selectSchool(page,"Opening archived inscription...");selected=id;previewLevel=Math.max(1,GrimoireData.spellLevel(master,page,id));refresh();
      for(int i=0;i<spells.size();i++)if(spells.get(i).getKey().equals(id)){scroll=Math.max(0,(i/5)*5);break;}indexBookReturn=back;
   }
   private long compactShopEpoch;private String compactShopQuery;
   public record IndexShopRow(String key,String title,String summary,String report,ItemStack icon,Object source,int mode,UUID token,int revision,long epoch,String primary,String secondary){}
   public long indexShopEpoch(){return compactShopEpoch;}
   public List<ItemStack> indexShopInventory(){List<ItemStack> rows=new ArrayList<>();if(minecraft.player!=null)for(int slot=0;slot<minecraft.player.getInventory().getContainerSize();slot++)rows.add(minecraft.player.getInventory().getItem(slot));return rows;}
   public boolean indexShopReady(int mode){return mode==3||mode==4&&slotSnapshotReceived||mode==5&&villagerOfferCache.containsKey(currentMarketProfession())||mode<3&&shopCatalogReceived;}
   public void indexShopAcceptSnapshot(ItemStack stack,int revision){var browsing=school;applySnapshot(stack,revision);if(schools.contains(browsing))school=browsing;}
   public int indexShopBalance(){return GrimoireData.insight(indexBookStack());}
   public void indexShopRefresh(int mode){
      compactShopEpoch++;
      if(mode==5){villagerOfferCache.remove(currentMarketProfession());requestMarketSnapshot();requestWishlist();}
      else if(mode==4){slotSnapshotReceived=false;slotUpgradeSnapshot=List.of();if(ClientFeatureAccess.owned(com.blueeyespark.schoolequipment.research.IndexFeature.RECLAIM))ArcaneHorizonsNetwork.CHANNEL.sendToServer(new RequestSlotUpgradeSnapshotPacket(bookId));}
      else{shopCatalogReceived=false;requestShopCatalog();}
   }
   public String indexShopGroup(int mode){return mode==5?humanize(currentMarketProfession().getPath()):schoolName().getString();}
   public void indexShopGroup(int mode,int delta){if(mode==5){if(!marketProfessions.isEmpty())villagerProfession=Math.floorMod(villagerProfession+delta,marketProfessions.size());}else{var all=new ArrayList<>(GrimoireData.schools(indexBookStack()));if(!all.isEmpty())school=all.get(Math.floorMod(Math.max(0,all.indexOf(school))+delta,all.size()));}compactShopEpoch++;}
   public String indexShopFilter(int filter,int mode){return switch(filter){case 0->mode==0?shopSortLabel():exchangeSortLabel();case 1->relicKindLabel();default->"MOD: "+selectedShopProvider();};}
   public void indexShopCycleFilter(int filter,int mode){if(filter==0){if(mode==0)shopSort=(shopSort+1)%3;else exchangeSort=(exchangeSort+1)%4;}else if(filter==1)relicKindFilter=(relicKindFilter+1)%(GrimoireRelicShop.Kind.values().length+1);else relicProviderFilter=(relicProviderFilter+1)%Math.max(1,relicProviders(shopRelicSnapshot).size());compactShopEpoch++;}
   private IndexShopRow indexShopRow(int mode,String key,String title,String summary,String report,ItemStack icon,Object source,String primary,String secondary){return new IndexShopRow(key,title,summary,report,icon.copy(),source,mode,checkoutToken,GrimoireData.revision(master),compactShopEpoch,primary,secondary);}
   public java.util.List<IndexShopRow> indexShopRows(int mode,String query){
      indexBookStack();compactShopQuery=query.strip().toLowerCase(Locale.ROOT);java.util.List<IndexShopRow> result=new ArrayList<>();
      if(mode==0&&shopCatalogReceived)for(var entry:shopEntries()){var quote=shopInscriptionQuotes.get(entry.id());int cost=quote.price();String report=name(entry.id())+"\n"+entry.id()+"\n\n"+cost+" Insight\n"+(quote.requirement().isEmpty()?"Ready to inscribe when affordable.":quote.requirement())+"\n\nSource absorption is free. This purchase uses the server quote and does not bypass school mastery or provider research.";result.add(indexShopRow(mode,entry.id().toString(),name(entry.id()),cost+" Insight",report,new ItemStack(Items.ENCHANTED_BOOK),entry,"BUY: "+cost,""));}
      if(mode==1&&shopCatalogReceived)for(var offer:relicOffers())result.add(indexShopRow(mode,offer.itemId().toString(),offer.name(),offer.insightCost()+" Insight",offer.name()+"\n"+offer.itemId()+"\n"+offer.kind()+"\n\n"+offer.description()+"\n\n"+offer.insightCost()+" Insight. Server validates the exact quote before payment. Original provider progression is unchanged.",offer.create(),offer,"BUY: "+offer.insightCost(),""));
      if(mode==2&&shopCatalogReceived)for(var offer:commissionOffers())result.add(indexShopRow(mode,offer.id().toString(),offer.title(),offer.cost()+" Insight",offer.title()+"\n"+offer.id()+"\n\n"+offer.description()+"\n\nRandom provider kit; complete-kit validation happens before charging. Hold Shift to confirm.\n"+offer.cost()+" Insight.",new ItemStack(Items.BUNDLE),offer,"SHIFT BUY: "+offer.cost(),""));
      if(mode==3)for(var entry:buybackEntries())result.add(indexShopRow(mode,Integer.toString(entry.inventorySlot()),entry.stack().getHoverName().getString(),"+"+entry.value()+" Insight",entry.stack().getHoverName().getString()+"\n\n"+(entry.ordered()?"Exchange return":"Item salvage")+"\n+"+entry.value()+" Insight\n\nHold Shift to sell one item from this exact inventory slot. The server rechecks its fingerprint, slot, value and eligibility. Ordinary loot and materials pay a modest base value. Equipped gear, protected currency and unsupported inventory containers are excluded.",entry.stack(),entry,"SHIFT SELL 1: +"+entry.value(),""));
      if(mode==4&&slotSnapshotReceived)for(var entry:slotReclamationEntries())result.add(indexShopRow(mode,entry.slot()+":"+entry.upgradeId(),humanize(entry.slot())+" slots",entry.installed()+" upgrades / "+entry.totalSlots()+" total slots",humanize(entry.slot())+"\n\n"+entry.installed()+" Arcane Horizons upgrades installed.\n"+entry.totalSlots()+" total slots.\n"+(entry.removable()?"Return the physical upgrade, or hold Shift to sell it for "+entry.buyback()+" Insight.":"This slot cannot currently be removed. Unequip affected items and refresh.")+"\n\nOnly this mod's own upgrade is removed. Foreign slot modifiers are preserved.",new ItemStack(Items.CHEST),entry,"RETURN UPGRADE","SHIFT SELL: +"+entry.buyback()));
      if(mode==5)for(var offer:villagerOffers()){String costs=offer.costA().getCount()+" "+offer.costA().getHoverName().getString()+(offer.costB().isEmpty()?"":" + "+offer.costB().getCount()+" "+offer.costB().getHoverName().getString());String report=offer.result().getHoverName().getString()+" x"+offer.result().getCount()+"\n"+offer.profession()+"\n"+villagerLevelName(offer.level())+" | stock "+Math.max(0,offer.maxUses()-offer.uses())+" / "+offer.maxUses()+"\n\nOriginal payment: "+costs+"\nInsight alternative: "+offer.insightCost()+"\nDemand: "+offer.demand()+" | villager XP: "+offer.villagerXp()+"\n\nBook-owned, same-level rotating stock. Normal villagers are unchanged. Open BARTER PLANNER for exact input availability. Each purchase validates this row's slot and token; a replacement is never silently purchased.";result.add(indexShopRow(mode,offer.key(),offer.result().getHoverName().getString(),"Stock "+Math.max(0,offer.maxUses()-offer.uses())+" | "+offer.insightCost()+" Insight",report,offer.result(),offer,"PAY ITEMS","INSIGHT: "+offer.insightCost()));}
      return List.copyOf(result);
   }
   public boolean indexShopCanBuy(IndexShopRow row,boolean secondary){
      if(row==null||row.epoch()!=compactShopEpoch||row.revision()!=GrimoireData.revision(indexBookStack()))return false;int balance=GrimoireData.insight(master);Object source=row.source();
      if(source instanceof GrimoireCatalog.Entry entry)return shopCatalogReceived&&row.token().equals(checkoutToken)&&shopAvailable(entry);
      if(source instanceof GrimoireRelicShop.Offer offer)return shopCatalogReceived&&row.token().equals(checkoutToken)&&balance>=offer.insightCost();
      if(source instanceof GrimoireCommissionShop.Offer offer)return shopCatalogReceived&&row.token().equals(checkoutToken)&&balance>=offer.cost();
      if(source instanceof RelicBuybackService.Entry entry)return RelicBuybackService.sellableSlot(minecraft.player,entry.inventorySlot())&&com.blueeyespark.schoolequipment.research.ShopInventoryObservation.matches(entry.stack(),minecraft.player.getInventory().getItem(entry.inventorySlot()))&&(long)balance+entry.value()<=Integer.MAX_VALUE;
      if(source instanceof SlotUpgradeReclamation.Entry entry)return entry.removable()&&(!secondary||entry.buyback()>0&&(long)balance+entry.buyback()<=Integer.MAX_VALUE);
      if(source instanceof VillagerInsightMarket.Entry offer)return offer.inStock()&&(secondary?offer.insightCost()>0&&balance>=offer.insightCost():VillagerInsightMarket.takeInputs(minecraft.player,offer.costA(),offer.costB(),false));
      return false;
   }
   public boolean indexShopCheckout(IndexShopRow row,boolean secondary){
      if(!indexShopCanBuy(row,secondary))return false;Object source=row.source();
      if((source instanceof GrimoireCommissionShop.Offer||source instanceof RelicBuybackService.Entry||source instanceof SlotUpgradeReclamation.Entry&&secondary)&&!Screen.hasShiftDown())return false;
      if(source instanceof GrimoireCatalog.Entry entry)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new UnlockGrimoireSpellPacket(bookId,school,entry.id(),row.token(),shopUnlockCost(entry.spell())));
      else if(source instanceof GrimoireRelicShop.Offer offer)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseGrimoireRelicPacket(bookId,offer.itemId(),row.token(),offer.insightCost()));
      else if(source instanceof GrimoireCommissionShop.Offer offer)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseGrimoireCommissionPacket(bookId,offer.id(),row.token(),offer.cost()));
      else if(source instanceof RelicBuybackService.Entry entry)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new SellGrimoireRelicPacket(bookId,entry.inventorySlot(),BuiltInRegistries.ITEM.getKey(entry.stack().getItem()),RelicBuybackService.fingerprint(entry.stack()),entry.value()));
      else if(source instanceof SlotUpgradeReclamation.Entry entry)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new ReclaimSlotUpgradePacket(bookId,entry.slot(),entry.upgradeId(),secondary,secondary?entry.buyback():0));
      else if(source instanceof VillagerInsightMarket.Entry offer)ArcaneHorizonsNetwork.CHANNEL.sendToServer(new PurchaseVillagerMarketPacket(bookId,offer.profession(),offer.level(),offer.slot(),offer.token(),secondary?VillagerInsightMarket.Payment.INSIGHT:VillagerInsightMarket.Payment.ITEMS,offer.insightCost()));
      else return false;compactShopEpoch++;return true;
   }
   public void indexShopServices(int choice,Screen back,IndexShopRow row){switch(choice){
      case 0->minecraft.setScreen(new TradeJournalScreen(this,bookId,back));case 1->minecraft.setScreen(new WishlistScreen(this,bookId,back));case 2->minecraft.setScreen(new MarketReputationScreen(back,bookId));case 3->minecraft.setScreen(new SpecialOrdersScreen(back,bookId,relicProviders(shopRelicSnapshot)));case 4->minecraft.setScreen(BookStorageScreen.capacity(back,bookId));
      case 5->{StringBuilder text=new StringBuilder("INSIGHT DENOMINATIONS\n\n");for(var stack:insightCrystals())text.append(stack.getHoverName().getString()).append(": ").append(((com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem)stack.getItem()).insightValue()).append(" Insight\n");text.append("\nSource absorption is free. Currency and eligibility are checked by the server at checkout.");minecraft.setScreen(new GrimoireReadingScreen(back,"Insight",text.toString()));}
      case 6->{if(row!=null&&row.source() instanceof VillagerInsightMarket.Entry offer)minecraft.setScreen(new BarterPlanningScreen(this,bookId,offer,back));}
   }}
   public String indexArchiveReport(ResourceLocation page,ResourceLocation id){
      indexBookStack();boolean discovered=GrimoireData.isDiscovered(master,page,id);if(!discovered)return "Unknown inscription\n\nDiscover this inscription from a compatible source before its identity and origin are recorded.";
      int level=GrimoireData.spellLevel(master,page,id),casts=GrimoireData.castCount(master,page,id);var provenance=SpellProvenanceLedger.forSpell(master,page,id);var codex=SpellCodexClientBridge.snapshot(page,id);
      StringBuilder report=new StringBuilder(name(id)+"\n"+id+"\n\nStored tier: "+level+"\nMastery rank: "+GrimoireData.masteryRank(casts)+"\nVerified casts: "+casts+"\nProvenance records: "+provenance.size()+"\n\n"+(codex.installed()?"SPELL CODEX: "+codexAccessLabel(codex):"MASTER GRIMOIRE: authoritative record"));
      if(codex.installed()&&codex.apiHealthy())report.append("\n").append(codex.configuredNextTierCost().isPresent()?"Next Codex tier: "+codex.configuredNextTierCost().getAsInt()+" XP":"Codex XP invested: "+codex.investedXp());
      for(var origin:provenance)report.append("\n\nOrigin: ").append(origin.providerNamespace()).append(" | ").append(humanize(origin.acquisitionKind().name())).append(" | ").append(origin.confidence().name().toLowerCase(Locale.ROOT)).append("\nSource: ").append(origin.sourceItemId()==null?"no item source":origin.sourceItemId());
      report.append("\n\n").append(MagicProviderRegistry.owns(id)?"Native inscription. Original research and casting rules remain authoritative; the Grimoire stores its tier and supplies the wand channel.":"Iron inscription. Levels, mastery, Insight pricing and the casting loadout are managed by this Codex.");return report.toString();
   }
   public record IndexLedgerRow(String key,String title,String summary,String report,ResourceLocation icon,String action){}
   public java.util.List<IndexLedgerRow> indexLedgerRows(int mode){
      indexBookStack();java.util.List<IndexLedgerRow> rows=new java.util.ArrayList<>();
      if(mode==0){for(var id:IronSpellBridge.INSTANCE.candidateBooks().stream().sorted(java.util.Comparator.comparing(ResourceLocation::toString)).toList()){
         var taught=recordedSpellsForSource(id);var compatible=compatibleSpellsForSource(id);String title=SourcePresentation.name(id);
         StringBuilder report=new StringBuilder(title+"\n"+id+"\n\n"+taught.size()+" recorded / "+compatible.size()+" compatible inscriptions\n\n"+(taught.isEmpty()?"Compatibility is known, but this physical source has not been absorbed. Compatible counts are informational; provenance remains unclaimed.":"Recorded provenance is counted across every school archive.")+"\n\nRECORDED INSCRIPTIONS\n");
         for(var spell:taught)report.append(name(spell)).append("\n").append(spell).append("\n");
         rows.add(new IndexLedgerRow(id.toString(),title,taught.size()+" recorded / "+compatible.size()+" compatible",report.toString(),id,taught.isEmpty()?"":"PROVENANCE"));
      }}else if(mode==1){for(var id:IronSpellBridge.INSTANCE.orbTypes().stream().sorted(java.util.Comparator.comparing(ResourceLocation::toString)).toList()){
         var registry=minecraft.level==null?null:UpgradeOrbTypeRegistry.registry(minecraft.level.registryAccess()).orElse(null);
         var holder=registry==null?null:registry.getHolder(net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,id)).orElse(null);
         String detail="This advertised orb has no live definition available. Limits and bonuses cannot be verified.";
         if(holder!=null){var type=holder.value();int cap=OrbUpgrades.cap(type);detail="Attribute: "+OrbUpgrades.id(type)+"\nPer upgrade: "+formatNumber(Math.abs(OrbUpgrades.step(type)))+"\nCapacity: "+(cap<0?"provider controlled":Integer.toString(cap))+"\nMaximum bonus: "+(cap<0?"provider controlled":Math.round(OrbUpgrades.maximumBonus(type)*100)+"%")+"\n\nThe original provider's crafting and upgrade rules remain authoritative. Adaptive limits are shown from the live definition.";}
         rows.add(new IndexLedgerRow(id.toString(),id.getPath().replace('_',' '),holder==null?"Definition unavailable":"Live upgrade definition",id+"\n\n"+detail,new ResourceLocation("minecraft","amethyst_shard"),""));
      }}else if(mode==2){var counts=IronSpellBridge.INSTANCE.spellsByNamespace();for(var card:installedIntegrations()){
         var support=MagicCompatibilityCatalog.supportLevel(card.modId());int count=counts.getOrDefault(card.namespace(),0);boolean opens=card.modId().equals("spell_atlas")||card.modId().equals("artificers_almanac");
         String status=count>0?count+" spells indexed":support.name().toLowerCase(java.util.Locale.ROOT).replace('_',' ');
         StringBuilder report=new StringBuilder(card.title()+"\nv"+integrationVersion(card.modId())+"\n"+card.modId()+"\n"+status+"\n\n"+integrationDetail(card));var profile=CompatibilityIntegrationProfiles.get(card.modId());
         if(profile!=null){report.append("\n\n").append(profile.summary()).append("\n\nSUPPORTED\n");profile.covered().forEach(line->report.append(line).append('\n'));report.append("\nINTEGRATION NEEDED\n");profile.pending().forEach(line->report.append(line).append('\n'));}
         rows.add(new IndexLedgerRow(card.modId(),card.title(),status,report.toString(),new ResourceLocation("minecraft","ender_eye"),opens?"OPEN MOD":""));
      }}else{var snapshot=ClientCompatibilitySync.snapshot(bookId);for(var conflict:snapshot.conflicts())rows.add(new IndexLedgerRow(conflict.id(),conflict.subject(),conflict.domain().label()+" | "+conflict.status().name(),String.join("\n\n",explainCompatibility(conflict)),new ResourceLocation("minecraft","paper"),""));}
      return java.util.List.copyOf(rows);
   }
   public String indexLedgerSummary(int mode){
      if(mode==0)return IronSpellBridge.INSTANCE.candidateBooks().size()+" compatible sources. Select a title for its full report; PROVENANCE opens recorded inscriptions.";
      if(mode==1)return IronSpellBridge.INSTANCE.orbTypes().size()+" orb types. Reports use live definitions, including provider-controlled limits.";
      if(mode==2){int rejected=IronSpellBridge.INSTANCE.rejectedSpells().size()+IronSpellBridge.INSTANCE.rejectedItems().size();return installedIntegrations().size()+" active modules. "+(rejected==0?"All scanned content accepted.":rejected+" malformed entries isolated.");}
      var snapshot=ClientCompatibilitySync.snapshot(bookId);return snapshot.serverGameTime()<=0?"Waiting for a server compatibility report.":snapshot.conflicts().size()+" interactions. "+snapshot.providers().size()+" providers. Select any interaction to read owners, evidence and player impact.";
   }
   public String indexWornRelicReport(){StringBuilder report=new StringBuilder("EQUIPPED ARMOR PROVENANCE\n");if(minecraft.player!=null)for(var stack:minecraft.player.getArmorSlots())if(!stack.isEmpty()){report.append("\n").append(stack.getHoverName().getString()).append('\n');var history=RelicProvenance.read(stack);if(history.isEmpty())report.append("No Arcane Horizons orb provenance recorded.\n");for(var entry:history)report.append(entry.orb()).append(" x").append(entry.appliedCount()).append("\n").append(entry.attribute()).append(" | ").append(entry.provider()).append("\n");}return report.toString();}
   public void openIndexLedgerAction(IndexLedgerRow row,Screen back){
      if(row.action().equals("PROVENANCE")){var id=ResourceLocation.tryParse(row.key());for(var page:GrimoireData.schools(indexBookStack()))if(SourceLibraryCatalog.rows(master,page).stream().anyMatch(source->source.item().equals(id))){minecraft.setScreen(new CompactSourceLibraryScreen(this,back,bookId,page,id));return;}}
      else if(row.action().equals("OPEN MOD")&&!ExternalResearchCompatibility.open(row.key())&&minecraft.player!=null)minecraft.player.displayClientMessage(Component.literal("The installed mod does not expose an available research screen."),true);
   }
   public record IndexPracticeRow(ResourceLocation school,ResourceLocation spell,int casts){}
   public java.util.List<IndexPracticeRow> indexPracticeRows(){indexBookStack();java.util.List<IndexPracticeRow> rows=new java.util.ArrayList<>();for(var page:schools)for(var entry:GrimoireCatalog.entries(master,page))if(entry.learned())rows.add(new IndexPracticeRow(page,entry.id(),GrimoireData.castCount(master,page,entry.id())));rows.sort(java.util.Comparator.comparingInt(IndexPracticeRow::casts).reversed().thenComparing(row->name(row.spell()),String.CASE_INSENSITIVE_ORDER));return java.util.List.copyOf(rows);}
   public String indexStatisticsText(){indexBookStack();int totalCasts=schools.stream().mapToInt(page->GrimoireData.schoolCasts(master,page)).sum(),practiced=schools.stream().mapToInt(this::distinctPracticedSpells).sum();java.util.Set<ResourceLocation> sources=new java.util.HashSet<>();for(var page:schools)for(var entry:GrimoireCatalog.entries(master,page))sources.addAll(GrimoireData.sourceItemsForSpell(master,page,entry.id()));var totals=com.blueeyespark.schoolequipment.grimoire.InsightJournalTotals.of(GrimoireData.insightHistory(master));return "PRACTICE\n"+totalCasts+" verified casts\n"+practiced+" different spells\n\nPROVENANCE\n"+sources.size()+" unique sources\n"+totalCompletion().spellsRevealed()+" identities revealed\n\nRECENT INSIGHT\n"+totals.earned()+" earned / "+totals.spent()+" spent\n"+GrimoireData.insight(master)+" available now\nLast "+totals.retained()+" ledger entries";}
   public String indexAdvancementText(ResourceLocation page){indexBookStack();int casts=page==null?0:GrimoireData.schoolCasts(master,page),rank=GrimoireData.masteryRank(casts),next=GrimoireData.nextMasteryThreshold(casts);var local=completionFor(page);var overall=totalCompletion();StringBuilder text=new StringBuilder("SCHOOL PRACTICE\nRank "+rank+" | "+casts+" casts\n\nARCHIVE\n"+local.spellsKnown()+" / "+local.spellsTotal()+" spells\n"+local.percent()+"% spell-level power\n\nGRIMOIRE\n"+overall.spellsKnown()+" / "+overall.spellsTotal()+" spells\n"+overall.percent()+"% spell-level power\n\nNEXT MASTERY MILESTONE\n"+(next<0?"Maximum school mastery reached":(next-casts)+" verified casts remaining")+"\n\nCLASS PATH\n");int[] milestones=ArcaneHorizonsConfig.masteryThresholds();for(int i=0;i<milestones.length;i++)text.append("Rank ").append(i+1).append(": ").append(milestones[i]).append(" casts").append(casts>=milestones[i]?" (earned)":"").append('\n');text.append("\n").append(nextResearchObjective(local,casts));if(page!=null&&page.getNamespace().equals("ebwizardry"))text.append("\nWizardry's native research remains authoritative. Stored tiers and verified casts do not replace native spell-switch controls.");else if(page!=null){var atlas=SpellAtlasCompatibility.school(page.toString());if(atlas.available())text.append("\nExternal Atlas evidence: ").append(Math.round(atlas.affinity())).append(" affinity").append(atlas.chosen()?" | chosen class":"");}return text.toString();}
   public void openIndexBookDestination(int destination,Screen context){
      if(destination<0||destination>=27)return;
      if(destination!=19&&!requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature.sidebar(destination),()->openIndexBookDestination(destination,context)))return;
      indexBookReturn=context;
      if(com.blueeyespark.schoolequipment.research.CompactCoreSections.rebuilt(destination)){guideView=false;var page=indexDestinationScreen(destination,context);if(page!=null)minecraft.setScreen(page);return;}
      if(destination<9){guideView=true;masteryView=false;atlasSection=destination;profileDeleteId=null;paintedProfiles=java.util.List.of();minecraft.setScreen(this);return;}
      var screen=indexDestinationScreen(destination,context);if(screen!=null)minecraft.setScreen(screen);
   }
   @Override public void onClose(){if(indexBookReturn!=null){Screen target=indexBookReturn;indexBookReturn=null;guideView=false;minecraft.setScreen(target);}else super.onClose();}

   public java.util.UUID unlockBook(){return bookId;}
   public void openEarnedIndex(){if(ClientIndexAccess.unlocked()){guideView=false;masteryView=false;openCompactIndexOnTick=true;}}
   private boolean requireIndex(){
      if(ClientIndexAccess.unlocked())return true;
      minecraft.setScreen(new IndexMilestoneScreen(this,bookId,false));return false;
   }
   private boolean requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature feature,Runnable resume){
      if(!requireIndex())return false;if(ClientFeatureAccess.owned(feature))return true;
      minecraft.setScreen(new IndexFeatureUnlockScreen(this,bookId,feature,()->{minecraft.setScreen(this);resume.run();}));return false;
   }
   private void openIndexDestination(int destination){
      if(destination==19){minecraft.setScreen(new BookStorageScreen(this,bookId));return;}
      if(!requireFeature(com.blueeyespark.schoolequipment.research.IndexFeature.sidebar(destination),()->openIndexDestination(destination)))return;
      draggingIndexNavigation=false;
      var screen=indexDestinationScreen(destination,this);
      if(screen!=null)minecraft.setScreen(screen);
   }
   private Screen indexDestinationScreen(int destination,Screen context){return switch(destination){
         case 0->new CompactGrimoireIndexScreen(this,bookId).schoolsPage();
         case 2->new CompactLoadoutScreen(this,context,bookId,school);
         case 1->new CompactSourceLibraryScreen(this,context,bookId,school,selectedSource);
         case 3->new CompactStatisticsScreen(this,context,bookId);
         case 4->new CompactShopScreen(this,context,bookId,0,"");
         case 5->new CompactSpellArchiveScreen(this,context,bookId,school);
         case 6->new CompactAdvancementScreen(this,context,bookId,school);
         case 7->new CompactRelicLedgerScreen(this,context,bookId);
         case 8->new CompactFieldNotesScreen(this,context,bookId);
         case 9->new ObservedBestiaryScreen(context,bookId);
         case 10->new ArcaneCaseFilesScreen(context,bookId);
         case 11->new ResearchLeadsScreen(context,bookId);
         case 12->new PersonalPlacesScreen(context,bookId);
         case 13->new ExpeditionJourneyScreen(context,bookId);
         case 14->new ResearchContractsScreen(context,bookId);
         case 15->new PracticalTrialsScreen(context,bookId);
         case 16->new TrainingChamberScreen(context,bookId);
         case 17->new CooperativeContractsScreen(context,bookId);
         case 18->new MentorshipScreen(context,bookId);
         case 19->new BookStorageScreen(context,bookId);
         case 20->new SpellNotebookScreen(context,bookId);
         case 21->new SharedLibraryScreen(context,bookId);
         case 22->new OwnedAppraisalScreen(context,bookId);
         case 23->new ArtifactRestorationScreen(context,bookId);
         case 24->new GrimoireShowcaseScreen(context,bookId);
         case 25->new ResearchTrophiesScreen(context,bookId);
         case 26->new BuildPlanningScreen(this,bookId,context);
         default->null;
      };}

   @Override public boolean mouseDragged(double mx, double my, int button, double dragX, double dragY) {
      if(guideView&&draggingIndexNavigation&&button==0){indexNavigationOffset=GrimoireIndexNavigation.fromThumb(my/atlasScale()-atlasTop()-70-indexNavigationGrab);return true;}
      if (draggingAtlasScrollbar && button == 0) {
         AtlasScrollbar scrollbar = activeAtlasScrollbar();
         if (scrollbar != null) {
            setAtlasScrollFromThumb(scrollbar, my / atlasScale(), atlasScrollbarGrabOffset);
            return true;
         }
      }
      return super.mouseDragged(mx, my, button, dragX, dragY);
   }

   @Override public boolean mouseReleased(double mx, double my, int button) {
      if(button==0&&draggingIndexNavigation){draggingIndexNavigation=false;return true;}
      if (button == 0 && draggingAtlasScrollbar) {
         draggingAtlasScrollbar = false;
         return true;
      }
      return super.mouseReleased(mx, my, button);
   }

   @Override public boolean mouseScrolled(double mx, double my, double delta) {
      if (guideView) {
         float scale = atlasScale(); double ax = mx / scale, ay = my / scale;
         int x = atlasLeft(), y = atlasTop();
         var workspace=indexWorkspace();
         if(workspace.navigationWheel().contains(ax-x,ay-y)){
            if(delta!=0)indexNavigationOffset=GrimoireIndexNavigation.clamp(indexNavigationOffset+(delta<0?2:-2));return true;
         }
         if(workspace.content().contains(ax-x,ay-y)){
            AtlasScrollbar scrollbar = activeAtlasScrollbar();
            int visible = scrollbar == null ? 10 : scrollbar.visible();
            int size = scrollbar == null ? atlasSectionSize() : scrollbar.total();
            atlasScroll[atlasSection] = Math.max(0, Math.min(Math.max(0, size - visible), atlasScroll[atlasSection] + (delta < 0 ? 2 : -2)));
            return true;
         }
         return super.mouseScrolled(mx, my, delta);
      }
      else { float scale = bookScale(); mx /= scale; my /= scale; }
      if (inside(mx, my, left + 8, top + 10, 178, 48)) { changeSchool(delta < 0 ? 1 : -1); return true; }
      if (inside(mx, my, left + 10, top + 70, 180, 136)) { scroll = Math.max(0, Math.min(Math.max(0, spells.size() - 5), scroll + (delta < 0 ? 1 : -1))); return true; }
      return super.mouseScrolled(mx, my, delta);
   }

   private int atlasSectionSize() {
      if (atlasSection == 0) return schools.size();
      if (atlasSection == 2) return atlasLearned().size();
      if (atlasSection == 4) return villagerShop ? villagerOffers().size() : relicShop ? (relicReturns ? (relicReturnSlots
         ? slotReclamationEntries().size() : buybackEntries().size())
         : relicCommissions ? commissionOffers().size() : relicOffers().size()) : shopEntries().size();
      if (atlasSection == 5) return atlasArchiveEntries().size();
      if (atlasSection == 6) return 0;
      if (atlasSection == 7) return almanacPage == 0 ? IronSpellBridge.INSTANCE.candidateBooks().size()
         : almanacPage == 1 ? IronSpellBridge.INSTANCE.orbTypes().size()
         : almanacPage == 2 ? installedIntegrations().size() : ClientCompatibilitySync.snapshot(bookId).conflicts().size();
      if (atlasSection == 8) return fieldLedgerView ? ClientResearchLedgerSync.snapshot(bookId).entries().size()
         : fieldAdversaryView ? ClientArcaneAdversarySync.snapshot(bookId).entries().size()
         : ClientFieldResearchSync.snapshot(bookId).sites().size();
      if (atlasSection == 3) {
         int count = 0;
         for (ResourceLocation page : schools) for (GrimoireCatalog.Entry entry : GrimoireCatalog.entries(master, page)) if (entry.learned()) count++;
         return count;
      }
      if (atlasSection == 1) {
         return atlasSources().size();
      }
      return 0;
   }
   @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if(keyCode==org.lwjgl.glfw.GLFW.GLFW_KEY_F1){minecraft.setScreen(new GrimoireControlsScreen(this));return true;}
      if (hasControlDown() && keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F) {
         EditBox target = guideView ? atlasSection == 4 ? exchangeSearch : null : search;
         if (target != null && target.visible) { setFocused(target); target.setFocused(true); return true; }
      }
      if (!guideView && search != null && search.isFocused()) return super.keyPressed(keyCode, scanCode, modifiers);
      if (guideView && !showsAtlasElementSelector()) return super.keyPressed(keyCode, scanCode, modifiers);
      if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP) {
         changeSchool(-1); return true;
      }
      if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN) {
         changeSchool(1); return true;
      }
      if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_HOME && !schools.isEmpty()) {
         selectSchool(schools.get(0), "Opening first class..."); return true;
      }
      if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_END && !schools.isEmpty()) {
         selectSchool(schools.get(schools.size() - 1), "Opening last class..."); return true;
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }
   @Override public boolean isPauseScreen() { return false; }
}
