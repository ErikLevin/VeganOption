package squeek.veganoption.fluids;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * A generic flowing fluid, mirroring the shape of the NeoForge BaseFlowingFluid this project was
 * originally written against.
 */
public abstract class ModFlowingFluid extends FlowingFluid {
  private final Properties properties;

  protected ModFlowingFluid(Properties properties) {
    this.properties = properties;
  }

  public Properties getProperties() {
    return properties;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return properties
        .block
        .get()
        .defaultBlockState()
        .setValue(LiquidBlock.LEVEL, 8 - state.getAmount() + (state.getValue(FALLING) ? 8 : 0));
  }

  @Override
  public Fluid getFlowing() {
    return properties.flowing.get();
  }

  @Override
  public Fluid getSource() {
    return properties.still.get();
  }

  @Override
  protected boolean canConvertToSource(ServerLevel level) {
    return properties.canConvertToSource;
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return properties.dropOff;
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
  public int getTickDelay(net.minecraft.world.level.LevelReader level) {
    return properties.tickDelay;
  }

  @Override
  public net.minecraft.world.item.Item getBucket() {
    return properties.bucket.get();
  }

  @Override
  protected boolean canBeReplacedWith(
      FluidState state,
      net.minecraft.world.level.BlockGetter level,
      BlockPos pos,
      Fluid other,
      net.minecraft.core.Direction direction) {
    return direction == net.minecraft.core.Direction.DOWN;
  }

  public static class Properties {
    final Supplier<Fluid> still;
    final Supplier<Fluid> flowing;
    final Supplier<LiquidBlock> block;
    Supplier<net.minecraft.world.item.Item> bucket = () -> net.minecraft.world.item.Items.AIR;
    int dropOff = 1;
    boolean canConvertToSource = false;
    int tickDelay = 5;

    public Properties(Supplier<Fluid> still, Supplier<Fluid> flowing, Supplier<LiquidBlock> block) {
      this.still = still;
      this.flowing = flowing;
      this.block = block;
    }

    public Properties bucket(Supplier<net.minecraft.world.item.Item> bucket) {
      this.bucket = bucket;
      return this;
    }

    public Properties slopeAmount(int dropOff) {
      this.dropOff = dropOff;
      return this;
    }

    public Properties canConvertToSource(boolean canConvertToSource) {
      this.canConvertToSource = canConvertToSource;
      return this;
    }

    public Properties tickDelay(int tickDelay) {
      this.tickDelay = tickDelay;
      return this;
    }
  }

  @Override
  protected float getExplosionResistance() {
    return 100.0F;
  }

  public static class Flowing extends ModFlowingFluid {
    public Flowing(Properties properties) {
      super(properties);
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 1).setValue(FALLING, false));
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
      super.createFluidStateDefinition(builder);
      builder.add(LEVEL);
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

  public static class Source extends ModFlowingFluid {
    public Source(Properties properties) {
      super(properties);
      registerDefaultState(getStateDefinition().any().setValue(LEVEL, 8).setValue(FALLING, false));
    }

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
      super.createFluidStateDefinition(builder);
      builder.add(LEVEL);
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
