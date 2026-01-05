package com.mewb.placeholders;


import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class HCCorePlaceholders extends PlaceholderExpansion {

    private final HCCore plugin;

    public HCCorePlaceholders(HCCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "hccore";
    }
    @Override
    public @NotNull String getAuthor() {
        return plugin.getDescription().getAuthors().toString();
    }
    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }
    @Override
    public boolean persist() {
        return true; // Don't unregister on reload
    }

    @Override
    public String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (offlinePlayer == null || !offlinePlayer.isOnline()) {
            return "";
        }

        Player player = offlinePlayer.getPlayer();
        if (player == null) {
            return "";
        }

        PlayerData data = plugin.getPlayerStateManager().getPlayerData(player.getUniqueId());
        if (params.equalsIgnoreCase("grace_status")) {
            if (plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                return plugin.getConfig().getString("placeholders.grace-prefix", ":grace_icon:");
            } else {
                return plugin.getConfig().getString("placeholders.no-grace-prefix", "");
            }
        }
        if (params.equalsIgnoreCase("has_grace")) {
            return String.valueOf(plugin.getGraceManager().hasGrace(player.getUniqueId()));
        }
        if (params.equalsIgnoreCase("grace_minutes")) {
            if (plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                return String.valueOf(plugin.getGraceManager().getRemainingMinutes(player.getUniqueId()));
            }
            return "0";
        }
        if (params.equalsIgnoreCase("grace_seconds")) {
            if (plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                return String.valueOf(plugin.getGraceManager().getRemainingSeconds(player.getUniqueId()));
            }
            return "0";
        }
        if (params.equalsIgnoreCase("grace_time")) {
            if (plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                long seconds = plugin.getGraceManager().getRemainingSeconds(player.getUniqueId());
                long minutes = seconds / 60;
                long secs = seconds % 60;
                return minutes + "m " + secs + "s";
            }
            return "";
        }
        if (params.equalsIgnoreCase("grace_reason")) {
            if (plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                var grace = plugin.getGraceManager().getGrace(player.getUniqueId());
            }
            return "";
        }

        // Player state
        if (params.equalsIgnoreCase("state")) {
            if (data != null) {
                return data.getState().name();
            }
            return PlayerState.ALIVE.name();
        }
        if (params.equalsIgnoreCase("state_display")) {
            if (data != null) {
                return data.getState().getDisplay();
            }
            return PlayerState.ALIVE.getDisplay();
        }
        if (params.equalsIgnoreCase("state_icon")) {
            if (data != null) {
                return data.getState().getIcon();
            }
            return PlayerState.ALIVE.getIcon();
        }
        if (params.equalsIgnoreCase("kills")) {
            if (data != null) {
                return String.valueOf(data.getKills());
            }
            return "0";
        }
        if (params.equalsIgnoreCase("deaths")) {
            if (data != null) {
                return String.valueOf(data.getDeaths());
            }
            return "0";
        }
        if (params.equalsIgnoreCase("kd")) {
            if (data != null) {
                double kd = data.getDeaths() > 0 ?
                        (double) data.getKills() / data.getDeaths() : data.getKills();
                return String.format("%.2f", kd);
            }
            return "0.00";
        }
        if (params.equalsIgnoreCase("week")) {
            return String.valueOf(plugin.getWeekManager().getCurrentWeek());
        }
        if (params.equalsIgnoreCase("days_remaining")) {
            return String.valueOf(plugin.getWeekManager().getDaysUntilNextWeek());
        }
        if (params.equalsIgnoreCase("alive_count")) {
            return String.valueOf(plugin.getPlayerStateManager().getAlivePlayers().size());
        }
        if (params.equalsIgnoreCase("in_combat")) {
            return String.valueOf(plugin.getCombatLogManager().isInCombat(player.getUniqueId()));
        }
        if (params.equalsIgnoreCase("combat_status")) {
            if (plugin.getCombatLogManager().isInCombat(player.getUniqueId())) {
                return plugin.getConfig().getString("placeholders.combat-prefix", ":combat_icon:");
            } else {
                return plugin.getConfig().getString("placeholders.no-combat-prefix", "");
            }
        }
        if (params.equalsIgnoreCase("combat_seconds")) {
            if (plugin.getCombatLogManager().isInCombat(player.getUniqueId())) {
                return String.valueOf(plugin.getCombatLogManager().getSecondsRemaining(player.getUniqueId()));
            }
            return "0";
        }

        return null;
    }
}