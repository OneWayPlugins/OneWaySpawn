package net.onewaycraft.oneWaySpawn.listeners;

import io.papermc.lib.PaperLib;
import net.onewaycraft.oneWaySpawn.config.ConfigManager;
import net.onewaycraft.oneWaySpawn.spawn.SpawnLocationFinder;
import net.onewaycraft.oneWaySpawn.spawn.WorldResolver;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerSpawnListener implements Listener {

    private final SpawnLocationFinder spawnFinder;
    private final WorldResolver worldResolver;
    private final ConfigManager configManager;

    public PlayerSpawnListener(SpawnLocationFinder spawnFinder, WorldResolver worldResolver,
                               ConfigManager configManager) {
        this.spawnFinder = spawnFinder;
        this.worldResolver = worldResolver;
        this.configManager = configManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPlayedBefore()) {
            return;
        }

        spawnFinder.findRandomSpawnLocationAsync(
                worldResolver.resolve(player.getWorld()),
                location -> PaperLib.teleportAsync(player, location)
        );
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!configManager.isRespawnAtSpawn()) {
            return;
        }

        World world = worldResolver.resolve(event.getPlayer().getWorld());
        event.setRespawnLocation(world.getSpawnLocation());

        spawnFinder.findRandomSpawnLocationAsync(world, location -> {
            PaperLib.teleportAsync(event.getPlayer(), location);
        });
    }
}
