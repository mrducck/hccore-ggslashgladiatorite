package com.mewb.managers;

import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class PlayerStateManager {

    private final HCCore plugin;
    private final Map<UUID, PlayerData> cache;
    private final Set<UUID> pendingSaves; // Track what needs saving

    public PlayerStateManager(HCCore plugin) {
        this.plugin = plugin;
        this.cache = new ConcurrentHashMap<>();
        this.pendingSaves = ConcurrentHashMap.newKeySet();
        startAutoSaveTask();
    }

    // async
    public CompletableFuture<PlayerData> loadPlayerAsync(UUID uuid, String username) {
        return plugin.getDatabaseManager().getPlayerDataAsync(uuid)
                .thenCompose(data -> {
                    if (data == null) {
                        return plugin.getDatabaseManager().createPlayerDataAsync(uuid, username)
                                .thenCompose(v -> plugin.getDatabaseManager().getPlayerDataAsync(uuid));
                    }
                    return CompletableFuture.completedFuture(data);
                })
                .thenApply(data -> {
                    cache.put(uuid, data);
                    return data;
                });
    }
    public PlayerData loadPlayer(UUID uuid, String username) {
        return loadPlayerAsync(uuid, username).join();
    }
    public PlayerData getPlayerData(UUID uuid) {
        return cache.get(uuid);
    }
    public void markDirty(UUID uuid) {
        if (cache.containsKey(uuid)) {
            pendingSaves.add(uuid);
        }
    }
    public CompletableFuture<Void> savePlayerAsync(UUID uuid) {
        PlayerData data = cache.get(uuid);
        if (data == null) {
            return CompletableFuture.completedFuture(null);
        }

        return plugin.getDatabaseManager().savePlayerDataAsync(data)
                .thenRun(() -> pendingSaves.remove(uuid));
    }

    // Tf is this for?
    // Its from the legacy codebase - MEWB
    public void savePlayer(UUID uuid) {
        savePlayerAsync(uuid).join();
    }

    public CompletableFuture<Void> unloadPlayerAsync(UUID uuid) {
        return savePlayerAsync(uuid).thenRun(() -> {
            cache.remove(uuid);
            pendingSaves.remove(uuid);
        });
    }

    public void unloadPlayer(UUID uuid) {
        unloadPlayerAsync(uuid).join();
    }
    public List<Player> getAlivePlayers() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(player -> {
                    PlayerData data = getPlayerData(player.getUniqueId());
                    return data != null && data.getState() == PlayerState.ALIVE;
                })
                .collect(Collectors.toList());
    }

    public List<Player> getSpectatingPlayers() {
        return Bukkit.getOnlinePlayers().stream()
                .filter(player -> {
                    PlayerData data = getPlayerData(player.getUniqueId());
                    return data != null && data.getState() == PlayerState.SPECTATING;
                })
                .collect(Collectors.toList());
    }

    public List<PlayerData> getDeathbannedPlayers() {
        return cache.values().stream()
                .filter(PlayerData::isDeathbanned)
                .collect(Collectors.toList());
    }

    public int getAliveCount() {
        return (int) Bukkit.getOnlinePlayers().stream()
                .map(Player::getUniqueId)
                .map(this::getPlayerData)
                .filter(Objects::nonNull)
                .filter(data -> data.getState() == PlayerState.ALIVE)
                .count();
    }

    public void setPlayerState(UUID uuid, PlayerState state) {
        PlayerData data = getPlayerData(uuid);
        if (data != null) {
            data.setState(state);
            markDirty(uuid);

            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                updateScoreboard(player);
            }
        }
    }

    public void updateScoreboard(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        PlayerData data = getPlayerData(player.getUniqueId());
        if (data == null) return;

        Scoreboard board = manager.getNewScoreboard();
        Objective obj = board.registerNewObjective("hccore", Criteria.DUMMY,
                MessageUtil.color("&c&lHARDCORE &7SMP"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);


        int week = plugin.getWeekManager().getCurrentWeek();
        long daysLeft = plugin.getWeekManager().getDaysUntilNextWeek();
        int aliveCount = getAliveCount(); // Use optimized count
        String stateDisplay = data.getState().getDisplay();


        setScore(obj, "&7", 7);
        setScore(obj, "&e⚡ &fWeek: &e" + week, 6);
        setScore(obj, "&e⏰ &fDays Left: &e" + daysLeft, 5);
        setScore(obj, "&7 ", 4);
        setScore(obj, "&a✓ &fAlive: &a" + aliveCount, 3);
        setScore(obj, "&7  ", 2);
        setScore(obj, "&fYou: " + stateDisplay, 1);

        player.setScoreboard(board);
    }
    private void setScore(Objective obj, String text, int score) {
        Score s = obj.getScore(MessageUtil.color(text));
        s.setScore(score);
    }
    public void updateAllScoreboards() {
        // Cache these values once for all players
        int week = plugin.getWeekManager().getCurrentWeek();
        long daysLeft = plugin.getWeekManager().getDaysUntilNextWeek();
        int aliveCount = getAliveCount();

        Bukkit.getOnlinePlayers().forEach(player -> {
            updateScoreboardCached(player, week, daysLeft, aliveCount);
        });
    }
    private void updateScoreboardCached(Player player, int week, long daysLeft, int aliveCount) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        PlayerData data = getPlayerData(player.getUniqueId());
        if (data == null) return;

        Scoreboard board = manager.getNewScoreboard();
        Objective obj = board.registerNewObjective("hccore", Criteria.DUMMY,
                MessageUtil.color("&c&lHARDCORE &7SMP"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        String stateDisplay = data.getState().getDisplay();

        setScore(obj, "&7", 7);
        setScore(obj, "&e⚡ &fWeek: &e" + week, 6);
        setScore(obj, "&e⏰ &fDays Left: &e" + daysLeft, 5);
        setScore(obj, "&7 ", 4);
        setScore(obj, "&a✓ &fAlive: &a" + aliveCount, 3);
        setScore(obj, "&7  ", 2);
        setScore(obj, "&fYou: " + stateDisplay, 1);

        player.setScoreboard(board);
    }
    public CompletableFuture<Void> saveAllDirtyAsync() {
        if (pendingSaves.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        Set<UUID> toSave = new HashSet<>(pendingSaves);

        CompletableFuture<?>[] futures = toSave.stream()
                .map(this::savePlayerAsync)
                .toArray(CompletableFuture[]::new);

        return CompletableFuture.allOf(futures)
                .thenRun(() -> {
                    plugin.getLogger().info("Saved " + toSave.size() + " player data records");
                });
    }

    // Save all cached data
    public CompletableFuture<Void> saveAllAsync() {
        CompletableFuture<?>[] futures = cache.keySet().stream()
                .map(this::savePlayerAsync)
                .toArray(CompletableFuture[]::new);

        return CompletableFuture.allOf(futures);
    }
    public void saveAll() {
        saveAllAsync().join();
    }
    private void startAutoSaveTask() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            saveAllDirtyAsync().exceptionally(ex -> {
                plugin.getLogger().severe("Error in auto-save: " + ex.getMessage());
                ex.printStackTrace();
                return null;
            });
        }, 6000L, 6000L); // Every 5 minutes
    }
    public int getCacheSize() {
        return cache.size();
    }
    public int getPendingSaveCount() {
        return pendingSaves.size();
    }
}