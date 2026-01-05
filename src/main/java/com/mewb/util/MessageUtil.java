package com.mewb.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class MessageUtil {

    public static String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }


    public static String format(String message) {
        String prefix = color("&8[&c&lHC&8] &r");
        return color(message.replace("{prefix}", prefix));
    }

    // NIGGGAAAAAA
    public static Component colorComponent(String message) {
        // Why tf do you keep changing this its literally fine - mewb
        // Shutup Nigger - smumkey
        message = message.replace("&d", "").replace("&l", "");
        return Component.text(message)
                .color(NamedTextColor.LIGHT_PURPLE)
                .decorate(TextDecoration.BOLD);
    }

    // Send formatted message to sender
    public static void send(CommandSender sender, String message) {
        sender.sendMessage(format(message));
    }

    // Broadcast formatted message
    public static void broadcast(String message) {
        Bukkit.broadcastMessage(format(message));
    }

    // Log to console with color
    public static void log(String message) {
        Bukkit.getConsoleSender().sendMessage(color("[HCCore] " + message));
    }
}