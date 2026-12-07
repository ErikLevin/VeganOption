package squeek.veganoption.helpers;

import static squeek.veganoption.ModInfo.MODID_LOWER;
import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squeek.veganoption.content.modules.CreativeTabProxy;
import squeek.veganoption.registry.DeferredRegister;

public class CreativeTabHelper {
  public static final DeferredRegister<Item> FAKE_ITEMS =
      DeferredRegister.create(BuiltInRegistries.ITEM, MODID_LOWER);

  public static void createTab() {
    FAKE_ITEMS.register();
    Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        Identifier.fromNamespaceAndPath(MODID_LOWER, MODID_LOWER),
        CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup." + MODID_LOWER))
            .icon(() -> new ItemStack(CreativeTabProxy.proxyItem.get()))
            .displayItems((enabledFeatures, entries) ->
                entries.acceptAll(
                    REGISTER_ITEMS.getEntries().stream().map(i -> new ItemStack(i.get())).toList()))
            .build());
  }
}
