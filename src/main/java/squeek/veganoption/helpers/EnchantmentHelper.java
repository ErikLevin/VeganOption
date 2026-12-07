package squeek.veganoption.helpers;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class EnchantmentHelper {
  public static int getFortuneModifier(LivingEntity entity) {
    Holder<Enchantment> fortune =
        entity
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.FORTUNE);
    return getEnchantmentLevel(fortune, entity);
  }

  public static boolean getSilkTouchModifier(LivingEntity entity) {
    Holder<Enchantment> silkTouch =
        entity
            .registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.SILK_TOUCH);
    return getEnchantmentLevel(silkTouch, entity) > 0;
  }
}
