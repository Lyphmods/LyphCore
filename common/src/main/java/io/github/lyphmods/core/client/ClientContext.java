package io.github.lyphmods.core.client;

import io.github.lyphmods.core.core.EditAccess;
import io.github.lyphmods.core.sync.ClientSync;
import net.minecraft.client.Minecraft;

/** Where this player stands right now, for {@link EditAccess}. */
final class ClientContext {
	private ClientContext() {
	}

	static EditAccess.Context current() {
		Minecraft minecraft = Minecraft.getInstance();
		boolean inWorld = minecraft.level != null;
		return new EditAccess.Context(inWorld, inWorld && minecraft.hasSingleplayerServer(), ClientSync.serverRunsLyphCore(), ClientSync.mayEdit());
	}
}
