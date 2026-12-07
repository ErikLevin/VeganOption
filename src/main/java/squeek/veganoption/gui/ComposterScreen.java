package squeek.veganoption.gui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import squeek.veganoption.ModInfo;
import squeek.veganoption.blocks.entities.ComposterBlockEntity;
import squeek.veganoption.content.registry.CompostRegistry;
import squeek.veganoption.helpers.LangHelper;
import squeek.veganoption.helpers.MiscHelper;
import squeek.veganoption.network.ComposterTumblePacketPayload;
import squeek.veganoption.network.NetworkHelper;

@Environment(EnvType.CLIENT)
public class ComposterScreen extends AbstractContainerScreen<ComposterMenu> {
  protected Inventory playerInventory;
  public int inventoryRows;
  public static final Identifier TEXTURE_BG =
      Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
  public static final Identifier TEXTURE_COMPONENTS =
      Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "textures/gui/composter.png");
  private static final Identifier TUMBLE_BUTTON_SPRITE =
      Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "composter/tumble_button");
  private static final Identifier TUMBLE_BUTTON_SPRITE_HIGHLIGHTED =
      Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "composter/tumble_button_highlighted");
  private static final Identifier TUMBLE_BUTTON_SPRITE_DISABLED =
      Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "composter/tumble_button_disabled");

  public static final int GUI_HEADER_SIZE = 17;
  public static final int SIDE_TAB_WIDTH = 18;
  public static final int SIDE_TAB_HEIGHT = 54;
  public static final int SIDE_TAB_Y_START = GUI_HEADER_SIZE;
  public static final int SIDE_TAB_OVERLAP = 3;

  public static final String DEGREE_SYMBOL = "\u00B0";

  public ComposterScreen(ComposterMenu menu, Inventory playerInventory, Component title) {
    super(
        menu,
        playerInventory,
        title,
        176,
        114 + menu.getRowCount() * MiscHelper.STANDARD_SLOT_WIDTH);
    this.playerInventory = playerInventory;
    this.inventoryRows = menu.getRowCount();
  }

  public boolean isMouseOverTumbleButton(double mouseX, double mouseY) {
    int buttonStartX = getTumbleX();
    int buttonStartY = getTumbleY();
    return mouseX >= buttonStartX
        && mouseX < buttonStartX + 13
        && mouseY >= buttonStartY
        && mouseY < buttonStartY + 13;
  }

  public boolean isMouseOverTemperature(int mouseX, int mouseY) {
    int mouseoverStartX = leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP + 4;
    int mouseoverStartY = topPos + SIDE_TAB_Y_START + 4;
    return mouseX >= mouseoverStartX
        && mouseX < mouseoverStartX + 13
        && mouseY >= mouseoverStartY
        && mouseY < mouseoverStartY + 32;
  }

  public boolean isMouseOverCompostingPercent(int mouseX, int mouseY) {
    int mouseoverStartX = leftPos + imageWidth - SIDE_TAB_OVERLAP + 1;
    int mouseoverStartY = topPos + SIDE_TAB_Y_START + 5;
    return mouseX >= mouseoverStartX
        && mouseX < mouseoverStartX + 12
        && mouseY >= mouseoverStartY
        && mouseY < mouseoverStartY + 44;
  }

  public List<FormattedCharSequence> getRobustToolTip(String identifier, Object... args) {
    Component title =
        Component.empty()
            .append(LangHelper.translate(identifier, args))
            .withStyle(ChatFormatting.GRAY);
    // Font#split returns an ImmutableList, we need it to be mutable.
    List<FormattedCharSequence> desc =
        new ArrayList<>(
            font.split(
                FormattedText.of(
                    LangHelper.translate(identifier + ".desc")
                        .replaceAll("\\\\n", String.valueOf('\n')),
                    Style.EMPTY.withColor(ChatFormatting.GRAY)),
                imageWidth));
    desc.add(0, title.getVisualOrderText());
    return desc;
  }

  @Override
  public void extractBackground(
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
    super.extractBackground(graphics, mouseX, mouseY, partialTicks);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_BG,
        leftPos,
        topPos,
        0.0F,
        0.0F,
        imageWidth,
        inventoryRows * MiscHelper.STANDARD_SLOT_WIDTH + GUI_HEADER_SIZE,
        256,
        256);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_BG,
        leftPos,
        topPos + inventoryRows * MiscHelper.STANDARD_SLOT_WIDTH + GUI_HEADER_SIZE,
        0.0F,
        126.0F,
        imageWidth,
        96,
        256,
        256);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_COMPONENTS,
        leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP,
        topPos + SIDE_TAB_Y_START,
        0.0F,
        0.0F,
        SIDE_TAB_WIDTH,
        SIDE_TAB_HEIGHT,
        256,
        256);
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_COMPONENTS,
        leftPos + imageWidth - SIDE_TAB_OVERLAP,
        topPos + SIDE_TAB_Y_START,
        SIDE_TAB_WIDTH,
        0.0F,
        SIDE_TAB_WIDTH,
        SIDE_TAB_HEIGHT,
        256,
        256);

    // composting percent
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_COMPONENTS,
        leftPos + imageWidth - SIDE_TAB_OVERLAP + 1,
        topPos + SIDE_TAB_Y_START + 5,
        47,
        0.0F,
        12,
        Math.round((menu.getCompostingPercent() / 100f) * 44),
        256,
        256);

    // temperature
    int temperatureHeight =
        Math.max(
            0,
            Math.round(
                (menu.getCompostTemperature() - menu.getBiomeTemperature())
                    / (ComposterBlockEntity.MAX_COMPOST_TEMPERATURE - menu.getBiomeTemperature())
                    * 30));
    graphics.blit(
        RenderPipelines.GUI_TEXTURED,
        TEXTURE_COMPONENTS,
        leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP + 5,
        topPos + SIDE_TAB_Y_START + 5 + 30 - temperatureHeight,
        36,
        30 - temperatureHeight,
        11,
        temperatureHeight,
        256,
        256);

    // tumble button
    Identifier tumbleButtonSprite;
    if (menu.isAerating()) {
      tumbleButtonSprite = TUMBLE_BUTTON_SPRITE_DISABLED;
    } else {
      tumbleButtonSprite =
          isMouseOverTumbleButton(mouseX, mouseY)
              ? TUMBLE_BUTTON_SPRITE_HIGHLIGHTED
              : TUMBLE_BUTTON_SPRITE;
    }
    graphics.blitSprite(
        RenderPipelines.GUI_TEXTURED, tumbleButtonSprite, getTumbleX(), getTumbleY(), 13, 13);
  }

  @Override
  protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    if (isMouseOverTumbleButton(mouseX, mouseY)) {
      graphics.setTooltipForNextFrame(getRobustToolTip("gui.composter.tumble"), mouseX, mouseY);
    } else if (isMouseOverTemperature(mouseX, mouseY)) {
      graphics.setTooltipForNextFrame(
          getRobustToolTip(
              "gui.composter.temperature", menu.getCompostTemperature() + DEGREE_SYMBOL + "C"),
          mouseX,
          mouseY);
    } else if (isMouseOverCompostingPercent(mouseX, mouseY)) {
      graphics.setTooltipForNextFrame(
          getRobustToolTip("gui.composter.composting", menu.getCompostingPercent() + "%"),
          mouseX,
          mouseY);
    } else if (this.menu.getCarried().isEmpty()
        && this.hoveredSlot != null
        && this.hoveredSlot.hasItem()) {
      ItemStack itemstack = this.hoveredSlot.getItem();
      List<Component> tooltip = this.getTooltipFromContainerItem(itemstack);
      MutableComponent name = tooltip.get(0).copy();

      if (CompostRegistry.isBrown(itemstack))
        name.getSiblings().set(0, name.getSiblings().get(0).copy().withStyle(ChatFormatting.GOLD));
      else if (CompostRegistry.isGreen(itemstack))
        name.getSiblings().set(0, name.getSiblings().get(0).copy().withStyle(ChatFormatting.GREEN));

      tooltip.set(0, name);

      graphics.setTooltipForNextFrame(
          this.font,
          tooltip,
          itemstack.getTooltipImage(),
          mouseX,
          mouseY,
          itemstack.get(DataComponents.TOOLTIP_STYLE));
    }
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    if (!menu.isAerating() && isMouseOverTumbleButton(event.x(), event.y())) {
      NetworkHelper.sendToServer(ComposterTumblePacketPayload.INSTANCE);
    }
    return super.mouseClicked(event, doubleClick);
  }

  private int getTumbleX() {
    return leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP + 4;
  }

  private int getTumbleY() {
    return topPos + SIDE_TAB_Y_START + SIDE_TAB_HEIGHT - 17;
  }
}
