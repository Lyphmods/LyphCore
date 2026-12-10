package io.github.lyphmods.core.sync;

import io.github.lyphmods.core.LyphCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: asks for fresh values and permission, when the player opens the manager. */
public record RequestServerOptionsPayload() implements CustomPacketPayload {
	public static final RequestServerOptionsPayload INSTANCE = new RequestServerOptionsPayload();
	public static final Type<RequestServerOptionsPayload> TYPE = new Type<>(LyphCore.id("request_server_options"));
	public static final StreamCodec<FriendlyByteBuf, RequestServerOptionsPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<RequestServerOptionsPayload> type() {
		return TYPE;
	}
}
