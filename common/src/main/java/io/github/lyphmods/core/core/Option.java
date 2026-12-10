package io.github.lyphmods.core.core;

import io.github.lyphmods.core.api.ConfigOption;
import io.github.lyphmods.core.api.Scope;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * The implementation behind {@link ConfigOption}: holds the value in effect and, for startup
 * options, the value saved for the next launch, and tells listeners when the value changes.
 *
 * @param <T> the value type
 */
public final class Option<T> implements ConfigOption<T> {
	private final String modId;
	private final String key;
	private final Scope scope;
	private final OptionType<T> type;
	private final T defaultValue;
	private final List<Consumer<T>> listeners = new CopyOnWriteArrayList<>();
	private volatile T value;
	private volatile T saved;

	public Option(String modId, String key, Scope scope, OptionType<T> type, T defaultValue) {
		if (!type.accepts(defaultValue)) {
			throw new IllegalArgumentException("default of " + modId + ":" + key + " is outside " + type.describe() + ": " + defaultValue);
		}
		this.modId = modId;
		this.key = key;
		this.scope = scope;
		this.type = type;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
		this.saved = defaultValue;
	}

	@Override
	public String modId() {
		return modId;
	}

	@Override
	public String key() {
		return key;
	}

	@Override
	public Scope scope() {
		return scope;
	}

	@Override
	public T defaultValue() {
		return defaultValue;
	}

	@Override
	public T get() {
		return value;
	}

	@Override
	public void onChange(Consumer<T> listener) {
		listeners.add(Objects.requireNonNull(listener));
	}

	public OptionType<T> type() {
		return type;
	}

	/** The value written to the file: the value in effect, except for a startup option changed since launch. */
	public T saved() {
		return saved;
	}

	/** Whether a startup option was changed since launch and waits for a restart. */
	public boolean restartPending() {
		return scope == Scope.STARTUP && !Objects.equals(value, saved);
	}

	/**
	 * Changes the value as a player or the server would: a startup option only changes its saved
	 * value, the others change at once and notify their listeners.
	 */
	public void set(T newValue) {
		requireAccepted(newValue);
		saved = newValue;
		if (scope != Scope.STARTUP) {
			applyInEffect(newValue);
		}
	}

	/** Sets both values, as when a file is read at launch or when a world loads; notifies listeners. */
	public void load(T newValue) {
		requireAccepted(newValue);
		saved = newValue;
		applyInEffect(newValue);
	}

	/** Back to the default, as when a world closes; notifies listeners. */
	public void reset() {
		load(defaultValue);
	}

	/** Parses {@code raw} with this option's type and {@linkplain #set sets} it. */
	public void setFromText(String raw) {
		set(type.parse(raw));
	}

	/** Parses {@code raw} with this option's type and {@linkplain #load loads} it. */
	public void loadFromText(String raw) {
		load(type.parse(raw));
	}

	/** The value in effect, as text (the network form). */
	public String valueAsText() {
		return type.format(value);
	}

	/** The default value, as text. */
	public String defaultAsText() {
		return type.format(defaultValue);
	}

	/** The saved value, as text (the file form). */
	public String savedAsText() {
		return type.format(saved);
	}

	private void requireAccepted(T newValue) {
		if (!type.accepts(newValue)) {
			throw new IllegalArgumentException(modId + ":" + key + " does not accept " + newValue);
		}
	}

	private void applyInEffect(T newValue) {
		T old = value;
		value = newValue;
		if (!Objects.equals(old, newValue)) {
			for (Consumer<T> listener : listeners) {
				listener.accept(newValue);
			}
		}
	}

	@Override
	public String toString() {
		return modId + ":" + key + "=" + valueAsText();
	}
}
