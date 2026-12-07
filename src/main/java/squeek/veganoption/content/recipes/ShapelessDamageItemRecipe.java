package squeek.veganoption.content.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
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
 * A variation of the ShapelessRecipe which damages damageable items in the recipe rather than
 * deleting them.
 */
public class ShapelessDamageItemRecipe extends NormalCraftingRecipe {
  public static final MapCodec<ShapelessDamageItemRecipe> MAP_CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(
                  CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
                  ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result),
                  Ingredient.CODEC
                      .listOf(1, 9)
                      .fieldOf("ingredients")
                      .forGetter(o -> o.ingredients))
              .apply(i, ShapelessDamageItemRecipe::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessDamageItemRecipe> STREAM_CODEC =
      StreamCodec.composite(
          CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
          o -> o.bookInfo,
          ItemStackTemplate.STREAM_CODEC,
          o -> o.result,
          Ingredient.CONTENTS_STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()),
          o -> o.ingredients,
          ShapelessDamageItemRecipe::new);
  public static final RecipeSerializer<ShapelessDamageItemRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  private final ItemStackTemplate result;
  private final List<Ingredient> ingredients;

  public ShapelessDamageItemRecipe(
      CraftingRecipe.CraftingBookInfo bookInfo,
      ItemStackTemplate result,
      List<Ingredient> ingredients) {
    super(new Recipe.CommonInfo(true), bookInfo);
    this.result = result;
    this.ingredients = ingredients;
  }

  @Override
  public RecipeSerializer<? extends NormalCraftingRecipe> getSerializer() {
    return SERIALIZER;
  }

  @Override
  public boolean matches(CraftingInput input, Level level) {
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
  public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
    NonNullList<ItemStack> craftRemainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
    for (int i = 0; i < input.size(); i++) {
      ItemStack stackInSlot = input.getItem(i);
      ItemStackTemplate remainder = stackInSlot.getItem().getCraftingRemainder();
      if (remainder != null) {
        craftRemainders.set(i, remainder.create());
      } else if (stackInSlot.isDamageableItem()) {
        ItemStack copy = stackInSlot.copy();
        // damage the item manually; the crafting context has no level/player for hurtAndBreak
        copy.setDamageValue(copy.getDamageValue() + 1);
        if (copy.getDamageValue() >= copy.getMaxDamage()) copy.shrink(1);
        craftRemainders.set(i, copy);
      }
    }
    return craftRemainders;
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
