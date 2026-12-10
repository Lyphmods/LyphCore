package io.github.lyphmods.core.neoforge;

import io.github.lyphmods.core.LyphCore;
import net.neoforged.fml.common.Mod;

/** NeoForge entry point: hands over to the common code. */
@Mod(LyphCore.MOD_ID)
public final class LyphCoreNeoForge {
	public LyphCoreNeoForge() {
		LyphCore.init();
	}
}
