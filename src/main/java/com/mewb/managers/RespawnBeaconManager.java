package com.mewb.managers;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RespawnBeaconManager {

    private final HCCore plugin;
    public final Map<Integer, RespawnBeacon> activeBeacons;

    public RespawnBeaconManager(HCCore plugin) {
        this.plugin = plugin;
        this.activeBeacons = new ConcurrentHashMap<>();
    }
    public RespawnBeacon createBeacon(Location location) {
        int beaconId = plugin.getDatabaseManager().createBeacon(location);

        if (beaconId == -1) {
            return null;
        }

        RespawnBeacon beacon = new RespawnBeacon(beaconId, location);
        activeBeacons.put(beaconId, beacon);
        spawnBeaconStructure(location);
        beacon.bossBar = Bukkit.createBossBar(
                MessageUtil.color("&d&l⚡ RESPAWN BEACON ACTIVE ⚡"),
                BarColor.PURPLE,
                BarStyle.SOLID
        );

        for (Player player : Bukkit.getOnlinePlayers()) {
            beacon.bossBar.addPlayer(player);
        }
        String msg = plugin.getConfigManager().getMessage("beacon.spawned")
                .replace("{x}", String.valueOf(location.getBlockX()))
                .replace("{y}", String.valueOf(location.getBlockY()))
                .replace("{z}", String.valueOf(location.getBlockZ()));
        MessageUtil.broadcast(msg);

        return beacon;
    }

    // idk it just works
    // Shut up nigger :D
    private void spawnBeaconStructure(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world.getBlockAt(x + dx, y - 1, z + dz).setType(Material.IRON_BLOCK);
            }
        }
        world.getBlockAt(x, y, z).setType(Material.BEACON);
        world.getBlockAt(x + 2, y, z).setType(Material.SEA_LANTERN);
        world.getBlockAt(x - 2, y, z).setType(Material.SEA_LANTERN);
        world.getBlockAt(x, y, z + 2).setType(Material.SEA_LANTERN);
        world.getBlockAt(x, y, z - 2).setType(Material.SEA_LANTERN);
    }
    public void checkCaptures() {
        for (RespawnBeacon beacon : activeBeacons.values()) {
            checkBeaconCapture(beacon);
        }
    }
    private void checkBeaconCapture(RespawnBeacon beacon) {
        int captureRadius = plugin.getConfigManager().getBeaconCaptureRadius();
        int contestedRadius = plugin.getConfigManager().getBeaconContestedRadius();
        List<Player> capturers = getPlayersInRadius(beacon.location, captureRadius);
        List<Player> contesters = getPlayersInRadius(beacon.location, contestedRadius);
        contesters.removeAll(capturers);

        // Check if contested
        if (!contesters.isEmpty() && !capturers.isEmpty()) {
            if (beacon.capturer != null) {
                beacon.capturer = null;
                beacon.captureStart = 0;

                String msg = plugin.getConfigManager().getMessage("beacon.contested");
                MessageUtil.broadcast(msg);

                beacon.bossBar.setColor(BarColor.RED);
                beacon.bossBar.setTitle(MessageUtil.color("&c&l⚔ BEACON CONTESTED ⚔"));
            }
            return;
        }
        if (capturers.isEmpty()) {
            if (beacon.capturer != null) {
                beacon.capturer = null;
                beacon.captureStart = 0;
                beacon.bossBar.setProgress(0);
                beacon.bossBar.setColor(BarColor.PURPLE);
                beacon.bossBar.setTitle(MessageUtil.color("&d&l⚡ RESPAWN BEACON ACTIVE ⚡"));
            }
            return;
        }
        Player capturer = capturers.get(0);
        if (beacon.capturer == null || !beacon.capturer.equals(capturer.getUniqueId())) {
            beacon.capturer = capturer.getUniqueId();
            beacon.captureStart = System.currentTimeMillis();

            beacon.bossBar.setColor(BarColor.GREEN);
        }
        long elapsed = System.currentTimeMillis() - beacon.captureStart;
        int captureTime = plugin.getConfigManager().getBeaconCaptureTime() * 1000;
        double progress = Math.min(1.0, (double) elapsed / captureTime);

        beacon.bossBar.setProgress(progress);
        beacon.bossBar.setTitle(MessageUtil.color(
                "&a&l⚡ " + capturer.getName() + " CAPTURING... " + (int)(progress * 100) + "% ⚡"
        ));
        if (plugin.getConfigManager().isBeaconFireworksEnabled() && elapsed % 2000 < 50) {
            spawnFirework(beacon.location);
        }

        // Check if captured
        if (progress >= 1.0) {
            onBeaconCaptured(beacon, capturer);
        }
    }
    private void onBeaconCaptured(RespawnBeacon beacon, Player capturer) {
        String msg = plugin.getConfigManager().getMessage("beacon.captured")
                .replace("{player}", capturer.getName());
        MessageUtil.broadcast(msg);

        plugin.getGraceManager().startGrace(capturer.getUniqueId(), 10, "Respawn Beacon Winner");
        if (plugin.getConfigManager().isBeaconFireworksEnabled()) {
            for (int i = 0; i < 20; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    for (int j = 0; j < 5; j++) {
                        spawnFirework(beacon.location);
                    }
                }, i * 5L);
            }
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
        openRevivalGUI(capturer, beacon);
    }
    private void openRevivalGUI(Player capturer, RespawnBeacon beacon) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            new com.mewb.gui.RevivalGUI(plugin, capturer, beacon).open();
        });
    }

    // Get alive players in radius
    private List<Player> getPlayersInRadius(Location center, double radius) {
        List<Player> players = new ArrayList<>();

        for (Player player : plugin.getPlayerStateManager().getAlivePlayers()) {
            if (player.getWorld().equals(center.getWorld())) {
                if (player.getLocation().distance(center) <= radius) {
                    players.add(player);
                }
            }
        }

        return players;
    }

    // Spawn decorative firework
    private void spawnFirework(Location location) {
        Firework firework = (Firework) location.getWorld().spawnEntity(
                location.clone().add(
                        (Math.random() - 0.5) * 10,
                        Math.random() * 10,
                        (Math.random() - 0.5) * 10
                ),
                EntityType.FIREWORK_ROCKET
        );

        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(1);

        FireworkEffect effect = FireworkEffect.builder()
                .withColor(Color.PURPLE, Color.FUCHSIA, Color.WHITE)
                .withFade(Color.PURPLE)
                .with(FireworkEffect.Type.BALL_LARGE)
                .withTrail()
                .withFlicker()
                .build();

        meta.addEffect(effect);
        firework.setFireworkMeta(meta);
    }

    // Deactivate beacon after use
    public void deactivateBeacon(int beaconId) {
        RespawnBeacon beacon = activeBeacons.remove(beaconId);

        if (beacon != null) {
            beacon.bossBar.removeAll();
            plugin.getDatabaseManager().deactivateBeacon(beaconId);

            // Remove beacon structure
            Location loc = beacon.location;
            loc.getBlock().setType(Material.AIR);
        }
    }

    // Get beacon by ID
    public RespawnBeacon getBeacon(int id) {
        return activeBeacons.get(id);
    }

    // Shutdown
    public void shutdown() {
        for (RespawnBeacon beacon : activeBeacons.values()) {
            beacon.bossBar.removeAll();
        }
    }

    // Respawn Beacon Data Class
    public static class RespawnBeacon {
        private final int id;
        private final Location location;
        private UUID capturer;
        private long captureStart;
        private BossBar bossBar;

        public RespawnBeacon(int id, Location location) {
            this.id = id;
            this.location = location;
        }

        public int getId() {
            return id;
        }

        public Location getLocation() {
            return location;
        }

        public UUID getCapturer() {
            return capturer;
        }

        public BossBar getBossBar() {
            return bossBar;
        }
    }
}