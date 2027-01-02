package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import com.blueeyespark.schoolequipment.gateway.GatewayRunestones;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="school_equipment_complements")
public final class GatewayManaRitual {
    public static final BooleanProperty CHARGED = BooleanProperty.create((String)"charged");
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty CHANNEL =
        net.minecraft.world.level.block.state.properties.IntegerProperty.create("channel",0,4);
    private static final Map<ServerLevel, Map<BlockPos, Pending>> ACTIVE = new HashMap<ServerLevel, Map<BlockPos, Pending>>();
    private static final int COST = 300;
    private static final int WIDTH_RADIUS = 2;
    private static final int PORTAL_HEIGHT = 6;
    private static final int DURATION = 120;
    private static final int[][] OFFSETS = new int[][]{{-7, 5}, {-8, -2}, {-5, -6}, {0, -8}, {5, -6}, {8, -2}, {7, 5}, {3, 8}, {-3, 8}};
    private static final String[] SCHOOLS = new String[]{"fire", "ice", "lightning", "holy", "evocation", "ender", "blood", "nature", "eldritch"};

    private GatewayManaRitual() {
    }

    /** Read-only preview for real ritual testing; never places or charges blocks. */
    static BlockPos firstPortalObstruction(ServerLevel level, BlockPos focus) {
        for (int dy = 1; dy <= PORTAL_HEIGHT; dy++) {
            for (int dx = -WIDTH_RADIUS; dx <= WIDTH_RADIUS; dx++) {
                BlockPos pos = focus.offset(dx, dy, 0);
                BlockState old = level.getBlockState(pos);
                if (!old.isAir() && !old.is(GatewayRunestones.GATEWAY_VEIL.get())) return pos;
            }
        }
        return null;
    }

    private static boolean portalSpaceFree(ServerLevel level, BlockPos focus) {
        return firstPortalObstruction(level, focus) == null;
    }

    /** Report only genuine runestone states at the nine canonical positions. */
    public static String inspection(ServerLevel level, BlockPos focus) {
        int ready = 0;
        StringBuilder missing = new StringBuilder();
        for (int i = 0; i < OFFSETS.length; i++) {
            int[] d = OFFSETS[i];
            BlockPos position = focus.offset(d[0], 2, d[1]);
            BlockState stone = level.getBlockState(position);
            Block required = ForgeRegistries.BLOCKS.getValue(
                    new ResourceLocation(GatewayRunestones.MODID, SCHOOLS[i] + "_runestone"));
            if (required != null && stone.getBlock() == required
                    && stone.hasProperty(GatewayRunestones.CHARGE)
                    && stone.getValue(GatewayRunestones.CHARGE) == 2) {
                ready++;
            } else {
                if (missing.length() > 0) missing.append(", ");
                missing.append(SCHOOLS[i]).append(" [")
                        .append(d[0]).append(",+2,").append(d[1]).append("]");
            }
        }
        BlockPos obstruction = firstPortalObstruction(level, focus);
        return "Gateway attunement: " + ready + "/9. Missing: "
                + (missing.length() == 0 ? "none" : missing)
                + ". Portal opening: " + (obstruction == null ? "clear"
                    : "blocked at " + obstruction.toShortString());
    }

    /** No portal-wide mutation without permission to edit the focus and
     * every actual veil position. Read-only inspection remains available.
     */
    static boolean canResetPortal(ServerPlayer player, ServerLevel level, BlockPos focus) {
        if (!player.mayInteract(level, focus)) return false;
        for (int dy = 1; dy <= 6; dy++)
            for (int dx = -2; dx <= 2; dx++) {
                BlockPos pos = focus.offset(dx, dy, 0);
                if (!level.hasChunkAt(pos)
                        || !level.getWorldBorder().isWithinBounds(pos)
                        || !player.mayInteract(level, pos)) return false;
            }
        return true;
    }

    @SubscribeEvent
    public static void focusInteraction(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        ServerLevel level = player2.serverLevel();
        BlockPos center = event.getPos();
        BlockState state = level.getBlockState(center);
        if (!state.is((Block)GatewayRunestones.MANA_FOCUS.get())) {
            return;
        }
        // A pedestal above the repurposed focus belongs to the Grimoire ritual.
        // Never interpret its clicks as a legacy dimension gateway reset.
        if (level.getBlockEntity(center.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile) {
            var ritualCenter = center.above();
            if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
            if (player2.getMainHandItem().getItem() instanceof ArcaneChalkItem) {
                ConvergenceChalkLayout.inspectFocus(player2, center, player2.isShiftKeyDown());
            } else if (player2.isShiftKeyDown() && com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.holdsStaff(player2)) {
                if (!player2.mayInteract(level, center)) {
                    event.setCancellationResult(InteractionResult.FAIL);
                    event.setCanceled(true);
                    return;
                }
                var result = com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.start(player2, ritualCenter);
                player2.displayClientMessage(Component.translatable("ritual.school_equipment_complements."
                    + result.name().toLowerCase(java.util.Locale.ROOT)), true);
                if (result == com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.Start.INVALID)
                    for (var issue : com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.diagnostics(level, ritualCenter))
                        player2.sendSystemMessage(issue);
            } else {
                player2.displayClientMessage(Component.literal(
                    "Convergence Mana Focus: four sneak-right-clicks with a staff, 150 mana each. Sneak-right-click with chalk to preview the optional floor circuit."), true);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()
                && !state.getValue(CHARGED)) {
            player2.displayClientMessage(Component.literal(
                "Realm gates are retired. Place the ritual's center pedestal directly above this Mana Focus."), true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        // Inspecting an altar is read-only, but resetting an active portal
        // mutates a 5x6 block area. Honor server spawn protection and
        // per-player building permissions before touching any veil block.
        if (player2.isShiftKeyDown() && state.getValue(CHARGED)
                && !canResetPortal(player2, level, center)) {
            player2.displayClientMessage(Component.literal(
                    "You cannot reset this Gateway in a protected area."), true);
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
            return;
        }
        if (player2.isShiftKeyDown() && ((Boolean)state.getValue((Property)CHARGED)).booleanValue()) {
            for (int dy = 1; dy <= 6; ++dy) {
                for (int dx = -2; dx <= 2; ++dx) {
                    BlockPos pos = center.offset(dx, dy, 0);
                    if (!level.getBlockState(pos).is((Block)GatewayRunestones.GATEWAY_VEIL.get())) continue;
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            level.setBlock(center, (BlockState)state.setValue((Property)CHARGED, (Comparable)Boolean.valueOf(false)), 3);
            player2.displayClientMessage((Component)Component.literal((String)"Gateway reset. Attuned school runes are preserved."), true);
        } else if (!((Boolean)state.getValue((Property)CHARGED)).booleanValue()) {
            player2.displayClientMessage(Component.literal(inspection(level, center)), false);
        } else {
            player2.displayClientMessage((Component)Component.literal((String)"The gateway is open. Sneak and right-click its focus to reset."), true);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onSpellCast(SpellOnCastEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player2 = (ServerPlayer)player;
        ServerLevel level = player2.serverLevel();
        BlockPos center = player2.blockPosition().below();
        BlockState focus = level.getBlockState(center);
        if (!focus.is((Block)GatewayRunestones.MANA_FOCUS.get())) {
            return;
        }
        if (level.getBlockEntity(center.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile) return;
        if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()) {
            player2.displayClientMessage(Component.literal("Realm gateway activation is archived. Use the Convergence Mana Focus beneath a ritual pedestal."),true);
            return;
        }
        if (((Boolean)focus.getValue((Property)CHARGED)).booleanValue()) {
            player2.displayClientMessage((Component)Component.literal((String)"The gateway is already open. Sneak and right-click the focus to reset."), true);
            return;
        }
        if (ACTIVE.computeIfAbsent(level, l -> new HashMap()).containsKey(center)) {
            return;
        }
        for (int i = 0; i < OFFSETS.length; ++i) {
            int[] d = OFFSETS[i];
            BlockState rune = level.getBlockState(center.offset(d[0], 2, d[1]));
            Block required = (Block)ForgeRegistries.BLOCKS.getValue(new ResourceLocation("school_equipment_complements", SCHOOLS[i] + "_runestone"));
            if (required != null && rune.getBlock() == required && rune.hasProperty((Property)GatewayRunestones.CHARGE) && (Integer)rune.getValue((Property)GatewayRunestones.CHARGE) == 2) continue;
            player2.displayClientMessage((Component)Component.literal((String)("Unattuned school: " + SCHOOLS[i] + ". Right-click the Mana Focus to inspect all nine.")), true);
            return;
        }
        if (!GatewayManaRitual.portalSpaceFree(level, center)) {
            player2.displayClientMessage((Component)Component.literal((String)"The central gate is obstructed; clear the opening before casting."), true);
            return;
        }
        // Check BEFORE consuming any mana. The ritual will construct a 5x6
        // veil after its animation and must not bypass protected ground.
        if (!canResetPortal(player2, level, center)) {
            player2.displayClientMessage(Component.literal(
                    "The Gateway ritual cannot create a portal in this protected area."), true);
            return;
        }
        if (!player2.getAbilities().instabuild) {
            MagicData data = MagicData.getPlayerMagicData((LivingEntity)player2);
            if (!Float.isFinite(data.getMana()) || data.getMana() < 300.0f) {
                player2.displayClientMessage((Component)Component.literal((String)"The convergence focus requires 300 additional mana."), true);
                return;
            }
            float before = data.getMana();
            data.setMana(before - 300.0f);
            if (data.getMana() > before - 300.0f) {
                player2.displayClientMessage((Component)Component.literal((String)"The mana transfer was rejected."), true);
                return;
            }
        }
        ACTIVE.get(level).put(center.immutable(), new Pending(player2.getUUID(), 0));
        player2.displayClientMessage((Component)Component.literal((String)"The ancient convergence ritual begins..."), true);
        level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0f, 0.8f);
    }

    private static BlockState expectedArchBlock(int x, int y) {
        if (Math.abs(x) == 3 && (y == 2 || y == 5))
            return Blocks.AMETHYST_BLOCK.defaultBlockState();
        if (y == 7 && x == 0)
            return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    }

    /**
     * A seven-wide arch frames the *existing* five-wide six-high veil.
     * Decorative frame generation is optional and never overwrites a world
     * block, other mod content, or an established player structure.
     */
    static boolean canCreateGatewayArch(ServerLevel level, BlockPos focus) {
        for (int y = 1; y <= 7; y++)
            for (int x = -3; x <= 3; x++) {
                if (Math.abs(x) != 3 && y != 7) continue;
                BlockPos pos = focus.offset(x, y, 0);
                if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                        || level.getBlockEntity(pos) != null) return false;
                BlockState state = level.getBlockState(pos);
                // A real Gateway arch persists when its veil is reset.
                // Existing identical frame material is safe to reuse, never
                // destroyed or duplicated on reactivation.
                if (!state.isAir() && !state.equals(expectedArchBlock(x, y)))
                    return false;
            }
        return true;
    }

    /** Construct only after all adjacent arch positions were validated. */
    private static boolean createGatewayArch(ServerLevel level, BlockPos focus) {
        if (!canCreateGatewayArch(level, focus)) return false;
        for (int y = 1; y <= 7; y++)
            for (int x = -3; x <= 3; x++) {
                if (Math.abs(x) != 3 && y != 7) continue;
                BlockPos piece = focus.offset(x, y, 0);
                if (level.getBlockState(piece).isAir())
                    level.setBlock(piece, expectedArchBlock(x, y), 3);
            }
        return true;
    }

    /** Nine school-specific visual voices join the real Gateway ritual. */
    static ParticleOptions schoolParticle(int school) {
        return switch (school) {
            case 0 -> ParticleTypes.FLAME;
            case 1 -> ParticleTypes.SNOWFLAKE;
            case 2 -> new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.48F, 0.55F, 1.0F), 0.8F);
            case 3 -> ParticleTypes.END_ROD;
            case 4 -> ParticleTypes.ENCHANT;
            case 5 -> ParticleTypes.PORTAL;
            case 6 -> ParticleTypes.CRIMSON_SPORE;
            case 7 -> ParticleTypes.HAPPY_VILLAGER;
            case 8 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 9 -> ParticleTypes.CLOUD; // Verified optional Wind school
            case 10 -> new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.51F,.81F,1F),.75F);
            case 11 -> new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F,.76F,.88F),.75F);
            case 12 -> new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.83F,.91F,.48F),.75F);
            default -> ParticleTypes.ENCHANT;
        };
    }

    /** Chalk ordinals differ from the historic Gateway ordering. Map by ID. */
    public static ParticleOptions particleForSchool(ResourceLocation school) {
        if (school == null) return ParticleTypes.ENCHANT;
        if (school.getNamespace().equals("wind_spellbooks") && school.getPath().equals("wind")) return schoolParticle(9);
        if (!school.getNamespace().equals("irons_spellbooks")) return ParticleTypes.ENCHANT;
        return schoolParticle(switch(school.getPath()) {
            case "fire" -> 0; case "ice" -> 1; case "lightning" -> 2; case "holy" -> 3;
            case "evocation" -> 4; case "ender" -> 5; case "blood" -> 6;
            case "nature" -> 7; case "eldritch" -> 8; default -> -1;
        });
    }

    private static void showSchoolConvergence(ServerLevel level, BlockPos focus, int ticks) {
        // Ten-tick pacing keeps particle traffic modest in a large modpack.
        if (ticks % 10 != 0) return;
        int unlocked = Math.min(SCHOOLS.length, 3 + (ticks / 30) * 2);
        for (int i = 0; i < unlocked; i++) {
            int[] rune = OFFSETS[i];
            double startX = focus.getX() + rune[0] + .5;
            double startY = focus.getY() + 3.0;
            double startZ = focus.getZ() + rune[1] + .5;
            double fraction = Math.min(.95, ticks / (double) DURATION);
            double x = startX + (focus.getX() + .5 - startX) * fraction;
            double z = startZ + (focus.getZ() + .5 - startZ) * fraction;
            double y = startY + (focus.getY() + 1.8 - startY) * fraction;
            level.sendParticles(schoolParticle(i), x, y, z, 2, .08, .12, .08, .002);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent e) {
        Level level;
        if (e.phase != TickEvent.Phase.END || !((level = e.level) instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()) {
            ACTIVE.remove(level2);
            return;
        }
        Map<BlockPos, Pending> pending = ACTIVE.get(level2);
        if (pending == null || pending.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<BlockPos, Pending>> it = pending.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Pending> en = it.next();
            BlockPos center = en.getKey();
            Pending p = en.getValue();
            if (!level2.getBlockState(center).is((Block)GatewayRunestones.MANA_FOCUS.get())) {
                it.remove();
                continue;
            }
            int t = p.ticks() + 1;
            if (t == 30 || t == 60 || t == 90) {
                level2.playSound(null, center, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.6f, 0.7f + (float)t / 120.0f);
                ServerPlayer owner = level2.getServer().getPlayerList().getPlayer(p.owner());
                if (owner != null) {
                    owner.displayClientMessage((Component)Component.literal((String)("Convergence: " + t * 100 / 120 + "%")), true);
                }
            }
            if (t % 4 == 0) {
                double angle = (double)t * Math.PI / 24.0;
                for (int i = 0; i < 9; ++i) {
                    double theta = angle + (double)(i * 2) * Math.PI / 9.0;
                    double radius = Math.max(0.5, 10.0 * (1.0 - (double)t / 120.0));
                    level2.sendParticles((ParticleOptions)ParticleTypes.ENCHANT, (double)center.getX() + 0.5 + radius * Math.cos(theta), (double)center.getY() + 1.1, (double)center.getZ() + 0.5 + radius * Math.sin(theta), 3, 0.15, 0.08, 0.15, 0.025);
                }
            }
            showSchoolConvergence(level2, center, t);
            if (t >= 120) {
                // The caster must still be online and allowed to build.
                // Permission or protected-claim state may change during the
                // six-second ritual; never use a stale startup check.
                ServerPlayer caster = level2.getServer().getPlayerList().getPlayer(p.owner());
                if (caster == null || caster.serverLevel() != level2
                        || !canResetPortal(caster, level2, center)) {
                    if (caster != null) caster.displayClientMessage(Component.literal(
                            "Convergence cancelled: Gateway access changed during the ritual."), false);
                    it.remove();
                    continue;
                }
                // Construction may change during the animation. Never open a partial or obstructed gate.
                if (!portalSpaceFree(level2, center) || !allSchoolsReady(level2, center)) {
                    level2.sendParticles(ParticleTypes.SMOKE, center.getX() + .5,
                            center.getY() + 1.4, center.getZ() + .5,
                            35, 1.1, .6, .8, .025);
                    ServerPlayer owner = level2.getServer().getPlayerList().getPlayer(p.owner());
                    if (owner != null) owner.displayClientMessage(Component.literal("The gateway changed during convergence. Restore its opening and school altars, then retry."), false);
                    it.remove();
                    continue;
                }
                boolean archBuilt = createGatewayArch(level2, center);
                BlockState state = level2.getBlockState(center);
                level2.setBlock(center, (BlockState)state.setValue((Property)CHARGED, (Comparable)Boolean.valueOf(true)), 3);
                for (int dy = 1; dy <= 6; ++dy) {
                    for (int dx = -2; dx <= 2; ++dx) {
                        BlockPos ppos = center.offset(dx, dy, 0);
                        if (!level2.getBlockState(ppos).isAir()) continue;
                        level2.setBlock(ppos, ((Block)GatewayRunestones.GATEWAY_VEIL.get()).defaultBlockState(), 3);
                    }
                }
                level2.sendParticles((ParticleOptions)ParticleTypes.END_ROD, (double)center.getX() + 0.5, (double)center.getY() + 1.4, (double)center.getZ() + 0.5, 120, 2.5, 1.0, 2.5, 0.2);
                level2.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.5f, 1.0f);
                ServerPlayer owner = level2.getServer().getPlayerList().getPlayer(p.owner());
                if (owner != null) {
                    owner.displayClientMessage(Component.literal(archBuilt
                            ? "The Gateway opens beneath its completed magical arch! Step through."
                            : "The Gateway opens! Adjacent blocks prevented a decorative arch; no terrain was replaced."), false);
                }
                it.remove();
                continue;
            }
            en.setValue(new Pending(p.owner(), t));
        }
    }

    private static boolean allSchoolsReady(ServerLevel level, BlockPos center) {
        for (int i = 0; i < OFFSETS.length; i++) {
            int[] offset = OFFSETS[i];
            BlockState stone = level.getBlockState(center.offset(offset[0], 2, offset[1]));
            Block required = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("school_equipment_complements", SCHOOLS[i] + "_runestone"));
            if (stone.getBlock() != required || !stone.hasProperty(GatewayRunestones.CHARGE)
                    || stone.getValue(GatewayRunestones.CHARGE) != 2) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    @SubscribeEvent
    public static void unloaded(net.minecraftforge.event.level.LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) ACTIVE.remove(level);
    }

    private record Pending(UUID owner, int ticks) {
    }

    public static final class FocusBlock
    extends Block {
        public FocusBlock() {
            super(BlockBehaviour.Properties.copy((BlockBehaviour)Blocks.SEA_LANTERN).strength(3.0f).lightLevel(s -> s.getValue(CHARGED) ? 15 : Math.min(15,2+4*s.getValue(CHANNEL))));
            this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)CHARGED, (Comparable)Boolean.valueOf(false)).setValue(CHANNEL,0));
        }

        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(new Property[]{CHARGED, CHANNEL});
        }

        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
            if(state.getValue(CHANNEL)==0)return;
            if(!com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.focusChanneling(level,pos.above()))
                level.setBlock(pos,state.setValue(CHANNEL,0),3);
            else level.scheduleTick(pos,this,10);
        }
    }

    public static final class VeilBlock
    extends Block {
        public VeilBlock() {
            super(BlockBehaviour.Properties.copy((BlockBehaviour)Blocks.NETHER_PORTAL).noCollission().noOcclusion().lightLevel(s -> 11).strength(-1.0f, 3600000.0f));
        }

        /** Subtle client-side dimension-gate shimmer at rest.
         * No ticking block entities, no network packets and no shader hooks;
         * Minecraft renders it only around nearby visible blocks.
         */
        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos,
                                net.minecraft.util.RandomSource random) {
            if (random.nextInt(12) != 0) return;
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + .45 + random.nextDouble() * .1;
            level.addParticle(random.nextBoolean() ? ParticleTypes.ENCHANT
                            : ParticleTypes.END_ROD,
                    x, y, z, (random.nextDouble() - .5) * .025,
                    .02 + random.nextDouble() * .03,
                    (random.nextDouble() - .5) * .018);
        }

        public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (!level.isClientSide && entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer)entity;
                GatewayDimensionTravel.onPortalCollision(player, pos);
            }
        }
    }
}
