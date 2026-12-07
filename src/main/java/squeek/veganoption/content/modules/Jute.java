package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import squeek.veganoption.blocks.JutePlantBlock;
import squeek.veganoption.blocks.RettableBlock;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.registry.RelationshipRegistry;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Jute implements IContentModule {
  public static DeferredHolder<Block, RettableBlock> juteBundled;
  public static DeferredHolder<Item, BlockItem> juteBundledItem;
  public static DeferredHolder<Block, JutePlantBlock> jutePlant;
  public static DeferredHolder<Item, Item> juteSeeds;
  public static DeferredHolder<Item, Item> juteStalk;
  public static DeferredHolder<Item, Item> juteFibre;

  public static final int JUTE_BASE_COLOR = 0x67ce0c;
  public static final int JUTE_RETTED_COLOR = 0xbfb57e;

  @Override
  public void create() {
    juteFibre =
        REGISTER_ITEMS.register("jute_fibre", () -> new Item(RegistrationContext.itemProperties()));
    juteStalk =
        REGISTER_ITEMS.register("jute_stalk", () -> new Item(RegistrationContext.itemProperties()));
    juteBundled =
        REGISTER_BLOCKS.register("bundled_jute", () -> new RettableBlock(juteFibre, 8, 15));
    juteBundledItem =
        REGISTER_ITEMS.register(
            "bundled_jute",
            () -> new BlockItem(juteBundled.get(), RegistrationContext.itemProperties()));
    jutePlant = REGISTER_BLOCKS.register("jute_plant", JutePlantBlock::new);
    // ItemNameBlockItem is gone in 26.2; seeds are plain BlockItems over their crop block (like
    // vanilla wheat seeds)
    juteSeeds =
        REGISTER_ITEMS.register(
            "jute_seeds",
            () -> new BlockItem(jutePlant.get(), RegistrationContext.itemProperties()));
  }

  // TODO: reimplement item/block colors for bundled jute (retting stages) and the jute plant
  // (growth stages);
  //  tints are data-driven in 26.2 and need tint sources registered in
  // ItemTintSources/BlockTintSources plus model JSONs

  @Override
  public void finish() {
    RelationshipRegistry.addRelationship(juteFibre.get(), juteBundledItem.get());
  }
}
