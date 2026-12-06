package squeek.veganoption.registry;

import squeek.veganoption.registry.RegistrationContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Block and item properties in 26.2 must have their registry id set before
 * the object is constructed. The deferred register publishes the id of the
 * entry currently being created here right before its supplier runs; block
 * and item classes pick it up through the factory methods below.
 */
public final class RegistrationContext
{
	private static ResourceKey<Block> pendingBlockId;
	private static ResourceKey<Item> pendingItemId;

	private RegistrationContext()
	{
	}

	public static void beginBlock(Identifier id)
	{
		pendingBlockId = ResourceKey.create(Registries.BLOCK, id);
	}

	public static void endBlock()
	{
		pendingBlockId = null;
	}

	public static void beginItem(Identifier id)
	{
		pendingItemId = ResourceKey.create(Registries.ITEM, id);
	}

	public static void endItem()
	{
		pendingItemId = null;
	}

	public static BlockBehaviour.Properties blockProperties()
	{
		return BlockBehaviour.Properties.of().setId(pendingBlockId);
	}

	public static BlockBehaviour.Properties blockPropertiesOfLegacyCopy(Block block)
	{
		return BlockBehaviour.Properties.ofLegacyCopy(block).setId(pendingBlockId);
	}

	public static Item.Properties itemProperties()
	{
		return new Item.Properties().setId(pendingItemId);
	}
}
