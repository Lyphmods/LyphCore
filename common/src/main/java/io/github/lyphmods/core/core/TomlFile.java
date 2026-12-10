package io.github.lyphmods.core.core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The small subset of TOML that LyphCore writes: comment lines and {@code key = value} lines,
 * one option per line. Reading is lenient (blank lines, comments, sections and stray lines are
 * skipped) so a file edited by hand never stops the game; the values are checked afterwards
 * by {@link ConfigLoader}.
 */
public final class TomlFile {
	private TomlFile() {
	}

	/** The raw values of {@code text}, by key, in file order; a key written twice keeps its last value. */
	public static Map<String, String> read(String text) {
		Map<String, String> values = new LinkedHashMap<>();
		for (String line : text.split("\\R")) {
			String trimmed = line.strip();
			if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("[")) {
				continue;
			}
			int equals = trimmed.indexOf('=');
			if (equals <= 0) {
				continue;
			}
			String key = unquote(trimmed.substring(0, equals).strip());
			String value = stripComment(trimmed.substring(equals + 1)).strip();
			if (!key.isEmpty() && !value.isEmpty()) {
				values.put(key, value);
			}
		}
		return values;
	}

	/**
	 * The file for {@code options}: a header, then for each option a comment with what it accepts
	 * and its default, then its saved value.
	 */
	public static String write(String header, List<Option<?>> options) {
		StringBuilder out = new StringBuilder();
		for (String line : header.split("\\R")) {
			out.append("# ").append(line).append('\n');
		}
		for (Option<?> option : options) {
			out.append('\n');
			appendOption(out, option);
		}
		return out.toString();
	}

	private static <T> void appendOption(StringBuilder out, Option<T> option) {
		out.append("# ").append(option.type().describe())
				.append(" (default: ").append(option.type().format(option.defaultValue())).append(")\n");
		out.append(option.key()).append(" = ").append(option.savedAsText()).append('\n');
	}

	private static String stripComment(String value) {
		boolean quoted = false;
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (c == '"') {
				quoted = !quoted;
			} else if (c == '#' && !quoted) {
				return value.substring(0, i);
			}
		}
		return value;
	}

	private static String unquote(String key) {
		if (key.length() >= 2 && key.startsWith("\"") && key.endsWith("\"")) {
			return key.substring(1, key.length() - 1);
		}
		return key;
	}
}
