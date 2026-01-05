package com.mewb.listeners;

import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.DeathbanType;
import com.mewb.util.MessageUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.meta.FireworkMeta;

import java.time.Duration;

public class PlayerDeathListener implements Listener {

    private final HCCore plugin;

    public PlayerDeathListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        Player killer = player.getKiller();

        PlayerData data = plugin.getPlayerStateManager().getPlayerData(player.getUniqueId());
        if (data == null) return;
        data.incrementDeaths();
        if (killer != null) {
            PlayerData killerData = plugin.getPlayerStateManager().getPlayerData(killer.getUniqueId());
            if (killerData != null) {
                killerData.incrementKills();
                plugin.getPlayerStateManager().savePlayer(killer.getUniqueId());
            }
        }
        boolean wasCombatLogged = plugin.getCombatLogManager().isInCombat(player.getUniqueId());
        DeathbanType deathbanType = wasCombatLogged ? DeathbanType.COMBAT_LOG : DeathbanType.NORMAL;
        plugin.getCombatLogManager().removeTag(player.getUniqueId());
        String deathMsg = plugin.getConfigManager().getMessage("death.broadcast")
                .replace("{player}", player.getName());
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            deathMsg = PlaceholderAPI.setPlaceholders(player, deathMsg);
        }

        MessageUtil.broadcast(deathMsg);
        event.deathMessage(null);
        if (plugin.getConfig().getBoolean("death.blood-effect-enabled", true)) {
            Location deathLoc = player.getLocation();
            int fireworkCount = plugin.getConfig().getInt("death.blood-firework-count", 3);

            for (int i = 0; i < fireworkCount; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    spawnBloodFirework(deathLoc);
                }, i * 2L);
            }
        }
        String titleText = plugin.getConfigManager().getMessage("death.title");
        String subtitleText = plugin.getConfigManager().getMessage("death.subtitle");
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            titleText = PlaceholderAPI.setPlaceholders(player, titleText);
            subtitleText = PlaceholderAPI.setPlaceholders(player, subtitleText);
        }

        Component title = MessageUtil.colorComponent(titleText);
        Component subtitle = MessageUtil.colorComponent(subtitleText);

        player.showTitle(Title.title(
                title,
                subtitle,
                Title.Times.times(
                        Duration.ofMillis(500),
                        Duration.ofSeconds(3),
                        Duration.ofSeconds(1)
                )
        ));
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.getSpectatorManager().startSpectator(player, deathbanType);
        }, 5L);
    }
    private void spawnBloodFirework(Location location) {
        Firework firework = (Firework) location.getWorld().spawnEntity(
                location.clone().add(
                        (Math.random() - 0.5) * 2,
                        Math.random() * 2,
                        (Math.random() - 0.5) * 2
                ),
                EntityType.FIREWORK_ROCKET
        );

        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(0); // Low power for quick burst

        FireworkEffect effect = FireworkEffect.builder()
                .withColor(Color.RED, Color.MAROON, Color.fromRGB(139, 0, 0)) // Blood colors
                .with(FireworkEffect.Type.BURST)
                .build();

        meta.addEffect(effect);
        firework.setFireworkMeta(meta);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            firework.detonate();
        }, 1L);
    }
}