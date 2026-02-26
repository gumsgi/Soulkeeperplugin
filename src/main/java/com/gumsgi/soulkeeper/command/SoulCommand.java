package com.gumsgi.soulkeeper.command;

import com.gumsgi.soulkeeper.item.SoulItemFactory;
import com.gumsgi.soulkeeper.service.SoulService;
import com.gumsgi.soulkeeper.util.MessageUtil;
import com.gumsgi.soulkeeper.util.NumberUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SoulCommand implements CommandExecutor, TabCompleter {

    private final SoulService soulService;
    private final SoulItemFactory soulFactory;
    private static final String PERM_USE = "soulkeeper.use";
    private static final String PERM_ADMIN = "soulkeeper.admin";

    public SoulCommand(SoulService soulService, SoulItemFactory soulFactory) {
        this.soulService = soulService;
        this.soulFactory = soulFactory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERM_USE)) {
            MessageUtil.send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "status":
                return handleStatus(sender);
            case "convert":
                return handleConvert(sender, args);
            case "withdraw":
                return handleWithdraw(sender, args);
            case "give":
                return handleGive(sender, args);
            default:
                sendUsage(sender);
                return true;
        }
    }

    private boolean handleStatus(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "player-only");
            return true;
        }
        double currentMaxHealth = soulService.getCurrentMaxHealth(player);
        MessageUtil.send(player, "soul.status",
                "max", Integer.toString((int) (soulService.getConfiguredMaxHealth() / 2.0D)),
                "current", String.format(Locale.US, "%.1f", currentMaxHealth / 2.0D));
        return true;
    }

    private boolean handleConvert(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "player-only");
            return true;
        }
        int amount = 1;
        if (args.length >= 2) {
            Integer parsed = NumberUtil.parsePositiveInt(args[1]);
            if (parsed == null) {
                MessageUtil.send(sender, "invalid-number");
                return true;
            }
            amount = parsed;
        }
        soulService.convertSoulsToHearts(player, amount);
        return true;
    }

    private boolean handleWithdraw(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "player-only");
            return true;
        }
        int amount = 1;
        if (args.length >= 2) {
            Integer parsed = NumberUtil.parsePositiveInt(args[1]);
            if (parsed == null) {
                MessageUtil.send(sender, "invalid-number");
                return true;
            }
            amount = parsed;
        }
        soulService.convertHeartsToSouls(player, amount);
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERM_ADMIN)) {
            MessageUtil.send(sender, "no-permission");
            return true;
        }
        if (args.length != 3) {
            sendUsage(sender);
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            MessageUtil.send(sender, "player-not-found", "player", args[1]);
            return true;
        }
        Integer amount = NumberUtil.parsePositiveInt(args[2]);
        if (amount == null) {
            MessageUtil.send(sender, "invalid-number");
            return true;
        }
        soulService.giveItem(target, soulFactory.createSoul(amount));
        MessageUtil.send(sender, "soul.given", "amount", Integer.toString(amount), "player", target.getName());
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§eUsage: /soul <convert [amount]|withdraw [amount]|status|give <player> <amount>>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> subs = Arrays.asList("convert", "withdraw", "status", "give");
            for (String s : subs) {
                if (s.startsWith(args[0].toLowerCase()))
                    completions.add(s);
            }
        } else if (args.length == 2 && "give".equalsIgnoreCase(args[0])) {
            return null;
        } else if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            completions.addAll(Arrays.asList("1", "2", "8", "64"));
        } else if (args.length == 2 && ("convert".equalsIgnoreCase(args[0]) || "withdraw".equalsIgnoreCase(args[0]))) {
            completions.addAll(Arrays.asList("1", "2", "4", "8"));
        } else {
            return Collections.emptyList();
        }
        return completions;
    }
}
