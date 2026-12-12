package com.blueeyespark.schoolequipment.gateway;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelReader;

/** Original, thin, no-collision arcane decal rendered above existing floor blocks. */
public final class ArcaneGlyphBlock extends Block {
 public static final IntegerProperty TILE=IntegerProperty.create("tile",0,360);
 private static final VoxelShape SHAPE=Block.box(0,0,0,16,0.1,16);
 public ArcaneGlyphBlock(){
   super(BlockBehaviour.Properties.copy(Blocks.PURPLE_STAINED_GLASS)
      .noCollission().noOcclusion().instabreak());
   registerDefaultState(stateDefinition.any().setValue(TILE,0));
 }
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(TILE);}
 @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return SHAPE;}
 @Override public boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
   return !level.getBlockState(pos.below()).isAir();
 }
}