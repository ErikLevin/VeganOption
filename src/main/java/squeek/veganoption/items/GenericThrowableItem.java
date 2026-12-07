package squeek.veganoption.items;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import squeek.veganoption.helpers.RandomHelper;
import squeek.veganoption.registry.RegistrationContext;

public abstract class GenericThrowableItem extends Item implements ProjectileItem {
  public static final float DEFAULT_THROWSPEED = 1.5F;

  public SoundEvent throwSound;
  public float throwSpeed;

  public GenericThrowableItem() {
    this(DEFAULT_THROWSPEED);
  }

  public GenericThrowableItem(float throwSpeed) {
    this(SoundEvents.ARROW_SHOOT, throwSpeed);
  }

  public GenericThrowableItem(SoundEvent throwSound) {
    this(throwSound, DEFAULT_THROWSPEED);
  }

  public GenericThrowableItem(SoundEvent throwSound, float throwSpeed) {
    super(RegistrationContext.itemProperties());
    this.throwSound = throwSound;
    this.throwSpeed = throwSpeed;

    DispenserBlock.registerBehavior(this, new GenericThrowableItem.DispenserBehavior(this));
  }

  @Override
  public InteractionResult use(Level level, Player player, InteractionHand hand) {
    ItemStack inHand = player.getItemInHand(hand);
    player.playSound(throwSound, 0.5F, 0.4F / (RandomHelper.random.nextFloat() * 0.4F + 0.8F));

    if (level instanceof ServerLevel serverLevel) {
      ThrowableItemProjectile entity = getNewProjectile(inHand, serverLevel, player);
      entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, throwSpeed, 1.0F);
      serverLevel.addFreshEntity(entity);
    }

    inHand.consume(1, player);

    return InteractionResult.SUCCESS;
  }

  @Override
  public Projectile asProjectile(
      Level level, Position position, ItemStack itemStack, Direction direction) {
    return getNewProjectile(itemStack, level, position.x(), position.y(), position.z());
  }

  public abstract ThrowableItemProjectile getNewProjectile(
      ItemStack thrownItem, Level level, Player thrower);

  public abstract ThrowableItemProjectile getNewProjectile(
      ItemStack thrownItem, Level level, double x, double y, double z);

  public static class DispenserBehavior extends ProjectileDispenseBehavior {
    public GenericThrowableItem genericThrowableItem;

    public DispenserBehavior(GenericThrowableItem genericThrowableItem) {
      super(genericThrowableItem);
      this.genericThrowableItem = genericThrowableItem;
    }
  }
}
