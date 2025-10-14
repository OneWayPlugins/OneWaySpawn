package net.onewaycraft.oneWaySpawn;

import io.papermc.lib.PaperLib;
import net.onewaycraft.oneWaySpawn.commands.SpawnCommand;
import net.onewaycraft.oneWaySpawn.config.ConfigManager;
import net.onewaycraft.oneWaySpawn.config.MessageManager;
import net.onewaycraft.oneWaySpawn.listeners.PlayerSpawnListener;
import net.onewaycraft.oneWaySpawn.spawn.SpawnLocationFinder;
import net.onewaycraft.oneWaySpawn.spawn.WorldResolver;
import net.onewaycraft.oneWaySpawn.teleport.TeleportManager;
import net.onewaycraft.oneWaySpawn.utils.CooldownManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OneWaySpawn extends JavaPlugin {

    private ConfigManager configManager;
    private MessageManager messageManager;
    private SpawnLocationFinder spawnFinder;
    private WorldResolver worldResolver;
    private TeleportManager teleportManager;
    private CooldownManager cooldownManager;

    @Override
    public void onEnable() {
        PaperLib.suggestPaper(this);

        configManager = new ConfigManager(this);
        messageManager = new MessageManager(this);
        spawnFinder = new SpawnLocationFinder(configManager);
        worldResolver = new WorldResolver(configManager);
        teleportManager = new TeleportManager();
        cooldownManager = new CooldownManager(configManager.getCooldown());

        getServer().getPluginManager().registerEvents(
                new PlayerSpawnListener(spawnFinder, worldResolver, configManager),
                this
        );

        registerSpawnCommand();

        getLogger().info(messageManager.getMessage("plugin.enabled"));
    }

    private void registerSpawnCommand() {
        SpawnCommand spawnCommand = new SpawnCommand(
                this, spawnFinder, worldResolver, messageManager,
                configManager, cooldownManager, teleportManager
        );

        if (getCommand("spawn") != null) {
            getCommand("spawn").setExecutor(spawnCommand);
        }

        try {
            org.bukkit.command.PluginCommand command = getCommand("spawn");
            if (command != null) {
                command.setExecutor(spawnCommand);
                getServer().getCommandMap().register(getName().toLowerCase(), command);
            }
        } catch (Exception e) {
            getLogger().warning("Could not force-register /spawn command: " + e.getMessage());
        }
    }

    @Override
    public void onDisable() {
        getLogger().info(messageManager.getMessage("plugin.disabled"));
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public SpawnLocationFinder getSpawnFinder() {
        return spawnFinder;
    }

    public WorldResolver getWorldResolver() {
        return worldResolver;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }
}
