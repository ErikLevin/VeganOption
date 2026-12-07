package squeek.veganoption.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class NetworkHelper {
  public static <T extends CustomPacketPayload> void playToClient(
      CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
    PayloadTypeRegistry.clientboundPlay().register(type, codec);
  }

  public static <T extends CustomPacketPayload> void playToServer(
      CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
    PayloadTypeRegistry.serverboundPlay().register(type, codec);
  }

  public static void sendToServer(CustomPacketPayload payload) {
    ClientPlayNetworking.send(payload);
  }

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
    ServerPlayNetworking.send(player, payload);
  }

  public static void sendToPlayersAround(
      ServerLevel level, double x, double y, double z, double radius, CustomPacketPayload payload) {
    for (ServerPlayer player : level.players()) {
      if (player.distanceToSqr(x, y, z) < radius * radius) sendToPlayer(player, payload);
    }
  }
}
