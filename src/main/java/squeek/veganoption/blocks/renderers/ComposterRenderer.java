package squeek.veganoption.blocks.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import squeek.veganoption.ModInfo;
import squeek.veganoption.blocks.ComposterBlock;
import squeek.veganoption.blocks.entities.ComposterBlockEntity;
import squeek.veganoption.content.modules.Composting;

@Environment(EnvType.CLIENT)
public class ComposterRenderer
    implements BlockEntityRenderer<ComposterBlockEntity, ComposterRenderer.ComposterRenderState> {
  public static final Identifier OVERLAY_BLUE = createOverlayResourceLocation("blue");
  public static final Identifier OVERLAY_YELLOW = createOverlayResourceLocation("yellow");
  public static final Identifier OVERLAY_ORANGE = createOverlayResourceLocation("orange");
  public static final Identifier OVERLAY_RED = createOverlayResourceLocation("red");

  public static final Identifier LEGS_MODEL =
      Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "block/composter_legs");
  private static final ExtraModelKey<BlockStateModel> LEGS_MODEL_KEY = ExtraModelKey.create();

  // the composter legs are a standalone json block model; they are loaded through the
  // Fabric model loading API (the old getModelManager().getModel(ResourceLocation) no
  // longer exists in 26.2). Registered from static init: this class is initialized when
  // the renderers are registered during client setup, before models are loaded.
  static {
    ModelLoadingPlugin.register(context ->
        context.addModel(LEGS_MODEL_KEY, SimpleUnbakedExtraModel.blockStateModel(LEGS_MODEL)));
  }

  private final boolean isChristmas;
  private static final String BOTTOM = "bottom";
  private static final String LID = "lid";
  private static final String LOCK = "lock";
  private final ChestModel chestModel;
  private final ModelPart lid;
  private final ModelPart bottom;
  private final ModelPart lock;
  private final SpriteGetter sprites;
  private final RandomSource random = RandomSource.create();
  private @Nullable BlockStateModel legs;
  private final List<BlockStateModelPart> legParts = new ArrayList<>();

  public ComposterRenderer(BlockEntityRendererProvider.Context context) {
    Calendar calendar = Calendar.getInstance();
    int today = calendar.get(Calendar.DAY_OF_MONTH);
    isChristmas = calendar.get(Calendar.MONTH) == Calendar.DECEMBER && today >= 24 && today <= 26;

    ModelPart root = context.bakeLayer(ModelLayers.CHEST);
    chestModel = new ChestModel(root);
    bottom = root.getChild(BOTTOM);
    lid = root.getChild(LID);
    lock = root.getChild(LOCK);

    sprites = context.sprites();
  }

  @Environment(EnvType.CLIENT)
  public static class ComposterRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.SOUTH;
    public boolean hasLevel = false;
    public float openness = 1.0F;
    public boolean isAerating = false;
    public float aeratingPercent = 0.0F;
    public float compostTemperature = 0.0F;
  }

  @Override
  public ComposterRenderState createRenderState() {
    return new ComposterRenderState();
  }

  @Override
  public void extractRenderState(
      ComposterBlockEntity tile,
      ComposterRenderState state,
      float partialTickTime,
      Vec3 cameraPosition,
      ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
    BlockEntityRenderer.super.extractRenderState(
        tile, state, partialTickTime, cameraPosition, breakProgress);
    // level is null for the item renderer -- rotate it to face the proper direction for rendering
    // in-inventory
    state.hasLevel = tile.hasLevel();
    net.minecraft.world.level.block.state.BlockState blockState =
        state.hasLevel
            ? tile.getBlockState()
            : Composting.composter
                .get()
                .defaultBlockState()
                .setValue(ComposterBlock.FACING, Direction.SOUTH);
    state.facing = blockState.getValue(ComposterBlock.FACING);
    state.openness = tile.getLidOpenness(partialTickTime);
    // if level is null, tile is the dummy BE for the item renderer and cannot aerate
    state.isAerating = state.hasLevel && tile.isAerating();
    state.aeratingPercent = state.hasLevel ? tile.getAeratingPercent() : 0.0F;
    state.compostTemperature = tile.getCompostTemperature();
  }

  @Override
  public void submit(
      ComposterRenderState state,
      PoseStack pose,
      SubmitNodeCollector submitNodeCollector,
      CameraRenderState camera) {
    Direction dir = state.facing;

    if (legs == null) legs = Minecraft.getInstance().getModelManager().getModel(LEGS_MODEL_KEY);
    if (legs != null) {
      legParts.clear();
      legs.collectParts(random, legParts);
      if (!legParts.isEmpty()) {
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(-dir.toYRot()));
        pose.translate(-0.5f, -0.5f, -0.5f);
        submitNodeCollector.submitBlockModel(
            pose,
            RenderTypes.cutoutMovingBlock(),
            List.copyOf(legParts),
            BlockModelRenderState.EMPTY_TINTS,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            0);
        pose.popPose();
      }
    }

    pose.pushPose();
    pose.translate(0.5f, 0.5f, 0.5f);
    rotateAndTumble(state, dir, pose, 1f);
    pose.mulPose(Axis.YP.rotationDegrees(-dir.toYRot()));
    pose.translate(-0.5f, -0.5f, -0.5f);

    float openness = state.openness;
    openness = 1.0F - openness;
    openness = 1.0F - openness * openness * openness;

    lid.xRot = -(openness * (float) (Math.PI / 2));
    lock.xRot = lid.xRot;

    SpriteId spriteId =
        Sheets.chooseSprite(
            isChristmas
                ? ChestRenderState.ChestMaterialType.CHRISTMAS
                : ChestRenderState.ChestMaterialType.REGULAR,
            net.minecraft.world.level.block.state.properties.ChestType.SINGLE);
    chestModel.setupAnim(openness);
    submitNodeCollector.submitModel(
        chestModel,
        openness,
        pose,
        state.lightCoords,
        OverlayTexture.NO_OVERLAY,
        -1,
        spriteId,
        sprites,
        0,
        state.breakProgress);

    pose.popPose();

    // only render overlay texture for the actual block, not for the item which cannot have a
    // temperature
    if (state.hasLevel) {
      pose.pushPose();
      pose.translate(0.5f, 0.5f, 0.5f);
      rotateAndTumble(state, dir, pose, 1.001f);
      pose.mulPose(Axis.YP.rotationDegrees(-dir.toYRot()));
      pose.translate(-0.5f, -0.5f, -0.5f);

      submitNodeCollector.submitCustomGeometry(
          pose,
          RenderTypes.entityCutout(getOverlayTextureFromTemperature(state.compostTemperature)),
          (pose1, buffer) -> {
            PoseStack scratch = new PoseStack();
            scratch.pushPose();
            scratch.last().set(pose1);
            lid.render(scratch, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
            lock.render(scratch, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
            bottom.render(scratch, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
            scratch.popPose();
          });

      pose.popPose();
    }
  }

  private void rotateAndTumble(
      ComposterRenderState state, Direction dir, PoseStack pose, float scaleFactor) {
    Direction.Axis axis = dir.getAxis();
    pose.scale(
        scaleFactor * (axis == Direction.Axis.X ? 0.8F : 1F),
        scaleFactor * 0.8F,
        scaleFactor * (axis == Direction.Axis.X ? 1F : 0.8F));

    if (state.isAerating) {
      final int num_turns = 3;
      float angle = state.aeratingPercent * 360f * num_turns;
      if (dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE)
        pose.mulPose(
            axis == Direction.Axis.X
                ? Axis.ZN.rotationDegrees(angle)
                : Axis.XP.rotationDegrees(angle));
      else
        pose.mulPose(
            axis == Direction.Axis.X
                ? Axis.ZP.rotationDegrees(angle)
                : Axis.XN.rotationDegrees(angle));
    }
  }

  private Identifier getOverlayTextureFromTemperature(float temperature) {
    temperature = Math.round(temperature);

    if (temperature >= ComposterBlockEntity.MAX_COMPOST_TEMPERATURE) return OVERLAY_RED;
    else if (temperature >= ComposterBlockEntity.THERMOPHILIC_RANGE_START) return OVERLAY_ORANGE;
    else if (temperature >= ComposterBlockEntity.MESOPHILIC_RANGE_START) return OVERLAY_YELLOW;
    else return OVERLAY_BLUE;
  }

  private static Identifier createOverlayResourceLocation(String color) {
    return Identifier.fromNamespaceAndPath(
        ModInfo.MODID_LOWER, "textures/entity/composter/temperature_overlay_" + color + ".png");
  }
}
