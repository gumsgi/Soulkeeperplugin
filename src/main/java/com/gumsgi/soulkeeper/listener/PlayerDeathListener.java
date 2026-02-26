package com.gumsgi.soulkeeper.listener;

import com.gumsgi.soulkeeper.item.KeeperItemFactory;
import com.gumsgi.soulkeeper.item.SoulItemFactory;
import com.gumsgi.soulkeeper.service.KeeperService;
import com.gumsgi.soulkeeper.service.SoulService;
import com.gumsgi.soulkeeper.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerDeathListener implements Listener {

    private final Plugin plugin;
    private final KeeperService keeperService;
    private final SoulService soulService;
    private final SoulItemFactory soulFactory;
    private final KeeperItemFactory keeperFactory;

    public PlayerDeathListener(Plugin plugin, KeeperService keeperService, SoulService soulService,
            SoulItemFactory soulFactory, KeeperItemFactory keeperFactory) {
        this.plugin = plugin;
        this.keeperService = keeperService;
        this.soulService = soulService;
        this.soulFactory = soulFactory;
        this.keeperFactory = keeperFactory;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        boolean usedCharge = keeperService.consumeOneKeeperCharge(player);

        if (!usedCharge) {
            keeperService.storeRetainedItems(player.getUniqueId(), event.getDrops(),
                    item -> soulFactory.isSoul(item) || keeperFactory.isKeeper(item));
            return;
        }

        event.setKeepInventory(true);
        event.getDrops().clear();
        MessageUtil.send(player, "keeper.used");
    }

    @EventHandler(ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        ItemStack offHand = player.getInventory().getItemInOffHand();
        ItemStack mainHand = player.getInventory().getItemInMainHand();

        // Prevent vanilla totem trigger for Keeper items
        if (keeperFactory.isKeeper(offHand) || keeperFactory.isKeeper(mainHand)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        List<ItemStack> retained = keeperService.getRetainedItems(id);
        if (retained == null || retained.isEmpty())
            return;

        Bukkit.getScheduler().runTask(plugin, () -> {
            Player player = Bukkit.getPlayer(id);
            if (player == null || !player.isOnline())
                return;

            Map<Integer, ItemStack> overflow = player.getInventory().addItem(retained.toArray(new ItemStack[0]));
            if (!overflow.isEmpty()) {
                Location dropLoc = player.getLocation();
                World world = player.getWorld();
                for (ItemStack item : overflow.values()) {
                    world.dropItemNaturally(dropLoc, item);
                }
            }
            soulService.enforceHeartCap(player);
        });
    }
}
