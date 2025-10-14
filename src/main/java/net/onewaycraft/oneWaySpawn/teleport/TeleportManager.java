package net.onewaycraft.oneWaySpawn.teleport;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class TeleportManager {

    private final Set<UUID> pendingTeleports = new HashSet<>();

    public boolean hasPendingTeleport(UUID playerId) {
        return pendingTeleports.contains(playerId);
    }

    public void addPendingTeleport(UUID playerId) {
        pendingTeleports.add(playerId);
    }

    public void removePendingTeleport(UUID playerId) {
        pendingTeleports.remove(playerId);
    }

    public void clearAll() {
        pendingTeleports.clear();
    }
}
