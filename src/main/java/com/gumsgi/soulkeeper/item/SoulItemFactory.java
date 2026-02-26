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

public class SoulItemFactory {

    private final NamespacedKey itemTypeKey;
    private final LegacyComponentSerializer serializer = LegacyComponentSerializer.legacyAmpersand();

    public SoulItemFactory(NamespacedKey itemTypeKey) {
        this.itemTypeKey = itemTypeKey;
    }

    public ItemStack createSoul(int amount) {
        ItemStack item = new ItemStack(Material.NETHER_STAR, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return item;

        Component name = serializer.deserialize("&dSoul").decoration(TextDecoration.ITALIC, false);
        meta.displayName(name);

        List<Component> lore = List.of(
                serializer.deserialize("&7A condensed soul fragment.").decoration(TextDecoration.ITALIC, false),
                serializer.deserialize("&8Craft ingredient and heart converter.").decoration(TextDecoration.ITALIC,
                        false),
                serializer.deserialize("&5Soulbound: not lost on death.").decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);

        meta.getPersistentDataContainer().set(itemTypeKey, PersistentDataType.STRING, "soul");
        item.setItemMeta(meta);

        return item;
    }

    public boolean isSoul(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta())
            return false;
        String type = item.getItemMeta().getPersistentDataContainer().get(itemTypeKey, PersistentDataType.STRING);
        return "soul".equals(type);
    }
}
