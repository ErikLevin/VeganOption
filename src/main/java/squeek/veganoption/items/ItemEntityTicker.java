package squeek.veganoption.items;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric replacement for the NeoForge Item#onEntityItemUpdate callback, which was invoked every
 * tick for items existing as entities in the world. Fabric has no equivalent hook, so registered
 * items are ticked by scanning the item entities of all loaded server levels at the end of each
 * server tick.
 */
public class ItemEntityTicker {
  public interface ItemEntityTickerCallback {
    void onEntityItemUpdate(ItemStack stack, ItemEntity itemEntity);
  }

  private static final Map<Item, ItemEntityTickerCallback> itemsToTick = new HashMap<>();
  private static boolean registered = false;

  public static void register(Item item, ItemEntityTickerCallback callback) {
    itemsToTick.put(item, callback);
    if (!registered) {
      registered = true;
      ServerTickEvents.END_SERVER_TICK.register(ItemEntityTicker::onServerTick);
    }
  }

  private static void onServerTick(MinecraftServer server) {
    for (ServerLevel level : server.getAllLevels()) {
      for (Entity entity : level.getAllEntities()) {
        if (entity instanceof ItemEntity itemEntity) {
          ItemEntityTickerCallback callback = itemsToTick.get(itemEntity.getItem().getItem());
          if (callback != null) callback.onEntityItemUpdate(itemEntity.getItem(), itemEntity);
        }
      }
    }
  }
}
