package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class DollsEye implements IContentModule {
  public static final FoodProperties FOOD_PROPERTIES =
      new FoodProperties.Builder().nutrition(2).saturationModifier(0.8f).build();

  // TODO: brewing is data-driven now; needs brewing recipe JSONs for poison (awkward + doll's eye)
  // and mundane (water + doll's eye)
  public static final Consumable CONSUMABLE =
      Consumables.defaultFood()
          .onConsume(
              new ApplyStatusEffectsConsumeEffect(
                  new MobEffectInstance(MobEffects.POISON, 100, 0), 1f))
          .build();

  public static DeferredHolder<Item, Item> dollsEye;

  @Override
  public void create() {
    dollsEye =
        REGISTER_ITEMS.register(
            "dolls_eye",
            () -> new Item(RegistrationContext.itemProperties().food(FOOD_PROPERTIES, CONSUMABLE)));
  }
}
