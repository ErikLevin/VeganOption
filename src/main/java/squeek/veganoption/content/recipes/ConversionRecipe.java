package squeek.veganoption.content.recipes;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import squeek.veganoption.content.Modifiers;

public class ConversionRecipe extends CustomRecipe {
  public static final MapCodec<ConversionRecipe> MAP_CODEC = MapCodec.unit(new ConversionRecipe());
  public static final StreamCodec<RegistryFriendlyByteBuf, ConversionRecipe> STREAM_CODEC =
      StreamCodec.unit(new ConversionRecipe());
  public static final RecipeSerializer<ConversionRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  private final Map<List<ItemStack>, CraftingRecipe> cachedRecipes = new HashMap<>();

  @Override
  public boolean matches(CraftingInput input, Level level) {
    for (CraftingRecipe recipe : Modifiers.recipes.recipes) {
      if (recipe.matches(input, level)) {
        cachedRecipes.put(input.items(), recipe);
        return true;
      }
    }

    return false;
  }

  @Override
  public ItemStack assemble(CraftingInput input) {
    CraftingRecipe recipe = cachedRecipes.get(input.items());
    return recipe != null ? recipe.assemble(input) : ItemStack.EMPTY;
  }

  @Override
  public RecipeSerializer<? extends CustomRecipe> getSerializer() {
    return SERIALIZER;
  }
}
