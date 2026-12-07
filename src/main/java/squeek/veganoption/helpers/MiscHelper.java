package squeek.veganoption.helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;

public class MiscHelper {
  public static final int MAX_REDSTONE_SIGNAL_STRENGTH = 15;
  public static final int TICKS_PER_SEC = 20;
  public static final int TICKS_PER_DAY = 24000; // 20 minutes realtime
  public static final int NINE_SLOT_WIDTH = 162;
  public static final int STANDARD_GUI_WIDTH = 176;
  public static final int STANDARD_SLOT_WIDTH = 18;
  public static final int STANDARD_SLOT_HEIGHT = 18;

  private static MinecraftServer currentServer;

  static {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
      if (server == currentServer) currentServer = null;
    });
  }

  public static Item getMatchingItemFromList(Collection<Item> haystack, Item needle) {
    if (haystack != null) {
      return haystack.contains(needle) ? needle : null;
    }
    return null;
  }

  public static ItemStack getMatchingItemFromStackList(
      Collection<ItemStack> haystack, Item needle) {
    if (haystack != null) {
      for (ItemStack item : haystack) {
        if (item.getItem() == needle) return item;
      }
    }
    return null;
  }

  /**
   * The RecipeManager is only available on the server; in 26.2 the client no longer holds one, as
   * crafting results are computed server-side.
   */
  public static RecipeManager getRecipeManager() {
    if (currentServer != null) return currentServer.getRecipeManager();

    throw new IllegalStateException(
        "[Vegan Option] RecipeManager is only available on the server!");
  }

  /** Creates a shuffled copy of the provided list */
  public static <T> List<T> newShuffledList(List<T> toShuffle) {
    List<T> shuffled = new ArrayList<T>(toShuffle);
    Collections.shuffle(shuffled);
    return shuffled;
  }

  public static ItemStack getItemStackByObjectName(String name) {
    Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(name));
    return item != null ? new ItemStack(item) : ItemStack.EMPTY;
  }

  public static Fluid getFluidByObjectName(String name) {
    return BuiltInRegistries.FLUID.getValue(Identifier.parse(name));
  }
}
