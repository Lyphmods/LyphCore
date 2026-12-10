package io.github.lyphmods.core.neoforge;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.client.LyphModsScreen;
import io.github.lyphmods.core.client.ModOptionsScreen;
import io.github.lyphmods.core.client.PauseButton;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.sync.ClientSync;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NeoForge client entry point: the Lyph button in the pause menu, forgetting the server on
 * disconnect, and a Config button in NeoForge's mod list for LyphCore and every Lyph mod.
 */
@Mod(value = LyphCore.MOD_ID, dist = Dist.CLIENT)
public final class LyphCoreNeoForgeClient {
	public LyphCoreNeoForgeClient() {
		NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) ->
				PauseButton.addTo(event.getScreen(), event.getListenersList(), event::addListener));
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientSync.onDisconnect());
		ConfigRegistry.INSTANCE.onRegister(config -> ModList.get().getModContainerById(config.modId()).ifPresent(container -> {
			IConfigScreenFactory factory = LyphCore.MOD_ID.equals(config.modId())
					? (mod, parent) -> new LyphModsScreen(parent)
					: (mod, parent) -> new ModOptionsScreen(parent, config);
			container.registerExtensionPoint(IConfigScreenFactory.class, factory);
		}));
	}
}
