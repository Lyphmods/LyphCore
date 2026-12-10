package io.github.lyphmods.core.platform;

import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * What the common code needs from the loader. Each loader module implements it and passes it to
 * {@link io.github.lyphmods.core.LyphCore#init(Platform)}.
 */
public interface Platform {
	/** The game's configuration folder ({@code config/}). */
	Path configDir();

	/** The display name of an installed mod, as its loader metadata gives it. */
	Optional<String> modName(String modId);

	/** Whether this is a dedicated server, where client options are never loaded. */
	boolean isDedicatedServer();

	/** Sends {@code payload} to {@code player}, if the player's client can receive it (runs LyphCore). */
	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	/** Sends {@code payload} from the client to the server it is connected to. Client only. */
	void sendToServer(CustomPacketPayload payload);
}
