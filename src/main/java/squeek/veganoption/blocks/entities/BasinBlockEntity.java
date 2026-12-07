package squeek.veganoption.blocks.entities;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import squeek.veganoption.blocks.BasinBlock;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.content.modules.Basin;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.fluids.FluidTank;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.helpers.InventoryHelper;
import squeek.veganoption.helpers.MiscHelper;
import squeek.veganoption.helpers.WorldHelper;

public class BasinBlockEntity extends BlockEntity {
  public FluidTank fluidTank = new BasinTank(FluidStack.BUCKET_VOLUME);
  protected boolean fluidConsumeStopped = true;
  protected int ticksUntilNextFluidConsume = FLUID_CONSUME_TICK_PERIOD;
  protected int ticksUntilNextContainerFill = CONTAINER_FILL_TICK_PERIOD;

  public static int FLUID_CONSUME_TICK_PERIOD = MiscHelper.TICKS_PER_SEC;
  public static int CONTAINER_FILL_TICK_PERIOD = MiscHelper.TICKS_PER_SEC;

  public BasinBlockEntity(BlockPos pos, BlockState state) {
    super(Basin.basinType.get(), pos, state);
  }

  /*
   * Updating
   */
  public static <T extends BlockEntity> void onServerTick(
      Level level, BlockPos blockPos, BlockState blockState, T t) {
    if (!(t instanceof BasinBlockEntity te)) return;

    if (te.shouldConsumeFluid()) {
      boolean didConsume = te.tryConsumeFluidAbove();
      if (didConsume) te.scheduleFluidConsume();
      else te.endFluidConsume();
      te.markDirty();
    } else te.ticksUntilNextFluidConsume = Math.max(0, te.ticksUntilNextFluidConsume - 1);

    if (te.shouldFillContainers()) {
      if (te.tryFillContainersInside()) te.markDirty();
      te.scheduleFillContainers();
    } else te.ticksUntilNextContainerFill = Math.max(0, te.ticksUntilNextContainerFill - 1);
  }

  /*
   * Fluid container behavior
   */
  public int getFluidAmount() {
    return fluidTank.getFluid().getAmount();
  }

  public boolean couldFillContainers() {
    return isOpen() && getFluidAmount() > 0;
  }

  public boolean shouldFillContainers() {
    return couldFillContainers() && ticksUntilNextContainerFill <= 0;
  }

  public boolean tryFillContainersInside() {
    if (level == null || !couldFillContainers()) return false;

    List<ItemEntity> entityItemsWithin =
        WorldHelper.getItemEntitiesWithin(
            level, ((BasinBlock) Basin.basin.get()).getInnerBoundingBox(getBlockPos()));

    for (ItemEntity entityItemWithin : entityItemsWithin) {
      // We have to copy the stack in order to prevent invalid/failed items from disappearing
      ItemStack containerToFill = entityItemWithin.getItem().copy().split(1);

      // the NeoForge FluidUtil.tryFillContainer call is replaced by direct bucket handling
      ItemStack filledContainer = fillBucketContainer(containerToFill);
      if (!filledContainer.isEmpty()) {
        level.playSound(
            null, getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);

        ItemEntity newEntity =
            new ItemEntity(
                level,
                entityItemWithin.getX(),
                entityItemWithin.getY(),
                entityItemWithin.getZ(),
                filledContainer);
        newEntity.setPickUpDelay(10);
        level.addFreshEntity(newEntity);
        entityItemWithin.discard();
        return true;
      }
      return false;
    }

    return false;
  }

  /**
   * Fills the given empty bucket stack from the tank, if possible. Returns the filled stack, or
   * ItemStack.EMPTY if the stack is not a fillable container.
   */
  private ItemStack fillBucketContainer(ItemStack container) {
    if (container.getItem() != Items.BUCKET) return ItemStack.EMPTY;

    if (getFluidAmount() < FluidStack.BUCKET_VOLUME) return ItemStack.EMPTY;

    Fluid fluidInTank = fluidTank.getFluid().getFluid();
    Item filledBucket = fluidInTank.getBucket();
    if (filledBucket == null || filledBucket == Items.AIR) return ItemStack.EMPTY;

    fluidTank.drain(FluidStack.BUCKET_VOLUME, FluidTank.FluidAction.EXECUTE);
    return new ItemStack(filledBucket);
  }

  public void scheduleFillContainers(int ticksUntilContainerFill) {
    if (ticksUntilNextContainerFill == 0) ticksUntilNextContainerFill = ticksUntilContainerFill;
    else
      ticksUntilNextContainerFill = Math.min(ticksUntilNextContainerFill, ticksUntilContainerFill);
  }

  public void scheduleFillContainers() {
    scheduleFillContainers(CONTAINER_FILL_TICK_PERIOD);
  }

  /*
   * Fluid consuming behavior
   */
  public boolean couldConsumeFluid() {
    return isOpen() && getFluidAmount() != fluidTank.getCapacity();
  }

  public boolean shouldConsumeFluid() {
    return couldConsumeFluid() && !fluidConsumeStopped && ticksUntilNextFluidConsume <= 0;
  }

  public boolean tryConsumeFluidAbove() {
    if (level == null || level.isClientSide() || !couldConsumeFluid()) return false;

    BlockPos blockPosAbove = getBlockPos().above();
    BlockState stateAbove = level.getBlockState(blockPosAbove);
    Fluid fluidAbove = FluidHelper.getFluidTypeOfBlock(stateAbove);

    if (fluidAbove == null) return false;

    FluidStack fluidToAdd =
        FluidHelper.consumeFluid(
            level, blockPosAbove, fluidAbove, fluidTank.getCapacity() - getFluidAmount());

    if (fluidToAdd == null || !isFluidValid(fluidToAdd)) return false;

    fluidTank.fill(fluidToAdd, FluidTank.FluidAction.EXECUTE);
    return true;
  }

  public void scheduleFluidConsume(int ticksUntilFluidConsume) {
    if (ticksUntilFluidConsume == 0) tryConsumeFluidAbove();
    else if (ticksUntilNextFluidConsume == 0) ticksUntilNextFluidConsume = ticksUntilFluidConsume;
    else ticksUntilNextFluidConsume = Math.min(ticksUntilNextFluidConsume, ticksUntilFluidConsume);

    fluidConsumeStopped = false;
  }

  public void scheduleFluidConsume() {
    scheduleFluidConsume(FLUID_CONSUME_TICK_PERIOD);
  }

  public void endFluidConsume() {
    fluidConsumeStopped = true;
  }

  /*
   * Open/closed state
   */
  public boolean isOpen() {
    return level != null && isOpen(level.getBlockState(getBlockPos()));
  }

  public boolean isOpen(BlockState state) {
    return state.getValue(BasinBlock.IS_OPEN);
  }

  public void onOpen() {
    scheduleFluidConsume();
  }

  public void onClose() {
    endFluidConsume();
  }

  /*
   * Right Click Handling
   */
  public boolean onBlockActivated(
      Player player, InteractionHand hand, Direction side, Vec3 location) {
    if (level != null) {
      if (handleBucketInteraction(player, hand)) {
        markDirty();
        return true;
      }
      if (handleBottleInteraction(player, hand)) {
        markDirty();
        return true;
      }
    }
    return false;
  }

  /**
   * Bucket filling/emptying against the tank; replaces the NeoForge
   * FluidUtil.interactWithFluidHandler call. Returns true if there was a change to the basin's tank
   * and should be marked dirty.
   */
  private boolean handleBucketInteraction(Player player, InteractionHand hand) {
    ItemStack held = player.getItemInHand(hand);
    Fluid fluidInTank = fluidTank.getFluid().getFluid();

    // fill a bucket from the tank
    if (held.getItem() == Items.BUCKET) {
      ItemStack filled = fillBucketContainer(held);
      if (!filled.isEmpty()) {
        InventoryHelper.shrinkItemAndReplace(player, held, filled);
        level.playSound(
            null, getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
      }
      return false;
    }

    // empty a bucket into the tank
    if (held.getItem() instanceof BucketItem bucketItem) {
      Fluid fluidFromBucket = bucketItem.getContent();
      if (fluidFromBucket == Fluids.EMPTY) return false;

      boolean tankIsEmpty = fluidTank.isEmpty();
      boolean isSameFluid = fluidInTank == fluidFromBucket;
      if (tankIsEmpty
          || (isSameFluid
              && fluidTank.getCapacity() - getFluidAmount() >= FluidStack.BUCKET_VOLUME)) {
        InventoryHelper.shrinkItemAndReplace(player, held, new ItemStack(Items.BUCKET));
        fluidTank.fill(
            new FluidStack(fluidFromBucket, FluidStack.BUCKET_VOLUME),
            FluidTank.FluidAction.EXECUTE);
        level.playSound(
            null, getBlockPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
      }
    }
    return false;
  }

  /** Returns true if there was a change to the basin's tank and should be marked dirty. */
  private boolean handleBottleInteraction(Player player, InteractionHand hand) {
    ItemStack held = player.getItemInHand(hand);
    Fluid fluidInTank = fluidTank.getFluid().getFluid();
    // empty tank into bottle
    if (getFluidAmount() >= FluidHelper.MB_PER_BOTTLE && held.getItem() == Items.GLASS_BOTTLE) {
      ItemStack bottled = Modifiers.bottles.getNewBottleStack(fluidInTank);
      if (!bottled.isEmpty()) {
        InventoryHelper.shrinkItemAndReplace(player, held, bottled);
        fluidTank.drain(FluidHelper.MB_PER_BOTTLE, FluidTank.FluidAction.EXECUTE);
        return true;
      }
    }
    // empty bottle into tank
    Fluid fluidFromHeldItem = Modifiers.bottles.stackShouldEmptyAs(held);
    if (fluidFromHeldItem == Fluids.EMPTY) return false;
    if (fluidTank.isEmpty()
        || (fluidFromHeldItem == fluidInTank
            && fluidTank.getCapacity() - getFluidAmount() >= FluidHelper.MB_PER_BOTTLE)) {
      InventoryHelper.shrinkItemAndReplace(player, held, new ItemStack(Items.GLASS_BOTTLE));
      fluidTank.fill(
          new FluidStack(fluidFromHeldItem, FluidHelper.MB_PER_BOTTLE),
          FluidTank.FluidAction.EXECUTE);
      return true;
    }
    return false;
  }

  /*
   * Fluid Handling
   */
  public void onFluidLevelChanged() {
    if (level != null) {
      scheduleFluidConsume();
      BlockState state = getBlockState();
      markDirty();
      level.sendBlockUpdated(getBlockPos(), state, state, 0);
      level.updateNeighborsAt(getBlockPos(), Basin.basin.get(), null);
    }
  }

  public boolean isFluidValid(FluidStack fluid) {
    return fluidTank.getFluid().isEmpty() || fluidTank.getFluid().is(fluid.getFluid());
  }

  /*
   * Synced data
   */
  public void readSyncedNBT(ValueInput input) {
    Fluid fluid = input.read("Fluid", BuiltInRegistries.FLUID.byNameCodec()).orElse(Fluids.EMPTY);
    int amount = input.getIntOr("FluidAmount", 0);
    ((BasinTank) fluidTank)
        .setFluidSilently(
            fluid == Fluids.EMPTY || amount <= 0
                ? FluidStack.EMPTY
                : new FluidStack(fluid, amount));
  }

  public void writeSyncedNBT(ValueOutput output) {
    FluidStack fluid = fluidTank.getFluid();
    if (!fluid.isEmpty()) {
      output.store("Fluid", BuiltInRegistries.FLUID.byNameCodec(), fluid.getFluid());
      output.putInt("FluidAmount", fluid.getAmount());
    }
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    return saveCustomOnly(registries);
  }

  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  /*
   * Save data
   */
  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);

    readSyncedNBT(input);

    Optional<Integer> nextConsume = input.getInt("NextConsume");
    if (nextConsume.isPresent()) scheduleFluidConsume(nextConsume.get());
    else endFluidConsume();
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);

    writeSyncedNBT(output);

    if (!fluidConsumeStopped) output.putInt("NextConsume", ticksUntilNextFluidConsume);
  }

  private void markDirty() {
    setChanged();
    if (level instanceof ServerLevel serverLevel)
      serverLevel.getChunkSource().blockChanged(getBlockPos());
    // TODO: reimplement auxiliary block entity light on Fabric (the basin used to emit the
    // light level of the fluid stored inside it via NeoForge's AuxiliaryLightManager)
  }

  private class BasinTank extends FluidTank {
    public BasinTank(int capacity) {
      super(capacity);
    }

    /**
     * Sets the tank contents without firing change notifications; used while loading/syncing data,
     * where the old NeoForge tank also did not notify.
     */
    public void setFluidSilently(FluidStack fluid) {
      this.fluid = fluid;
    }

    @Override
    protected void onContentsChanged() {
      onFluidLevelChanged();
    }
  }
}
