package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.Item;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Gunpowder implements IContentModule {
  public static DeferredHolder<Item, Item> saltpeter;

  @Override
  public void create() {
    saltpeter =
        REGISTER_ITEMS.register("saltpeter", () -> new Item(RegistrationContext.itemProperties()));
  }
}
