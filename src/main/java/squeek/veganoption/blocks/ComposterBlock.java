package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import squeek.veganoption.blocks.entities.ComposterBlockEntity;
import squeek.veganoption.content.modules.Composting;
import squeek.veganoption.registry.RegistrationContext;

public class ComposterBlock extends HorizontalDirectionalBlock implements EntityBlock {
  private static final MapCodec<? extends HorizontalDirectionalBlock> CODEC =
      simpleCodec(p -> new ComposterBlock());
  public static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);
  public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

  public ComposterBlock() {
    super(
        RegistrationContext.blockProperties()
            .strength(2.5f)
            .sound(SoundType.WOOD)
            .mapColor(MapColor.WOOD)
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY));
    registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected VoxelShape getShape(
      BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    BlockEntity tile = level.getBlockEntity(pos);
    if (tile instanceof ComposterBlockEntity composter) {
      composter.onActivated(player);
      return InteractionResult.CONSUME;
    }
    return super.useWithoutItem(state, level, pos, player, hit);
  }

  // onRemove no longer exists in 26.2; BlockEntity#preRemoveSideEffects drops the container
  // contents (ComposterBlockEntity implements Container) when the block is removed

  @Override
  protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int data) {
    if (level.getBlockEntity(pos) instanceof ComposterBlockEntity composter)
      return composter.triggerEvent(id, data);
    return super.triggerEvent(state, level, pos, id, data);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Override
  protected boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Override
  protected int getAnalogOutputSignal(
      BlockState state, Level level, BlockPos pos, Direction direction) {
    BlockEntity tile = level.getBlockEntity(pos);
    if (tile != null && tile instanceof ComposterBlockEntity) {
      return ((ComposterBlockEntity) tile).getComparatorSignalStrength();
    }
    return super.getAnalogOutputSignal(state, level, pos, direction);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ComposterBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level level, BlockState state, BlockEntityType<T> type) {
    return type == Composting.composterEntityType.get() ? ComposterBlockEntity::onTick : null;
  }

  @Nullable
  @Override
  protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
    return (ComposterBlockEntity) level.getBlockEntity(pos);
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    return RenderShape.INVISIBLE;
  }
}
