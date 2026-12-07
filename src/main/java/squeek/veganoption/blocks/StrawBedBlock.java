package squeek.veganoption.blocks;

import static squeek.veganoption.ModInfo.MODID_LOWER;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import squeek.veganoption.content.modules.StrawBed;
import squeek.veganoption.registry.RegistrationContext;

public class StrawBedBlock extends BedBlock {
  private static final ResourceKey<DamageType> ITCHY_DAMAGE_TYPE =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(MODID_LOWER, "itchy_bed"));
  private static final MapCodec<BedBlock> CODEC =
      RecordCodecBuilder.mapCodec(i ->
          i.group(
                  DyeColor.CODEC.fieldOf("color").forGetter(b -> DyeColor.YELLOW),
                  propertiesCodec())
              .apply(i, (color, properties) -> new StrawBedBlock(properties)));
  public static final int ITCH_DAMAGE = 2;

  // registered here instead of the old NeoForge event-bus registration in the constructor;
  // the class is initialized when the StrawBed module registers this block
  static {
    EntitySleepEvents.STOP_SLEEPING.register(StrawBedBlock::onWakeUp);
  }

  public StrawBedBlock() {
    this(
        RegistrationContext.blockProperties()
            .mapColor(state ->
                state.getValue(BedBlock.PART) == BedPart.FOOT
                    ? MapColor.COLOR_YELLOW
                    : MapColor.WOOL)
            .sound(SoundType.WOOD)
            .strength(0.2F)
            .noOcclusion()
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY));
  }

  public StrawBedBlock(BlockBehaviour.Properties properties) {
    super(DyeColor.YELLOW, properties);
  }

  // The old NeoForge PlayerWakeUpEvent could distinguish a successful full-night sleep
  // (the server waking all sleeping players) from manually getting out of bed early.
  // Fabric's EntitySleepEvents.STOP_SLEEPING fires for every wake-up, so approximate the
  // "slept through the night" case by checking that it is daytime after waking up.
  private static void onWakeUp(LivingEntity entity, BlockPos sleepingPos) {
    Level level = entity.level();

    if (!level.getBlockState(sleepingPos).is(StrawBed.bedStrawBlock.get())) return;

    if (!level.isBrightOutside()) return;

    if (!level.isClientSide() && entity instanceof Player player) {
      DamageSource itchyDamageSource = level.damageSources().source(ITCHY_DAMAGE_TYPE);
      player.hurt(itchyDamageSource, ITCH_DAMAGE);
    }
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    // The vanilla bed uses a BlockEntityRenderer in order to render the colors. The straw bed can't
    // be dyed, so we can just use a json model.
    return RenderShape.MODEL;
  }

  @Override
  public MapCodec<BedBlock> codec() {
    return CODEC;
  }
}
