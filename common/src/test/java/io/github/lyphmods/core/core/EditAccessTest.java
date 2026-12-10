package io.github.lyphmods.core.core;

import static io.github.lyphmods.core.core.EditAccess.of;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.core.EditAccess.Context;
import org.junit.jupiter.api.Test;

class EditAccessTest {
	private static final Context SINGLEPLAYER = new Context(true, true, true, false);
	private static final Context OPERATOR = new Context(true, false, true, true);
	private static final Context PLAYER = new Context(true, false, true, false);
	private static final Context SERVER_WITHOUT_LYPHCORE = new Context(true, false, false, true);

	@Test
	void clientOptionsAreAlwaysEditable() {
		for (Context context : new Context[] {Context.OUTSIDE_WORLD, SINGLEPLAYER, OPERATOR, PLAYER, SERVER_WITHOUT_LYPHCORE}) {
			assertEquals(EditAccess.EDITABLE, of(Scope.CLIENT, context));
		}
	}

	@Test
	void serverOptionsBelongToTheHostOrOperators() {
		assertEquals(EditAccess.EDITABLE, of(Scope.SERVER, SINGLEPLAYER));
		assertEquals(EditAccess.EDITABLE, of(Scope.SERVER, OPERATOR));
		assertEquals(EditAccess.OPERATORS_ONLY, of(Scope.SERVER, PLAYER));
		assertEquals(EditAccess.NOT_ON_THIS_SERVER, of(Scope.SERVER, SERVER_WITHOUT_LYPHCORE));
		assertEquals(EditAccess.OPEN_A_WORLD, of(Scope.SERVER, Context.OUTSIDE_WORLD));
	}

	@Test
	void startupOptionsChangeOnlyOnThisMachine() {
		assertEquals(EditAccess.EDITABLE, of(Scope.STARTUP, Context.OUTSIDE_WORLD));
		assertEquals(EditAccess.EDITABLE, of(Scope.STARTUP, SINGLEPLAYER));
		assertEquals(EditAccess.IN_SERVER_FILE, of(Scope.STARTUP, OPERATOR));
	}
}
