package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HCCoreCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public HCCoreCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission("hccore.admin")) {
            MessageUtil.send(sender, "{prefix}&cNo permission!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.getConfigManager().reload();
                MessageUtil.send(sender, plugin.getConfigManager().getMessage("admin.reload"));
            }
            case "info" -> {
                sendInfo(sender);
            }
            case "help" -> {
                sendHelp(sender);
            }
            default -> {
                MessageUtil.send(sender, "{prefix}&cUnknown subcommand. Use /hccore help");
            }
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&e&l━━━━━━━━━━ HCCore Commands ━━━━━━━━━━");
        MessageUtil.send(sender, "&e/hccore reload &7- Reload configuration");
        MessageUtil.send(sender, "&e/hccore info &7- Show server information");
        MessageUtil.send(sender, "&e/week [set|reset] &7- Manage weeks");
        MessageUtil.send(sender, "&e/dimension <enable|disable> <dim> &7- Control dimensions");
        MessageUtil.send(sender, "&e/beacon spawn &7- Spawn respawn beacon");
        MessageUtil.send(sender, "&e/revive <player> &7- Revive a player");
        MessageUtil.send(sender, "&e/deathban <player> &7- View deathban info");
        MessageUtil.send(sender, "&e/lives &7- View your stats");
    }

    private void sendInfo(CommandSender sender) {
        int week = plugin.getWeekManager().getCurrentWeek();
        int alive = plugin.getPlayerStateManager().getAlivePlayers().size();
        int spectating = plugin.getPlayerStateManager().getSpectatingPlayers().size();
        int deathbanned = plugin.getPlayerStateManager().getDeathbannedPlayers().size();

        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Server Status ━━━━━━━━━━");
        MessageUtil.send(sender, "&fWeek: &e" + week);
        MessageUtil.send(sender, "&fAlive: &a" + alive);
        MessageUtil.send(sender, "&fSpectating: &e" + spectating);
        MessageUtil.send(sender, "&fDeathbanned: &c" + deathbanned);
        MessageUtil.send(sender, "&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("reload");
            completions.add("info");
            completions.add("help");
        }

        return completions;
    }
}