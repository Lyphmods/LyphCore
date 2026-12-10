package io.github.lyphmods.core.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OptionTypeTest {
	enum Colour { RED, DARK_BLUE }

	@Test
	void boolRoundTrips() {
		var type = OptionType.bool();
		assertEquals(true, type.parse(type.format(true)));
		assertEquals(false, type.parse(" false "));
		assertThrows(IllegalArgumentException.class, () -> type.parse("yes"));
	}

	@Test
	void intRangeRejectsOutOfBoundsAndText() {
		var type = OptionType.intRange(0, 600);
		assertEquals(30, type.parse("30"));
		assertEquals(600, type.parse("600"));
		assertThrows(IllegalArgumentException.class, () -> type.parse("601"));
		assertThrows(IllegalArgumentException.class, () -> type.parse("-1"));
		assertThrows(IllegalArgumentException.class, () -> type.parse("thirty"));
		assertThrows(IllegalArgumentException.class, () -> OptionType.intRange(5, 1));
	}

	@Test
	void doubleRangeRejectsNaNAndBounds() {
		var type = OptionType.doubleRange(0.0, 1.0);
		assertEquals(0.5, type.parse(type.format(0.5)));
		assertThrows(IllegalArgumentException.class, () -> type.parse("1.5"));
		assertThrows(IllegalArgumentException.class, () -> type.parse("NaN"));
		assertFalse(type.accepts(Double.NaN));
	}

	@Test
	void choiceIsWrittenInLowercaseQuotes() {
		var type = OptionType.choice(Colour.class);
		assertEquals("\"dark_blue\"", type.format(Colour.DARK_BLUE));
		assertEquals(Colour.DARK_BLUE, type.parse("\"dark_blue\""));
		assertEquals(Colour.RED, type.parse("red"));
		assertThrows(IllegalArgumentException.class, () -> type.parse("\"DARK_BLUE\""));
		assertTrue(type.describe().contains("\"red\""));
	}
}
