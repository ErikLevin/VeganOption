package squeek.veganoption.content.modifiers;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.mixins.ResultSlotMixin;

/**
 * Use this modifier to override an item's craftRemainder for a given recipe output. For example,
 * forcing the consumption of a bucket rather than just the water inside the bucket, when crafting
 * Item A. <br>
 * The 1.10 and earlier system included adding new craftRemainders with this modifier. That is now
 * handled by {@link squeek.veganoption.content.recipes.ShapelessDamageItemRecipe}, which serves the
 * same purpose the old system served -- we only used this to damage soap and flint and steels when
 * used in our recipes. <br>
 * TODO: We may consider in the future creating a new recipe type for craft remainder overrides
 * rather than using this brute-force method. For now, this works fine, albeit a bit needlessly
 * hacky given the new APIs.
 */
public class CraftingModifier {
  public HashMap<Item, Supplier<Ingredient[]>> craftRemainderOverrides = new HashMap<>();

  public void addInputsToRemoveForOutput(Item output, Supplier<Ingredient[]> inputs) {
    craftRemainderOverrides.put(output, inputs);
  }

  /** Invoked by {@link ResultSlotMixin} when a player takes the result out of a crafting table. */
  public static void onItemCrafted(
      Player player, ItemStack crafted, CraftingContainer craftingContainer) {
    Modifiers.crafting.handleItemCrafted(crafted, craftingContainer);
  }

  public void handleItemCrafted(ItemStack crafted, CraftingContainer craftingContainer) {
    List<Ingredient> inputsToRemove = getInputsToRemoveForOutput(crafted.getItem());

    if (inputsToRemove.isEmpty()) return;

    for (int i = 0; i < craftingContainer.getContainerSize(); i++) {
      ItemStack stackInSlot = craftingContainer.getItem(i);
      if (!stackInSlot.isEmpty()) {
        for (Ingredient inputToRemove : inputsToRemove) {
          if (inputToRemove.test(stackInSlot)) {
            stackInSlot.shrink(1);
            break;
          }
        }
      }
    }
  }

  public List<Ingredient> getInputsToRemoveForOutput(Item output) {
    List<Ingredient> inputsToRemove = new ArrayList<>();
    for (Map.Entry<Item, Supplier<Ingredient[]>> entry : craftRemainderOverrides.entrySet()) {
      if (entry.getKey() == output) {
        inputsToRemove.addAll(Arrays.asList(entry.getValue().get()));
      }
    }
    return inputsToRemove;
  }
}
