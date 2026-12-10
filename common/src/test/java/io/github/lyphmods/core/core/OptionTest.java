package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lyphmods.core.api.Scope;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class OptionTest {
	@Test
	void serverOptionChangesAtOnceAndNotifiesOnlyOnRealChange() {
		var option = new Option<>("m", "k", Scope.SERVER, OptionType.bool(), true);
		List<Boolean> seen = new ArrayList<>();
		option.onChange(seen::add);
		option.set(true);
		option.set(false);
		option.set(false);
		assertEquals(false, option.get());
		assertEquals(List.of(false), seen);
	}

	@Test
	void startupOptionWaitsForRestart() {
		var option = new Option<>("m", "k", Scope.STARTUP, OptionType.bool(), true);
		List<Boolean> seen = new ArrayList<>();
		option.onChange(seen::add);
		option.set(false);
		assertEquals(true, option.get());
		assertEquals(false, option.saved());
		assertTrue(option.restartPending());
		assertTrue(seen.isEmpty());
		option.set(true);
		assertFalse(option.restartPending());
	}

	@Test
	void loadAndResetChangeBothValues() {
		var option = new Option<>("m", "k", Scope.STARTUP, OptionType.intRange(0, 10), 5);
		option.load(7);
		assertEquals(7, option.get());
		assertEquals(7, option.saved());
		option.reset();
		assertEquals(5, option.get());
	}

	@Test
	void rejectsValuesOutsideTheType() {
		assertThrows(IllegalArgumentException.class, () -> new Option<>("m", "k", Scope.CLIENT, OptionType.intRange(0, 10), 11));
		var option = new Option<>("m", "k", Scope.CLIENT, OptionType.intRange(0, 10), 5);
		assertThrows(IllegalArgumentException.class, () -> option.set(42));
		assertThrows(IllegalArgumentException.class, () -> option.setFromText("42"));
		assertEquals(5, option.get());
	}
}
