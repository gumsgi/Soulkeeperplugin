package com.gumsgi.soulkeeper.service;

import com.gumsgi.soulkeeper.item.KeeperItemFactory;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KeeperService {

    private final KeeperItemFactory keeperFactory;
    private final boolean protectCustomItems;
    private final int defaultCharges;

    // Memory store for retained items across death/respawn
    private final Map<UUID, List<ItemStack>> retainedItemsAfterDeath = new HashMap<>();

    public KeeperService(KeeperItemFactory keeperFactory, FileConfiguration config) {
        this.keeperFactory = keeperFactory;
        this.protectCustomItems = config.getBoolean("settings.protect-custom-items-on-death", true);
        this.defaultCharges = Math.max(1, config.getInt("keeper.default-charges", 5));
    }

    public int getDefaultCharges() {
        return defaultCharges;
    }

    public boolean isProtectCustomItems() {
        return protectCustomItems;
    }

    public void storeRetainedItems(UUID playerId, List<ItemStack> drops,
            java.util.function.Predicate<ItemStack> isSoulOrKeeper) {
        if (!protectCustomItems)
            return;
        List<ItemStack> retained = new ArrayList<>();
        drops.removeIf(item -> {
            if (isSoulOrKeeper.test(item)) {
                retained.add(item.clone());
                return true;
            }
            return false;
        });
        if (!retained.isEmpty()) {
            retainedItemsAfterDeath.put(playerId, retained);
        }
    }

    public List<ItemStack> getRetainedItems(UUID playerId) {
        return retainedItemsAfterDeath.remove(playerId);
    }

    /**
     * Consumes one charge from the first Keeper found in inventory.
     * 
     * @return true if a charge was consumed
     */
    public boolean consumeOneKeeperCharge(Player player) {
        PlayerInventory inv = player.getInventory();
        ItemStack[] contents = inv.getContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (!keeperFactory.isKeeper(stack))
                continue;

            Integer charges = keeperFactory.getCharges(stack);
            int current = charges == null ? defaultCharges : charges;
            if (current <= 0)
                continue;

            int next = current - 1;
            int stackAmount = stack.getAmount();

            if (stackAmount > 1) {
                // Safely handle legacy stacked keepers by splitting one used keeper out to
                // prevent charge dupes
                stack.setAmount(stackAmount - 1);
                contents[i] = stack;
                inv.setContents(contents);

                if (next > 0) {
                    ItemStack updatedSingle = keeperFactory.createKeeper(next);
                    var overflow = inv.addItem(updatedSingle);
                    if (!overflow.isEmpty()) {
                        for (ItemStack remain : overflow.values()) {
                            player.getWorld().dropItemNaturally(player.getLocation(), remain);
                        }
                    }
                }
                return true;
            }

            if (next <= 0) {
                contents[i] = null;
                inv.setContents(contents);
                return true;
            }

            ItemStack updated = keeperFactory.setCharges(stack, next);
            contents[i] = updated;
            inv.setContents(contents);
            return true;
        }

        return false;
    }

    public void giveKeepers(Player target, int amount) {
        int safe = Math.max(1, amount);
        for (int i = 0; i < safe; i++) {
            ItemStack item = keeperFactory.createKeeper(defaultCharges);
            var overflow = target.getInventory().addItem(item);
            if (!overflow.isEmpty()) {
                for (ItemStack remain : overflow.values()) {
                    target.getWorld().dropItemNaturally(target.getLocation(), remain);
                }
            }
        }
    }
}
