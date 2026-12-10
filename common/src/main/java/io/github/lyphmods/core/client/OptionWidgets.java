package io.github.lyphmods.core.client;

import io.github.lyphmods.core.core.EditAccess;
import io.github.lyphmods.core.core.Option;
import io.github.lyphmods.core.core.OptionType;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

/** Builds the control for one option (on/off and choice buttons, sliders), greyed out when it cannot be changed. */
final class OptionWidgets {
	static final int WIDTH = 150;
	static final int HEIGHT = 20;

	private OptionWidgets() {
	}

	/** The option's name, with its tooltip, and a marker when a startup change waits for a restart. */
	static Component label(Option<?> option) {
		MutableComponent label = Component.translatable(option.translationKey());
		if (option.restartPending()) {
			label.append(Component.literal(" *").withStyle(ChatFormatting.GOLD));
		}
		return label;
	}

	static Tooltip tooltip(Option<?> option, EditAccess access) {
		MutableComponent text = Component.empty();
		String tooltipKey = option.translationKey() + ".tooltip";
		if (Language.getInstance().has(tooltipKey)) {
			text.append(Component.translatable(tooltipKey)).append("\n");
		}
		if (option.restartPending()) {
			text.append(Component.translatable("lyph_core.restart_pending").withStyle(ChatFormatting.GOLD)).append("\n");
		}
		if (access != EditAccess.EDITABLE) {
			text.append(Component.translatable("lyph_core.access." + access.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY)).append("\n");
		}
		text.append(Component.translatable("lyph_core.default", option.type().format(option.defaultValue())).withStyle(ChatFormatting.DARK_GRAY));
		return Tooltip.create(text);
	}

	@SuppressWarnings("unchecked")
	static AbstractWidget create(Option<?> option, EditAccess access, PendingChanges changes) {
		AbstractWidget widget = switch (option.type()) {
			case OptionType.Bool bool -> bool((Option<Boolean>) option, changes);
			case OptionType.IntRange range -> new NumberSlider(option, range.min(), range.max(), true, changes);
			case OptionType.DoubleRange range -> new NumberSlider(option, range.min(), range.max(), false, changes);
			case OptionType.Choice<?> choice -> choice((Option<Enum<?>>) option, (OptionType.Choice<?>) choice, changes);
		};
		widget.active = access == EditAccess.EDITABLE;
		widget.setTooltip(tooltip(option, access));
		return widget;
	}

	private static AbstractWidget bool(Option<Boolean> option, PendingChanges changes) {
		return CycleButton.onOffBuilder(option.saved())
				.displayOnlyValue()
				.create(0, 0, WIDTH, HEIGHT, Component.translatable(option.translationKey()),
						(button, value) -> changes.now(option, option.type().format(value)));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static AbstractWidget choice(Option<Enum<?>> option, OptionType.Choice<?> type, PendingChanges changes) {
		OptionType raw = option.type();
		return CycleButton.<Enum<?>>builder(value -> Component.translatable(option.translationKey() + "." + value.name().toLowerCase(Locale.ROOT)), option.saved())
				.withValues(CycleButton.ValueListSupplier.create((java.util.List<Enum<?>>) (java.util.List) type.values()))
				.displayOnlyValue()
				.create(0, 0, WIDTH, HEIGHT, Component.translatable(option.translationKey()),
						(button, value) -> changes.now(option, raw.format(value)));
	}

	/** A slider over a number range; whole numbers snap to integers. */
	private static final class NumberSlider extends AbstractSliderButton {
		private final Option<?> option;
		private final double min;
		private final double max;
		private final boolean whole;
		private final PendingChanges changes;

		NumberSlider(Option<?> option, double min, double max, boolean whole, PendingChanges changes) {
			super(0, 0, WIDTH, HEIGHT, Component.empty(), max > min ? (number(option) - min) / (max - min) : 0);
			this.option = option;
			this.min = min;
			this.max = max;
			this.whole = whole;
			this.changes = changes;
			updateMessage();
		}

		private static double number(Option<?> option) {
			return ((Number) option.saved()).doubleValue();
		}

		private double current() {
			double raw = min + value * (max - min);
			return whole ? Math.round(raw) : Mth.clamp(Math.round(raw * 100) / 100.0, min, max);
		}

		private String text() {
			double current = current();
			return whole ? Long.toString((long) current) : Double.toString(current);
		}

		@Override
		protected void updateMessage() {
			if (option != null) {
				setMessage(Component.literal(text()));
			}
		}

		@Override
		protected void applyValue() {
			changes.later(option, text());
		}
	}
}
