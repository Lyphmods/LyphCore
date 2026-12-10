package io.github.lyphmods.core.core;

import io.github.lyphmods.core.api.Scope;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads and writes one configuration file. A missing, unreadable or partly invalid file never
 * stops the game: the options fall back to their defaults and the file is rewritten cleanly.
 */
public final class ConfigStore {
	private ConfigStore() {
	}

	/** {@code <dir>/<mod_id>-<scope>.toml}, such as {@code lyph_essentials-server.toml}. */
	public static Path file(Path dir, String modId, Scope scope) {
		return dir.resolve(modId + "-" + scope.name().toLowerCase(Locale.ROOT) + ".toml");
	}

	/**
	 * Loads {@code options} from {@code file}, creating or rewriting it when needed.
	 *
	 * @return warnings to log, one per problem found
	 */
	public static List<String> load(Path file, String header, List<Option<?>> options) {
		List<String> warnings = new ArrayList<>();
		Map<String, String> raw = Map.of();
		boolean exists = Files.isRegularFile(file);
		if (exists) {
			try {
				raw = TomlFile.read(Files.readString(file, StandardCharsets.UTF_8));
			} catch (IOException | RuntimeException e) {
				warnings.add(file + ": could not be read (" + e.getMessage() + "), using the defaults");
			}
		}
		ConfigLoader.Report report = ConfigLoader.load(options, raw);
		for (String warning : report.warnings()) {
			warnings.add(file.getFileName() + ": " + warning);
		}
		if (!exists || report.rewriteNeeded()) {
			try {
				save(file, header, options);
			} catch (IOException e) {
				warnings.add(file + ": could not be written (" + e.getMessage() + ")");
			}
		}
		return warnings;
	}

	/** Writes the saved values of {@code options}, through a temporary file so a crash never leaves half a file. */
	public static void save(Path file, String header, List<Option<?>> options) throws IOException {
		Path dir = file.toAbsolutePath().getParent();
		Files.createDirectories(dir);
		Path temporary = Files.createTempFile(dir, file.getFileName().toString(), ".tmp");
		try {
			Files.writeString(temporary, TomlFile.write(header, options), StandardCharsets.UTF_8);
			try {
				Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporary);
		}
	}
}
