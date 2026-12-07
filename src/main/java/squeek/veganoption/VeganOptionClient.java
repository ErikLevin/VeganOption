package squeek.veganoption;

import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import squeek.veganoption.content.ContentModuleHandler;
import squeek.veganoption.content.IContentModule;
import squeek.veganoption.helpers.FluidHelper;
import squeek.veganoption.network.EnderRiftParticlePacketPayloadClientHandler;

public class VeganOptionClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    EnderRiftParticlePacketPayloadClientHandler.register();
    ContentModuleHandler.initClient();
    ContentModuleHandler.iterateOverModules(IContentModule::finishClient);
    registerFluidRendering();
  }

  @Environment(EnvType.CLIENT)
  private static void registerFluidRendering() {
    for (Map.Entry<Fluid, FluidHelper.FluidRenderingInfo> entry :
        FluidHelper.getFluidRenderingEntries().entrySet()) {
      Fluid fluid = entry.getKey();
      FluidHelper.FluidRenderingInfo info = entry.getValue();
      FluidModel.Unbaked unbaked =
          new FluidModel.Unbaked(
              new Material(info.stillTexture),
              new Material(info.flowingTexture),
              null,
              BlockTintSources.constant(info.tint));

      FluidRenderingRegistry.register(fluid, unbaked);

      // fluids come in still + flowing pairs; register the flowing counterpart with the same model
      Identifier flowingId = BuiltInRegistries.FLUID.getKey(fluid);
      if (!flowingId.getPath().endsWith("_flowing")) {
        Fluid flowing =
            BuiltInRegistries.FLUID.getValue(
                Identifier.fromNamespaceAndPath(
                    flowingId.getNamespace(), flowingId.getPath() + "_flowing"));
        if (flowing != null && flowing != net.minecraft.world.level.material.Fluids.EMPTY)
          FluidRenderingRegistry.register(flowing, unbaked);
      }
    }
  }
}
