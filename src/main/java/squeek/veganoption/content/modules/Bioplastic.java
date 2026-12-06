package squeek.veganoption.content.modules;

import squeek.veganoption.registry.RegistrationContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import squeek.veganoption.registry.DeferredHolder;
import squeek.veganoption.content.IContentModule;


import static squeek.veganoption.VeganOption.REGISTER_ITEMS;

public class Bioplastic implements IContentModule
{
	public static DeferredHolder<Item, Item> bioplastic;
	public static DeferredHolder<Item, Item> plasticRod;

	@Override
	public void create()
	{
		bioplastic = REGISTER_ITEMS.register("bioplastic", () -> new Item(RegistrationContext.itemProperties()));
		plasticRod = REGISTER_ITEMS.register("plastic_rod", () -> new Item(RegistrationContext.itemProperties()));
	}
}
