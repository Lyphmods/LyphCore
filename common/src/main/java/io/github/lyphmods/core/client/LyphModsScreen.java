package io.github.lyphmods.core.client;

import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.core.ConfigRegistry;
import io.github.lyphmods.core.sync.ClientSync;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** The manager: every installed Lyph mod that declared a configuration, each opening its options. */
public final class LyphModsScreen extends OptionsSubScreen {
	private static final int FULL_WIDTH = 310;

	public LyphModsScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("lyph_core.screen.mods"));
	}

	@Override
	protected void init() {
		ClientSync.requestRefresh();
		super.init();
	}

	@Override
	protected void addOptions() {
		List<LyphConfig> configs = ConfigRegistry.INSTANCE.all();
		if (configs.isEmpty()) {
			list.addSmall(new StringWidget(FULL_WIDTH, OptionWidgets.HEIGHT, Component.translatable("lyph_core.screen.no_mods"), font), null);
			return;
		}
		for (LyphConfig config : configs) {
			list.addSmall(Button.builder(Component.literal(ModOptionsScreen.modName(config)),
					button -> minecraft.gui.setScreen(new ModOptionsScreen(this, config))).width(FULL_WIDTH).build(), null);
		}
	}
}
