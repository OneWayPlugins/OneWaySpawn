package net.onewaycraft.oneWaySpawn.spawn;

import net.onewaycraft.oneWaySpawn.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Random;
import java.util.function.Consumer;

public class SpawnLocationFinder {

    private final ConfigManager configManager;
    private final Random random;

    public SpawnLocationFinder(ConfigManager configManager) {
        this.configManager = configManager;
        this.random = new Random();
    }

    public void findRandomSpawnLocationAsync(World world, Consumer<Location> callback) {
        if (world == null) {
            callback.accept(Bukkit.getWorlds().get(0).getSpawnLocation());
            return;
        }
        tryFindSpawnAttempt(world, 0, callback);
    }

    private void tryFindSpawnAttempt(World world, int attemptCount, Consumer<Location> callback) {
        if (attemptCount >= configManager.getMaxAttempts()) {
            callback.accept(world.getSpawnLocation());
            return;
        }

        int x = configManager.getCenterX() + random.nextInt(configManager.getRadius() * 2 + 1) - configManager.getRadius();
        int z = configManager.getCenterZ() + random.nextInt(configManager.getRadius() * 2 + 1) - configManager.getRadius();

        world.getChunkAtAsync(x >> 4, z >> 4).thenAccept(chunk -> {
            int y = world.getHighestBlockYAt(x, z);
            Material groundType = world.getBlockAt(x, y, z).getType();

            if (configManager.getBlockedBlocks().contains(groundType)) {
                tryFindSpawnAttempt(world, attemptCount + 1, callback);
                return;
            }

            Location target = new Location(world, x + 0.5, y + 1, z + 0.5);
            if (!isSpawnSpaceFree(target)) {
                tryFindSpawnAttempt(world, attemptCount + 1, callback);
                return;
            }

            callback.accept(target);
        });
    }

    private boolean isSpawnSpaceFree(Location location) {
        Material feet = location.getBlock().getType();
        Material head = location.clone().add(0, 1, 0).getBlock().getType();
        return feet.isAir() && head.isAir();
    }
}
