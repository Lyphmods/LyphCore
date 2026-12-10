package io.github.lyphmods.core.api;

import java.util.function.Consumer;

/**
 * One option declared by a Lyph mod: read its current value with {@link #get()}, or react to
 * changes with {@link #onChange(Consumer)}. Only LyphCore changes the value (files, sync, menu).
 *
 * @param <T> the value type: {@link Boolean}, {@link Integer}, {@link Double} or an enum
 */
public interface ConfigOption<T> {
	/** The id of the mod that declared the option. */
	String modId();

	/** The key, unique within the mod, such as {@code grave.enabled}. */
	String key();

	Scope scope();

	T defaultValue();

	/**
	 * The value in effect. For a {@link Scope#SERVER} option on a client, the server's value while
	 * connected to a server that runs LyphCore, otherwise the default. For a {@link Scope#STARTUP}
	 * option, the value read at launch.
	 */
	T get();

	/**
	 * Runs {@code listener} with the new value each time the value in effect changes, on the thread
	 * that changed it (server thread for server options, render thread for client options).
	 */
	void onChange(Consumer<T> listener);

	/** The translation key of the option's label: {@code <mod_id>.config.<key>}. */
	default String translationKey() {
		return modId() + ".config." + key();
	}
}
