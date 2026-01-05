package com.mewb.config;


import com.mewb.HCCore;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final HCCore plugin;
    private FileConfiguration config;

    public ConfigManager(HCCore plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    // Week System
    public boolean isAutoWeekProgression() {
        return config.getBoolean("week-system.auto-progression", true);
    }

    public long getWeekDurationDays() {
        return config.getLong("week-system.duration-days", 7);
    }

    public long getServerStartTime() {
        return config.getLong("week-system.server-start-time", System.currentTimeMillis());
    }

    public void setServerStartTime(long time) {
        config.set("week-system.server-start-time", time);
        plugin.saveConfig();
    }

    public int getCurrentWeekOverride() {
        return config.getInt("week-system.week-override", -1);
    }

    public void setWeekOverride(int week) {
        config.set("week-system.week-override", week);
        plugin.saveConfig();
    }

    // Dimensions
    public boolean isDimensionEnabled(String dimension) {
        return config.getBoolean("dimensions." + dimension + ".enabled", false);
    }

    public void setDimensionEnabled(String dimension, boolean enabled) {
        config.set("dimensions." + dimension + ".enabled", enabled);
        plugin.saveConfig();
    }

    // Spectator Settings
    public int getSpectatorDurationMinutes() {
        return config.getInt("spectator.duration-minutes", 10);
    }

    public int getSpectatorRadius() {
        return config.getInt("spectator.movement-radius", 200);
    }

    // Combat Settings
    public int getCombatTagDuration() {
        return config.getInt("combat.tag-duration-seconds", 30);
    }

    public int getCombatLogPenaltyDays() {
        return config.getInt("combat.combat-log-penalty-days", 7);
    }

    public boolean isInstantKillOnCombatLog() {
        return config.getBoolean("combat.instant-kill", true);
    }

    // Grace Period Settings
    public int getBeaconWinnerGraceDuration() {
        return config.getInt("grace.beacon-winner-grace", 10);
    }

    public int getNewPlayerGraceDuration() {
        return config.getInt("grace.new-player-grace", 0);
    }

    public boolean doesGracePersistOffline() {
        return config.getBoolean("grace.persist-offline", true);
    }

    // Respawn Beacon Settings
    public int getBeaconCaptureTime() {
        return config.getInt("respawn-beacon.capture-time-seconds", 600);
    }

    public int getBeaconCaptureRadius() {
        return config.getInt("respawn-beacon.capture-radius", 10);
    }

    public int getBeaconContestedRadius() {
        return config.getInt("respawn-beacon.contested-radius", 50);
    }

    public boolean isBeaconFireworksEnabled() {
        return config.getBoolean("respawn-beacon.fireworks-enabled", true);
    }

    public int getBeaconVictoryFireworks() {
        return config.getInt("respawn-beacon.victory-fireworks", 10);
    }

    // Hub Transfer
    public String getHubServerName() {
        return config.getString("hub.server-name", "hub");
    }

    // Messages
    public String getMessage(String path) {
        return config.getString("messages." + path, "&cMessage not found: " + path);
    }

    public FileConfiguration getConfig() {
        return config;
    }
}