package com.mewb.listeners;


import com.mewb.HCCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final HCCore plugin;

    public PlayerQuitListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getPlayerStateManager().unloadPlayer(event.getPlayer().getUniqueId());
        plugin.getRespawnBeaconManager().activeBeacons.values().forEach(beacon -> {
            if (beacon.getBossBar() != null) {
                beacon.getBossBar().removePlayer(event.getPlayer());
            }
        });
    }
}