package squeek.veganoption.helpers;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import squeek.veganoption.fluids.FluidStack;

public class FluidHelper {
  // source amount is 8, bucket volume / 8 = 125
  public static final int MB_PER_LEVEL = (int) (0.125f * FluidStack.BUCKET_VOLUME);

  // based on balance from existing mods, is sort of close to vanilla (vanilla: bottle = 333.333 mB)
  public static final int BOTTLES_PER_BUCKET = 4;
  public static final int MB_PER_BOTTLE = FluidStack.BUCKET_VOLUME / BOTTLES_PER_BUCKET;

  // The Fabric Transfer API measures fluids in droplets: 1 bucket = 81000 droplets = 1000 mB
  public static final int DROPLETS_PER_MB = 81;

  public static ItemStack toItemStack(Fluid fluid) {
    if (fluid == null || fluid.defaultFluidState().createLegacyBlock().getBlock() == Blocks.AIR)
      return null;

    return new ItemStack(fluid.defaultFluidState().createLegacyBlock().getBlock().asItem());
  }

  public static ItemStack toItemStack(FluidStack fluidStack) {
    if (fluidStack.isEmpty()) return ItemStack.EMPTY;

    return FluidHelper.toItemStack(fluidStack.getFluid());
  }

  public static FluidStack fromItemStack(ItemStack itemStack) {
    if (itemStack.isEmpty() || Block.byItem(itemStack.getItem()) == Blocks.AIR)
      return FluidStack.EMPTY;

    Block block = Block.byItem(itemStack.getItem());
    Fluid fluid = getFluidTypeOfBlock(block.defaultBlockState());

    return fluid != null ? new FluidStack(fluid, FluidStack.BUCKET_VOLUME) : FluidStack.EMPTY;
  }

  public static Fluid getFluidTypeOfBlock(BlockState state) {
    FluidState fluidState = state.getFluidState();
    return fluidState.isEmpty() ? null : fluidState.getType();
  }

  public static int getBlockStateFluidLevel(Level level, BlockPos pos) {
    return getBlockStateFluidLevel(level.getBlockState(pos));
  }

  public static int getBlockStateFluidLevel(BlockState state) {
    return state.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL);
  }

  public static int getFluidStateFluidLevel(FluidState state) {
    return state.getValue(FlowingFluid.LEVEL);
  }

  public static int getFluidStateFluidLevel(Level level, BlockPos pos) {
    return getFluidStateFluidLevel(level.getFluidState(pos));
  }

  public static FluidStack getFluidStackFromBlock(Level level, BlockPos pos) {
    return getFluidStackFromBlock(level.getBlockState(pos));
  }

  public static FluidStack getFluidStackFromBlock(BlockState blockState) {
    Fluid fluid = getFluidTypeOfBlock(blockState);
    FluidState fluidState = blockState.getFluidState();
    if (fluid != null && fluidState.isSource()) {
      return new FluidStack(fluid, fluidState.getAmount() * MB_PER_LEVEL);
    }
    return null;
  }

  public static FluidStack consumeExactFluid(
      Level level, BlockPos blockPos, Fluid fluid, int amount) {
    return consumeFluid(level, blockPos, fluid, amount, amount);
  }

  public static FluidStack consumeFluid(
      Level level, BlockPos blockPos, Fluid fluid, int maxAmount) {
    FluidStack consumed = consumeFluid(level, blockPos, fluid, 0, maxAmount);
    return consumed != null && consumed.getAmount() > 0 ? consumed : null;
  }

  public static FluidStack consumeFluid(
      Level level, BlockPos blockPos, Fluid fluid, int minAmount, int maxAmount) {
    if (level.isClientSide()) return null;

    if (maxAmount < minAmount) return null;

    Storage<FluidVariant> storage = getFluidStorageAt(level, blockPos, Direction.UP);
    if (storage != null) {
      long maxDroplets = (long) maxAmount * DROPLETS_PER_MB;
      long minDroplets = (long) minAmount * DROPLETS_PER_MB;
      try (Transaction tx = Transaction.openOuter()) {
        long extracted = storage.extract(FluidVariant.of(fluid), maxDroplets, tx);
        if (extracted > 0 && extracted >= minDroplets) {
          tx.commit();
          return new FluidStack(fluid, (int) (extracted / DROPLETS_PER_MB));
        }
      }
    }

    BlockPos sourcePos = BlockHelper.followFluidStreamToSourceBlock(level, blockPos, fluid);

    if (sourcePos == null) return null;

    FluidStack fluidToAdd = FluidHelper.getFluidStackFromBlock(level, sourcePos);

    if (fluidToAdd == null) return null;

    if (fluidToAdd.getAmount() > maxAmount) {
      fluidToAdd = consumePartialFiniteFluidBlock(level, sourcePos, fluidToAdd, maxAmount);
      return fluidToAdd;
    }

    if (fluidToAdd.getAmount() >= minAmount && fluidToAdd.getAmount() <= maxAmount) {
      BlockHelper.setBlockToAir(level, sourcePos);
      return fluidToAdd;
    }

    return null;
  }

  public static FluidStack consumePartialFiniteFluidBlock(
      Level level, BlockPos fluidBlockPos, int maxAmount) {
    return consumePartialFiniteFluidBlock(
        level, fluidBlockPos, FluidHelper.getFluidStackFromBlock(level, fluidBlockPos), maxAmount);
  }

  public static FluidStack consumePartialFiniteFluidBlock(
      Level level, BlockPos fluidBlockPos, FluidStack fullFluidStack, int maxAmount) {
    if (level.isClientSide()) return null;

    int deltaMeta = -(maxAmount / MB_PER_LEVEL);
    int newMeta = getFluidStateFluidLevel(level, fluidBlockPos) + deltaMeta;

    if (deltaMeta == 0) return null;

    FluidStack fluidConsumed = fullFluidStack.copy();
    fluidConsumed.setAmount(Math.abs(deltaMeta) * MB_PER_LEVEL);

    if (newMeta < 8 && newMeta > 0)
      level.setBlockAndUpdate(
          fluidBlockPos,
          level
              .getFluidState(fluidBlockPos)
              .setValue(FlowingFluid.LEVEL, newMeta)
              .createLegacyBlock());
    else BlockHelper.setBlockToAir(level, fluidBlockPos);

    return fluidConsumed;
  }

  public static Storage<FluidVariant> getFluidStorageAt(
      Level level, BlockPos pos, Direction facing) {
    return FluidStorage.SIDED.find(level, pos, facing);
  }

  /**
   * Client-side rendering info for custom fluids, replacing the NeoForge IClientFluidTypeExtensions
   * system.
   */
  public static class FluidRenderingInfo {
    public final net.minecraft.resources.Identifier stillTexture;
    public final net.minecraft.resources.Identifier flowingTexture;
    public final int tint;

    public FluidRenderingInfo(
        net.minecraft.resources.Identifier stillTexture,
        net.minecraft.resources.Identifier flowingTexture,
        int tint) {
      this.stillTexture = stillTexture;
      this.flowingTexture = flowingTexture;
      this.tint = tint;
    }
  }

  private static final Map<Fluid, FluidRenderingInfo> RENDERING_INFO = new HashMap<>();

  public static void setFluidRenderingInfo(Fluid fluid, FluidRenderingInfo info) {
    RENDERING_INFO.put(fluid, info);
  }

  public static FluidRenderingInfo getFluidRenderingInfo(Fluid fluid) {
    return RENDERING_INFO.get(fluid);
  }

  public static Map<Fluid, FluidRenderingInfo> getFluidRenderingEntries() {
    return RENDERING_INFO;
  }
}
