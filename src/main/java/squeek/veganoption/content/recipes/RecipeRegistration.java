package squeek.veganoption.content.recipes;

import static squeek.veganoption.VeganOption.REGISTER_RECIPESERIALIZERS;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.item.crafting.RecipeSerializer;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.DeferredRegister;

public class RecipeRegistration {
  public static final Supplier<RecipeSerializer<ShapelessMatchingTagRecipe>>
      TAG_MATCH_SHAPELESS_SERIALIZER;
  public static final Supplier<RecipeSerializer<ConversionRecipe>> CONVERSION_RECIPE_SERIALIZER;
  public static final Supplier<RecipeSerializer<ShapelessDamageItemRecipe>>
      DAMAGE_ITEM_SHAPELESS_SERIALIZER;
  public static final String TAG_MATCH_SHAPELESS_NAME = "crafting_shapeless_matching_tags";
  public static final String CONVERSION_RECIPE_NAME = "conversion";
  public static final String DAMAGE_ITEM_SHAPELESS_NAME = "crafting_shapeless_damage_item";

  static {
    DeferredRegister<RecipeSerializer<?>> register = REGISTER_RECIPESERIALIZERS;
    //noinspection unchecked
    TAG_MATCH_SHAPELESS_SERIALIZER =
        (DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapelessMatchingTagRecipe>>)
            (DeferredHolder<?, ?>)
                register.register(
                    TAG_MATCH_SHAPELESS_NAME, () -> ShapelessMatchingTagRecipe.SERIALIZER);
    //noinspection unchecked
    CONVERSION_RECIPE_SERIALIZER =
        (DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConversionRecipe>>)
            (DeferredHolder<?, ?>)
                register.register(CONVERSION_RECIPE_NAME, () -> ConversionRecipe.SERIALIZER);
    //noinspection unchecked
    DAMAGE_ITEM_SHAPELESS_SERIALIZER =
        (DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ShapelessDamageItemRecipe>>)
            (DeferredHolder<?, ?>)
                register.register(
                    DAMAGE_ITEM_SHAPELESS_NAME, () -> ShapelessDamageItemRecipe.SERIALIZER);
  }

  public static void init() {
    // Convert vanilla (and other mods') crafting recipes to vegan alternatives whenever
    // data pack contents (recipes + tags) become available or are reloaded.
    // SYNC_DATA_PACK_CONTENTS fires on both the server (when syncing) and the client
    // (after receiving synced contents); the client no longer holds a RecipeManager in 26.2,
    // so conversion runs on the server only (crafting results are server-authoritative).
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((server, joined) -> {
      if (server != null) Modifiers.recipes.convertRecipes();
    });
  }
}
