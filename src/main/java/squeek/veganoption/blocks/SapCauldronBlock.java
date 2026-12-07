package squeek.veganoption.blocks;

import static squeek.veganoption.ModInfo.MODID_LOWER;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import squeek.veganoption.content.modules.Syrup;
import squeek.veganoption.helpers.MiscHelper;

public class SapCauldronBlock extends AbstractCauldronBlock {
  private static final ResourceKey<DamageType> BOILING_SAP_DAMAGE_TYPE =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(MODID_LOWER, "boiling_sap"));
  private static final List<Block> HEAT_SOURCES =
      List.of(Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.LAVA);
  private static final VoxelShape SHAPE_INSIDE = Block.column(12.0, 4.0, 15.0);
  private static final VoxelShape FILLED_SHAPE =
      Shapes.or(AbstractCauldronBlock.SHAPE, SHAPE_INSIDE);
  public static final int BOIL_TIME_TICKS = MiscHelper.TICKS_PER_SEC * 45;
  private static final MapCodec<? extends AbstractCauldronBlock> CODEC =
      simpleCodec(SapCauldronBlock::new);

  public SapCauldronBlock(Properties properties) {
    super(properties, Syrup.sapInteractions);
  }

  @Override
  protected MapCodec<? extends AbstractCauldronBlock> codec() {
    return CODEC;
  }

  @Override
  public boolean isFull(BlockState state) {
    return true;
  }

  // entities are considered "inside the content" when they intersect this shape
  // (mirrors LavaCauldronBlock, which uses the same content height)
  @Override
  protected VoxelShape getEntityInsideCollisionShape(
      BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
    return FILLED_SHAPE;
  }

  @Override
  protected void entityInside(
      BlockState state,
      Level level,
      BlockPos pos,
      Entity entity,
      InsideBlockEffectApplier effectApplier,
      boolean isPrecise) {
    if (HEAT_SOURCES.contains(level.getBlockState(pos.below()).getBlock())) {
      DamageSource damageSource = level.damageSources().source(BOILING_SAP_DAMAGE_TYPE);
      entity.hurt(damageSource, 2f);
    }
  }

  // The old code used the NeoForge BlockEvent.EntityPlaceEvent here because neighborChanged is
  // called before the changed block's state is actually set in the world. In 26.2 there is no
  // entity-place event, but neighborChanged receives the changed block directly, so the boil
  // tick can be scheduled from there; the tick re-checks the block below before converting.
  @Override
  protected void neighborChanged(
      BlockState state,
      Level level,
      BlockPos pos,
      Block neighborBlock,
      @Nullable Orientation orientation,
      boolean movedByPiston) {
    super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
    if (HEAT_SOURCES.contains(neighborBlock)) level.scheduleTick(pos, this, BOIL_TIME_TICKS);
  }

  @Override
  protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    if (HEAT_SOURCES.contains(level.getBlockState(pos.below()).getBlock()))
      level.setBlockAndUpdate(pos, Syrup.syrupCauldron.get().defaultBlockState());
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (HEAT_SOURCES.contains(level.getBlockState(pos.below()).getBlock())) {
      for (int i = 0; i < 4; ++i) {
        double x =
            Mth.clamp(pos.getX() + random.nextDouble(), pos.getX() + 0.25, pos.getX() + 0.75);
        double z =
            Mth.clamp(pos.getZ() + random.nextDouble(), pos.getZ() + 0.25, pos.getZ() + 0.75);
        level.addParticle(
            ParticleTypes.BUBBLE, x, pos.getY() + getContentHeight(state), z, 0, -0.1, 0);
      }
    }
  }

  @Override
  protected double getContentHeight(BlockState state) {
    // taken from LavaCauldronBlock
    return 0.9375d;
  }

  @Override
  protected int getAnalogOutputSignal(
      BlockState state, Level level, BlockPos pos, Direction direction) {
    return 3;
  }
}
