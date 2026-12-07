package squeek.veganoption.content.modules;

import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import squeek.veganoption.blocks.SapCauldronBlock;
import squeek.veganoption.blocks.SpoutBlock;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Syrup implements IContentModule {
  public static DeferredHolder<Block, SapCauldronBlock> sapCauldron;
  public static DeferredHolder<Item, Item> sapBucket;
  public static final CauldronInteraction.Dispatcher sapInteractions =
      registerInteractionDispatcher("veganoption:sap");
  public static DeferredHolder<Block, LayeredCauldronBlock> syrupCauldron;
  public static final CauldronInteraction.Dispatcher syrupInteractions =
      registerInteractionDispatcher("veganoption:syrup");
  public static DeferredHolder<Item, Item> syrupBottle;
  public static DeferredHolder<Block, SpoutBlock> spoutBlock;
  public static DeferredHolder<Item, BlockItem> spoutItem;

  /**
   * Cauldron interaction dispatchers are serialized by name through CauldronInteractions.CODEC (see
   * LayeredCauldronBlock#CODEC), so custom dispatchers have to be registered in its ID mapper.
   */
  private static CauldronInteraction.Dispatcher registerInteractionDispatcher(String name) {
    CauldronInteraction.Dispatcher dispatcher = new CauldronInteraction.Dispatcher();
    CauldronInteractions.ID_MAPPER.put(name, dispatcher);
    return dispatcher;
  }

  @Override
  public void create() {
    sapCauldron =
        REGISTER_BLOCKS.register(
            "sap_cauldron",
            () ->
                new SapCauldronBlock(
                    RegistrationContext.blockPropertiesOfLegacyCopy(Blocks.CAULDRON)));
    sapBucket =
        REGISTER_ITEMS.register(
            "sap_bucket",
            () ->
                new Item(
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
    syrupCauldron =
        REGISTER_BLOCKS.register(
            "syrup_cauldron",
            () ->
                new LayeredCauldronBlock(
                    Biome.Precipitation.NONE,
                    syrupInteractions,
                    RegistrationContext.blockPropertiesOfLegacyCopy(Blocks.CAULDRON)));
    syrupBottle =
        REGISTER_ITEMS.register(
            "syrup_bottle",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .craftRemainder(Items.GLASS_BOTTLE)
                        .food(Foods.HONEY_BOTTLE, Consumables.HONEY_BOTTLE)
                        .stacksTo(16)));
    spoutBlock = REGISTER_BLOCKS.register("spout", SpoutBlock::new);
    spoutItem =
        REGISTER_ITEMS.register(
            "spout", () -> new BlockItem(spoutBlock.get(), RegistrationContext.itemProperties()));
  }

  @Override
  public void finish() {
    CauldronInteractions.EMPTY.put(
        sapBucket.get(),
        (state, level, pos, player, hand, stack) -> {
          if (!level.isClientSide()) {
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.setBlockAndUpdate(pos, sapCauldron.get().defaultBlockState());
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            level.scheduleTick(pos, sapCauldron.get(), SapCauldronBlock.BOIL_TIME_TICKS);
          }

          return InteractionResult.SUCCESS;
        });
    sapInteractions.put(
        Items.BUCKET,
        (state, level, pos, player, hand, stack) -> {
          if (!level.isClientSide()) {
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player, new ItemStack(sapBucket.get())));
            level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1f, 1f);
          }

          return InteractionResult.SUCCESS;
        });

    syrupInteractions.put(
        Items.GLASS_BOTTLE,
        (state, level, pos, player, hand, stack) -> {
          if (!level.isClientSide()) {
            player.setItemInHand(
                hand,
                ItemUtils.createFilledResult(stack, player, new ItemStack(syrupBottle.get())));
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
          }

          return InteractionResult.SUCCESS;
        });
    syrupInteractions.put(
        syrupBottle.get(),
        (state, level, pos, player, hand, stack) -> {
          if (state.getValue(LayeredCauldronBlock.LEVEL) != 3) {
            if (!level.isClientSide()) {
              player.setItemInHand(
                  hand,
                  ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
              level.setBlockAndUpdate(pos, state.cycle(LayeredCauldronBlock.LEVEL));
              level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }

            return InteractionResult.SUCCESS;
          } else {
            return InteractionResult.PASS;
          }
        });
    CauldronInteractions.EMPTY.put(
        syrupBottle.get(),
        (state, level, pos, player, hand, stack) -> {
          if (!level.isClientSide()) {
            player.setItemInHand(
                hand,
                ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            level.setBlockAndUpdate(pos, syrupCauldron.get().defaultBlockState());
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1f, 1f);
          }
          return InteractionResult.SUCCESS;
        });

    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.HONEY_BOTTLE),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.SWEETENER));
    Modifiers.recipes.excludeOutput(Items.HONEY_BLOCK);
  }
}
