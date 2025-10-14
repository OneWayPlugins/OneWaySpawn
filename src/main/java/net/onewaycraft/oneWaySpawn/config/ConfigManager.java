package net.onewaycraft.oneWaySpawn.config;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigManager {

    private final JavaPlugin plugin;
    private String worldName;
    private int centerX;
    private int centerZ;
    private int radius;
    private int maxAttempts;
    private boolean respawnAtSpawn;
    private int teleportDelay;
    private int cooldown;
    private boolean cancelOnMove;
    private final Set<Material> blockedBlocks = new HashSet<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        loadSettings();
    }

    public void reload() {
        plugin.reloadConfig();
        loadSettings();
    }

    private void loadSettings() {
        FileConfiguration config = plugin.getConfig();

        worldName = config.getString("spawn.world", "");
        centerX = config.getInt("spawn.center.x", 0);
        centerZ = config.getInt("spawn.center.z", 0);
        radius = Math.max(0, config.getInt("spawn.radius", 0));
        maxAttempts = Math.max(1, config.getInt("spawn.max-attempts", 32));
        respawnAtSpawn = config.getBoolean("respawn-at-spawn", true);
        teleportDelay = Math.max(0, config.getInt("teleport-delay", 3));
        cooldown = Math.max(0, config.getInt("cooldown", 60));
        cancelOnMove = config.getBoolean("cancel-on-move", true);

        blockedBlocks.clear();
        List<String> blockedList = config.getStringList("spawn.blocked-blocks");
        for (String entry : blockedList) {
            Material material = Material.matchMaterial(entry);
            if (material != null) {
                blockedBlocks.add(material);
            } else {
                plugin.getLogger().warning("Invalid material in blocked-blocks list: " + entry);
            }
        }
    }

    public String getWorldName() {
        return worldName;
    }

    public int getCenterX() {
        return centerX;
    }

    public int getCenterZ() {
        return centerZ;
    }

    public int getRadius() {
        return radius;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public Set<Material> getBlockedBlocks() {
        return blockedBlocks;
    }

    public boolean isRespawnAtSpawn() {
        return respawnAtSpawn;
    }

    public int getTeleportDelay() {
        return teleportDelay;
    }

    public int getCooldown() {
        return cooldown;
    }

    public boolean isCancelOnMove() {
        return cancelOnMove;
    }
}
