package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import squeek.veganoption.blocks.ToxicMushroomBlock;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class ToxicMushroom implements IContentModule {
  public static DeferredHolder<Item, BlockItem> falseMorel;
  public static DeferredHolder<Item, Item> falseMorelFermented;
  public static DeferredHolder<Block, ToxicMushroomBlock> falseMorelBlock;

  @Override
  public void create() {
    falseMorel =
        REGISTER_ITEMS.register(
            "false_morel",
            () ->
                new BlockItem(
                    falseMorelBlock.get(),
                    RegistrationContext.itemProperties().food(Foods.SPIDER_EYE)));
    falseMorelFermented =
        REGISTER_ITEMS.register(
            "false_morel_fermented", () -> new Item(RegistrationContext.itemProperties()));
    falseMorelBlock =
        REGISTER_BLOCKS.register(
            "false_morel",
            () ->
                new ToxicMushroomBlock(
                    RegistrationContext.blockPropertiesOfLegacyCopy(Blocks.RED_MUSHROOM)));
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.SPIDER_EYE),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.REAGENT_POISONOUS));
    Modifiers.recipes.excludeOutput(Items.FERMENTED_SPIDER_EYE);
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.FERMENTED_SPIDER_EYE),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.REAGENT_FERMENTED));

    // TODO: brewing is data-driven now; needs brewing recipe JSONs for:
    //  - water + false morel -> mundane
    //  - awkward + false morel -> poison
    //  - night vision/long night vision + fermented false morel -> (long) invisibility
    //  - leaping/long leaping/swiftness/long swiftness + fermented false morel -> (long) slowness
    //  - healing/strong healing/poison/long poison/strong poison + fermented false morel ->
    // (strong) harming
    //  - water + fermented false morel -> weakness
  }
}
