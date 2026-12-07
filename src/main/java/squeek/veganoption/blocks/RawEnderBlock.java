package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import squeek.veganoption.content.modules.Ender;
import squeek.veganoption.registry.RegistrationContext;

public class RawEnderBlock extends LiquidBlock {
  private static final MapCodec<LiquidBlock> CODEC = simpleCodec(p -> new RawEnderBlock());
  public static final BooleanProperty IS_SOURCE = BooleanProperty.create("is_source");
  private final FlowingFluid fluid;
  private final List<FluidState> sourceStatesCache;
  private final List<FluidState> flowingStatesCache;
  private boolean fluidStateCachesInitialized = false;

  public RawEnderBlock() {
    super(
        (FlowingFluid) Ender.rawEnderStill.get(),
        RegistrationContext.blockProperties()
            .mapColor(MapColor.COLOR_BLACK)
            .replaceable()
            .noCollision()
            .randomTicks()
            .strength(100f)
            .lightLevel(state -> 3)
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid()
            .sound(SoundType.EMPTY));
    this.fluid = (FlowingFluid) Ender.rawEnderStill.get();
    registerDefaultState(getStateDefinition().any().setValue(IS_SOURCE, true).setValue(LEVEL, 0));
    sourceStatesCache = new ArrayList<>();
    flowingStatesCache = new ArrayList<>();
    for (int i = 0; i < 16; i++) {
      sourceStatesCache.add(null);
      flowingStatesCache.add(null);
    }
  }

  @Override
  public MapCodec<LiquidBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(LEVEL);
    builder.add(IS_SOURCE);
  }

  @Override
  protected FluidState getFluidState(BlockState blockState) {
    int level = blockState.getValue(LEVEL);
    boolean isSource = blockState.getValue(IS_SOURCE);

    if (!fluidStateCachesInitialized) initFluidStateCache();

    return isSource ? sourceStatesCache.get(level) : flowingStatesCache.get(level);
  }

  // LiquidBlock no longer exposes its fluid state cache (or an initFluidStateCache hook),
  // so this block maintains its own 16-state cache that also covers the IS_SOURCE property
  protected synchronized void initFluidStateCache() {
    if (!fluidStateCachesInitialized) {
      for (int i = 1; i < 9; i++) {
        flowingStatesCache.set(i - 1, fluid.getFlowing(9 - i, false));
        flowingStatesCache.set(i + 7, fluid.getFlowing(9 - i, true));
        sourceStatesCache.set(i - 1, fluid.getSource(false).setValue(FlowingFluid.LEVEL, 9 - i));
        sourceStatesCache.set(i + 7, fluid.getSource(true).setValue(FlowingFluid.LEVEL, 9 - i));
      }

      fluidStateCachesInitialized = true;
    }
  }
}
