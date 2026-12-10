package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lyphmods.core.api.Scope;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConfigStoreTest {
	@Test
	void missingFileIsCreatedWithDefaults() throws IOException {
		Path dir = Files.createTempDirectory("lyph");
		var flag = new Option<>("lyph_test", "flag", Scope.SERVER, OptionType.bool(), true);
		Path file = ConfigStore.file(dir.resolve("lyph"), "lyph_test", Scope.SERVER);
		assertEquals("lyph_test-server.toml", file.getFileName().toString());
		List<String> warnings = ConfigStore.load(file, "header", List.of(flag));
		assertTrue(warnings.isEmpty());
		assertTrue(Files.readString(file).contains("flag = true"));
	}

	@Test
	void savedValueSurvivesAReload() throws IOException {
		Path file = Files.createTempDirectory("lyph").resolve("lyph_test-client.toml");
		var count = new Option<>("lyph_test", "count", Scope.CLIENT, OptionType.intRange(0, 10), 5);
		count.set(8);
		ConfigStore.save(file, "header", List.of(count));
		count.reset();
		ConfigStore.load(file, "header", List.of(count));
		assertEquals(8, count.get());
	}

	@Test
	void invalidValueIsRepairedInTheFile() throws IOException {
		Path file = Files.createTempDirectory("lyph").resolve("lyph_test-client.toml");
		Files.writeString(file, "count = 99\nother = 1\n");
		var count = new Option<>("lyph_test", "count", Scope.CLIENT, OptionType.intRange(0, 10), 5);
		List<String> warnings = ConfigStore.load(file, "header", List.of(count));
		assertEquals(2, warnings.size());
		assertEquals(5, count.get());
		String text = Files.readString(file);
		assertTrue(text.contains("count = 5") && !text.contains("other"));
	}
}
