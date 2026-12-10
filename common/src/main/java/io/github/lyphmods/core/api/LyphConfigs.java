package io.github.lyphmods.core.api;

import io.github.lyphmods.core.core.ConfigRegistry;
import java.util.List;

/**
 * Registers a Lyph mod's configuration with LyphCore: that is what loads its files, syncs its
 * server options and lists it in the pause-screen manager.
 */
public final class LyphConfigs {
	private LyphConfigs() {
	}

	/**
	 * Registers {@code config}; call it once, from the mod's initializer. Safe to call before
	 * LyphCore itself has initialised: the configuration is picked up as soon as it has.
	 *
	 * @throws IllegalStateException if a configuration is already registered for this mod id
	 */
	public static void register(LyphConfig config) {
		ConfigRegistry.INSTANCE.register(config);
	}

	/** Every registered configuration, in registration order. */
	public static List<LyphConfig> all() {
		return ConfigRegistry.INSTANCE.all();
	}
}
