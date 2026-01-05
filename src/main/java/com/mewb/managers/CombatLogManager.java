package com.mewb.managers;

import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatLogManager {

    private final HCCore plugin;
    private final Map<UUID, CombatTag> combatTags;

    public CombatLogManager(HCCore plugin) {
        this.plugin = plugin;
        this.combatTags = new ConcurrentHashMap<>();
    }

    public void tagPlayer(Player player, Player attacker) {
        UUID uuid = player.getUniqueId();

        if (plugin.getGraceManager().hasGrace(uuid)) {
            return;
        }

        if (attacker != null && plugin.getGraceManager().hasGrace(attacker.getUniqueId())) {
            return;
        }
        Optional.ofNullable(combatTags.get(uuid))
                .ifPresent(CombatTag::cancel);
        int duration = plugin.getConfigManager().getCombatTagDuration();
        CombatTag tag = new CombatTag(player, attacker, duration);
        combatTags.put(uuid, tag);
        String message = plugin.getConfigManager().getMessage("combat.tagged");
        player.sendMessage(MessageUtil.format(message));
        tag.task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            removeTag(uuid);
            Optional.ofNullable(Bukkit.getPlayer(uuid))
                    .filter(Player::isOnline)
                    .ifPresent(p -> {
                        String expiredMsg = plugin.getConfigManager().getMessage("combat.tag-expired");
                        p.sendMessage(MessageUtil.format(expiredMsg));
                    });
        }, duration * 20L);
    }
    public boolean isInCombat(UUID uuid) {
        return combatTags.containsKey(uuid);
    }
    public Optional<CombatTag> getCombatTag(UUID uuid) {
        return Optional.ofNullable(combatTags.get(uuid));
    }
    public void removeTag(UUID uuid) {
        Optional.ofNullable(combatTags.remove(uuid))
                .ifPresent(CombatTag::cancel);
    }

    public int getSecondsRemaining(UUID uuid) {
        return getCombatTag(uuid)
                .map(tag -> {
                    long elapsed = System.currentTimeMillis() - tag.startTime;
                    int remaining = tag.duration - (int) (elapsed / 1000);
                    return Math.max(0, remaining);
                })
                .orElse(0);
    }

    public int getActiveCombatCount() {
        return combatTags.size();
    }

    public void clearAll() {
        combatTags.values().forEach(CombatTag::cancel);
        combatTags.clear();
    }

    public static class CombatTag {
        private final UUID player;
        private final UUID attacker;
        private final long startTime;
        private final int duration;
        private BukkitTask task;

        public CombatTag(Player player, Player attacker, int duration) {
            this.player = player.getUniqueId();
            this.attacker = attacker != null ? attacker.getUniqueId() : null;
            this.startTime = System.currentTimeMillis();
            this.duration = duration;
        }

        public void cancel() {
            Optional.ofNullable(task).ifPresent(BukkitTask::cancel);
        }

        public UUID getPlayer() {
            return player;
        }

        public Optional<UUID> getAttacker() {
            return Optional.ofNullable(attacker);
        }

        public long getStartTime() {
            return startTime;
        }

        public int getDuration() {
            return duration;
        }

        public int getElapsedSeconds() {
            return (int) ((System.currentTimeMillis() - startTime) / 1000);
        }

        public int getRemainingSeconds() {
            return Math.max(0, duration - getElapsedSeconds());
        }

        public boolean isExpired() {
            return getElapsedSeconds() >= duration;
        }
    }
}