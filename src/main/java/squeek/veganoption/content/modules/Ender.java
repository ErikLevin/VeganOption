package squeek.veganoption.content.modules;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKENTITIES;
import static squeek.veganoption.VeganOption.REGISTER_BLOCKS;
import static squeek.veganoption.VeganOption.REGISTER_FLUIDS;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.state.EndPortalRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.material.Fluid;
import squeek.veganoption.blocks.EncrustedObsidianBlock;
import squeek.veganoption.blocks.EnderRiftBlock;
import squeek.veganoption.blocks.RawEnderBlock;
import squeek.veganoption.blocks.entities.EnderRiftBlockEntity;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.registry.RelationshipRegistry;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.fluids.RawEnderFluid;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.items.GenericBucketItem;
import squeek.veganoption.network.EnderRiftParticlePacketPayload;
import squeek.veganoption.network.NetworkHelper;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.RegistrationContext;

public class Ender implements IContentModule {
  public static DeferredHolder<Block, EncrustedObsidianBlock> encrustedObsidian;
  public static DeferredHolder<Item, BlockItem> encrustedObsidianItem;
  public static DeferredHolder<Block, EnderRiftBlock> enderRift;
  public static Supplier<BlockEntityType<EnderRiftBlockEntity>> enderRiftType;
  public static Supplier<Fluid> rawEnderStill;
  public static Supplier<Fluid> rawEnderFlowing;
  public static DeferredHolder<Block, RawEnderBlock> rawEnderBlock;
  public static Supplier<Item> rawEnderBucket;
  public static final int RAW_ENDER_PER_PEARL = FluidStack.BUCKET_VOLUME;

  @Override
  public void create() {
    encrustedObsidian = REGISTER_BLOCKS.register("encrusted_obsidian", EncrustedObsidianBlock::new);
    encrustedObsidianItem =
        REGISTER_ITEMS.register(
            "encrusted_obsidian",
            () -> new BlockItem(encrustedObsidian.get(), RegistrationContext.itemProperties()));

    enderRift = REGISTER_BLOCKS.register("ender_rift", EnderRiftBlock::new);
    enderRiftType =
        REGISTER_BLOCKENTITIES.register(
            "ender_rift",
            () -> new BlockEntityType<>(EnderRiftBlockEntity::new, Set.of(enderRift.get())));

    rawEnderStill =
        REGISTER_FLUIDS.register(
            "raw_ender",
            () ->
                new RawEnderFluid.Still(
                    () -> rawEnderStill.get(),
                    () -> rawEnderFlowing.get(),
                    () -> rawEnderBucket.get(),
                    1));
    rawEnderFlowing =
        REGISTER_FLUIDS.register(
            "raw_ender_flowing",
            () ->
                new RawEnderFluid.Flowing(
                    () -> rawEnderStill.get(),
                    () -> rawEnderFlowing.get(),
                    () -> rawEnderBucket.get(),
                    1));
    rawEnderBlock = REGISTER_BLOCKS.register("raw_ender", RawEnderBlock::new);
    rawEnderBucket =
        REGISTER_ITEMS.register(
            "raw_ender_bucket",
            () ->
                new GenericBucketItem(
                    rawEnderStill.get(),
                    RegistrationContext.itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
  }

  @Override
  public void registerNetworkPayloads() {
    NetworkHelper.playToClient(
        EnderRiftParticlePacketPayload.TYPE, EnderRiftParticlePacketPayload.CODEC);
  }

  @Override
  public void finish() {
    RelationshipRegistry.addRelationship(rawEnderBucket.get(), encrustedObsidianItem.get());
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void registerRenderers() {
    EnderRiftRendererRegistration.register(enderRiftType);
  }

  @Environment(EnvType.CLIENT)
  private static class EnderRiftRendererRegistration {
    static void register(Supplier<BlockEntityType<EnderRiftBlockEntity>> type) {
      BlockEntityRendererProvider<TheEndPortalBlockEntity, EndPortalRenderState> provider =
          context -> new TheEndPortalRenderer();
      BlockEntityRendererRegistry.register(type.get(), provider);
    }
  }

  @Environment(EnvType.CLIENT)
  @Override
  public void finishClient() {
    FluidHelper.setFluidRenderingInfo(
        rawEnderStill.get(),
        new FluidHelper.FluidRenderingInfo(
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/raw_ender_still"),
            Identifier.fromNamespaceAndPath(MODID_LOWER, "block/raw_ender_flow"),
            0x12634F));
  }
}
