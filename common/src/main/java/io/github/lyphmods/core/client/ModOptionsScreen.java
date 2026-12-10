package io.github.lyphmods.core.client;

import io.github.lyphmods.core.LyphCore;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;
import io.github.lyphmods.core.config.ConfigService;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.core.EditAccess;
import io.github.lyphmods.core.core.Option;
import io.github.lyphmods.core.sync.ClientSync;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** The options of one Lyph mod, grouped by scope (client, server, startup), each greyed out when it cannot be changed here. */
public final class ModOptionsScreen extends OptionsSubScreen {
	private static final int FULL_WIDTH = 310;

	private final LyphConfig config;
	private final PendingChanges changes = new PendingChanges();
	private final Runnable onSync = this::onSync;
	private boolean listening;

	public ModOptionsScreen(Screen parent, LyphConfig config) {
		super(parent, Minecraft.getInstance().options, Component.literal(modName(config)));
		this.config = config;
	}

	static String modName(LyphConfig config) {
		return LyphCore.platform().modName(config.modId()).orElse(config.modId());
	}

	@Override
	protected void init() {
		// init() runs again on resize and rebuild: listen only once until removed().
		if (!listening) {
			ClientSync.addListener(onSync);
			listening = true;
		}
		super.init();
	}

	@Override
	protected void addOptions() {
		EditAccess.Context context = ClientContext.current();
		for (Scope scope : Scope.values()) {
			List<Option<?>> options = ConfigRegistry.options(config, scope);
			if (options.isEmpty()) {
				continue;
			}
			list.addSmall(new StringWidget(FULL_WIDTH, OptionWidgets.HEIGHT,
					Component.translatable("lyph_core.scope." + ConfigService.name(scope)).withStyle(ChatFormatting.UNDERLINE), font), null);
			for (Option<?> option : options) {
				EditAccess access = EditAccess.of(scope, context);
				StringWidget label = new StringWidget(OptionWidgets.WIDTH, OptionWidgets.HEIGHT, OptionWidgets.label(option), font);
				label.setTooltip(OptionWidgets.tooltip(option, access));
				list.addSmall(label, OptionWidgets.create(option, access, changes));
			}
		}
	}

	@Override
	public void tick() {
		super.tick();
		changes.tick();
	}

	@Override
	public void removed() {
		changes.flush();
		ClientSync.removeListener(onSync);
		listening = false;
		super.removed();
	}

	private void onSync() {
		if (minecraft != null && minecraft.gui.screen() == this) {
			changes.flush();
			rebuildWidgets();
		}
	}
}
