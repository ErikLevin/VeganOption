package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import squeek.veganoption.registry.RegistrationContext;

public class JutePlantBlock extends BushBlock implements BonemealableBlock {
  private static final MapCodec<BushBlock> CODEC = simpleCodec(p -> new JutePlantBlock());
  public static final int NUM_BOTTOM_STAGES = 6;
  public static final int NUM_TOP_STAGES = 5;
  public static final int NUM_GROWTH_STAGES = NUM_BOTTOM_STAGES + NUM_TOP_STAGES;
  public static final int GROWTH_STAGE_BOTTOM_WITH_TOP = NUM_GROWTH_STAGES;
  public static final float GROWTH_CHANCE_PER_UPDATETICK = 0.10f;

  public static final IntegerProperty GROWTH_STAGE =
      IntegerProperty.create("growth", 0, NUM_GROWTH_STAGES);

  public JutePlantBlock() {
    super(
        RegistrationContext.blockProperties()
            .mapColor(MapColor.PLANT)
            .replaceable()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XYZ)
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY)
            .randomTicks());
    registerDefaultState(getStateDefinition().any().setValue(GROWTH_STAGE, 0));
  }

  @Override
  protected VoxelShape getShape(
      BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
    float growthPercent = 1f;
    if (!hasTop(state)) {
      boolean isTop = isTop(state);
      int max = (isTop ? NUM_TOP_STAGES : NUM_BOTTOM_STAGES);
      int stage = state.getValue(GROWTH_STAGE);
      int individualStage = isTop ? stage - NUM_BOTTOM_STAGES : stage;
      growthPercent = (float) individualStage / max;
    }
    return Block.box(2, 0, 2, 14, 4 + growthPercent * 12, 14);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(GROWTH_STAGE);
  }

  public void deltaGrowth(Level level, BlockPos pos, BlockState state, int delta) {
    if (state.getBlock() != this) return;

    int oldGrowthStage = state.getValue(GROWTH_STAGE);

    if (hasTop(state)) {
      deltaGrowth(level, pos.above(), level.getBlockState(pos.above()), delta);
      return;
    }

    int newGrowthStage = oldGrowthStage + delta;

    if (isFullyGrown(newGrowthStage)) {
      level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
      level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      DoublePlantBlock.placeAt(level, Blocks.LARGE_FERN.defaultBlockState(), pos.below(), 3);
    } else {
      boolean isGrowingToTop = !isTop(oldGrowthStage) && isTop(newGrowthStage);
      if (!isGrowingToTop) {
        level.setBlockAndUpdate(pos, state.setValue(GROWTH_STAGE, newGrowthStage));
      } else if (level.getBlockState(pos.above()).isAir()) {
        level.setBlockAndUpdate(pos, state.setValue(GROWTH_STAGE, GROWTH_STAGE_BOTTOM_WITH_TOP));
        level.setBlockAndUpdate(
            pos.above(), defaultBlockState().setValue(GROWTH_STAGE, newGrowthStage));
      } else {
        newGrowthStage = Math.min(newGrowthStage, NUM_BOTTOM_STAGES);
        if (newGrowthStage != oldGrowthStage)
          level.setBlockAndUpdate(pos, state.setValue(GROWTH_STAGE, newGrowthStage));
      }
    }
  }

  public float getGrowthPercent(BlockGetter getter, BlockPos pos, BlockState state) {
    BlockState stateAbove = getter.getBlockState(pos.above());
    if (hasTop(state) && stateAbove.hasProperty(GROWTH_STAGE))
      return getGrowthPercent(getter, pos.above(), stateAbove);

    return (float) state.getValue(GROWTH_STAGE) / NUM_GROWTH_STAGES;
  }

  public static boolean isFullyGrown(int growthStage) {
    return growthStage >= NUM_GROWTH_STAGES;
  }

  public static boolean isFullyGrown(BlockState state) {
    return isFullyGrown(state.getValue(GROWTH_STAGE));
  }

  public static boolean isTop(int growthStage) {
    return growthStage >= NUM_BOTTOM_STAGES && growthStage != GROWTH_STAGE_BOTTOM_WITH_TOP;
  }

  public static boolean isTop(BlockState state) {
    return isTop(state.getValue(GROWTH_STAGE));
  }

  public static boolean hasTop(int growthStage) {
    return growthStage == GROWTH_STAGE_BOTTOM_WITH_TOP;
  }

  public static boolean hasTop(@NotNull BlockState state) {
    return state.hasProperty(GROWTH_STAGE) && hasTop(state.getValue(GROWTH_STAGE));
  }

  @Override
  protected void randomTick(
      BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    super.randomTick(state, level, pos, random);

    boolean shouldGrow = random.nextFloat() < GROWTH_CHANCE_PER_UPDATETICK;
    if (shouldGrow && !hasTop(state)) deltaGrowth(level, pos, state, 1);
  }

  @Override
  public MapCodec<BushBlock> codec() {
    return CODEC;
  }

  @Override
  protected boolean canSurvive(BlockState state, LevelReader reader, BlockPos pos) {
    if (state.getBlock() != this) return super.canSurvive(state, reader, pos);
    if (hasTop(state)) return reader.getBlockState(pos.above()).getBlock() == this;
    if (isTop(state)) return reader.getBlockState(pos.below()).getBlock() == this;
    return super.canSurvive(state, reader, pos);
  }

  @Override
  public boolean isValidBonemealTarget(LevelReader reader, BlockPos pos, BlockState state) {
    return true;
  }

  @Override
  public boolean isBonemealSuccess(
      Level level, RandomSource random, BlockPos pos, BlockState state) {
    return true;
  }

  @Override
  public void performBonemeal(
      ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
    int deltaGrowth = Mth.randomBetweenInclusive(random, 2, 5);
    deltaGrowth(level, pos, state, deltaGrowth);
  }

  /**
   * Tint source for the jute plant; registered from client code (the NeoForge-era
   * IPlantable/PlantType hook no longer exists, and item tints are data-driven in 26.2).
   */
  @Environment(EnvType.CLIENT)
  public static class ColorHandler implements BlockTintSource {
    @Override
    public int color(BlockState state) {
      return GrassColor.getDefaultColor();
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter getter, BlockPos pos) {
      if (getter == null || pos == null) return GrassColor.getDefaultColor();

      return BiomeColors.getAverageGrassColor(getter, pos);
    }
  }
}
