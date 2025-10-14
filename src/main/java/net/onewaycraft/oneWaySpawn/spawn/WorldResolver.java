package net.onewaycraft.oneWaySpawn.spawn;

import net.onewaycraft.oneWaySpawn.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.World;

public class WorldResolver {

    private final ConfigManager configManager;

    public WorldResolver(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public World resolve(World fallback) {
        String worldName = configManager.getWorldName();
        if (worldName == null || worldName.isBlank()) {
            return fallback;
        }
        World world = Bukkit.getWorld(worldName);
        return world != null ? world : fallback;
    }
}
