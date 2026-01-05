package com.mewb.database;


import com.mewb.enums.DeathbanType;
import com.mewb.enums.PlayerState;
import org.bukkit.Location;
import org.bukkit.Bukkit;

import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private String username;
    private PlayerState state;
    private long deathTime;
    private long deathbanExpiry;
    private DeathbanType deathbanType;
    private long spectatorExpiry;
    private double deathX, deathY, deathZ;
    private String deathWorld;
    private int deaths;
    private int kills;
    private long lastSeen;

    public PlayerData(UUID uuid, String username, PlayerState state, long deathTime,
                      long deathbanExpiry, DeathbanType deathbanType, long spectatorExpiry,
                      double deathX, double deathY, double deathZ, String deathWorld,
                      int deaths, int kills, long lastSeen) {
        this.uuid = uuid;
        this.username = username;
        this.state = state;
        this.deathTime = deathTime;
        this.deathbanExpiry = deathbanExpiry;
        this.deathbanType = deathbanType;
        this.spectatorExpiry = spectatorExpiry;
        this.deathX = deathX;
        this.deathY = deathY;
        this.deathZ = deathZ;
        this.deathWorld = deathWorld;
        this.deaths = deaths;
        this.kills = kills;
        this.lastSeen = lastSeen;
    }

    // Check if player is deathbanned
    public boolean isDeathbanned() {
        return state == PlayerState.DEATHBANNED && System.currentTimeMillis() < deathbanExpiry;
    }

    // Check if player is spectating
    public boolean isSpectating() {
        return state == PlayerState.SPECTATING && System.currentTimeMillis() < spectatorExpiry;
    }

    // Get death location
    public Location getDeathLocation() {
        if (deathWorld == null) return null;
        return new Location(Bukkit.getWorld(deathWorld), deathX, deathY, deathZ);
    }

    // Set death location
    public void setDeathLocation(Location location) {
        this.deathX = location.getX();
        this.deathY = location.getY();
        this.deathZ = location.getZ();
        this.deathWorld = location.getWorld().getName();
    }

    // Getters and Setters
    public UUID getUuid() {
        return uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public PlayerState getState() {
        return state;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }

    public long getDeathTime() {
        return deathTime;
    }

    public void setDeathTime(long deathTime) {
        this.deathTime = deathTime;
    }

    public long getDeathbanExpiry() {
        return deathbanExpiry;
    }

    public void setDeathbanExpiry(long deathbanExpiry) {
        this.deathbanExpiry = deathbanExpiry;
    }

    public DeathbanType getDeathbanType() {
        return deathbanType;
    }

    public void setDeathbanType(DeathbanType deathbanType) {
        this.deathbanType = deathbanType;
    }

    public long getSpectatorExpiry() {
        return spectatorExpiry;
    }

    public void setSpectatorExpiry(long spectatorExpiry) {
        this.spectatorExpiry = spectatorExpiry;
    }

    public double getDeathX() {
        return deathX;
    }

    public double getDeathY() {
        return deathY;
    }

    public double getDeathZ() {
        return deathZ;
    }

    public String getDeathWorld() {
        return deathWorld;
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public void incrementDeaths() {
        this.deaths++;
    }

    public int getKills() {
        return kills;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public void incrementKills() {
        this.kills++;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(long lastSeen) {
        this.lastSeen = lastSeen;
    }
}