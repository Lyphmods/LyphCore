package io.github.lyphmods.core.core;

import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Every registered configuration. Other mods may register before LyphCore has initialised, so a
 * listener added later is first run on the configurations already there, then on each new one.
 */
public final class ConfigRegistry {
	public static final ConfigRegistry INSTANCE = new ConfigRegistry();

	private final List<LyphConfig> configs = new CopyOnWriteArrayList<>();
	private final List<Consumer<LyphConfig>> listeners = new CopyOnWriteArrayList<>();

	ConfigRegistry() {
	}

	public synchronized void register(LyphConfig config) {
		if (find(config.modId()).isPresent()) {
			throw new IllegalStateException("a configuration is already registered for " + config.modId());
		}
		configs.add(config);
		for (Consumer<LyphConfig> listener : listeners) {
			listener.accept(config);
		}
	}

	/** Runs {@code listener} on every configuration already registered, then on each new one. */
	public synchronized void onRegister(Consumer<LyphConfig> listener) {
		listeners.add(listener);
		for (LyphConfig config : configs) {
			listener.accept(config);
		}
	}

	public List<LyphConfig> all() {
		return List.copyOf(configs);
	}

	public Optional<LyphConfig> find(String modId) {
		return configs.stream().filter(config -> config.modId().equals(modId)).findFirst();
	}

	/** The option {@code key} of mod {@code modId}, if both exist. */
	public Optional<Option<?>> option(String modId, String key) {
		return find(modId).flatMap(config -> config.options().stream()
				.filter(option -> option.key().equals(key))
				.<Option<?>>map(option -> (Option<?>) option)
				.findFirst());
	}

	/** The options of {@code config} that have the given scope, as implementations. */
	public static List<Option<?>> options(LyphConfig config, Scope scope) {
		List<Option<?>> result = new ArrayList<>();
		for (var option : config.options()) {
			if (option.scope() == scope) {
				result.add((Option<?>) option);
			}
		}
		return result;
	}
}
