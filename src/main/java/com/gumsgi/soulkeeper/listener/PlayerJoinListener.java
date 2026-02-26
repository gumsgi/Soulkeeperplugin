package com.gumsgi.soulkeeper.listener;

import com.gumsgi.soulkeeper.SoulKeeperPlugin;
import com.gumsgi.soulkeeper.service.SoulService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final SoulKeeperPlugin plugin;
    private final SoulService soulService;

    public PlayerJoinListener(SoulKeeperPlugin plugin, SoulService soulService) {
        this.plugin = plugin;
        this.soulService = soulService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        soulService.enforceHeartCap(player);

        if (plugin.getSoulRecipeKey() != null) {
            player.discoverRecipe(plugin.getSoulRecipeKey());
        }
        if (plugin.getKeeperRecipeKey() != null) {
            player.discoverRecipe(plugin.getKeeperRecipeKey());
        }
    }
}
