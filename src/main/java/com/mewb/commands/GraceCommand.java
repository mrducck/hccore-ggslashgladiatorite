package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GraceCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public GraceCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (args.length == 0) {
            // Check own grace
            if (!(sender instanceof Player player)) {
                MessageUtil.send(sender, "{prefix}&cUsage: /grace <player>");
                return true;
            }

            showGraceStatus(sender, player);
            return true;
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "give" -> {
                if (!sender.hasPermission("hccore.admin")) {
                    MessageUtil.send(sender, "{prefix}&cNo permission!");
                    return true;
                }

                if (args.length < 3) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /grace give <player> <minutes> [reason]");
                    return true;
                }

                handleGive(sender, args);
            }
            case "remove" -> {
                if (!sender.hasPermission("hccore.admin")) {
                    MessageUtil.send(sender, "{prefix}&cNo permission!");
                    return true;
                }

                if (args.length < 2) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /grace remove <player>");
                    return true;
                }

                handleRemove(sender, args[1]);
            }
            case "check" -> {
                if (args.length < 2) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /grace check <player>");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    MessageUtil.send(sender, "{prefix}&cPlayer not found!");
                    return true;
                }

                showGraceStatus(sender, target);
            }
            default -> {
                // Check target player's grace
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    MessageUtil.send(sender, "{prefix}&cPlayer not found!");
                    return true;
                }

                showGraceStatus(sender, target);
            }
        }

        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            MessageUtil.send(sender, "{prefix}&cPlayer not found!");
            return;
        }

        try {
            int minutes = Integer.parseInt(args[2]);

            if (minutes <= 0 || minutes > 1440) { // Max 24 hours
                MessageUtil.send(sender, "{prefix}&cDuration must be between 1 and 1440 minutes!");
                return;
            }

            String reason = args.length >= 4 ? String.join(" ", Arrays.copyOfRange(args, 3, args.length)) : "Admin";

            plugin.getGraceManager().startGrace(target.getUniqueId(), minutes, reason);

            MessageUtil.send(sender, "{prefix}&aGave &e" + target.getName() +
                    " &a" + minutes + " minutes of grace (reason: " + reason + ")");

        } catch (NumberFormatException e) {
            MessageUtil.send(sender, "{prefix}&cInvalid duration!");
        }
    }

    private void handleRemove(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            MessageUtil.send(sender, "{prefix}&cPlayer not found!");
            return;
        }

        if (!plugin.getGraceManager().hasGrace(target.getUniqueId())) {
            MessageUtil.send(sender, "{prefix}&e" + target.getName() + " doesn't have grace protection");
            return;
        }

        plugin.getGraceManager().endGrace(target.getUniqueId());
        MessageUtil.send(sender, "{prefix}&aRemoved grace from &e" + target.getName());
    }

    private void showGraceStatus(CommandSender sender, Player target) {
        boolean hasGrace = plugin.getGraceManager().hasGrace(target.getUniqueId());

        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Grace Period Status ━━━━━━━━━━");
        MessageUtil.send(sender, "&fPlayer: &e" + target.getName());

        if (hasGrace) {
            long seconds = plugin.getGraceManager().getRemainingSeconds(target.getUniqueId());
            int minutes = (int) (seconds / 60);
            int secs = (int) (seconds % 60);

            var grace = plugin.getGraceManager().getGrace(target.getUniqueId());

            MessageUtil.send(sender, "&fStatus: &aACTIVE");
            MessageUtil.send(sender, "&fRemaining: &e" + minutes + "m " + secs + "s");
            MessageUtil.send(sender, "");
            MessageUtil.send(sender, "&7Grace Protection:");
            MessageUtil.send(sender, "&a  ✓ Cannot take damage");
            MessageUtil.send(sender, "&a  ✓ Cannot deal damage");
            MessageUtil.send(sender, "&a  ✓ Some items/blocks restricted");
        } else {
            MessageUtil.send(sender, "&fStatus: &cINACTIVE");
            MessageUtil.send(sender, "&7No grace protection");
        }

        MessageUtil.send(sender, "&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("hccore.admin")) {
                completions.addAll(Arrays.asList("give", "remove", "check"));
            }
            // Add player names
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove") ||
                    args[0].equalsIgnoreCase("check")) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(Arrays.asList("5", "10", "15", "30", "60"));
        } else if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            completions.addAll(Arrays.asList("Admin", "Event", "Beacon_Winner", "Protection"));
        }

        return completions;
    }
}