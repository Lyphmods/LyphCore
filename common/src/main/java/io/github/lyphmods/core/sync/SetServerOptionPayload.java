package io.github.lyphmods.core.sync;

import io.github.lyphmods.core.LyphCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: asks to change one server option. The server checks the permission again. */
public record SetServerOptionPayload(String modId, String key, String value) implements CustomPacketPayload {
	public static final Type<SetServerOptionPayload> TYPE = new Type<>(LyphCore.id("set_server_option"));
	public static final StreamCodec<FriendlyByteBuf, SetServerOptionPayload> CODEC = CustomPacketPayload.codec(SetServerOptionPayload::write, SetServerOptionPayload::read);

	private static SetServerOptionPayload read(FriendlyByteBuf buf) {
		return new SetServerOptionPayload(buf.readUtf(), buf.readUtf(), buf.readUtf());
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeUtf(modId);
		buf.writeUtf(key);
		buf.writeUtf(value);
	}

	@Override
	public Type<SetServerOptionPayload> type() {
		return TYPE;
	}
}
