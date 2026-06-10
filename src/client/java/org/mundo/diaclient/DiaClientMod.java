package org.mundo.diaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.mundo.diaclient.menu.DiaMenuInput;
import org.mundo.diaclient.nametag.NameTagData;
import org.mundo.diaclient.nametag.NameTagStore;
import org.mundo.diaclient.network.DiaMenuClickPayload;
import org.mundo.diaclient.network.NameTagPayload;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.UUID;

public class DiaClientMod implements ClientModInitializer {

    public static final String MOD_ID = "diaclient";

    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.clientboundPlay().register(
                NameTagPayload.TYPE,
                NameTagPayload.STREAM_CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                DiaMenuClickPayload.TYPE,
                DiaMenuClickPayload.STREAM_CODEC
        );

        DiaMenuInput.register();

        ClientPlayNetworking.registerGlobalReceiver(
                NameTagPayload.TYPE,
                (payload, context) -> context.client().execute(() -> {
                    try {
                        DataInputStream in = new DataInputStream(
                                new ByteArrayInputStream(payload.data())
                        );

                        String json = in.readUTF();
                        handleJson(json);

                    } catch (Exception e) {
                        System.out.println("[DiaClient] nametag parse failed: " + e.getMessage());
                        e.printStackTrace();
                    }
                })
        );

        System.out.println("########################");
        System.out.println("DIA CLIENT LOADED");
        System.out.println("DIA MENU LOADED");
        System.out.println("########################");
    }

    private void handleJson(String json) {
        String type = getJsonValue(json, "type");

        if ("clear".equalsIgnoreCase(type)) {
            NameTagStore.clear();
            return;
        }

        String uuidText = getJsonValue(json, "uuid");
        if (uuidText == null || uuidText.isEmpty()) {
            return;
        }

        UUID uuid;

        try {
            uuid = UUID.fromString(uuidText);
        } catch (Exception e) {
            return;
        }

        if ("remove".equalsIgnoreCase(type)) {
            NameTagStore.remove(uuid);
            return;
        }

        if ("update".equalsIgnoreCase(type)) {
            String name = getJsonValue(json, "name");
            String nickname = getJsonValue(json, "nickname");
            String title = getJsonValue(json, "title");
            String mode = getJsonValue(json, "mode");
            String diamondText = getJsonValue(json, "diamond");

            int diamond = 0;

            try {
                diamond = Integer.parseInt(diamondText);
            } catch (Exception ignored) {
            }

            NameTagStore.put(uuid, new NameTagData(
                    uuid,
                    name,
                    nickname,
                    title,
                    mode,
                    diamond
            ));
        }
    }

    private String getJsonValue(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) return "";

        start += pattern.length();

        StringBuilder sb = new StringBuilder();
        boolean escaping = false;

        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escaping) {
                if (c == 'n') sb.append('\n');
                else sb.append(c);
                escaping = false;
                continue;
            }

            if (c == '\\') {
                escaping = true;
                continue;
            }

            if (c == '"') break;

            sb.append(c);
        }

        return sb.toString();
    }
}