package net.onewaycraft.oneWaySpawn.teleport;

import io.papermc.lib.PaperLib;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.onewaycraft.oneWaySpawn.config.MessageManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class TeleportTask {

    private final JavaPlugin plugin;
    private final Player player;
    private final Location destination;
    private final Location startLocation;
    private final MessageManager messageManager;
    private final TeleportManager teleportManager;
    private final boolean cancelOnMove;
    private int countdown;
    private ScheduledTask task;

    public TeleportTask(JavaPlugin plugin, Player player, Location destination, int delaySeconds,
                        boolean cancelOnMove, MessageManager messageManager,
                        TeleportManager teleportManager, Runnable onComplete) {
        this.plugin = plugin;
        this.player = player;
        this.destination = destination;
        this.startLocation = player.getLocation().clone();
        this.messageManager = messageManager;
        this.teleportManager = teleportManager;
        this.cancelOnMove = cancelOnMove;
        this.countdown = delaySeconds;

        teleportManager.addPendingTeleport(player.getUniqueId());

        if (delaySeconds <= 0) {
            executeTeleport(onComplete);
            teleportManager.removePendingTeleport(player.getUniqueId());
            return;
        }

        player.sendMessage(messageManager.getMessage("teleport.starting",
                "{seconds}", String.valueOf(delaySeconds)));

        task = player.getScheduler().runAtFixedRate(plugin, scheduledTask -> {
            runCountdown();
        }, null, 20L, 20L);
    }

    private void runCountdown() {
        if (!player.isOnline()) {
            cancel();
            return;
        }

        if (cancelOnMove && hasMoved()) {
            player.sendMessage(messageManager.getMessage("teleport.cancelled-moved"));
            cancel();
            return;
        }

        countdown--;

        if (countdown > 0) {
            player.sendMessage(messageManager.getMessage("teleport.countdown",
                    "{seconds}", String.valueOf(countdown)));
        } else {
            executeTeleport(null);
            cancel();
        }
    }

    private void executeTeleport(Runnable onComplete) {
        PaperLib.teleportAsync(player, destination).thenAccept(success -> {
            if (success) {
                player.sendMessage(messageManager.getMessage("command.teleported"));
            } else {
                player.sendMessage(messageManager.getMessage("command.teleport-failed"));
            }
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    private boolean hasMoved() {
        Location current = player.getLocation();
        return startLocation.getWorld() != current.getWorld() ||
               startLocation.distanceSquared(current) > 0.1;
    }

    private void cancel() {
        if (task != null) {
            task.cancel();
        }
        teleportManager.removePendingTeleport(player.getUniqueId());
    }
}
