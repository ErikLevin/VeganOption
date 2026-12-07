package squeek.veganoption.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import squeek.veganoption.registry.RegistrationContext;

public class KapokBlock extends Block {
  private static final MapCodec<KapokBlock> CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(DyeColor.CODEC.fieldOf("color").forGetter(b -> DyeColor.WHITE))
              .apply(i, KapokBlock::new));

  public KapokBlock(DyeColor color) {
    super(
        RegistrationContext.blockProperties()
            .mapColor(color.getMapColor())
            .instrument(NoteBlockInstrument.GUITAR)
            .strength(0.8F)
            .sound(SoundType.WOOL)
            .ignitedByLava()
            .strength(0.8F));
  }

  @Override
  protected MapCodec<? extends Block> codec() {
    return CODEC;
  }
}
