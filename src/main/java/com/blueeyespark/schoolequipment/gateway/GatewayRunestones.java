package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.gateway.ArcaneGlyphBlock;
import com.blueeyespark.schoolequipment.gateway.GatewayManaRitual;
import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class GatewayRunestones {
    public static final String MODID = "school_equipment_complements";
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty PEDESTAL_LINKED = net.minecraft.world.level.block.state.properties.BooleanProperty.create("pedestal_linked");
    public static final IntegerProperty CHARGE = IntegerProperty.create((String)"charge", (int)0, (int)2);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, MODID);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_RUIN = FEATURES.register("forgotten_ruin", () -> new ForgottenRuinFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_CRYSTAL_CLUSTER = FEATURES.register("forgotten_crystal_cluster", () -> new ForgottenCrystalClusterFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_TREE = FEATURES.register("forgotten_tree", () -> new ForgottenTreeFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_CHAPEL = FEATURES.register("forgotten_chapel", () -> new ForgottenChapelFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_ACADEMY_SETTLEMENT = FEATURES.register("forgotten_academy_settlement", () -> new ForgottenAcademySettlementFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FORGOTTEN_SCHOOL_SANCTUARY = FEATURES.register("forgotten_school_sanctuary", () -> new ForgottenSchoolSanctuaryFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCKS, (String)"school_equipment_complements");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"school_equipment_complements");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    /** One stable block ID for addon schools discovered from the loaded pack.
     * Never eagerly register N blocks for optional mods that may be absent.
     */
    public static final RegistryObject<Block> ADDON_RUNESTONE =
            BLOCKS.register("addon_runestone", AddonRunestoneBlock::new);
    public static final RegistryObject<Item> ADDON_RUNESTONE_ITEM =
            ITEMS.register("addon_runestone", () -> new AddonRunestoneItem(
                    ADDON_RUNESTONE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<AddonRunestoneBlockEntity>> ADDON_RUNESTONE_ENTITY =
            BLOCK_ENTITIES.register("addon_runestone", () ->
                    BlockEntityType.Builder.of(AddonRunestoneBlockEntity::new,
                            ADDON_RUNESTONE.get()).build(null));
    /** Wind is explicitly verified against the owner's original
     * wind_spellbooks-1.20.1-1.0.3.jar, not inferred from a pack filename.
     * This OPTIONAL school is never a tenth mandatory Realm Gateway altar.
     */
    public static final RegistryObject<Block> WIND_RUNESTONE =
            BLOCKS.register("wind_runestone", () -> new Stone("wind"));
    public static final RegistryObject<Item> WIND_RUNESTONE_ITEM =
            ITEMS.register("wind_runestone", () -> new BlockItem(
                    WIND_RUNESTONE.get(), new Item.Properties()));
    public static final RegistryObject<Block> CHALK_MARK = BLOCKS.register("chalk_mark", ChalkMarkBlock::new);
    public static final RegistryObject<Block> SCHOOL_CHALK_INSCRIPTION = BLOCKS.register("school_chalk_inscription", SchoolChalkInscriptionBlock::new);
    public static final RegistryObject<BlockEntityType<SchoolChalkInscriptionBlockEntity>> SCHOOL_CHALK_ENTITY = BLOCK_ENTITIES.register("school_chalk_inscription", () -> BlockEntityType.Builder.of(SchoolChalkInscriptionBlockEntity::new, SCHOOL_CHALK_INSCRIPTION.get()).build(null));
    public static final RegistryObject<Item> ACADEMY_RECALL_SIGIL = ITEMS.register("academy_recall_sigil", () -> new AcademyRecallSigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> ARCANE_CHALK = ITEMS.register("arcane_chalk", () -> new ArcaneChalkItem(0));
    public static final RegistryObject<Item> ARCANE_BRUSH = ITEMS.register("arcane_brush", ArcaneBrushItem::new);
    public static final RegistryObject<Item> INFUSED_CHALK = ITEMS.register("infused_chalk", () -> new ArcaneChalkItem(1));
    public static final RegistryObject<Item> ANCIENT_CHALK = ITEMS.register("ancient_chalk", () -> new ArcaneChalkItem(2));
    public static final RegistryObject<Block> ARCANE_GLYPH = BLOCKS.register("arcane_glyph", ArcaneGlyphBlock::new);
    public static final RegistryObject<Item> ARCANE_GLYPH_ITEM = ITEMS.register("arcane_glyph", () -> new BlockItem((Block)ARCANE_GLYPH.get(), new Item.Properties()));
    public static final RegistryObject<Block> GATEWAY_VEIL = BLOCKS.register("gateway_veil", GatewayManaRitual.VeilBlock::new);
    public static final RegistryObject<Block> MANA_FOCUS = BLOCKS.register("gateway_mana_focus", GatewayManaRitual.FocusBlock::new);
    public static final RegistryObject<Item> MANA_FOCUS_ITEM = ITEMS.register("gateway_mana_focus", () -> new BlockItem((Block)MANA_FOCUS.get(), new Item.Properties()));
    public static final RegistryObject<Item> ELDRITCH_RUNE = ITEMS.register("eldritch_rune", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }

    private GatewayRunestones() {
    }

    static {
        // Utility stones are not schools. Their stable IDs correspond to the
        // three real Iron rune items, and they require a matching pedestal.
        for (String utility : java.util.List.of("arcane", "cooldown", "protection")) {
            RegistryObject<Block> block = BLOCKS.register(utility + "_runestone", () -> new Stone(utility));
            ITEMS.register(utility + "_runestone", () -> new BlockItem(block.get(), new Item.Properties()));
        }
        for (ResourceLocation schoolId : SchoolFeatureRegistry.legacySchools()) {
            String school = schoolId.getPath();
            RegistryObject block = BLOCKS.register(school + "_runestone", () -> new Stone(school));
            ITEMS.register(school + "_runestone", () -> new BlockItem((Block)block.get(), new Item.Properties()));
        }
    }

    public static final class Stone
    extends Block {
        private final String school;

        public Stone(String school) {
            super(BlockBehaviour.Properties.copy((BlockBehaviour)Blocks.POLISHED_DEEPSLATE).lightLevel(state -> switch ((Integer)state.getValue((Property)CHARGE)) {
                case 1 -> 7;
                case 2 -> 15;
                default -> 0;
            }));
            this.school = school;
            this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)CHARGE, (Comparable)Integer.valueOf(0)).setValue(PEDESTAL_LINKED, false));
        }

        /**
         * Full-powered stones have a restrained school-specific shimmer.
         * Client-side only: no extra entities, server ticks or network sync.
         * The original approved nine runestone textures are not changed.
         */
        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos,
                                net.minecraft.util.RandomSource random) {
            int charge = state.getValue(CHARGE);
            if (charge == 0 || random.nextInt(charge == 2 ? 13 : 25) != 0)
                return;
            int schoolId = switch (school) {
                case "fire" -> 0;
                case "ice" -> 1;
                case "lightning" -> 2;
                case "holy" -> 3;
                case "blood" -> 6;
                case "evocation" -> 4;
                case "ender" -> 5;
                case "nature" -> 7;
                case "eldritch" -> 8;
                case "wind" -> 9;
                case "arcane" -> 10;
                case "cooldown" -> 11;
                case "protection" -> 12;
                default -> -1;
            };
            if (schoolId < 0) return;
            level.addParticle(GatewayManaRitual.schoolParticle(schoolId),
                    pos.getX() + .25 + random.nextDouble() * .5,
                    pos.getY() + 1.05,
                    pos.getZ() + .25 + random.nextDouble() * .5,
                    0, .018, 0);
        }

        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(new Property[]{CHARGE, PEDESTAL_LINKED});
        }

        @Override
        public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
            super.onPlace(state, level, pos, oldState, moving);
            if (!level.isClientSide && !oldState.is(this)) level.scheduleTick(pos, this, 5);
        }

        @Override
        public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
            super.neighborChanged(state, level, pos, neighbor, from, moving);
            if (!level.isClientSide && from.equals(pos.above())) level.scheduleTick(pos, this, 1);
        }

        @Override
        public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos,
                         net.minecraft.util.RandomSource random) {
            if (level.getBlockEntity(pos.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile pedestal) {
                int charge = matchesRune(pedestal.getHeldItem()) ? 2 : 0;
                if (state.getValue(CHARGE) != charge || !state.getValue(PEDESTAL_LINKED))
                    level.setBlock(pos, state.setValue(CHARGE, charge).setValue(PEDESTAL_LINKED, true), 3);
                level.scheduleTick(pos, this, 10);
            } else if (state.getValue(PEDESTAL_LINKED)) {
                level.setBlock(pos, state.setValue(CHARGE, 0).setValue(PEDESTAL_LINKED, false), 3);
            }
        }

        /** Exact native item identity, shared by the glow and ritual validation. */
        public String runePath() { return school + "_rune"; }
        private boolean utility() { return school.equals("arcane") || school.equals("cooldown") || school.equals("protection"); }

        public boolean matchesRune(ItemStack held) {
            if (held.isEmpty()) return false;
            ResourceLocation expected = new ResourceLocation(
                this.school.equals("eldritch") ? MODID : this.school.equals("wind") ? "wind_spellbooks" : "irons_spellbooks",
                this.school + "_rune");
            return expected.equals(ForgeRegistries.ITEMS.getKey(held.getItem()));
        }

        /** Bounded server-owned attunement: never changes other altars. */
        static void attuneOnlyClicked(Level level, BlockPos pos, BlockState state) {
            if (!state.hasProperty(CHARGE) || state.getValue(CHARGE) >= 2) return;
            level.setBlock(pos, state.setValue(CHARGE, 2), 3);
        }

        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (level.getBlockEntity(pos.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile)
                return InteractionResult.PASS;
            // The three utility supports are reactive only, never consumed as
            // one-shot legacy Gateway offerings.
            if (utility()) return InteractionResult.PASS;
            // Outside the archived Realm, new direct one-shot offerings are
            // disabled. All normal Overworld stones react to their pedestal.
            if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()
                    && !level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM))
                return InteractionResult.PASS;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty() && player.isShiftKeyDown()
                    && player instanceof net.minecraft.server.level.ServerPlayer caster
                    && level instanceof net.minecraft.server.level.ServerLevel server
                    && ForgottenSanctuaryTrial.attempt(server, pos, state, caster, school))
                return InteractionResult.CONSUME;
            if (!matchesRune(held)) {
                return InteractionResult.PASS;
            }
            if ((Integer)state.getValue((Property)CHARGE) >= 2) {
                return InteractionResult.sidedSuccess((boolean)level.isClientSide);
            }
            // Charging a block is a real world mutation. Checking this before
            // the offering is consumed protects other players' runestones and
            // avoids charging forbidden altar locations on servers.
            if (!player.mayInteract(level, pos)
                    || !player.mayUseItemAt(pos, hit.getDirection(), held)) {
                if (!level.isClientSide) player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                            "You cannot attune a runestone in this protected location."), true);
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                // Each offering empowers only the stone actually clicked.
                // The old 49x49x25 area scan could charge other players'
                // runestones for free, mutate unrelated rituals, and stall
                // servers with tens of thousands of block reads per click.
                attuneOnlyClicked(level, pos, state);
                if (level instanceof net.minecraft.server.level.ServerLevel server) {
                    server.sendParticles(GatewayManaRitual.schoolParticle(switch (school) {
                        case "fire" -> 0;
                        case "ice" -> 1;
                        case "lightning" -> 2;
                        case "holy" -> 3;
                        case "evocation" -> 4;
                        case "ender" -> 5;
                        case "blood" -> 6;
                        case "nature" -> 7;
                        case "wind" -> 9;
                case "arcane" -> 10;
                case "cooldown" -> 11;
                case "protection" -> 12;
                        default -> 8;
                    }), pos.getX() + .5, pos.getY() + 1.05, pos.getZ() + .5,
                        12, .25, .12, .25, .03);
                }
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess((boolean)level.isClientSide);
        }
    }
}
