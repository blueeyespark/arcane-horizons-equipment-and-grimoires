package com.blueeyespark.schoolequipment;

import com.blueeyespark.schoolequipment.bridge.BookSchoolHints;
import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.command.ArcaneHorizonsCommands;
import com.blueeyespark.schoolequipment.command.GrimoireAdminCommands;
import com.blueeyespark.schoolequipment.command.FieldResearchCommands;
import com.blueeyespark.schoolequipment.command.InsightCommands;
import com.blueeyespark.schoolequipment.command.LoadoutProfileCommands;
import com.blueeyespark.schoolequipment.command.ResearchCompatibilityCommands;
import com.blueeyespark.schoolequipment.command.ResearchLedgerCommands;
import com.blueeyespark.schoolequipment.command.ArcaneAdversaryCommands;
import com.blueeyespark.schoolequipment.compat.AddonCompatibility;
import com.blueeyespark.schoolequipment.compat.CastingCompatibility;
import com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile;
import com.blueeyespark.schoolequipment.compat.CompatibilityPolicyDefinitions;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.item.ArmorTooltipEvents;
import com.blueeyespark.schoolequipment.grimoire.GrimoireMasteryEvents;
import com.blueeyespark.schoolequipment.grimoire.GrimoireValidation;
import com.blueeyespark.schoolequipment.research.FieldResearchEvents;
import com.blueeyespark.schoolequipment.research.FieldResearchDefinitions;
import com.blueeyespark.schoolequipment.research.ResearchLedgerEvents;
import com.blueeyespark.schoolequipment.adversary.ArcaneAdversaryEvents;
import com.blueeyespark.schoolequipment.compat.AddonDiscoveryAdvancements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.blueeyespark.schoolequipment.item.SlotUpgradeTradeEvents;
import com.blueeyespark.schoolequipment.network.ArcaneHorizonsNetwork;
import com.blueeyespark.schoolequipment.registry.ModCreativeTabs;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.registry.ModRecipes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

@Mod("school_equipment_complements")
public final class ArcaneHorizons {
   public static final String MODID = "school_equipment_complements";
   private static final Logger LOGGER = LoggerFactory.getLogger("Arcane Horizons");

   public ArcaneHorizons() {
      IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
      com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy.register(bus);
      com.blueeyespark.schoolequipment.policy.PackControlPolicy.register();
      ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ArcaneHorizonsConfig.SPEC);
      ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT,
          com.blueeyespark.schoolequipment.config.ClientPresentationConfig.SPEC,
          com.blueeyespark.schoolequipment.config.ClientPresentationConfig.FILE);
      ModItems.ITEMS.register(bus);
      com.blueeyespark.schoolequipment.gateway.GatewayRunestones.register(bus);
      com.blueeyespark.schoolequipment.registry.ArchiveMenus.TYPES.register(bus);
      com.blueeyespark.schoolequipment.research.training.TrainingEntities.TYPES.register(bus);
      ModRecipes.SERIALIZERS.register(bus);
      ModRecipes.TYPES.register(bus);
      com.blueeyespark.schoolequipment.registry.ModLootEntries.TYPES.register(bus);
      ModCreativeTabs.register(bus);
      bus.addListener(this::commonSetup);
      ArcaneHorizonsNetwork.register();
      BookSchoolHints.registerDefaults();
      MinecraftForge.EVENT_BUS.addListener(this::serverStarted);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.gateway.AcademyLivingLibrary::levelTick);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.gateway.AcademyLivingLibrary::onInteract);
      MinecraftForge.EVENT_BUS.addListener(this::commands);
      // Native Iron configuration must resolve addon schools before our cached census.
      MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, this::datapackSync);
      MinecraftForge.EVENT_BUS.addListener(this::addReloadListeners);
      MinecraftForge.EVENT_BUS.addListener(ArmorTooltipEvents::initialize);
      MinecraftForge.EVENT_BUS.addListener(ArmorTooltipEvents::label);
      MinecraftForge.EVENT_BUS.addListener(SlotUpgradeTradeEvents::addTrades);
      MinecraftForge.EVENT_BUS.addListener(GrimoireMasteryEvents::onSpellCast);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.gateway.SanctuarySpellProof::onSpellCast);
      MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, GrimoireMasteryEvents::onSpellPreCast);
      MinecraftForge.EVENT_BUS.addListener(GrimoireMasteryEvents::playerLoggedOut);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind::playerTick);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind::playerCloned);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::playerTick);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::livingDeath);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::crafted);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::pickedUp);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::serverTick);
      MinecraftForge.EVENT_BUS.addListener(FieldResearchEvents::playerLoggedOut);
      MinecraftForge.EVENT_BUS.addListener(ResearchLedgerEvents::crafted);
      MinecraftForge.EVENT_BUS.addListener(com.blueeyespark.schoolequipment.research.ContractEquipmentEvents::playerTick);
      MinecraftForge.EVENT_BUS.addListener(ArcaneAdversaryEvents::joined);
      MinecraftForge.EVENT_BUS.addListener(ArcaneAdversaryEvents::damaged);
      MinecraftForge.EVENT_BUS.addListener(ArcaneAdversaryEvents::died);
      MinecraftForge.EVENT_BUS.addListener(AddonDiscoveryAdvancements::joined);
      MinecraftForge.EVENT_BUS.register(CastingCompatibility.class);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         AddonCompatibility.check();
         CastingCompatibility.configureOptionalAddons();
      });
   }

   private void serverStarted(ServerStartedEvent event) {
      // Re-apply after every addon has completed common setup and loaded its own settings.
      CastingCompatibility.configureOptionalAddons();
      IronSpellBridge.INSTANCE.refresh(event.getServer().registryAccess());
      logCompatibilityCensus();
      var schoolCoverage = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry.discovered();
      long pendingGlyphs = schoolCoverage.stream().filter(school -> !school.hasChalkGlyph()).count();
      LOGGER.info("Arcane Horizons magic school features: {} registered identities, {} implemented legacy glyphs, {} addon schools discovered but still awaiting unique artwork and rituals.",
         schoolCoverage.size(), schoolCoverage.size() - pendingGlyphs, pendingGlyphs);
      for (String problem : GrimoireValidation.check()) LOGGER.warn("Master Grimoire validation: {}", problem);
   }

   private void datapackSync(OnDatapackSyncEvent event) {
      IronSpellBridge.INSTANCE.refresh(event.getPlayerList().getServer().registryAccess());
   }

   private void commands(RegisterCommandsEvent event) {
      ArcaneHorizonsCommands.register(event);
      com.blueeyespark.schoolequipment.command.AcademyCommands.register(event);
      GrimoireAdminCommands.register(event);
      InsightCommands.register(event);
      LoadoutProfileCommands.register(event);
      FieldResearchCommands.register(event);
      ResearchCompatibilityCommands.register(event);
      ResearchLedgerCommands.register(event);
      ArcaneAdversaryCommands.register(event);
   }

   private void addReloadListeners(AddReloadListenerEvent event) {
      event.addListener(FieldResearchDefinitions.INSTANCE);
      event.addListener(com.blueeyespark.schoolequipment.gateway.ChalkRitualDefinitions.INSTANCE);
      event.addListener(com.blueeyespark.schoolequipment.research.ResearchContractDefinitions.INSTANCE);
      event.addListener(com.blueeyespark.schoolequipment.research.ResearchLeadDefinitions.INSTANCE);
      event.addListener(com.blueeyespark.schoolequipment.research.CaseFileDefinitions.INSTANCE);
      event.addListener(com.blueeyespark.schoolequipment.grimoire.AcquisitionHintDefinitions.INSTANCE);
      event.addListener(CompatibilityPolicyDefinitions.INSTANCE);
   }

   private void logCompatibilityCensus() {
      IronSpellBridge bridge = IronSpellBridge.INSTANCE;
      LOGGER.info("Master Grimoire compatibility census: {} schools, {} enabled spells from {} namespaces, {} candidate books/containers, {} registered orb types, adaptive orb tier {}",
         bridge.schools().size(), bridge.spellCount(), bridge.spellsByNamespace().size(), bridge.candidateBooks().size(), bridge.orbTypes().size(), AdaptiveBalanceProfile.orbTier());
      if (!bridge.rejectedSpells().isEmpty() || !bridge.rejectedItems().isEmpty()) {
         LOGGER.warn("Master Grimoire safely rejected {} malformed spells and {} unreadable candidate items; run /arcanehorizons compat for details",
            bridge.rejectedSpells().size(), bridge.rejectedItems().size());
      }
   }
}
