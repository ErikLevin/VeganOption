package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.recipes.InputItemStack;
import squeek.veganoption.content.recipes.PistonCraftingRecipe;
import squeek.veganoption.content.registry.PistonCraftingRegistry;
import squeek.veganoption.items.WashableWheatItem;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

// TODO: Tooltips, usage, and recipe text
public class Seitan implements IContentModule {
  public static DeferredHolder<Item, WashableWheatItem> wheatFlour;
  public static DeferredHolder<Item, WashableWheatItem> wheatDough;
  public static DeferredHolder<Item, WashableWheatItem> seitanUnwashed;
  public static DeferredHolder<Item, Item> seitanRaw;
  public static DeferredHolder<Item, Item> seitanCooked;

  @Override
  public void create() {
    wheatFlour =
        REGISTER_ITEMS.register(
            "wheat_flour", () -> new WashableWheatItem(WashableWheatItem.Stage.FLOUR));
    wheatDough =
        REGISTER_ITEMS.register(
            "wheat_dough", () -> new WashableWheatItem(WashableWheatItem.Stage.DOUGH));
    seitanUnwashed =
        REGISTER_ITEMS.register(
            "seitan_unwashed", () -> new WashableWheatItem(WashableWheatItem.Stage.UNWASHED));
    seitanRaw =
        REGISTER_ITEMS.register("seitan_raw", () -> new Item(RegistrationContext.itemProperties()));
    seitanCooked =
        REGISTER_ITEMS.register(
            "seitan_cooked",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .food(
                            new FoodProperties.Builder()
                                .nutrition(8)
                                .saturationModifier(0.8f)
                                .build())));
  }

  @Override
  public void finish() {
    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(new ItemStack(wheatFlour.get()), new InputItemStack(Items.WHEAT)));
  }
}
