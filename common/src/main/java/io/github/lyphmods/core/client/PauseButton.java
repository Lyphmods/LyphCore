package io.github.lyphmods.core.client;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.LyphCoreConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

/**
 * Adds the Lyph button to the pause menu (docs/SPEC.md §3). It is placed from the widgets
 * actually on screen, never at fixed coordinates, and skips any spot another mod already uses:
 * next to the menu's row of icon buttons, else left of Options, else the top-left corner.
 */
public final class PauseButton {
	private static final Identifier ICON = LyphCore.id("icon/lyph");
	private static final int SIZE = 20;
	private static final int GAP = 4;

	private PauseButton() {
	}

	/**
	 * @param widgets the screen's widgets after it was built
	 * @param add     adds a widget to the screen
	 */
	public static void addTo(Screen screen, List<? extends Object> widgets, Consumer<AbstractWidget> add) {
		if (!(screen instanceof PauseScreen)) {
			return;
		}
		LyphCoreConfig.PauseButton mode = LyphCoreConfig.PAUSE_BUTTON.get();
		if (mode == LyphCoreConfig.PauseButton.HIDDEN) {
			return;
		}
		List<AbstractWidget> existing = new ArrayList<>();
		for (Object widget : widgets) {
			if (widget instanceof AbstractWidget abstractWidget) {
				existing.add(abstractWidget);
			}
		}
		Button options = optionsButton(existing);
		if (options == null) {
			return; // the pause menu is hidden (F3 + Esc)
		}
		SpriteIconButton button = SpriteIconButton.builder(Component.translatable("lyph_core.button"),
						pressed -> Minecraft.getInstance().gui.setScreen(new LyphModsScreen(screen)), true)
				.width(SIZE)
				.sprite(ICON, 15, 15)
				.build();
		button.setTooltip(Tooltip.create(Component.translatable("lyph_core.button")));
		for (int[] spot : spots(mode, existing, options)) {
			if (fits(spot[0], spot[1], screen, existing)) {
				button.setPosition(spot[0], spot[1]);
				add.accept(button);
				return;
			}
		}
		LyphCore.LOG.warn("No free spot for the Lyph button in the pause menu; it stays hidden");
	}

	private static List<int[]> spots(LyphCoreConfig.PauseButton mode, List<AbstractWidget> existing, Button options) {
		List<int[]> spots = new ArrayList<>();
		if (mode == LyphCoreConfig.PauseButton.AUTO) {
			AbstractWidget lastIcon = lastIconOfBottomRow(existing);
			if (lastIcon != null) {
				spots.add(new int[] {lastIcon.getRight() + GAP, lastIcon.getY()});
			}
			spots.add(new int[] {options.getX() - SIZE - GAP, options.getY()});
		}
		spots.add(new int[] {GAP, GAP});
		return spots;
	}

	private static Button optionsButton(List<AbstractWidget> widgets) {
		for (AbstractWidget widget : widgets) {
			if (widget instanceof Button button
					&& button.getMessage().getContents() instanceof TranslatableContents contents
					&& contents.getKey().equals("menu.options")) {
				return button;
			}
		}
		return null;
	}

	/** The right-most square icon button of the lowest row of them, such as the bug report or mods icons. */
	private static AbstractWidget lastIconOfBottomRow(List<AbstractWidget> widgets) {
		AbstractWidget best = null;
		for (AbstractWidget widget : widgets) {
			if (!(widget instanceof SpriteIconButton) || widget.getWidth() != SIZE || widget.getHeight() != SIZE) {
				continue;
			}
			if (best == null || widget.getY() > best.getY() || widget.getY() == best.getY() && widget.getX() > best.getX()) {
				best = widget;
			}
		}
		return best;
	}

	private static boolean fits(int x, int y, Screen screen, List<AbstractWidget> widgets) {
		if (x < 0 || y < 0 || x + SIZE > screen.width || y + SIZE > screen.height) {
			return false;
		}
		for (AbstractWidget widget : widgets) {
			boolean apart = x + SIZE + 1 <= widget.getX() || widget.getRight() + 1 <= x
					|| y + SIZE + 1 <= widget.getY() || widget.getBottom() + 1 <= y;
			if (widget.visible && !apart) {
				return false;
			}
		}
		return true;
	}
}
