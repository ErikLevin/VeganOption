package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_ENTITIES;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;
import static squeek.veganoption.VeganOption.REGISTER_RECIPESERIALIZERS;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.content.modifiers.EggModifier;
import squeek.veganoption.content.recipes.EggRecipe;
import squeek.veganoption.content.recipes.InputItemStack;
import squeek.veganoption.content.recipes.PistonCraftingRecipe;
import squeek.veganoption.content.registry.PistonCraftingRegistry;
import squeek.veganoption.entities.ThrownPlasticEgg;
import squeek.veganoption.items.PlasticEggItem;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Egg implements IContentModule {
  public static DeferredHolder<Item, Item> potatoStarch;
  public static DeferredHolder<Item, Item> appleSauce;
  public static DeferredHolder<Item, PlasticEggItem> plasticEgg;
  public static Supplier<EntityType<ThrownPlasticEgg>> plasticEggEntityType;
  public static Supplier<RecipeSerializer<EggRecipe>> eggRecipeSerializer;

  @Override
  public void create() {
    appleSauce =
        REGISTER_ITEMS.register(
            "apple_sauce",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .craftRemainder(Items.BOWL)
                        .food(
                            new FoodProperties.Builder()
                                .nutrition(3)
                                .saturationModifier(1f)
                                .build())));
    potatoStarch =
        REGISTER_ITEMS.register(
            "potato_starch", () -> new Item(RegistrationContext.itemProperties()));
    plasticEgg = REGISTER_ITEMS.register("plastic_egg", PlasticEggItem::new);

    plasticEggEntityType =
        REGISTER_ENTITIES.register(
            "plastic_egg",
            () ->
                EntityType.Builder.<ThrownPlasticEgg>of(ThrownPlasticEgg::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .updateInterval(1)
                    .clientTrackingRange(80)
                    .alwaysUpdateVelocity(true)
                    .build(
                        ResourceKey.create(
                            Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(MODID_LOWER, "plastic_egg"))));

    eggRecipeSerializer =
        REGISTER_RECIPESERIALIZERS.register(
            "plastic_egg_recipe", () -> squeek.veganoption.content.recipes.EggRecipe.SERIALIZER);
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void registerRenderers() {
    EntityRendererRegistry.register(plasticEggEntityType.get(), ThrownItemRenderer::new);
  }

  @Override
  public void finish() {
    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new ItemStack(potatoStarch.get()), new InputItemStack(Items.POTATO)));

    Modifiers.eggs.addItem(
        Items.GUNPOWDER,
        new EggModifier() {
          @Override
          public void onHitGeneric(HitResult hitResult, ThrownPlasticEgg eggEntity) {
            eggEntity
                .level()
                .explode(
                    eggEntity.getOwner(),
                    eggEntity.getBlockX(),
                    eggEntity.getBlockY(),
                    eggEntity.getBlockZ(),
                    2F,
                    Level.ExplosionInteraction.BLOCK);
          }
        });
    EggModifier growModifier =
        new EggModifier() {
          @Override
          public void onHitBlock(BlockHitResult hitResult, ThrownPlasticEgg eggEntity) {
            Level level = eggEntity.level();
            if (level.isClientSide()) return;
            BlockPos posToGrow = hitResult.getBlockPos();
            BlockState stateToGrow = level.getBlockState(posToGrow);
            Block blockToGrow = stateToGrow.getBlock();
            if (blockToGrow instanceof BonemealableBlock bonemealable
                && bonemealable.isValidBonemealTarget(level, posToGrow, stateToGrow)
                && level instanceof ServerLevel serverLevel
                && bonemealable.isBonemealSuccess(level, level.getRandom(), posToGrow, stateToGrow))
              bonemealable.performBonemeal(serverLevel, level.getRandom(), posToGrow, stateToGrow);
          }
        };
    Modifiers.eggs.addItem(Items.BONE_MEAL, growModifier);
    // todo: compat module
    Modifiers.eggs.addItem(Composting.fertilizer.get(), growModifier);

    Modifiers.eggs.addItem(
        Items.FIRE_CHARGE,
        new EggModifier() {
          @Override
          public void onHitEntity(EntityHitResult hitResult, ThrownPlasticEgg eggEntity) {
            playFireChargeSound(
                hitResult.getEntity().level(), hitResult.getEntity().blockPosition());
            hitResult.getEntity().igniteForSeconds(2);
          }

          @Override
          public void onHitBlock(BlockHitResult hitResult, ThrownPlasticEgg eggEntity) {
            Level level = eggEntity.level();
            Direction dir = hitResult.getDirection();
            BlockPos relativePos = hitResult.getBlockPos().relative(dir);
            if (BaseFireBlock.canBePlacedAt(level, relativePos, dir)) {
              playFireChargeSound(level, relativePos);
              level.setBlockAndUpdate(relativePos, BaseFireBlock.getState(level, relativePos));
            }
          }

          private void playFireChargeSound(Level level, BlockPos pos) {
            level.playSound(
                null,
                pos,
                SoundEvents.FIRECHARGE_USE,
                SoundSource.BLOCKS,
                1.0F,
                level.getRandom().nextFloat() * 0.4F + 0.8F);
          }
        });

    Modifiers.recipes.convertInputForFood(
        () -> Ingredient.of(Items.EGG),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGG_BAKING));
    Modifiers.recipes.convertInputForFood(
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGGS),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGG_BAKING));
    Modifiers.recipes.convertInputForNonFood(
        () -> Ingredient.of(Items.EGG),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGG_OBJECT));
    Modifiers.recipes.convertInputForNonFood(
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGGS),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.EGG_OBJECT));
  }
}
