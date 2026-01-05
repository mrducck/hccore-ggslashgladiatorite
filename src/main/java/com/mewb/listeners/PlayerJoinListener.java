package com.mewb.listeners;


import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import com.mewb.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final HCCore plugin;

    public PlayerJoinListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Load player data
        PlayerData data = plugin.getPlayerStateManager().loadPlayer(
                player.getUniqueId(),
                player.getName()
        );

        // Check if deathbanned
        if (data.isDeathbanned()) {
            // Kick player with deathban message
            long remaining = data.getDeathbanExpiry() - System.currentTimeMillis();
            String time = formatTime(remaining);

            String kickMsg = plugin.getConfigManager().getMessage("deathban.kicked")
                    .replace("{time}", time);

            player.kickPlayer(MessageUtil.color(kickMsg));
            return;
        }

        // If was deathbanned but time expired, revive them
        if (data.getState() == PlayerState.DEATHBANNED && !data.isDeathbanned()) {
            data.setState(PlayerState.ALIVE);
            plugin.getPlayerStateManager().savePlayer(player.getUniqueId());
        }

        // Add boss bars
        plugin.getRespawnBeaconManager().activeBeacons.values().forEach(beacon -> {
            if (beacon.getBossBar() != null) {
                beacon.getBossBar().addPlayer(player);
            }
        });

        // Update scoreboard
        plugin.getPlayerStateManager().updateScoreboard(player);
    }

    private String formatTime(long millis) {
        long days = millis / (1000 * 60 * 60 * 24);
        long hours = (millis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);

        if (days > 0) {
            return days + " days, " + hours + " hours";
        } else {
            return hours + " hours";
        }
    }
}