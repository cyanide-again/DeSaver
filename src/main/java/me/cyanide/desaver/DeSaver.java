package me.cyanide.desaver;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeSaver extends JavaPlugin implements Listener {
    private boolean enabled;
    private String lobby;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        FileConfiguration config = this.getConfig();
        enabled = config.getBoolean("enabled", false) && config.getString("lobby") != null;

        if (enabled) {
            getServer().getPluginManager().registerEvents(this, this);

            lobby = config.getString("lobby");
            loadLobby();
        }
    }

    @Override
    public void onDisable() {
        if (!enabled) {
            return;
        }

        World world = Bukkit.getWorld(lobby);
        if (world != null) {
            World defaultWorld = Bukkit.getWorld(NamespacedKey.minecraft("overworld"));
            for (Player player : world.getPlayers()) {
                player.teleport(defaultWorld.getSpawnLocation());
            }

            Bukkit.unloadWorld(world, false);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        unloadLobbyIfEmpty();
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        if (e.getFrom().getName().equals(lobby)) {
            unloadLobbyIfEmpty();
        }
    }

    public void unloadLobbyIfEmpty() {
        Bukkit.getScheduler().runTask(this, () -> {
            World world = Bukkit.getWorld(lobby);
            if (world != null && world.getPlayers().isEmpty()) {
                boolean unloaded = Bukkit.unloadWorld(world, false);

                if (unloaded) {
                    loadLobby();
                }
            }
        });
    }

    public void loadLobby() {
        World world = Bukkit.createWorld(new WorldCreator(lobby));
        if (world != null) {
            world.setAutoSave(false);
        }
    }
}
