package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKENTITIES;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;
import static squeek.veganoption.VeganOption.REGISTER_MENUS;

import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import squeek.veganoption.blocks.CompostBlock;
import squeek.veganoption.blocks.ComposterBlock;
import squeek.veganoption.blocks.MushroomCompostBlock;
import squeek.veganoption.blocks.entities.ComposterBlockEntity;
import squeek.veganoption.blocks.renderers.ComposterRenderer;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.content.registry.RelationshipRegistry;
import squeek.veganoption.gui.ComposterMenu;
import squeek.veganoption.gui.ComposterScreen;
import squeek.veganoption.network.ComposterTumblePacketPayload;
import squeek.veganoption.network.NetworkHelper;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Composting implements IContentModule {
  public static DeferredHolder<Block, ComposterBlock> composter;
  public static DeferredHolder<Item, BlockItem> composterItem;
  public static Supplier<BlockEntityType<ComposterBlockEntity>> composterEntityType;
  public static Supplier<MenuType<ComposterMenu>> composterMenuType;
  public static DeferredHolder<Item, Item> rottenPlants;
  public static DeferredHolder<Block, CompostBlock> compost;
  public static DeferredHolder<Item, BlockItem> compostItem;
  public static DeferredHolder<Block, MushroomCompostBlock> mushroomCompost;
  public static DeferredHolder<Item, BlockItem> mushroomCompostItem;
  public static DeferredHolder<Block, Block> spentCompost;
  public static DeferredHolder<Item, BlockItem> spentCompostItem;
  public static DeferredHolder<Item, Item> fertilizer;

  private static final FoodProperties ROTTEN_PLANTS_FOOD =
      new FoodProperties.Builder().nutrition(4).saturationModifier(0.1f).build();

  private static final Consumable ROTTEN_PLANTS_CONSUMABLE =
      Consumables.defaultFood()
          .onConsume(
              new ApplyStatusEffectsConsumeEffect(
                  new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.8F))
          .build();

  @Override
  public void create() {
    composter = REGISTER_BLOCKS.register("composter", ComposterBlock::new);
    // TODO: reimplement the 3D block-entity-style item renderer for the composter item; there is no
    //  BlockEntityWithoutLevelRenderer equivalent on Fabric, so it needs an item model instead
    composterItem =
        REGISTER_ITEMS.register(
            "composter",
            () -> new BlockItem(composter.get(), RegistrationContext.itemProperties()));
    composterEntityType =
        REGISTER_BLOCKENTITIES.register(
            "composter",
            () -> new BlockEntityType<>(ComposterBlockEntity::new, Set.of(composter.get())));
    composterMenuType =
        REGISTER_MENUS.register(
            "composter",
            () ->
                new ExtendedMenuType<>(
                    (containerID, playerInventory, blockPos) ->
                        new ComposterMenu(containerID, playerInventory, blockPos),
                    BlockPos.STREAM_CODEC));

    rottenPlants =
        REGISTER_ITEMS.register(
            "rotten_plants",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .food(ROTTEN_PLANTS_FOOD, ROTTEN_PLANTS_CONSUMABLE)));
    fertilizer =
        REGISTER_ITEMS.register(
            "fertilizer", () -> new BoneMealItem(RegistrationContext.itemProperties()));

    compost = REGISTER_BLOCKS.register("compost", CompostBlock::new);
    compostItem =
        REGISTER_ITEMS.register(
            "compost", () -> new BlockItem(compost.get(), RegistrationContext.itemProperties()));

    mushroomCompost = REGISTER_BLOCKS.register("mushroom_compost", MushroomCompostBlock::new);
    mushroomCompostItem =
        REGISTER_ITEMS.register(
            "mushroom_compost",
            () -> new BlockItem(mushroomCompost.get(), RegistrationContext.itemProperties()));

    spentCompost =
        REGISTER_BLOCKS.register(
            "spent_compost",
            () ->
                new Block(
                    RegistrationContext.blockProperties()
                        .strength(0.4f)
                        .sound(SoundType.GRASS)
                        .mapColor(MapColor.DIRT)));
    spentCompostItem =
        REGISTER_ITEMS.register(
            "spent_compost",
            () -> new BlockItem(spentCompost.get(), RegistrationContext.itemProperties()));
  }

  @Override
  public void registerCapabilities() {
    ItemStorage.SIDED.registerForBlockEntity(
        (composter, direction) -> ContainerStorage.of(composter, direction),
        composterEntityType.get());
  }

  @Override
  public void registerNetworkPayloads() {
    NetworkHelper.playToServer(
        ComposterTumblePacketPayload.TYPE, ComposterTumblePacketPayload.CODEC);
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.ROTTEN_FLESH),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.ROTTEN_MATERIAL));
    RelationshipRegistry.addRelationship(compostItem.get(), composterItem.get());
    RelationshipRegistry.addRelationship(rottenPlants.get(), composterItem.get());
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void registerRenderers() {
    BlockEntityRendererProvider<ComposterBlockEntity, ComposterRenderer.ComposterRenderState>
        composterRendererProvider = ComposterRenderer::new;
    BlockEntityRendererRegistry.register(composterEntityType.get(), composterRendererProvider);
    // TODO: reimplement loading of ComposterRenderer.LEGS_MODEL as an extra model via the Fabric
    // model loading API
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    MenuScreens.register(composterMenuType.get(), ComposterScreen::new);
  }
}
