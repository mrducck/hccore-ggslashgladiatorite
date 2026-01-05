package com.mewb.listeners;


import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class SpectatorListener implements Listener {

    private final HCCore plugin;

    public SpectatorListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(event.getPlayer().getUniqueId());

        if (data != null && data.isSpectating()) {
            if (event.getNewGameMode() != GameMode.SPECTATOR) {
                // Only allow if admin is doing it
                if (!event.getPlayer().hasPermission("hccore.admin")) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(event.getPlayer().getUniqueId());

        if (data != null && data.getState() == PlayerState.SPECTATING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(event.getPlayer().getUniqueId());

        if (data != null && data.getState() == PlayerState.SPECTATING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(event.getPlayer().getUniqueId());

        if (data != null && data.getState() == PlayerState.SPECTATING) {
            event.setCancelled(true);
        }
    }
}