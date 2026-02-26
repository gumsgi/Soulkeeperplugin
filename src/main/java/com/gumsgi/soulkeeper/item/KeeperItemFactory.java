package com.gumsgi.soulkeeper.item;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.UUID;

public class KeeperItemFactory {

    private final NamespacedKey itemTypeKey;
    private final NamespacedKey keeperChargesKey;
    private final NamespacedKey keeperUidKey;
    private final LegacyComponentSerializer serializer = LegacyComponentSerializer.legacyAmpersand();

    public KeeperItemFactory(NamespacedKey itemTypeKey, NamespacedKey keeperChargesKey, NamespacedKey keeperUidKey) {
        this.itemTypeKey = itemTypeKey;
        this.keeperChargesKey = keeperChargesKey;
        this.keeperUidKey = keeperUidKey;
    }

    public ItemStack createKeeper(int charges) {
        ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return item;

        Component name = serializer.deserialize("&6Inventory Keeper").decoration(TextDecoration.ITALIC, false);
        meta.displayName(name);

        List<Component> lore = List.of(
                serializer.deserialize("&7On death: keeps inventory.").decoration(TextDecoration.ITALIC, false),
                serializer.deserialize("&7Charges: &e" + charges).decoration(TextDecoration.ITALIC, false),
                serializer.deserialize("&5Soulbound: not lost on death.").decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        meta.getPersistentDataContainer().set(itemTypeKey, PersistentDataType.STRING, "keeper");
        meta.getPersistentDataContainer().set(keeperChargesKey, PersistentDataType.INTEGER, charges);
        meta.getPersistentDataContainer().set(keeperUidKey, PersistentDataType.STRING, UUID.randomUUID().toString());
        item.setItemMeta(meta);

        return item;
    }

    public boolean isKeeper(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta())
            return false;
        String type = item.getItemMeta().getPersistentDataContainer().get(itemTypeKey, PersistentDataType.STRING);
        return "keeper".equals(type);
    }

    public Integer getCharges(ItemStack item) {
        if (!isKeeper(item))
            return null;
        return item.getItemMeta().getPersistentDataContainer().get(keeperChargesKey, PersistentDataType.INTEGER);
    }

    public ItemStack setCharges(ItemStack item, int newCharges) {
        if (!isKeeper(item))
            return item;
        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return item;

        meta.getPersistentDataContainer().set(keeperChargesKey, PersistentDataType.INTEGER, newCharges);
        List<Component> lore = List.of(
                serializer.deserialize("&7On death: keeps inventory.").decoration(TextDecoration.ITALIC, false),
                serializer.deserialize("&7Charges: &e" + newCharges).decoration(TextDecoration.ITALIC, false),
                serializer.deserialize("&5Soulbound: not lost on death.").decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
