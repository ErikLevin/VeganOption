package squeek.veganoption.content.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import squeek.veganoption.VeganOption;
import squeek.veganoption.content.modules.Egg;

public class EggRecipe extends CustomRecipe {
  public static final RecipeSerializer<EggRecipe> SERIALIZER =
      new RecipeSerializer<>(
          com.mojang.serialization.MapCodec.unit(new EggRecipe()),
          net.minecraft.network.codec.StreamCodec.unit(new EggRecipe()));

  @Override
  public boolean matches(CraftingInput input, Level level) {
    return !getItemToEgg(input).isEmpty();
  }

  @Override
  public ItemStack assemble(CraftingInput input) {
    ItemStack toEgg = getItemToEgg(input);
    if (!toEgg.isEmpty()) {
      ItemStack eggStack = new ItemStack(Egg.plasticEgg.get());
      eggStack.set(VeganOption.CONTAINED_ITEM.get(), toEgg);
      return eggStack;
    }
    return ItemStack.EMPTY;
  }

  @NotNull
  private ItemStack getItemToEgg(CraftingInput input) {
    ItemStack output = null;
    int eggs = 0;
    int nonEggs = 0;
    for (int i = 0; i < input.size(); i++) {
      ItemStack itemStack = input.getItem(i);
      if (!itemStack.isEmpty()) {
        if (itemStack.getItem() == Egg.plasticEgg.get()) eggs++;
        else {
          nonEggs++;
          if (output == null) output = itemStack.copy();
        }
      }
    }

    return eggs == 1 && nonEggs == 1 ? output : ItemStack.EMPTY;
  }

  @Override
  public RecipeSerializer<? extends CustomRecipe> getSerializer() {
    return SERIALIZER;
  }
}
