package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lyphmods.core.api.Scope;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConfigLoaderTest {
	private final Option<Boolean> flag = new Option<>("m", "flag", Scope.SERVER, OptionType.bool(), true);
	private final Option<Integer> count = new Option<>("m", "count", Scope.SERVER, OptionType.intRange(0, 10), 5);

	@Test
	void completeValidFileNeedsNoRewrite() {
		var report = ConfigLoader.load(List.of(flag, count), Map.of("flag", "false", "count", "7"));
		assertEquals(false, flag.get());
		assertEquals(7, count.get());
		assertTrue(report.warnings().isEmpty());
		assertFalse(report.rewriteNeeded());
	}

	@Test
	void invalidValueFallsBackForThatOptionOnly() {
		var report = ConfigLoader.load(List.of(flag, count), Map.of("flag", "false", "count", "99"));
		assertEquals(false, flag.get());
		assertEquals(5, count.get());
		assertEquals(1, report.warnings().size());
		assertTrue(report.rewriteNeeded());
	}

	@Test
	void missingValueUsesDefaultAndUnknownKeyIsDropped() {
		count.load(9);
		var report = ConfigLoader.load(List.of(flag, count), Map.of("flag", "true", "old.key", "1"));
		assertEquals(5, count.get());
		assertEquals(1, report.warnings().size());
		assertTrue(report.warnings().get(0).startsWith("old.key"));
		assertTrue(report.rewriteNeeded());
	}
}
