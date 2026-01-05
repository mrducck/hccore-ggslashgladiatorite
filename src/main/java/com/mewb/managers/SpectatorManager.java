package com.mewb.managers;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.mewb.util.MessageUtil;
import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.DeathbanType;
import com.mewb.enums.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SpectatorManager {

    private final HCCore plugin;

    public SpectatorManager(HCCore plugin) {
        this.plugin = plugin;
    }

    public void startSpectator(Player player, DeathbanType deathbanType) {
        UUID uuid = player.getUniqueId();
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(uuid);

        if (data == null) return;
        player.setGameMode(GameMode.SPECTATOR);
        int durationMinutes = plugin.getConfigManager().getSpectatorDurationMinutes();
        long spectatorExpiry = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(durationMinutes);

        data.setState(PlayerState.SPECTATING);
        data.setSpectatorExpiry(spectatorExpiry);
        data.setDeathLocation(player.getLocation());

        long deathbanDuration = getDeathbanDuration(deathbanType);
        data.setDeathbanExpiry(spectatorExpiry + deathbanDuration);
        data.setDeathbanType(deathbanType);

        plugin.getPlayerStateManager().savePlayer(uuid);

        String startMsg = plugin.getConfigManager().getMessage("spectator.start");
        player.sendMessage(MessageUtil.format(startMsg));

        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION,
                Integer.MAX_VALUE, 0, false, false));
    }

    public boolean canMoveToLocation(Player player, Location to) {
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(player.getUniqueId());

        if (data == null || !data.isSpectating()) {
            return true;
        }

        Location deathLoc = data.getDeathLocation();
        if (deathLoc == null) {
            return true;
        }

        if (!to.getWorld().equals(deathLoc.getWorld())) {
            return false;
        }

        int radius = plugin.getConfigManager().getSpectatorRadius();
        double distance = to.distance(deathLoc);

        return distance <= radius;
    }

    public void checkTimeouts() {
        long now = System.currentTimeMillis();

        for (Player player : plugin.getPlayerStateManager().getSpectatingPlayers()) {
            PlayerData data = plugin.getPlayerStateManager().getPlayerData(player.getUniqueId());

            if (data != null && now >= data.getSpectatorExpiry()) {
                endSpectator(player);
            }
        }
    }

    public void endSpectator(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(uuid);

        if (data == null) return;

        data.setState(PlayerState.DEATHBANNED);
        plugin.getPlayerStateManager().savePlayer(uuid);

        String timeoutMsg = plugin.getConfigManager().getMessage("spectator.timeout");
        player.sendMessage(MessageUtil.format(timeoutMsg));

        transferToHub(player);
    }

    public void transferToHub(Player player) {
        String hubServer = plugin.getConfigManager().getHubServerName();

        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Connect");
        out.writeUTF(hubServer);

        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
    }

    private long getDeathbanDuration(DeathbanType type) {
        if (type == DeathbanType.COMBAT_LOG) {
            int penaltyDays = plugin.getConfigManager().getCombatLogPenaltyDays();
            return TimeUnit.DAYS.toMillis(penaltyDays);
        }
        return TimeUnit.DAYS.toMillis(365);
    }

    public void shutdown() {
        for (Player player : plugin.getPlayerStateManager().getSpectatingPlayers()) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
    }
}