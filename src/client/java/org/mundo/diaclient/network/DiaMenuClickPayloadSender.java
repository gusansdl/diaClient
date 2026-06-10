package org.mundo.diaclient.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class DiaMenuClickPayloadSender {

    public static void send(int buttonId) {
        if (!ClientPlayNetworking.canSend(DiaMenuClickPayload.TYPE)) {
            return;
        }

        ClientPlayNetworking.send(
                new DiaMenuClickPayload((byte) buttonId)
        );
    }
}