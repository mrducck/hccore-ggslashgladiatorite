package com.mewb.listeners;

import com.mewb.HCCore;
import com.mewb.enums.DimensionType;
import com.mewb.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerPortalEvent;

public class DimensionChangeListener implements Listener {

    private final HCCore plugin;

    public DimensionChangeListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();

        if (event.getTo() != null && event.getTo().getWorld() != null) {
            DimensionType dimension = DimensionType.fromEnvironment(
                    event.getTo().getWorld().getEnvironment()
            );

            if (!plugin.getDimensionManager().isDimensionAccessible(dimension)) {
                event.setCancelled(true);

                String dimensionName = plugin.getDimensionManager().getDimensionName(dimension);
                String msg = plugin.getConfigManager().getMessage("dimension.locked")
                        .replace("{dimension}", dimensionName);

                player.sendMessage(MessageUtil.format(msg));
            }
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        plugin.getPlayerStateManager().updateScoreboard(event.getPlayer());
    }
}