package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.lyphmods.core.api.Scope;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TomlFileTest {
	enum Mode { AUTO, TOP_LEFT }

	@Test
	void readsValuesAndSkipsNoise() {
		String text = """
				# header
				[section]
				grave.enabled = true   # inline comment
				"quoted.key" = 3
				name = "a # not a comment"
				broken line
				= nothing
				grave.enabled = false
				""";
		Map<String, String> values = TomlFile.read(text);
		assertEquals(Map.of("grave.enabled", "false", "quoted.key", "3", "name", "\"a # not a comment\""), values);
	}

	@Test
	void writtenFileReadsBackToTheSameValues() {
		var flag = new Option<>("m", "grave.enabled", Scope.SERVER, OptionType.bool(), true);
		var minutes = new Option<>("m", "grave.minutes", Scope.SERVER, OptionType.intRange(0, 600), 30);
		var mode = new Option<>("m", "button", Scope.CLIENT, OptionType.choice(Mode.class), Mode.AUTO);
		flag.set(false);
		mode.set(Mode.TOP_LEFT);
		String text = TomlFile.write("LyphTest\nserver options", List.of(flag, minutes, mode));
		assertEquals(Map.of("grave.enabled", "false", "grave.minutes", "30", "button", "\"top_left\""), TomlFile.read(text));
	}
}
