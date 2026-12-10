package io.github.lyphmods.core;

import io.github.lyphmods.core.api.ConfigOption;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;

/** LyphCore's own options, listed in its own manager like any Lyph mod's. */
public final class LyphCoreConfig {
	/** Where the Lyph button of the pause menu goes (docs/SPEC.md §3). */
	public enum PauseButton {
		/** Next to the pause menu's icon buttons, else left of Options, else the top-left corner. */
		AUTO,
		TOP_LEFT,
		HIDDEN
	}

	private static final LyphConfig.Builder BUILDER = LyphConfig.builder(LyphCore.MOD_ID);

	public static final ConfigOption<PauseButton> PAUSE_BUTTON = BUILDER.choice("pause_button", PauseButton.AUTO, Scope.CLIENT);

	public static final LyphConfig CONFIG = BUILDER.build();

	private LyphCoreConfig() {
	}
}
