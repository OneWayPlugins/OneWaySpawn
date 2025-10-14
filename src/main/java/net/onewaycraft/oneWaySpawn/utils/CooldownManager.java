package net.onewaycraft.oneWaySpawn.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final int cooldownSeconds;

    public CooldownManager(int cooldownSeconds) {
        this.cooldownSeconds = cooldownSeconds;
    }

    public boolean hasCooldown(UUID playerId) {
        if (cooldownSeconds <= 0) {
            return false;
        }

        if (!cooldowns.containsKey(playerId)) {
            return false;
        }

        long timeLeft = getRemainingCooldown(playerId);
        return timeLeft > 0;
    }

    public long getRemainingCooldown(UUID playerId) {
        if (!cooldowns.containsKey(playerId)) {
            return 0;
        }

        long lastUse = cooldowns.get(playerId);
        long timePassed = (System.currentTimeMillis() - lastUse) / 1000;
        long remaining = cooldownSeconds - timePassed;

        return Math.max(0, remaining);
    }

    public void setCooldown(UUID playerId) {
        if (cooldownSeconds > 0) {
            cooldowns.put(playerId, System.currentTimeMillis());
        }
    }

    public void removeCooldown(UUID playerId) {
        cooldowns.remove(playerId);
    }

    public void clearAll() {
        cooldowns.clear();
    }
}
