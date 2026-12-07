package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import squeek.veganoption.blocks.KapokBlock;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Kapok implements IContentModule {
  public static DeferredHolder<Item, Item> kapokTuft;
  public static Map<DyeColor, DeferredHolder<Block, KapokBlock>> kapokBlocks =
      new EnumMap<>(DyeColor.class);
  public static Map<DyeColor, DeferredHolder<Item, BlockItem>> kapokBlockItems =
      new EnumMap<>(DyeColor.class);
  private static Map<DyeColor, Supplier<Item>> woolBlockItems = new EnumMap<>(DyeColor.class);

  @Override
  public void create() {
    kapokTuft =
        REGISTER_ITEMS.register("kapok_tuft", () -> new Item(RegistrationContext.itemProperties()));
    for (DyeColor color : DyeColor.values()) {
      kapokBlocks.put(
          color, REGISTER_BLOCKS.register(color.getName() + "_kapok", () -> new KapokBlock(color)));
      kapokBlockItems.put(
          color,
          REGISTER_ITEMS.register(
              color.getName() + "_kapok",
              () ->
                  new BlockItem(
                      kapokBlocks.get(color).get(), RegistrationContext.itemProperties())));
    }

    // As far as I can tell, there's no field anywhere in vanilla that ties DyeColors to wool items
    // or blocks. So we have to do it ourselves.
    woolBlockItems.put(DyeColor.WHITE, () -> Items.WOOL.pick(DyeColor.WHITE));
    woolBlockItems.put(DyeColor.ORANGE, () -> Items.WOOL.pick(DyeColor.ORANGE));
    woolBlockItems.put(DyeColor.MAGENTA, () -> Items.WOOL.pick(DyeColor.MAGENTA));
    woolBlockItems.put(DyeColor.LIGHT_BLUE, () -> Items.WOOL.pick(DyeColor.LIGHT_BLUE));
    woolBlockItems.put(DyeColor.YELLOW, () -> Items.WOOL.pick(DyeColor.YELLOW));
    woolBlockItems.put(DyeColor.LIME, () -> Items.WOOL.pick(DyeColor.LIME));
    woolBlockItems.put(DyeColor.PINK, () -> Items.WOOL.pick(DyeColor.PINK));
    woolBlockItems.put(DyeColor.GRAY, () -> Items.WOOL.pick(DyeColor.GRAY));
    woolBlockItems.put(DyeColor.LIGHT_GRAY, () -> Items.WOOL.pick(DyeColor.LIGHT_GRAY));
    woolBlockItems.put(DyeColor.CYAN, () -> Items.WOOL.pick(DyeColor.CYAN));
    woolBlockItems.put(DyeColor.PURPLE, () -> Items.WOOL.pick(DyeColor.PURPLE));
    woolBlockItems.put(DyeColor.BLUE, () -> Items.WOOL.pick(DyeColor.BLUE));
    woolBlockItems.put(DyeColor.BROWN, () -> Items.WOOL.pick(DyeColor.BROWN));
    woolBlockItems.put(DyeColor.GREEN, () -> Items.WOOL.pick(DyeColor.GREEN));
    woolBlockItems.put(DyeColor.RED, () -> Items.WOOL.pick(DyeColor.RED));
    woolBlockItems.put(DyeColor.BLACK, () -> Items.WOOL.pick(DyeColor.BLACK));
  }

  @Override
  public void finish() {
    for (DyeColor color : DyeColor.values()) {
      // TODO: Any generic uses of wool? Without OreDictionary wildcards, I'm not sure how we'll
      // handle that.
      Modifiers.recipes.convertInput(
          () -> Ingredient.of(woolBlockItems.get(color).get()),
          () ->
              ContentHelper.tagIngredient(
                  ContentHelper.ItemTags.BEDDING_MATERIALS_BY_COLOR.get(color)));
      Modifiers.recipes.excludeOutput(woolBlockItems.get(color).get());
    }
  }
}
