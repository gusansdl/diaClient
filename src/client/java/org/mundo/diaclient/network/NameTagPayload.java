package org.mundo.diaclient.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record NameTagPayload(byte[] data) implements CustomPacketPayload {

    public static final Type<NameTagPayload> TYPE =
            new Type<>(Identifier.parse("diaclient:nametag"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NameTagPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeBytes(payload.data()),
                    buf -> {
                        byte[] data = new byte[buf.readableBytes()];
                        buf.readBytes(data);
                        return new NameTagPayload(data);
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}