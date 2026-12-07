package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKENTITIES;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import squeek.veganoption.blocks.BasinBlock;
import squeek.veganoption.blocks.entities.BasinBlockEntity;
import squeek.veganoption.blocks.renderers.BasinRenderer;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.fluids.FluidTank;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Basin implements IContentModule {
  public static DeferredHolder<Block, BasinBlock> basin;
  public static Supplier<Item> basinItem;
  public static Supplier<BlockEntityType<BasinBlockEntity>> basinType;

  @Override
  public void create() {
    basin =
        REGISTER_BLOCKS.register(
            "basin",
            () ->
                new BasinBlock(
                    RegistrationContext.blockProperties()
                        .mapColor(MapColor.METAL)
                        .sound(SoundType.METAL)
                        .strength(2F)
                        .noOcclusion()
                        .isViewBlocking((state, getter, pos) -> false)));
    basinItem =
        REGISTER_ITEMS.register(
            "basin", () -> new BlockItem(basin.get(), RegistrationContext.itemProperties()));
    basinType =
        REGISTER_BLOCKENTITIES.register(
            "basin", () -> new BlockEntityType<>(BasinBlockEntity::new, Set.of(basin.get())));
  }

  @Override
  public void registerCapabilities() {
    FluidStorage.SIDED.registerForBlockEntity(
        (basin, direction) -> new FluidTankStorage(basin.fluidTank), basinType.get());
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void registerRenderers() {
    BasinRendererRegistration.register(basinType);
  }

  @Environment(EnvType.CLIENT)
  private static class BasinRendererRegistration {
    static void register(Supplier<BlockEntityType<BasinBlockEntity>> type) {
      BlockEntityRendererRegistry.register(type.get(), context -> new BasinRenderer());
    }
  }

  /**
   * Exposes the basin's {@link FluidTank} through the Fabric Transfer API. Amounts are converted
   * between milli-buckets (used internally) and droplets. Changes are applied eagerly to the tank;
   * if the outer transaction is aborted, the pre-transaction contents are restored.
   */
  public static class FluidTankStorage implements Storage<FluidVariant> {
    private final FluidTank tank;
    private FluidStack abortSnapshot;

    public FluidTankStorage(FluidTank tank) {
      this.tank = tank;
    }

    private void ensureAbortSnapshot(TransactionContext transaction) {
      if (abortSnapshot == null) {
        FluidStack current = tank.getFluid();
        abortSnapshot = current.isEmpty() ? FluidStack.EMPTY : current.copy();
        transaction.addOuterCloseCallback(result -> {
          if (result == TransactionContext.Result.ABORTED) tank.setFluid(abortSnapshot);
          abortSnapshot = null;
        });
      }
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      if (resource.isBlank() || maxAmount <= 0) return 0;

      int maxAmountMb = (int) Math.min(maxAmount / FluidHelper.DROPLETS_PER_MB, Integer.MAX_VALUE);
      int filled =
          tank.fill(
              new FluidStack(resource.getFluid(), maxAmountMb), FluidTank.FluidAction.SIMULATE);
      if (filled <= 0) return 0;

      ensureAbortSnapshot(transaction);
      tank.fill(new FluidStack(resource.getFluid(), filled), FluidTank.FluidAction.EXECUTE);
      return (long) filled * FluidHelper.DROPLETS_PER_MB;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      if (resource.isBlank() || maxAmount <= 0) return 0;

      int maxAmountMb = (int) Math.min(maxAmount / FluidHelper.DROPLETS_PER_MB, Integer.MAX_VALUE);
      FluidStack drained =
          tank.drain(
              new FluidStack(resource.getFluid(), maxAmountMb), FluidTank.FluidAction.SIMULATE);
      if (drained.isEmpty()) return 0;

      ensureAbortSnapshot(transaction);
      tank.drain(
          new FluidStack(resource.getFluid(), drained.getAmount()), FluidTank.FluidAction.EXECUTE);
      return (long) drained.getAmount() * FluidHelper.DROPLETS_PER_MB;
    }

    @Override
    public Iterator<StorageView<FluidVariant>> iterator() {
      FluidStack fluid = tank.getFluid();
      if (fluid.isEmpty()) return Collections.emptyIterator();

      return Collections.<StorageView<FluidVariant>>singleton(new FluidTankView(fluid)).iterator();
    }

    private class FluidTankView implements StorageView<FluidVariant> {
      private final FluidStack fluid;

      private FluidTankView(FluidStack fluid) {
        this.fluid = fluid;
      }

      @Override
      public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        return FluidTankStorage.this.extract(resource, maxAmount, transaction);
      }

      @Override
      public boolean isResourceBlank() {
        return false;
      }

      @Override
      public FluidVariant getResource() {
        return FluidVariant.of(fluid.getFluid());
      }

      @Override
      public long getAmount() {
        return (long) fluid.getAmount() * FluidHelper.DROPLETS_PER_MB;
      }

      @Override
      public long getCapacity() {
        return (long) tank.getCapacity() * FluidHelper.DROPLETS_PER_MB;
      }
    }
  }
}
