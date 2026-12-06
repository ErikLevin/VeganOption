package squeek.veganoption.content;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import squeek.veganoption.network.NetworkHelper;

public interface IContentModule
{
	/**
	 * Instantiate and register blocks and items
	 */
	void create();

	/**
	 * Handle anything else (called from common setup)
	 */
	default void finish() {}

	/**
	 * Called on the client only, after client setup.
	 */
	@Environment(EnvType.CLIENT)
	default void finishClient() {}

	/**
	 * Register block entity / entity renderers; called on the client only.
	 */
	@Environment(EnvType.CLIENT)
	default void registerRenderers() {}

	/**
	 * Register Transfer API storages (fluids, items) for this module's blocks and items.
	 */
	default void registerCapabilities() {}

	/**
	 * Register networking payloads for this module.
	 */
	default void registerNetworkPayloads() {}
}
