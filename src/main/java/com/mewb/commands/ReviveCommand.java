package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ReviveCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public ReviveCommand(HCCore plugin) {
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
            MessageUtil.send(sender, "{prefix}&cUsage: /revive <player>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            MessageUtil.send(sender, "{prefix}&cPlayer not found!");
            return true;
        }

        PlayerData data = plugin.getPlayerStateManager().getPlayerData(target.getUniqueId());
        if (data == null) {
            MessageUtil.send(sender, "{prefix}&cPlayer data not found!");
            return true;
        }

        // Revive player
        data.setState(PlayerState.ALIVE);
        data.setDeathbanExpiry(0);
        data.setSpectatorExpiry(0);
        plugin.getPlayerStateManager().savePlayer(target.getUniqueId());

        // Set survival mode
        target.setGameMode(GameMode.SURVIVAL);

        // Messages
        String reviverMsg = plugin.getConfigManager().getMessage("admin.player-revived")
                .replace("{player}", target.getName());
        MessageUtil.send(sender, reviverMsg);

        String broadcastMsg = plugin.getConfigManager().getMessage("beacon.revived")
                .replace("{player}", target.getName())
                .replace("{reviver}", sender.getName());
        MessageUtil.broadcast(broadcastMsg);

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