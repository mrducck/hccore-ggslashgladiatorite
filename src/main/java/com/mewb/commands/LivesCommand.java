package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.database.PlayerData;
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
import java.util.List;

public class LivesCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public LivesCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        Player target;

        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                MessageUtil.send(sender, "{prefix}&cUsage: /lives <player>");
                return true;
            }
            target = (Player) sender;
        } else {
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

        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Player Stats ━━━━━━━━━━");
        MessageUtil.send(sender, "&fPlayer: &e" + target.getName());
        MessageUtil.send(sender, "&fState: " + data.getState().getDisplay());
        MessageUtil.send(sender, "&fKills: &a" + data.getKills());
        MessageUtil.send(sender, "&fDeaths: &c" + data.getDeaths());

        double kd = data.getDeaths() > 0 ?
                (double) data.getKills() / data.getDeaths() : data.getKills();
        MessageUtil.send(sender, "&fK/D Ratio: &e" + String.format("%.2f", kd));
        MessageUtil.send(sender, "&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                completions.add(player.getName());
            }
        }

        return completions;
    }
}