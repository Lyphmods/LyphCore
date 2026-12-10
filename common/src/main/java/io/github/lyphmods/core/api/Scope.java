package io.github.lyphmods.core.api;

/**
 * Who decides an option's value and when it takes effect (docs/SPEC.md §4).
 */
public enum Scope {
	/** Each player decides for themselves; takes effect at once. Stored on the player's machine. */
	CLIENT,
	/** The world owner (or a server operator) decides for everyone; takes effect at once. Stored in the world save. */
	SERVER,
	/** Read once at launch, for content that cannot change while the game runs; a change waits for the next launch. */
	STARTUP
}
