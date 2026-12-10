package io.github.lyphmods.core.sync;

import io.github.lyphmods.core.LyphCore;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: the value of every server option ({@code mod id -> key -> value as text}),
 * and whether this player may change them. Sent on join, on request, and after every change.
 */
public record ServerOptionsPayload(boolean mayEdit, Map<String, Map<String, String>> values) implements CustomPacketPayload {
	public static final Type<ServerOptionsPayload> TYPE = new Type<>(LyphCore.id("server_options"));
	public static final StreamCodec<FriendlyByteBuf, ServerOptionsPayload> CODEC = CustomPacketPayload.codec(ServerOptionsPayload::write, ServerOptionsPayload::read);

	private static ServerOptionsPayload read(FriendlyByteBuf buf) {
		boolean mayEdit = buf.readBoolean();
		int mods = buf.readVarInt();
		Map<String, Map<String, String>> values = new LinkedHashMap<>();
		for (int i = 0; i < mods; i++) {
			String modId = buf.readUtf();
			int count = buf.readVarInt();
			Map<String, String> options = new LinkedHashMap<>();
			for (int j = 0; j < count; j++) {
				options.put(buf.readUtf(), buf.readUtf());
			}
			values.put(modId, options);
		}
		return new ServerOptionsPayload(mayEdit, values);
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(mayEdit);
		buf.writeVarInt(values.size());
		values.forEach((modId, options) -> {
			buf.writeUtf(modId);
			buf.writeVarInt(options.size());
			options.forEach((key, value) -> {
				buf.writeUtf(key);
				buf.writeUtf(value);
			});
		});
	}

	@Override
	public Type<ServerOptionsPayload> type() {
		return TYPE;
	}
}
