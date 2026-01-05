package com.mewb.commands;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DisableCommand implements CommandExecutor, TabCompleter {

    private final HCCore plugin;

    public DisableCommand(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        // Check permissions
        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            if (!sender.hasPermission("hccore.mod") && !sender.hasPermission("hccore.admin")) {
                MessageUtil.send(sender, "{prefix}&cNo permission!");
                return true;
            }
        } else {
            if (!sender.hasPermission("hccore.admin")) {
                MessageUtil.send(sender, "{prefix}&cNo permission!");
                return true;
            }
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "block" -> {
                if (args.length < 2) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /disable block <material> [duration]");
                    return true;
                }

                handleBlockDisable(sender, args);
            }
            case "item" -> {
                if (args.length < 2) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /disable item <material> [duration]");
                    return true;
                }

                handleItemDisable(sender, args);
            }
            case "list" -> {
                showDisabledList(sender);
            }
            case "remove" -> {
                if (args.length < 3) {
                    MessageUtil.send(sender, "{prefix}&cUsage: /disable remove <block|item> <material>");
                    return true;
                }

                handleRemove(sender, args);
            }
            default -> {
                sendHelp(sender);
            }
        }

        return true;
    }

    private void handleBlockDisable(CommandSender sender, String[] args) {
        try {
            Material material = Material.valueOf(args[1].toUpperCase());

            if (!material.isBlock()) {
                MessageUtil.send(sender, "{prefix}&c" + args[1] + " is not a block!");
                return;
            }

            // Check for duration
            if (args.length >= 3) {
                long duration = parseDuration(args[2]);
                if (duration > 0) {
                    plugin.getDisableManager().disableTemporarily(material, duration, true);
                    MessageUtil.send(sender, "{prefix}&aBlock &e" + material.name() +
                            " &adisabled for &e" + formatDuration(duration));
                } else {
                    MessageUtil.send(sender, "{prefix}&cInvalid duration format! Use: 10m, 1h, 2d");
                    return;
                }
            } else {
                plugin.getDisableManager().disableBlock(material);
                MessageUtil.send(sender, "{prefix}&aBlock &e" + material.name() + " &adisabled globally");
            }

        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "{prefix}&cInvalid material: " + args[1]);
        }
    }

    private void handleItemDisable(CommandSender sender, String[] args) {
        try {
            Material material = Material.valueOf(args[1].toUpperCase());

            if (!material.isItem()) {
                MessageUtil.send(sender, "{prefix}&c" + args[1] + " is not an item!");
                return;
            }

            // Check for duration
            if (args.length >= 3) {
                long duration = parseDuration(args[2]);
                if (duration > 0) {
                    plugin.getDisableManager().disableTemporarily(material, duration, false);
                    MessageUtil.send(sender, "{prefix}&aItem &e" + material.name() +
                            " &adisabled for &e" + formatDuration(duration));
                } else {
                    MessageUtil.send(sender, "{prefix}&cInvalid duration format! Use: 10m, 1h, 2d");
                    return;
                }
            } else {
                plugin.getDisableManager().disableItem(material);
                MessageUtil.send(sender, "{prefix}&aItem &e" + material.name() + " &adisabled globally");
            }

        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "{prefix}&cInvalid material: " + args[1]);
        }
    }

    private void handleRemove(CommandSender sender, String[] args) {
        String type = args[1].toLowerCase();

        try {
            Material material = Material.valueOf(args[2].toUpperCase());

            if (type.equals("block")) {
                plugin.getDisableManager().enableBlock(material);
                MessageUtil.send(sender, "{prefix}&aBlock &e" + material.name() + " &aenabled");
            } else if (type.equals("item")) {
                plugin.getDisableManager().enableItem(material);
                MessageUtil.send(sender, "{prefix}&aItem &e" + material.name() + " &aenabled");
            } else {
                MessageUtil.send(sender, "{prefix}&cUse 'block' or 'item'");
            }

        } catch (IllegalArgumentException e) {
            MessageUtil.send(sender, "{prefix}&cInvalid material: " + args[2]);
        }
    }

    private void showDisabledList(CommandSender sender) {
        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Disabled Materials ━━━━━━━━━━");

        // Disabled Blocks
        var blocks = plugin.getDisableManager().getDisabledBlocks();
        if (!blocks.isEmpty()) {
            MessageUtil.send(sender, "&c&lBlocks:");
            for (Material block : blocks) {
                MessageUtil.send(sender, "  &7- &e" + block.name().toLowerCase());
            }
        } else {
            MessageUtil.send(sender, "&c&lBlocks: &7None");
        }

        MessageUtil.send(sender, "");

        // Disabled Items
        var items = plugin.getDisableManager().getDisabledItems();
        if (!items.isEmpty()) {
            MessageUtil.send(sender, "&c&lItems:");
            for (Material item : items) {
                MessageUtil.send(sender, "  &7- &e" + item.name().toLowerCase());
            }
        } else {
            MessageUtil.send(sender, "&c&lItems: &7None");
        }

        MessageUtil.send(sender, "&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&e&l━━━━━━━━━━ Disable Command Help ━━━━━━━━━━");
        MessageUtil.send(sender, "&e/disable block <material> [duration] &7- Disable a block");
        MessageUtil.send(sender, "&e/disable item <material> [duration] &7- Disable an item");
        MessageUtil.send(sender, "&e/disable list &7- List all disabled materials");
        MessageUtil.send(sender, "&e/disable remove <block|item> <material> &7- Re-enable");
        MessageUtil.send(sender, "");
        MessageUtil.send(sender, "&7Duration examples: 10m, 1h, 2d (minutes, hours, days)");
        MessageUtil.send(sender, "&7Examples:");
        MessageUtil.send(sender, "&e  /disable item elytra");
        MessageUtil.send(sender, "&e  /disable block end_crystal 30m");
        MessageUtil.send(sender, "&e  /disable remove item elytra");
    }

    // Parse duration string (10m, 1h, 2d)
    private long parseDuration(String duration) {
        try {
            char unit = duration.charAt(duration.length() - 1);
            int amount = Integer.parseInt(duration.substring(0, duration.length() - 1));

            return switch (Character.toLowerCase(unit)) {
                case 'm' -> TimeUnit.MINUTES.toMillis(amount);
                case 'h' -> TimeUnit.HOURS.toMillis(amount);
                case 'd' -> TimeUnit.DAYS.toMillis(amount);
                default -> -1;
            };
        } catch (Exception e) {
            return -1;
        }
    }

    // Format duration for display
    private String formatDuration(long millis) {
        long days = TimeUnit.MILLISECONDS.toDays(millis);
        long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;

        if (days > 0) {
            return days + "d " + hours + "h";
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

        if (args.length == 1) {
            completions.addAll(Arrays.asList("block", "item", "list", "remove"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("block") || args[0].equalsIgnoreCase("item")) {
                // Add common materials
                completions.addAll(Arrays.asList(
                        "end_crystal", "elytra", "totem_of_undying", "respawn_anchor",
                        "tnt", "ender_pearl", "chorus_fruit"
                ));
            } else if (args[0].equalsIgnoreCase("remove")) {
                completions.addAll(Arrays.asList("block", "item"));
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("block") || args[0].equalsIgnoreCase("item")) {
                // Duration suggestions
                completions.addAll(Arrays.asList("10m", "30m", "1h", "6h", "1d"));
            } else if (args[0].equalsIgnoreCase("remove")) {
                // Show currently disabled materials
                if (args[1].equalsIgnoreCase("block")) {
                    for (Material mat : plugin.getDisableManager().getDisabledBlocks()) {
                        completions.add(mat.name().toLowerCase());
                    }
                } else if (args[1].equalsIgnoreCase("item")) {
                    for (Material mat : plugin.getDisableManager().getDisabledItems()) {
                        completions.add(mat.name().toLowerCase());
                    }
                }
            }
        }

        return completions;
    }
}