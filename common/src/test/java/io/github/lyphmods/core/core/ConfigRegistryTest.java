package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConfigRegistryTest {
	private static LyphConfig config(String modId) {
		var builder = LyphConfig.builder(modId);
		builder.bool("flag", true, Scope.SERVER);
		return builder.build();
	}

	@Test
	void lateListenerSeesEarlierRegistrations() {
		var registry = new ConfigRegistry();
		registry.register(config("first"));
		List<String> seen = new ArrayList<>();
		registry.onRegister(config -> seen.add(config.modId()));
		registry.register(config("second"));
		assertEquals(List.of("first", "second"), seen);
	}

	@Test
	void oneConfigurationPerMod() {
		var registry = new ConfigRegistry();
		registry.register(config("lyph_test"));
		assertThrows(IllegalStateException.class, () -> registry.register(config("lyph_test")));
		assertTrue(registry.option("lyph_test", "flag").isPresent());
		assertTrue(registry.option("lyph_test", "missing").isEmpty());
	}
}
