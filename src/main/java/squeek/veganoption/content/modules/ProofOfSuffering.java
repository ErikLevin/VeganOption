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

public class ProofOfSuffering implements IContentModule {
  public static DeferredHolder<Item, Item> fragmentOfSuffering;
  public static DeferredHolder<Item, Item> proofOfSuffering;

  @Override
  public void create() {
    fragmentOfSuffering =
        REGISTER_ITEMS.register(
            "suffering_fragment", () -> new Item(RegistrationContext.itemProperties()));
    proofOfSuffering =
        REGISTER_ITEMS.register(
            "suffering_proof", () -> new Item(RegistrationContext.itemProperties()));
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.GHAST_TEAR),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.REAGENT_TEAR));
    // TODO: brewing is data-driven now; needs brewing recipe JSONs for regeneration (awkward +
    // proof of suffering) and mundane (water + proof of suffering)
  }
}
