package io.github.lyphmods.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point: each loader module calls {@link #init()} once at startup,
 * so the library's wiring lives in common code and is written only once.
 */
public final class LyphCore {
	public static final String MOD_ID = "lyph_core";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private LyphCore() {
	}

	public static void init() {
		LOG.info("LyphCore loaded");
	}
}
