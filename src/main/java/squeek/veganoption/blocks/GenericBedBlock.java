package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class GenericBedBlock extends BedBlock {
  private static final MapCodec<BedBlock> CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(DyeColor.CODEC.fieldOf("color").forGetter(b -> DyeColor.GREEN), propertiesCodec())
              .apply(i, GenericBedBlock::new));

  public GenericBedBlock(DyeColor color, BlockBehaviour.Properties properties) {
    super(DyeColor.GREEN, properties);
  }

  @Override
  public MapCodec<BedBlock> codec() {
    return CODEC;
  }
}
