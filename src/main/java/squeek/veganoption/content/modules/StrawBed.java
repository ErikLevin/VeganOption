package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import squeek.veganoption.blocks.StrawBedBlock;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.items.StrawBedItem;
import squeek.veganoption.registry.DeferredHolder;

public class StrawBed implements IContentModule {
  public static DeferredHolder<Block, StrawBedBlock> bedStrawBlock;
  public static Supplier<Item> bedStrawItem;

  @Override
  public void create() {
    bedStrawBlock = REGISTER_BLOCKS.register("straw_bed", StrawBedBlock::new);
    bedStrawItem =
        REGISTER_ITEMS.register(
            "straw_bed", () -> new StrawBedItem((BedBlock) bedStrawBlock.get()));
  }
}
