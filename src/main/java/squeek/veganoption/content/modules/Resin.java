package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import squeek.veganoption.blocks.DamagedSpruceLogBlock;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Resin implements IContentModule {
  public static DeferredHolder<Item, Item> resin;
  public static DeferredHolder<Item, Item> rosin;
  public static DeferredHolder<Block, DamagedSpruceLogBlock> damagedSpruceLog;
  public static DeferredHolder<Item, BlockItem> damagedSpruceLogItem;

  @Override
  public void create() {
    resin = REGISTER_ITEMS.register("resin", () -> new Item(RegistrationContext.itemProperties()));
    rosin = REGISTER_ITEMS.register("rosin", () -> new Item(RegistrationContext.itemProperties()));
    damagedSpruceLog = REGISTER_BLOCKS.register("damaged_spruce_log", DamagedSpruceLogBlock::new);
    damagedSpruceLogItem =
        REGISTER_ITEMS.register(
            "damaged_spruce_log",
            () -> new BlockItem(damagedSpruceLog.get(), RegistrationContext.itemProperties()));
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.SLIME_BALL),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.SLIMEBALLS));
  }
}
