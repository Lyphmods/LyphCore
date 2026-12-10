package io.github.lyphmods.core;

import io.github.lyphmods.core.api.LyphConfigs;
import io.github.lyphmods.core.config.ConfigService;
import io.github.lyphmods.core.platform.Platform;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point: each loader module calls {@link #init(Platform)} once at
 * startup, so the library's wiring lives in common code and is written only once.
 */
public final class LyphCore {
	public static final String MOD_ID = "lyph_core";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private static Platform platform;

	private LyphCore() {
	}

	/** An identifier in this mod's namespace. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static Platform platform() {
		if (platform == null) {
			throw new IllegalStateException("LyphCore is not initialised yet");
		}
		return platform;
	}

	public static void init(Platform loaderPlatform) {
		platform = loaderPlatform;
		ConfigService.init(loaderPlatform.configDir(), loaderPlatform.isDedicatedServer());
		LyphConfigs.register(LyphCoreConfig.CONFIG);
		LOG.info("LyphCore loaded");
	}
}
