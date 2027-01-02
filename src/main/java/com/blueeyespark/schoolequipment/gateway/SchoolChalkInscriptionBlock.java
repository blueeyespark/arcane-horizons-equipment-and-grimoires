package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Separate from historical chalk_mark to protect serialized index 0..8. */
public final class SchoolChalkInscriptionBlock extends BaseEntityBlock {
    // Match standard floor chalk's one-pixel selection surface, without
    // adding collisions or thickening its rendered magical ink.
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NATIVE_GLYPH =
        net.minecraft.world.level.block.state.properties.BooleanProperty.create("native_glyph");

    public SchoolChalkInscriptionBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.WHITE_CARPET)
                .noCollission().noOcclusion().instabreak());
        registerDefaultState(stateDefinition.any().setValue(NATIVE_GLYPH,false));
    }

    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(NATIVE_GLYPH);
    }

    @Override public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SchoolChalkInscriptionBlockEntity mark)
            mark.refreshGlyph();
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SchoolChalkInscriptionBlockEntity(pos, state);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level,
                                         BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportRigidBlock(level, pos.below());
    }

    @Override public BlockState updateShape(BlockState state, Direction direction,
            BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SchoolChalkInscriptionBlockEntity mark) {
            player.displayClientMessage(Component.literal("Inscribed school: " + mark.schoolId()
                + (com.blueeyespark.schoolequipment.school.AddonRuneCatalog.supports(mark.schoolId()) ? " (native rune stencil)." : " (generic inscription; no verified native rune).")), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
