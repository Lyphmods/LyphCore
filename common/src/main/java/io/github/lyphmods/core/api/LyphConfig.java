package io.github.lyphmods.core.api;

import io.github.lyphmods.core.core.Option;
import io.github.lyphmods.core.core.OptionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The configuration of one Lyph mod: its options, declared once at startup with a {@link Builder}
 * and registered with {@link LyphConfigs#register(LyphConfig)} (docs/API.md).
 *
 * <pre>{@code
 * private static final LyphConfig.Builder BUILDER = LyphConfig.builder("lyph_essentials");
 * public static final ConfigOption<Boolean> GRAVE = BUILDER.bool("grave.enabled", true, Scope.SERVER);
 * public static final LyphConfig CONFIG = BUILDER.build();
 * }</pre>
 */
public final class LyphConfig {
	private static final Pattern MOD_ID = Pattern.compile("[a-z0-9_]+");
	private static final Pattern KEY = Pattern.compile("[a-z0-9_]+(\\.[a-z0-9_]+)*");

	private final String modId;
	private final List<ConfigOption<?>> options;

	private LyphConfig(String modId, List<ConfigOption<?>> options) {
		this.modId = modId;
		this.options = Collections.unmodifiableList(options);
	}

	/** Starts the configuration of the mod {@code modId} (lowercase letters, digits, underscores). */
	public static Builder builder(String modId) {
		if (modId == null || !MOD_ID.matcher(modId).matches()) {
			throw new IllegalArgumentException("invalid mod id: " + modId);
		}
		return new Builder(modId);
	}

	public String modId() {
		return modId;
	}

	/** The options in declaration order, which is also their order in files and in the menu. */
	public List<ConfigOption<?>> options() {
		return options;
	}

	/** Declares options one by one, then {@link #build()} freezes the list. */
	public static final class Builder {
		private final String modId;
		private final List<ConfigOption<?>> options = new ArrayList<>();
		private final Set<String> keys = new HashSet<>();
		private boolean built;

		private Builder(String modId) {
			this.modId = modId;
		}

		/** An on/off option. */
		public ConfigOption<Boolean> bool(String key, boolean defaultValue, Scope scope) {
			return add(key, OptionType.bool(), defaultValue, scope);
		}

		/** A whole number between {@code min} and {@code max}, both included. */
		public ConfigOption<Integer> intRange(String key, int defaultValue, int min, int max, Scope scope) {
			return add(key, OptionType.intRange(min, max), defaultValue, scope);
		}

		/** A decimal number between {@code min} and {@code max}, both included. */
		public ConfigOption<Double> doubleRange(String key, double defaultValue, double min, double max, Scope scope) {
			return add(key, OptionType.doubleRange(min, max), defaultValue, scope);
		}

		/** One value of an enum; each constant's label is {@code <mod_id>.config.<key>.<constant in lowercase>}. */
		public <E extends Enum<E>> ConfigOption<E> choice(String key, E defaultValue, Scope scope) {
			if (defaultValue == null) {
				throw new IllegalArgumentException("choice needs a default value: " + key);
			}
			return add(key, OptionType.choice(defaultValue.getDeclaringClass()), defaultValue, scope);
		}

		public LyphConfig build() {
			if (built) {
				throw new IllegalStateException("configuration already built: " + modId);
			}
			built = true;
			return new LyphConfig(modId, new ArrayList<>(options));
		}

		private <T> ConfigOption<T> add(String key, OptionType<T> type, T defaultValue, Scope scope) {
			if (built) {
				throw new IllegalStateException("configuration already built: " + modId);
			}
			if (key == null || !KEY.matcher(key).matches()) {
				throw new IllegalArgumentException("invalid option key in " + modId + ": " + key);
			}
			if (!keys.add(key)) {
				throw new IllegalArgumentException("duplicate option key in " + modId + ": " + key);
			}
			if (scope == null) {
				throw new IllegalArgumentException("option needs a scope: " + key);
			}
			Option<T> option = new Option<>(modId, key, scope, type, defaultValue);
			options.add(option);
			return option;
		}
	}
}
