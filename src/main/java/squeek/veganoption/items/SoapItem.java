package squeek.veganoption.items;

import java.util.List;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import squeek.veganoption.registry.RegistrationContext;

public class SoapItem extends Item {
  public SoapItem() {
    super(RegistrationContext.itemProperties().stacksTo(1).durability(4));
    DispenserBlock.registerBehavior(this, new SoapItem.DispenserBehavior());
  }

  @Override
  public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
    return ItemUseAnimation.EAT;
  }

  @Override
  public int getUseDuration(ItemStack itemStack, LivingEntity user) {
    return 32;
  }

  /**
   * A way to cure potion effects. Note: the NeoForge effect-cure system (which allowed other mods
   * to mark effects as uncurable) has no Fabric equivalent, so all effects are simply removed.
   */
  public static void cureAllCurablePotionEffects(Player player) {
    player.removeAllEffects();
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
    if (!level.isClientSide()) {
      entity.removeAllEffects();
      stack.hurtAndBreak(1, entity, entity.getUsedItemHand());
    }
    return super.finishUsingItem(stack, level, entity);
  }

  @Override
  public InteractionResult use(Level level, Player player, InteractionHand hand) {
    ItemUtils.startUsingInstantly(level, player, hand);
    return InteractionResult.SUCCESS;
  }

  public static class DispenserBehavior extends DefaultDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
      List<LivingEntity> entitiesInFront =
          blockSource
              .level()
              .getEntitiesOfClass(
                  LivingEntity.class,
                  new AABB(
                      blockSource
                          .pos()
                          .relative(blockSource.state().getValue(DispenserBlock.FACING))));

      LivingEntity mostDirtyEntity = null;
      for (LivingEntity entityInFront : entitiesInFront) {
        if (mostDirtyEntity == null
            || entityInFront.getActiveEffects().size() > mostDirtyEntity.getActiveEffects().size())
          mostDirtyEntity = entityInFront;
      }
      if (mostDirtyEntity != null) {
        mostDirtyEntity.removeAllEffects();

        itemStack.hurtAndBreak(
            1,
            blockSource.level(),
            null,
            item -> {
              /* do nothing */
            });
        return itemStack;
      }
      return super.execute(blockSource, itemStack);
    }
  }
}
