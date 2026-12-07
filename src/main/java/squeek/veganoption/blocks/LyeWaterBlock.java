package squeek.veganoption.blocks;

import static squeek.veganoption.ModInfo.MODID_LOWER;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import squeek.veganoption.content.modules.Soap;
import squeek.veganoption.registry.RegistrationContext;

public class LyeWaterBlock extends LiquidBlock {
  private static final ResourceKey<DamageType> LYE_DAMAGE_TYPE =
      ResourceKey.create(
          Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(MODID_LOWER, "lye_water"));
  private static final MapCodec<LiquidBlock> CODEC = simpleCodec(p -> new LyeWaterBlock());

  public LyeWaterBlock() {
    super(
        (FlowingFluid) Soap.fluidLyeWaterStill.get(),
        RegistrationContext.blockProperties()
            .mapColor(MapColor.COLOR_BROWN)
            .replaceable()
            .noCollision()
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid()
            .sound(SoundType.EMPTY));
  }

  @Override
  public MapCodec<LiquidBlock> codec() {
    return CODEC;
  }

  @Override
  protected void entityInside(
      BlockState state,
      Level level,
      BlockPos pos,
      Entity entity,
      InsideBlockEffectApplier effectApplier,
      boolean isPrecise) {
    if (entity instanceof LivingEntity) {
      DamageSource source = level.damageSources().source(LYE_DAMAGE_TYPE);
      entity.hurt(source, 0.5f);
    }
    super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
  }
}
