package squeek.veganoption.fluids;

/**
 * A simple mB-based fluid tank, mirroring the shape of the NeoForge FluidTank this project was
 * originally written against.
 */
public class FluidTank {
  public enum FluidAction {
    EXECUTE,
    SIMULATE;

    public boolean execute() {
      return this == EXECUTE;
    }
  }

  protected FluidStack fluid = FluidStack.EMPTY;
  protected final int capacity;

  public FluidTank(int capacity) {
    this.capacity = capacity;
  }

  public FluidTank(FluidStack fluid, int capacity) {
    this.fluid = fluid;
    this.capacity = capacity;
  }

  public FluidTank setOnChange(Runnable onChange) {
    this.onChange = onChange;
    return this;
  }

  protected Runnable onChange = () -> {};

  public FluidStack getFluid() {
    return fluid;
  }

  public void setFluid(FluidStack fluid) {
    this.fluid = fluid;
    onContentsChanged();
  }

  public int getCapacity() {
    return capacity;
  }

  public boolean isEmpty() {
    return fluid.isEmpty();
  }

  public boolean isFull() {
    return !fluid.isEmpty() && fluid.getAmount() >= capacity;
  }

  public int getSpace() {
    return Math.max(0, capacity - (fluid.isEmpty() ? 0 : fluid.getAmount()));
  }

  public int fill(FluidStack resource, FluidAction action) {
    if (resource == null || resource.isEmpty()) return 0;

    if (!fluid.isEmpty() && !fluid.is(resource.getFluid())) return 0;

    if (!action.execute() && fluid.isEmpty()) return Math.min(capacity, resource.getAmount());

    int amountToFill = Math.min(getSpace(), resource.getAmount());

    if (amountToFill <= 0) return 0;

    if (action.execute()) {
      if (fluid.isEmpty()) fluid = new FluidStack(resource.getFluid(), amountToFill);
      else fluid.setAmount(fluid.getAmount() + amountToFill);
      onContentsChanged();
    }

    return amountToFill;
  }

  public FluidStack drain(int maxDrain, FluidAction action) {
    if (fluid.isEmpty() || maxDrain <= 0) return FluidStack.EMPTY;

    int amountToDrain = Math.min(maxDrain, fluid.getAmount());
    FluidStack drained = new FluidStack(fluid.getFluid(), amountToDrain);

    if (action.execute()) {
      fluid.setAmount(fluid.getAmount() - amountToDrain);
      if (fluid.getAmount() <= 0) fluid = FluidStack.EMPTY;
      onContentsChanged();
    }

    return drained;
  }

  public FluidStack drain(FluidStack resource, FluidAction action) {
    if (fluid.isEmpty() || !fluid.is(resource.getFluid())) return FluidStack.EMPTY;

    return drain(resource.getAmount(), action);
  }

  protected void onContentsChanged() {
    onChange.run();
  }
}
