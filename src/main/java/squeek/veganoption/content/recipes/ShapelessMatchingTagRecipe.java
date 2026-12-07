package squeek.veganoption.content.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

/**
 * A shapeless recipe in which all tag ingredients must match each other.
 *
 * <p>For example, ShapelessMatchingTagRecipe(output, "slimeball", "slimeball") would require both
 * inputs to be the same item (both Resin or both Slimeball, for example); a mixture (1 Resin, 1
 * Slimeball) would not work
 */
public class ShapelessMatchingTagRecipe extends NormalCraftingRecipe {
  public static final MapCodec<ShapelessMatchingTagRecipe> MAP_CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(
                  CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
                  ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result),
                  Ingredient.CODEC
                      .listOf(1, 9)
                      .fieldOf("ingredients")
                      .forGetter(o -> o.ingredients))
              .apply(i, ShapelessMatchingTagRecipe::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessMatchingTagRecipe>
      STREAM_CODEC =
          StreamCodec.composite(
              CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
              o -> o.bookInfo,
              ItemStackTemplate.STREAM_CODEC,
              o -> o.result,
              Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
              o -> o.ingredients,
              ShapelessMatchingTagRecipe::new);
  public static final RecipeSerializer<ShapelessMatchingTagRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  private final ItemStackTemplate result;
  private final List<Ingredient> ingredients;
  public final Map<Ingredient, Integer> requiredMatchingIngredients = new HashMap<>();

  public ShapelessMatchingTagRecipe(
      CraftingRecipe.CraftingBookInfo bookInfo,
      ItemStackTemplate result,
      List<Ingredient> ingredients) {
    super(new Recipe.CommonInfo(true), bookInfo);
    this.result = result;
    this.ingredients = ingredients;

    for (Ingredient ingredient : ingredients) {
      int requiredMatches = 1;
      for (Ingredient ingredient1 : ingredients) {
        if (ingredient.equals(ingredient1)) requiredMatches++;
      }
      if (requiredMatches > 1) requiredMatchingIngredients.put(ingredient, requiredMatches);
    }
  }

  @Override
  public RecipeSerializer<? extends NormalCraftingRecipe> getSerializer() {
    return SERIALIZER;
  }

  @Override
  public boolean matches(CraftingInput input, Level level) {
    if (!shapelessMatches(input, level)) return false;

    for (Entry<Ingredient, Integer> entry : requiredMatchingIngredients.entrySet()) {
      Ingredient ingredient = entry.getKey();
      int requiredMatches = entry.getValue();

      for (ItemStack inputItem : input.items()) {
        if (!ingredient.test(inputItem)) continue;
        int matches = 0;
        for (Holder<Item> possibleItem : ingredient.items().toList()) {
          if (inputItem.getItem() == possibleItem.value()) matches++;
        }
        if (requiredMatches != matches) return false;
      }
    }
    return true;
  }

  private boolean shapelessMatches(CraftingInput input, Level level) {
    if (input.ingredientCount() != this.ingredients.size()) return false;

    return input.size() == 1 && this.ingredients.size() == 1
        ? this.ingredients.getFirst().test(input.getItem(0))
        : input.stackedContents().canCraft(this, null);
  }

  @Override
  public ItemStack assemble(CraftingInput input) {
    return this.result.create();
  }

  @Override
  protected PlacementInfo createPlacementInfo() {
    return PlacementInfo.create(this.ingredients);
  }

  @Override
  public List<RecipeDisplay> display() {
    return List.of(
        new ShapelessCraftingRecipeDisplay(
            this.ingredients.stream().map(Ingredient::display).toList(),
            new SlotDisplay.ItemStackSlotDisplay(this.result),
            SlotDisplay.Empty.INSTANCE));
  }
}
