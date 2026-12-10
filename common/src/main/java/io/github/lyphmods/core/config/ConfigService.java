package io.github.lyphmods.core.config;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.core.ConfigStore;
import io.github.lyphmods.core.core.Option;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Where each option's file lives and when it is read or written (docs/SPEC.md §4): client and
 * startup files in {@code config/lyph/} as soon as a mod registers, server files in
 * {@code <world>/lyph/} while a world runs. Every change goes through here so it is saved at once.
 */
public final class ConfigService {
	private static Path localDir;
	private static boolean loadClientFiles;
	private static volatile Path worldDir;

	private ConfigService() {
	}

	public static void init(Path configDir, boolean dedicatedServer) {
		localDir = configDir.resolve("lyph");
		loadClientFiles = !dedicatedServer;
		ConfigRegistry.INSTANCE.onRegister(ConfigService::loadLocalFiles);
	}

	/** Loads the server options of every mod from the world that is starting. */
	public static void loadWorld(Path worldRoot) {
		worldDir = worldRoot.resolve("lyph");
		for (LyphConfig config : ConfigRegistry.INSTANCE.all()) {
			load(config, Scope.SERVER, worldDir);
		}
	}

	/** Puts every server option back to its default once the world has stopped. */
	public static void unloadWorld() {
		worldDir = null;
		resetServerOptions();
	}

	/** Puts every server option back to its default (world closed, or left a server). */
	public static void resetServerOptions() {
		for (LyphConfig config : ConfigRegistry.INSTANCE.all()) {
			for (Option<?> option : ConfigRegistry.options(config, Scope.SERVER)) {
				option.reset();
			}
		}
	}

	/**
	 * Changes a client or startup option on this machine and saves its file.
	 *
	 * @throws IllegalArgumentException if {@code text} is not a valid value for the option
	 */
	public static void changeLocal(Option<?> option, String text) {
		if (option.scope() == Scope.SERVER) {
			throw new IllegalArgumentException("server options change through the server: " + option);
		}
		option.setFromText(text);
		save(option.modId(), option.scope(), localDir);
	}

	/**
	 * Changes a server option on the server and saves the world's file. The caller has checked the
	 * player's permission (ServerSync).
	 *
	 * @throws IllegalArgumentException if {@code text} is not a valid value for the option
	 */
	public static void changeServer(Option<?> option, String text) {
		if (option.scope() != Scope.SERVER) {
			throw new IllegalArgumentException("not a server option: " + option);
		}
		option.setFromText(text);
		Path dir = worldDir;
		if (dir != null) {
			save(option.modId(), Scope.SERVER, dir);
		}
	}

	private static void loadLocalFiles(LyphConfig config) {
		if (loadClientFiles) {
			load(config, Scope.CLIENT, localDir);
		}
		load(config, Scope.STARTUP, localDir);
		Path dir = worldDir;
		if (dir != null) {
			load(config, Scope.SERVER, dir);
		}
	}

	private static void load(LyphConfig config, Scope scope, Path dir) {
		List<Option<?>> options = ConfigRegistry.options(config, scope);
		if (options.isEmpty()) {
			return;
		}
		Path file = ConfigStore.file(dir, config.modId(), scope);
		for (String warning : ConfigStore.load(file, header(config, scope), options)) {
			LyphCore.LOG.warn(warning);
		}
	}

	private static void save(String modId, Scope scope, Path dir) {
		LyphConfig config = ConfigRegistry.INSTANCE.find(modId).orElseThrow();
		Path file = ConfigStore.file(dir, modId, scope);
		try {
			ConfigStore.save(file, header(config, scope), ConfigRegistry.options(config, scope));
		} catch (IOException e) {
			LyphCore.LOG.error("Could not save {}", file, e);
		}
	}

	private static String header(LyphConfig config, Scope scope) {
		String when = switch (scope) {
			case CLIENT -> "client options: this player only, applied at once";
			case SERVER -> "server options: everyone in this world, applied at once";
			case STARTUP -> "startup options: applied at the next launch";
		};
		return config.modId() + " - " + when + "\n"
				+ "Written by LyphCore. Also editable in game: pause menu, Lyph button.\n"
				+ "Edit this file while the game is closed, or your change may be overwritten.";
	}

	/** Lowercase scope name, for translation keys. */
	public static String name(Scope scope) {
		return scope.name().toLowerCase(Locale.ROOT);
	}
}
