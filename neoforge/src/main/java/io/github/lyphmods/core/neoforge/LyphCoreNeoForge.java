package io.github.lyphmods.core.neoforge;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.sync.ClientSync;
import io.github.lyphmods.core.sync.RequestServerOptionsPayload;
import io.github.lyphmods.core.sync.ServerOptionsPayload;
import io.github.lyphmods.core.sync.ServerSync;
import io.github.lyphmods.core.sync.SetServerOptionPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * NeoForge entry point (both sides): payloads, server lifecycle and player join, then the common
 * code. The channels are optional, so vanilla clients and servers without LyphCore still connect.
 */
@Mod(LyphCore.MOD_ID)
public final class LyphCoreNeoForge {
	public LyphCoreNeoForge(IEventBus modBus) {
		modBus.addListener(LyphCoreNeoForge::registerPayloads);
		NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> ServerSync.onServerStarting(event.getServer()));
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> ServerSync.onServerStopped());
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				ServerSync.onPlayerJoin(player);
			}
		});
		LyphCore.init(new NeoForgePlatform());
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional()
				.playToClient(ServerOptionsPayload.TYPE, ServerOptionsPayload.CODEC, (payload, context) -> ClientSync.receive(payload))
				.playToServer(RequestServerOptionsPayload.TYPE, RequestServerOptionsPayload.CODEC,
						(payload, context) -> ServerSync.onRequest((ServerPlayer) context.player()))
				.playToServer(SetServerOptionPayload.TYPE, SetServerOptionPayload.CODEC,
						(payload, context) -> ServerSync.onSet((ServerPlayer) context.player(), payload));
	}
}
