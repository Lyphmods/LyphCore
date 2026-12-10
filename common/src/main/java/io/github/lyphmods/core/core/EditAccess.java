package io.github.lyphmods.core.core;

import io.github.lyphmods.core.api.Scope;

/**
 * Who may change which option, from where (docs/SPEC.md §4, "Qui peut changer une option
 * serveur"). The menu greys options out with it; the server applies the same rule again to every
 * change request, since a modified client could skip the menu.
 */
public enum EditAccess {
	/** Can be changed here. */
	EDITABLE,
	/** A server option on a server, and the player is not an operator. */
	OPERATORS_ONLY,
	/** A server option while connected to a server that does not run LyphCore. */
	NOT_ON_THIS_SERVER,
	/** A server option outside a world (title screen): there is no world to apply it to. */
	OPEN_A_WORLD,
	/** A startup option while connected to another machine's server: only its file can change it. */
	IN_SERVER_FILE;

	/** Where the player stands when looking at the options. */
	public record Context(boolean inWorld, boolean hostsTheWorld, boolean serverRunsLyphCore, boolean operator) {
		/** On the title screen or in a mod list, outside any world. */
		public static final Context OUTSIDE_WORLD = new Context(false, false, false, false);
	}

	public static EditAccess of(Scope scope, Context context) {
		return switch (scope) {
			case CLIENT -> EDITABLE;
			case SERVER -> {
				if (!context.inWorld()) {
					yield OPEN_A_WORLD;
				}
				if (context.hostsTheWorld()) {
					yield EDITABLE;
				}
				if (!context.serverRunsLyphCore()) {
					yield NOT_ON_THIS_SERVER;
				}
				yield context.operator() ? EDITABLE : OPERATORS_ONLY;
			}
			case STARTUP -> !context.inWorld() || context.hostsTheWorld() ? EDITABLE : IN_SERVER_FILE;
		};
	}
}
