package io.github.lyphmods.core.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class LyphConfigTest {
	enum Size { SMALL, LARGE }

	@Test
	void builderKeepsDeclarationOrder() {
		var builder = LyphConfig.builder("lyph_test");
		var flag = builder.bool("grave.enabled", true, Scope.SERVER);
		var size = builder.choice("hud.size", Size.LARGE, Scope.CLIENT);
		var config = builder.build();
		assertEquals(List.of(flag, size), config.options());
		assertEquals("lyph_test.config.hud.size", size.translationKey());
		assertEquals(Size.LARGE, size.get());
	}

	@Test
	void builderRejectsBadDeclarations() {
		assertThrows(IllegalArgumentException.class, () -> LyphConfig.builder("Lyph-Test"));
		var builder = LyphConfig.builder("lyph_test");
		builder.bool("a", true, Scope.CLIENT);
		assertThrows(IllegalArgumentException.class, () -> builder.bool("a", false, Scope.CLIENT));
		assertThrows(IllegalArgumentException.class, () -> builder.bool("Bad Key", false, Scope.CLIENT));
		assertThrows(IllegalArgumentException.class, () -> builder.bool("trailing.", false, Scope.CLIENT));
		assertThrows(IllegalArgumentException.class, () -> builder.intRange("n", 20, 0, 10, Scope.CLIENT));
		builder.build();
		assertThrows(IllegalStateException.class, () -> builder.bool("late", true, Scope.CLIENT));
		assertThrows(IllegalStateException.class, builder::build);
	}
}
