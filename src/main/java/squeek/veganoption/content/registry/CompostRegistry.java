package squeek.veganoption.content.registry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import squeek.veganoption.VeganOption;
import squeek.veganoption.content.ContentHelper;

/**
 * Compostable items are registered using the tags veganoption:compostables/brown and
 * veganoption:compostables/green. Items can be blacklisted by tagging them as
 * veganoption:compostables/blacklist. <br>
 * Food items are automatically green, despite not being tagged, unless they are in a bowl or other
 * craft-remainder item, or are flagged as meat via the minecraft:meat item tag. Due to the large
 * number of modded food items, this is handled at runtime.
 */
public class CompostRegistry {
  private static final Set<Item> compostableFoods = new HashSet<>();

  public static void registerAllFoods() {
    long millisecondsStart = System.currentTimeMillis();
    int numRegistered = 0;

    for (Item item : BuiltInRegistries.ITEM) {
      ItemStack itemStack = new ItemStack(item);
      FoodProperties foodProperties = itemStack.get(DataComponents.FOOD);
      ItemStackTemplate remainder = item.getCraftingRemainder();
      if (!isBlacklisted(item)
          && foodProperties != null
          && remainder == null
          && !itemStack.is(ItemTags.MEAT)) {
        compostableFoods.add(item);
        numRegistered++;
      }
    }

    long timeSpentInMilliseconds = System.currentTimeMillis() - millisecondsStart;
    String timeTakenString = "took " + (timeSpentInMilliseconds / 1000.0f) + " seconds";
    VeganOption.Log.info(
        "Found and registered " + numRegistered + " compostable foods (" + timeTakenString + ")");
    VeganOption.Log.info(
        "Important: Foods registered at runtime may not necessarily have the item tag"
            + " veganoption:compostables/green");
  }

  public static void init() {
    ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((server, joined) -> registerAllFoods());
  }

  public static boolean isCompostable(ItemStack itemStack) {
    return isGreen(itemStack) || isBrown(itemStack);
  }

  public static boolean isBrown(ItemStack itemStack) {
    return isBrown(itemStack.getItem());
  }

  public static boolean isBrown(Item item) {
    return ContentHelper.isItemTaggedAs(item, ContentHelper.ItemTags.COMPOSTABLES_BROWN)
        && !isBlacklisted(item);
  }

  public static boolean isGreen(ItemStack itemStack) {
    return isGreen(itemStack.getItem());
  }

  public static boolean isGreen(Item item) {
    if (isBlacklisted(item)) return false;

    if (ContentHelper.isItemTaggedAs(item, ContentHelper.ItemTags.COMPOSTABLES_GREEN)
        || compostableFoods.contains(item)) return true;

    return compostableFoods.contains(item);
  }

  public static boolean isBlacklisted(Item item) {
    return ContentHelper.isItemTaggedAs(item, ContentHelper.ItemTags.COMPOSTABLES_BLACKLIST);
  }

  public static List<Item> getGreens() {
    List<Item> items = new ArrayList<>();
    for (Holder<Item> holder :
        BuiltInRegistries.ITEM.getTagOrEmpty(ContentHelper.ItemTags.COMPOSTABLES_GREEN))
      items.add(holder.value());
    items.addAll(compostableFoods);
    items.removeAll(getBlacklistedItems());
    return items.stream().distinct().toList();
  }

  public static List<Item> getBrowns() {
    List<Item> items = new ArrayList<>();
    for (Holder<Item> holder :
        BuiltInRegistries.ITEM.getTagOrEmpty(ContentHelper.ItemTags.COMPOSTABLES_BROWN))
      items.add(holder.value());
    items.removeAll(getBlacklistedItems());
    return items;
  }

  private static List<Item> getBlacklistedItems() {
    List<Item> items = new ArrayList<>();
    for (Holder<Item> holder :
        BuiltInRegistries.ITEM.getTagOrEmpty(ContentHelper.ItemTags.COMPOSTABLES_BLACKLIST))
      items.add(holder.value());
    return items;
  }
}
