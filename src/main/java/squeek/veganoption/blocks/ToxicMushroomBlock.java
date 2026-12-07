package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ToxicMushroomBlock extends MushroomBlock {
  private static final MapCodec<MushroomBlock> CODEC = simpleCodec(ToxicMushroomBlock::new);
  protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

  public ToxicMushroomBlock(Properties props) {
    super(null, props);
  }

  // randomTick is no longer overridden: the old override delegated to
  // Blocks.RED_MUSHROOM.randomTick (red-mushroom spread logic), which is now inherited
  // directly from MushroomBlock and operates on this block's state via virtual dispatch.
  // The canSurvive override (delegating to Blocks.RED_MUSHROOM) is likewise redundant.

  @Override
  protected VoxelShape getShape(
      BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
    // Copied from MushroomBlock
    return state.isSolidRender();
  }

  @Override
  public MapCodec<MushroomBlock> codec() {
    return CODEC;
  }

  @Override
  public boolean growMushroom(
      ServerLevel pLevel, BlockPos pPos, BlockState pState, RandomSource pRandom) {
    return false;
  }

  @Override
  public boolean isValidBonemealTarget(LevelReader pLevel, BlockPos pPos, BlockState pState) {
    return false;
  }

  @Override
  public boolean isBonemealSuccess(
      Level pLevel, RandomSource pRandom, BlockPos pPos, BlockState pState) {
    return false;
  }

  @Override
  public void performBonemeal(
      ServerLevel pLevel, RandomSource pRandom, BlockPos pPos, BlockState pState) {
    // no op
  }
}
