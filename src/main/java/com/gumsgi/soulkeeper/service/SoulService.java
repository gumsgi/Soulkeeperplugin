package com.gumsgi.soulkeeper.service;

import com.gumsgi.soulkeeper.item.SoulItemFactory;
import com.gumsgi.soulkeeper.storage.PlayerDataStore;
import com.gumsgi.soulkeeper.util.MessageUtil;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Locale;
import java.util.UUID;

public class SoulService {

    private final PlayerDataStore dataStore;
    private final SoulItemFactory soulItemFactory;

    private final int convertHeartsPerSoul;
    private final int maxExtraHearts;
    private static final double DEFAULT_MAX_HEALTH = 20.0D; // 10 vanilla hearts
    private static final double MIN_MAX_HEALTH = 4.0D; // 2 hearts minimum

    public SoulService(PlayerDataStore dataStore, SoulItemFactory soulItemFactory, FileConfiguration config) {
        this.dataStore = dataStore;
        this.soulItemFactory = soulItemFactory;

        this.convertHeartsPerSoul = Math.max(1, config.getInt("soul.convert-hearts-per-soul", 2));
        this.maxExtraHearts = Math.max(0, config.getInt("soul.max-extra-hearts", 10));
    }

    public double getConfiguredMaxHealth() {
        return DEFAULT_MAX_HEALTH + (maxExtraHearts * 2.0D);
    }

    public double clampHealth(double health) {
        double maxAllowed = getConfiguredMaxHealth();
        return Math.max(MIN_MAX_HEALTH, Math.min(maxAllowed, health));
    }

    public int getNormalizedHealthOffsetPoints(UUID playerId, boolean persistIfChanged) {
        int raw = dataStore.getHealthOffsetPoints(playerId);
        int maxPoints = maxExtraHearts * 2;
        int minPoints = (int) Math.round(MIN_MAX_HEALTH - DEFAULT_MAX_HEALTH);
        int bounded = Math.max(minPoints, Math.min(maxPoints, raw));
        double clampedHealth = clampHealth(DEFAULT_MAX_HEALTH + bounded);
        int normalized = (int) Math.round(clampedHealth - DEFAULT_MAX_HEALTH);

        if (persistIfChanged && raw != normalized) {
            dataStore.setHealthOffsetPoints(playerId, normalized);
        }
        return normalized;
    }

    public void enforceHeartCap(Player player) {
        getNormalizedHealthOffsetPoints(player.getUniqueId(), true);
        applyStoredHealth(player);
    }

    public void applyStoredHealth(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (attr == null)
            return;

        int offset = getNormalizedHealthOffsetPoints(player.getUniqueId(), true);
        double newMaxHealth = clampHealth(DEFAULT_MAX_HEALTH + offset);
        attr.setBaseValue(newMaxHealth);
        if (player.getHealth() > newMaxHealth) {
            player.setHealth(newMaxHealth);
        }
    }

    public double getCurrentMaxHealth(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        return attr == null ? DEFAULT_MAX_HEALTH : attr.getBaseValue();
    }

    private void addHealthOffsetPoints(UUID playerId, int delta) {
        int current = getNormalizedHealthOffsetPoints(playerId, true);
        int next = current + delta;

        int maxPoints = maxExtraHearts * 2;
        if (next > maxPoints)
            next = maxPoints;
        int minPoints = (int) Math.round(MIN_MAX_HEALTH - DEFAULT_MAX_HEALTH);
        if (next < minPoints)
            next = minPoints;

        double clamped = clampHealth(DEFAULT_MAX_HEALTH + next);
        next = (int) Math.round(clamped - DEFAULT_MAX_HEALTH);
        dataStore.setHealthOffsetPoints(playerId, next);
    }

    public void convertSoulsToHearts(Player player, int requestedAmount) {
        enforceHeartCap(player);
        int pointsPerSoul = convertHeartsPerSoul * 2;
        int maxOffsetPoints = maxExtraHearts * 2;
        UUID playerId = player.getUniqueId();
        int currentOffset = getNormalizedHealthOffsetPoints(playerId, true);

        if (currentOffset >= maxOffsetPoints) {
            MessageUtil.send(player, "soul.convert-max", "max",
                    Integer.toString((int) (getConfiguredMaxHealth() / 2.0D)));
            return;
        }

        int availableSouls = countSouls(player.getInventory());
        if (availableSouls <= 0) {
            MessageUtil.send(player, "soul.not-enough");
            return;
        }

        int maxByCap = (maxOffsetPoints - currentOffset) / pointsPerSoul;
        int requestedConvert = Math.min(requestedAmount, Math.min(availableSouls, Math.max(0, maxByCap)));
        if (requestedConvert <= 0) {
            MessageUtil.send(player, "soul.convert-max", "max",
                    Integer.toString((int) (getConfiguredMaxHealth() / 2.0D)));
            return;
        }

        int actuallyRemoved = removeSouls(player.getInventory(), requestedConvert);
        if (actuallyRemoved <= 0) {
            MessageUtil.send(player, "soul.not-enough");
            return;
        }

        int offsetBefore = getNormalizedHealthOffsetPoints(playerId, true);
        addHealthOffsetPoints(playerId, actuallyRemoved * pointsPerSoul);
        int offsetAfter = getNormalizedHealthOffsetPoints(playerId, true);
        int appliedSouls = Math.max(0, (offsetAfter - offsetBefore) / pointsPerSoul);

        if (appliedSouls < actuallyRemoved) {
            int refund = actuallyRemoved - appliedSouls;
            if (refund > 0) {
                giveItem(player, soulItemFactory.createSoul(refund));
            }
        }

        applyStoredHealth(player);
        player.updateInventory();

        if (appliedSouls <= 0) {
            MessageUtil.send(player, "soul.convert-max", "max",
                    Integer.toString((int) (getConfiguredMaxHealth() / 2.0D)));
            return;
        }

        double hearts = getCurrentMaxHealth(player) / 2.0D;
        MessageUtil.send(player, "soul.converted", "amount", Integer.toString(appliedSouls), "hearts",
                String.format(Locale.US, "%.1f", hearts));
    }

    public void convertHeartsToSouls(Player player, int requestedAmount) {
        enforceHeartCap(player);
        int pointsPerSoul = convertHeartsPerSoul * 2;
        UUID playerId = player.getUniqueId();
        int currentOffset = getNormalizedHealthOffsetPoints(playerId, true);

        int maxWithdrawByHealth = (int) Math
                .floor((DEFAULT_MAX_HEALTH + currentOffset - MIN_MAX_HEALTH) / pointsPerSoul);
        int requestedWithdraw = Math.min(requestedAmount, Math.max(0, maxWithdrawByHealth));

        if (requestedWithdraw <= 0) {
            MessageUtil.send(player, "soul.withdraw-failed-health");
            return;
        }

        int offsetBefore = currentOffset;
        addHealthOffsetPoints(playerId, -requestedWithdraw * pointsPerSoul);
        int offsetAfter = getNormalizedHealthOffsetPoints(playerId, true);
        int actuallyDeductedPoints = Math.max(0, offsetBefore - offsetAfter);
        int actuallyWithdrawn = Math.max(0, actuallyDeductedPoints / pointsPerSoul);

        if (actuallyWithdrawn <= 0) {
            MessageUtil.send(player, "soul.withdraw-failed-health");
            applyStoredHealth(player);
            return;
        }

        applyStoredHealth(player);
        giveItem(player, soulItemFactory.createSoul(actuallyWithdrawn));
        player.updateInventory();

        double hearts = getCurrentMaxHealth(player) / 2.0D;
        MessageUtil.send(player, "soul.withdraw-success", "amount", Integer.toString(actuallyWithdrawn), "hearts",
                String.format(Locale.US, "%.1f", hearts));
    }

    private int countSouls(PlayerInventory inv) {
        int total = 0;
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack item = inv.getItem(slot);
            if (soulItemFactory.isSoul(item)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    private int removeSouls(PlayerInventory inv, int amount) {
        int remaining = amount;
        int removed = 0;
        for (int i = 0; i < inv.getSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (!soulItemFactory.isSoul(stack))
                continue;

            int take = Math.min(remaining, stack.getAmount());
            int left = stack.getAmount() - take;
            if (left <= 0) {
                inv.setItem(i, null);
            } else {
                stack.setAmount(left);
                inv.setItem(i, stack);
            }
            remaining -= take;
            removed += take;
        }
        return removed;
    }

    public void giveItem(Player target, ItemStack item) {
        var overflow = target.getInventory().addItem(item);
        if (!overflow.isEmpty()) {
            for (ItemStack remain : overflow.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), remain);
            }
        }
    }
}
