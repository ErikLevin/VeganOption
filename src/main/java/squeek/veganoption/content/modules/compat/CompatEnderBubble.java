package squeek.veganoption.content.modules.compat;

import squeek.veganoption.content.IContentModule;
import squeek.veganoption.content.modules.Ender;
import squeek.veganoption.content.modules.FrozenBubble;
import squeek.veganoption.content.registry.DescriptionRegistry;

public class CompatEnderBubble implements IContentModule
{
	@Override
	public void create()
	{
	}

	@Override
	public void finish()
	{
		DescriptionRegistry.setUniqueDamageableItem(FrozenBubble.frozenBubble.get());
	}
}
