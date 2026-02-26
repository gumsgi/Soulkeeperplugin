package com.gumsgi.soulkeeper.command;

import com.gumsgi.soulkeeper.service.KeeperService;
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

public class KeeperCommand implements CommandExecutor, TabCompleter {

    private final KeeperService keeperService;
    private static final String PERM_USE = "soulkeeper.use";
    private static final String PERM_ADMIN = "soulkeeper.admin";

    public KeeperCommand(KeeperService keeperService) {
        this.keeperService = keeperService;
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
            case "withdraw":
                MessageUtil.send(sender, "keeper.withdraw-disabled");
                return true;
            case "give":
                return handleGive(sender, args);
            default:
                sendUsage(sender);
                return true;
        }
    }

    private boolean handleStatus(CommandSender sender) {
        MessageUtil.send(sender, "keeper.status", "charges", Integer.toString(keeperService.getDefaultCharges()));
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
        keeperService.giveKeepers(target, amount);
        MessageUtil.send(sender, "keeper.given", "amount", Integer.toString(amount), "player", target.getName());
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§eUsage: /keeper <status|give <player> <amount>>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> subs = Arrays.asList("status", "give");
            for (String s : subs) {
                if (s.startsWith(args[0].toLowerCase()))
                    completions.add(s);
            }
        } else if (args.length == 2 && "give".equalsIgnoreCase(args[0])) {
            return null; // Let bukkit return players
        } else if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            completions.addAll(Arrays.asList("1", "2", "4", "8", "16"));
        } else {
            return Collections.emptyList();
        }
        return completions;
    }
}
