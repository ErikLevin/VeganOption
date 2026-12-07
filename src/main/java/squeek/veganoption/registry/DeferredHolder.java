package squeek.veganoption.registry;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;

public class DeferredHolder<T, R extends T> implements Supplier<R> {
  private final Identifier id;
  private final Supplier<R> supplier;
  private final Runnable beginRegistration;
  private final Runnable endRegistration;
  private R value;

  public DeferredHolder(Identifier id, Supplier<R> supplier) {
    this(id, supplier, null, null);
  }

  public DeferredHolder(
      Identifier id, Supplier<R> supplier, Runnable beginRegistration, Runnable endRegistration) {
    this.id = id;
    this.supplier = supplier;
    this.beginRegistration = beginRegistration;
    this.endRegistration = endRegistration;
  }

  @Override
  public R get() {
    if (value == null) {
      if (beginRegistration != null) beginRegistration.run();
      try {
        value = supplier.get();
      } finally {
        if (endRegistration != null) endRegistration.run();
      }
    }
    return value;
  }

  public Identifier getId() {
    return id;
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
