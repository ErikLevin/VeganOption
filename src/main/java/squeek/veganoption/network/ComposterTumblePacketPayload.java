package squeek.veganoption.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import squeek.veganoption.ModInfo;

public record ComposterTumblePacketPayload() implements CustomPacketPayload {
  public static final ComposterTumblePacketPayload INSTANCE = new ComposterTumblePacketPayload();

  public static final CustomPacketPayload.Type<ComposterTumblePacketPayload> TYPE =
      new CustomPacketPayload.Type<>(
          Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "composter_tumble"));

  public static final StreamCodec<FriendlyByteBuf, ComposterTumblePacketPayload> CODEC =
      CustomPacketPayload.codec((buf, payload) -> {}, buf -> INSTANCE);

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
