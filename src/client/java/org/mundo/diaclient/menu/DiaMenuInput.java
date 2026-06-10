package org.mundo.diaclient.menu;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;

public class DiaMenuInput {

    private static boolean wasPressed = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            if (client.screen != null) return;

            KeyMapping swapKey = client.options.keySwapOffhand;

            boolean pressed = swapKey.isDown();

            if (client.player.isShiftKeyDown() && pressed && !wasPressed) {
                client.setScreen(new DiaMainMenuScreen());
            }

            wasPressed = pressed;
        });
    }
}