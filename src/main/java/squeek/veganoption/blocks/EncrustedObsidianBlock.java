package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.redstone.Orientation;
import squeek.veganoption.content.modules.Ender;
import squeek.veganoption.helpers.BlockHelper;
import squeek.veganoption.registry.RegistrationContext;

public class EncrustedObsidianBlock extends Block {
  private static final MapCodec<? extends Block> CODEC =
      simpleCodec(p -> new EncrustedObsidianBlock());

  public EncrustedObsidianBlock() {
    super(
        RegistrationContext.blockProperties()
            .sound(SoundType.STONE)
            .strength(50f, 2000f)
            .mapColor(MapColor.COLOR_BLACK)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops());
  }

  @Override
  protected MapCodec<? extends Block> codec() {
    return CODEC;
  }

  public static void tryPlacePortalAdjacentTo(Level level, BlockPos pos) {
    for (BlockPos blockPosToCheck : BlockHelper.getBlocksAdjacentTo(pos)) {
      BlockState stateToCheck = level.getBlockState(blockPosToCheck);
      Block blockToCheck = stateToCheck.getBlock();
      if (blockToCheck != Ender.enderRift.get()
          && EnderRiftBlock.isValidPortalLocation(level, blockPosToCheck)
          && stateToCheck.canBeReplaced()) {
        level.setBlockAndUpdate(blockPosToCheck, Ender.enderRift.get().defaultBlockState());
      }
    }
  }

  @Override
  protected void neighborChanged(
      BlockState state,
      Level level,
      BlockPos pos,
      Block neighborBlock,
      Orientation orientation,
      boolean movedByPiston) {
    super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
    tryPlacePortalAdjacentTo(level, pos);
  }

  @Override
  protected void onPlace(
      BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
    super.onPlace(state, level, pos, state, movedByPiston);
    tryPlacePortalAdjacentTo(level, pos);
  }
}
