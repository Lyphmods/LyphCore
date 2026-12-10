package io.github.lyphmods.core.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applies the raw values read from a file to options (docs/SPEC.md §4, edge cases): a missing or
 * invalid value falls back to the default for that option only, an unknown key is dropped, and
 * the report says whether the file should be rewritten and what to warn about.
 */
public final class ConfigLoader {
	private ConfigLoader() {
	}

	/** What applying a file found. */
	public record Report(List<String> warnings, boolean rewriteNeeded) {
		public Report {
			warnings = List.copyOf(warnings);
		}
	}

	/** {@linkplain Option#load Loads} each option from {@code raw}, or its default. */
	public static Report load(List<Option<?>> options, Map<String, String> raw) {
		List<String> warnings = new ArrayList<>();
		boolean rewrite = false;
		Set<String> known = new HashSet<>();
		for (Option<?> option : options) {
			known.add(option.key());
			String text = raw.get(option.key());
			if (text == null) {
				option.reset();
				rewrite = true;
				continue;
			}
			try {
				option.loadFromText(text);
			} catch (IllegalArgumentException e) {
				option.reset();
				warnings.add(option.key() + ": " + e.getMessage() + ", using the default");
				rewrite = true;
			}
		}
		for (String key : raw.keySet()) {
			if (!known.contains(key)) {
				warnings.add(key + ": unknown option, removed from the file");
				rewrite = true;
			}
		}
		return new Report(warnings, rewrite);
	}
}
