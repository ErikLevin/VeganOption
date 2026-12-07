package squeek.veganoption.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/**
 * Minimal deferred register that mimics the shape of the NeoForge DeferredRegister this project was
 * originally written against. Entries are recorded up front and flushed into the vanilla registry
 * when {@link #register()} is called.
 */
public class DeferredRegister<T> {
  private final Registry<T> registry;
  private final String modid;
  private final List<DeferredHolder<T, ?>> entries = new ArrayList<>();

  private DeferredRegister(Registry<T> registry, String modid) {
    this.registry = registry;
    this.modid = modid;
  }

  public static <T> DeferredRegister<T> create(Registry<T> registry, String modid) {
    return new DeferredRegister<>(registry, modid);
  }

  public <R extends T> DeferredHolder<T, R> register(String name, Supplier<R> supplier) {
    DeferredHolder<T, R> holder;
    if (registry == BuiltInRegistries.BLOCK) {
      Identifier id = Identifier.fromNamespaceAndPath(modid, name);
      holder =
          new DeferredHolder<>(
              id,
              supplier,
              () -> RegistrationContext.beginBlock(id),
              RegistrationContext::endBlock);
    } else if (registry == BuiltInRegistries.ITEM) {
      Identifier id = Identifier.fromNamespaceAndPath(modid, name);
      holder =
          new DeferredHolder<>(
              id, supplier, () -> RegistrationContext.beginItem(id), RegistrationContext::endItem);
    } else {
      holder = new DeferredHolder<>(Identifier.fromNamespaceAndPath(modid, name), supplier);
    }
    entries.add(holder);
    return holder;
  }

  /** Flushes all recorded entries into the vanilla registry. */
  public void register() {
    for (DeferredHolder<T, ?> entry : entries) {
      T value = entry.get();
      Registry.register(registry, entry.getId(), value);
      if (value instanceof BlockItem blockItem) blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
    }
  }

  public Collection<DeferredHolder<T, ?>> getEntries() {
    return Collections.unmodifiableCollection(entries);
  }
}
