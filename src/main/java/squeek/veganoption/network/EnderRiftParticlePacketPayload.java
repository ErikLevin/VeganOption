package squeek.veganoption.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import squeek.veganoption.ModInfo;

public record EnderRiftParticlePacketPayload(double x, double y, double z)
    implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<EnderRiftParticlePacketPayload> TYPE =
      new CustomPacketPayload.Type<>(
          Identifier.fromNamespaceAndPath(ModInfo.MODID_LOWER, "ender_rift_particle"));

  public static final StreamCodec<FriendlyByteBuf, EnderRiftParticlePacketPayload> CODEC =
      CustomPacketPayload.codec(
          (payload, buf) -> {
            buf.writeDouble(payload.x());
            buf.writeDouble(payload.y());
            buf.writeDouble(payload.z());
          },
          buf ->
              new EnderRiftParticlePacketPayload(
                  buf.readDouble(), buf.readDouble(), buf.readDouble()));

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
