package squeek.veganoption.fluids;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * A minimal milli-bucket based fluid stack, mirroring the shape of the NeoForge FluidStack this
 * project was originally written against. It is used internally throughout the mod; conversion to
 * and from the Fabric Transfer API (droplet-based amounts) happens only at interaction boundaries.
 */
public class FluidStack {
  public static final int BUCKET_VOLUME = 1000;

  public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0);

  private Fluid fluid;
  private int amount;

  public FluidStack(Fluid fluid, int amount) {
    this.fluid = fluid;
    this.amount = amount;
  }

  public Fluid getFluid() {
    return fluid;
  }

  public int getAmount() {
    return amount;
  }

  public void setAmount(int amount) {
    this.amount = amount;
  }

  public boolean isEmpty() {
    return amount <= 0 || fluid == Fluids.EMPTY;
  }

  public FluidStack copy() {
    return new FluidStack(fluid, amount);
  }

  public boolean is(Fluid fluid) {
    return this.fluid == fluid;
  }
}
