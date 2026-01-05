package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.managers.RespawnBeaconManager;
import com.mewb.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BeaconCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public BeaconCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission("hccore.admin")) {
            MessageUtil.send(sender, "{prefix}&cNo permission!");
            return true;
        }

        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "{prefix}&cOnly players can use this command!");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("spawn")) {
            RespawnBeaconManager.RespawnBeacon beacon =
                    plugin.getRespawnBeaconManager().createBeacon(player.getLocation());

            if (beacon != null) {
                MessageUtil.send(sender, "{prefix}&aRespawn beacon spawned!");
            } else {
                MessageUtil.send(sender, "{prefix}&cFailed to create beacon!");
            }

            return true;
        }

        if (args[0].equalsIgnoreCase("remove")) {
            if (args.length < 2) {
                MessageUtil.send(sender, "{prefix}&cUsage: /beacon remove <id>");
                return true;
            }

            try {
                int id = Integer.parseInt(args[1]);
                plugin.getRespawnBeaconManager().deactivateBeacon(id);
                MessageUtil.send(sender, "{prefix}&aBeacon removed!");
            } catch (NumberFormatException e) {
                MessageUtil.send(sender, "{prefix}&cInvalid beacon ID!");
            }
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("spawn");
            completions.add("remove");
        }

        return completions;
    }
}