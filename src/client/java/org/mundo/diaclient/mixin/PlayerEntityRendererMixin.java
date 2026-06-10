package org.mundo.diaclient.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Avatar;
import org.mundo.diaclient.nametag.NameTagData;
import org.mundo.diaclient.nametag.NameTagStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public abstract class PlayerEntityRendererMixin {

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void diaclient$replaceNameTag(
            Avatar entity,
            AvatarRenderState state,
            float partialTicks,
            CallbackInfo ci
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) return;
        if (!(entity instanceof ClientAvatarEntity)) return;
        if (entity.getUUID().equals(minecraft.player.getUUID())) return;

        NameTagData data = NameTagStore.get(entity.getUUID());
        if (data == null) return;

        String nickname = data.displayName();
        String title = data.hasTitle() ? data.title : "";
        String mode = data.mode == null ? "CLASSIC" : data.mode.toUpperCase();

        if (mode.equals("DIAMOND")) {
            String line1 =
                    data.diamond >= 1_000_000
                            ? "§c" + data.diamond + "§f개"
                            : "§b" + data.diamond + "§f개";
            String line2 = title.isEmpty() ? nickname : title + " " + nickname;

            state.nameTag = colorText(line1);
            state.scoreText = colorText(line2);
            return;
        }

        // CLASSIC
        if (title.isEmpty()) {
            state.nameTag = colorText(nickname);
            state.scoreText = null;
        } else {
            state.nameTag = colorText(title);
            state.scoreText = colorText(nickname);
        }
    }

    @Inject(
            method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void diaclient$forceShowName(
            Avatar entity,
            double distanceToCameraSq,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) return;
        if (!(entity instanceof ClientAvatarEntity)) return;
        if (entity.getUUID().equals(minecraft.player.getUUID())) return;

        NameTagData data = NameTagStore.get(entity.getUUID());
        if (data == null) return;

        cir.setReturnValue(distanceToCameraSq <= 96 * 96);
    }

    private Component colorText(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }

        MutableComponent result = Component.empty();

        int currentColor = 0xFFFFFF;
        StringBuilder buffer = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (c == '§' && i + 1 < text.length()) {
                char code = text.charAt(i + 1);

                // §x§R§R§G§G§B§B 형식
                if ((code == 'x' || code == 'X') && i + 13 < text.length()) {
                    flush(result, buffer, currentColor);

                    StringBuilder hex = new StringBuilder();

                    boolean valid = true;
                    for (int j = 0; j < 6; j++) {
                        int sectionIndex = i + 2 + (j * 2);
                        int charIndex = i + 3 + (j * 2);

                        if (sectionIndex >= text.length()
                                || charIndex >= text.length()
                                || text.charAt(sectionIndex) != '§') {
                            valid = false;
                            break;
                        }

                        hex.append(text.charAt(charIndex));
                    }

                    if (valid) {
                        try {
                            currentColor = Integer.parseInt(hex.toString(), 16);
                            i += 13;
                            continue;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }

                // 일반 §a, §b, §f 색상
                Integer legacyColor = legacyColor(code);
                if (legacyColor != null) {
                    flush(result, buffer, currentColor);
                    currentColor = legacyColor;
                    i++;
                    continue;
                }

                // §r 리셋
                if (code == 'r' || code == 'R') {
                    flush(result, buffer, currentColor);
                    currentColor = 0xFFFFFF;
                    i++;
                    continue;
                }
            }

            buffer.append(c);
        }

        flush(result, buffer, currentColor);
        return result;
    }

    private void flush(MutableComponent result, StringBuilder buffer, int color) {
        if (buffer.length() == 0) return;

        result.append(
                Component.literal(buffer.toString())
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)))
        );

        buffer.setLength(0);
    }

    private Integer legacyColor(char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> 0x000000;
            case '1' -> 0x0000AA;
            case '2' -> 0x00AA00;
            case '3' -> 0x00AAAA;
            case '4' -> 0xAA0000;
            case '5' -> 0xAA00AA;
            case '6' -> 0xFFAA00;
            case '7' -> 0xAAAAAA;
            case '8' -> 0x555555;
            case '9' -> 0x5555FF;
            case 'a' -> 0x55FF55;
            case 'b' -> 0x55FFFF;
            case 'c' -> 0xFF5555;
            case 'd' -> 0xFF55FF;
            case 'e' -> 0xFFFF55;
            case 'f' -> 0xFFFFFF;
            default -> null;
        };
    }
}