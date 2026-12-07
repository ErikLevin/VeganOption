package squeek.veganoption.blocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import squeek.veganoption.helpers.BlockHelper;
import squeek.veganoption.helpers.ColorHelper;
import squeek.veganoption.helpers.MiscHelper;
import squeek.veganoption.registry.RegistrationContext;

public class RettableBlock extends HayBlock {
  private static final MapCodec<HayBlock> CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(
                  BuiltInRegistries.ITEM
                      .byNameCodec()
                      .fieldOf("retted_item")
                      .forGetter(b -> ((RettableBlock) b).getRettedItem()),
                  Codec.INT
                      .fieldOf("min_retted_item_drops")
                      .forGetter(b -> ((RettableBlock) b).getMinRettedItemDrops()),
                  Codec.INT
                      .fieldOf("max_retted_item_drops")
                      .forGetter(b -> ((RettableBlock) b).getMaxRettedItemDrops()),
                  propertiesCodec())
              .apply(
                  i,
                  (item, minDrops, maxDrops, properties) ->
                      (HayBlock) new RettableBlock(() -> item, minDrops, maxDrops)));
  public static final int MAX_RETTING_STAGES = 3;
  public static final IntegerProperty STAGE =
      IntegerProperty.create("retting_stage", 0, MAX_RETTING_STAGES);

  private Supplier<Item> rettedItemSupplier;
  private int minRettedItemDrops;
  private int maxRettedItemDrops;

  public RettableBlock(
      Supplier<Item> rettedItemSupplier, int minRettedItemDrops, int maxRettedItemDrops) {
    super(
        RegistrationContext.blockProperties()
            .sound(SoundType.GRASS)
            .strength(0.5f)
            .randomTicks()
            .mapColor(MapColor.COLOR_GREEN));
    this.rettedItemSupplier = rettedItemSupplier;
    this.minRettedItemDrops = minRettedItemDrops;
    this.maxRettedItemDrops = maxRettedItemDrops;
    registerDefaultState(getStateDefinition().any().setValue(STAGE, 0));
  }

  @Override
  public MapCodec<HayBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(STAGE);
    super.createBlockStateDefinition(builder);
  }

  public Item getRettedItem() {
    return rettedItemSupplier.get();
  }

  public int getMinRettedItemDrops() {
    return minRettedItemDrops;
  }

  public int getMaxRettedItemDrops() {
    return maxRettedItemDrops;
  }

  @Override
  protected void randomTick(
      BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    super.randomTick(state, level, pos, random);
    if (canRet(level, pos) && !isRetted(level, pos)) deltaRettingStage(level, pos, 1);
  }

  public void finishRetting(Level level, BlockPos pos) {}

  public boolean canRet(Level level, BlockPos pos) {
    return BlockHelper.isAdjacentToOrCoveredInWater(level, pos);
  }

  public static boolean isRetted(int stage) {
    return stage >= MAX_RETTING_STAGES;
  }

  public static boolean isRetted(BlockState state) {
    return isRetted(state.getValue(STAGE));
  }

  public static boolean isRetted(BlockGetter getter, BlockPos pos) {
    return isRetted(getter.getBlockState(pos));
  }

  public void deltaRettingStage(Level level, BlockPos pos, int deltaRetting) {
    setRettingStage(level, pos, level.getBlockState(pos).getValue(STAGE) + deltaRetting);
  }

  public void setRettingStage(Level level, BlockPos pos, int rettingStage) {
    rettingStage = Math.max(0, Math.min(MAX_RETTING_STAGES, rettingStage));
    level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(STAGE, rettingStage));

    if (isRetted(rettingStage)) finishRetting(level, pos);
  }

  public static float getRettingPercent(BlockState state) {
    return (float) state.getValue(STAGE) / MAX_RETTING_STAGES;
  }

  public static float getRettingPercent(BlockGetter getter, BlockPos pos) {
    return getRettingPercent(getter.getBlockState(pos));
  }

  @Override
  protected boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Override
  protected int getAnalogOutputSignal(
      BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
    return Mth.floor(getRettingPercent(state) * MiscHelper.MAX_REDSTONE_SIGNAL_STRENGTH);
  }

  /**
   * Tint source blending between the base and retted colors based on the retting stage; registered
   * from client code (item tints are data-driven in 26.2).
   */
  @Environment(EnvType.CLIENT)
  public static class ColorHandler implements BlockTintSource {
    public final int baseColor;
    public final int rettedColor;

    public ColorHandler(int baseColor, int rettedColor) {
      this.baseColor = baseColor;
      this.rettedColor = rettedColor;
    }

    @Override
    public int color(BlockState state) {
      if (isRetted(state)) return rettedColor;
      else
        return ColorHelper.blendBetweenColors(
            getRettingPercent(state), baseColor, rettedColor, 0D, 1D);
    }
  }
}
