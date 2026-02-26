package com.gumsgi.soulkeeper.listener;

import com.gumsgi.soulkeeper.item.SoulItemFactory;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

public class CraftListener implements Listener {

    private final SoulItemFactory soulFactory;

    public CraftListener(SoulItemFactory soulFactory) {
        this.soulFactory = soulFactory;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (result == null || result.getType() != Material.BEACON)
            return;

        if (containsSoul(event.getInventory().getMatrix())) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        ItemStack current = event.getCurrentItem();
        if (current == null || current.getType() != Material.BEACON)
            return;

        if (containsSoul(event.getInventory().getMatrix())) {
            event.setCancelled(true);
        }
    }

    private boolean containsSoul(ItemStack[] matrix) {
        for (ItemStack stack : matrix) {
            if (soulFactory.isSoul(stack)) {
                return true;
            }
        }
        return false;
    }
}
