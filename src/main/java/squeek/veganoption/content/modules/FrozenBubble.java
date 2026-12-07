package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_ENTITIES;
import static squeek.veganoption.VeganOption.REGISTER_FLUIDS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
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
import squeek.veganoption.content.registry.RelationshipRegistry;
import squeek.veganoption.entities.BlownSoapBubble;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.fluids.ModFlowingFluid;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.items.FrozenBubbleItem;
import squeek.veganoption.items.GenericBucketItem;
import squeek.veganoption.items.SoapSolutionItem;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class FrozenBubble implements IContentModule {
  public static DeferredHolder<Item, SoapSolutionItem> soapSolution;
  public static DeferredHolder<Item, Item> soapSolutionBucket;
  public static DeferredHolder<Item, FrozenBubbleItem> frozenBubble;
  public static Supplier<EntityType<BlownSoapBubble>> bubbleEntityType;
  public static Supplier<Fluid> soapSolutionStill;
  public static Supplier<Fluid> soapSolutionFlowing;
  public static Supplier<Block> soapSolutionBlock;

  @Override
  public void create() {
    ModFlowingFluid.Properties fluidProperties =
        new ModFlowingFluid.Properties(
                () -> soapSolutionStill.get(),
                () -> soapSolutionFlowing.get(),
                () -> (LiquidBlock) soapSolutionBlock.get())
            .bucket(() -> soapSolutionBucket.get());

    soapSolutionStill =
        REGISTER_FLUIDS.register(
            "soap_solution", () -> new ModFlowingFluid.Source(fluidProperties));
    soapSolutionFlowing =
        REGISTER_FLUIDS.register(
            "soap_solution_flowing", () -> new ModFlowingFluid.Flowing(fluidProperties));
    soapSolutionBlock =
        REGISTER_BLOCKS.register(
            "soap_solution",
            () ->
                new LiquidBlock(
                    (net.minecraft.world.level.material.FlowingFluid) soapSolutionStill.get(),
                    RegistrationContext.blockProperties()
                        .noLootTable()
                        .mapColor(MapColor.NONE)
                        .replaceable()
                        .noCollision()
                        .strength(100f)
                        .pushReaction(PushReaction.DESTROY)
                        .liquid()));

    soapSolution = REGISTER_ITEMS.register("soap_solution", SoapSolutionItem::new);
    soapSolutionBucket =
        REGISTER_ITEMS.register(
            "soap_solution_bucket",
            () ->
                new GenericBucketItem(
                    soapSolutionStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));

    frozenBubble = REGISTER_ITEMS.register("frozen_bubble", FrozenBubbleItem::new);
    bubbleEntityType =
        REGISTER_ENTITIES.register(
            "bubble",
            () ->
                EntityType.Builder.<BlownSoapBubble>of(BlownSoapBubble::new, MobCategory.MISC)
                    .updateInterval(80)
                    .clientTrackingRange(1)
                    .alwaysUpdateVelocity(true)
                    .build(
                        ResourceKey.create(
                            Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(MODID_LOWER, "bubble"))));
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void registerRenderers() {
    EntityRendererRegistry.register(bubbleEntityType.get(), ThrownItemRenderer::new);
  }

  @Override
  public void finish() {
    Modifiers.recipes.convertInput(
        () -> Ingredient.of(Items.PUFFERFISH),
        () -> ContentHelper.tagIngredient(ContentHelper.ItemTags.REAGENT_WATERBREATHING));

    Modifiers.crafting.addInputsToRemoveForOutput(
        soapSolutionBucket.get(), () -> new Ingredient[] {Ingredient.of(Items.WATER_BUCKET)});

    Modifiers.bottles.registerCustomBottleHandler(
        ContentHelper.FluidTags.SOAP_SOLUTION,
        () -> new ItemStack(soapSolution.get()),
        stack -> stack.getItem() == soapSolution.get() && !stack.isDamaged(),
        () -> soapSolutionStill.get());

    PistonCraftingRegistry.register(
        new PistonCraftingRecipe(
            new FluidStack(soapSolutionStill.get(), FluidStack.BUCKET_VOLUME),
            new FluidStack(
                net.minecraft.world.level.material.Fluids.WATER, FluidStack.BUCKET_VOLUME),
            new InputItemStack(new ItemStack(Items.SUGAR, 4)),
            new InputItemStack(ContentHelper.ItemTags.SOAP)));

    RelationshipRegistry.addRelationship(frozenBubble.get(), soapSolution.get());
    RelationshipRegistry.addRelationship(Items.ENDER_PEARL, frozenBubble.get());

    // TODO: brewing is data-driven now; needs a brewing recipe JSON for awkward + frozen bubble ->
    // water breathing
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        soapSolutionStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/soap_solution_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/soap_solution_flow"),
            0x1f55ff));
  }
}
