package net.onewaycraft.oneWaySpawn.commands;

import net.onewaycraft.oneWaySpawn.config.ConfigManager;
import net.onewaycraft.oneWaySpawn.config.MessageManager;
import net.onewaycraft.oneWaySpawn.spawn.SpawnLocationFinder;
import net.onewaycraft.oneWaySpawn.spawn.WorldResolver;
import net.onewaycraft.oneWaySpawn.teleport.TeleportManager;
import net.onewaycraft.oneWaySpawn.teleport.TeleportTask;
import net.onewaycraft.oneWaySpawn.utils.CooldownManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SpawnCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final SpawnLocationFinder spawnFinder;
    private final WorldResolver worldResolver;
    private final MessageManager messageManager;
    private final ConfigManager configManager;
    private final CooldownManager cooldownManager;
    private final TeleportManager teleportManager;

    public SpawnCommand(JavaPlugin plugin, SpawnLocationFinder spawnFinder, WorldResolver worldResolver,
                       MessageManager messageManager, ConfigManager configManager,
                       CooldownManager cooldownManager, TeleportManager teleportManager) {
        this.plugin = plugin;
        this.spawnFinder = spawnFinder;
        this.worldResolver = worldResolver;
        this.messageManager = messageManager;
        this.configManager = configManager;
        this.cooldownManager = cooldownManager;
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messageManager.getMessage("command.player-only"));
            return true;
        }

        if (teleportManager.hasPendingTeleport(player.getUniqueId())) {
            player.sendMessage(messageManager.getMessage("teleport.already-pending"));
            return true;
        }

        if (cooldownManager.hasCooldown(player.getUniqueId())) {
            long remaining = cooldownManager.getRemainingCooldown(player.getUniqueId());
            player.sendMessage(messageManager.getMessage("cooldown.active",
                    "{time}", formatTime(remaining)));
            return true;
        }

        cooldownManager.setCooldown(player.getUniqueId());

        spawnFinder.findRandomSpawnLocationAsync(
                worldResolver.resolve(player.getWorld()),
                location -> {
                    new TeleportTask(
                            plugin,
                            player,
                            location,
                            configManager.getTeleportDelay(),
                            configManager.isCancelOnMove(),
                            messageManager,
                            teleportManager,
                            null
                    );
                }
        );

        return true;
    }

    private String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "s";
        }
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        return minutes + "m " + remainingSeconds + "s";
    }
}
