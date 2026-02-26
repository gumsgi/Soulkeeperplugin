package com.gumsgi.soulkeeper.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;

public class PlayerDataStore {

    private final Plugin plugin;
    private final File file;
    private YamlConfiguration data;

    public PlayerDataStore(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        load();
    }

    private void load() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create players.yml", e);
            }
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            data.save(file);
            if (plugin.getConfig().getBoolean("settings.debug-mode", false)) {
                plugin.getLogger().info("Saved player data.");
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save players.yml", e);
        }
    }

    public int getHealthOffsetPoints(UUID playerId) {
        return data.getInt(playerId.toString() + ".health-offset-points", 0);
    }

    public void setHealthOffsetPoints(UUID playerId, int value) {
        data.set(playerId.toString() + ".health-offset-points", value);
    }
}
