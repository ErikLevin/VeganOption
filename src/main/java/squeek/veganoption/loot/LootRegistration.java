package squeek.veganoption.loot;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import squeek.veganoption.ModInfo;
import squeek.veganoption.VeganOption;

/**
 * Replacement for the NeoForge global loot modifier system. <br>
 * Loot modifiers are defined as JSON files in data/&lt;namespace&gt;/loot_modifiers/, with the same
 * shape as the old NeoForge loot modifier files: a list of vanilla loot conditions plus the
 * modifier-specific fields. They are applied to the generated loot whenever a loot table drops
 * items and all of their conditions match.
 */
public class LootRegistration {
  private static final Gson GSON = new Gson();
  private static List<LootModifier> modifiers;

  public static void init() {
    LootTableEvents.MODIFY_DROPS.register(LootRegistration::onModifyDrops);
  }

  private static void onModifyDrops(
      Holder<LootTable> table, LootContext context, List<ItemStack> drops) {
    if (modifiers == null) loadModifiers(context);

    for (LootModifier modifier : modifiers) {
      modifier.apply(context, drops);
    }
  }

  private static synchronized void loadModifiers(LootContext context) {
    if (modifiers != null) return;

    List<LootModifier> loaded = new ArrayList<>();
    MinecraftServer server = context.getLevel().getServer();
    ResourceManager resourceManager = server.getResourceManager();
    var ops = server.registryAccess().createSerializationContext(JsonOps.INSTANCE);

    for (Map.Entry<Identifier, Resource> entry :
        resourceManager
            .listResources("loot_modifiers", id -> id.getNamespace().equals(ModInfo.MODID_LOWER))
            .entrySet()) {
      try (Reader reader = entry.getValue().openAsReader()) {
        JsonObject json = GSON.fromJson(reader, JsonObject.class);
        loaded.add(LootModifier.fromJson(ops, json));
      } catch (Exception e) {
        VeganOption.Log.error("Failed to load loot modifier {}", entry.getKey(), e);
      }
    }

    VeganOption.Log.info("Loaded " + loaded.size() + " loot modifiers");
    modifiers = loaded;
  }

  private record LootModifier(
      List<LootItemCondition> conditions,
      Item drop,
      NumberProvider chance,
      NumberProvider num,
      Item replace,
      Item with) {
    public static LootModifier fromJson(
        net.minecraft.resources.RegistryOps<JsonElement> ops, JsonObject json) {
      List<LootItemCondition> conditions = new ArrayList<>();
      if (json.has("conditions")) {
        LootItemCondition.DIRECT_CODEC
            .listOf()
            .parse(ops, json.get("conditions"))
            .result()
            .ifPresentOrElse(
                conditions::addAll,
                () -> {
                  throw new IllegalArgumentException("Failed to parse loot modifier conditions");
                });
      }

      String type = json.get("type").getAsString();
      return switch (type) {
        case "veganoption:simple_block_drop" ->
            new LootModifier(
                conditions,
                parseItem(json, "drop"),
                parseNumber(json, "chance"),
                parseNumber(json, "num"),
                null,
                null);
        case "veganoption:replace_with" ->
            new LootModifier(
                conditions, null, null, null, parseItem(json, "replace"), parseItem(json, "with"));
        default -> throw new IllegalArgumentException("Unknown loot modifier type: " + type);
      };
    }

    private static Item parseItem(JsonObject json, String field) {
      return BuiltInRegistries.ITEM.getValue(Identifier.parse(json.get(field).getAsString()));
    }

    private static NumberProvider parseNumber(JsonObject json, String field) {
      JsonElement element = json.get(field);
      return NumberProviders.CODEC
          .parse(com.mojang.serialization.JsonOps.INSTANCE, element)
          .result()
          .orElseThrow(
              () -> new IllegalArgumentException("Failed to parse number provider: " + element));
    }

    private void apply(LootContext context, List<ItemStack> drops) {
      for (LootItemCondition condition : conditions) {
        if (!condition.test(context)) return;
      }

      if (drop != null) {
        if (context.getRandom().nextFloat() < chance.getFloat(context))
          drops.add(new ItemStack(drop, num.getInt(context)));
      } else if (replace != null) {
        drops.removeIf(stack -> stack.getItem() == replace);
        drops.add(new ItemStack(with));
      }
    }
  }
}
