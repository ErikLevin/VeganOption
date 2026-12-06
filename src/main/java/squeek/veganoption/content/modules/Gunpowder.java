package squeek.veganoption.content.modules;

import squeek.veganoption.registry.RegistrationContext;
import net.minecraft.world.item.Item;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.content.IContentModule;


import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

public class Gunpowder implements IContentModule
{
	public static DeferredHolder<Item, Item> sulfur;
	public static DeferredHolder<Item, Item> saltpeter;

	@Override
	public void create()
	{
		sulfur = REGISTER_ITEMS.register("sulfur", () -> new Item(RegistrationContext.itemProperties()));
		saltpeter = REGISTER_ITEMS.register("saltpeter", () -> new Item(RegistrationContext.itemProperties()));
	}
}
