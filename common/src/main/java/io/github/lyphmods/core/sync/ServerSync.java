package io.github.lyphmods.core.sync;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.config.ConfigService;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.core.Option;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Server side of the sync (docs/SPEC.md §4): loads the world's server options, sends them to
 * players, and applies a change only from the world's host or an operator.
 */
public final class ServerSync {
	private ServerSync() {
	}

	public static void onServerStarting(MinecraftServer server) {
		ConfigService.loadWorld(server.getWorldPath(LevelResource.ROOT));
	}

	public static void onServerStopped() {
		ConfigService.unloadWorld();
	}

	public static void onPlayerJoin(ServerPlayer player) {
		send(player);
	}

	public static void onRequest(ServerPlayer player) {
		send(player);
	}

	public static void onSet(ServerPlayer player, SetServerOptionPayload request) {
		MinecraftServer server = player.level().getServer();
		if (!mayEdit(server, player)) {
			LyphCore.LOG.warn("{} tried to change {}:{} without permission", player.getName().getString(), request.modId(), request.key());
			send(player);
			return;
		}
		Optional<Option<?>> option = ConfigRegistry.INSTANCE.option(request.modId(), request.key())
				.filter(found -> found.scope() == Scope.SERVER);
		if (option.isEmpty()) {
			send(player);
			return;
		}
		try {
			ConfigService.changeServer(option.get(), request.value());
		} catch (IllegalArgumentException e) {
			LyphCore.LOG.warn("Rejected {}:{} = {} from {}: {}", request.modId(), request.key(), request.value(), player.getName().getString(), e.getMessage());
			send(player);
			return;
		}
		LyphCore.LOG.info("{} set {}:{} to {}", player.getName().getString(), request.modId(), request.key(), request.value());
		for (ServerPlayer other : server.getPlayerList().getPlayers()) {
			send(other);
		}
	}

	/** The world's host (singleplayer, LAN) or an operator: permission level 2, which follows {@code op-permission-level}. */
	static boolean mayEdit(MinecraftServer server, ServerPlayer player) {
		return server.isSingleplayerOwner(player.nameAndId())
				|| server.getProfilePermissions(player.nameAndId()).hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	private static void send(ServerPlayer player) {
		Map<String, Map<String, String>> values = new LinkedHashMap<>();
		for (LyphConfig config : ConfigRegistry.INSTANCE.all()) {
			Map<String, String> options = new LinkedHashMap<>();
			for (Option<?> option : ConfigRegistry.options(config, Scope.SERVER)) {
				options.put(option.key(), option.valueAsText());
			}
			if (!options.isEmpty()) {
				values.put(config.modId(), options);
			}
		}
		LyphCore.platform().sendToPlayer(player, new ServerOptionsPayload(mayEdit(player.level().getServer(), player), values));
	}
}
