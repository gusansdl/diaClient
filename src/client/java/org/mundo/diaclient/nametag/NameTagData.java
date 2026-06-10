package org.mundo.diaclient.nametag;

import java.util.UUID;

public class NameTagData {

    public final UUID uuid;
    public final String name;
    public final String nickname;
    public final String title;
    public final String mode;
    public final int diamond;

    public NameTagData(UUID uuid, String name, String nickname, String title, String mode, int diamond) {
        this.uuid = uuid;
        this.name = name == null ? "" : name;
        this.nickname = nickname == null ? "" : nickname;
        this.title = title == null ? "" : title;
        this.mode = mode == null || mode.isEmpty() ? "CLASSIC" : mode;
        this.diamond = diamond;
    }

    public String displayName() {
        if (!nickname.trim().isEmpty()) return nickname;
        return name;
    }

    public boolean hasTitle() {
        return !title.trim().isEmpty();
    }
}