package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

// currently depends on Kapok
public class Feather implements IContentModule {
  public static DeferredHolder<Item, Item> fauxFeather;

  @Override
  public void create() {
    fauxFeather =
        REGISTER_ITEMS.register(
            "faux_feather", () -> new Item(RegistrationContext.itemProperties()));
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.FEATHER),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.FEATHERS));
  }
}
