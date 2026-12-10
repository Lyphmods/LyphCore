package io.github.lyphmods.core.fabric;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.sync.RequestServerOptionsPayload;
import io.github.lyphmods.core.sync.ServerOptionsPayload;
import io.github.lyphmods.core.sync.ServerSync;
import io.github.lyphmods.core.sync.SetServerOptionPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Fabric entry point (both sides): payloads, server lifecycle and player join, then the common code. */
public final class LyphCoreFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(ServerOptionsPayload.TYPE, ServerOptionsPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RequestServerOptionsPayload.TYPE, RequestServerOptionsPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SetServerOptionPayload.TYPE, SetServerOptionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(RequestServerOptionsPayload.TYPE, (payload, context) -> ServerSync.onRequest(context.player()));
		ServerPlayNetworking.registerGlobalReceiver(SetServerOptionPayload.TYPE, (payload, context) -> ServerSync.onSet(context.player(), payload));
		ServerLifecycleEvents.SERVER_STARTING.register(ServerSync::onServerStarting);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerSync.onServerStopped());
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerSync.onPlayerJoin(handler.player));
		LyphCore.init(new FabricPlatform());
	}
}
