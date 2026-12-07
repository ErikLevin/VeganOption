package squeek.veganoption.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import squeek.veganoption.blocks.EnderRiftBlock;
import squeek.veganoption.helpers.RandomHelper;

public class EnderRiftParticlePacketPayloadClientHandler {
  @Environment(EnvType.CLIENT)
  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(
        EnderRiftParticlePacketPayload.TYPE,
        (payload, context) -> {
          context
              .client()
              .execute(() ->
                  EnderRiftBlock.spawnBlockTeleportFX(
                      context.player().level(),
                      payload.x(),
                      payload.y(),
                      payload.z(),
                      RandomHelper.random));
        });
  }
}
