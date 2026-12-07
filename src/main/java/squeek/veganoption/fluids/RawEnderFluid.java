package squeek.veganoption.fluids;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import squeek.veganoption.blocks.RawEnderBlock;

public abstract class RawEnderFluid extends FlowingFluid {
  private final Supplier<Fluid> still;
  private final Supplier<Fluid> flowing;
  private final Supplier<Item> bucket;
  private final int dropOff;

  protected RawEnderFluid(
      Supplier<Fluid> still, Supplier<Fluid> flowing, Supplier<Item> bucket, int dropOff) {
    this.still = still;
    this.flowing = flowing;
    this.bucket = bucket;
    this.dropOff = dropOff;
  }

  @Override
  public Item getBucket() {
    return bucket.get();
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return squeek.veganoption.content.modules.Ender.rawEnderBlock
        .get()
        .defaultBlockState()
        .setValue(LiquidBlock.LEVEL, 8 - state.getAmount() + (state.getValue(FALLING) ? 8 : 0))
        .setValue(RawEnderBlock.IS_SOURCE, state.isSource());
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return 5;
  }

  @Override
  protected boolean canBeReplacedWith(
      FluidState state, BlockGetter level, BlockPos pos, Fluid other, Direction direction) {
    return direction == Direction.DOWN;
  }

  @Override
  protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
    super.createFluidStateDefinition(builder);
    builder.add(LEVEL);
  }

  @Override
  public Fluid getFlowing() {
    return flowing.get();
  }

  @Override
  public Fluid getSource() {
    return still.get();
  }

  @Override
  protected boolean canConvertToSource(net.minecraft.server.level.ServerLevel level) {
    return false;
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return dropOff;
  }

  @Override
  protected int getSlopeFindDistance(LevelReader level) {
    return 4;
  }

  @Override
  protected void beforeDestroyingBlock(
      net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state) {
    net.minecraft.world.level.block.entity.BlockEntity blockEntity =
        state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
    net.minecraft.world.level.block.Block.dropResources(state, level, pos, blockEntity);
  }

  @Override
  protected float getExplosionResistance() {
    return 100.0F;
  }

  public static class Flowing extends RawEnderFluid {
    public Flowing(
        Supplier<Fluid> still, Supplier<Fluid> flowing, Supplier<Item> bucket, int dropOff) {
      super(still, flowing, bucket, dropOff);
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 1).setValue(FALLING, false));
    }

    @Override
    public int getAmount(FluidState state) {
      return state.getValue(LEVEL);
    }

    @Override
    public boolean isSource(FluidState state) {
      return false;
    }
  }

  public static class Still extends RawEnderFluid {
    public Still(
        Supplier<Fluid> still, Supplier<Fluid> flowing, Supplier<Item> bucket, int dropOff) {
      super(still, flowing, bucket, dropOff);
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 8).setValue(FALLING, false));
    }

    @Override
    public int getAmount(FluidState state) {
      return 8;
    }

    @Override
    public boolean isSource(FluidState state) {
      return true;
    }
  }
}
