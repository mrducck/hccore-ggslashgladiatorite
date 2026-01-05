package com.mewb.commands;

import com.mewb.HCCore;
import com.mewb.enums.DimensionType;
import com.mewb.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DimensionCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public DimensionCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission("hccore.admin")) {
            MessageUtil.send(sender, "{prefix}&cNo permission!");
            return true;
        }

        if (args.length < 2) {
            MessageUtil.send(sender, "{prefix}&cUsage: /dimension <enable|disable> <overworld|nether|end>");
            return true;
        }

        boolean enable = args[0].equalsIgnoreCase("enable");
        String dimName = args[1].toUpperCase();

        try {
            DimensionType dimension = DimensionType.valueOf(dimName);
            plugin.getDimensionManager().setDimensionEnabled(dimension, enable);

            String msg = enable ?
                    plugin.getConfigManager().getMessage("admin.dimension-enabled") :
                    plugin.getConfigManager().getMessage("admin.dimension-disabled");

            msg = msg.replace("{dimension}", plugin.getDimensionManager().getDimensionName(dimension));
            MessageUtil.send(sender, msg);

            if (enable) {
                String broadcastMsg = plugin.getConfigManager().getMessage("dimension.unlocked")
                        .replace("{dimension}", plugin.getDimensionManager().getDimensionName(dimension));
                MessageUtil.broadcast(broadcastMsg);
            }

        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "{prefix}&cInvalid dimension! Use: overworld, nether, or end");
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("enable");
            completions.add("disable");
        } else if (args.length == 2) {
            completions.add("overworld");
            completions.add("nether");
            completions.add("end");
        }

        return completions;
    }
}