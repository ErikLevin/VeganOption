package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_FLUIDS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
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

public class Ink implements IContentModule {
  public static DeferredHolder<Item, Item> blackVegetableOilInk;
  public static DeferredHolder<Item, Item> blackVegetableOilInkBucket;
  public static DeferredHolder<Item, Item> waxVegetable;
  public static Supplier<Fluid> blackInkFluidStill;
  public static Supplier<Fluid> blackInkFluidFlowing;
  public static Supplier<Block> blackInk;

  @Override
  public void create() {
    waxVegetable =
        REGISTER_ITEMS.register(
            "vegetable_wax", () -> new HoneycombItem(RegistrationContext.itemProperties()));

    ModFlowingFluid.Properties blackInkProperties =
        new ModFlowingFluid.Properties(
                () -> blackInkFluidStill.get(),
                () -> blackInkFluidFlowing.get(),
                () -> (LiquidBlock) blackInk.get())
            .bucket(() -> blackVegetableOilInkBucket.get());
    blackVegetableOilInk =
        REGISTER_ITEMS.register(
            "vegetable_oil_ink_black",
            () ->
                new Item(RegistrationContext.itemProperties().craftRemainder(Items.GLASS_BOTTLE)));
    blackInkFluidStill =
        REGISTER_FLUIDS.register("black_ink", () -> new ModFlowingFluid.Source(blackInkProperties));
    blackInkFluidFlowing =
        REGISTER_FLUIDS.register(
            "black_ink_flowing", () -> new ModFlowingFluid.Flowing(blackInkProperties));
    blackInk =
        REGISTER_BLOCKS.register(
            "black_ink",
            () ->
                new LiquidBlock(
                    (net.minecraft.world.level.material.FlowingFluid) blackInkFluidStill.get(),
                    RegistrationContext.blockProperties()
                        .noLootTable()
                        .mapColor(MapColor.COLOR_BLACK)
                        .replaceable()
                        .noCollision()
                        .strength(100f)
                        .pushReaction(PushReaction.DESTROY)
                        .liquid()));
    blackVegetableOilInkBucket =
        REGISTER_ITEMS.register(
            "vegetable_oil_ink_black_bucket",
            () ->
                new GenericBucketItem(
                    blackInkFluidStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.INK_SAC),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.INK_BLACK));

    Modifiers.crafting.addInputsToRemoveForOutput(
        blackVegetableOilInk.get(),
        () -> new Ingredient[] {ContentHelper.tagIngredient(ContentHelper.ItemTags.VEGETABLE_OIL)});

    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new FluidStack(blackInkFluidStill.get(), FluidStack.BUCKET_VOLUME),
            new FluidStack(VegetableOil.fluidVegetableOilStill.get(), FluidStack.BUCKET_VOLUME),
            new InputItemStack(ContentHelper.ItemTags.WAX, FluidHelper.BOTTLES_PER_BUCKET),
            new InputItemStack(ContentHelper.ItemTags.ROSIN, FluidHelper.BOTTLES_PER_BUCKET),
            new InputItemStack(
                ContentHelper.ItemTags.PIGMENT_BLACK, FluidHelper.BOTTLES_PER_BUCKET)));

    Modifiers.bottles.registerCustomBottleHandler(
        ContentHelper.FluidTags.BLACK_INK,
        () -> new ItemStack(blackVegetableOilInk.get()),
        stack -> stack.getItem() == blackVegetableOilInk.get(),
        blackInkFluidStill);

    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.HONEYCOMB),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.WAX));
    Modifiers.recipes.excludeOutput(Items.BEEHIVE);
    Modifiers.recipes.excludeOutput(Items.HONEYCOMB_BLOCK);
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        blackInkFluidStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/black_ink_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/black_ink_flow"),
            0xEFC600));
  }
}
