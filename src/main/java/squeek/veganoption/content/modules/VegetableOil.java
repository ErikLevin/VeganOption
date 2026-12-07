package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_FLUIDS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import squeek.veganoption.content.ContentHelper;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.Modifiers;
import squeek.veganoption.content.recipes.InputItemStack;
import squeek.veganoption.content.recipes.PistonCraftingRecipe;
import squeek.veganoption.content.registry.PistonCraftingRegistry;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.fluids.ModFlowingFluid;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.items.GenericBucketItem;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class VegetableOil implements IContentModule {
  public static DeferredHolder<Item, Item> seedSunflower;
  public static DeferredHolder<Item, Item> vegetableOilBottle;
  public static DeferredHolder<Item, Item> vegetableOilBucket;
  public static Supplier<Fluid> fluidVegetableOilStill;
  public static Supplier<Fluid> fluidVegetableOilFlowing;
  public static Supplier<Block> fluidBlockVegetableOil;

  @Override
  public void create() {
    seedSunflower =
        REGISTER_ITEMS.register(
            "sunflower_seeds",
            () ->
                new Item(
                    RegistrationContext.itemProperties()
                        .food(
                            new FoodProperties.Builder()
                                .nutrition(1)
                                .saturationModifier(0.05f)
                                .build())));

    ModFlowingFluid.Properties fluidProperties =
        new ModFlowingFluid.Properties(
                () -> fluidVegetableOilStill.get(),
                () -> fluidVegetableOilFlowing.get(),
                () -> (LiquidBlock) fluidBlockVegetableOil.get())
            .bucket(() -> vegetableOilBucket.get());
    vegetableOilBottle =
        REGISTER_ITEMS.register(
            "vegetable_oil",
            () ->
                new Item(RegistrationContext.itemProperties().craftRemainder(Items.GLASS_BOTTLE)));
    fluidVegetableOilStill =
        REGISTER_FLUIDS.register(
            "vegetable_oil", () -> new ModFlowingFluid.Source(fluidProperties));
    fluidVegetableOilFlowing =
        REGISTER_FLUIDS.register(
            "vegetable_oil_flowing", () -> new ModFlowingFluid.Flowing(fluidProperties));
    fluidBlockVegetableOil =
        REGISTER_BLOCKS.register(
            "vegetable_oil",
            () ->
                new LiquidBlock(
                    (net.minecraft.world.level.material.FlowingFluid) fluidVegetableOilStill.get(),
                    RegistrationContext.blockProperties()
                        .noLootTable()
                        .mapColor(MapColor.COLOR_YELLOW)
                        .replaceable()
                        .noCollision()
                        .strength(100f)
                        .pushReaction(PushReaction.DESTROY)
                        .liquid()));
    vegetableOilBucket =
        REGISTER_ITEMS.register(
            "vegetable_oil_bucket",
            () ->
                new GenericBucketItem(
                    fluidVegetableOilStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
  }

  @Override
  public void finish() {
    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new FluidStack(fluidVegetableOilStill.get(), FluidHelper.MB_PER_BOTTLE),
            new InputItemStack(ContentHelper.ItemTags.VEGETABLE_OIL_SOURCES)));

    Modifiers.bottles.registerCustomBottleHandler(
        ContentHelper.FluidTags.VEGETABLE_OIL,
        () -> new ItemStack(vegetableOilBottle.get()),
        stack -> stack.getItem() == vegetableOilBottle.get(),
        fluidVegetableOilStill);
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        fluidVegetableOilStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/vegetable_oil_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/vegetable_oil_flow"),
            0xEFC600));
  }
}
