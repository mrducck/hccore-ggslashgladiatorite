package com.mewb.commands;

import com.mewb.database.PlayerData;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DeathbanCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public DeathbanCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        Player target;

        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                MessageUtil.send(sender, "{prefix}&cUsage: /deathban <player>");
                return true;
            }
            target = (Player) sender;
        } else {
            if (!sender.hasPermission("hccore.admin")) {
                MessageUtil.send(sender, "{prefix}&cNo permission!");
                return true;
            }

            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                MessageUtil.send(sender, "{prefix}&cPlayer not found!");
                return true;
            }
        }

        PlayerData data = plugin.getPlayerStateManager().getPlayerData(target.getUniqueId());
        if (data == null) {
            MessageUtil.send(sender, "{prefix}&cPlayer data not found!");
            return true;
        }

        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Deathban Info ━━━━━━━━━━");
        MessageUtil.send(sender, "&fPlayer: &e" + target.getName());
        MessageUtil.send(sender, "&fState: " + data.getState().getDisplay());

        if (data.isDeathbanned()) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm");
            String expiryDate = sdf.format(new Date(data.getDeathbanExpiry()));

            MessageUtil.send(sender, "&fDeathban Type: &c" + data.getDeathbanType().name());
            MessageUtil.send(sender, "&fExpires: &c" + expiryDate);

            long remaining = data.getDeathbanExpiry() - System.currentTimeMillis();
            MessageUtil.send(sender, "&fTime Remaining: &c" + formatTime(remaining));
        } else {
            MessageUtil.send(sender, "&aPlayer is not deathbanned");
        }

        MessageUtil.send(sender, "&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        return true;
    }

    private String formatTime(long millis) {
        long days = millis / (1000 * 60 * 60 * 24);
        long hours = (millis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
        long minutes = (millis % (1000 * 60 * 60)) / (1000 * 60);

        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else {
            return minutes + "m";
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1 && sender.hasPermission("hccore.admin")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }

        return completions;
    }
}
