package io.github.lyphmods.core.fabric;

import io.github.lyphmods.core.LyphCore;
import net.fabricmc.api.ModInitializer;

/** Fabric entry point: hands over to the common code. */
public final class LyphCoreFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		LyphCore.init();
	}
}
