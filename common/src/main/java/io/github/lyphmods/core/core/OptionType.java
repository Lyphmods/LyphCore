package io.github.lyphmods.core.core;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * How an option's value is written and read back as text: the same form serves the TOML files
 * and the network, so a value always round-trips through {@link #format} and {@link #parse}.
 *
 * @param <T> the value type
 */
public sealed interface OptionType<T> {
	/** Reads a TOML value; throws {@link IllegalArgumentException} if it is malformed or out of bounds. */
	T parse(String raw);

	/** Writes {@code value} as a TOML value. */
	String format(T value);

	/** What the type accepts, for the comment above the option in its file, such as {@code 0 - 600}. */
	String describe();

	/** Whether {@code value} is acceptable (in bounds); used to reject bad defaults early. */
	boolean accepts(T value);

	static OptionType<Boolean> bool() {
		return Bool.INSTANCE;
	}

	static OptionType<Integer> intRange(int min, int max) {
		if (min > max) {
			throw new IllegalArgumentException("min > max: " + min + " > " + max);
		}
		return new IntRange(min, max);
	}

	static OptionType<Double> doubleRange(double min, double max) {
		if (!(min <= max) || Double.isInfinite(min) || Double.isInfinite(max)) {
			throw new IllegalArgumentException("invalid range: " + min + " - " + max);
		}
		return new DoubleRange(min, max);
	}

	static <E extends Enum<E>> OptionType<E> choice(Class<E> type) {
		return new Choice<>(type);
	}

	/** {@code true} or {@code false}. */
	enum Bool implements OptionType<Boolean> {
		INSTANCE;

		@Override
		public Boolean parse(String raw) {
			return switch (raw.trim()) {
				case "true" -> true;
				case "false" -> false;
				default -> throw new IllegalArgumentException("expected true or false, got " + raw);
			};
		}

		@Override
		public String format(Boolean value) {
			return value.toString();
		}

		@Override
		public String describe() {
			return "true | false";
		}

		@Override
		public boolean accepts(Boolean value) {
			return value != null;
		}
	}

	/** A whole number in {@code [min, max]}. */
	record IntRange(int min, int max) implements OptionType<Integer> {
		@Override
		public Integer parse(String raw) {
			int value;
			try {
				value = Integer.parseInt(raw.trim());
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("expected a whole number, got " + raw, e);
			}
			if (!accepts(value)) {
				throw new IllegalArgumentException(value + " is outside " + describe());
			}
			return value;
		}

		@Override
		public String format(Integer value) {
			return value.toString();
		}

		@Override
		public String describe() {
			return min + " - " + max;
		}

		@Override
		public boolean accepts(Integer value) {
			return value != null && value >= min && value <= max;
		}
	}

	/** A decimal number in {@code [min, max]}. */
	record DoubleRange(double min, double max) implements OptionType<Double> {
		@Override
		public Double parse(String raw) {
			double value;
			try {
				value = Double.parseDouble(raw.trim());
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("expected a number, got " + raw, e);
			}
			if (!accepts(value)) {
				throw new IllegalArgumentException(raw.trim() + " is outside " + describe());
			}
			return value;
		}

		@Override
		public String format(Double value) {
			return value.toString();
		}

		@Override
		public String describe() {
			return min + " - " + max;
		}

		@Override
		public boolean accepts(Double value) {
			return value != null && !value.isNaN() && value >= min && value <= max;
		}
	}

	/** One constant of an enum, written as its lowercase name in quotes. */
	record Choice<E extends Enum<E>>(Class<E> type) implements OptionType<E> {
		@Override
		public E parse(String raw) {
			String name = unquote(raw.trim());
			for (E constant : type.getEnumConstants()) {
				if (constant.name().toLowerCase(Locale.ROOT).equals(name)) {
					return constant;
				}
			}
			throw new IllegalArgumentException("expected one of " + describe() + ", got " + raw);
		}

		@Override
		public String format(E value) {
			return "\"" + value.name().toLowerCase(Locale.ROOT) + "\"";
		}

		@Override
		public String describe() {
			return Arrays.stream(type.getEnumConstants()).map(this::format).collect(Collectors.joining(" | "));
		}

		@Override
		public boolean accepts(E value) {
			return value != null;
		}

		/** The constants in declaration order, for a cycling button. */
		public List<E> values() {
			return List.of(type.getEnumConstants());
		}

		private static String unquote(String raw) {
			if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
				return raw.substring(1, raw.length() - 1);
			}
			return raw;
		}
	}
}
