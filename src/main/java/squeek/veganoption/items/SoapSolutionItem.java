package squeek.veganoption.items;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import squeek.veganoption.entities.BlownSoapBubble;
import squeek.veganoption.registry.RegistrationContext;

public class SoapSolutionItem extends Item implements ProjectileItem {
  public static final float BUBBLE_INITIAL_VELOCITY = 0.3f;

  public SoapSolutionItem() {
    super(RegistrationContext.itemProperties().durability(15).craftRemainder(Items.GLASS_BOTTLE));
    DispenserBlock.registerBehavior(this, new SoapSolutionItem.DispenserBehavior(this));
  }

  @Override
  public ItemUseAnimation getUseAnimation(ItemStack stack) {
    return ItemUseAnimation.DRINK;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return 16;
  }

  @Override
  public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
    if (!level.isClientSide() && entity instanceof Player player) {
      BlownSoapBubble bubble = new BlownSoapBubble(level, player);
      bubble.shootFromRotation(
          player, player.getXRot(), player.getYRot(), 0.0F, BUBBLE_INITIAL_VELOCITY, 1.0F);
      level.addFreshEntity(bubble);
    }

    itemStack.hurtAndBreak(1, entity, entity.getUsedItemHand());

    if (itemStack.getCount() == 0) {
      ItemStackTemplate craftingRemainder = itemStack.getItem().getCraftingRemainder();
      if (craftingRemainder != null) {
        return craftingRemainder.create();
      }
    }

    return super.finishUsingItem(itemStack, level, entity);
  }

  @Override
  public InteractionResult use(Level level, Player player, InteractionHand hand) {
    return ItemUtils.startUsingInstantly(level, player, hand);
  }

  @Override
  public Projectile asProjectile(
      Level level, Position position, ItemStack itemStack, Direction direction) {
    return new BlownSoapBubble(level, position.x(), position.y(), position.z());
  }

  @Override
  public ProjectileItem.DispenseConfig createDispenseConfig() {
    return ProjectileItem.DispenseConfig.builder().power(0.5f).build();
  }

  public static class DispenserBehavior extends ProjectileDispenseBehavior {
    public DispenserBehavior(Item item) {
      super(item);
    }

    @Override
    public ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
      // counteract the shrink in super.execute
      itemStack.grow(1);
      super.execute(blockSource, itemStack);

      itemStack.hurtAndBreak(
          1,
          blockSource.level(),
          null,
          item -> {
            /* do nothing */
          });
      if (itemStack.getCount() == 0) {
        ItemStackTemplate craftingRemainder = itemStack.getItem().getCraftingRemainder();
        if (craftingRemainder != null) {
          return craftingRemainder.create();
        }
      }
      return itemStack;
    }
  }
}
