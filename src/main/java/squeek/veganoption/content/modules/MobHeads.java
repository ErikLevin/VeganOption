package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.Item;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

// currently depends on potatoStarch
public class MobHeads implements IContentModule {
  public static DeferredHolder<Item, Item> papierMache;
  public static DeferredHolder<Item, Item> mobHeadBlank;

  @Override
  public void create() {
    papierMache =
        REGISTER_ITEMS.register(
            "papier_mache", () -> new Item(RegistrationContext.itemProperties()));
    mobHeadBlank =
        REGISTER_ITEMS.register(
            "blank_mob_head", () -> new Item(RegistrationContext.itemProperties()));
  }
}
