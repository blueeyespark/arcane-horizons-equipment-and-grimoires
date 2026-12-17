package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ChalkMarkBlock extends Block {
    public static final IntegerProperty SCHOOL = IntegerProperty.create("school", 0, 8);
    public static final EnumProperty<ChalkStroke> STROKE = EnumProperty.create("stroke", ChalkStroke.class);
    // The model stays paper-thin, but the selection shape must be usable:
    // 0.125 *pixels* was almost impossible to target with a chalk tool.
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public ChalkMarkBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.WHITE_CARPET)
                .noCollission().noOcclusion().instabreak());
        registerDefaultState(stateDefinition.any()
                .setValue(SCHOOL, 0)
                .setValue(STROKE, ChalkStroke.GLYPH)
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    /** Inspect a glyph by hand, not by holding the chalk item. */
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide && level instanceof ServerLevel server) {
            ChalkRitualPattern.Pattern pattern = ChalkRitualPattern.Pattern.forCenter(state);
            if (pattern == null) {
                player.displayClientMessage(Component.literal(
                    "Inspect a central Evocation or Nature glyph to examine its ritual."), true);
            } else {
                ChalkRitualPattern.Inspection result =
                    ChalkRitualPattern.inspect(server, pos, pattern);
                if (result.complete()) {
                    boolean catalystReady = switch (pattern) {
                        case CONVERGENCE_WARD -> player.getOffhandItem().is(Items.AMETHYST_SHARD);
                        case RESTORATION_BLOOM -> player.getOffhandItem().is(Items.EMERALD);
                    };
                    if (catalystReady && player instanceof ServerPlayer caster) {
                        ChalkConvergenceWard.attempt(server, pos, caster, pattern);
                        return InteractionResult.CONSUME;
                    }
                    String catalystName = pattern == ChalkRitualPattern.Pattern.CONVERGENCE_WARD
                        ? "an amethyst shard (75 mana)" : "an emerald (90 mana)";
                    player.displayClientMessage(Component.literal(
                        pattern.displayName() + " is complete. Put " + catalystName
                        + " in your offhand and inspect again to activate."), false);
                    server.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5,
                        pos.getY() + 0.3, pos.getZ() + 0.5, 32, 1.0, 0.15, 1.0, 0.05);
                    server.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.BLOCKS, 1.0F, 1.1F);
                } else {
                    ChalkRitualPattern.showPreview(server, pos, pattern);
                    player.displayClientMessage(Component.literal(
                        ChalkRitualPattern.guide(pattern)), false);
                    player.displayClientMessage(Component.literal(
                        pattern.displayName() + " integrity " + result.correct() + "/"
                        + result.required() + ". Missing: "
                        + String.join("; ", result.missing())), false);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SCHOOL, STROKE, HorizontalDirectionalBlock.FACING);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level,
                                        BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportRigidBlock(level, pos.below());
    }

    @Override public BlockState updateShape(BlockState state, Direction direction,
                                             BlockState neighbor, LevelAccessor level,
                                             BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }
}
