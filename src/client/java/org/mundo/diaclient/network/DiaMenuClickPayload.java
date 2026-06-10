package org.mundo.diaclient.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DiaMenuClickPayload(byte buttonId) implements CustomPacketPayload {

    public static final Type<DiaMenuClickPayload> TYPE =
            new Type<>(Identifier.parse("diaclient:menu_click"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DiaMenuClickPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeByte(payload.buttonId()),
                    buf -> new DiaMenuClickPayload(buf.readByte())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}