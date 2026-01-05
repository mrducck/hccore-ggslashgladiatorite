package com.mewb.managers;

import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class GraceManager {

    private final HCCore plugin;
    private final Map<UUID, GracePeriod> gracePeriods;
    private BukkitTask checkTask;

    public GraceManager(HCCore plugin) {
        this.plugin = plugin;
        this.gracePeriods = new ConcurrentHashMap<>();
        startCheckTask();
    }
    public void startGrace(UUID uuid, int durationMinutes, String reason) {
        // Remove existing grace if present
        Optional.ofNullable(gracePeriods.get(uuid))
                .ifPresent(GracePeriod::cancel);

        long expiry = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(durationMinutes);
        GracePeriod grace = new GracePeriod(uuid, expiry, reason);
        gracePeriods.put(uuid, grace);
        plugin.getCombatLogManager().removeTag(uuid);
        Optional.ofNullable(Bukkit.getPlayer(uuid))
                .filter(Player::isOnline)
                .ifPresent(player -> {
                    String msg = plugin.getConfigManager().getMessage("grace.started")
                            .replace("{duration}", String.valueOf(durationMinutes))
                            .replace("{reason}", reason);
                    player.sendMessage(MessageUtil.format(msg));
                    player.playSound(player.getLocation(), "block.beacon.power_select", 1.0f, 1.5f);
                });
        grace.expiryTask = Bukkit.getScheduler().runTaskLater(plugin,
                () -> endGrace(uuid),
                durationMinutes * 60 * 20L);

        MessageUtil.log("&eGrace period started for " + getPlayerName(uuid) +
                " (" + durationMinutes + "m, reason: " + reason + ")");
    }
    public void endGrace(UUID uuid) {
        Optional.ofNullable(gracePeriods.remove(uuid))
                .ifPresent(grace -> {
                    grace.cancel();

                    Optional.ofNullable(Bukkit.getPlayer(uuid))
                            .filter(Player::isOnline)
                            .ifPresent(player -> {
                                String msg = plugin.getConfigManager().getMessage("grace.expired");
                                player.sendMessage(MessageUtil.format(msg));
                                player.playSound(player.getLocation(), "block.beacon.deactivate", 1.0f, 1.0f);
                            });

                    MessageUtil.log("&eGrace period ended for " + getPlayerName(uuid));
                });
    }
    public boolean hasGrace(UUID uuid) {
        GracePeriod grace = gracePeriods.get(uuid);
        if (grace == null) return false;
        if (grace.isExpired()) {
            endGrace(uuid);
            return false;
        }

        return true;
    }
    public Optional<GracePeriod> getGrace(UUID uuid) {
        return Optional.ofNullable(gracePeriods.get(uuid))
                .filter(g -> !g.isExpired());
    }
    public int getRemainingMinutes(UUID uuid) {
        return getGrace(uuid)
                .map(grace -> (int) TimeUnit.MILLISECONDS.toMinutes(
                        grace.expiry - System.currentTimeMillis()))
                .orElse(0);
    }
    public long getRemainingSeconds(UUID uuid) {
        return getGrace(uuid)
                .map(grace -> TimeUnit.MILLISECONDS.toSeconds(
                        grace.expiry - System.currentTimeMillis()))
                .orElse(0L);
    }
    private void startCheckTask() {
        checkTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();

            gracePeriods.entrySet().removeIf(entry -> {
                if (now >= entry.getValue().expiry) {
                    endGrace(entry.getKey());
                    return true;
                }
                return false;
            });
        }, 20L, 20L); // Check every second
    }
    public void shutdown() {
        Optional.ofNullable(checkTask).ifPresent(BukkitTask::cancel);
        gracePeriods.keySet().stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .filter(Player::isOnline)
                .forEach(player -> player.sendMessage(
                        MessageUtil.format("{prefix}&eGrace period preserved during restart")));
    }
    private String getPlayerName(UUID uuid) {
        return Optional.ofNullable(Bukkit.getPlayer(uuid))
                .map(Player::getName)
                .orElse(uuid.toString());
    }
    public int getActiveGraceCount() {
        return gracePeriods.size();
    }
    public static class GracePeriod {
        private final UUID player;
        private final long expiry;
        private final String reason;
        private BukkitTask expiryTask;

        public GracePeriod(UUID player, long expiry, String reason) {
            this.player = player;
            this.expiry = expiry;
            this.reason = reason;
        }

        public void cancel() {
            Optional.ofNullable(expiryTask).ifPresent(BukkitTask::cancel);
        }

        public UUID getPlayer() {
            return player;
        }

        public long getExpiry() {
            return expiry;
        }

        public String getReason() {
            return reason;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() >= expiry;
        }

        public long getRemainingMillis() {
            return Math.max(0, expiry - System.currentTimeMillis());
        }
    }
}