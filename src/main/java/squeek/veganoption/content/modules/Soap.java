package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_FLUIDS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import squeek.veganoption.blocks.LyeWaterBlock;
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
import squeek.veganoption.items.SoapItem;
import squeek.veganoption.registry.RegistrationContext;

public class Soap implements IContentModule {
  public static Supplier<Fluid> fluidLyeWaterStill;
  public static Supplier<Fluid> fluidLyeWaterFlowing;
  public static Supplier<Block> fluidBlockLyeWater;
  public static Supplier<Item> bucketLyeWater;
  public static Supplier<Item> soap;

  @Override
  public void create() {
    ModFlowingFluid.Properties fluidProperties =
        new ModFlowingFluid.Properties(
                () -> fluidLyeWaterStill.get(),
                () -> fluidLyeWaterFlowing.get(),
                () -> (LiquidBlock) fluidBlockLyeWater.get())
            .bucket(() -> bucketLyeWater.get());
    bucketLyeWater =
        REGISTER_ITEMS.register(
            "lye_water_bucket",
            () ->
                new GenericBucketItem(
                    fluidLyeWaterStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
    fluidLyeWaterStill =
        REGISTER_FLUIDS.register("lye_water", () -> new ModFlowingFluid.Source(fluidProperties));
    fluidLyeWaterFlowing =
        REGISTER_FLUIDS.register(
            "lye_water_flowing", () -> new ModFlowingFluid.Flowing(fluidProperties));
    fluidBlockLyeWater = REGISTER_BLOCKS.register("lye_water", LyeWaterBlock::new);

    soap = REGISTER_ITEMS.register("soap", SoapItem::new);
  }

  @Override
  public void finish() {
    Modifiers.crafting.addInputsToRemoveForOutput(
        bucketLyeWater.get(), () -> new Ingredient[] {Ingredient.of(Items.WATER_BUCKET)});

    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new FluidStack(fluidLyeWaterStill.get(), FluidStack.BUCKET_VOLUME),
            new FluidStack(Fluids.WATER, FluidStack.BUCKET_VOLUME),
            new InputItemStack(ContentHelper.ItemTags.WOOD_ASH, 3)));
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        fluidLyeWaterStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/lye_water_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/lye_water_flow"),
            0x575047));
  }
}
