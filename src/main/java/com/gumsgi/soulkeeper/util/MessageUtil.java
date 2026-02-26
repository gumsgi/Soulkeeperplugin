package com.gumsgi.soulkeeper.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public final class MessageUtil {

    private static FileConfiguration config;
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private MessageUtil() {
        // Utility class
    }

    public static void init(FileConfiguration configuration) {
        config = configuration;
    }

    public static void send(CommandSender sender, String path) {
        send(sender, path, new String[0]);
    }

    public static void send(CommandSender sender, String path, String... placeholders) {
        if (config == null)
            return;

        String prefix = config.getString("messages.prefix", "[SoulKeeper] ");
        String message = config.getString("messages." + path);

        if (message == null || message.isEmpty())
            return;

        String text = prefix + message;

        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                text = text.replace("%" + placeholders[i] + "%", placeholders[i + 1]);
            }
        }

        Component comp = SERIALIZER.deserialize(text);
        sender.sendMessage(comp);
    }
}
