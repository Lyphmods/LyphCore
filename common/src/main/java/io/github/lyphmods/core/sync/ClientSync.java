package io.github.lyphmods.core.sync;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.config.ConfigService;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.core.Option;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Client side of the sync: applies the server's values to the server options and remembers
 * whether the server runs LyphCore and lets this player edit. Uses no client-only class, so the
 * loaders can register its handler from common code.
 */
public final class ClientSync {
	private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
	private static volatile boolean serverRunsLyphCore;
	private static volatile boolean mayEdit;

	private ClientSync() {
	}

	/** Whether the server sent its options since this client connected. */
	public static boolean serverRunsLyphCore() {
		return serverRunsLyphCore;
	}

	/** Whether the server lets this player change server options (host or operator). */
	public static boolean mayEdit() {
		return mayEdit;
	}

	/** Runs {@code listener} after each update from the server, on the client thread. */
	public static void addListener(Runnable listener) {
		LISTENERS.add(listener);
	}

	public static void removeListener(Runnable listener) {
		LISTENERS.remove(listener);
	}

	/** Applies the server's values: unknown options are ignored, options the server did not send keep their default. */
	public static void receive(ServerOptionsPayload payload) {
		serverRunsLyphCore = true;
		mayEdit = payload.mayEdit();
		for (LyphConfig config : ConfigRegistry.INSTANCE.all()) {
			Map<String, String> values = payload.values().getOrDefault(config.modId(), Map.of());
			for (Option<?> option : ConfigRegistry.options(config, Scope.SERVER)) {
				String text = values.get(option.key());
				if (text == null) {
					option.reset();
					continue;
				}
				try {
					option.loadFromText(text);
				} catch (IllegalArgumentException e) {
					LyphCore.LOG.warn("Server sent an invalid value for {}: {}", option, e.getMessage());
					option.reset();
				}
			}
		}
		LISTENERS.forEach(Runnable::run);
	}

	/** Forgets the server: its options go back to their defaults. */
	public static void onDisconnect() {
		serverRunsLyphCore = false;
		mayEdit = false;
		ConfigService.resetServerOptions();
	}

	/** Asks the server for fresh values and permission, if it runs LyphCore. */
	public static void requestRefresh() {
		if (serverRunsLyphCore) {
			LyphCore.platform().sendToServer(RequestServerOptionsPayload.INSTANCE);
		}
	}

	/** Asks the server to change a server option. */
	public static void requestChange(Option<?> option, String text) {
		if (serverRunsLyphCore) {
			LyphCore.platform().sendToServer(new SetServerOptionPayload(option.modId(), option.key(), text));
		}
	}
}
