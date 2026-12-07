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
import squeek.veganoption.registry.RegistrationContext;

public class PlantMilk implements IContentModule {
  public static Supplier<Fluid> plantMilkStill;
  public static Supplier<Fluid> plantMilkFlowing;
  public static Supplier<Block> plantMilkBlock;
  public static Supplier<Item> plantMilkBucket;

  @Override
  public void create() {
    ModFlowingFluid.Properties fluidProperties =
        new ModFlowingFluid.Properties(
                () -> plantMilkStill.get(),
                () -> plantMilkFlowing.get(),
                () -> (LiquidBlock) plantMilkBlock.get())
            .bucket(() -> plantMilkBucket.get());
    plantMilkStill =
        REGISTER_FLUIDS.register("plant_milk", () -> new ModFlowingFluid.Source(fluidProperties));
    plantMilkFlowing =
        REGISTER_FLUIDS.register(
            "plant_milk_flowing", () -> new ModFlowingFluid.Flowing(fluidProperties));
    plantMilkBlock =
        REGISTER_BLOCKS.register(
            "plant_milk",
            () ->
                new LiquidBlock(
                    (net.minecraft.world.level.material.FlowingFluid) plantMilkStill.get(),
                    RegistrationContext.blockProperties()
                        .noLootTable()
                        .mapColor(MapColor.SNOW)
                        .replaceable()
                        .noCollision()
                        .strength(100f)
                        .pushReaction(PushReaction.DESTROY)
                        .liquid()));
    plantMilkBucket =
        REGISTER_ITEMS.register(
            "plant_milk_bucket",
            () ->
                new GenericBucketItem(
                    plantMilkStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
  }

  @Override
  public void finish() {
    // RelationshipRegistry.addRelationship(bucketPlantMilk.copy(), new ItemStack(plantMilk));
    // RelationshipRegistry.addRelationship(new ItemStack(plantMilk), bucketPlantMilk.copy());
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.MILK_BUCKET),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.MILK));

    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new FluidStack(plantMilkStill.get(), FluidStack.BUCKET_VOLUME),
            new FluidStack(Fluids.WATER, FluidStack.BUCKET_VOLUME),
            new InputItemStack(Items.SUGAR),
            new InputItemStack(ContentHelper.ItemTags.PLANT_MILK_SOURCES, 2)));
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        plantMilkStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/plant_milk_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/plant_milk_flow"),
            0xFFFFFF));
  }
}
