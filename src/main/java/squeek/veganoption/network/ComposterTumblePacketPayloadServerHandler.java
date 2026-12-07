package squeek.veganoption.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import squeek.veganoption.gui.ComposterMenu;

public class ComposterTumblePacketPayloadServerHandler {
  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        ComposterTumblePacketPayload.TYPE,
        (payload, context) -> {
          context
              .server()
              .execute(() -> {
                if (context.player().hasContainerOpen()
                    && context.player().containerMenu instanceof ComposterMenu container
                    && !container.composter.isAerating()) container.composter.aerate();
              });
        });
  }
}
