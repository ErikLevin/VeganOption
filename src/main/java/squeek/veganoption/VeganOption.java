package squeek.veganoption;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import squeek.veganoption.content.ContentModuleHandler;
import squeek.veganoption.content.crafting.PistonCraftingHandler;
import squeek.veganoption.content.recipes.RecipeRegistration;
import squeek.veganoption.helpers.CreativeTabHelper;
import squeek.veganoption.loot.LootRegistration;
import squeek.veganoption.network.ComposterTumblePacketPayloadServerHandler;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.registry.DeferredRegister;

public class VeganOption implements ModInitializer {
  public static final DeferredRegister<Block> REGISTER_BLOCKS =
      DeferredRegister.create(BuiltInRegistries.BLOCK, ModInfo.MODID_LOWER);
  public static final DeferredRegister<Item> REGISTER_ITEMS =
      DeferredRegister.create(BuiltInRegistries.ITEM, ModInfo.MODID_LOWER);
  public static final DeferredRegister<BlockEntityType<?>> REGISTER_BLOCKENTITIES =
      DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ModInfo.MODID_LOWER);
  public static final DeferredRegister<EntityType<?>> REGISTER_ENTITIES =
      DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, ModInfo.MODID_LOWER);
  public static final DeferredRegister<Fluid> REGISTER_FLUIDS =
      DeferredRegister.create(BuiltInRegistries.FLUID, ModInfo.MODID_LOWER);
  public static final DeferredRegister<RecipeSerializer<?>> REGISTER_RECIPESERIALIZERS =
      DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, ModInfo.MODID_LOWER);
  public static final DeferredRegister<MenuType<?>> REGISTER_MENUS =
      DeferredRegister.create(BuiltInRegistries.MENU, ModInfo.MODID_LOWER);
  public static final DeferredRegister<DataComponentType<?>> REGISTER_COMPONENTS =
      DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, ModInfo.MODID_LOWER);

  /** The item contained inside a plastic egg. */
  public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemStack>>
      CONTAINED_ITEM =
          REGISTER_COMPONENTS.register(
              "contained_item",
              () ->
                  DataComponentType.<ItemStack>builder()
                      .persistent(ItemStack.CODEC)
                      .networkSynchronized(ItemStack.STREAM_CODEC)
                      .build());

  public static final Logger Log = LoggerFactory.getLogger(ModInfo.MODID_LOWER);

  @Override
  public void onInitialize() {
    LootRegistration.init();
    ContentModuleHandler.init();
    PistonCraftingHandler.init();
    RecipeRegistration.init();
    squeek.veganoption.content.registry.CompostRegistry.init();

    REGISTER_BLOCKS.register();
    REGISTER_ITEMS.register();
    REGISTER_BLOCKENTITIES.register();
    REGISTER_ENTITIES.register();
    REGISTER_FLUIDS.register();
    REGISTER_RECIPESERIALIZERS.register();
    REGISTER_MENUS.register();
    REGISTER_COMPONENTS.register();
    CreativeTabHelper.createTab();

    ContentModuleHandler.registerCapabilities();
    ContentModuleHandler.registerNetworkPayloads();
    ComposterTumblePacketPayloadServerHandler.register();

    // item components are bound during resource loading, so the module finish
    // stage (which creates ItemStacks) has to wait until a server is starting
    ServerLifecycleEvents.SERVER_STARTING.register(server -> ContentModuleHandler.finishModules());
  }
}
