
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

public class WeekCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public WeekCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        if (args.length == 0) {
            int week = plugin.getWeekManager().getCurrentWeek();
            long daysLeft = plugin.getWeekManager().getDaysUntilNextWeek();

            MessageUtil.send(sender, "&e&lWeek: &f" + week);
            MessageUtil.send(sender, "&e&lDays until next: &f" + daysLeft);
            return true;
        }

        if (!sender.hasPermission("hccore.admin")) {
            MessageUtil.send(sender, "{prefix}&cNo permission!");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> {
                if (args.length < 2) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /week set <1-4>");
                    return true;
                }

                try {
                    int week = Integer.parseInt(args[1]);
                    plugin.getWeekManager().setWeek(week);

                    String msg = plugin.getConfigManager().getMessage("admin.week-set")
                            .replace("{week}", String.valueOf(week));
                    MessageUtil.send(sender, msg);
                } catch (NumberFormatException e) {
                    MessageUtil.send(sender, "{prefix}&cInvalid week number!");
                } catch (IllegalArgumentException e) {
                    MessageUtil.send(sender, "{prefix}&c" + e.getMessage());
                }
            }
            case "reset" -> {
                plugin.getWeekManager().resetWeekOverride();
                MessageUtil.send(sender, "{prefix}&aWeek reset to auto-progression");
            }
            case "newseason" -> {
                plugin.getWeekManager().resetServerTime();
                MessageUtil.send(sender, "{prefix}&aNew season started!");
            }
            default -> MessageUtil.send(sender, "{prefix}&cUsage: /week [set|reset|newseason]");
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1 && sender.hasPermission("hccore.admin")) {
            completions.add("set");
            completions.add("reset");
            completions.add("newseason");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            completions.add("1");
            completions.add("2");
            completions.add("3");
            completions.add("4");
        }

        return completions;
    }
}