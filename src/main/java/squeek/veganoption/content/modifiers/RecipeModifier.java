package squeek.veganoption.content.modifiers;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.Nullable;
import squeek.veganoption.ModInfo;
import squeek.veganoption.VeganOption;

public class RecipeModifier {
  public Map<Supplier<Ingredient>, Supplier<Ingredient>> genericConversions = new HashMap<>();
  public Map<Supplier<Ingredient>, Supplier<Ingredient>> foodOutputConversions = new HashMap<>();
  public Map<Supplier<Ingredient>, Supplier<Ingredient>> notFoodOutputConversions = new HashMap<>();
  public List<net.minecraft.world.item.Item> excludedRecipeOutputs = new ArrayList<>();

  /** The list of conversion recipes, i.e., our recipes */
  public List<CraftingRecipe> recipes = new ArrayList<>();

  /** The list of conversion recipe holders, i.e., our recipe holders */
  public List<RecipeHolder<CraftingRecipe>> newRecipeHolders = new ArrayList<>();

  /** The list of recipe holders for the recipes we have converted, i.e., vanilla's recipes */
  public List<RecipeHolder<CraftingRecipe>> oldRecipeHolders = new ArrayList<>();

  public void convertInput(Supplier<Ingredient> toConvert, Supplier<Ingredient> replacement) {
    genericConversions.put(toConvert, replacement);
  }

  public void convertInputForFood(
      Supplier<Ingredient> toConvert, Supplier<Ingredient> replacement) {
    foodOutputConversions.put(toConvert, replacement);
  }

  public void convertInputForNonFood(
      Supplier<Ingredient> toConvert, Supplier<Ingredient> replacement) {
    notFoodOutputConversions.put(toConvert, replacement);
  }

  public void excludeOutput(net.minecraft.world.item.Item outputToExclude) {
    excludedRecipeOutputs.add(outputToExclude);
  }

  public void convertRecipes(MinecraftServer server) {
    long millisecondsStart = System.currentTimeMillis();
    int recipesConverted = 0;

    RecipeManager manager = server.getRecipeManager();
    recipes = new ArrayList<>();
    for (RecipeHolder<?> holder : manager.getRecipes()) {
      Recipe<?> recipe = holder.value();
      if (shouldConvert(recipe)) {
        //noinspection unchecked - We know that the recipe is a CraftingRecipe because shouldConvert
        // returns false for anything else
        oldRecipeHolders.add((RecipeHolder<CraftingRecipe>) holder);
        CraftingRecipe newRecipe = convertRecipe((CraftingRecipe) recipe);
        recipes.add(newRecipe);
        newRecipeHolders.add(
            new RecipeHolder<>(
                ResourceKey.create(
                    Registries.RECIPE,
                    Identifier.fromNamespaceAndPath(
                        ModInfo.MODID_LOWER, "conversion_recipe_" + recipesConverted)),
                newRecipe));

        recipesConverted++;
      }
    }

    long timeSpentInMilliseconds = System.currentTimeMillis() - millisecondsStart;
    String timeTakenString = "took " + (timeSpentInMilliseconds / 1000.0f) + " seconds";
    VeganOption.Log.info(
        "Added " + recipesConverted + " Vegan Option conversion recipes (" + timeTakenString + ")");
  }

  public CraftingRecipe convertRecipe(CraftingRecipe recipe) {
    Recipe.CommonInfo commonInfo = new Recipe.CommonInfo(recipe.showNotification());
    CraftingRecipe.CraftingBookInfo bookInfo =
        new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group());

    if (recipe instanceof ShapelessRecipe s) {
      boolean isFood = isFood(s.assemble(CraftingInput.EMPTY));
      List<net.minecraft.world.item.crafting.Ingredient> newIngredients =
          createNewIngredientList(s.placementInfo().ingredients(), isFood);

      return new ShapelessRecipe(commonInfo, bookInfo, resultOf(s), newIngredients);
    } else if (recipe instanceof ShapedRecipe s) {
      boolean isFood = isFood(s.assemble(CraftingInput.EMPTY));
      List<Optional<net.minecraft.world.item.crafting.Ingredient>> oldIngredients =
          s.getIngredients();
      List<Optional<net.minecraft.world.item.crafting.Ingredient>> newIngredients =
          new ArrayList<>(oldIngredients.size());
      for (Optional<net.minecraft.world.item.crafting.Ingredient> ingredient : oldIngredients) {
        newIngredients.add(ingredient.map(i -> findIngredientOrSelf(i, isFood)));
      }

      ShapedRecipePattern newPattern = createPattern(s.getWidth(), s.getHeight(), newIngredients);

      return new ShapedRecipe(commonInfo, bookInfo, newPattern, resultOf(s));
    }
    return recipe;
  }

  private static net.minecraft.world.item.ItemStackTemplate resultOf(CraftingRecipe recipe) {
    return net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(
        recipe.assemble(CraftingInput.EMPTY));
  }

  private static ShapedRecipePattern createPattern(
      int width,
      int height,
      List<Optional<net.minecraft.world.item.crafting.Ingredient>> ingredients) {
    Map<Character, net.minecraft.world.item.crafting.Ingredient> key = new LinkedHashMap<>();
    List<String> pattern = new ArrayList<>(height);
    char nextSymbol = 'A';
    for (int row = 0; row < height; row++) {
      StringBuilder line = new StringBuilder();
      for (int col = 0; col < width; col++) {
        Optional<net.minecraft.world.item.crafting.Ingredient> ingredient =
            ingredients.get(row * width + col);
        if (ingredient.isPresent()) {
          char symbol = ingredientSymbols(key, ingredient.get());
          if (symbol == 0) {
            symbol = nextSymbol++;
            key.put(symbol, ingredient.get());
          }
          line.append(symbol);
        } else {
          line.append(ShapedRecipePattern.EMPTY_SLOT);
        }
      }
      pattern.add(line.toString());
    }
    return ShapedRecipePattern.of(key, pattern);
  }

  private static char ingredientSymbols(
      Map<Character, net.minecraft.world.item.crafting.Ingredient> key,
      net.minecraft.world.item.crafting.Ingredient ingredient) {
    for (Map.Entry<Character, net.minecraft.world.item.crafting.Ingredient> entry :
        key.entrySet()) {
      if (entry.getValue().equals(ingredient)) return entry.getKey();
    }
    return 0;
  }

  public boolean isFood(ItemStack itemStack) {
    if (itemStack.isEmpty()) return false;

    return itemStack.has(DataComponents.FOOD) || itemStack.getItem() == Items.CAKE;
  }

  public boolean shouldConvert(Recipe<?> recipe) {
    List<net.minecraft.world.item.crafting.Ingredient> ingredients = ingredientsOf(recipe);
    if (ingredients == null) return false;

    ItemStack result =
        recipe instanceof CraftingRecipe craftingRecipe
            ? craftingRecipe.assemble(CraftingInput.EMPTY)
            : ItemStack.EMPTY;
    if (excludedRecipeOutputs.contains(result.getItem())) return false;

    for (Ingredient ingredient : ingredients) {
      if (ingredient.isEmpty()) continue;
      if (findMatchingIngredient(genericConversions, ingredient) != null
          || findMatchingIngredient(foodOutputConversions, ingredient) != null
          || findMatchingIngredient(notFoodOutputConversions, ingredient) != null) return true;
    }
    return false;
  }

  @Nullable
  private static List<Ingredient> ingredientsOf(Recipe<?> recipe) {
    if (recipe instanceof ShapelessRecipe s) return s.placementInfo().ingredients();
    else if (recipe instanceof ShapedRecipe s) {
      List<Ingredient> ingredients = new ArrayList<>();
      for (Optional<Ingredient> ingredient : s.getIngredients())
        ingredient.ifPresent(ingredients::add);
      return ingredients;
    }
    return null;
  }

  private Ingredient findIngredientOrSelf(Ingredient in, boolean outputIsFood) {
    if (outputIsFood) {
      Ingredient foodIngredient = findMatchingIngredient(foodOutputConversions, in);
      if (foodIngredient != null) {
        return foodIngredient;
      }
      Ingredient genericIngredient = findMatchingIngredient(genericConversions, in);
      if (genericIngredient != null) {
        return genericIngredient;
      }
    } else {
      Ingredient nonFoodIngredient = findMatchingIngredient(notFoodOutputConversions, in);
      if (nonFoodIngredient != null) {
        return nonFoodIngredient;
      }
      Ingredient genericIngredient = findMatchingIngredient(genericConversions, in);
      if (genericIngredient != null) {
        return genericIngredient;
      }
    }
    return in;
  }

  private List<Ingredient> createNewIngredientList(
      List<Ingredient> oldIngredientList, boolean isOutputFood) {
    List<Ingredient> newIngredients = new ArrayList<>(oldIngredientList.size());

    for (Ingredient i : oldIngredientList) {
      newIngredients.add(findIngredientOrSelf(i, isOutputFood));
    }
    return newIngredients;
  }

  @Nullable
  private Ingredient findMatchingIngredient(
      Map<Supplier<Ingredient>, Supplier<Ingredient>> map, Ingredient toMatch) {
    for (Map.Entry<Supplier<Ingredient>, Supplier<Ingredient>> entry : map.entrySet()) {
      if (entry.getKey().get().equals(toMatch)) return entry.getValue().get();
    }
    return null;
  }
}
