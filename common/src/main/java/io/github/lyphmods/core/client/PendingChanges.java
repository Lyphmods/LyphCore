package io.github.lyphmods.core.client;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.config.ConfigService;
import io.github.lyphmods.core.core.Option;
import io.github.lyphmods.core.sync.ClientSync;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Changes made in the menu, applied at once for buttons and a few ticks after the last move for
 * sliders, so dragging a slider does not write the file (or send a packet) at every step.
 */
final class PendingChanges {
	private static final int SLIDER_DELAY_TICKS = 8;

	private record Pending(String text, int ticksLeft) {
	}

	private final Map<Option<?>, Pending> pending = new LinkedHashMap<>();

	void now(Option<?> option, String text) {
		pending.remove(option);
		apply(option, text);
	}

	void later(Option<?> option, String text) {
		pending.put(option, new Pending(text, SLIDER_DELAY_TICKS));
	}

	void tick() {
		Iterator<Map.Entry<Option<?>, Pending>> it = pending.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Option<?>, Pending> entry = it.next();
			Pending next = new Pending(entry.getValue().text(), entry.getValue().ticksLeft() - 1);
			if (next.ticksLeft() <= 0) {
				it.remove();
				apply(entry.getKey(), next.text());
			} else {
				entry.setValue(next);
			}
		}
	}

	void flush() {
		Map<Option<?>, Pending> copy = new LinkedHashMap<>(pending);
		pending.clear();
		copy.forEach((option, change) -> apply(option, change.text()));
	}

	private static void apply(Option<?> option, String text) {
		try {
			if (option.scope() == Scope.SERVER) {
				ClientSync.requestChange(option, text);
			} else {
				ConfigService.changeLocal(option, text);
			}
		} catch (IllegalArgumentException e) {
			LyphCore.LOG.warn("Ignored an invalid value for {}: {}", option, e.getMessage());
		}
	}
}
