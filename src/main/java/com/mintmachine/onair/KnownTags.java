package com.mintmachine.onair;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client side: who has a tag, as the server last said. Plain Java so it is safe to load on a server,
 * where it simply stays empty.
 */
public final class KnownTags {
    private static final Map<UUID, AirStatus> TAGS = new ConcurrentHashMap<>();

    private KnownTags() {}

    public static AirStatus get(UUID player) {
        return TAGS.getOrDefault(player, AirStatus.OFF);
    }

    static void set(UUID player, AirStatus status) {
        if (status.isOn()) {
            TAGS.put(player, status);
        } else {
            TAGS.remove(player);
        }
    }

    /** On leaving a server, so one server's tags never show on another. */
    public static void clear() {
        TAGS.clear();
    }
}
