package org.mundo.diaclient.nametag;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NameTagStore {

    private static final Map<UUID, NameTagData> DATA = new ConcurrentHashMap<>();

    public static void put(UUID uuid, NameTagData data) {
        DATA.put(uuid, data);
    }

    public static NameTagData get(UUID uuid) {
        return DATA.get(uuid);
    }

    public static void remove(UUID uuid) {
        DATA.remove(uuid);
    }

    public static void clear() {
        DATA.clear();
    }
}