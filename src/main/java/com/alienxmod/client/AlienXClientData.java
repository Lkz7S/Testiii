package com.alienxmod.client;

import com.alienxmod.data.AlienXData;
import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AlienXClientData {
    private static final Map<UUID, AlienXData> STATES = new ConcurrentHashMap<>();

    public static void update(UUID playerUuid, AlienXData data) {
        STATES.put(playerUuid, data);
    }

    public static AlienXData get(UUID playerUuid) {
        return STATES.get(playerUuid);
    }

    public static AlienXData getLocal() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        return STATES.get(player.getUUID());
    }

    public static boolean isTransformed(UUID playerUuid) {
        AlienXData d = STATES.get(playerUuid);
        return d != null && d.isTransformed();
    }

    public static void clear() {
        STATES.clear();
    }

    private AlienXClientData() {}
}
