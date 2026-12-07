package squeek.veganoption.items;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import squeek.veganoption.VeganOption;
import squeek.veganoption.entities.ThrownPlasticEgg;
import squeek.veganoption.helpers.LangHelper;

public class PlasticEggItem extends GenericThrowableItem {
  public PlasticEggItem() {
    super();
  }

  @Override
  public ThrowableItemProjectile getNewProjectile(
      ItemStack thrownItem, Level level, Player thrower) {
    if (hasItem(thrownItem))
      return new ThrownPlasticEgg(getContainedItem(thrownItem), thrower, level);

    return new ThrownPlasticEgg(null, thrower, level);
  }

  @Override
  public ThrowableItemProjectile getNewProjectile(
      ItemStack thrownItem, Level level, double x, double y, double z) {
    if (hasItem(thrownItem))
      return new ThrownPlasticEgg(getContainedItem(thrownItem), x, y, z, level);

    return new ThrownPlasticEgg(null, x, y, z, level);
  }

  @Override
  public void appendHoverText(
      ItemStack stack,
      Item.TooltipContext context,
      TooltipDisplay display,
      Consumer<Component> tooltip,
      TooltipFlag flag) {
    if (hasItem(stack) && display.shows(DataComponents.ITEM_NAME)) {
      Item containedItem = getContainedItem(stack);
      tooltip.accept(
          Component.literal(
                  LangHelper.translateRaw(
                      getDescriptionId() + ".tooltip",
                      LangHelper.translateRaw(containedItem.getDescriptionId())))
              .withStyle(ChatFormatting.GRAY));
    }
  }

  private Item getContainedItem(ItemStack self) {
    ItemStack contained = self.get(VeganOption.CONTAINED_ITEM.get());
    return contained != null ? contained.getItem() : null;
  }

  private boolean hasItem(ItemStack self) {
    ItemStack contained = self.get(VeganOption.CONTAINED_ITEM.get());
    return contained != null && !contained.isEmpty();
  }
}
