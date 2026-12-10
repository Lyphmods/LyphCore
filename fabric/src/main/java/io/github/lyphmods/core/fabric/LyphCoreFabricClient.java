package io.github.lyphmods.core.fabric;

import io.github.lyphmods.core.client.PauseButton;
import io.github.lyphmods.core.sync.ClientSync;
import io.github.lyphmods.core.sync.ServerOptionsPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

/** Fabric client entry point: receives the server's options and adds the Lyph button to the pause menu. */
public final class LyphCoreFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(ServerOptionsPayload.TYPE, (payload, context) -> ClientSync.receive(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSync.onDisconnect());
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
				PauseButton.addTo(screen, Screens.getWidgets(screen), Screens.getWidgets(screen)::add));
	}
}
