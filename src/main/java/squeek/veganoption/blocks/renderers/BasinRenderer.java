package squeek.veganoption.blocks.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import squeek.veganoption.blocks.BasinBlock;
import squeek.veganoption.blocks.entities.BasinBlockEntity;
import squeek.veganoption.fluids.FluidStack;
import squeek.veganoption.helpers.RenderHelper;

@Environment(EnvType.CLIENT)
public class BasinRenderer
    implements BlockEntityRenderer<BasinBlockEntity, BasinRenderer.BasinRenderState> {
  public static final double SIDE_WIDTH = BasinBlock.SIDE_WIDTH;

  @Environment(EnvType.CLIENT)
  public static class BasinRenderState extends BlockEntityRenderState {
    public FluidStack fluid = FluidStack.EMPTY;
    public int capacity = FluidStack.BUCKET_VOLUME;
  }

  @Override
  public BasinRenderState createRenderState() {
    return new BasinRenderState();
  }

  @Override
  public void extractRenderState(
      BasinBlockEntity basin,
      BasinRenderState state,
      float partialTickTime,
      Vec3 cameraPosition,
      ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
    BlockEntityRenderer.super.extractRenderState(
        basin, state, partialTickTime, cameraPosition, breakProgress);
    state.fluid = basin.fluidTank.getFluid();
    state.capacity = basin.fluidTank.getCapacity();
  }

  @Override
  public void submit(
      BasinRenderState state,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      CameraRenderState camera) {
    if (state.fluid.isEmpty()) return;

    float percentFull = (float) state.fluid.getAmount() / state.capacity;
    double fluidTop = SIDE_WIDTH + (percentFull * (1f - SIDE_WIDTH - SIDE_WIDTH));
    AABB bounds =
        new AABB(SIDE_WIDTH, SIDE_WIDTH, SIDE_WIDTH, 1d - SIDE_WIDTH, fluidTop, 1d - SIDE_WIDTH);

    // the NeoForge AuxiliaryLightManager-based fluid luminosity is not available on Fabric;
    // the fluid is rendered with the basin position's light coordinates
    int brightness = state.lightCoords;

    submitNodeCollector.submitCustomGeometry(
        poseStack,
        RenderTypes.translucentMovingBlock(),
        (pose, buffer) -> {
          PoseStack scratch = new PoseStack();
          scratch.pushPose();
          scratch.last().set(pose);
          RenderHelper.putStillFluidCube(state.fluid, bounds, brightness, buffer, scratch);
          scratch.popPose();
        });
  }
}
