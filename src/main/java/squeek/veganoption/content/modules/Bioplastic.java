package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.Item;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Bioplastic implements IContentModule {
  public static DeferredHolder<Item, Item> bioplastic;
  public static DeferredHolder<Item, Item> plasticRod;

  @Override
  public void create() {
    bioplastic =
        REGISTER_ITEMS.register("bioplastic", () -> new Item(RegistrationContext.itemProperties()));
    plasticRod =
        REGISTER_ITEMS.register(
            "plastic_rod", () -> new Item(RegistrationContext.itemProperties()));
  }
}
